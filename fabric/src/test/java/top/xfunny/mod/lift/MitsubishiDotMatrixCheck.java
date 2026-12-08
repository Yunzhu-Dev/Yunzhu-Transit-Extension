package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.client.resource.MitsubishiDotTemplate;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MitsubishiDotMatrixCheck {
    public static void main(String[] args) {
        LiftDotMatrixProfile mitsubishi = LiftDotMatrixProfile.MITSUBISHI_C730N;
        require(mitsubishi.columns == 11, "Mitsubishi uses the 11x7 canvas");
        require(mitsubishi.dotWidth == 24 && mitsubishi.dotHeight == 29, "Mitsubishi LEDs are vertically rectangular");
        require(mitsubishi.pitchX == 32 && mitsubishi.pitchY == 36, "Mitsubishi has independent horizontal and vertical pitch");
        require(mitsubishi.textureWidth() == 344 && mitsubishi.textureHeight() == 245, "all 11 columns and 7 rows fit the rectangular grid");
        require(LiftDotMatrixProfile.PAFC.dotWidth == 24 && LiftDotMatrixProfile.PAFC.dotHeight == 24
                && LiftDotMatrixProfile.PAFC.pitchX == 32 && LiftDotMatrixProfile.PAFC.pitchY == 32
                && LiftDotMatrixProfile.PAFC.textureWidth() == 344 && LiftDotMatrixProfile.PAFC.textureHeight() == 216,
                "Hitachi geometry unchanged");
        require(mitsubishi.nextGlyphWidth(5) == 3 && mitsubishi.nextGlyphWidth(3) == 5, "editor exposes only 5x7 and 3x7");
        require(!LiftDotFont.isValidEntry("4:48", repeat('1', 28)), "4x7 is not a generic font option");
        require(mitsubishi.glyphWidth("12") == 5, "normal digits remain 5x7");
        require(mitsubishi.glyphWidth("123") == 3, "three numeric characters use generic 3x7");
        require(mitsubishi.glyphWidth("B12") == 3, "three mixed characters use original 3x7");
        require(LiftDotFont.glyph(Collections.emptyMap(), 5, '0', mitsubishi)
                .equals("01110/10001/10001/10001/10001/10001/01110".replace("/", "")), "normal zero comes from original font");
        require(LiftDotFont.glyph(Collections.emptyMap(), 3, '0', mitsubishi)
                .equals("010/101/101/101/101/101/010".replace("/", "")), "mixed compact zero comes from original font");
        checkLeadingOne(mitsubishi);
        checkUnitsOne(mitsubishi);
        checkShanghaiTowerAlignment(mitsubishi);
        Map<String, String> glyphs = new LinkedHashMap<>();
        for (char c : new char[]{'1', '2', '3', 'B'}) for (int width : new int[]{3, 5}) {
            glyphs.put(LiftDotFont.key(width, c), repeat('1', width * 7));
        }
        String numeric = LiftDotMatrix.pattern("123", glyphs, mitsubishi);
        String mixed = LiftDotMatrix.pattern("B12", glyphs, mitsubishi);
        for (int row = 0; row < 7; row++) {
            require(numeric.substring(row * 11, row * 11 + 11).equals("11101110111"), "three 3x7 digits fill 11 columns");
            require(mixed.substring(row * 11, row * 11 + 11).equals("11101110111"), "mixed compact labels retain gaps");
        }
        require(mitsubishi.generatedCenterOffset("12") == 0, "normal labels centered on 11-column canvas");
        require(mitsubishi.generatedCenterOffset("123") == 0, "full width labels need no offset");
        Map<Long, String> drawings = new LinkedHashMap<>();
        drawings.put(123L, repeat('1', 77));
        YteLiftConfig config = new YteLiftConfig(44L);
        config.setPafcDotMatrix("g5:49=" + repeat('0', 35) + ";");
        String hitachiBefore = config.getPafcDotMatrix();
        config.setDotMatrix(mitsubishi, LiftDotMatrix.encode(drawings, 11) + LiftDotFont.encode(glyphs));
        YteLiftConfig restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        require(restored.getPafcDotMatrix().equals(hitachiBefore), "Mitsubishi saving leaves PAFC font untouched");
        require(LiftDotMatrix.decode(restored.getDotMatrix(mitsubishi), 11).equals(drawings), "11x7 floor drawings survive save/reload");
        require(LiftDotFont.decode(restored.getDotMatrix(mitsubishi)).equals(glyphs), "both glyph sizes survive save/reload");
        YteLiftConfigStore.put(restored);
        require(YteLiftConfigStore.getDotMatrixPattern(44L, 123L, "12", mitsubishi).equals(repeat('1', 77)), "Mitsubishi floor override wins");
        require(YteLiftConfigStore.getPafcPattern(44L, 123L, "1").equals(repeat('0', 77)), "same position does not leak Mitsubishi drawing to PAFC");
        require(YteLiftConfigStore.hasDotMatrixDrawing(44L, 123L, mitsubishi), "Mitsubishi drawing detected");
        require(!YteLiftConfigStore.hasDotMatrixDrawing(44L, 123L, LiftDotMatrixProfile.PAFC), "drawing lookup isolated by profile");
        for (int floor = 1; floor <= 112; floor++) {
            require(LiftDotMatrix.isValid(YteLiftConfigStore.getDotMatrixPattern(44L, 1000L + floor,
                    Integer.toString(floor), mitsubishi), 11), "valid composed floor " + floor);
        }
        require(MitsubishiDotTemplate.getAlpha(36, 36) == 255, "original font dot has opaque center");
        int[] dot = MitsubishiDotTemplate.createAbgrPixels(24);
        require(dot[12 * 24 + 12] == 0xFF247AFA, "original Mitsubishi orange color retained");
        int[] rectangular = MitsubishiDotTemplate.createAbgrPixels(mitsubishi.dotWidth, mitsubishi.dotHeight);
        require(rectangular.length == 24 * 29, "rectangular mask matches LED dimensions");
        require(rectangular[14 * 24 + 12] == 0xFF247AFA, "rectangular mask retains the original color");
        YteLiftConfigStore.remove(44L);
        require(YteLiftConfigStore.getDotMatrix(44L, mitsubishi).isEmpty(), "Mitsubishi data cleared with lift");
        System.out.println("MitsubishiDotMatrixCheck passed");
    }

    private static void checkLeadingOne(LiftDotMatrixProfile profile) {
        Map<String, String> font = Collections.emptyMap();
        String one = LiftDotFont.glyph(font, 5, '1', profile);
        for (int value = 10; value <= 19; value++) {
            String label = Integer.toString(value);
            String units = LiftDotFont.glyph(font, 5, label.charAt(1), profile);
            String bits = LiftDotMatrix.pattern(label, font, profile);
            for (int row = 0; row < 7; row++) {
                String expected = value == 11
                        ? one.substring(row * 5, row * 5 + 5) + "0" + units.substring(row * 5, row * 5 + 5)
                        : one.substring(row * 5, row * 5 + 5) + units.substring(row * 5, row * 5 + 5) + "0";
                require(bits.substring(row * 11, row * 11 + 11).equals(expected), "narrow units positioning for " + value);
            }
            require(profile.generatedCenterOffset(label) == 0, "display anchor stays fixed for " + value);
        }
        Map<String, String> filled = new LinkedHashMap<>();
        for (char c : new char[]{'0', '1', '2'}) filled.put(LiftDotFont.key(5, c), repeat('1', 35));
        for (int row = 0; row < 7; row++) {
            require(LiftDotMatrix.pattern("10", filled, profile).substring(row * 11, row * 11 + 11)
                    .equals("11111111110"), "edited glyphs follow narrow layout without cropping");
            require(LiftDotMatrix.pattern("20", filled, profile).substring(row * 11, row * 11 + 11)
                    .equals("11111011111"), "20 uses full-width normal layout");
            require(LiftDotMatrix.pattern("11", filled, profile).substring(row * 11, row * 11 + 11)
                    .equals("11111011111"), "11 composes both offsets without moving the display anchor");
            require(LiftDotMatrix.pattern("10", filled, LiftDotMatrixProfile.PAFC).substring(row * 11, row * 11 + 11)
                    .equals("11111011111"), "Hitachi keeps normal spacing for 10");
        }
    }

    private static void checkUnitsOne(LiftDotMatrixProfile profile) {
        Map<String, String> font = Collections.emptyMap();
        String one = LiftDotFont.glyph(font, 5, '1', profile);
        for (char prefix : "023456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-+".toCharArray()) {
            String label = prefix + "1";
            String first = LiftDotFont.glyph(font, 5, prefix, profile);
            String pattern = LiftDotMatrix.pattern(label, font, profile);
            for (int row = 0; row < 7; row++) {
                String expected = first.substring(row * 5, row * 5 + 5) + "00" + one.substring(row * 5, row * 5 + 4);
                require(pattern.substring(row * 11, row * 11 + 11).equals(expected), "units 1 moves right for " + label);
            }
            require(profile.generatedCenterOffset(label) == 0, "units 1 leaves display anchor fixed for " + label);
        }
        Map<String, String> wide = new LinkedHashMap<>();
        wide.put(LiftDotFont.key(5, '1'), repeat('1', 35));
        wide.put(LiftDotFont.key(5, '2'), repeat('0', 35));
        String clipped = LiftDotMatrix.pattern("21", wide, profile);
        require(clipped.length() == 77, "wide custom 1 stays in canvas");
        for (int row = 0; row < 7; row++) {
            require(clipped.substring(row * 11, row * 11 + 11).equals("00000001111"), "wide 1 clipped per row without spill");
        }
        String hitachi = LiftDotMatrix.pattern("21", wide, LiftDotMatrixProfile.PAFC);
        require(hitachi.substring(0, 11).equals("00000011111"), "Hitachi units 1 unchanged");
    }

    private static void checkShanghaiTowerAlignment(LiftDotMatrixProfile profile) {
        require(LiftDotFont.glyph(Collections.emptyMap(), 5, '1', profile)
                .equals("00100/01100/00100/00100/00100/00100/00100".replace("/", "")),
                "default one uses Shanghai Tower's centered single/leading-one font");
        for (String model : new String[]{"MitsubishiButtonSHT", "MitsubishiNexWayButton1", "MitsubishiNexWayButton2", "MitsubishiGPS3Button1"}) {
            String one = LiftDotMatrix.pattern("1", Collections.emptyMap(), profile, model);
            String ten = LiftDotMatrix.pattern("10", Collections.emptyMap(), profile, model);
            String twentyOne = LiftDotMatrix.pattern("21", Collections.emptyMap(), profile, model);
            require(one.substring(0, 11).equals("00000100000") && one.substring(11, 22).equals("00001100000"),
                    "single one matches reference P3: " + model);
            require(ten.substring(0, 11).equals("00100011100") && ten.substring(11, 22).equals("01100100010"),
                    "leading one and zero match reference P4: " + model);
            require(twentyOne.substring(0, 11).equals("01110000010") && twentyOne.substring(11, 22).equals("10001000110"),
                    "units one matches reference P5: " + model);
        }
        require(LiftDotFont.glyph(Collections.emptyMap(), 3, '1', profile).equals("010110010010010010010"),
                "three-character compact font unchanged");
    }

    private static String repeat(char value, int length) {
        char[] chars = new char[length];
        java.util.Arrays.fill(chars, value);
        return new String(chars);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
