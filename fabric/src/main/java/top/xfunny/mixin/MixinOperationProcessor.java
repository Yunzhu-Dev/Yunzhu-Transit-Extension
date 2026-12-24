package top.xfunny.mixin;

import org.mtr.core.data.Position;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.servlet.OperationProcessor;
import org.mtr.core.simulation.Simulator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.xfunny.core.operation.LiftLookupResult;

@Mixin(value = OperationProcessor.class, remap = false)
public abstract class MixinOperationProcessor {
    // 与外呼共用 MTR 的维度分发和模拟器队列，但只查询楼层，不登记呼梯。
    @Inject(method = "process", at = @At("HEAD"), cancellable = true)
    private static void yte$lookupLift(String key, SerializedDataBase data, Simulator simulator,
                                       CallbackInfoReturnable<SerializedDataBase> cir) {
        if (LiftLookupResult.KEY.equals(key) && data instanceof Position) {
            cir.setReturnValue(LiftLookupResult.find(simulator.lifts, (Position) data));
        }
    }
}
