package top.xfunny.mod.item;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.ItemExtension;
import org.mtr.mapping.mapper.MinecraftServerHelper;
import org.mtr.mapping.mapper.TextHelper;
import org.mtr.mod.block.BlockLiftTrackFloor;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.LiftLookupResult;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.core.operation.YteUpdateDataResponse;
import top.xfunny.core.servlet.YteOperationType;
import top.xfunny.mod.Init;
import top.xfunny.mod.packet.YtePacketUpdateData;

import javax.annotation.Nonnull;

public class LiftConfigurationCopyBlueprint extends ItemExtension {
    private static final String KEY_CONFIG = "lift_config";

    public LiftConfigurationCopyBlueprint(ItemSettings itemSettings) {
        super(itemSettings.maxCount(1));
    }

    @Nonnull
    @Override
    public ActionResult useOnBlock2(ItemUsageContext context) {
        final World world = context.getWorld();
        final BlockPos pos = context.getBlockPos();
        final BlockEntity blockEntity = world.getBlockEntity(pos);
        final PlayerEntity player = context.getPlayer();
        if (player == null || blockEntity == null || !(blockEntity.data instanceof BlockLiftTrackFloor.BlockEntity)) {
            return super.useOnBlock2(context);
        }

        if (!world.isClient()) {
            lookupLift(world, pos, player, context.getHand());
        }
        return ActionResult.SUCCESS;
    }

    private void lookupLift(World world, BlockPos pos, PlayerEntity player, Hand hand) {
        final ItemStack stack = player.getStackInHand(hand);
        final String snapshot = readSnapshot(stack);
        final boolean copy = snapshot.isEmpty() || player.isSneaking();

        // 第一站是 MTR，按维度和楼层坐标查询电梯 ID。
        org.mtr.mod.Init.sendMessageC2S(LiftLookupResult.KEY, world.getServer(), world,
                Init.blockPosToPosition(pos), result -> {
                    if (result.getLiftId() == 0) {
                        notifyPlayer(player, "missing");
                        return;
                    }
                    // 第二站是 YTE，按 ID 读取该维度的配置。回调时玩家可能已换手或离开。
                    Init.sendMessageC2S(LiftLookupResult.KEY, world.getServer(), world, result, config -> {
                        if (!player.isAlive() || player.getEntityWorld().data != world.data ||
                                player.getStackInHand(hand).data != stack.data || !snapshot.equals(readSnapshot(stack))) {
                            return;
                        }
                        if (copy) {
                            stack.getOrCreateTag().putString(KEY_CONFIG, config.toBlueprint());
                            notifyPlayer(player, "copied");
                        } else {
                            applyConfig(world, player, snapshot, config);
                        }
                    }, YteLiftConfig.class);
                }, LiftLookupResult.class);
    }

    private static String readSnapshot(ItemStack stack) {
        final CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(KEY_CONFIG);
    }

    private static void applyConfig(World world, PlayerEntity player, String snapshot, YteLiftConfig target) {
        final YteLiftConfig config = target.withBlueprint(snapshot);
        if (config == null) {
            notifyPlayer(player, "invalid");
            return;
        }

        // 这里只序列化请求，真正执行更新时由 YteOperationProcessor 绑定目标模拟器。
        Init.sendMessageC2S(YteOperationType.UPDATE_DATA, world.getServer(), world,
                new YteUpdateDataRequest(config, null), response -> {
                    final YtePacketUpdateData packet = YtePacketUpdateData.fromResponse(response);
                    MinecraftServerHelper.iteratePlayers(ServerWorld.cast(world),
                            recipient -> Init.REGISTRY.sendPacketToClient(recipient, packet));
                    notifyPlayer(player, "applied");
                }, YteUpdateDataResponse.class);
    }

    @Override
    public void useWithoutResult(World world, PlayerEntity player, Hand hand) {
        if (!world.isClient() && player.isSneaking()) {
            final CompoundTag tag = player.getStackInHand(hand).getTag();
            if (tag != null && !tag.getString(KEY_CONFIG).isEmpty()) {
                tag.remove(KEY_CONFIG);
                notifyPlayer(player, "cleared");
            }
        }
    }

    private static void notifyPlayer(PlayerEntity player, String key) {
        player.sendMessage(Text.cast(TextHelper.translatable("message.yte.blueprint." + key)), true);
    }
}
