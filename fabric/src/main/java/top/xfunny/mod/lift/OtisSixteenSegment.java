package top.xfunny.mod.lift;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Original OTIS Series 3 geometry and masks extracted from the bundled font. */
public final class OtisSixteenSegment {
    public static final int COUNT = 16;
    public static final int SLOTS = 2;
    public static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-+?";
    private static final Properties SOURCE = load();
    public static final double LEFT = number("left");
    public static final double TOP = number("top");
    public static final double WIDTH = number("width");
    public static final double HEIGHT = number("height");

    private OtisSixteenSegment() { }

    private static Properties load() {
        try (InputStream input = OtisSixteenSegment.class.getResourceAsStream(
                "/assets/yte/font/otis_series_3_segments.properties")) {
            if (input == null) throw new IOException("Missing original OTIS segment geometry");
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load OTIS segment geometry", exception);
        }
    }

    private static double number(String key) { return Double.parseDouble(SOURCE.getProperty(key)); }

    public static int defaultMask(char character) {
        if (character == ' ') return 0;
        return Integer.parseInt(SOURCE.getProperty("glyph." + (int) Character.toUpperCase(character),
                SOURCE.getProperty("glyph.63")));
    }

    public static double[] polygon(int segment) {
        if (segment < 0 || segment >= COUNT) throw new IllegalArgumentException("Invalid segment");
        String[] coordinates = SOURCE.getProperty("segment." + segment).split(",");
        double[] result = new double[coordinates.length];
        for (int i = 0; i < coordinates.length; i++) result[i] = Double.parseDouble(coordinates[i]);
        return result;
    }

    public static String label(String text) {
        String normalized = text == null ? "" : text.trim().toUpperCase(java.util.Locale.ROOT);
        return normalized.substring(0, Math.min(8, normalized.length()));
    }
}
