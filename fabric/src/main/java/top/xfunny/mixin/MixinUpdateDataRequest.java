package top.xfunny.mixin;

import org.mtr.core.data.Lift;
import org.mtr.core.operation.UpdateDataRequest;
import org.mtr.core.operation.UpdateDataResponse;
import org.mtr.core.simulation.Simulator;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.xfunny.core.YteMain;
import top.xfunny.core.data.YteCoreLogger;
import top.xfunny.mod.Init;

import java.util.HashSet;
import java.util.Set;

@Mixin(value = UpdateDataRequest.class, remap = false)
public class MixinUpdateDataRequest {

    @Shadow
    private org.mtr.core.data.Data data;

    /**
     * 在 MTR 电梯数据更新后，按维度异步清理 YTE 侧孤儿配置。
     * 先在 MTR 线程提取活跃 liftId 快照，再投递给对应维度的 YteSimulator，避免跨线程竞态。
     */
    @Inject(method = "update", at = @At("TAIL"), remap = false)
    private void afterUpdate(CallbackInfoReturnable<UpdateDataResponse> cir) {
        try {
            final YteMain yteMain = Init.getYteMain();
            if (yteMain != null && data instanceof Simulator) {
                final Simulator simulator = (Simulator) data;
                final ObjectSet<Lift> lifts = simulator.lifts;
                if (lifts != null) {
                    final Set<Long> activeIds = new HashSet<>();
                    for (final Lift lift : lifts) {
                        if (lift != null && lift.isValid()) {
                            activeIds.add(lift.getId());
                        }
                    }
                    yteMain.reconcile(simulator.dimension, activeIds);
                }
            }
        } catch (Exception e) {
            YteCoreLogger.error("Failed to reconcile YTE lift configs after MTR update", e);
        }
    }
}
