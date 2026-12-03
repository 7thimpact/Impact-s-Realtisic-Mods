package com.impact.realisticinventory.chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The Leather-Lined Barrel's 54 slots, which take only food and drink; the lid opens while someone looks inside. */
public final class LinedBarrelBlockEntity extends RandomizableContainerBlockEntity implements LinedStorageContainer {
    private static final float SOUND_VOLUME = 0.5F;
    private static final float SOUND_PITCH_BASE = 0.9F;
    private static final float SOUND_PITCH_SPREAD = 0.1F;
    private static final double BLOCK_CENTER = 0.5;

    private NonNullList<ItemStack> items = NonNullList.withSize(LinedStorage.SLOT_COUNT, ItemStack.EMPTY);
    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos position, BlockState state) {
            playSound(state, SoundEvents.BARREL_OPEN);
            setOpen(state, true);
        }

        @Override
        protected void onClose(Level level, BlockPos position, BlockState state) {
            playSound(state, SoundEvents.BARREL_CLOSE);
            setOpen(state, false);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos position, BlockState state, int previousCount, int count) {
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == LinedBarrelBlockEntity.this;
        }
    };

    public LinedBarrelBlockEntity(BlockPos position, BlockState state) {
        super(Chests.linedBarrelBlockEntityType(), position, state);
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
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> newItems) {
        items = newItems;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return LinedStorage.menu(containerId, playerInventory, this);
    }

    @Override
    public void startOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null) {
            openers.incrementOpeners(player, level, worldPosition, getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null) {
            openers.decrementOpeners(player, level, worldPosition, getBlockState());
        }
    }

    public void recheckOpen() {
        if (!isRemoved() && level != null) {
            openers.recheckOpeners(level, worldPosition, getBlockState());
        }
    }

    private void setOpen(BlockState state, boolean isOpen) {
        if (level != null) {
            level.setBlock(worldPosition, state.setValue(BarrelBlock.OPEN, isOpen), 3);
        }
    }

    private void playSound(BlockState state, SoundEvent sound) {
        if (level == null) {
            return;
        }
        Direction facing = state.getValue(BarrelBlock.FACING);
        double x = worldPosition.getX() + BLOCK_CENTER + facing.getStepX() * BLOCK_CENTER;
        double y = worldPosition.getY() + BLOCK_CENTER + facing.getStepY() * BLOCK_CENTER;
        double z = worldPosition.getZ() + BLOCK_CENTER + facing.getStepZ() * BLOCK_CENTER;
        level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, SOUND_VOLUME, level.random.nextFloat() * SOUND_PITCH_SPREAD + SOUND_PITCH_BASE);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, items);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, items);
        }
    }
}
