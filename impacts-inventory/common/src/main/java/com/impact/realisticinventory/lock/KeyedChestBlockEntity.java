package com.impact.realisticinventory.lock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A Keyed Chest's 27 slots and its lock. It's a plain vanilla container rather than a Forge one on purpose: hoppers
 * then ask it which slots they may reach ({@link WorldlyContainer}), and a locked chest answers none.
 */
public final class KeyedChestBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int SLOT_COUNT = 27;
    private static final String LOCK_KEY = "LockCuts";
    private static final int[] NO_SLOTS = new int[0];
    private static final int[] EVERY_SLOT = IntStream.range(0, SLOT_COUNT).toArray();
    private static final double REACH_SQUARED = 64.0;
    private static final double BLOCK_CENTER = 0.5;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private Optional<KeyCuts> lock = Optional.empty();

    public KeyedChestBlockEntity(BlockPos position, BlockState state) {
        super(Locks.keyedChestBlockEntityType(), position, state);
    }

    public Optional<KeyCuts> lock() {
        return lock;
    }

    public boolean isLocked() {
        return lock.isPresent();
    }

    public void setLock(Optional<KeyCuts> newLock) {
        lock = newLock;
        setChanged();
    }

    public Component displayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        boolean isSameBlock = level != null && level.getBlockEntity(worldPosition) == this;
        return isSameBlock && player.distanceToSqr(worldPosition.getX() + BLOCK_CENTER, worldPosition.getY() + BLOCK_CENTER,
                worldPosition.getZ() + BLOCK_CENTER) <= REACH_SQUARED;
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return isLocked() ? NO_SLOTS : EVERY_SLOT;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !isLocked();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !isLocked();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        lock = KeyCuts.read(tag, LOCK_KEY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        lock.ifPresent(cuts -> cuts.write(tag, LOCK_KEY));
    }
}
