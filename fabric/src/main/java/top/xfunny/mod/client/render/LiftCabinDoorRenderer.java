package top.xfunny.mod.client.render;

import org.mtr.mapping.holder.OverlayTexture;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.ModelPartExtension;
import top.xfunny.mod.lift.LiftCabinDoorPanels;
import top.xfunny.mod.lift.LiftCabinDoorType;

public final class LiftCabinDoorRenderer {
    private static final float DEPTH_SCALE = LiftCabinDoorPanels.LEAF_THICKNESS / 2F;
    // Native exterior leaves span Z=6..8. Thin towards the outside face at Z=8
    // so both tracks occupy less cabin space, rather than moving towards the display.
    private static final float DEPTH_OFFSET = 8F * (1 - DEPTH_SCALE);
    private LiftCabinDoorRenderer() {}

    public static void render(ModelPartExtension leaf, GraphicsHolder graphics, int light,
            float nativeX, float z, boolean front, boolean left, LiftCabinDoorType type) {
        graphics.push();
        graphics.translate(0, 0, z / 16.0);
        if (front) graphics.rotateYDegrees(180);
        // The native leaf is 12 pixels wide and travels 12 pixels when fully open.
        for (LiftCabinDoorPanels.Panel panel : LiftCabinDoorPanels.at(type, Math.abs(nativeX) / 12)) {
            if (panel.left != left) continue;
            graphics.push();
            graphics.translate(panel.x / 16.0, 0, (DEPTH_OFFSET - panel.inward) / 16.0);
            graphics.scale(panel.scale, 1, DEPTH_SCALE);
            leaf.render(graphics, 0, 0, 0, light, OverlayTexture.getDefaultUvMapped());
            graphics.pop();
        }
        graphics.pop();
    }
}
