package top.xfunny.mod.lift;

import top.xfunny.mod.client.view.Gravity;
import top.xfunny.mod.client.view.LiftDotMatrixView;
import top.xfunny.mod.client.view.TextView;
import top.xfunny.mod.client.view.view_group.LinearLayout;

public final class DotMatrixLayoutCheck {
    public static void main(String[] args) {
        check(LiftDotMatrixProfile.PAFC, 1.43F / 16, 0.01F, 0);
        check(LiftDotMatrixProfile.MITSUBISHI_C730N, 1.3F / 16, 0.1F / 16, 0);
        check(LiftDotMatrixProfile.MITSUBISHI_C730N, 1.5F / 16, 0, -0.1F / 16);
        Probe standalone = new Probe(LiftDotMatrixProfile.MITSUBISHI_C730N);
        standalone.setGravity(Gravity.CENTER_VERTICAL);
        require(standalone.getGravity() == Gravity.CENTER_VERTICAL, "independent panel keeps explicit vertical gravity");
        require(new LiftDotMatrixView(LiftDotMatrixProfile.PAFC).getGravity() == null, "existing PAFC calibration is unchanged");
        checkGhi675Window();
        System.out.println("DotMatrixLayoutCheck passed");
    }

    private static void checkGhi675Window() {
        Probe view = new Probe(LiftDotMatrixProfile.PAFC);
        view.setHeight(2.8F / 16);
        view.setMargin(2.4F / 16, 1.2F / 16, 0.1F / 16, 0);
        view.setGravity(null);
        LinearLayout parent = new LinearLayout(false);
        parent.setParentDimensions(7.5F / 16, 5F / 16);
        parent.setHeight(top.xfunny.mod.client.view.LayoutSize.MATCH_PARENT);
        parent.calculateLayoutHeight();
        float[] offset = parent.calculateChildGravityOffset(view.getWidth(), view.getHeight(), view.getMargin(), view.getGravity());
        view.setPosition(0, 0.6F + offset[1]);
        float center = view.centerY();
        for (String model : new String[]{"odd", "even_left", "even_right"}) {
            try (java.io.InputStream input = DotMatrixLayoutCheck.class.getResourceAsStream(
                    "/assets/yte/models/block/hitachi_ghi675_screen_1_" + model + ".json")) {
                org.mtr.libraries.com.google.gson.JsonObject json = org.mtr.libraries.com.google.gson.JsonParser
                        .parseReader(new java.io.InputStreamReader(input, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                org.mtr.libraries.com.google.gson.JsonObject window = json.getAsJsonArray("elements").get(1).getAsJsonObject();
                float bottom = window.getAsJsonArray("from").get(1).getAsFloat() / 16;
                float top = window.getAsJsonArray("to").get(1).getAsFloat() / 16;
                require(Math.abs(center - (bottom + top) / 2) < 0.000001F, "GHI675 matrix centers on actual " + model + " window");
                require(view.litHeight() < top - bottom, "GHI675 seven rows fit inside " + model + " window");
            } catch (Exception exception) { throw new AssertionError("Unable to check GHI675 model", exception); }
        }
    }

    private static void check(LiftDotMatrixProfile profile, float width, float left, float right) {
        Probe view = new Probe(profile);
        view.setWidth(width);
        view.setHeight(1.7F / 16);
        view.setMargin(left, 0, right, 0);
        LinearLayout parent = new LinearLayout(true);
        parent.addChild(view);
        parent.calculateLayoutWidth();
        float[] offset = parent.calculateChildGravityOffset(view.getWidth(), view.getHeight(), view.getMargin(), view.getGravity());
        require(Math.abs(offset[0] + width / 2) < 0.000001F, "matrix box centers despite old asymmetric margins");
        view.setPosition(offset[0], 0);
        for (String label : new String[]{"1", "11", "99", "115", "B12"}) {
            require(Math.abs(view.center(label)) < 0.000001F, "full canvas stays centered for " + profile + " " + label);
        }
    }

    private static final class Probe extends LiftDotMatrixView {
        private Probe(LiftDotMatrixProfile profile) { super(profile, true); }
        private float center(String label) {
            text = label;
            textWidth = fixedWidth = width * 0.85F;
            setTextAlign(TextView.HorizontalTextAlign.RIGHT);
            calculateTextPositionX();
            return textX + textWidth / 2;
        }
        private float litHeight() { return height * 7F * 774.4219F / 12000; }
        private float centerY() {
            textHeight = litHeight();
            calculateTextPositionY();
            return textY + textHeight / 2;
        }
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
