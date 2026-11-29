# AGENT.md — Yunzhu Transit Extension 开发指南

> 面向在本仓库内做修改的 AI/人类协作者。读完这份文件再动手，可以避开本仓库 90% 的坑。
> 语言约定：本文档与代码注释以中文为主，技术名词保留英文。

---

## 1. 这是什么

**Yunzhu Transit Extension（YTE）** 是 [Minecraft Transit Railway（MTR）](https://github.com/jonafanho/Minecraft-Transit-Railway) 的附属 Mod，提供**电梯装饰件 + 站台设施**（外呼面板、显示屏、到站灯、电梯门、磁隔板、闸机、导向牌等），并且给 MTR 电梯叠加了一层**自定义运动学与门控逻辑**（速度/加速度/预开门/平层/门控/到站灯策略等）。

| 项目 | 值 |
|---|---|
| mod id | `yte` |
| Java 包根 | `top.xfunny` |
| group | `top.xfunny` |
| 版本号 | `gradle.properties` → `version=1.0.2-prerelease.3` |
| 目标 MC | `1.16.5 / 1.17.1 / 1.18.2 / 1.19.2 / 1.19.4 / 1.20.1(默认) / 1.20.4` |
| MTR 依赖 | `mtrVersion=4.0.0`，`depends: mtr >=4.0.0 <4.1` |
| Loader | Fabric（`fabric-loom`）+ Forge（`ForgeGradle` + Mixin） |
| 许可证 | MIT |

---

## 2. 快速命令

```bash
# 首次/切换 MC 版本后（README 里提到的 setupLibrary 已不存在，用下面两个）
./gradlew fabric:setupFiles -PminecraftVersion=1.20.1
./gradlew forge:setupFiles  -PminecraftVersion=1.20.1

# 构建（产物 → build/release/Yunzhu-Transit-Extension-<loader>-<ver>+<mc>.jar）
./gradlew build                       # 当前 gradle.properties 的版本
./gradlew build -PminecraftVersion=1.20.4
./gradlew :fabric:build :forge:build -PminecraftVersion=1.20.1

# 开发环境运行（Loom / ForgeGradle 的 run 配置，目录 fabric/run）
./gradlew :fabric:runClient
./gradlew :forge:runClient

# 本地部署 + 批量启动验证（见 deploy.gradle）
./gradlew deployForTesting -PminecraftDir=D:/Minecraft/test/.minecraft
./gradlew testLaunch       -PminecraftDir=D:/Minecraft/test/.minecraft
./gradlew fullTest         -PminecraftDir=D:/Minecraft/test/.minecraft   # deploy + launch
./gradlew buildAllVersions                              # 全 7 个 MC 版本依次构建
```

`deploy.gradle` 可用属性：`minecraftDir` `mcVersions` `loaders` `targetMtrVersion` `enableDownload` `maxThreads` `mtrDir`。

**构建前提**
- 需要 JDK，toolchain 由 `buildSrc/.../BuildTools.java` 按版本算：1.16.5→Java 8，1.17.1→16，其余→17。`settings.gradle` 有 foojay resolver，会自动下载 JDK。
- **构建期需要联网**：`BuildTools` 在 configure 阶段从 fabricmc meta / Forge promotions / Modrinth 拉 loader、yarn、fabric-api、modmenu 版本号。
- MTR 本体 jar **已内置**在 `./libs`（7 个 MC 版本 × fabric/forge = 14 个 `MTR-<loader>-4.0.0+<mc>-server.jar`，通过 `flatDir` 引用）。**新增 MC 版本 = 先往 `libs/` 放进对应 jar**，否则解析失败。

---

## 3. 仓库结构（最重要的一条规则）

```
.
├── fabric/              ← ★ 唯一真源（源码、资源、mixin 都在这里改）
│   ├── src/main/java/top/xfunny/**
│   ├── src/main/resources/{assets, yte.mixins.json}
│   ├── src/main/fabric.mod.template.json      ← 改这个，不是 fabric.mod.json
│   ├── src/main/KeysTemplate.java             ← 改成 MOD_VERSION/BUILD_TIME 占位
│   ├── build.gradle
│   └── run/                                   ← 开发用 minecraft run 目录（已 gitignore）
├── forge/               ← 大部分内容由 :forge:setupFiles 从 fabric/ **复制生成**
│   ├── src/main/java/top/xfunny/entrypoint/{MainForge,ForgeConfig}.java   ← 手工维护
│   ├── src/main/mods.template.toml            ← 手工维护
│   ├── src/main/java/top/xfunny/{mod,mixin,core}/   ← 生成，勿手改
│   └── src/main/resources/{assets,data}/      ← 生成，勿手改
├── buildSrc/            ← BuildTools（版本解析 / 产物重命名）+ ModUpload
├── libs/                ← 内置 MTR jar（已提交）
├── deploy.gradle        ← 部署 & 测试自动化
└── gradle.properties    ← version / minecraftVersion / mtrVersion / deploy.*
```

`forge/build.gradle` 的 `setupFiles` 会**删除** `forge/src/main/java/top/xfunny/{mod,mixin,core}`、`forge/src/main/resources/{assets,data}`、`yte.mixins.json`，再从 `fabric/` 整体复制。

> ⚠️ **绝不要手工编辑 `forge/` 下被复制的目录**，下次构建会被覆盖。所有功能改动只写在 `fabric/`。
> ⚠️ 这些目录有一部分是**被 git 跟踪的历史遗留**（`forge/src/main/java/top/xfunny/core/**`、`forge/src/main/resources/assets/**` 等）。构建后它们可能出现在 `git status` 里，**属于生成噪声，不要提交**。
> ⚠️ `fabric.mod.json`、`Keys.java` 是生成文件，也已 gitignore；改模板。

---

## 4. 硬性编译约束

### 4.1 只允许 Java 8 语法

共享代码要能被 1.16.5（Java 8 toolchain）编译。当前代码库**零**使用 `var` / `record` / 文本块 / `switch ->` / 增强 `instanceof`。
新增代码同样禁止。用 `final Foo foo = ...`，用传统 `switch`。

### 4.2 只允许 MTR 抽象层 API

```java
// 允许
import org.mtr.mapping.holder.*;      // 跨 loader 的 Block/Item/World/BlockPos 包装
import org.mtr.mapping.mapper.*;      // BlockExtension / BlockEntityRenderer / GraphicsHolder ...
import org.mtr.mapping.registry.*;    // Registry / PacketHandler / BlockRegistryObject
import org.mtr.mapping.tool.*;        // PacketBufferSender / HolderBase
import org.mtr.core.data.*;           // 服务端模拟数据 Lift / LiftFloor / Position ...
import org.mtr.core.servlet.*;        // MessageQueue / QueueObject
import org.mtr.core.serializer.*;     // ReaderBase / WriterBase / JsonReader
import org.mtr.mod.block.IBlock;      // MTR mod 的通用工具（FACING、状态读取、VoxelShape helper）
import org.mtr.mod.render.*;          // StoredMatrixTransformations / QueuedRenderLayer
import org.mtr.mod.client.MinecraftClientData;
import org.mtr.mod.data.IGui;
import org.mtr.libraries.it.unimi.dsi.fastutil...;  // MTR 自带的 fastutil

// 禁止（全仓库为 0，必须保持 0）
import net.minecraft.*;               // ✗
import net.minecraftforge.*;          // ✗
import net.fabricmc.*;                // ✗（仅 entrypoint 的 2 个接口例外）
```

这正是「同一份源码同时编译出 Fabric 与 Forge 版」的唯一前提。

---

## 5. 运行时主链路

### 5.1 服务端 / 通用入口

`fabric/.../entrypoint/YunzhuTransitExtension.java` → `top.xfunny.mod.Init.init()`

`Init.init()` 按固定顺序做（步骤名会打到日志）：

1. `CreativeModeTabs` → 4 个创造标签页：`yte_lift_fixtures` / `yte_lift_doors` / `yte_railway_facilities` / `yte_tools`
2. `SoundEvents`
3. `Blocks`（方块 + 方块物品注册）
4. `BlockEntityTypes`
5. `Items`
6. `MTR Packet`：`REGISTRY.setupPackets(...)` 后逐个 `registerPacket(...)`
7. 注册服务端事件：`registerServerStarted` → 建 `YteMain`（数据根 `<world save>/yte`）；`registerStartServerTick` → `manualTick()` + 每 30s 自动 `save()`；`registerPlayerDisconnect` / `registerServerStopping` → `save()`

最后 `REGISTRY.init()`。

`Init` 里还有大量静态工具：`sendLiftAdoStart` / `sendLiftDoorOpen` / `sendLiftHoldState`（S2C 广播）、`blockPosToPosition` / `positionToBlockPos`、`isChunkLoaded`、`sendMessageC2S(...)`（客户端→服务端 YTE 数据队列）。

### 5.2 客户端入口

`YunzhuTransitExtensionClient` → `top.xfunny.mod.client.InitClient.init()`

1. **重置全部客户端缓存**：`YteMinecraftClientData.reset()`、`YteLiftConfigStore.clear()`、`LiftArrivalLanternState/DisplayState/DisplayDirectionState`、各 `*LanternPolicy.clear()`、`LiftDoorControlState.clearClientState()`
2. `initializeConfig()`
3. `registerBlockRenderType(RenderLayer.getCutout(), …)`（门类方块）
4. **逐个 `registerBlockEntityRenderer(BlockEntityTypes.X, RenderX::new)`** ← 新增配件必须在这里登记

### 5.3 YTE 数据层（电梯配置，服务端权威）

```
Init.init()
  └─ YteMain(Path=<save>/yte, threadedSimulation=false, dimensions[])
       ├─ YteSimulator(每个维度)      extends YteData
       │    ├─ FileLoader<YteLiftConfig>  →  <save>/yte/<dim>/lift_configs/<id>
       │    ├─ MessageQueue<Runnable> queuedRuns
       │    └─ MessageQueue<QueueObject> messageQueueC2S
       ├─ manualTick()  ← 每 game tick（由 Init 的 tick 事件驱动）
       ├─ sendMessageC2S(worldIndex, QueueObject)
       ├─ save() / stop() / reconcileAll(activeLifts)
```

- C2S 处理：`YteOperationProcessor.process(key, data, simulator)`，`key` 只有两个值：`YteOperationType.GET_DATA` / `UPDATE_DATA`。
- 配置读写：`YteLiftConfig extends YteLiftConfigSchema`（`core/generated/data/`，字段 + `KEY_*` + `MIN/MAX/DEFAULT_*` 常量都在这里），`clamp` 在 setter 内完成。
- 全局快速读取入口：`top.xfunny.mod.config.YteLiftConfigStore`（一堆 `ConcurrentHashMap<Long, …>`，按 liftId 索引）。**服务端 `YteSimulator` 与客户端 `YteClientData` 各自 `sync()` 填充它**，Mixin/渲染层只读它。

> `threadedSimulation` 参数目前永久传 `false`（代码里有 todo）。不要假设有后台线程。

---

## 6. 包职责地图（`fabric/src/main/java/top/xfunny`）

| 包 | 职责 |
|---|---|
| `entrypoint` | Fabric/Forge 入口、ModMenu 入口 |
| `core` | 与 MC 无关的 YTE 数据层：`YteMain` / `YteSimulator` / `YteData` / `YteLiftConfig` / operation / servlet |
| `core/generated/data` | `YteLiftConfigSchema`（手写但属"生成风格"的序列化 schema，含默认值与上下限） |
| `mixin` | 对 MTR 的侵入式补丁（17 个，见 §9） |
| `mod` | 注册中枢：`Init` / `Blocks` / `BlockFixtures` / `BlockEntityTypes` / `Items` / `SoundEvents` / `CreativeModeTabs` / `Keys`(生成) |
| `mod/block` | 每个配件一个方块类（`Xxx` + 内部 `static class BlockEntity`） |
| `mod/block/base` | `YTEBlock`（根，`extends BlockExtension`）→ `DirectionalBlock`（加 `FACING`）→ `Horizontal2Block`（加两格宽放置）；以及 `LiftButtonsBase` / `LiftPanelBase` / `LiftDestinationDispatchTerminalBase` / `LiftRelativePosition` |
| `mod/block/behavior` | `HorizontalDoubleBlockBehavior`（两格宽方块的放置/破坏/邻接校验） |
| `mod/block/types` | 少量通用方块类型（如 `LiftButtonBlock`） |
| `mod/client` | `InitClient`、`DynamicTextureCache`、`FontResourceGenerator`、`YteMinecraftClientData` |
| `mod/client/client_data` | `DynamicResource`（动态纹理句柄）、`LiftSpeed` |
| `mod/client/render` | 每个配件一个 `RenderXxx`（`BlockEntityRenderer<T>`） |
| `mod/client/view` | 自研的迷你 UI/布局框架：`RenderView` / `ImageView` / `TextView` / `ButtonView` / `LineComponent` / `LiftFloorDisplayView` / `LiftArrowView` + `view_group/{LinearLayout,FrameLayout}` + `Gravity` / `LayoutSize` |
| `mod/client/resource` | `FontList`（AWT 字体加载）、`TextureList` |
| `mod/client/screen` | 配置界面、导向牌编辑器、磁隔板界面（`base/` 是页面基类，`widget/` 是控件） |
| `mod/client/sound` | `SoundPlaybackManager`（按钮/到站灯音效） |
| `mod/lift` | 电梯行为状态机与策略（见 §7） |
| `mod/lift/policy` | 品牌专属到站灯策略（HitachiGHL / MitsubishiMPVF / MitsubishiNexWay） |
| `mod/packet` | 自定义包（`PacketHandler` 子类）；`SoundsHelper` / `YTEClientPacketHelper` 辅助 |
| `mod/item` | 链接器工具（`YteLiftButtonsLinker` / `YteGroupLiftButtonsLinker`）、`FloorAutoSetter`、`ItemPSDAPGBase`（门）等 |
| `mod/keymapping` | 面板按钮命中区域映射（`DefaultButtonsKeyMapping`） |
| `mod/config` | `Config` / `ClientConfig`（JSON）、`YteLiftConfigStore` |
| `mod/util` | `BlockUtil`、`GetLiftDetails`、`ClientGetLiftDetails`、`ImageGenerator`、`ReverseRendering`、`TransformPositionX`、`ArrayListToString`、`UpdateCheckerUtil`(已 `@Deprecated`) |
| `mod/data` | `BlockProperties`（共用 `FACING` / `HORIZONTAL_IS_LEFT` 等属性常量） |

---

## 7. 电梯逻辑层（`top.xfunny.mod.lift`）

这一层是 YTE 的核心竞争力，改动风险最高。

**运动学**
- `LiftMotionProfile`（enum，实际逻辑在 `MixinLift` 里驱动）：`STANDARD`（普通平层曲线）/ `TWO_STAGE`（两级平层：粗停 0.01 m/s → 细平层）。单位是 **block/ms**，注释明确。
- 相关配置项：`speed`、`acceleration`、`downSpeed`、`downAcceleration`、`directionParametersLinked`、`adoDistance`（预开门距离）、`doorOpenDelaySeconds`、`levellingDistance`、`levellingSpeed`。

**门控**
- `LiftDoorControlState`：`Command{OPEN,CLOSE,HOLD_OPEN,RELEASE_CLOSE}` + 客户端开门预测、时长保持（`HOLD_TIMEOUT` 60s）与超时。
- `LiftDoorButtonLightMode`（`MOMENTARY` / 常亮等）、`PacketLiftDoorControl` / `PacketLiftHoldState` / `PacketLiftFloorCancel`。

**显示**
- `LiftDisplayState`（事实快照：id/方向/目标层/是否运行/门开度…）
- `LiftDisplayDirection` + `LiftDisplayDirectionState` + `DisplayDirectionMode`（100ms 到站方向切换延时、5m 触发距离）
- `LiftArrivalLantern*`：到站灯的 context / decision / phase / flashPattern / triggerMode / state / policy。

**到站灯策略模式**（新增品牌行为就照这个来）
```java
@FunctionalInterface
public interface LiftArrivalLanternPolicy {
    LiftArrivalLanternPolicy DEFAULT = ...;
    LiftArrivalLanternDecision evaluate(LiftArrivalLanternContext context);
}
```
实现放在 `mod/lift/policy/`，**必须提供 `clear()`** 并在 `InitClient.init()` 里调用，否则跨存档/重连会残留状态。策略实例按 `(liftId, lanternFloor)` 二维 key 存锁存状态（不要再退回单例 map，历史 bug 就是声音每帧重放）。

**其他**
- `LiftFloorRegistry` / `ButtonRegistry`：方块侧接口，`registerFloor/registerButton` + `getTrackPositions/getLiftButtonPositions`。
- `LiftServiceMode`（`NORMAL` 等；`acceptsHallCalls()` 用于外呼可用性判断）。
- `LiftFloorCancelMode` / `LiftFloorCancelState`：双击 / 长按取消楼层。

---

## 8. 渲染 & 迷你 UI 框架

每个 `BlockEntityRenderer` 的 `render()` 都是这个套路：

```java
StoredMatrixTransformations smt = new StoredMatrixTransformations(0.5, 0, 0.5);
smt.add(g -> { g.rotateYDegrees(-facing.asRotation()); g.translate(0,0, 7.55F/16 - SMALL_OFFSET); });

LinearLayout root = new LinearLayout(true);
root.setBasicsAttributes(world, blockPos);
root.setStoredMatrixTransformations(smt);
root.setParentDimensions(4F/16, 12F/16);
root.setPosition(-0.125F, 0.0625F);
root.setWidth(LayoutSize.MATCH_PARENT).setHeight(LayoutSize.MATCH_PARENT);

// 子视图：ImageView / TextView / ButtonView / LiftFloorDisplayView / LiftArrowView
root.addChild(...);
root.render();   // 递归绘制
```

要点：
- **尺寸单位是"格"**（`1F/16` 就是一像素），`LayoutSize.MATCH_PARENT / WRAP_CONTENT` 控制伸缩。
- `TextView` / `LiftFloorDisplayView` 的文字**不是**原版字体渲染，链路是：
  `TextView` → `TextureList.instance.renderFont(id, blockPos, text, color, font, size, spacing)`
  → `DynamicTextureCache.getResource("<id>$<text>", …)`
  → `FontResourceGenerator.generateNativeImage(...)`（AWT `Font` 画到 `NativeImage` 再上传成动态纹理）。
  `textureId` 决定缓存 key，同内容只生成一次；上限 2000 条、5 分钟冷却淘汰；`MixinDynamicTextureCache` 借 MTR 每帧 tick 驱动 `DynamicTextureCache.instance.tick()`。
- 字体名 → `FontList.instance.getFont("hitachi-led-seg")`，字体文件在 `assets/yte/font/`。
- 发光/穿透类元素用 `QueuedRenderLayer.LIGHT_TRANSLUCENT` 等；`ButtonView` 负责 hover/pressed 颜色与点击区域（`DefaultButtonsKeyMapping` 二次命中检测）。
- `LineComponent` 画链接器预览线；链接状态由物品 `YteLiftButtonsLinker` / `YteGroupLiftButtonsLinker` 维护在 BlockEntity 上（`trackPositions`）。
- 双向/成对摆放要处理 `ReverseRendering.reverseRendering(...)` 与 `layout.reverseChildren()`。

---

## 9. Mixin 规则

全部 Mixin 放在 `fabric/src/main/java/top/xfunny/mixin/`，配置 `fabric/src/main/resources/yte.mixins.json`（`forge` 也复用这份）。全部 `@Mixin(value = …, remap = false)`（因为目标是 MTR 的已映射代码）。

| 分组 | 文件 |
|---|---|
| `mixins`（通用） | `MixinBlockLiftButtons` `MixinBlockLiftPanelBase` `MixinLiftSchema` `MixinLiftFields` `MixinLift` `MixinNameColorDataBaseSchema` `MixinUpdateDataRequest` |
| `client` | `MixinBlockEntityRenderer` `MixinDynamicTextureCache` `MixinMainRenderer` `MixinPacketUpdateVehiclesLifts` `MixinRenderLiftButtons` `MixinRenderLiftPanel` `MixinRenderLifts` `MixinLiftDoorBlockEntity` `MixinLiftSelectionScreen` `MixinLiftCustomizationScreen` |

约定：
- `@Unique` 字段/方法一律 `yte$` 前缀，`@Unique private static final` 常量放类顶部并写注释说明含义。
- 访问 MTR 私有成员走 `@Accessor` / `@Invoker` 接口（`MixinLiftSchema`、`MixinLiftFields`），不要在 `Mixin` 主体里写字段访问。
- `injectors.defaultRequire = 1`：注入点丢失会直接崩，改 MTR 版本时要重新核对 `method` / `target` 签名。
- **被临时/永久禁用的逻辑保留为块注释并写原因**（仓库现状：反向平层、终端楼层越界渲染、`ForgeConfig` 整体被注释）。不要直接删掉，便于回溯。
- `MixinLiftSelectionScreen` / `MixinLiftCustomizationScreen` 负责把 YTE 的电梯配置 UI 织进 MTR 原生界面；改 UI 前先读这两个。

---

## 10. 任务手册 A：新增一个电梯配件（最常见）

以 `HitachiVIB221Button` 为范本。**共 6 处代码 + 5 类资源**：

### 代码

1. **方块类** `mod/block/XxxButton.java`
   - 继承 `LiftButtonsBase`（外呼/到站灯）或 `LiftPanelBase`（内呼屏）或 `LiftDestinationDispatchTerminalBase`。
   - `LiftButtonsBase(boolean allowPress, boolean isOdd)`：`isOdd=true` → 单格；`isOdd=false` → 自动成对（`SIDE=LEFT/RIGHT`，`getPlacementState2` 会占两格）。
   - 覆写 `getOutlineShape2` / `createBlockEntity` / `addBlockProperties` / `addTooltips`。
   - 内部 `public static class BlockEntity extends BlockEntityBase`（或基类的 BlockEntity）。
2. **`mod/BlockFixtures.java`** → `add("xxx_id", () -> new Block(new XxxButton()));`
   > 该表**启动时强校验**：id 必须含 `button|keypad`（外呼，序号 0）/ `screen`（显示屏，1）/ `lantern`（到站灯，2），且必须以 `BRAND_ORDER` 里的品牌前缀开头。不满足直接 `IllegalStateException`。新品牌 → 往 `BRAND_ORDER` 插一行。
3. **`mod/Blocks.java`** → `public static final BlockRegistryObject XXX = BlockFixtures.get("xxx_id");`
   （门/站台设施/工具不走 `BlockFixtures`，直接在 `static {}` 里 `Init.REGISTRY.registerBlockWithBlockItem(...)`；纯装饰无物品的用 `registerBlock(...)`。）
4. **`mod/BlockEntityTypes.java`** → 声明字段 + 在 `static {}` 里
   `XXX = Init.REGISTRY.registerBlockEntityType(new Identifier(Init.MOD_ID, "xxx_id"), XxxButton.BlockEntity::new, Blocks.XXX::get);`
5. **`mod/client/render/RenderXxx.java`** → `extends BlockEntityRenderer<XxxButton.BlockEntity>`，按 §8 搭视图树。
6. **`mod/client/InitClient.init()`** → `REGISTRY_CLIENT.registerBlockEntityRenderer(BlockEntityTypes.XXX, RenderXxx::new);`

### 资源（`fabric/src/main/resources/assets/yte/`）

| 文件 | 说明 |
|---|---|
| `blockstates/xxx_id.json` | multipart：`facing × single/side` 全组合 → 模型 + `y` 旋转 |
| `models/block/xxx_id.json`（可能再加 `_single` / `_left` / `_right`） | 几何 + `textures` |
| `models/item/xxx_id.json` | 通常 `{"parent": "yte:block/xxx_id"}` |
| `textures/block/*.png` | 方块与屏显贴图 |
| `textures/item/xxx_id.png` | 物品图标 |
| `lang/en_us.json` | `block.yte.xxx_id`；需要就加 `tooltip.*` |

> 本地化：`crowdin.yml` 只把 `assets/yte/lang/en_us.json` 当源文件，其他语言由 Crowdin 同步到 `<locale>.json`（现有 `ja_jp` `zh_cn` `zh_hk`）。**改文案优先改 `en_us.json`**；中文可同步手改 `zh_cn.json`，但注意被 Crowdin 覆盖。

---

## 11. 任务手册 B：新增一个电梯配置项（贯穿全栈）

改一个配置项要动的地方（缺一就会出现"界面能改但没生效"或"重载后丢失"）：

1. `core/generated/data/YteLiftConfigSchema.java`
   - 字段、`KEY_*` 常量、`DEFAULT_*` / `MIN_*` / `MAX_*`
   - 构造函数链（**保持所有旧重载**，它们已被大量调用）
   - `updateData(ReaderBase)`（读，必须对缺字段容错）与 `serializeData(WriterBase)`（写）
2. `core/data/YteLiftConfig.java` → `getXxx()` / `setXxx()`（带 `clamp` 或 `validate*`）
3. `mod/config/YteLiftConfigStore.java` → 新 `Map<Long, T>`、`put(...)` 全重载链、`getXxx(liftId)`、默认值常量、`clear()`
4. `mod/lift/` → 若涉及新枚举（模式、策略），加 `XxxMode` enum + `fromSerializedName(String)`（**反序列化必须容错**，旧存档里没有该字段）
5. `MixinLift.java` → 在 tick/`updateData` 里读取新值并驱动行为
6. `MixinLiftCustomizationScreen.java` + `mod/client/screen/**` → 界面控件（Slider / Checkbox / 下拉）
7. `lang/en_us.json` → `gui.yte.*` 文案

---

## 12. 代码风格与已知陷阱

**风格**
- 4 空格缩进、`final` 用得很多、`camelCase`；类/接口注释中文，且常带「为什么这么做」的历史说明——**保留这类注释**，它们就是本仓库的决策日志。
- 单文件允许较长（`Blocks.java` 414 行是常态）。注册类文件保持「一行一个声明 + 按品牌分组空行」的排列。
- 忠于现有命名：`Even/Odd`、`Horizontal/Vertical`、`WithoutScreen`、`DotMatrix/Segmented/LCD/HIP43`。

**陷阱（都是真实踩过的）**
1. `LiftButtonsBase.allowPress` 曾是 `static`，导致所有实例共享 → 不要给方块实例加 `static` 可变字段。
2. `isOdd` 语义是「是否单格」，不是「奇偶楼层」。
3. 成对宽方块（`isOdd=false`）必须成对放置/破坏，破坏时要连坐（`IBlock.onBreakCreative` 到相邻格）——新增方块别漏 `onBreak2`。
4. 客户端缓存（`*State`、`*Policy`、`DynamicTextureCache`）必须能被 `InitClient.init()` 完整清空，新加全局状态记得补 `clear()`。
5. 到站灯的锁存状态按 `(liftId, lanternFloor)` 双键存；单键会让多层共用的灯互相覆盖。
6. `DynamicTextureCache` 有 2000 条上限 + 5 分钟淘汰；不要为每帧变化的内容生成新 `textureId`。
7. 电梯 `stoppingCoolDown` 的相关常量（`YTE_LIFT_STOPPING_TIME`、`YTE_DOOR_FULL_OPEN_COOL_DOWN`、`YTE_ARRIVAL_DIRECTION_DELAY`=100ms、`YTE_ARRIVAL_DIRECTION_DISTANCE`=5.0）互相耦合，改一个要复核门动画相位。
8. `UpdateCheckerUtil` 已 `@Deprecated`（逻辑基本注释掉），别在它上面加功能。
9. `Keys.java`、`fabric.mod.json`、`forge` 生成目录都是构建产物，改动会丢。

---

## 13. 提交与协作约定

- 提交信息常见格式（中英双语，作者混用）：
  ```
  Add: <英文> <中文>              # 新功能
  Fix: <英文> <中文>              # 修复
  修复：<中文>  Fix: <英文>
  移除<中文>                      # 删除
  ```
  例如：`Add: Adjustable door wait time when ADO distance = 0. 增加：预开门距离为0时自定义开门等待时间`
- 一次提交聚焦一件事；同时改 `fabric` 与 `forge` 的时候只提交 `fabric`（forge 是生成物）。
- CI（`.github/workflows/build.yml`）：PR/push 上对 **7 个 MC 版本 × 2 loader** 全部 `setupFiles` + `build`，产物上传 `build/release/`。**任何版本编译失败都会红**，提交前至少本地验证 `1.20.1` 与 `1.16.5`（最老版本暴露 Java 8 语法问题）。
- Issue 模板：`.github/ISSUE_TEMPLATE/bug-report.yml`。
- `.gitignore` 已屏蔽各种 AI 工具目录（`.claude` `.codex` `.cursor` …），不要提交它们。

---

## 14. 不能做的事（速查）

| ✗ | 原因 |
|---|---|
| 编辑 `forge/src/main/java/top/xfunny/{mod,mixin,core}` / `forge/.../resources/{assets,data}` | 下次构建被 `setupFiles` 删除重建 |
| 编辑 `fabric.mod.json`、`Keys.java`、`forge/.../META-INF/mods.toml` | 生成文件；改对应 `*.template.*` |
| `import net.minecraft.*` / `net.minecraftforge.*` / `net.fabricmc.*` | 破坏双 loader 单源 |
| 用 `var` / `record` / `switch ->` / 文本块 | 1.16.5 用 Java 8 toolchain 编译 |
| 在共享代码里假设「只有 Fabric」或「只有客户端」 | 服务端也要能加载（`environment: "*"`） |
| 给方块/渲染器加 `static` 可变状态 | 跨实例串味（历史 bug） |
| 删掉大段被注释的代码 / 历史注释 | 那是决策记录，需要时先问维护者 |
| 手工改 `libs/` 里的 MTR jar | 它们是按 `<loader>-<ver>+<mc>` 命名被 `flatDir` 精确解析的 |

---

## 15. 可参考的"最佳范本"文件

想快速上手，按这个顺序读：

1. `fabric/src/main/java/top/xfunny/mod/block/HitachiVIB221Button.java` — 最简方块类（58 行）
2. `fabric/src/main/java/top/xfunny/mod/client/render/RenderHitachiVIB221Button.java` — 完整渲染套路（视图树 + 按钮 + 楼层显示 + 链接线）
3. `fabric/src/main/java/top/xfunny/mod/block/HitachiGHL668Lantern1Even.java` — 成对（SIDE LEFT/RIGHT）写法
4. `fabric/src/main/java/top/xfunny/mod/lift/policy/HitachiGHLLanternPolicy.java` — 到站灯策略范本
5. `fabric/src/main/java/top/xfunny/mixin/MixinLift.java` — 电梯运动学补丁（最长、最核心）
6. `fabric/src/main/java/top/xfunny/core/simulation/YteSimulator.java` — 服务端数据/存档范式
7. `fabric/src/main/java/top/xfunny/mod/packet/PacketSyncLiftDestinationDispatchTerminal.java` — 自定义包范式（C2S 更新 + S2C 广播）
