package top.xfunny.mod.client.screen;

import org.mtr.core.data.LiftFloor;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.*;
import org.mtr.mapping.tool.TextCase;
import top.xfunny.mod.client.screen.base.BaseScreen;
import top.xfunny.mod.client.screen.widget.ListViewWidget;
import top.xfunny.mod.client.screen.widget.MappedWidget;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

/** Navigation only: keeps the original editor instance and its unsaved draft alive. */
public final class LiftFloorPickerScreen extends BaseScreen {
    private final List<LiftFloor> floors;
    private final int current;
    private final IntPredicate custom;
    private final IntConsumer select;
    private final List<Integer> matches = new ArrayList<>();
    private TextFieldWidgetExtension search;
    private ListViewWidget list;
    private String query = "";

    public LiftFloorPickerScreen(List<LiftFloor> floors, int current, IntPredicate custom, IntConsumer select, Screen parent) {
        this.floors = floors;
        this.current = current;
        this.custom = custom;
        this.select = select;
        withPreviousScreen(parent);
    }

    @Override
    protected void init2() {
        super.init2();
        int width = Math.min(280, getWidthMapped() - 32);
        int left = (getWidthMapped() - width) / 2;
        list = new ListViewWidget(left, 76, width, Math.max(26, getHeightMapped() - 116));
        search = new TextFieldWidgetExtension(left + 4, 32, width - 8, 20, 32, TextCase.DEFAULT, null, "");
        search.setText2(query);
        search.setChangedListener2(text -> { query = text; rebuildList(); });
        addChild(new ClickableWidget(search));
        addChild(new ClickableWidget(list));
        addChild(new ClickableWidget(new ButtonWidgetExtension(left, getHeightMapped() - 28, width, 20,
                TextHelper.translatable("gui.yte.matrix_cancel"), button -> onClose2())));
        rebuildList();
        if (query.isEmpty()) list.setScroll(current * 26);
        search.setTextFieldFocused2(true);
    }

    private void rebuildList() {
        matches.clear();
        list.clear();
        String term = query.trim().toUpperCase(Locale.ROOT);
        // Exact matches first; duplicate names remain distinct physical floor entries.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < floors.size(); i++) {
                String name = floors.get(i).getNumber().toUpperCase(Locale.ROOT);
                if (name.contains(term) && (name.equals(term) == (pass == 0))) matches.add(i);
            }
        }
        for (int index : matches) {
            String label = (index + 1) + ".  " + floors.get(index).getNumber() + (custom.test(index) ? " *" : "");
            ButtonWidgetExtension button = new ButtonWidgetExtension(0, 0, list.getWidth2() - 15, 20,
                    TextHelper.literal(label), ignored -> choose(index));
            list.add(null, new MappedWidget(button));
        }
    }

    private void choose(int index) {
        select.accept(index);
        onClose2();
    }

    @Override
    public void tick2() { search.tick2(); }

    @Override
    public boolean keyPressed2(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == 257 || keyCode == 335) && !matches.isEmpty()) {
            choose(matches.get(0));
            return true;
        }
        // The mapped screen does not expose initial child focus; keep immediate typing usable.
        if (search.isFocused2() && search.keyPressed2(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed2(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped2(char character, int modifiers) {
        return search.isFocused2() && search.charTyped2(character, modifiers)
                || super.charTyped2(character, modifiers);
    }

    @Override
    public void render(GraphicsHolder graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        int center = getWidthMapped() / 2;
        graphics.drawCenteredText(TextHelper.translatable("gui.yte.floor_picker_title"), center, 6, 0xFFFFFFFF);
        graphics.drawCenteredText(TextHelper.translatable("gui.yte.floor_picker_search"), center, 20, 0xFFBBBBBB);
        graphics.drawCenteredText(TextHelper.translatable("gui.yte.floor_picker_count", matches.size(), floors.size()),
                center, 60, 0xFFBBBBBB);
        if (matches.isEmpty()) graphics.drawCenteredText(TextHelper.translatable("gui.yte.floor_picker_empty"),
                center, 84, 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen2() { return false; }
}
