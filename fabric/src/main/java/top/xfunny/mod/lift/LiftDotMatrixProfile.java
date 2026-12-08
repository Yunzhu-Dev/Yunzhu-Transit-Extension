package top.xfunny.mod.lift;

/** Display formats have independent storage, glyphs and canvas dimensions. */
public enum LiftDotMatrixProfile {
    PAFC(11, "gui.yte.pafc_dot_matrix", 0xFFFF4800, 24, 24, 32, 32),
    // Reference photo: roughly 21x25 LEDs on a 28.5x32 pitch.
    MITSUBISHI_C730N(11, "gui.yte.mitsubishi_dot_matrix", 0xFFFA7A24, 24, 29, 32, 36),
    HITACHI_MODERN(11, 7, "gui.yte.hitachi_modern_matrix", 0xFFFF0000, 24, 24, 24, 24),
    RYODEN(23, 14, "gui.yte.ryoden_matrix", 0xFFFA7A24, 23, 23, 32, 32);

    public final int columns;
    public final int rows;
    public final String titleKey;
    public final int color;
    public final int dotWidth, dotHeight, pitchX, pitchY;

    LiftDotMatrixProfile(int columns, String titleKey, int color, int dotWidth, int dotHeight, int pitchX, int pitchY) {
        this(columns, 7, titleKey, color, dotWidth, dotHeight, pitchX, pitchY);
    }

    LiftDotMatrixProfile(int columns, int rows, String titleKey, int color, int dotWidth, int dotHeight, int pitchX, int pitchY) {
        this.columns = columns;
        this.rows = rows;
        this.titleKey = titleKey;
        this.color = color;
        this.dotWidth = dotWidth;
        this.dotHeight = dotHeight;
        this.pitchX = pitchX;
        this.pitchY = pitchY;
    }

    public int textureWidth() { return (columns - 1) * pitchX + dotWidth; }
    public int textureHeight() { return (rows - 1) * pitchY + dotHeight; }

    public int glyphWidth(String text) {
        if (this == RYODEN) return text.length() <= 1 ? 10 : 7;
        return text.length() <= 2 ? 5 : 3;
    }

    public int nextGlyphWidth(int width) {
        if (this == RYODEN) return width == 10 ? 7 : 10;
        return width == 5 ? 3 : 5;
    }

    public float generatedCenterOffset(String label) {
        String text = label == null ? "" : label.trim().toUpperCase(java.util.Locale.ROOT);
        if (text.isEmpty()) return 0;
        int used = Math.min(3, text.length()) * (glyphWidth(text) + 1) - 1;
        return (columns - used) % 2 == 0 ? 0 : 0.5F;
    }
}
