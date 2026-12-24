package top.xfunny.mod.client.screen;

import org.mtr.core.data.Lift;
import org.mtr.core.data.LiftFloor;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.*;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.mixin.MixinLiftSchema;
import top.xfunny.mod.client.InitClient;
import top.xfunny.mod.client.YteMinecraftClientData;
import top.xfunny.mod.client.resource.OtisSegmentTemplate;
import top.xfunny.mod.client.screen.base.BaseLiftEditorScreen;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.lift.OtisSegmentConfig;
import top.xfunny.mod.lift.OtisSixteenSegment;
import top.xfunny.mod.packet.YtePacketUpdateData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Detached floor and font drafts using the real sixteen font segment shapes. */
public final class OtisSegmentScreen extends BaseLiftEditorScreen {
    private final Lift lift;
    private final List<LiftFloor> floors;
    private final Map<Character, Integer> glyphs;
    private final Map<Long, int[]> drawings;
    private boolean fontMode;
    private int floorIndex, glyphIndex = 1;
    private int diagramY = 78;
    private double diagramX, diagramHeight;
    private boolean painting, paintOn;
    private int lastSegment = -1;

    public OtisSegmentScreen(Lift lift) {
        this.lift = lift;
        floors = new ArrayList<>(((MixinLiftSchema) lift).getFloors());
        OtisSegmentConfig data = YteLiftConfigStore.getOtisSegmentConfig(lift.getId());
        glyphs = new LinkedHashMap<>(data.glyphs());
        drawings = data.floorDrawings();
    }

    private char character() { return OtisSixteenSegment.CHARACTERS.charAt(glyphIndex); }
    private long key() { return org.mtr.mod.Init.positionToBlockPos(floors.get(floorIndex).getPosition()).asLong(); }
    private String label() { return floors.isEmpty() ? "" : OtisSixteenSegment.label(floors.get(floorIndex).getNumber()); }
    private int glyph(char c) { return glyphs.getOrDefault(c, OtisSixteenSegment.defaultMask(c)); }
    private int[] defaultMasks(String text) {
        return OtisSegmentConfig.glyphPattern(text, glyphs);
    }
    private int[] floorMasks() {
        int[] masks = defaultMasks(label());
        if (!floors.isEmpty() && drawings.containsKey(key())) {
            int[] drawing = drawings.get(key());
            System.arraycopy(drawing, 0, masks, 0, Math.min(drawing.length, masks.length));
        }
        return masks;
    }
    private int mask(int tube) { return fontMode ? glyph(character()) : floorMasks()[tube]; }
    private boolean editable() { return fontMode || !floors.isEmpty(); }

    private int hit(double x, double y) {
        return fontMode ? OtisSegmentTemplate.hit(x, y, diagramX, diagramY, diagramHeight)
                : OtisSegmentTemplate.hitPair(x, y, diagramX, diagramY, diagramHeight);
    }

    @Override
    protected void layoutControls() {
        painting = false;
        double widthRatio = fontMode ? OtisSixteenSegment.WIDTH / OtisSixteenSegment.HEIGHT : OtisSegmentTemplate.pairWidth(1);
        diagramHeight = Math.max(16, Math.min(180, Math.min(getHeightMapped() - (fontMode ? 162 : 142),
                (getWidthMapped() - 32) / widthRatio)));
        diagramX = (getWidthMapped() - diagramHeight * widthRatio) / 2;
        int left = getWidthMapped() / 2 - 140;
        configureButton(left, 20, 136, TextHelper.translatable("gui.yte.matrix_tab_floors"), () -> { fontMode = false; refreshControls(); }, fontMode);
        configureButton(left + 144, 20, 136, TextHelper.translatable("gui.yte.segment_tab_font"), () -> { fontMode = true; refreshControls(); }, !fontMode);
        if (fontMode) {
            configureButton(left, 44, 60, TextHelper.translatable("gui.yte.matrix_glyph_previous"), () -> {
                glyphIndex = (glyphIndex + OtisSixteenSegment.CHARACTERS.length() - 1) % OtisSixteenSegment.CHARACTERS.length(); refreshControls();
            }, true);
            configureButton(left + 220, 44, 60, TextHelper.translatable("gui.yte.matrix_glyph_next"), () -> {
                glyphIndex = (glyphIndex + 1) % OtisSixteenSegment.CHARACTERS.length(); refreshControls();
            }, true);
            configureButton(left + 64, 44, 152, TextHelper.translatable("gui.yte.segment_character", character()), () -> { }, false);
        } else {
            configureButton(left, 44, 60, TextHelper.translatable("gui.yte.matrix_previous"), () -> { selectFloor(floorIndex - 1); }, floorIndex > 0);
            configureButton(left + 220, 44, 60, TextHelper.translatable("gui.yte.matrix_next"), () -> { selectFloor(floorIndex + 1); }, floorIndex + 1 < floors.size());
            String floor = floors.isEmpty() ? "-" : (floorIndex + 1) + "/" + floors.size() + "  " + label()
                    + (drawings.containsKey(key()) ? " *" : "");
            configureButton(left + 64, 44, 152, TextHelper.literal(floor), () ->
                    MinecraftClient.getInstance().openScreen(new Screen(new LiftFloorPickerScreen(floors, floorIndex,
                            index -> drawings.containsKey(org.mtr.mod.Init.positionToBlockPos(floors.get(index).getPosition()).asLong()),
                            index -> floorIndex = index, new Screen(this)))), !floors.isEmpty());
        }
        int y = diagramY + (int) diagramHeight + (fontMode ? 28 : 8);
        configureButton(left, y, 136, TextHelper.translatable(fontMode ? "gui.yte.segment_clear" : "gui.yte.matrix_clear"), () -> {
            if (fontMode) setMask(0, 0); else drawings.put(key(), new int[OtisSixteenSegment.SLOTS]);
        }, editable());
        configureButton(left + 144, y, 136, TextHelper.translatable(fontMode ? "gui.yte.matrix_glyph_reset" : "gui.yte.matrix_reset"), () -> {
            if (fontMode) glyphs.remove(character()); else drawings.remove(key());
        }, editable());
        configureButton(left, y + 26, 136, TextHelper.translatable(fontMode ? "gui.yte.matrix_font_apply" : "gui.yte.matrix_save"), this::save, editable());
        configureButton(left + 144, y + 26, 136, TextHelper.translatable("gui.yte.matrix_cancel"), this::onClose2, true);
    }

    private void selectFloor(int index) {
        if (fontMode || index < 0 || index >= floors.size()) return;
        floorIndex = index;
        refreshControls();
    }

    private void setMask(int mask, int tube) {
        if (!editable() || mask(tube) == mask) return;
        if (fontMode) glyphs.put(character(), mask);
        else {
            int[] drawing = floorMasks();
            drawing[tube] = mask;
            drawings.put(key(), drawing);
        }
    }

    private void save() {
        YteMinecraftClientData data = YteMinecraftClientData.getInstance();
        YteLiftConfig config = data.getConfig(lift.getId());
        if (config == null) config = new YteLiftConfig(lift.getId());
        config.setOtisSeries3Segments(OtisSegmentConfig.encode(glyphs, drawings));
        YteLiftConfigStore.put(config);
        InitClient.REGISTRY_CLIENT.sendPacketToServer(new YtePacketUpdateData(new YteUpdateDataRequest(config, data)));
        onClose2();
    }

    @Override
    public void render(GraphicsHolder graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredText(TextHelper.translatable("gui.yte.otis_segments"), getWidthMapped() / 2, 5, 0xFFFFFFFF);
        boolean customFloor = !fontMode && !floors.isEmpty() && drawings.containsKey(key());
        String hint = customFloor ? "gui.yte.matrix_override_hint"
                : !fontMode && label().length() > OtisSixteenSegment.SLOTS ? "gui.yte.segment_requires_manual" : "gui.yte.segment_hint";
        graphics.drawCenteredText(TextHelper.translatable(hint),
                getWidthMapped() / 2, 67, 0xFFBBBBBB);
        if (editable()) {
            GuiDrawing drawing = new GuiDrawing(graphics);
            drawing.beginDrawingRectangle();
            int hover = hit(mouseX, mouseY);
            if (fontMode) {
                OtisSegmentTemplate.draw(drawing, mask(0), diagramX, diagramY, diagramHeight, 0xFFFF0000, 0xFF302020, hover);
                int[] preview = defaultMasks(character() + "2");
                double x = (getWidthMapped() - OtisSegmentTemplate.pairWidth(16)) / 2;
                for (int i = 0; i < preview.length; i++) OtisSegmentTemplate.draw(drawing, preview[i],
                        x + i * OtisSegmentTemplate.tubeAdvance(16), diagramY + diagramHeight + 6,
                        16, 0xFFFF0000, 0xFF302020, -1);
            } else {
                int[] masks = floorMasks();
                for (int i = 0; i < masks.length; i++) OtisSegmentTemplate.draw(drawing, masks[i],
                        diagramX + i * OtisSegmentTemplate.tubeAdvance(diagramHeight), diagramY, diagramHeight,
                        0xFFFF0000, 0xFF302020, hover >= 0 && hover / OtisSixteenSegment.COUNT == i
                                ? hover % OtisSixteenSegment.COUNT : -1);
            }
            drawing.finishDrawingRectangle();
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void paintSegment(int segment) {
        if (segment < 0 || segment == lastSegment) return;
        int tube = segment / OtisSixteenSegment.COUNT;
        int bit = 1 << (segment % OtisSixteenSegment.COUNT);
        setMask(paintOn ? mask(tube) | bit : mask(tube) & ~bit, tube);
        lastSegment = segment;
    }

    @Override
    public boolean mouseClicked2(double x, double y, int button) {
        int segment = editable() ? hit(x, y) : -1;
        if (segment >= 0 && (button == 0 || button == 1)) {
            painting = true;
            paintOn = button == 0 && (mask(segment / OtisSixteenSegment.COUNT)
                    & (1 << (segment % OtisSixteenSegment.COUNT))) == 0;
            lastSegment = -1;
            paintSegment(segment);
            return true;
        }
        painting = false;
        return super.mouseClicked2(x, y, button);
    }

    @Override
    public boolean mouseDragged2(double x, double y, int button, double deltaX, double deltaY) {
        if (painting && (button == 0 || button == 1)) {
            paintSegment(hit(x, y));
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
