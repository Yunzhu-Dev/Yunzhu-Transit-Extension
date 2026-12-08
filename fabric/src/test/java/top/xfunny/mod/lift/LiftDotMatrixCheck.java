package top.xfunny.mod.lift;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LiftDotMatrixCheck {
    public static void main(String[] args) {
        String blank = DotTestData.repeat("0", 77);
        Map<Long, String> drawings = new LinkedHashMap<>();
        drawings.put(Long.MIN_VALUE, blank);
        drawings.put(Long.MAX_VALUE, DotTestData.repeat("1", 77));
        drawings.put(123L, LiftDotMatrix.defaultPattern("B2"));
        require(LiftDotMatrix.decode(LiftDotMatrix.encode(drawings)).equals(drawings), "position and drawing round trip");
        require(LiftDotMatrix.decode(LiftDotMatrix.encode(drawings)).containsKey(Long.MIN_VALUE), "blank is an override");
        require(LiftDotMatrix.decode("bad;1=no;2=" + blank + ";oops=" + blank).size() == 1, "malformed entries ignored");
        require(!LiftDotMatrix.isValid(DotTestData.repeat("0", 76)), "reject wrong dimensions");
        require(!LiftDotMatrix.isValid(DotTestData.repeat("x", 77)), "reject nonbinary pixels");
        for (String label : new String[]{"", "1", "10", "B2", "G", "-1", "100", "?", "你好"}) {
            require(LiftDotMatrix.isValid(LiftDotMatrix.defaultPattern(label)), "valid fallback for " + label);
        }
        String one = LiftDotMatrix.defaultPattern("1");
        require(one.charAt(5) == '1' && one.charAt(0) == '0', "single digit centered, top row first");
        drawings.remove(123L);
        require(!LiftDotMatrix.decode(LiftDotMatrix.encode(drawings)).containsKey(123L), "reset removes only selected floor");
        top.xfunny.core.data.YteLiftConfig config = new top.xfunny.core.data.YteLiftConfig(42L);
        config.setSpeed(3.5);
        config.setPafcDotMatrix(LiftDotMatrix.encode(drawings));
        top.xfunny.core.data.YteLiftConfig restored = new top.xfunny.core.data.YteLiftConfig(
                new org.mtr.core.serializer.JsonReader(org.mtr.core.tool.Utilities.getJsonObjectFromData(config)));
        require(restored.getId() == 42L && restored.getSpeed() == 3.5, "existing settings survive serialization");
        require(restored.getPafcDotMatrix().equals(config.getPafcDotMatrix()), "drawings survive config serialization");
        restored.setPafcDotMatrix("");
        require(restored.getPafcDotMatrix().isEmpty(), "all overrides can be reset");
        LiftDotFontCheck.main(args);
        MitsubishiDotMatrixCheck.main(args);
        AdditionalDotMatricesCheck.main(args);
        ScopedDotFontsCheck.main(args);
        DotMatrixLayoutCheck.main(args);
        DotFontPresetsCheck.main(args);
        OtisSegmentCheck.main(args);
        System.out.println("LiftDotMatrixCheck passed");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
