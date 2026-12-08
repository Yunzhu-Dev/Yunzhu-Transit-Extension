package top.xfunny.mixin;

import org.mtr.mapping.holder.OverlayTexture;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.ModelPartExtension;
import org.mtr.mod.model.ModelLift1;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.xfunny.mod.client.render.LiftCabinDoorModel;
import top.xfunny.mod.client.render.LiftCabinDoorRenderer;
import top.xfunny.mod.client.render.LiftCabinJambUv;
import top.xfunny.mod.lift.LiftCabinDoorType;

/** Replaces only moving leaves; the native cabin, frame and boarding boxes stay native. */
@Mixin(value = ModelLift1.class, remap = false)
public abstract class MixinLiftCabinDoorModel implements LiftCabinDoorModel {
    @Unique private LiftCabinDoorType yte$doorType = LiftCabinDoorType.CENTER;

    @Override
    public void yte$setDoorType(LiftCabinDoorType type) {
        yte$doorType = type;
        LiftCabinJambUv.remap(yte$parts().yte$getDoorJamb(), type);
    }

    @Unique
    private MixinLiftCabinDoorParts yte$parts() { return (MixinLiftCabinDoorParts)(Object)this; }

    @Redirect(method = "render(Lorg/mtr/mapping/mapper/GraphicsHolder;Lorg/mtr/mod/resource/RenderStage;IFFFFIIZZ)V",
            at = @At(value = "INVOKE", target = "Lorg/mtr/mod/model/ModelTrainBase;renderOnceFlipped(Lorg/mtr/mapping/mapper/ModelPartExtension;Lorg/mtr/mapping/mapper/GraphicsHolder;IFF)V"))
    private void yte$frontLeaf(ModelPartExtension part, GraphicsHolder graphics, int light, float x, float z) {
        yte$renderLeaf(part, graphics, light, x, z, true);
    }

    @Redirect(method = "render(Lorg/mtr/mapping/mapper/GraphicsHolder;Lorg/mtr/mod/resource/RenderStage;IFFFFIIZZ)V",
            at = @At(value = "INVOKE", target = "Lorg/mtr/mod/model/ModelTrainBase;renderOnce(Lorg/mtr/mapping/mapper/ModelPartExtension;Lorg/mtr/mapping/mapper/GraphicsHolder;IFF)V"))
    private void yte$rearLeaf(ModelPartExtension part, GraphicsHolder graphics, int light, float x, float z) {
        yte$renderLeaf(part, graphics, light, x, z, false);
    }

    @Unique
    private void yte$renderLeaf(ModelPartExtension part, GraphicsHolder graphics, int light, float x, float z, boolean front) {
        final MixinLiftCabinDoorParts parts = yte$parts();
        final boolean left = part == parts.yte$getDoorLeft() || part == parts.yte$getDoorLeftExterior();
        final boolean right = part == parts.yte$getDoorRight() || part == parts.yte$getDoorRightExterior();
        if (yte$doorType != LiftCabinDoorType.CENTER && (left || right)) {
            LiftCabinDoorRenderer.render(part, graphics, light, x, z, front, left, yte$doorType);
        } else {
            part.render(graphics, front ? -x : x, z, front ? (float)Math.PI : 0,
                    light, OverlayTexture.getDefaultUvMapped());
        }
    }
}
