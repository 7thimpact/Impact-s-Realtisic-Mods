package com.impact.realisticinventory.chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The Leather-Lined Chest's 54 slots, which take only food and drink. */
public final class LinedChestBlockEntity extends MaterialChestBlockEntity implements LinedStorageContainer {
    public LinedChestBlockEntity(BlockPos position, BlockState state) {
        super(Chests.linedChestBlockEntityType(), position, state);
        setItems(NonNullList.withSize(LinedStorage.SLOT_COUNT, ItemStack.EMPTY));
    }

    @Override
    public int getContainerSize() {
        return LinedStorage.SLOT_COUNT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return LinedStorage.accepts(stack);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return LinedStorage.menu(containerId, playerInventory, this);
    }
}
