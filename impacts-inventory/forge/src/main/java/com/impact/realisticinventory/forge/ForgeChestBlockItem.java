package com.impact.realisticinventory.forge;

import com.impact.realisticinventory.forge.client.ChestItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** A chest's item on Forge: drawn as the chest itself ({@link ChestItemRenderer}), like vanilla's chest items. */
public final class ForgeChestBlockItem extends BlockItem {
    public ForgeChestBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ChestItemRenderer.instance();
            }
        });
    }
}
