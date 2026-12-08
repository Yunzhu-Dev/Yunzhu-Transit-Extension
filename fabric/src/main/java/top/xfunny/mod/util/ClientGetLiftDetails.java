package top.xfunny.mod.util;

import org.mtr.core.data.Lift;
import org.mtr.core.data.LiftDirection;
import org.mtr.core.data.LiftFloor;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.mapping.holder.BlockEntity;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.World;
import org.mtr.mod.Init;
import org.mtr.mod.block.BlockLiftTrackFloor;
import org.mtr.mod.render.RenderLifts;
import top.xfunny.mixin.MixinLiftSchema;
import top.xfunny.mod.block.LiftTrackMagneticVane;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.lift.LiftDisplayDirection;
import top.xfunny.mod.lift.LiftDisplayState;

public class ClientGetLiftDetails {
    public static ObjectObjectImmutablePair<LiftDirection, ObjectObjectImmutablePair<String, String>> getLiftDetails(World world, Lift lift, BlockPos blockPos) {
        if (YteLiftConfigStore.isFloorPreviewEnabled(lift.getId())) {
            final int previewFloor = LiftDisplayState.get(lift.getId()).getFloorPreview().getDisplayedFloor();
            final MixinLiftSchema schema = (MixinLiftSchema) lift;
            if (previewFloor >= 0 && previewFloor < schema.getFloors().size()) {
                return getPreviewFloorDetails(world, lift, schema.getFloors().get(previewFloor));
            }
        }
        final LiftTrackMagneticVane.BlockEntity magneticVane = LiftTrackMagneticVaneDisplayHelper.getDisplayedMagneticVane(world, lift);
        if (magneticVane != null) {
            ((LiftDisplayDirection) lift).yte$resetArrivalDirectionDelay();
            return new ObjectObjectImmutablePair<>(lift.getDirection(),
                    new ObjectObjectImmutablePair<>(magneticVane.getFloorNumber(), magneticVane.getFloorDescription()));
        }
        return RenderLifts.getLiftDetails(world, lift, blockPos);
    }

    private static ObjectObjectImmutablePair<LiftDirection, ObjectObjectImmutablePair<String, String>> getPreviewFloorDetails(
            World world, Lift lift, LiftFloor floor) {
        final BlockEntity blockEntity = world.getBlockEntity(Init.positionToBlockPos(floor.getPosition()));
        // The registered floor travels with the lift data, including when the target chunk is unloaded.
        if (blockEntity != null && blockEntity.data instanceof BlockLiftTrackFloor.BlockEntity) {
            final BlockLiftTrackFloor.BlockEntity trackFloor = (BlockLiftTrackFloor.BlockEntity) blockEntity.data;
            return new ObjectObjectImmutablePair<>(lift.getDirection(),
                    new ObjectObjectImmutablePair<>(trackFloor.getFloorNumber(), trackFloor.getFloorDescription()));
        }
        return new ObjectObjectImmutablePair<>(lift.getDirection(),
                new ObjectObjectImmutablePair<>(floor.getNumber(), floor.getDescription()));
    }
}
