package top.xfunny.mod.client;

import org.mtr.libraries.it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.mapping.holder.*;
import top.xfunny.mod.Init;
import top.xfunny.mod.client.client_data.DynamicResource;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class DynamicTextureCache {
    private static final int COOLDOWN_TIME = 300_000; // 5min，避免楼层号纹理频繁淘汰重建
    private static final int DISPOSE_GRACE_TIME = 10_000; // 10s 延迟销毁缓冲期，防止切换瞬间闪烁
    private static final int STALE_TASK_TIMEOUT_MS = 500; // 超过 500ms 无屏幕再请求的排队任务直接跳过，避免高速运行时积压废图
    private static final int MAX_TEXTURES = 2000; // 动态纹理总数上限，超出时按 LRU 淘汰最久未使用条目
    private static final int MAX_PENDING_TASKS = 1000; // 后台待生成任务上限
    private static final int MAX_UPLOADS_PER_FRAME = 32; // 每帧最多上传到 OpenGL 的动态纹理数，避免单帧上传过多造成掉帧
    private static final Identifier DEFAULT_TRANSPARENT_RESOURCE = new Identifier(Init.MOD_ID, "textures/block/transparent.png");
    public static DynamicTextureCache instance = new DynamicTextureCache();

    // 主缓存：contentKey -> DynamicResource（按访问顺序维护 LRU）
    private final Object2ObjectLinkedOpenHashMap<String, DynamicResource> dynamicResources = new Object2ObjectLinkedOpenHashMap<>();

    // 防闪烁兜底表：screenUniqueId -> 该屏幕/槽位最近一次成功渲染的纹理
    private final Map<String, DynamicResource> lastSuccessfulResource = new HashMap<>();

    // 精确引用计数：统计每个 DynamicResource 当前被多少个 screenUniqueId 兜底引用
    private final Map<DynamicResource, Integer> fallbackRefCounts = new IdentityHashMap<>();

    // 待物理销毁缓冲池：资源对象 -> 允许销毁时间戳
    private final Map<DynamicResource, Long> resourcesToDispose = new IdentityHashMap<>();

    private final Set<String> generatingScreens = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> lastRequestedMillis = new ConcurrentHashMap<>();

    // 独立 LIFO 后台任务队列（优先画最新楼层，绕开 MTR WorkerThread 每任务 sleep(10) 的 80/s 瓶颈）
    private final LinkedBlockingDeque<TextureTask> pendingTasks = new LinkedBlockingDeque<>();
    private final ConcurrentLinkedQueue<TextureResult> completedResults = new ConcurrentLinkedQueue<>();

    private long lastCleanupTime;
    private volatile long cacheGeneration;
    private int uploadsThisFrame;

    private DynamicTextureCache() {
        startWorkers();
    }

    private void startWorkers() {
        final int workerCount = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
        final AtomicInteger threadId = new AtomicInteger(1);
        for (int i = 0; i < workerCount; i++) {
            final Thread worker = new Thread(this::workerLoop, "YTE-DynamicTexture-Worker-" + threadId.getAndIncrement());
            worker.setDaemon(true);
            worker.setPriority(Math.max(Thread.MIN_PRIORITY, Thread.NORM_PRIORITY - 1));
            worker.start();
        }
    }

    private void workerLoop() {
        while (true) {
            final TextureTask task;
            try {
                // LIFO：优先消费最新入队的任务（最新楼层），避免高速运行时被旧楼层阻塞
                task = pendingTasks.takeLast();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            try {
                final long workerNow = System.currentTimeMillis();
                final Long lastReq = lastRequestedMillis.get(task.contentKey);
                if (task.generation != cacheGeneration || lastReq == null || workerNow - lastReq > STALE_TASK_TIMEOUT_MS) {
                    generatingScreens.remove(task.contentKey);
                    if (lastReq != null) {
                        lastRequestedMillis.remove(task.contentKey, lastReq);
                    }
                    continue;
                }

                final NativeImage nativeImage = task.supplier.get();
                if (nativeImage == null) {
                    generatingScreens.remove(task.contentKey);
                    lastRequestedMillis.remove(task.contentKey);
                    continue;
                }

                if (task.generation != cacheGeneration) {
                    nativeImage.close();
                    generatingScreens.remove(task.contentKey);
                    lastRequestedMillis.remove(task.contentKey);
                    continue;
                }

                completedResults.offer(new TextureResult(task.contentKey, task.generation, nativeImage));
            } catch (Exception e) {
                generatingScreens.remove(task.contentKey);
                lastRequestedMillis.remove(task.contentKey);
                Init.LOGGER.error("Worker failed to generate dynamic texture for key '{}'", task.contentKey, e);
            }
        }
    }

    /**
     * 兼容旧签名：从 textureId 的 '$' 前缀推算 screenUniqueId。
     */
    public DynamicResource getResource(String textureId, Long blockPos, Supplier<NativeImage> supplier) {
        final int separatorIndex = textureId.indexOf('$');
        final String screenUniqueId = (separatorIndex != -1 ? textureId.substring(0, separatorIndex) : textureId) + "_" + blockPos;
        return getSharedResource(textureId, screenUniqueId, supplier);
    }

    /**
     * 获取动态纹理：按 contentKey 全图共享，按 screenUniqueId 独立兜底防闪烁。
     */
    public DynamicResource getSharedResource(String contentKey, String screenUniqueId, Supplier<NativeImage> supplier) {
        drainCompletedResults(false);

        final long now = System.currentTimeMillis();

        // 1. 主缓存命中（移至 LRU 队尾）
        final DynamicResource currentRes = dynamicResources.getAndMoveToLast(contentKey);
        if (currentRes != null && !currentRes.needsRefresh) {
            currentRes.expiryTime = now + COOLDOWN_TIME;
            setLastSuccessfulResource(screenUniqueId, currentRes);
            return currentRes;
        }

        // 2. 触发异步生成（按 contentKey 去重，同渲染属性+同文本只生成一次）
        lastRequestedMillis.put(contentKey, now);
        if (generatingScreens.size() <= MAX_PENDING_TASKS && generatingScreens.add(contentKey)) {
            pendingTasks.offerLast(new TextureTask(contentKey, cacheGeneration, supplier));
        }

        // 3. 兜底逻辑：在异步生成完成前继续展示该屏幕/槽位上一帧纹理，防止闪透明
        final DynamicResource fallback = lastSuccessfulResource.get(screenUniqueId);
        if (fallback != null) {
            fallback.expiryTime = now + COOLDOWN_TIME;
            return fallback;
        }

        // 4. 若当前有旧资源仅被标记刷新，先暂用
        if (currentRes != null) {
            return currentRes;
        }

        // 5. 首次加载返回透明占位图
        return DefaultRenderingColor.TRANSPARENT.dynamicResource;
    }

    private void drainCompletedResults(boolean drainAllForClear) {
        while (drainAllForClear || uploadsThisFrame < MAX_UPLOADS_PER_FRAME) {
            final TextureResult result = completedResults.poll();
            if (result == null) {
                break;
            }
            registerCompletedResult(result, drainAllForClear);
        }
    }

    private void registerCompletedResult(TextureResult result, boolean discardOnly) {
        NativeImageBackedTexture nativeImageBackedTexture = null;
        boolean registered = false;
        try {
            if (discardOnly || result.generation != cacheGeneration) {
                result.nativeImage.close();
                return;
            }

            nativeImageBackedTexture = new NativeImageBackedTexture(result.nativeImage);
            final Identifier identifier = new Identifier(Init.MOD_ID, "id_" + org.mtr.mod.Init.randomString());
            MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, new AbstractTexture(nativeImageBackedTexture.data));

            final long now = System.currentTimeMillis();
            final DynamicResource dynamicResourceNew = new DynamicResource(identifier, nativeImageBackedTexture);
            dynamicResourceNew.expiryTime = now + COOLDOWN_TIME;

            // 写入主缓存并移至 LRU 队尾；若有同 Key 旧资源则送入延迟销毁缓冲池
            final DynamicResource oldRes = dynamicResources.putAndMoveToLast(result.contentKey, dynamicResourceNew);
            registered = true;
            uploadsThisFrame++;
            if (oldRes != null && oldRes != dynamicResourceNew) {
                resourcesToDispose.put(oldRes, now + DISPOSE_GRACE_TIME);
            }
        } catch (Exception e) {
            if (!registered) {
                try {
                    if (nativeImageBackedTexture != null) {
                        nativeImageBackedTexture.close();
                    } else if (result.nativeImage != null) {
                        result.nativeImage.close();
                    }
                } catch (Exception ignored) {
                }
            }
            Init.LOGGER.error("Failed to register dynamic texture for key '{}'", result.contentKey, e);
        } finally {
            generatingScreens.remove(result.contentKey);
            lastRequestedMillis.remove(result.contentKey);
        }
    }

    private void setLastSuccessfulResource(String screenUniqueId, DynamicResource newRes) {
        final DynamicResource prev = lastSuccessfulResource.put(screenUniqueId, newRes);
        if (prev == newRes) {
            return;
        }
        if (prev != null) {
            decrementFallbackRef(prev);
        }
        if (newRes != null) {
            fallbackRefCounts.merge(newRes, 1, Integer::sum);
        }
    }

    private void decrementFallbackRef(DynamicResource res) {
        final Integer count = fallbackRefCounts.get(res);
        if (count == null || count <= 1) {
            fallbackRefCounts.remove(res);
        } else {
            fallbackRefCounts.put(res, count - 1);
        }
    }

    private boolean isFallbackReferenced(DynamicResource res) {
        return fallbackRefCounts.containsKey(res);
    }

    /**
     * 进服/资源重载时标记刷新，不立即清空 lastSuccessfulResource 以避免瞬间全屏变透明。
     */
    public void reload() {
        cacheGeneration++;
        pendingTasks.clear();
        dynamicResources.values().forEach(dynamicResource -> dynamicResource.needsRefresh = true);
        generatingScreens.clear();
        lastRequestedMillis.clear();
    }

    /**
     * 断开连接/退回主菜单时彻底释放所有动态纹理显存与堆外内存。
     */
    public void clearAll() {
        cacheGeneration++;
        pendingTasks.clear();
        drainCompletedResults(true);
        generatingScreens.clear();
        lastRequestedMillis.clear();
        lastSuccessfulResource.clear();
        fallbackRefCounts.clear();

        final Set<DynamicResource> disposed = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        dynamicResources.values().forEach(res -> {
            if (res != null && disposed.add(res)) {
                res.dispose();
            }
        });
        dynamicResources.clear();

        resourcesToDispose.keySet().forEach(res -> {
            if (res != null && disposed.add(res)) {
                res.dispose();
            }
        });
        resourcesToDispose.clear();
    }

    public void tick() {
        uploadsThisFrame = 0;
        drainCompletedResults(false);

        final long now = System.currentTimeMillis();

        // 1. 清理过期的主缓存条目（仅移出不再被任何屏幕兜底引用的资源）
        final ObjectArrayList<String> keysToRemove = new ObjectArrayList<>();
        dynamicResources.forEach((key, res) -> {
            if (res.expiryTime < now && !isFallbackReferenced(res)) {
                keysToRemove.add(key);
                resourcesToDispose.put(res, now + DISPOSE_GRACE_TIME);
            }
        });
        keysToRemove.forEach(dynamicResources::remove);

        // 2. 大小上限 LRU 淘汰：移出主缓存后无条件交给缓冲池，待无人兜底引用且过缓冲期后自动销毁
        while (dynamicResources.size() > MAX_TEXTURES) {
            final String oldestKey = dynamicResources.firstKey();
            final DynamicResource oldestRes = dynamicResources.remove(oldestKey);
            if (oldestRes != null) {
                resourcesToDispose.put(oldestRes, now + DISPOSE_GRACE_TIME);
            }
        }

        // 3. 定期清理长期不活跃屏幕的兜底引用（每 30 秒一次）
        if (now - lastCleanupTime > 30_000) {
            final Iterator<Map.Entry<String, DynamicResource>> iterator = lastSuccessfulResource.entrySet().iterator();
            while (iterator.hasNext()) {
                final Map.Entry<String, DynamicResource> entry = iterator.next();
                final DynamicResource res = entry.getValue();
                if (res.expiryTime + COOLDOWN_TIME * 2L < now) {
                    iterator.remove();
                    decrementFallbackRef(res);
                }
            }
            lastCleanupTime = now;
        }

        // 4. 物理销毁到期且已无任何兜底引用的资源
        final ObjectArrayList<DynamicResource> toActuallyDispose = new ObjectArrayList<>();
        resourcesToDispose.forEach((res, disposeTime) -> {
            if (disposeTime < now && !isFallbackReferenced(res)) {
                toActuallyDispose.add(res);
            }
        });
        toActuallyDispose.forEach(res -> {
            res.dispose();
            resourcesToDispose.remove(res);
        });
    }

    private static final class TextureTask {
        final String contentKey;
        final long generation;
        final Supplier<NativeImage> supplier;

        TextureTask(String contentKey, long generation, Supplier<NativeImage> supplier) {
            this.contentKey = contentKey;
            this.generation = generation;
            this.supplier = supplier;
        }
    }

    private static final class TextureResult {
        final String contentKey;
        final long generation;
        final NativeImage nativeImage;

        TextureResult(String contentKey, long generation, NativeImage nativeImage) {
            this.contentKey = contentKey;
            this.generation = generation;
            this.nativeImage = nativeImage;
        }
    }

    private enum DefaultRenderingColor {
        TRANSPARENT(DEFAULT_TRANSPARENT_RESOURCE);
        private final DynamicResource dynamicResource;

        DefaultRenderingColor(Identifier identifier) {
            dynamicResource = new DynamicResource(identifier, null);
        }
    }
}
