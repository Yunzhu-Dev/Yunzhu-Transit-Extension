package top.xfunny.mod.lift.policy;

import top.xfunny.mod.lift.LiftArrivalLanternDecision;
import top.xfunny.mod.lift.LiftArrivalLanternDisplayPhase;
import top.xfunny.mod.lift.LiftArrivalLanternFlashPattern;
import top.xfunny.mod.lift.LiftArrivalLanternPolicy;
import top.xfunny.mod.lift.LiftArrivalLanternState;

/**
 * Otis 系列无状态到站灯策略：
 * 预亮不发声阶段返回 eventSequence = 0，确保仅在真正到站开门进入 ARRIVED 时才消费触发序号并发声。
 */
public final class OtisLanternPolicy {

    private static final int SERIES_1_PRE_LIGHT_MAX_FLOORS = 3;

    private OtisLanternPolicy() {
    }

    /**
     * Otis Series 1：到站开门亮灯+发声；距离本层 ≤3 层接近时预亮灯（不闪烁、不发声）。
     */
    public static final LiftArrivalLanternPolicy SERIES_1 = context -> {
        final LiftArrivalLanternState state = context.getArrivalState();
        if (!state.isActiveForFloor(context.getLanternFloor())) {
            return LiftArrivalLanternDecision.inactive();
        }
        if (state.isArrived()) {
            return LiftArrivalLanternDecision.active(
                    state.getDirection(),
                    LiftArrivalLanternDisplayPhase.ARRIVED,
                    LiftArrivalLanternFlashPattern.STEADY,
                    null,
                    state.getTriggerSequence(),
                    state.getTriggerStartedMillis()
            );
        }
        final int distance = context.getFloorDistance();
        if (distance >= 0 && distance <= SERIES_1_PRE_LIGHT_MAX_FLOORS) {
            return LiftArrivalLanternDecision.active(
                    state.getDirection(),
                    LiftArrivalLanternDisplayPhase.APPROACHING,
                    LiftArrivalLanternFlashPattern.STEADY,
                    null,
                    0,
                    state.getTriggerStartedMillis()
            );
        }
        return LiftArrivalLanternDecision.inactive();
    };

    /**
     * Otis Series 3：仅在到站开门阶段亮灯+发声。
     */
    public static final LiftArrivalLanternPolicy SERIES_3 = context -> {
        final LiftArrivalLanternState state = context.getArrivalState();
        if (!state.isActiveForFloor(context.getLanternFloor()) || !state.isArrived()) {
            return LiftArrivalLanternDecision.inactive();
        }
        return LiftArrivalLanternDecision.active(
                state.getDirection(),
                LiftArrivalLanternDisplayPhase.ARRIVED,
                LiftArrivalLanternFlashPattern.STEADY,
                null,
                state.getTriggerSequence(),
                state.getTriggerStartedMillis()
        );
    };
}
