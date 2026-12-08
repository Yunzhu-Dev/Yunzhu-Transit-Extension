package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.config.YteLiftConfigStore;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LiftDotFontCheck {
    public static void main(String[] args) {
        Map<String, String> font = new LinkedHashMap<>();
        String normal = repeat('1', 35), compact = repeat('0', 21);
        font.put(LiftDotFont.key(5, '1'), normal);
        font.put(LiftDotFont.key(3, '1'), compact);
        String single = LiftDotMatrix.pattern("1", font);
        for (int y = 0; y < 7; y++) for (int x = 0; x < 11; x++) {
            require(single.charAt(y * 11 + x) == (x >= 3 && x < 8 ? '1' : '0'), "single 5x7 glyph centered");
        }
        require(LiftDotMatrix.pattern("111", font).equals(repeat('0', 77)), "independent blank compact glyph");
        String two = LiftDotMatrix.pattern("11", font);
        for (int y = 0; y < 7; y++) {
            require(two.substring(y * 11, y * 11 + 11).equals("11111011111"), "two normal glyphs with one-column gap");
        }
        font.put(LiftDotFont.key(3, '1'), repeat('1', 21));
        String three = LiftDotMatrix.pattern("111", font);
        for (int y = 0; y < 7; y++) {
            require(three.substring(y * 11, y * 11 + 11).equals("11101110111"), "three compact glyphs with one-column gaps");
        }
        require(LiftDotFont.decode(LiftDotFont.encode(font)).equals(font), "both fonts round trip");
        for (char c : LiftDotFont.CHARACTERS.toCharArray()) for (int width : new int[]{3, 5}) {
            require(LiftDotFont.isValidEntry(LiftDotFont.key(width, c), LiftDotFont.glyph(new LinkedHashMap<>(), width, c)), "valid built-in glyph " + c);
        }
        require(LiftDotFont.decode("g5:49=bad;g9:49=" + normal + ";g5:99999=" + normal).isEmpty(), "invalid entries ignored");
        Map<Long, String> floors = new LinkedHashMap<>();
        floors.put(123L, repeat('1', 77));
        String combined = LiftDotMatrix.encode(floors) + LiftDotFont.encode(font);
        YteLiftConfig config = new YteLiftConfig(42L);
        config.setSpeed(3.5);
        config.setPafcDotMatrix(combined);
        YteLiftConfig restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        require(restored.getSpeed() == 3.5, "existing lift settings retained");
        require(LiftDotFont.decode(restored.getPafcDotMatrix()).equals(font), "fonts survive config serialization");
        require(LiftDotMatrix.decode(restored.getPafcDotMatrix()).equals(floors), "floor drawings survive config serialization");
        YteLiftConfigStore.put(restored);
        require(YteLiftConfigStore.getPafcPattern(42L, 123L, "11").equals(repeat('1', 77)), "manual floor override wins");
        require(YteLiftConfigStore.getPafcPattern(42L, 124L, "11").equals(two), "all other floors use edited font");
        require(LiftDotFont.decode(YteLiftConfigStore.getPafcDotMatrix(42L)).equals(font), "other lift settings can preserve fonts");
        YteLiftConfigStore.remove(42L);
        require(LiftDotFont.decode(YteLiftConfigStore.getPafcDotMatrix(42L)).isEmpty(), "font cleared with lift");
        require(LiftDotMatrix.decode(LiftDotFont.normalize(LiftDotMatrix.encode(floors))).equals(floors), "old floor-only data compatible");
        System.out.println("LiftDotFontCheck passed");
    }

    private static String repeat(char character, int count) {
        char[] chars = new char[count];
        java.util.Arrays.fill(chars, character);
        return new String(chars);
    }

    private static void require(boolean value, String description) {
        if (!value) throw new AssertionError(description);
    }
}
