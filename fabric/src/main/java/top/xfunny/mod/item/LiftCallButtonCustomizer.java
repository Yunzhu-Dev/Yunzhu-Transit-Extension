package top.xfunny.mod.item;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.ItemExtension;
import org.mtr.mapping.mapper.TextHelper;
import top.xfunny.mod.Init;
import top.xfunny.mod.block.HitachiButtonPAFC;
import top.xfunny.mod.packet.PacketYTEOpenBlockEntityScreen;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public final class LiftCallButtonCustomizer extends ItemExtension {
    public LiftCallButtonCustomizer(ItemSettings settings) {
        super(settings.maxCount(1));
    }

    public static top.xfunny.mod.lift.LiftDotMatrixProfile getProfile(Object entity) {
        return top.xfunny.mod.lift.LiftDotMatrixFixtures.profile(entity);
    }

    public static boolean isOtisSeries3(Object entity) {
        return entity instanceof top.xfunny.mod.block.OtisSeries3Screen1Odd.BlockEntity
                || entity instanceof top.xfunny.mod.block.OtisSeries3Screen1Even.BlockEntity;
    }

    public static boolean supports(Object entity) {
        return getProfile(entity) != null || isOtisSeries3(entity);
    }

    @Nonnull
    @Override
    public ActionResult useOnBlock2(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResult.PASS;
        World world = context.getWorld();
        BlockEntity entity = world.getBlockEntity(context.getBlockPos());
        if (entity == null || !supports(entity.data)) {
            if (!world.isClient()) player.sendMessage(Text.cast(TextHelper.translatable("message.yte.call_customizer_unsupported")), true);
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            Init.REGISTRY.sendPacketToClient(ServerPlayerEntity.cast(player), new PacketYTEOpenBlockEntityScreen(context.getBlockPos()));
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void addTooltips(ItemStack stack, @Nullable World world, List<MutableText> tooltip, TooltipContext options) {
        tooltip.add(TextHelper.translatable("tooltip.yte.lift_call_button_customizer").formatted(TextFormatting.GRAY));
    }
}
