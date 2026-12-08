package top.xfunny.mod.client.resource;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Reuses the original Mitsubishi font LED silhouette, including its alpha. */
public final class MitsubishiDotTemplate {
    public static final int SIZE = 72;
    private static final BufferedImage TEMPLATE = load();
    private static final List<Span> SPANS = createSpans();

    private MitsubishiDotTemplate() { }

    private static BufferedImage load() {
        try (InputStream stream = MitsubishiDotTemplate.class.getResourceAsStream(
                "/assets/yte/textures/block/mitsubishi_c730n_dot.png")) {
            if (stream == null) throw new IOException("Missing Mitsubishi dot texture");
            BufferedImage arrow = ImageIO.read(stream);
            // Mask sampled from the original Mitsubishi modern font.
            BufferedImage dot = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            dot.setRGB(0, 0, SIZE, SIZE, arrow.getRGB(0, 0, SIZE, SIZE, null, 0, SIZE), 0, SIZE);
            return dot;
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to load the original Mitsubishi dot template", exception);
        }
    }

    public static int getAlpha(int x, int y) {
        return TEMPLATE.getRGB(x, y) >>> 24;
    }

    public static List<Span> getSpans() { return SPANS; }

    private static List<Span> createSpans() {
        List<Span> spans = new ArrayList<>();
        for (int y = 0; y < SIZE; y++) {
            int x = 0;
            while (x < SIZE) {
                int start = x, alpha = getAlpha(x++, y);
                while (x < SIZE && getAlpha(x, y) == alpha) x++;
                if (alpha != 0) spans.add(new Span(start, y, x - start, alpha));
            }
        }
        return Collections.unmodifiableList(spans);
    }

    public static final class Span {
        public final int x, y, width, alpha;

        private Span(int x, int y, int width, int alpha) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.alpha = alpha;
        }
    }

    public static int[] createAbgrPixels(int size) {
        return createAbgrPixels(size, size);
    }

    public static int[] createAbgrPixels(int width, int height) {
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setComposite(AlphaComposite.Src);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.drawImage(TEMPLATE, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        int[] pixels = scaled.getRGB(0, 0, width, height, null, 0, width);
        for (int i = 0; i < pixels.length; i++) {
            int alpha = pixels[i] >>> 24;
            pixels[i] = alpha == 0 ? 0 : (alpha << 24) | 0x247AFA;
        }
        return pixels;
    }
}
