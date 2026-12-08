package top.xfunny.mixin;

import org.mtr.mapping.mapper.ModelPartExtension;
import org.mtr.mod.model.ModelLift1;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 统一通过访问器读取 MTR 原版轿门及门旁壁板。 */
@Mixin(value = ModelLift1.class, remap = false)
public interface MixinLiftCabinDoorParts {
    @Accessor("door_left") ModelPartExtension yte$getDoorLeft();
    @Accessor("door_right") ModelPartExtension yte$getDoorRight();
    @Accessor("door_left_exterior") ModelPartExtension yte$getDoorLeftExterior();
    @Accessor("door_right_exterior") ModelPartExtension yte$getDoorRightExterior();
    @Accessor("door") ModelPartExtension yte$getDoorJamb();
}
