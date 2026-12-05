package uk.iwaservice.squadtp.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import uk.iwaservice.squadtp.squad.ReviveSystem;

/**
 * Revive tool: hold right-click to charge, release while aiming at a downed player to shock them back.
 * Aimed at a living non-ally it downs them instead; see {@link ReviveSystem#aedShock}.
 * Client rendering / arm pose are registered in ClientModEvents (RegisterClientExtensionsEvent).
 */
public class AedItem extends Item {

    /** Charge time (1.5 s); hardcoded because the client renderer needs the same value. */
    public static final int CHARGE_TICKS = 30;

    public AedItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && ReviveSystem.isDowned(player.getUUID())) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (entity instanceof ServerPlayer sp && getUseDuration(stack, entity) - remaining == CHARGE_TICKS) {
            sp.playNotifySound(uk.iwaservice.squadtp.ModRegistry.AED_CHARGED.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            sp.displayClientMessage(Component.translatable("squadtp.msg.aed_charged"), true);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (entity instanceof ServerPlayer sp && getUseDuration(stack, entity) - remaining >= CHARGE_TICKS) {
            ReviveSystem.aedShock(sp);
        }
    }
}
