package top.xfunny.mod.lift;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Packaged defaults are separate from saved elevator overrides. */
public final class DotFontPresets {
    private static final Map<String, Map<String, String>> CACHE = new ConcurrentHashMap<>();
    private DotFontPresets() { }

    private static Map<String, String> load(String file, int rows) {
        return CACHE.computeIfAbsent(rows + "/" + file, ignored -> {
            try (InputStream input = DotFontPresets.class.getResourceAsStream("/assets/yte/font/dot_presets/" + file + ".txt")) {
                if (input == null) return Collections.emptyMap();
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) bytes.write(buffer, 0, count);
                return Collections.unmodifiableMap(LiftDotFont.decode(new String(bytes.toByteArray(), StandardCharsets.UTF_8), rows));
            } catch (IOException exception) { throw new IllegalStateException("Unable to load dot font preset " + file, exception); }
        });
    }

    public static String glyph(LiftDotMatrixProfile profile, String model, int width, char character) {
        String key = LiftDotFont.key(width, character);
        String normalizedModel = ScopedDotFonts.model(model);
        if (normalizedModel.matches("[A-Za-z][A-Za-z0-9_]{0,79}")) {
            String exact = load(normalizedModel, profile.rows).get(key);
            if (exact != null) return exact;
        }
        if (profile == LiftDotMatrixProfile.PAFC) {
            return load(normalizedModel.equals("HitachiButtonPAFC") ? "hitachi_pafc" : "hitachi_standard", profile.rows).get(key);
        }
        return null;
    }

}
