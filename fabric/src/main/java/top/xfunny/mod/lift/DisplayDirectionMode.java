package top.xfunny.mod.lift;

import org.mtr.core.data.LiftDirection;

/** Built-in policies. Brand renderers may also provide their own policy. */
public enum DisplayDirectionMode implements DisplayDirectionPolicy {
    /** Current YTE behaviour: retain the arrival direction through the door cycle. */
    LATCH_UNTIL_DOOR_CLOSE {
        @Override
        public LiftDirection getDirection(LiftDisplayState state) {
            return state.getLatchedDirection();
        }
    },
    /** Simple MTR-style indication: show physical movement only. */
    MTR_DEFAULT {
        @Override
        public LiftDirection getDirection(LiftDisplayState state) {
            return state.isMoving() ? state.getMovementDirection() : LiftDirection.NONE;
        }
    },
    /** Show the movement direction from departure until the first deceleration. */
    OFF_WHEN_BRAKING {
        @Override
        public LiftDirection getDirection(LiftDisplayState state) {
            return state.isMoving() && !state.hasStartedBraking()
                    ? state.getMovementDirection()
                    : LiftDirection.NONE;
        }
    },
    /**
     * Independent/driver service: show travel while moving, then show only the
     * direction of an actual queued stop beyond the current floor.
     */
    INDEPENDENT {
        @Override
        public LiftDirection getDirection(LiftDisplayState state) {
            return state.isMoving() ? state.getMovementDirection() : state.getNextQueuedDirection();
        }
    }
}
