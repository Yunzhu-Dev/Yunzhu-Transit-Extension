import java.awt.Font;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Apply the same default 1 used by Shanghai Tower's single/leading-one fonts. */
public final class UpdateMitsubishiDefaultOne {
    public static void main(String[] args) throws Exception {
        Path fonts = Path.of("fabric/src/main/resources/assets/yte/font");
        Font font;
        try (java.io.InputStream input = Files.newInputStream(fonts.resolve("mitsubishi_modern_v3_1.ttf"))) {
            font = Font.createFont(Font.TRUETYPE_FONT, input).deriveFont(1000F);
        }
        Shape shape = font.createGlyphVector(new FontRenderContext(null, false, false), "1").getGlyphOutline(0);
        StringBuilder bits = new StringBuilder();
        for (int row = 0; row < 7; row++) for (int column = 0; column < 5; column++) {
            bits.append(shape.contains(11.71875 + column * 125 + 50.3, -862.3125 + row * 125 + 50.3) ? '1' : '0');
        }
        Path file = fonts.resolve("mitsubishi_c730n_dot_font.txt");
        String original = Files.readString(file, StandardCharsets.UTF_8);
        String updated = original.replaceFirst("g5:49=[01]{35};", "g5:49=" + bits + ";");
        Files.writeString(file, updated, StandardCharsets.UTF_8);
        System.out.println("Mitsubishi default 5x7 one: " + bits);
    }
}
