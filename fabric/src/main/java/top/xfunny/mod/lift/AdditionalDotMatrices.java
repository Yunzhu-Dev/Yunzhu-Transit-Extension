package top.xfunny.mod.lift;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;

/** Bounded per-format payload; legacy PAFC and C730N fields stay compatible. */
public final class AdditionalDotMatrices {
    private AdditionalDotMatrices() { }

    public static Map<LiftDotMatrixProfile, String> decode(String data) {
        Map<LiftDotMatrixProfile, String> result = new EnumMap<>(LiftDotMatrixProfile.class);
        if (data == null || data.length() > 1048576) return result;
        for (String entry : data.split("\\|")) {
            int separator = entry.indexOf(':');
            if (separator < 1) continue;
            try {
                LiftDotMatrixProfile profile = LiftDotMatrixProfile.valueOf(entry.substring(0, separator));
                if (profile == LiftDotMatrixProfile.PAFC || profile == LiftDotMatrixProfile.MITSUBISHI_C730N) continue;
                String decoded = new String(Base64.getDecoder().decode(entry.substring(separator + 1)), StandardCharsets.UTF_8);
                String normalized = LiftDotFont.normalize(decoded, profile);
                if (!normalized.isEmpty()) result.put(profile, normalized);
            } catch (IllegalArgumentException ignored) { }
        }
        return result;
    }

    public static String encode(Map<LiftDotMatrixProfile, String> entries) {
        StringBuilder result = new StringBuilder();
        for (LiftDotMatrixProfile profile : LiftDotMatrixProfile.values()) {
            String data = LiftDotFont.normalize(entries.get(profile), profile);
            if (profile != LiftDotMatrixProfile.PAFC && profile != LiftDotMatrixProfile.MITSUBISHI_C730N && !data.isEmpty()) {
                result.append(profile.name()).append(':').append(Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8))).append('|');
            }
        }
        return result.toString();
    }
}
