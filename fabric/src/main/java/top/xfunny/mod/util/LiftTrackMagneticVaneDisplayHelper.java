package top.xfunny.mod.util;

import org.mtr.core.data.Lift;
import org.mtr.core.data.LiftFloor;
import org.mtr.core.data.Position;
import org.mtr.mapping.holder.BlockEntity;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.ClientWorld;
import org.mtr.mapping.holder.MinecraftClient;
import org.mtr.mapping.holder.World;
import top.xfunny.mixin.MixinLiftFields;
import top.xfunny.mixin.MixinLiftSchema;
import top.xfunny.mod.Init;
import top.xfunny.mod.block.LiftTrackMagneticVane;

import java.util.ArrayList;
import java.util.List;

public final class LiftTrackMagneticVaneDisplayHelper {

    private LiftTrackMagneticVaneDisplayHelper() {
    }

    /** 仅供显示编辑器使用。按轨道顺序插入隔磁板，不修改 MTR 停靠层。 */
    public static List<LiftFloor> getDisplayFloors(Lift lift) {
        final ClientWorld world = MinecraftClient.getInstance().getWorldMapped();
        final List<LiftFloor> result = new ArrayList<>();
        Position previous = null;
        for (final LiftFloor floor : ((MixinLiftSchema) lift).getFloors()) {
            final Position current = floor.getPosition();
            if (world != null && previous != null && previous.getY() != current.getY()) {
                final int step = Long.compare(current.getY(), previous.getY());
                for (long y = previous.getY() + step; y != current.getY(); y += step) {
                    final Position position = new Position(previous.getX(), y, previous.getZ());
                    final BlockEntity entity = world.getBlockEntity(Init.positionToBlockPos(position));
                    if (entity != null && entity.data instanceof LiftTrackMagneticVane.BlockEntity) {
                        final LiftTrackMagneticVane.BlockEntity vane = (LiftTrackMagneticVane.BlockEntity) entity.data;
                        result.add(new LiftFloor(position, vane.getFloorNumber(), vane.getFloorDescription()));
                    }
                }
            }
            result.add(floor);
            previous = current;
        }
        return result;
    }

    public static LiftTrackMagneticVane.BlockEntity getDisplayedMagneticVane(World world, Lift lift) {
        final MixinLiftSchema schema = (MixinLiftSchema) lift;
        final MixinLiftFields fields = (MixinLiftFields) lift;
        final double railProgress = schema.getRailProgress();

        for (int index = 1; index < schema.getFloors().size(); index++) {
            final LiftFloor lowerFloor = schema.getFloors().get(index - 1);
            final LiftFloor upperFloor = schema.getFloors().get(index);
            final long lowerProgress = fields.invokeGetProgress(index - 1);
            final long upperProgress = fields.invokeGetProgress(index);
            if (railProgress < Math.min(lowerProgress, upperProgress) || railProgress > Math.max(lowerProgress, upperProgress)) {
                continue;
            }
            final long lowerY = lowerFloor.getPosition().getY();
            final long upperY = upperFloor.getPosition().getY();
            if (lowerY == upperY) {
                continue;
            }

            final long minY = Math.min(lowerY, upperY);
            final long maxY = Math.max(lowerY, upperY);
            final long x = lowerFloor.getPosition().getX();
            final long z = lowerFloor.getPosition().getZ();
            LiftTrackMagneticVane.BlockEntity nearestVane = null;
            double nearestVaneDistance = Double.POSITIVE_INFINITY;

            for (long y = minY + 1; y < maxY; y++) {
                final BlockPos blockPos = Init.positionToBlockPos(new org.mtr.core.data.Position(x, y, z));
                final BlockEntity blockEntity = world.getBlockEntity(blockPos);
                if (blockEntity == null || !(blockEntity.data instanceof LiftTrackMagneticVane.BlockEntity)) {
                    continue;
                }

                final double percentage = (double) (y - lowerY) / (upperY - lowerY);
                final double markerProgress = lowerProgress + (upperProgress - lowerProgress) * percentage;
                final double markerDistance = Math.abs(markerProgress - railProgress);
                if (markerDistance < nearestVaneDistance) {
                    nearestVane = (LiftTrackMagneticVane.BlockEntity) blockEntity.data;
                    nearestVaneDistance = markerDistance;
                }
            }

            final double nearestRealFloorDistance = Math.min(
                    Math.abs(railProgress - lowerProgress),
                    Math.abs(railProgress - upperProgress));
            return nearestVaneDistance < nearestRealFloorDistance ? nearestVane : null;
        }

        return null;
    }
}
