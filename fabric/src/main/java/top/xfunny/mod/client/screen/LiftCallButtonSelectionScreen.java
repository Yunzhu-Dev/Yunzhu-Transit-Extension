package top.xfunny.mod.client.screen;

import org.mtr.core.data.Lift;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.*;
import top.xfunny.mod.client.screen.base.BaseScreen;
import top.xfunny.mod.config.YteLiftConfigStore;

import java.util.List;

/** Selects the car to edit when the call button has two floor displays. */
public final class LiftCallButtonSelectionScreen extends BaseScreen {
    private final List<Lift> lifts;
    private final top.xfunny.mod.lift.LiftDotMatrixProfile profile;
    private final String fontModel;

    public LiftCallButtonSelectionScreen(List<Lift> lifts) {
        this(lifts, top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC);
    }

    public LiftCallButtonSelectionScreen(List<Lift> lifts, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        this(lifts, profile, top.xfunny.mod.lift.ScopedDotFonts.legacyOwner(profile));
    }

    public LiftCallButtonSelectionScreen(List<Lift> lifts, top.xfunny.mod.lift.LiftDotMatrixProfile profile, String fontModel) {
        this.lifts = lifts;
        this.profile = profile;
        this.fontModel = fontModel;
    }

    @Override
    protected void init2() {
        super.init2();
        int x = (getWidthMapped() - 240) / 2;
        int y = (getHeightMapped() - lifts.size() * 26) / 2;
        for (int i = 0; i < lifts.size(); i++) {
            final Lift lift = lifts.get(i);
            String name = YteLiftConfigStore.getLiftNumber(lift.getId());
            if (name.isEmpty()) name = Long.toHexString(lift.getId());
            addChild(new ClickableWidget(new ButtonWidgetExtension(x, y + i * 26, 240, 20,
                    TextHelper.translatable("gui.yte.call_customizer_lift", i + 1, name), button ->
                    MinecraftClient.getInstance().openScreen(new Screen(new LiftDotMatrixScreen(lift, profile, fontModel)
                            .withPreviousScreen(new Screen(this)))))));
        }
        addChild(new ClickableWidget(new ButtonWidgetExtension(x, y + lifts.size() * 26 + 8, 240, 20,
                TextHelper.translatable("gui.yte.matrix_cancel"), button -> onClose2())));
    }

    @Override
    public void render(GraphicsHolder graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredText(TextHelper.translatable("gui.yte.call_customizer_select"), getWidthMapped() / 2,
                (getHeightMapped() - lifts.size() * 26) / 2 - 24, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen2() { return false; }
}
