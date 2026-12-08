package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.config.YteLiftConfigStore;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AdditionalDotMatricesCheck {
    public static void main(String[] args) {
        for (LiftDotMatrixProfile profile : LiftDotMatrixProfile.values()) {
            for (String label : new String[]{"", "1", "11", "B1", "95", "115", "B12"}) {
                require(LiftDotMatrix.isValid(LiftDotMatrix.pattern(label, Collections.emptyMap(), profile), profile.columns, profile.rows),
                        profile + " produces its own canvas dimensions for " + label);
            }
            for (int width : new int[]{profile.glyphWidth("1"), profile.nextGlyphWidth(profile.glyphWidth("1"))}) {
                for (char c : LiftDotFont.CHARACTERS.toCharArray()) {
                    require(LiftDotFont.isValidEntry(LiftDotFont.key(width, c), LiftDotFont.glyph(Collections.emptyMap(), width, c, profile), profile.rows),
                            "valid " + profile + " preset " + width + "x" + profile.rows + " " + c);
                }
            }
        }
        require(onCount(LiftDotMatrixProfile.HITACHI_MODERN, 5, '0') == 26, "classic Hitachi preserves all 26 original square dots");
        require(onCount(LiftDotMatrixProfile.RYODEN, 10, '0') == 68, "Ryoden large zero preserves all 68 original dots");
        require(onCount(LiftDotMatrixProfile.RYODEN, 7, '0') == 56, "Ryoden small zero preserves all 56 original dots");
        require(onCount(LiftDotMatrixProfile.RYODEN, 10, '8') == 72, "Ryoden large eight preserves all 72 original dots");
        require(onCount(LiftDotMatrixProfile.RYODEN, 7, '8') == 54, "Ryoden small eight preserves all 54 original dots");

        YteLiftConfig config = new YteLiftConfig(789L);
        config.setSpeed(2.5);
        Map<LiftDotMatrixProfile, String> expected = new LinkedHashMap<>();
        for (LiftDotMatrixProfile profile : LiftDotMatrixProfile.values()) {
            String drawing = DotTestData.repeat("1", profile.columns * profile.rows);
            int width = profile.glyphWidth("1");
            String data = "42=" + drawing + ";g" + width + ":49=" + DotTestData.repeat("0", width * profile.rows) + ";";
            config.setDotMatrix(profile, data);
            expected.put(profile, config.getDotMatrix(profile));
        }
        config.setOtisSeries3Segments("f42=1,2;");
        YteLiftConfig restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        require(restored.getSpeed() == 2.5 && restored.getOtisSeries3Segments().equals("f42=1,2;"), "other lift settings and segment drawings survive");
        YteLiftConfigStore.put(restored);
        for (LiftDotMatrixProfile profile : LiftDotMatrixProfile.values()) {
            require(expected.get(profile).equals(restored.getDotMatrix(profile)), "independent format survives JSON round trip: " + profile);
            require(YteLiftConfigStore.hasDotMatrixDrawing(789, 42, profile), "cached override present: " + profile);
            require(YteLiftConfigStore.getDotMatrixPattern(789, 42, "1", profile).equals(DotTestData.repeat("1", profile.columns * profile.rows)), "floor override wins: " + profile);
            require(!YteLiftConfigStore.getDotMatrixPattern(789, 43, "1", profile).contains("1"), "blank font glyph applies to other floors: " + profile);
        }
        restored.setDotMatrix(LiftDotMatrixProfile.HITACHI_MODERN, "");
        require(restored.getDotMatrix(LiftDotMatrixProfile.HITACHI_MODERN).isEmpty(), "reset clears only selected format");
        require(restored.getDotMatrix(LiftDotMatrixProfile.RYODEN).equals(expected.get(LiftDotMatrixProfile.RYODEN)), "reset leaves Ryoden intact");

        Map<Long, String> manyFloors = new LinkedHashMap<>();
        String blank = DotTestData.repeat("0", 23 * 14);
        for (long i = 0; i < 1024; i++) manyFloors.put(i, blank);
        String large = LiftDotMatrix.encode(manyFloors, 23, 14);
        restored.setDotMatrix(LiftDotMatrixProfile.RYODEN, large);
        YteLiftConfig largeRestored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(restored)));
        require(LiftDotMatrix.decode(largeRestored.getDotMatrix(LiftDotMatrixProfile.RYODEN), 23, 14).size() == 1024,
                "all 1024 dense floor drawings survive bounded storage");
        require(AdditionalDotMatrices.decode("RYODEN:bad!|UNKNOWN:eA==|").isEmpty(), "unknown and malformed formats ignored");
        YteLiftConfigStore.remove(789);
        require(YteLiftConfigStore.getDotMatrix(789, LiftDotMatrixProfile.RYODEN).isEmpty(), "remove clears added formats");
        YteLiftConfigStore.put(config);
        YteLiftConfigStore.clear();
        require(YteLiftConfigStore.getDotMatrix(789, LiftDotMatrixProfile.HITACHI_MODERN).isEmpty(), "disconnect clears added formats");
        System.out.println("AdditionalDotMatricesCheck passed");
    }

    private static long onCount(LiftDotMatrixProfile profile, int width, char c) {
        return LiftDotFont.glyph(Collections.emptyMap(), width, c, profile).chars().filter(bit -> bit == '1').count();
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
