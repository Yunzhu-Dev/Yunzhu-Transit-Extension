package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.client.resource.OtisSegmentTemplate;
import top.xfunny.mod.config.YteLiftConfigStore;

import java.awt.Font;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class OtisSegmentCheck {
    public static void main(String[] args) {
        require(Integer.bitCount(OtisSixteenSegment.defaultMask('0')) == 8, "original zero uses eight split outer segments");
        require(Integer.bitCount(OtisSixteenSegment.defaultMask('1')) == 2, "original one uses the right vertical pair");
        require(Integer.bitCount(OtisSixteenSegment.defaultMask('8')) == 10, "original eight adds the split middle pair");
        checkOriginalFont();
        checkHitTesting();
        Map<Character, Integer> font = new LinkedHashMap<>();
        font.put('1', 0);
        font.put('B', 0x8000);
        Map<Long, int[]> floors = new LinkedHashMap<>();
        floors.put(Long.MIN_VALUE, new int[]{0, 65535});
        String encoded = OtisSegmentConfig.encode(font, floors);
        OtisSegmentConfig data = new OtisSegmentConfig(encoded);
        require(data.glyph('1') == 0 && data.glyph('B') == 0x8000, "blank and high-bit glyphs retained");
        require(data.pattern("B1", Long.MIN_VALUE)[1] == 65535, "all sixteen segments can be overridden");
        require(data.pattern("B12", Long.MIN_VALUE).length == 2 && data.pattern("B12", Long.MIN_VALUE)[1] == 65535,
                "longer floor names keep exactly two manually drawn tubes");
        require(OtisSegmentConfig.EMPTY.pattern("1", 0).length == 2
                && OtisSegmentConfig.EMPTY.pattern("1", 0)[0] == 0
                && OtisSegmentConfig.EMPTY.pattern("1", 0)[1] == OtisSixteenSegment.defaultMask('1'), "single character right-aligned to two physical tubes");
        require(OtisSegmentConfig.EMPTY.pattern("B1", 0)[0] == OtisSixteenSegment.defaultMask('B'), "two-character automatic font still works");
        for (String label : new String[]{"100", "115", "B12", "12345678"}) {
            int[] masks = OtisSegmentConfig.EMPTY.pattern(label, 0);
            require(masks.length == 2 && masks[0] == OtisSixteenSegment.defaultMask(label.charAt(0))
                    && masks[1] == OtisSixteenSegment.defaultMask(label.charAt(1)), "long label starts with first two characters: " + label);
        }
        require(data.pattern("115", Long.MIN_VALUE)[0] == 0 && data.pattern("115", Long.MIN_VALUE)[1] == 65535,
                "hand-drawn two-tube pattern takes precedence over prefix fallback");
        OtisSegmentConfig oldThreeSlots = new OtisSegmentConfig("f123=1,2,4;");
        require(oldThreeSlots.pattern("123", 123).length == 2 && oldThreeSlots.pattern("123", 123)[0] == 1
                && oldThreeSlots.pattern("123", 123)[1] == 2, "legacy data preserves first two tube drawings without third slot");
        require(oldThreeSlots.serialize().equals("f123=1,2;"), "legacy extra slot not persisted");
        require(new OtisSegmentConfig("f123=7;").serialize().equals("f123=0,7;"), "legacy single-character drawing right-aligned");
        data.floorDrawings().get(Long.MIN_VALUE)[1] = 0;
        require(data.pattern("B1", Long.MIN_VALUE)[1] == 65535, "draft edits cannot mutate shared floor data");
        require(OtisSegmentConfig.normalize(encoded).equals(encoded), "normalization is stable");
        OtisSegmentConfig malformed = new OtisSegmentConfig("g49=-1;g50=65536;f1=oops;f2=1,;f3=-1;f4=65536;g49=0;");
        require(malformed.glyphs().size() == 1 && malformed.glyph('1') == 0 && malformed.floorDrawings().isEmpty(), "malformed masks rejected");
        YteLiftConfig config = new YteLiftConfig(45L);
        config.setSpeed(3.5);
        config.setPafcDotMatrix("g5:49=00000000000000000000000000000000000;");
        config.setDotMatrix(LiftDotMatrixProfile.MITSUBISHI_C730N, "g3:49=111111111111111111111;");
        config.setOtisSeries3Segments(encoded);
        YteLiftConfig restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        require(restored.getOtisSeries3Segments().equals(encoded), "sixteen-segment data survives config serialization");
        require(restored.getPafcDotMatrix().equals(config.getPafcDotMatrix()), "Hitachi data retained");
        require(restored.getDotMatrix(LiftDotMatrixProfile.MITSUBISHI_C730N).equals(config.getDotMatrix(LiftDotMatrixProfile.MITSUBISHI_C730N)), "Mitsubishi data retained");
        require(restored.getSpeed() == 3.5, "lift speed retained");
        YteLiftConfigStore.put(restored);
        require(YteLiftConfigStore.getOtisSegmentConfig(45L).pattern("B1", Long.MIN_VALUE)[1] == 65535, "client store applies floor overrides");
        require(YteLiftConfigStore.getOtisSegmentConfig(45L).pattern("B1", 0)[1] == 0, "other floors use edited font");
        YteLiftConfigStore.remove(45L);
        require(YteLiftConfigStore.getOtisSegmentConfig(45L).serialize().isEmpty(), "segment store clears with lift");
        org.mtr.libraries.com.google.gson.JsonObject legacy = Utilities.getJsonObjectFromData(config);
        legacy.remove("otis_series_3_segments");
        require(new YteLiftConfig(new JsonReader(legacy)).getOtisSeries3Segments().isEmpty(), "older configs load with original font");
        System.out.println("OtisSegmentCheck passed");
    }

    private static void checkOriginalFont() {
        try (InputStream stream = OtisSegmentCheck.class.getResourceAsStream("/assets/yte/font/otis_series_3.ttf")) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(1000F);
            FontRenderContext context = new FontRenderContext(null, false, false);
            require(Math.abs(OtisSegmentTemplate.tubeAdvance(OtisSixteenSegment.HEIGHT)
                    - font.createGlyphVector(context, "0").getGlyphMetrics(0).getAdvanceX()) < 0.001,
                    "paired editor uses original font's tube spacing");
            for (char c : OtisSixteenSegment.CHARACTERS.toCharArray()) {
                int mask = OtisSixteenSegment.defaultMask(c);
                Area composed = new Area();
                for (int segment = 0; segment < 16; segment++) {
                    if ((mask & (1 << segment)) != 0) composed.add(new Area(OtisSegmentTemplate.shape(segment)));
                }
                Shape original = font.createGlyphVector(context, String.valueOf(c)).getGlyphOutline(0);
                int errors = 0, samples = 0;
                for (double y = -778; y < 10; y += 9) for (double x = 2; x < 600; x += 9) {
                    if (original.contains(x, y) != composed.contains(x, y)) errors++;
                    samples++;
                }
                require(errors <= Math.max(3, samples / 1000), "segment composition matches original glyph " + c);
            }
        } catch (Exception exception) { throw new AssertionError("Unable to compare original font", exception); }
    }

    private static void checkHitTesting() {
        for (int segment = 0; segment < 16; segment++) {
            Shape shape = OtisSegmentTemplate.shape(segment);
            Rectangle2D bounds = shape.getBounds2D();
            boolean checked = false;
            for (double y = bounds.getMinY() + 1; y < bounds.getMaxY() && !checked; y += 3) {
                for (double x = bounds.getMinX() + 1; x < bounds.getMaxX(); x += 3) {
                    if (shape.contains(x, y)) {
                        double scale = 150 / OtisSixteenSegment.HEIGHT;
                        require(OtisSegmentTemplate.hit(20 + (x - OtisSixteenSegment.LEFT) * scale,
                                30 + (y - OtisSixteenSegment.TOP) * scale, 20, 30, 150) == segment,
                                "click reaches segment " + segment);
                        for (int tube = 0; tube < OtisSixteenSegment.SLOTS; tube++) {
                            require(OtisSegmentTemplate.hitPair(20 + tube * OtisSegmentTemplate.tubeAdvance(150)
                                            + (x - OtisSixteenSegment.LEFT) * scale,
                                    30 + (y - OtisSixteenSegment.TOP) * scale, 20, 30, 150)
                                            == tube * OtisSixteenSegment.COUNT + segment,
                                    "paired click distinguishes tube " + tube + " segment " + segment);
                        }
                        checked = true;
                        break;
                    }
                }
            }
            require(checked, "segment has a clickable interior " + segment);
        }
        require(OtisSegmentTemplate.hit(-100, -100, 20, 30, 150) == -1, "outside click ignored");
        require(OtisSegmentTemplate.hitPair(-100, -100, 20, 30, 150) == -1, "outside paired click ignored");
        double tubeWidth = 150 * OtisSixteenSegment.WIDTH / OtisSixteenSegment.HEIGHT;
        require(OtisSegmentTemplate.hitPair(20 + (tubeWidth + OtisSegmentTemplate.tubeAdvance(150)) / 2,
                100, 20, 30, 150) == -1, "gap between tubes is not editable");
        require(Math.abs(OtisSegmentTemplate.pairWidth(150) - tubeWidth
                - OtisSegmentTemplate.tubeAdvance(150)) < 0.001, "pair centers its full visible geometry");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
