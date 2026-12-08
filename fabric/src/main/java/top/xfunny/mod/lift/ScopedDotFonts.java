package top.xfunny.mod.lift;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Per-model glyph overrides; an explicit empty entry means use the original preset. */
public final class ScopedDotFonts {
    private ScopedDotFonts() { }

    public static String model(String name) { return name.replaceFirst("(Odd|Even)$", ""); }

    public static String key(LiftDotMatrixProfile profile, String model) { return profile.name() + "/" + model(model); }

    public static String legacyOwner(LiftDotMatrixProfile profile) {
        switch (profile) {
            case PAFC: return "HitachiButtonPAFC";
            case MITSUBISHI_C730N: return "MitsubishiNexWayButton2";
            case HITACHI_MODERN: return "HitachiB85Button2";
            default: return "";
        }
    }

    private static LiftDotMatrixProfile profile(String key) {
        if (key == null || !key.matches("[A-Z0-9_]+/[A-Za-z][A-Za-z0-9_]{0,79}")) throw new IllegalArgumentException("Invalid font scope");
        return LiftDotMatrixProfile.valueOf(key.substring(0, key.indexOf('/')));
    }

    public static Map<String, String> decode(String data) {
        Map<String, String> result = new LinkedHashMap<>();
        if (data == null || data.length() > 1048576) return result;
        for (String entry : data.split("\\|")) {
            int separator = entry.indexOf(':');
            if (separator < 1) continue;
            String key = entry.substring(0, separator);
            try {
                LiftDotMatrixProfile profile = profile(key);
                String font = new String(Base64.getDecoder().decode(entry.substring(separator + 1)), StandardCharsets.UTF_8);
                result.put(key, LiftDotFont.encode(LiftDotFont.decode(font, profile.rows), profile.rows));
            } catch (IllegalArgumentException ignored) { }
            if (result.size() >= 128) break;
        }
        return result;
    }

    public static String encode(Map<String, String> entries) {
        StringBuilder result = new StringBuilder();
        entries.entrySet().stream().sorted(Map.Entry.comparingByKey()).limit(128).forEach(entry -> {
            try {
                LiftDotMatrixProfile profile = profile(entry.getKey());
                String font = LiftDotFont.encode(LiftDotFont.decode(entry.getValue(), profile.rows), profile.rows);
                result.append(entry.getKey()).append(':').append(Base64.getEncoder().encodeToString(font.getBytes(StandardCharsets.UTF_8))).append('|');
            } catch (IllegalArgumentException ignored) { }
        });
        return result.toString();
    }
}
