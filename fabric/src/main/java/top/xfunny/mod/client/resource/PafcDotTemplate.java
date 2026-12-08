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

/** Reuses a complete, upright LED from the original arrow, including its alpha. */
public final class PafcDotTemplate {
    public static final int SIZE = 36;
    private static final BufferedImage TEMPLATE = load();
    private static final List<Span> SPANS = createSpans();

    private PafcDotTemplate() { }

    private static BufferedImage load() {
        try (InputStream stream = PafcDotTemplate.class.getResourceAsStream(
                "/assets/yte/textures/block/hitachi_bxsclc5_arrow.png")) {
            if (stream == null) throw new IOException("Missing PAFC arrow texture");
            BufferedImage arrow = ImageIO.read(stream);
            // Last LED on the straight shaft: x=72..107, y=200..235.
            BufferedImage dot = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            dot.setRGB(0, 0, SIZE, SIZE, arrow.getRGB(72, 200, SIZE, SIZE, null, 0, SIZE), 0, SIZE);
            return dot;
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to load the original PAFC dot template", exception);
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
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setComposite(AlphaComposite.Src);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.drawImage(TEMPLATE, 0, 0, size, size, null);
        } finally {
            graphics.dispose();
        }
        int[] pixels = scaled.getRGB(0, 0, size, size, null, 0, size);
        for (int i = 0; i < pixels.length; i++) {
            int alpha = pixels[i] >>> 24;
            pixels[i] = alpha == 0 ? 0 : (alpha << 24) | 0x0048FF;
        }
        return pixels;
    }
}
