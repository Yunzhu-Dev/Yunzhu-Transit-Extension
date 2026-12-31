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
 * 日立 GHL-668/673/820 到站灯策略（模式1：无及时预报）。
 * 电梯运行中、按运动方向距本层还剩不超过 2 层时开始闪烁（400 亮 / 400 熄）
 * 并播报一次提示音，保持闪烁直到关门结束。
 * <p>
 * 锁存状态由 {@link LanternApproachLatch} 按 (liftId, lanternFloor) 二维 key 维护，
 * 并由客户端电梯 tick 统一驱动清理，避免离开视野后旧锁存残留导致下一趟提前乱闪或吞音。
 */
public final class HitachiGHLLanternPolicy implements LiftArrivalLanternPolicy {

    public static final HitachiGHLLanternPolicy GHL668 = new HitachiGHLLanternPolicy(null);
    public static final HitachiGHLLanternPolicy GHL673 = new HitachiGHLLanternPolicy("hitachi_ca_lantern_1");
    public static final HitachiGHLLanternPolicy GHL820 = new HitachiGHLLanternPolicy("hitachi_ca_lantern_1");

    private static final LiftArrivalLanternFlashPattern FLASH = LiftArrivalLanternFlashPattern.flashing(400, 400);
    private static final int APPROACH_FLOORS = 2;

    private final String soundCue;
    private final LanternApproachLatch latch = new LanternApproachLatch();

    private HitachiGHLLanternPolicy(String soundCue) {
        this.soundCue = soundCue;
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

        // 提前 2 层触发：电梯运行中、目标为本层、按运动方向距本层还剩 1~2 层
        final int remaining = remainingFloors(facts, lanternFloor);
        if (facts.getTargetFloor() == lanternFloor
                && remaining >= 1 && remaining <= APPROACH_FLOORS && facts.isMoving()) {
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
                    FLASH, soundCue, eventSequence, phaseStartMillis);
        }

        if (approachLatched) {
            return LiftArrivalLanternDecision.active(direction, LiftArrivalLanternDisplayPhase.APPROACHING,
                    FLASH, soundCue, entry.eventSequence, entry.approachStartMillis);
        }

        return LiftArrivalLanternDecision.inactive();
    }

    /** 按运动方向计算距离本层的剩余楼层数；非朝本层运动返回 -1。 */
    private int remainingFloors(LiftDisplayState facts, int lanternFloor) {
        final int currentFloor = facts.getExactFloor() >= 0
                ? facts.getExactFloor() : facts.getDisplayedFloor();
        if (currentFloor < 0) {
            return -1;
        }
        switch (facts.getMovementDirection()) {
            case UP:
                return lanternFloor - currentFloor;
            case DOWN:
                return currentFloor - lanternFloor;
            default:
                return -1;
        }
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
        if (direction == LiftDirection.NONE) {
            direction = facts.getMovementDirection();
        }
        return direction;
    }
}
