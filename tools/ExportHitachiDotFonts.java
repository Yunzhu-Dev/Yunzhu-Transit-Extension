import java.awt.Font;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Run from repository root with JDK 17: java tools/ExportHitachiDotFonts.java */
public final class ExportHitachiDotFonts {
    private static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-+?";
    private static final Path FONTS = Path.of("fabric/src/main/resources/assets/yte/font");

    public static void main(String[] args) throws Exception {
        Path output = FONTS.resolve("dot_presets");
        Files.createDirectories(output);
        String normal = extract("hitachi-bxsclc5-led.ttf", 5);
        Files.writeString(output.resolve("hitachi_standard.txt"),
                "# Original Hitachi BXSCLC5 normal and standard compact fonts;\n" + normal
                        + extract("hitachi-bxsclc5-led-compact.ttf", 3), StandardCharsets.UTF_8);
        Files.writeString(output.resolve("hitachi_pafc.txt"),
                "# Original Hitachi BXSCLC5 normal and PAFC compact fonts;\n" + normal
                        + extract("hitachi-bxsclc5-led-pafc-compact.ttf", 3), StandardCharsets.UTF_8);
        System.out.println("Exported separate Hitachi standard and PAFC defaults");
    }

    private static String extract(String file, int width) throws Exception {
        Font font;
        try (java.io.InputStream input = Files.newInputStream(FONTS.resolve(file))) {
            font = Font.createFont(Font.TRUETYPE_FONT, input).deriveFont(1000F);
        }
        FontRenderContext context = new FontRenderContext(null, false, false);
        StringBuilder result = new StringBuilder();
        // Original LED centers: 112.3 point pitch, about 101 points per lamp.
        for (char character : CHARACTERS.toCharArray()) {
            if (!font.canDisplay(character)) continue;
            Shape shape = font.createGlyphVector(context, String.valueOf(character)).getGlyphOutline(0);
            result.append('g').append(width).append(':').append((int) character).append('=');
            for (int row = 0; row < 7; row++) for (int column = 0; column < width; column++) {
                result.append(shape.contains(column * 112.3 + 50.5, -774.421875 + row * 112.3 + 50.5) ? '1' : '0');
            }
            result.append(";\n");
        }
        return result.toString();
    }
}
