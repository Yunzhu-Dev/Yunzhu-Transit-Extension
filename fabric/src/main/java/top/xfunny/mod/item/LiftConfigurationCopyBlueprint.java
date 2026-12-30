package top.xfunny.mod.item;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.ItemExtension;
import org.mtr.mapping.mapper.MinecraftServerHelper;
import org.mtr.mapping.mapper.TextHelper;
import org.mtr.mod.block.BlockLiftTrackFloor;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.LiftLookupResult;
import top.xfunny.core.operation.MtrLiftConfig;
import top.xfunny.core.operation.MtrLiftConfigApplyRequest;
import top.xfunny.core.operation.MtrLiftConfigApplyResponse;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.core.operation.YteUpdateDataResponse;
import top.xfunny.core.servlet.YteOperationType;
import top.xfunny.mod.Init;
import top.xfunny.mod.packet.YtePacketUpdateData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class LiftConfigurationCopyBlueprint extends ItemExtension {
    private static final String KEY_CONFIG = "lift_config";
    private static final String KEY_MTR_CONFIG = "mtr_config";


    // 用于在tooltip中展示复制源的电梯坐标
    private static final String KEY_POS_X = "lift_pos_x";
    private static final String KEY_POS_Y = "lift_pos_y";
    private static final String KEY_POS_Z = "lift_pos_z";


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
        final String mtrSnapshot = readMtrSnapshot(stack);
        final boolean copy = snapshot.isEmpty() || player.isSneaking();//潜行复制

        // 第一站是 MTR，按维度和楼层坐标查询电梯 ID，并带回 MTR 电梯外观配置快照。
        org.mtr.mod.Init.sendMessageC2S(LiftLookupResult.KEY, world.getServer(), world,
                Init.blockPosToPosition(pos), result -> {
                    if (result.getLiftId() == 0) {
                        notifyPlayer(player, "missing");
                        return;
                    }
                    // 第二站是 YTE，按 ID 读取该维度的配置。回调时玩家可能已换手或离开。
                    Init.sendMessageC2S(LiftLookupResult.KEY, world.getServer(), world, result, config -> {
                        if (!player.isAlive() || player.getEntityWorld().data != world.data ||
                                player.getStackInHand(hand).data != stack.data || !snapshot.equals(readSnapshot(stack))
                                || !mtrSnapshot.equals(readMtrSnapshot(stack))) {
                            return;
                        }
                        if (copy) {
                            final MtrLiftConfig mtrConfig = result.getMtrConfig();
                            if (mtrConfig == null) {
                                notifyPlayer(player, "invalid");
                                return;
                            }
                            final CompoundTag tag = stack.getOrCreateTag();
                            tag.putString(KEY_CONFIG, config.toBlueprint());
                            tag.putString(KEY_MTR_CONFIG, Utilities.getJsonObjectFromData(mtrConfig).toString());

                            tag.putInt(KEY_POS_X, pos.getX());
                            tag.putInt(KEY_POS_Y, pos.getY());
                            tag.putInt(KEY_POS_Z, pos.getZ());
                            notifyPlayer(player, "copied");
                        } else {
                            final MtrLiftConfig mtrConfig = parseMtrConfig(mtrSnapshot);
                            if (mtrConfig == null) {
                                notifyPlayer(player, "invalid");
                                return;
                            }
                            applyConfig(world, player, snapshot, mtrConfig, config);
                        }
                    }, YteLiftConfig.class);
                }, LiftLookupResult.class);
    }

    private static String readSnapshot(ItemStack stack) {
        final CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(KEY_CONFIG);
    }

    private static String readMtrSnapshot(ItemStack stack) {
        final CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(KEY_MTR_CONFIG);
    }

    @Nullable
    private static MtrLiftConfig parseMtrConfig(String snapshot) {
        if (snapshot.isEmpty()) {
            return null;
        }
        try {
            return new MtrLiftConfig(new JsonReader(Utilities.parseJson(snapshot)));
        } catch (Exception e) {
            return null;
        }
    }

    private static void applyConfig(World world, PlayerEntity player, String snapshot,
            MtrLiftConfig mtrConfig, YteLiftConfig target) {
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

        // MTR 侧：按目标 liftId 在对应维度的 MTR 模拟器里原地写入外观配置。
        org.mtr.mod.Init.sendMessageC2S(MtrLiftConfigApplyRequest.KEY, world.getServer(), world,
                new MtrLiftConfigApplyRequest(target.getId(), mtrConfig), response -> {
                    if (!response.isSuccess()) {
                        notifyPlayer(player, "invalid");
                    }
                }, MtrLiftConfigApplyResponse.class);
    }

    @Override
    public void useWithoutResult(World world, PlayerEntity player, Hand hand) {
        if (!world.isClient() && player.isSneaking()) {
            final CompoundTag tag = player.getStackInHand(hand).getTag();
            if (tag != null && (!tag.getString(KEY_CONFIG).isEmpty() || !tag.getString(KEY_MTR_CONFIG).isEmpty())) {
                tag.remove(KEY_CONFIG);
                tag.remove(KEY_MTR_CONFIG);
                tag.remove(KEY_POS_X);
                tag.remove(KEY_POS_Y);
                tag.remove(KEY_POS_Z);
                notifyPlayer(player, "cleared");
            }
        }
    }

    private static void notifyPlayer(PlayerEntity player, String key) {
        player.sendMessage(Text.cast(TextHelper.translatable("message.yte.blueprint." + key)), true);
    }

    @Override
    public void addTooltips(ItemStack stack, @Nullable World world, List<MutableText> tooltip, TooltipContext options) {
        if (!readSnapshot(stack).isEmpty()) {
            final CompoundTag tag = stack.getTag();
            if (tag != null && tag.contains(KEY_POS_X) && tag.contains(KEY_POS_Y) && tag.contains(KEY_POS_Z)) {
                tooltip.add(TextHelper.translatable(
                        "tooltip.yte.blueprint.written_pos",
                        tag.getInt(KEY_POS_X),
                        tag.getInt(KEY_POS_Y),
                        tag.getInt(KEY_POS_Z)
                ).formatted(TextFormatting.GREEN));
            }
        }
    }


}
