package top.xfunny.mod.packet;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.ScreenExtension;
import top.xfunny.mod.block.PATRS01RailwaySign;
import top.xfunny.mod.block.TestLiftButtons;
import top.xfunny.mod.block.LiftTrackMagneticVane;
import top.xfunny.mod.client.screen.GuangzhouRailwaySignScreen;
import top.xfunny.mod.client.screen.LiftTrackMagneticVaneScreen;
import top.xfunny.mod.client.screen.PATRS01RailwaySignScreen;

import org.mtr.core.data.Lift;
import org.mtr.mod.client.MinecraftClientData;
import org.mtr.mapping.mapper.TextHelper;
import top.xfunny.mod.block.HitachiButtonPAFC;
import top.xfunny.mod.client.screen.LiftDotMatrixScreen;
import top.xfunny.mod.client.screen.LiftCallButtonSelectionScreen;
import top.xfunny.mod.block.base.LiftButtonsBase;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class YTEClientPacketHelper {

    public static void openBlockEntityScreen(BlockPos blockPos) {
        getBlockEntity(blockPos, blockEntity -> {
            if (top.xfunny.mod.item.LiftCallButtonCustomizer.isOtisSeries3(blockEntity.data)) {
                final top.xfunny.mod.block.base.LiftPanelBase.BlockEntityBase panel =
                        (top.xfunny.mod.block.base.LiftPanelBase.BlockEntityBase) blockEntity.data;
                final Lift[] nearest = {null};
                final int[] nearestDistance = {Integer.MAX_VALUE};
                panel.forEachTrackPosition(track -> top.xfunny.mod.block.base.LiftPanelBase.LiftCheck(track, (floor, lift) -> {
                    int distance = blockPos.getManhattanDistance(new Vector3i(track.data));
                    if (distance < nearestDistance[0]) {
                        nearestDistance[0] = distance;
                        nearest[0] = lift;
                    }
                }));
                if (nearest[0] != null) {
                    openScreen(new top.xfunny.mod.client.screen.OtisSegmentScreen(nearest[0]),
                            screen -> screen instanceof top.xfunny.mod.client.screen.OtisSegmentScreen);
                } else {
                    ClientPlayerEntity player = MinecraftClient.getInstance().getPlayerMapped();
                    if (player != null) player.sendMessage(Text.cast(TextHelper.translatable("message.yte.call_customizer_unlinked")), true);
                }
            }
            else if (top.xfunny.mod.item.LiftCallButtonCustomizer.getProfile(blockEntity.data) != null) {
                final top.xfunny.mod.lift.LiftDotMatrixProfile profile = top.xfunny.mod.item.LiftCallButtonCustomizer.getProfile(blockEntity.data);
                final String fontModel = top.xfunny.mod.lift.LiftDotMatrixFixtures.fontModel(blockEntity.data);
                final Consumer<Consumer<BlockPos>> forEachTrack = blockEntity.data instanceof LiftButtonsBase.BlockEntityBase
                        ? ((LiftButtonsBase.BlockEntityBase) blockEntity.data)::forEachTrackPosition
                        : ((top.xfunny.mod.block.base.LiftPanelBase.BlockEntityBase) blockEntity.data)::forEachTrackPosition;
                final List<Lift> lifts = new ArrayList<>();
                forEachTrack.accept(track -> top.xfunny.mod.block.base.LiftPanelBase.LiftCheck(track, (floor, lift) -> {
                            if (!lifts.contains(lift)) lifts.add(lift);
                        }));
                // Use the same track-distance ordering and display count as the fixture renderer.
                lifts.sort(Comparator.<Lift>comparingInt(lift -> {
                    final int[] distance = {Integer.MAX_VALUE};
                    forEachTrack.accept(track -> {
                        if (lift.getFloorIndex(top.xfunny.mod.Init.blockPosToPosition(track)) >= 0) {
                            distance[0] = Math.min(distance[0], blockPos.getManhattanDistance(new Vector3i(track.data)));
                        }
                    });
                    return distance[0];
                }).thenComparingLong(Lift::getId));
                int displays = top.xfunny.mod.lift.LiftDotMatrixFixtures.displayCount(blockEntity.data);
                if (lifts.isEmpty()) {
                    final ClientPlayerEntity player = MinecraftClient.getInstance().getPlayerMapped();
                    if (player != null) player.sendMessage(Text.cast(TextHelper.translatable("message.yte.call_customizer_unlinked")), true);
                } else if (lifts.size() == 1 || displays == 1) {
                    openScreen(new LiftDotMatrixScreen(lifts.get(0), profile, fontModel), screen -> screen instanceof LiftDotMatrixScreen);
                } else {
                    openScreen(new LiftCallButtonSelectionScreen(new ArrayList<>(lifts.subList(0, Math.min(displays, lifts.size()))), profile, fontModel),
                            screen -> screen instanceof LiftCallButtonSelectionScreen);
                }
            }
            else if (blockEntity.data instanceof PATRS01RailwaySign.BlockEntity) {
                openScreen(new PATRS01RailwaySignScreen(blockPos),
                        screenExtension -> screenExtension instanceof PATRS01RailwaySignScreen);
            }
            else if (blockEntity.data instanceof LiftTrackMagneticVane.BlockEntity) {
                openScreen(new LiftTrackMagneticVaneScreen(blockPos, (LiftTrackMagneticVane.BlockEntity) blockEntity.data),
                        screenExtension -> screenExtension instanceof LiftTrackMagneticVaneScreen);
            }
            else if (blockEntity.data instanceof TestLiftButtons.BlockEntity) {
                openScreen(new GuangzhouRailwaySignScreen(blockPos),
                        screenExtension -> screenExtension instanceof GuangzhouRailwaySignScreen);
            }
        });
    }

    private static void openScreen(ScreenExtension screenExtension, Predicate<ScreenExtension> isInstance) {
        final MinecraftClient minecraftClient = MinecraftClient.getInstance();
        final Screen screen = minecraftClient.getCurrentScreenMapped();
        if (screen == null || screen.data instanceof ScreenExtension && !isInstance.test((ScreenExtension) screen.data)) {
            minecraftClient.openScreen(new Screen(screenExtension));
        }
    }

    private static void getBlockEntity(BlockPos blockPos, Consumer<BlockEntity> consumer) {
        final ClientWorld clientWorld = MinecraftClient.getInstance().getWorldMapped();
        if (clientWorld != null) {
            final BlockEntity blockEntity = clientWorld.getBlockEntity(blockPos);
            if (blockEntity != null) {
                consumer.accept(blockEntity);
            }
        }
    }
}
