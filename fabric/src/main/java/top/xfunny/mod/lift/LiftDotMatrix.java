package top.xfunny.mod.lift;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

/** Row-major 11-column, 7-row floor display. Blank drawings are valid overrides. */
public final class LiftDotMatrix {
    public static final int WIDTH = 11;
    public static final int HEIGHT = 7;
    public static final int SIZE = WIDTH * HEIGHT;
    private LiftDotMatrix() { }

    public static boolean isValid(String bits) {
        return isValid(bits, WIDTH);
    }

    public static boolean isValid(String bits, int columns) {
        return isValid(bits, columns, HEIGHT);
    }

    public static boolean isValid(String bits, int columns, int rows) {
        return bits != null && bits.length() == columns * rows && bits.matches("[01]+");
    }

    public static Map<Long, String> decode(String data) {
        return decode(data, WIDTH);
    }

    public static Map<Long, String> decode(String data, int columns) {
        return decode(data, columns, HEIGHT);
    }

    public static Map<Long, String> decode(String data, int columns, int rows) {
        Map<Long, String> result = new LinkedHashMap<>();
        if (data == null || data.length() > Math.max(131072, (columns * rows + 24) * 1024)) return result;
        for (String entry : data.split(";")) {
            int separator = entry.indexOf('=');
            if (separator < 1) continue;
            String bits = entry.substring(separator + 1);
            if (!isValid(bits, columns, rows)) continue;
            try { result.put(Long.parseLong(entry.substring(0, separator)), bits); }
            catch (NumberFormatException ignored) { }
            if (result.size() >= 1024) break;
        }
        return result;
    }

    public static String encode(Map<Long, String> drawings) {
        return encode(drawings, WIDTH);
    }

    public static String encode(Map<Long, String> drawings, int columns) {
        return encode(drawings, columns, HEIGHT);
    }

    public static String encode(Map<Long, String> drawings, int columns, int rows) {
        StringBuilder result = new StringBuilder();
        drawings.entrySet().stream().filter(e -> isValid(e.getValue(), columns, rows)).limit(1024)
                .forEach(e -> result.append(e.getKey()).append('=').append(e.getValue()).append(';'));
        return result.toString();
    }

    public static String defaultPattern(String label) {
        return pattern(label, java.util.Collections.emptyMap());
    }

    public static String pattern(String label, Map<String, String> glyphs) {
        return pattern(label, glyphs, LiftDotMatrixProfile.PAFC);
    }

    public static String pattern(String label, Map<String, String> glyphs, LiftDotMatrixProfile profile) {
        return pattern(label, glyphs, profile, ScopedDotFonts.legacyOwner(profile));
    }

    public static String pattern(String label, Map<String, String> glyphs, LiftDotMatrixProfile profile, String model) {
        String text = label == null ? "" : label.trim().toUpperCase(Locale.ROOT);
        int columns = profile.columns;
        char[] pixels = new char[columns * profile.rows];
        java.util.Arrays.fill(pixels, '0');
        // Two 5x7 characters and a one-dot gap; three-character labels use a compact 3x7 glyph.
        int count = Math.min(text.length(), 3);
        int glyphWidth = profile.glyphWidth(text);
        int start = (columns - (count * (glyphWidth + 1) - 1)) / 2;
        // Mitsubishi 10–19 keeps the leading 1 in place, but starts the units
        // one column earlier. This is a pattern rule, not a display-box offset.
        boolean narrowLeadingOne = profile == LiftDotMatrixProfile.MITSUBISHI_C730N && text.matches("1[0-9]");
        // Both rules apply to 11: -1 for the leading 1, +1 for the units 1.
        boolean rightUnitsOne = profile == LiftDotMatrixProfile.MITSUBISHI_C730N
                && text.length() == 2 && text.charAt(1) == '1';
        for (int i = 0; i < count; i++) {
            String glyph = LiftDotFont.glyph(glyphs, glyphWidth, text.charAt(i), profile, model);
            int glyphColumn = start + i * (glyphWidth + 1)
                    - (narrowLeadingOne && i == 1 ? 1 : 0) + (rightUnitsOne && i == 1 ? 1 : 0);
            for (int y = 0; y < profile.rows; y++) for (int x = 0; x < glyphWidth; x++) {
                int column = glyphColumn + x;
                // A user-edited wide 1 may reach beyond the logical display.
                // Clip at the canvas edge instead of spilling into the next row.
                if (column >= 0 && column < columns) pixels[y * columns + column] = glyph.charAt(y * glyphWidth + x);
            }
        }
        return new String(pixels);
    }
}
