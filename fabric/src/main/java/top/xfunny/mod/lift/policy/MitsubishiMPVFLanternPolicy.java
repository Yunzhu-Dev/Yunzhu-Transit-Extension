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
 * 三菱 MP-VF 到站灯策略：电梯开门前约 5 秒开始慢闪（0.7 亮 / 0.4 熄），
 * 开门期间保持同频闪烁，关门后熄灭。
 * <p>
 * 锁存状态由 {@link LanternApproachLatch} 按 (liftId, lanternFloor) 二维 key 维护，
 * 并由客户端电梯 tick 统一驱动清理，避免离开视野后旧锁存残留导致下一趟提前乱闪或吞音。
 */
public final class MitsubishiMPVFLanternPolicy implements LiftArrivalLanternPolicy {

    public static final MitsubishiMPVFLanternPolicy INSTANCE = new MitsubishiMPVFLanternPolicy();

    private static final LiftArrivalLanternFlashPattern SLOW_FLASH = LiftArrivalLanternFlashPattern.flashing(700, 400);
    private static final long PRE_DOOR_MILLIS = 5000;
    private static final String SOUND_CUE = "mitsubishi_mp_lantern_1";

    private final LanternApproachLatch latch = new LanternApproachLatch();

    private MitsubishiMPVFLanternPolicy() {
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

        // 开门前约 5 秒：朝本层运行且预估剩余时间不超过 5 秒。触发即锁存，
        // 避免速度接近 0 时 estimateMillisToTarget() 归为无穷导致熄灯。
        if (facts.getTargetFloor() == lanternFloor && facts.isMoving()
                && context.estimateMillisToTarget() <= PRE_DOOR_MILLIS) {
            latch.latchApproachIfAbsent(liftId, lanternFloor, context.getCurrentMillis());
        }

        final LanternApproachLatch.Entry entry = latch.get(liftId, lanternFloor);
        final boolean activeAtLantern = arrivalState.isActiveForFloor(lanternFloor);
        final boolean activeDoorCycleAtLantern = facts.getDoorValue() > 0 && activeAtLantern;
        final boolean approachLatched = entry != null
                && (facts.getTargetFloor() == lanternFloor || activeAtLantern);

        if (!approachLatched && !activeDoorCycleAtLantern) {
            if (!facts.isDoorCycle() && !activeAtLantern && facts.getTargetFloor() != lanternFloor) {
                latch.remove(liftId, lanternFloor);
            }
            return LiftArrivalLanternDecision.inactive();
        }

        final LiftDirection direction = resolveDirection(activeDoorCycleAtLantern, facts, arrivalState);
        if (direction == LiftDirection.NONE) {
            return LiftArrivalLanternDecision.inactive();
        }

        // 关门结束后熄灭
        if (activeAtLantern && arrivalState.isArrived() && facts.getDoorValue() <= 0) {
            return LiftArrivalLanternDecision.inactive();
        }

        if (activeDoorCycleAtLantern) {
            if (entry != null) {
                entry.markDoorOpened(context.getCurrentMillis());
            }
            final long eventSequence = entry != null ? entry.eventSequence : arrivalState.getTriggerSequence();
            final long phaseStartMillis = entry != null
                    ? entry.approachStartMillis : arrivalState.getTriggerStartedMillis();
            return LiftArrivalLanternDecision.active(direction, LiftArrivalLanternDisplayPhase.ARRIVED,
                    SLOW_FLASH, SOUND_CUE, eventSequence, phaseStartMillis);
        }

        if (approachLatched) {
            return LiftArrivalLanternDecision.active(direction, LiftArrivalLanternDisplayPhase.APPROACHING,
                    SLOW_FLASH, SOUND_CUE, entry.eventSequence, entry.approachStartMillis);
        }

        return LiftArrivalLanternDecision.inactive();
    }

    private LiftDirection resolveDirection(boolean activeDoorCycleAtLantern,
            LiftDisplayState facts, LiftArrivalLanternState arrivalState) {
        LiftDirection direction = activeDoorCycleAtLantern
                ? arrivalState.getDirection() : facts.getPlannedArrivalDirection();
        if (direction == LiftDirection.NONE) {
            direction = arrivalState.getDirection();
        }
        if (direction == LiftDirection.NONE) {
            direction = facts.getPlannedArrivalDirection();
        }
        return direction;
    }
}
