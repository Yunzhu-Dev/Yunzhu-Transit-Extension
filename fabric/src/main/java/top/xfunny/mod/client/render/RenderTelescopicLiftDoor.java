package top.xfunny.mod.client.render;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.BlockEntityRenderer;
import org.mtr.mapping.mapper.EntityModelExtension;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.ModelPartExtension;
import org.mtr.mod.block.BlockPSDAPGDoorBase;
import org.mtr.mod.block.IBlock;
import org.mtr.mod.block.TripleHorizontalBlock;
import org.mtr.mod.render.QueuedRenderLayer;
import org.mtr.mod.render.StoredMatrixTransformations;
import top.xfunny.mod.block.TelescopicLiftDoor;
import top.xfunny.mod.client.view.DirectRenderer;
import top.xfunny.mod.lift.LiftCabinDoorPanels;

public final class RenderTelescopicLiftDoor extends BlockEntityRenderer<TelescopicLiftDoor.BlockEntity> {
    private static final ModelLeaf LEFT = new ModelLeaf(true);
    private static final ModelLeaf RIGHT = new ModelLeaf(false);

    public RenderTelescopicLiftDoor(Argument dispatcher) { super(dispatcher); }

    @Override public void render(TelescopicLiftDoor.BlockEntity entity, float tickDelta, GraphicsHolder graphics, int light, int overlay) {
        final World world = entity.getWorld2();
        if (world == null) return;
        entity.tick(tickDelta);
        final BlockState state = entity.getCachedState2();
        final boolean odd = state.getBlock().data instanceof TelescopicLiftDoor.Odd;
        final boolean right = IBlock.getStatePropertySafe(state, IBlock.SIDE) == IBlock.EnumSide.RIGHT;
        // Draw each horizontal assembly once: middle block for odd, left block for even.
        if (odd ? !IBlock.getStatePropertySafe(state, TripleHorizontalBlock.CENTER) : right) return;
        final Direction facing = IBlock.getStatePropertySafe(state, BlockPSDAPGDoorBase.FACING);
        final boolean upper = IBlock.getStatePropertySafe(state, IBlock.HALF) == IBlock.DoubleBlockHalf.UPPER;
        final boolean unlocked = IBlock.getStatePropertySafe(state, BlockPSDAPGDoorBase.UNLOCKED);
        // The lift renderer already supplies eased travel in blocks. Do not ease it again.
        final float progress = (float)(entity.getDoorValue() / .75);
        for (LiftCabinDoorPanels.Panel panel : LiftCabinDoorPanels.at(TelescopicLiftDoor.getDoorType(state), progress)) {
            final Identifier texture = new Identifier("mtr:textures/block/lift_door_" + (upper ? "top" : "bottom")
                    + "_" + (panel.left ? "left" : "right") + "_1.png");
            final StoredMatrixTransformations transforms = leafTransforms(facing.asRotation(), odd, panel);
            final GraphicsHolder leafGraphics = DirectRenderer.prepare(QueuedRenderLayer.EXTERIOR, texture, transforms);
            if (leafGraphics != null) {
                (panel.left ? LEFT : RIGHT).render(leafGraphics, light, overlay, 1, 1, 1, 1);
                leafGraphics.pop();
            }
        }
        if (upper && !unlocked) {
            final StoredMatrixTransformations transforms = new StoredMatrixTransformations(.5, 0, .5);
            transforms.add(g -> {
                g.rotateYDegrees(-facing.asRotation());
                g.rotateXDegrees(180);
                g.translate(odd ? 0 : -.5, 0, 0);
            });
            final GraphicsHolder signGraphics = DirectRenderer.prepare(QueuedRenderLayer.EXTERIOR,
                    new Identifier("mtr:textures/block/sign/door_not_in_use.png"), transforms);
            if (signGraphics != null) {
                LOCKED.render(signGraphics, light, overlay, 1, 1, 1, 1);
                signGraphics.pop();
            }
        }
    }

    @Override public boolean rendersOutsideBoundingBox2(TelescopicLiftDoor.BlockEntity entity) { return true; }

    static StoredMatrixTransformations leafTransforms(float facingRotation, boolean odd, LiftCabinDoorPanels.Panel panel) {
        final StoredMatrixTransformations transforms = new StoredMatrixTransformations(.5, 0, .5);
        transforms.add(g -> {
            g.rotateYDegrees(-facingRotation);
            g.rotateXDegrees(180);
            // Hall-local X is opposite the opening layout's left/right axis.
            // Reverse cabin track order: hall slow/opening-side leaves face the
            // landing, while fast leaves sit behind them. Keep the front plane fixed.
            final float behindFront = LiftCabinDoorPanels.TRACK_SPACING - panel.inward;
            g.translate((odd ? 0 : -.5) - panel.x / 16.0, 0, -behindFront / 16.0);
            // Native Z=-6 is the hall-facing surface. Keep that surface fixed;
            // anchoring Z=-8 instead recesses the whole assembly into the shaft.
            final float depthScale = LiftCabinDoorPanels.LEAF_THICKNESS / 2;
            g.translate(0, 0, -6 * (1-depthScale) / 16.0);
            g.scale(panel.scale, 1, depthScale);
        });
        return transforms;
    }

    private static final ModelLocked LOCKED = new ModelLocked();

    private static final class ModelLeaf extends EntityModelExtension<EntityAbstractMapping> {
        private final ModelPartExtension leaf;
        ModelLeaf(boolean left) {
            super(28, 18);
            leaf = createModelPart();
            leaf.setTextureUVOffset(0, 0).addCuboid(left ? 0 : -12, -16, -8, 12, 16, 2, 0, false);
            buildModel();
        }
        @Override public void render(GraphicsHolder graphics, int light, int overlay, float r, float g, float b, float a) {
            leaf.render(graphics, 0, 0, 0, light, overlay);
        }
        @Override public void setAngles2(EntityAbstractMapping entity, float limbAngle, float limbDistance, float progress, float yaw, float pitch) {}
    }

    private static final class ModelLocked extends EntityModelExtension<EntityAbstractMapping> {
        private final ModelPartExtension sign;
        ModelLocked() {
            super(6, 6);
            sign = createModelPart();
            sign.setTextureUVOffset(0, 0).addCuboid(-3, -10, -5.99F, 6, 6, 0, 0, false);
            buildModel();
        }
        @Override public void render(GraphicsHolder graphics, int light, int overlay, float r, float g, float b, float a) {
            sign.render(graphics, 0, 0, 0, light, overlay);
        }
        @Override public void setAngles2(EntityAbstractMapping entity, float limbAngle, float limbDistance, float progress, float yaw, float pitch) {}
    }
}
