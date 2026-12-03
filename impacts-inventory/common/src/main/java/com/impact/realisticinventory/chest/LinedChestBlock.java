package com.impact.realisticinventory.chest;

import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The Leather-Lined Chest: a wooden chest lined with leather, 54 slots for food and drink. It never joins another. */
public final class LinedChestBlock extends MaterialChestBlock {
    public LinedChestBlock(Properties properties) {
        super(ChestMaterial.WOOD, Chests.LINED_TEXTURE_NAME, false, properties, Chests::linedChestBlockEntityType);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new LinedChestBlockEntity(position, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(InventoryTranslations.LINED_STORAGE_TOOLTIP).withStyle(ChatFormatting.GRAY));
    }
}
