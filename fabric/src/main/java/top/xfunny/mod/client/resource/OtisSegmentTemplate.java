package top.xfunny.mod.client.resource;

import org.mtr.mapping.holder.NativeImage;
import org.mtr.mapping.holder.NativeImageFormat;
import org.mtr.mapping.mapper.GuiDrawing;
import top.xfunny.mod.lift.OtisSixteenSegment;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Exact original segment polygons are shared by hit testing, preview and rendering. */
public final class OtisSegmentTemplate {
    private static final int PREVIEW_WIDTH = 192;
    private static final int PREVIEW_HEIGHT = 264;
    private static final Path2D.Double[] SHAPES = new Path2D.Double[16];
    private static final List<int[]>[] SPANS = createSpans();

    private OtisSegmentTemplate() { }

    @SuppressWarnings("unchecked")
    private static List<int[]>[] createSpans() {
        List<int[]>[] spans = new List[16];
        for (int segment = 0; segment < 16; segment++) {
            double[] polygon = OtisSixteenSegment.polygon(segment);
            Path2D.Double path = new Path2D.Double();
            path.moveTo(polygon[0], polygon[1]);
            for (int i = 2; i < polygon.length; i += 2) path.lineTo(polygon[i], polygon[i + 1]);
            path.closePath();
            SHAPES[segment] = path;
            BufferedImage image = new BufferedImage(PREVIEW_WIDTH, PREVIEW_HEIGHT, BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setColor(Color.WHITE);
                graphics.scale(PREVIEW_WIDTH / OtisSixteenSegment.WIDTH, PREVIEW_HEIGHT / OtisSixteenSegment.HEIGHT);
                graphics.translate(-OtisSixteenSegment.LEFT, -OtisSixteenSegment.TOP);
                graphics.fill(path);
            } finally {
                graphics.dispose();
            }
            List<int[]> rows = new ArrayList<>();
            for (int y = 0; y < PREVIEW_HEIGHT; y++) {
                int x = 0;
                while (x < PREVIEW_WIDTH) {
                    while (x < PREVIEW_WIDTH && (image.getRGB(x, y) & 0xFF) < 128) x++;
                    int start = x;
                    while (x < PREVIEW_WIDTH && (image.getRGB(x, y) & 0xFF) >= 128) x++;
                    if (x > start) rows.add(new int[]{start, y, x - start});
                }
            }
            spans[segment] = rows;
            image.flush();
        }
        return spans;
    }

    public static Shape shape(int segment) { return (Shape) SHAPES[segment].clone(); }

    /** Original font's zero advance at 1000 points, including the gap between tubes. */
    public static double tubeAdvance(double height) { return height * 590 / OtisSixteenSegment.HEIGHT; }

    public static double pairWidth(double height) {
        return tubeAdvance(height) + height * OtisSixteenSegment.WIDTH / OtisSixteenSegment.HEIGHT;
    }

    /** Encodes both the tube and segment, so dragging between matching segments remains distinct. */
    public static int hitPair(double mouseX, double mouseY, double x, double y, double height) {
        for (int tube = 0; tube < OtisSixteenSegment.SLOTS; tube++) {
            int segment = hit(mouseX, mouseY, x + tube * tubeAdvance(height), y, height);
            if (segment >= 0) return tube * OtisSixteenSegment.COUNT + segment;
        }
        return -1;
    }

    public static int hit(double mouseX, double mouseY, double x, double y, double height) {
        double scale = height / OtisSixteenSegment.HEIGHT;
        double px = (mouseX - x) / scale + OtisSixteenSegment.LEFT;
        double py = (mouseY - y) / scale + OtisSixteenSegment.TOP;
        for (int segment = 0; segment < 16; segment++) if (SHAPES[segment].contains(px, py)) return segment;
        return -1;
    }

    public static void draw(GuiDrawing drawing, int mask, double x, double y, double height,
                            int onColor, int offColor, int hover) {
        double scaleX = height * OtisSixteenSegment.WIDTH / OtisSixteenSegment.HEIGHT / PREVIEW_WIDTH;
        double scaleY = height / PREVIEW_HEIGHT;
        for (int segment = 0; segment < 16; segment++) {
            int color = (mask & (1 << segment)) != 0 ? onColor : offColor;
            if (segment == hover) color = (mask & (1 << segment)) != 0 ? 0xFFFF8888 : 0xFF775555;
            if ((color >>> 24) == 0) continue;
            for (int[] span : SPANS[segment]) {
                drawing.drawRectangle(x + span[0] * scaleX, y + span[1] * scaleY,
                        x + (span[0] + span[2]) * scaleX, y + (span[1] + 1) * scaleY, color);
            }
        }
    }

    public static NativeImage generate(int[] masks, Font font, float fontSize, int color) {
        int actualScale = Math.round((int) Math.pow(2,
                org.mtr.mod.config.Config.getClient().getDynamicTextureResolution() + 5) * 0.8F);
        Font scaled = font.deriveFont(Font.PLAIN, actualScale / 8F * fontSize);
        BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D measurement = scratch.createGraphics();
        FontMetrics metrics;
        try { measurement.setFont(scaled); metrics = measurement.getFontMetrics(); }
        finally { measurement.dispose(); scratch.flush(); }
        int width = Math.max(1, metrics.charWidth('0') * OtisSixteenSegment.SLOTS);
        int height = Math.max(1, Math.round(actualScale * 1.5F));
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(color, true));
            // Match FontResourceGenerator's centered baseline and per-character advances.
            double baseline = height / 2 - (metrics.getHeight() + 64) / 2 + metrics.getAscent() + 32;
            double factor = scaled.getSize2D() / 1000;
            int advance = 0;
            for (int i = 0; i < OtisSixteenSegment.SLOTS && i < masks.length; i++) {
                java.awt.geom.AffineTransform transform = java.awt.geom.AffineTransform.getTranslateInstance(advance, baseline);
                transform.scale(factor, factor);
                for (int segment = 0; segment < 16; segment++) {
                    if ((masks[i] & (1 << segment)) != 0) graphics.fill(transform.createTransformedShape(SHAPES[segment]));
                }
                advance += metrics.charWidth('0');
            }
        } finally { graphics.dispose(); }
        NativeImage result = new NativeImage(NativeImageFormat.getAbgrMapped(), width, height, true);
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            int argb = image.getRGB(x, y);
            result.setPixelColor(x, y, (argb & 0xFF00FF00) | ((argb >>> 16) & 0xFF) | ((argb & 0xFF) << 16));
        }
        image.flush();
        return result;
    }
}
