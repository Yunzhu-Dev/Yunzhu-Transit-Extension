package top.xfunny.mod.lift;

/** Leaf positions in native model pixels; the existing doorway spans [-12,12]. */
public final class LiftCabinDoorPanels {
    public static final float LEAF_THICKNESS = 1F;
    // Keep only a tiny clearance between the thinner leaves to avoid
    // coplanar faces flickering when the telescopic leaves overlap.
    public static final float TRACK_SPACING = LEAF_THICKNESS + 0.01F;
    private LiftCabinDoorPanels() {}

    public static Panel[] at(LiftCabinDoorType type, float progress) {
        final float p = Float.isFinite(progress) ? Math.max(0, Math.min(1, progress)) : 0;
        switch (type) {
            case SIDE_LEFT:
                return new Panel[]{new Panel(true, 1, -12*p, TRACK_SPACING), new Panel(false, 1, -24*p, 0)};
            case SIDE_RIGHT:
                return new Panel[]{new Panel(true, 1, 24*p, 0), new Panel(false, 1, 12*p, TRACK_SPACING)};
            case CENTER_TELESCOPIC:
                return new Panel[]{new Panel(true, .5F, -6-6*p, TRACK_SPACING), new Panel(true, .5F, -12*p, 0),
                        new Panel(false, .5F, 12*p, 0), new Panel(false, .5F, 6+6*p, TRACK_SPACING)};
            default:
                return new Panel[]{new Panel(true, 1, -12*p, 0), new Panel(false, 1, 12*p, 0)};
        }
    }

    public static final class Panel {
        public final boolean left;
        public final float scale, x, inward;
        private Panel(boolean left, float scale, float x, float inward) {
            this.left = left; this.scale = scale; this.x = x; this.inward = inward;
        }
        public float minX() { return x + (left ? -12*scale : 0); }
        public float maxX() { return x + (left ? 0 : 12*scale); }
    }
}
