package top.xfunny.mod.lift;

/** Maps the logical door timeline to the native 0.75-block leaf travel. */
public final class LiftDoorAnimation {
    private static final float LEAF_TRAVEL = 0.75F;

    private LiftDoorAnimation() {}

    public static float travel(float progress) {
        if (!(progress > 0)) return 0;
        if (progress >= 1) return LEAF_TRAVEL;
        // Smoothstep has zero velocity at both ends and is symmetric when closing.
        return LEAF_TRAVEL * progress * progress * (3 - 2 * progress);
    }
}
