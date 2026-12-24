package top.xfunny.mod.client.screen;

import org.mtr.core.data.Lift;
import org.mtr.core.data.LiftFloor;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.*;
import org.mtr.mod.client.IDrawing;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.mixin.MixinLiftSchema;
import top.xfunny.mod.client.InitClient;
import top.xfunny.mod.client.YteMinecraftClientData;
import top.xfunny.mod.client.screen.base.BaseScreen;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.lift.LiftDotMatrix;
import top.xfunny.mod.lift.LiftDotFont;
import top.xfunny.mod.packet.YtePacketUpdateData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Edits a detached draft; Save applies all floors, Escape/Cancel discards them. */
public final class LiftDotMatrixScreen extends BaseScreen {
    private final Lift lift;
    private final top.xfunny.mod.lift.LiftDotMatrixProfile profile;
    private final String fontModel;
    private final List<LiftFloor> floors;
    private final List<ButtonWidgetExtension> buttons = new ArrayList<>();
    private final Map<Long, String> drawings;
    private final Map<String, String> glyphs;
    private final List<Runnable> buttonActions = new ArrayList<>();
    private boolean editingFont;
    private int glyphWidth = 5;
    private int glyphIndex = 1;
    private int selected;
    private int cellSize, gridX, gridY;
    private boolean painting;
    private int lastCol, lastRow;

    public LiftDotMatrixScreen(Lift lift) {
        this(lift, top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC);
    }

    public LiftDotMatrixScreen(Lift lift, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        this(lift, profile, top.xfunny.mod.lift.ScopedDotFonts.legacyOwner(profile));
    }

    public LiftDotMatrixScreen(Lift lift, top.xfunny.mod.lift.LiftDotMatrixProfile profile, String fontModel) {
        this.lift = lift;
        this.profile = profile;
        this.fontModel = fontModel;
        glyphWidth = profile.glyphWidth("1");
        floors = new ArrayList<>(((MixinLiftSchema) lift).getFloors());
        drawings = LiftDotMatrix.decode(YteLiftConfigStore.getDotMatrix(lift.getId(), profile), profile.columns, profile.rows);
        glyphs = new java.util.LinkedHashMap<>(YteLiftConfigStore.getDotMatrixGlyphs(lift.getId(), profile, fontModel));
    }

    private long key() { return org.mtr.mod.Init.positionToBlockPos(floors.get(selected).getPosition()).asLong(); }
    private float rowPitch() { return cellSize * profile.pitchY / (float) profile.pitchX; }
    private int previewSpace() { return Math.max(28, (int) Math.ceil(profile.rows * 2F * profile.pitchY / profile.pitchX) + 12); }
    private int gridHeight() { return (int) Math.ceil(rowPitch() * profile.rows); }
    private char character() { return LiftDotFont.CHARACTERS.charAt(glyphIndex); }
    private int columns() { return editingFont ? glyphWidth : profile.columns; }
    private String pattern() {
        return editingFont ? LiftDotFont.glyph(glyphs, glyphWidth, character(), profile, fontModel)
                : drawings.getOrDefault(key(), LiftDotMatrix.pattern(floors.get(selected).getNumber(), glyphs, profile, fontModel));
    }

    private void clearPattern() {
        String blank = new String(new char[columns() * profile.rows]).replace('\0', '0');
        if (editingFont) glyphs.put(LiftDotFont.key(glyphWidth, character()), blank);
        else drawings.put(key(), blank);
    }

    private void resetPattern() {
        if (editingFont) glyphs.remove(LiftDotFont.key(glyphWidth, character()));
        else drawings.remove(key());
    }

    @Override
    protected void init2() {
        // 部分运行环境下反射清理控件会失败，先停用旧按钮，避免翻页或切换标签后仍响应点击。
        for (final ButtonWidgetExtension button : buttons) {
            button.active = false;
            button.setVisibleMapped(false);
        }
        buttons.clear();
        super.init2();
        refreshControls();
    }

    // 两个标签页的按钮顺序一致。翻页时只更新已有控件，避免重复注册和旧楼层文字叠绘。
    private void refreshControls() {
        buttonActions.clear();
        painting = false;
        cellSize = Math.max(3, Math.min(22, Math.min((getWidthMapped() - 32) / columns(),
                (int) ((getHeightMapped() - (editingFont ? 136 + previewSpace() : 144)) * profile.pitchX / (profile.rows * (float) profile.pitchY)))));
        gridX = (getWidthMapped() - cellSize * columns()) / 2;
        gridY = 78;
        int left = getWidthMapped() / 2 - 140;
        configureButton(left, 20, 136, "gui.yte.matrix_tab_floors", () -> { editingFont = false; refreshControls(); }, editingFont);
        configureButton(left + 144, 20, 136, "gui.yte.matrix_tab_font", () -> { editingFont = true; refreshControls(); }, !editingFont);
        if (editingFont) {
            configureButton(left, 44, 60, "gui.yte.matrix_glyph_previous", () -> {
                glyphIndex = (glyphIndex + LiftDotFont.CHARACTERS.length() - 1) % LiftDotFont.CHARACTERS.length();
                refreshControls();
            }, true);
            configureButton(left + 220, 44, 60, "gui.yte.matrix_glyph_next", () -> {
                glyphIndex = (glyphIndex + 1) % LiftDotFont.CHARACTERS.length(); refreshControls();
            }, true);
            configureButton(left + 64, 44, 152,
                    TextHelper.translatable("gui.yte.matrix_glyph_size", character(), glyphWidth, profile.rows), () -> {
                        glyphWidth = profile.nextGlyphWidth(glyphWidth); refreshControls();
                    }, true);
        } else {
            configureButton(left, 44, 60, "gui.yte.matrix_previous", () -> selectFloor(selected - 1), selected > 0);
            configureButton(left + 220, 44, 60, "gui.yte.matrix_next", () -> selectFloor(selected + 1), selected + 1 < floors.size());
            String floor = floors.isEmpty() ? "-" : (selected + 1) + "/" + floors.size() + "  " + floors.get(selected).getNumber()
                    + (drawings.containsKey(key()) ? " *" : "");
            configureButton(left + 64, 44, 152, TextHelper.literal(floor), () ->
                    MinecraftClient.getInstance().openScreen(new Screen(new LiftFloorPickerScreen(floors, selected,
                            index -> drawings.containsKey(org.mtr.mod.Init.positionToBlockPos(floors.get(index).getPosition()).asLong()),
                            index -> selected = index, new Screen(this)))), !floors.isEmpty());
        }
        int y = gridY + gridHeight() + (editingFont ? previewSpace() : 8);
        configureButton(left, y, 136, editingFont ? "gui.yte.matrix_glyph_clear" : "gui.yte.matrix_clear", this::clearPattern, editingFont || !floors.isEmpty());
        configureButton(left + 144, y, 136, editingFont ? "gui.yte.matrix_glyph_reset" : "gui.yte.matrix_reset", this::resetPattern, editingFont || !floors.isEmpty());
        configureButton(left, y + 26, 136, editingFont ? "gui.yte.matrix_font_apply" : "gui.yte.matrix_save", this::save, editingFont || !floors.isEmpty());
        configureButton(left + 144, y + 26, 136, "gui.yte.matrix_cancel", this::onClose2, true);
    }

    private void selectFloor(int index) {
        if (editingFont || index < 0 || index >= floors.size()) return;
        selected = index;
        refreshControls();
    }

    private void configureButton(int x, int y, int width, String key, Runnable action, boolean enabled) {
        configureButton(x, y, width, TextHelper.translatable(key), action, enabled);
    }

    private void configureButton(int x, int y, int width, MutableText text, Runnable action, boolean enabled) {
        final int index = buttonActions.size();
        buttonActions.add(action);
        final ButtonWidgetExtension button;
        if (index == buttons.size()) {
            button = new ButtonWidgetExtension(x, y, width, 20, text, b -> buttonActions.get(index).run());
            buttons.add(button);
            addChild(new ClickableWidget(button));
        } else {
            button = buttons.get(index);
            IDrawing.setPositionAndWidth(button, x, y, width);
            button.setMessage2(Text.cast(text));
        }
        button.active = enabled;
    }

    private void save() {
        YteMinecraftClientData data = YteMinecraftClientData.getInstance();
        YteLiftConfig config = data.getConfig(lift.getId());
        if (config == null) config = new YteLiftConfig(lift.getId());
        String legacyFont = LiftDotFont.encode(LiftDotFont.decode(config.getDotMatrix(profile), profile.rows), profile.rows);
        config.setDotMatrix(profile, LiftDotMatrix.encode(drawings, profile.columns, profile.rows) + legacyFont);
        config.setDotMatrixFont(profile, fontModel, glyphs);
        YteLiftConfigStore.put(config);
        InitClient.REGISTRY_CLIENT.sendPacketToServer(new YtePacketUpdateData(new YteUpdateDataRequest(config, data)));
        onClose2();
    }

    @Override
    public void render(GraphicsHolder graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredText(TextHelper.translatable(profile.titleKey), getWidthMapped() / 2, 5, 0xFFFFFFFF);
        String hint = editingFont ? "gui.yte.matrix_font_hint"
                : !floors.isEmpty() && drawings.containsKey(key()) ? "gui.yte.matrix_override_hint" : "gui.yte.matrix_hint";
        graphics.drawCenteredText(TextHelper.translatable(hint), getWidthMapped() / 2, 67, 0xFFBBBBBB);
        if (editingFont || !floors.isEmpty()) {
            String bits = pattern();
            GuiDrawing drawing = new GuiDrawing(graphics);
            drawing.beginDrawingRectangle();
            for (int row = 0; row < profile.rows; row++) for (int col = 0; col < columns(); col++) {
                drawCell(drawing, gridX + col * cellSize, gridY + row * rowPitch(),
                        cellSize, false, bits.charAt(row * columns() + col) == '1' ? profile.color : 0xFF282828);
            }
            if (editingFont) {
                String c = String.valueOf(character());
                String[] samples = {c, c + "2", "1" + c + "3", "B12"};
                int previewStep = profile.columns * 2 + 12;
                int previewX = (getWidthMapped() - (samples.length * previewStep - 12)) / 2;
                int previewY = gridY + gridHeight() + 6;
                for (int sample = 0; sample < samples.length; sample++) {
                    String preview = LiftDotMatrix.pattern(samples[sample], glyphs, profile, fontModel);
                    for (int row = 0; row < profile.rows; row++) for (int col = 0; col < profile.columns; col++) {
                        drawCell(drawing, previewX + sample * previewStep + col * 2, previewY + row * 2F * profile.pitchY / profile.pitchX,
                                2, true, preview.charAt(row * profile.columns + col) == '1' ? profile.color : 0xFF282828);
                    }
                }
            }
            drawing.finishDrawingRectangle();
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawCell(GuiDrawing drawing, double x, double y, int pitch, boolean preview, int color) {
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.HITACHI_MODERN || profile == top.xfunny.mod.lift.LiftDotMatrixProfile.RYODEN) {
            double dotWidth = pitch * profile.dotWidth / (double) profile.pitchX;
            double dotHeight = pitch * profile.dotHeight / (double) profile.pitchX;
            drawing.drawRectangle(x, y, x + dotWidth, y + dotHeight, color);
            return;
        }
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) {
            double width = pitch * profile.dotWidth / (double) profile.pitchX;
            double height = pitch * profile.dotHeight / (double) profile.pitchX;
            double cellHeight = pitch * profile.pitchY / (double) profile.pitchX;
            drawRoundedDot(drawing, x + (pitch - width) / 2, y + (cellHeight - height) / 2, width, height, color);
        } else {
            int size = preview ? pitch : pitch - 1;
            drawRoundedDot(drawing, x, y, size, size, color);
        }
    }

    private void drawRoundedDot(GuiDrawing drawing, double x, double y, double width, double height, int color) {
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) {
            double scaleX = width / top.xfunny.mod.client.resource.MitsubishiDotTemplate.SIZE;
            double scaleY = height / top.xfunny.mod.client.resource.MitsubishiDotTemplate.SIZE;
            for (top.xfunny.mod.client.resource.MitsubishiDotTemplate.Span span
                    : top.xfunny.mod.client.resource.MitsubishiDotTemplate.getSpans()) {
                int alpha = (color >>> 24) * span.alpha / 255;
                drawing.drawRectangle(x + span.x * scaleX, y + span.y * scaleY,
                        x + (span.x + span.width) * scaleX, y + (span.y + 1) * scaleY,
                        (alpha << 24) | (color & 0xFFFFFF));
            }
            return;
        }
        // Both the preview and the world texture use the original arrow LED.
        double scale = width / top.xfunny.mod.client.resource.PafcDotTemplate.SIZE;
        for (top.xfunny.mod.client.resource.PafcDotTemplate.Span span
                : top.xfunny.mod.client.resource.PafcDotTemplate.getSpans()) {
            int alpha = (color >>> 24) * span.alpha / 255;
            drawing.drawRectangle(x + span.x * scale, y + span.y * scale,
                    x + (span.x + span.width) * scale, y + (span.y + 1) * scale,
                    (alpha << 24) | (color & 0xFFFFFF));
        }
    }

    private boolean inGrid(double x, double y) {
        return (editingFont || !floors.isEmpty()) && x >= gridX && y >= gridY && x < gridX + columns() * cellSize && y < gridY + profile.rows * rowPitch();
    }

    private void paint(int col, int row, int button) {
        char[] bits = pattern().toCharArray();
        bits[row * columns() + col] = button == 0 ? '1' : '0';
        if (editingFont) glyphs.put(LiftDotFont.key(glyphWidth, character()), new String(bits));
        else drawings.put(key(), new String(bits));
    }

    @Override
    public boolean mouseClicked2(double x, double y, int button) {
        painting = (button == 0 || button == 1) && inGrid(x, y);
        if (painting) {
            lastCol = (int) (x - gridX) / cellSize;
            lastRow = (int) ((y - gridY) / rowPitch());
            paint(lastCol, lastRow, button);
            return true;
        }
        return super.mouseClicked2(x, y, button);
    }

    @Override
    public boolean mouseDragged2(double x, double y, int button, double deltaX, double deltaY) {
        if (painting && (button == 0 || button == 1)) {
            if (inGrid(x, y)) {
                int col = (int) (x - gridX) / cellSize, row = (int) ((y - gridY) / rowPitch());
                int steps = Math.max(Math.abs(col - lastCol), Math.abs(row - lastRow));
                for (int i = 1; i <= steps; i++) {
                    paint(Math.round(lastCol + (col - lastCol) * (float) i / steps),
                            Math.round(lastRow + (row - lastRow) * (float) i / steps), button);
                }
                lastCol = col;
                lastRow = row;
            }
            return true;
        }
        return super.mouseDragged2(x, y, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased2(double x, double y, int button) {
        painting = false;
        return super.mouseReleased2(x, y, button);
    }

    @Override
    public boolean isPauseScreen2() { return false; }
}
