package top.xfunny.mod.lift.policy;

import top.xfunny.mod.lift.LiftArrivalLanternState;
import top.xfunny.mod.lift.LiftDisplayState;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 到站灯策略共享的按 (liftId, lanternFloor) 二维锁存管理器。
 * <p>
 * 生命周期清理不再依赖方块实体渲染帧（离开视野会停止渲染导致旧锁存永久残留），
 * 而是在客户端每 tick 的电梯状态更新后统一由 {@link #onLiftTickAll} 驱动清理。
 */
public final class LanternApproachLatch {

    private static final List<LanternApproachLatch> ALL_LATCHES = new CopyOnWriteArrayList<>();

    private final Map<Long, Map<Integer, Entry>> entries = new ConcurrentHashMap<>();

    public LanternApproachLatch() {
        ALL_LATCHES.add(this);
    }

    /** 在客户端每次电梯 tick 更新状态后调用，清理已离站、取消或门周期结束的锁存。 */
    public static void onLiftTickAll(LiftDisplayState facts, LiftArrivalLanternState arrivalState) {
        for (int i = 0; i < ALL_LATCHES.size(); i++) {
            ALL_LATCHES.get(i).onLiftTick(facts, arrivalState);
        }
    }

    public void clear() {
        entries.clear();
    }

    public Entry get(long liftId, int lanternFloor) {
        final Map<Integer, Entry> perFloor = entries.get(liftId);
        return perFloor == null ? null : perFloor.get(lanternFloor);
    }

    /** 接近阶段首次触发时写入锁存，并分配唯一递增事件序号。 */
    public Entry latchApproachIfAbsent(long liftId, int lanternFloor, long currentMillis) {
        return entries.computeIfAbsent(liftId, ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(lanternFloor,
                        ignored -> new Entry(currentMillis, LiftArrivalLanternState.nextEventSequence()));
    }

    /** 直接进入开门阶段（未经过接近阶段）时写入锁存，用于保持开门快闪等相位时间戳。 */
    public Entry latchDoorIfAbsent(long liftId, int lanternFloor, long currentMillis, long fallbackEventSequence) {
        final long sequence = fallbackEventSequence > 0
                ? fallbackEventSequence : LiftArrivalLanternState.nextEventSequence();
        final Entry entry = entries.computeIfAbsent(liftId, ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(lanternFloor, ignored -> new Entry(currentMillis, sequence));
        entry.markDoorOpened(currentMillis);
        return entry;
    }

    public void remove(long liftId, int lanternFloor) {
        final Map<Integer, Entry> perFloor = entries.get(liftId);
        if (perFloor != null) {
            perFloor.remove(lanternFloor);
            if (perFloor.isEmpty()) {
                entries.remove(liftId, perFloor);
            }
        }
    }

    private void onLiftTick(LiftDisplayState facts, LiftArrivalLanternState arrivalState) {
        final long liftId = facts.getLiftId();
        final Map<Integer, Entry> perFloor = entries.get(liftId);
        if (perFloor == null || perFloor.isEmpty()) {
            return;
        }

        final int targetFloor = facts.getTargetFloor();
        final boolean doorOpen = facts.getDoorValue() > 0;
        final boolean doorCycle = facts.isDoorCycle();

        final Iterator<Map.Entry<Integer, Entry>> iterator = perFloor.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<Integer, Entry> mapEntry = iterator.next();
            final int floor = mapEntry.getKey();
            final Entry entry = mapEntry.getValue();
            final boolean activeAtFloor = arrivalState.isActiveForFloor(floor);

            if (doorOpen && activeAtFloor) {
                entry.doorOpened = true;
            }

            final boolean leftTargetAndInactive = targetFloor != floor && !activeAtFloor;
            final boolean finishedDoorCycle = entry.doorOpened
                    && (!activeAtFloor || (!doorOpen && !doorCycle));
            if (leftTargetAndInactive || finishedDoorCycle) {
                iterator.remove();
            }
        }

        if (perFloor.isEmpty()) {
            entries.remove(liftId, perFloor);
        }
    }

    static final class Entry {
        final long approachStartMillis;
        final long eventSequence;
        long doorStartMillis;
        boolean doorOpened;

        Entry(long approachStartMillis, long eventSequence) {
            this.approachStartMillis = approachStartMillis;
            this.eventSequence = eventSequence;
        }

        long markDoorOpened(long currentMillis) {
            doorOpened = true;
            if (doorStartMillis <= 0) {
                doorStartMillis = currentMillis;
            }
            return doorStartMillis;
        }
    }
}
