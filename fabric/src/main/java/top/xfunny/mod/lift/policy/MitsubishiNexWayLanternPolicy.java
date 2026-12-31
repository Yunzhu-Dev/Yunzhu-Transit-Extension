package top.xfunny.mod.lift.policy;

import org.mtr.core.data.LiftDirection;
import top.xfunny.mod.lift.LiftArrivalLanternContext;
import top.xfunny.mod.lift.LiftArrivalLanternDecision;
import top.xfunny.mod.lift.LiftArrivalLanternDisplayPhase;
import top.xfunny.mod.lift.LiftArrivalLanternFlashPattern;
import top.xfunny.mod.lift.LiftArrivalLanternPolicy;
import top.xfunny.mod.lift.LiftArrivalLanternState;
import top.xfunny.mod.lift.LiftDisplayState;

/**
 * 三菱 NexWay / Ryoden 非 AIL 到站灯策略：
 * 减速且显示楼层已到本层时开始慢闪（0.7 亮 / 0.4 熄）并播报一次提示音，
 * 开门期间切换快闪（0.4 亮 / 0.3 熄），关门完全结束后熄灭。
 * <p>
 * 锁存状态由 {@link LanternApproachLatch} 按 (liftId, lanternFloor) 二维 key 维护，
 * 并由客户端电梯 tick 统一驱动清理。
 */
public final class MitsubishiNexWayLanternPolicy implements LiftArrivalLanternPolicy {

    public static final MitsubishiNexWayLanternPolicy INSTANCE = new MitsubishiNexWayLanternPolicy();

    private static final LiftArrivalLanternFlashPattern SLOW_FLASH =
            LiftArrivalLanternFlashPattern.flashing(700, 400);
    private static final LiftArrivalLanternFlashPattern FAST_FLASH =
            LiftArrivalLanternFlashPattern.flashing(400, 300);

    private final LanternApproachLatch latch = new LanternApproachLatch();

    private MitsubishiNexWayLanternPolicy() {
    }

    public void clear() {
        latch.clear();
    }

    @Override
    public LiftArrivalLanternDecision evaluate(LiftArrivalLanternContext context) {
        final LiftDisplayState facts = context.getFacts();
        final LiftArrivalLanternState arrivalState = context.getArrivalState();
        final long liftId = facts.getLiftId();
        final int lanternFloor = context.getLanternFloor();

        // AIL is intentionally not implemented yet. The assigned lift and its
        // pre-announcement data are available through context.getGroupAssignment().

        final boolean displayedTargetAndDecelerating = facts.getTargetFloor() == lanternFloor
                && facts.getDisplayedFloor() == lanternFloor && facts.isDecelerating();
        if (displayedTargetAndDecelerating) {
            latch.latchApproachIfAbsent(liftId, lanternFloor, context.getCurrentMillis());
        }

        final LanternApproachLatch.Entry entry = latch.get(liftId, lanternFloor);
        final boolean activeAtLantern = arrivalState.isActiveForFloor(lanternFloor);
        final boolean approachLatched = entry != null
                && (facts.getTargetFloor() == lanternFloor || activeAtLantern);
        final boolean activeDoorCycleAtLantern = facts.getDoorValue() > 0 && activeAtLantern;

        if (!approachLatched && !activeDoorCycleAtLantern) {
            if (!facts.isDoorCycle() && !activeAtLantern && facts.getTargetFloor() != lanternFloor) {
                latch.remove(liftId, lanternFloor);
            }
            return LiftArrivalLanternDecision.inactive();
        }

        LiftDirection direction = activeDoorCycleAtLantern
                ? arrivalState.getDirection() : facts.getPlannedArrivalDirection();
        if (direction == LiftDirection.NONE) {
            direction = arrivalState.getDirection();
        }
        if (direction == LiftDirection.NONE) {
            direction = facts.getPlannedArrivalDirection();
        }
        if (direction == LiftDirection.NONE) {
            return LiftArrivalLanternDecision.inactive();
        }

        final String soundCue = direction == LiftDirection.UP
                ? "mitsubishi_nexway_lantern_1_up"
                : "mitsubishi_nexway_lantern_1_down";

        // Keep flashing through opening, fully open and closing; extinguish only
        // after the door has reached the fully closed value.
        if (activeAtLantern && arrivalState.isArrived() && facts.getDoorValue() <= 0) {
            return LiftArrivalLanternDecision.inactive();
        }

        if (activeDoorCycleAtLantern) {
            // isDoorOpening() remains true throughout door movement, so resetting
            // this timestamp every frame would leave the flash permanently on.
            final LanternApproachLatch.Entry doorEntry = entry != null
                    ? entry
                    : latch.latchDoorIfAbsent(liftId, lanternFloor, context.getCurrentMillis(),
                    arrivalState.getTriggerSequence());
            final long doorStartMillis = doorEntry.markDoorOpened(context.getCurrentMillis());
            return LiftArrivalLanternDecision.active(direction,
                    LiftArrivalLanternDisplayPhase.ARRIVED, FAST_FLASH, soundCue,
                    doorEntry.eventSequence, doorStartMillis);
        }

        if (approachLatched) {
            return LiftArrivalLanternDecision.active(direction,
                    LiftArrivalLanternDisplayPhase.APPROACHING, SLOW_FLASH, soundCue,
                    entry.eventSequence, entry.approachStartMillis);
        }

        return LiftArrivalLanternDecision.inactive();
    }
}
