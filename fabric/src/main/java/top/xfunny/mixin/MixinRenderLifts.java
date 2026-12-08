package top.xfunny.mixin;

import org.mtr.core.data.Lift;
import org.mtr.core.data.LiftDirection;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.ClientPlayerEntity;
import org.mtr.mapping.holder.ClientWorld;
import org.mtr.mapping.holder.Identifier;
import org.mtr.mapping.holder.MinecraftClient;
import org.mtr.mapping.holder.Vector3d;
import org.mtr.mapping.holder.World;
import org.mtr.mod.Items;
import org.mtr.mod.client.MinecraftClientData;
import org.mtr.mod.model.ModelSmallCube;
import org.mtr.mod.model.ModelLift1;
import org.mtr.libraries.com.logisticscraft.occlusionculling.util.Vec3d;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.mod.render.RenderLifts;
import org.mtr.mod.render.StoredMatrixTransformations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.xfunny.mod.block.LiftTrackMagneticVane;
import top.xfunny.mod.lift.LiftDoorAnimation;
import top.xfunny.mod.client.render.LiftCabinDoorModel;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.util.ClientGetLiftDetails;

@Mixin(value = RenderLifts.class, remap = false)
public abstract class MixinRenderLifts {

    @Unique
    private static final ModelSmallCube YTE_MAGNETIC_VANE_MARKER = new ModelSmallCube(
            new Identifier("textures/block/lapis_block.png"));

    // Both hall-door updates consume travel in blocks, while the cabin model
    // divides it by 0.75 again. Map all four reads together so both doors use
    // the complete logical timeline, without changing Lift.getDoorValue().
    @Redirect(method = "lambda$render$6", at = @At(value = "INVOKE",
            target = "Lorg/mtr/core/data/Lift;getDoorValue()F"), require = 4, allow = 4)
    private static float yte$smoothDoorTravel(Lift lift) {
        return LiftDoorAnimation.travel(lift.getDoorValue());
    }

    @Redirect(method = "lambda$render$6", at = @At(value = "NEW", target = "(IIIZ)Lorg/mtr/mod/model/ModelLift1;"))
    private static ModelLift1 yte$setCabinDoorType(int height, int width, int depth, boolean doubleSided,
            boolean debug, ClientWorld world, ObjectArrayList<?> tasks, Vec3d cullingCamera,
            Vector3d camera, boolean riding, ClientPlayerEntity player, long elapsed,
            MinecraftClientData.LiftWrapper wrapper) {
        final ModelLift1 model = new ModelLift1(height, width, depth, doubleSided);
        ((LiftCabinDoorModel)(Object)model).yte$setDoorType(YteLiftConfigStore.getCabinDoorType(wrapper.getLift().getId()));
        return model;
    }

    // Car and hall-button displays share this live-floor entry point. Keep
    // getLiftDetails itself unchanged: panels and lanterns also query real floors.
    @Redirect(
            method = "renderLiftDisplay",
            at = @At(value = "INVOKE", target = "Lorg/mtr/mod/render/RenderLifts;getLiftDetails(Lorg/mtr/mapping/holder/World;Lorg/mtr/core/data/Lift;Lorg/mtr/mapping/holder/BlockPos;)Lorg/mtr/libraries/it/unimi/dsi/fastutil/objects/ObjectObjectImmutablePair;")
    )
    private static ObjectObjectImmutablePair<LiftDirection, ObjectObjectImmutablePair<String, String>> yte$renderLiveFloor(
            World world, Lift lift, BlockPos blockPos) {
        return ClientGetLiftDetails.getLiftDetails(world, lift, blockPos);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private static void yte$renderMagneticVaneMarkers(long millisElapsed, Vector3d cameraPosition, CallbackInfo ci) {
        final MinecraftClient minecraftClient = MinecraftClient.getInstance();
        final ClientWorld clientWorld = minecraftClient.getWorldMapped();
        final ClientPlayerEntity player = minecraftClient.getPlayerMapped();
        if (clientWorld == null || player == null || !player.isHolding(Items.LIFT_REFRESHER.get())) {
            return;
        }

        final World world = new World(clientWorld.data);
        MinecraftClientData.getInstance().lifts.forEach(lift -> {
            final MixinLiftSchema schema = (MixinLiftSchema) lift;
            for (int index = 1; index < schema.getFloors().size(); index++) {
                final org.mtr.core.data.Position first = schema.getFloors().get(index - 1).getPosition();
                final org.mtr.core.data.Position second = schema.getFloors().get(index).getPosition();
                final long minY = Math.min(first.getY(), second.getY());
                final long maxY = Math.max(first.getY(), second.getY());
                for (long y = minY + 1; y < maxY; y++) {
                    final org.mtr.core.data.Position position = new org.mtr.core.data.Position(first.getX(), y, first.getZ());
                    final org.mtr.mapping.holder.BlockEntity blockEntity = world.getBlockEntity(top.xfunny.mod.Init.positionToBlockPos(position));
                    if (blockEntity != null && blockEntity.data instanceof LiftTrackMagneticVane.BlockEntity) {
                        YTE_MAGNETIC_VANE_MARKER.render(new StoredMatrixTransformations(
                                position.getX(), position.getY(), position.getZ()),
                                org.mtr.mapping.mapper.GraphicsHolder.getDefaultLight());
                    }
                }
            }
        });
    }
}
