package top.xfunny.mod.lift;

import java.util.LinkedHashMap;
import java.util.Map;

/** Independent normal and compact glyphs; compact glyphs are never sampled from normal ones. */
public final class LiftDotFont {
    public static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-+?";
    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();

    static {
        add('0', "01110/10001/10011/10101/11001/10001/01110", "111/101/101/101/101/101/111");
        add('1', "00100/01100/00100/00100/00100/00100/01110", "010/110/010/010/010/010/111");
        add('2', "01110/10001/00001/00010/00100/01000/11111", "111/001/001/111/100/100/111");
        add('3', "11110/00001/00001/01110/00001/00001/11110", "111/001/001/111/001/001/111");
        add('4', "00010/00110/01010/10010/11111/00010/00010", "101/101/101/111/001/001/001");
        add('5', "11111/10000/10000/11110/00001/00001/11110", "111/100/100/111/001/001/111");
        add('6', "01110/10000/10000/11110/10001/10001/01110", "111/100/100/111/101/101/111");
        add('7', "11111/00001/00010/00100/01000/01000/01000", "111/001/001/010/010/010/010");
        add('8', "01110/10001/10001/01110/10001/10001/01110", "111/101/101/111/101/101/111");
        add('9', "01110/10001/10001/01111/00001/00001/01110", "111/101/101/111/001/001/111");
        add('A', "01110/10001/10001/11111/10001/10001/10001", "010/101/101/111/101/101/101");
        add('B', "11110/10001/10001/11110/10001/10001/11110", "110/101/101/110/101/101/110");
        add('C', "01111/10000/10000/10000/10000/10000/01111", "011/100/100/100/100/100/011");
        add('D', "11110/10001/10001/10001/10001/10001/11110", "110/101/101/101/101/101/110");
        add('E', "11111/10000/10000/11110/10000/10000/11111", "111/100/100/110/100/100/111");
        add('F', "11111/10000/10000/11110/10000/10000/10000", "111/100/100/110/100/100/100");
        add('G', "01110/10001/10000/10111/10001/10001/01110", "011/100/100/101/101/101/011");
        add('H', "10001/10001/10001/11111/10001/10001/10001", "101/101/101/111/101/101/101");
        add('I', "01110/00100/00100/00100/00100/00100/01110", "111/010/010/010/010/010/111");
        add('J', "00111/00010/00010/00010/10010/10010/01100", "001/001/001/001/101/101/010");
        add('K', "10001/10010/10100/11000/10100/10010/10001", "101/101/110/100/110/101/101");
        add('L', "10000/10000/10000/10000/10000/10000/11111", "100/100/100/100/100/100/111");
        add('M', "10001/11011/10101/10101/10001/10001/10001", "101/111/111/101/101/101/101");
        add('N', "10001/11001/10101/10011/10001/10001/10001", "101/111/111/111/101/101/101");
        add('O', "01110/10001/10001/10001/10001/10001/01110", "111/101/101/101/101/101/111");
        add('P', "11110/10001/10001/11110/10000/10000/10000", "110/101/101/110/100/100/100");
        add('Q', "01110/10001/10001/10001/10101/10010/01101", "010/101/101/101/101/111/011");
        add('R', "11110/10001/10001/11110/10100/10010/10001", "110/101/101/110/101/101/101");
        add('S', "01111/10000/10000/01110/00001/00001/11110", "011/100/100/010/001/001/110");
        add('T', "11111/00100/00100/00100/00100/00100/00100", "111/010/010/010/010/010/010");
        add('U', "10001/10001/10001/10001/10001/10001/01110", "101/101/101/101/101/101/111");
        add('V', "10001/10001/10001/10001/10001/01010/00100", "101/101/101/101/101/101/010");
        add('W', "10001/10001/10001/10101/10101/11011/10001", "101/101/101/101/111/111/101");
        add('X', "10001/10001/01010/00100/01010/10001/10001", "101/101/101/010/101/101/101");
        add('Y', "10001/10001/01010/00100/00100/00100/00100", "101/101/101/010/010/010/010");
        add('Z', "11111/00001/00010/00100/01000/10000/11111", "111/001/001/010/100/100/111");
        add('-', "00000/00000/00000/11111/00000/00000/00000", "000/000/000/111/000/000/000");
        add('+', "00000/00100/00100/11111/00100/00100/00000", "000/010/010/111/010/010/000");
        add('?', "11111/00001/00010/00100/00100/00000/00100", "111/001/001/010/010/000/010");
    }

    private LiftDotFont() { }

    private static final class MitsubishiDefaults {
        private static final Map<String, String> GLYPHS = load();
        private static Map<String, String> load() {
            try (java.io.InputStream input = LiftDotFont.class.getResourceAsStream(
                    "/assets/yte/font/mitsubishi_c730n_dot_font.txt")) {
                if (input == null) throw new java.io.IOException("Missing Mitsubishi dot font");
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int length;
                while ((length = input.read(buffer)) != -1) bytes.write(buffer, 0, length);
                return decode(new String(bytes.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("Unable to load Mitsubishi dot font", exception);
            }
        }
    }

    private static void add(char character, String normal, String compact) {
        DEFAULTS.put(key(5, character), normal.replace("/", ""));
        DEFAULTS.put(key(3, character), compact.replace("/", ""));
    }

    public static String key(int width, char character) {
        return width + ":" + (int) Character.toUpperCase(character);
    }

    public static boolean isValidEntry(String key, String bits) {
        return isValidEntry(key, bits, 7);
    }

    public static boolean isValidEntry(String key, String bits, int rows) {
        if (key == null || !key.matches("(3|5|7|10):[0-9]{1,5}")) return false;
        int separator = key.indexOf(':');
        int character = Integer.parseInt(key.substring(separator + 1));
        int width = Integer.parseInt(key.substring(0, separator));
        return character <= Character.MAX_VALUE && CHARACTERS.indexOf((char) character) >= 0
                && bits != null && bits.length() == width * rows && bits.matches("[01]+");
    }

    public static String glyph(Map<String, String> overrides, int width, char character) {
        return glyph(overrides, width, character, LiftDotMatrixProfile.PAFC);
    }

    public static String glyph(Map<String, String> overrides, int width, char character, LiftDotMatrixProfile profile) {
        return glyph(overrides, width, character, profile, ScopedDotFonts.legacyOwner(profile));
    }

    public static String glyph(Map<String, String> overrides, int width, char character, LiftDotMatrixProfile profile, String model) {
        String key = key(width, character);
        String bits = overrides.get(key);
        if (isValidEntry(key, bits, profile.rows)) return bits;
        String preset = DotFontPresets.glyph(profile, model, width, character);
        if (preset != null) return preset;
        if (profile == LiftDotMatrixProfile.HITACHI_MODERN || profile == LiftDotMatrixProfile.RYODEN) {
            String original = AdditionalDefaults.GLYPHS.get(profile.name() + "/" + key);
            if (original != null) return original;
            if (profile.rows != 7) return new String(new char[width * profile.rows]).replace('\0', '0');
        }
        if (profile == LiftDotMatrixProfile.MITSUBISHI_C730N) {
            String original = MitsubishiDefaults.GLYPHS.get(key);
            if (original != null) return original;
        }
        return DEFAULTS.getOrDefault(key, DEFAULTS.get(key(width, '?')));
    }

    public static Map<String, String> decode(String data) {
        return decode(data, 7);
    }

    public static Map<String, String> decode(String data, int rows) {
        Map<String, String> glyphs = new LinkedHashMap<>();
        if (data == null || data.length() > (rows == 7 ? 131072 : 1048576)) return glyphs;
        for (String entry : data.split(";")) {
            entry = entry.trim();
            int separator = entry.indexOf('=');
            if (!entry.startsWith("g") || separator < 2) continue;
            String key = entry.substring(1, separator), bits = entry.substring(separator + 1);
            if (isValidEntry(key, bits, rows)) glyphs.put(key, bits);
        }
        return glyphs;
    }

    public static String encode(Map<String, String> glyphs) {
        return encode(glyphs, 7);
    }

    public static String encode(Map<String, String> glyphs, int rows) {
        StringBuilder result = new StringBuilder();
        glyphs.forEach((key, bits) -> {
            if (isValidEntry(key, bits, rows)) result.append('g').append(key).append('=').append(bits).append(';');
        });
        return result.toString();
    }

    public static String normalize(String data) {
        return normalize(data, LiftDotMatrix.WIDTH);
    }

    public static String normalize(String data, int columns) {
        return LiftDotMatrix.encode(LiftDotMatrix.decode(data, columns), columns) + encode(decode(data));
    }

    public static String normalize(String data, LiftDotMatrixProfile profile) {
        return LiftDotMatrix.encode(LiftDotMatrix.decode(data, profile.columns, profile.rows), profile.columns, profile.rows)
                + encode(decode(data, profile.rows), profile.rows);
    }

    private static final class AdditionalDefaults {
        private static final Map<String, String> GLYPHS = load();
        private static Map<String, String> load() {
            java.util.Properties source = new java.util.Properties();
            try (java.io.InputStream input = LiftDotFont.class.getResourceAsStream("/assets/yte/font/additional_dot_fonts.properties")) {
                if (input == null) throw new java.io.IOException("Missing dot font presets");
                source.load(input);
            } catch (java.io.IOException exception) { throw new IllegalStateException(exception); }
            Map<String, String> result = new LinkedHashMap<>();
            source.forEach((key, value) -> result.put(key.toString(), value.toString()));
            return result;
        }
    }
}
