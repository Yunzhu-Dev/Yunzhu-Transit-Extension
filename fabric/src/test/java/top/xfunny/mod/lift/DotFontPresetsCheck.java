package top.xfunny.mod.lift;

import java.awt.Font;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.Map;

public final class DotFontPresetsCheck {
    public static void main(String[] args) {
        checkOriginal("hitachi-bxsclc5-led.ttf", 5, "HitachiVIB320ButtonDotMatrix");
        checkOriginal("hitachi-bxsclc5-led-compact.ttf", 3, "HitachiVIB320ButtonDotMatrix");
        checkOriginal("hitachi-bxsclc5-led-pafc-compact.ttf", 3, "HitachiButtonPAFC");
        require(count(glyph("HitachiVIB320ButtonDotMatrix", 3, '0')) == 12, "standard compact zero uses original twelve LEDs");
        require(count(glyph("HitachiButtonPAFC", 3, '0')) == 16, "PAFC compact zero uses original sixteen LEDs");
        require(glyph("PresetCheckFixture", 5, '1').equals(DotTestData.repeat("0", 35)), "packaged exact model preset overrides family defaults");
        String replacement = DotTestData.repeat("1", 35);
        require(LiftDotFont.glyph(Collections.singletonMap("5:49", replacement), 5, '1', LiftDotMatrixProfile.PAFC, "PresetCheckFixture").equals(replacement),
                "saved user edit overrides packaged model default");
        System.out.println("DotFontPresetsCheck passed");
    }

    private static String glyph(String model, int width, char character) {
        return LiftDotFont.glyph(Collections.emptyMap(), width, character, LiftDotMatrixProfile.PAFC, model);
    }
    private static long count(String bits) { return bits.chars().filter(c -> c == '1').count(); }

    private static void checkOriginal(String file, int width, String model) {
        try (java.io.InputStream input = DotFontPresetsCheck.class.getResourceAsStream("/assets/yte/font/" + file)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, input).deriveFont(1000F);
            for (char character : "0123456789".toCharArray()) {
                Shape outline = font.createGlyphVector(new FontRenderContext(null, false, false), String.valueOf(character)).getGlyphOutline(0);
                String bits = glyph(model, width, character);
                int lamps = 0;
                double[] coordinates = new double[6];
                java.awt.geom.Path2D.Double lamp = null;
                for (PathIterator iterator = outline.getPathIterator(null); !iterator.isDone(); iterator.next()) {
                    int type = iterator.currentSegment(coordinates);
                    if (type == PathIterator.SEG_MOVETO) { lamp = new java.awt.geom.Path2D.Double(); lamp.moveTo(coordinates[0], coordinates[1]); }
                    else if (type == PathIterator.SEG_LINETO) lamp.lineTo(coordinates[0], coordinates[1]);
                    else if (type == PathIterator.SEG_QUADTO) lamp.quadTo(coordinates[0], coordinates[1], coordinates[2], coordinates[3]);
                    else if (type == PathIterator.SEG_CUBICTO) lamp.curveTo(coordinates[0], coordinates[1], coordinates[2], coordinates[3], coordinates[4], coordinates[5]);
                    else {
                        Rectangle2D bounds = lamp.getBounds2D();
                        int column = (int) Math.round((bounds.getCenterX() - 50.5) / 112.3);
                        int row = (int) Math.round((bounds.getCenterY() + 774.421875 - 50.5) / 112.3);
                        require(column >= 0 && column < width && row >= 0 && row < 7, "original lamp fits " + file + " " + character);
                        require(bits.charAt(row * width + column) == '1', "preset preserves original lamp: " + file + " " + character);
                        lamps++;
                    }
                }
                require(count(bits) == lamps, "preset has no extra or missing lamps: " + file + " " + character);
            }
        } catch (Exception exception) { throw new AssertionError("Unable to compare original " + file, exception); }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
