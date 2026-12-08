package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.config.YteLiftConfigStore;

import java.util.Collections;
import java.util.Map;

public final class ScopedDotFontsCheck {
    public static void main(String[] args) {
        LiftDotMatrixProfile profile = LiftDotMatrixProfile.PAFC;
        long id = 993L;
        YteLiftConfig config = new YteLiftConfig(id);
        config.setPafcDotMatrix("g5:49=" + DotTestData.repeat("0", 35) + ";42=" + DotTestData.repeat("1", 77) + ";");
        YteLiftConfigStore.put(config);
        String original = LiftDotMatrix.pattern("1", Collections.emptyMap(), profile);
        require(pattern(id, "HitachiButtonPAFC").equals(DotTestData.repeat("0", 77)), "existing PAFC glyph edits retained");
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(original), "legacy PAFC edits no longer affect standard Hitachi");

        config.setDotMatrixFont(profile, "HitachiButtonPAFC", Collections.singletonMap("5:49", DotTestData.repeat("1", 35)));
        YteLiftConfigStore.put(config);
        String editedPafc = pattern(id, "HitachiButtonPAFC");
        require(!editedPafc.equals(original) && editedPafc.contains("1"), "PAFC uses its new model-specific font");
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(original), "editing PAFC leaves standard Hitachi unchanged");
        config.setDotMatrixFont(profile, "HitachiVIB320ButtonDotMatrix", Collections.singletonMap("5:49", DotTestData.repeat("0", 35)));
        YteLiftConfigStore.put(config);
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(DotTestData.repeat("0", 77)), "standard Hitachi has its own editable font");
        require(pattern(id, "HitachiButtonPAFC").equals(editedPafc), "editing standard Hitachi leaves PAFC unchanged");
        require(pattern(id, "HitachiVIB221ButtonDotMatrix").equals(original), "third model stays on original preset");
        require(YteLiftConfigStore.getDotMatrixPattern(id, 42, "1", profile, "HitachiVIB320ButtonDotMatrix").equals(DotTestData.repeat("1", 77)),
                "existing floor drawing scope and precedence are unchanged");
        config.setDotMatrixFont(profile, "HitachiGHI675Screen1Odd", Collections.singletonMap("5:49", DotTestData.repeat("0", 35)));
        YteLiftConfigStore.put(config);
        require(pattern(id, "HitachiGHI675Screen1Even").equals(DotTestData.repeat("0", 77)), "odd/even variants share the same model's font");
        require(YteLiftConfigStore.getDotMatrixGlyphs(id + 1, profile, "HitachiButtonPAFC").isEmpty(), "other elevators are independent");

        YteLiftConfig restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        require(restored.getScopedDotFonts().equals(config.getScopedDotFonts()), "model fonts survive save and reload");
        YteLiftConfigStore.put(restored);
        require(pattern(id, "HitachiButtonPAFC").equals(editedPafc), "renderer reads reloaded PAFC font");
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(DotTestData.repeat("0", 77)), "renderer reads reloaded standard font");

        restored.setDotMatrixFont(profile, "HitachiButtonPAFC", Collections.emptyMap());
        restored = new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(restored)));
        YteLiftConfigStore.put(restored);
        require(pattern(id, "HitachiButtonPAFC").equals(original), "reset to preset does not revive legacy overrides");
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(DotTestData.repeat("0", 77)), "reset affects only selected model");
        Map<String, String> draft = new java.util.LinkedHashMap<>(YteLiftConfigStore.getDotMatrixGlyphs(id, profile, "HitachiVIB320ButtonDotMatrix"));
        draft.clear();
        require(pattern(id, "HitachiVIB320ButtonDotMatrix").equals(DotTestData.repeat("0", 77)), "cancelled detached font draft cannot mutate live font");

        YteLiftConfig replacement = new YteLiftConfig(id);
        replacement.setScopedDotFonts(YteLiftConfigStore.getScopedDotFonts(id));
        require(replacement.getScopedDotFonts().equals(restored.getScopedDotFonts()), "lift settings replacement preserves model fonts");
        require(ScopedDotFonts.decode("UNKNOWN/Model:eA==|PAFC/Bad.Model:eA==|PAFC/Model:bad!|").isEmpty(), "malformed scopes rejected");
        YteLiftConfigStore.remove(id);
        require(YteLiftConfigStore.getScopedDotFonts(id).isEmpty(), "removed lift clears scoped font data");
        YteLiftConfigStore.put(config);
        YteLiftConfigStore.clear();
        require(YteLiftConfigStore.getScopedDotFonts(id).isEmpty(), "disconnect clears scoped font data");
        System.out.println("ScopedDotFontsCheck passed");
    }

    private static String pattern(long id, String model) {
        return YteLiftConfigStore.getDotMatrixPattern(id, 0, "1", LiftDotMatrixProfile.PAFC, model);
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
