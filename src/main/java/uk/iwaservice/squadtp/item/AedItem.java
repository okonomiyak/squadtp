package uk.iwaservice.squadtp.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import uk.iwaservice.squadtp.client.DefibPaddlesItemRenderer;
import uk.iwaservice.squadtp.squad.ReviveSystem;

import java.util.function.Consumer;

/**
 * Revive tool: hold right-click to charge, release while aiming at a downed player to shock them back.
 * Aimed at a living non-ally it downs them instead; see {@link ReviveSystem#aedShock}.
 */
public class AedItem extends Item {

    /** Charge time (1.5 s); hardcoded because the client renderer needs the same value. */
    public static final int CHARGE_TICKS = 30;

    public AedItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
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
        if (entity instanceof ServerPlayer sp && getUseDuration(stack) - remaining == CHARGE_TICKS) {
            sp.playNotifySound(SoundEvents.NOTE_BLOCK_PLING.get(), SoundSource.PLAYERS, 1.0f, 2.0f);
            sp.displayClientMessage(Component.translatable("squadtp.msg.aed_charged"), true);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (entity instanceof ServerPlayer sp && getUseDuration(stack) - remaining >= CHARGE_TICKS) {
            ReviveSystem.aedShock(sp);
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private DefibPaddlesItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new DefibPaddlesItemRenderer();
                return renderer;
            }
        });
    }
}
