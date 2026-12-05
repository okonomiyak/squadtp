package uk.iwaservice.squadtp.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import uk.iwaservice.squadtp.client.DefibPaddlesItemRenderer;

import java.util.function.Consumer;

/** Revive tool; only differs from a plain item by its custom (animated paddles) renderer. */
public class AedItem extends Item {

    public AedItem(Properties properties) {
        super(properties);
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
