package top.xfunny.mod.lift;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Separate segment data; a zero mask is a valid intentionally blank character. */
public final class OtisSegmentConfig {
    public static final OtisSegmentConfig EMPTY = new OtisSegmentConfig("");
    private final Map<Character, Integer> glyphs = new LinkedHashMap<>();
    private final Map<Long, int[]> floors = new LinkedHashMap<>();

    public OtisSegmentConfig(String data) {
        if (data == null || data.length() > 131072) return;
        for (String entry : data.split(";")) {
            int separator = entry.indexOf('=');
            if (separator < 2) continue;
            try {
                if (entry.charAt(0) == 'g') {
                    int code = Integer.parseInt(entry.substring(1, separator));
                    int mask = Integer.parseInt(entry.substring(separator + 1));
                    if (code >= 0 && code <= Character.MAX_VALUE && OtisSixteenSegment.CHARACTERS.indexOf((char) code) >= 0
                            && valid(mask)) glyphs.put((char) code, mask);
                } else if (entry.charAt(0) == 'f' && floors.size() < 1024) {
                    long position = Long.parseLong(entry.substring(1, separator));
                    String[] values = entry.substring(separator + 1).split(",", -1);
                    if (values.length < 1 || values.length > 8) continue;
                    int[] masks = new int[values.length];
                    boolean valid = true;
                    for (int i = 0; i < values.length; i++) {
                        masks[i] = Integer.parseInt(values[i]);
                        valid &= valid(masks[i]);
                    }
                    if (valid) floors.put(position, twoSlots(masks));
                }
            } catch (NumberFormatException ignored) { }
        }
    }

    public static boolean valid(int mask) { return mask >= 0 && mask <= 0xFFFF; }
    public Map<Character, Integer> glyphs() { return Collections.unmodifiableMap(glyphs); }
    public Map<Long, int[]> floorDrawings() {
        Map<Long, int[]> copy = new LinkedHashMap<>();
        floors.forEach((position, masks) -> copy.put(position, masks.clone()));
        return copy;
    }
    public boolean hasFloor(long position) { return floors.containsKey(position); }
    public int glyph(char character) { return glyphs.getOrDefault(character, OtisSixteenSegment.defaultMask(character)); }

    public int[] pattern(String text, long position) {
        int[] result = glyphPattern(text, glyphs);
        int[] drawing = floors.get(position);
        if (drawing != null) System.arraycopy(drawing, 0, result, 0, Math.min(drawing.length, result.length));
        return result;
    }

    public static int[] glyphPattern(String text, Map<Character, Integer> glyphs) {
        String label = OtisSixteenSegment.label(text);
        int[] result = new int[OtisSixteenSegment.SLOTS];
        // Seed longer floor names from the first two characters. The editor
        // keeps the full label and prompts for a hand-drawn two-tube pattern.
        label = label.substring(0, Math.min(label.length(), OtisSixteenSegment.SLOTS));
        for (int i = 0; i < label.length(); i++) {
            char character = label.charAt(i);
            result[OtisSixteenSegment.SLOTS - label.length() + i] = glyphs.getOrDefault(character, OtisSixteenSegment.defaultMask(character));
        }
        return result;
    }

    private static int[] twoSlots(int[] masks) {
        int[] pair = new int[OtisSixteenSegment.SLOTS];
        // Preserve old single-character drawings on the right physical tube.
        if (masks.length == 1) pair[1] = masks[0];
        else System.arraycopy(masks, 0, pair, 0, Math.min(masks.length, pair.length));
        return pair;
    }

    public String serialize() { return encode(glyphs, floors); }
    public static String normalize(String data) { return new OtisSegmentConfig(data).serialize(); }

    public static String encode(Map<Character, Integer> glyphs, Map<Long, int[]> floors) {
        StringBuilder result = new StringBuilder();
        glyphs.forEach((character, mask) -> {
            if (OtisSixteenSegment.CHARACTERS.indexOf(character) >= 0 && mask != null && valid(mask))
                result.append('g').append((int) character).append('=').append(mask).append(';');
        });
        floors.entrySet().stream().limit(1024).forEach(entry -> {
            int[] masks = entry.getValue();
            if (masks == null || masks.length < 1 || masks.length > 8) return;
            for (int mask : masks) if (!valid(mask)) return;
            masks = twoSlots(masks);
            result.append('f').append(entry.getKey()).append('=');
            for (int i = 0; i < masks.length; i++) {
                if (i > 0) result.append(',');
                result.append(masks[i]);
            }
            result.append(';');
        });
        return result.toString();
    }
}
