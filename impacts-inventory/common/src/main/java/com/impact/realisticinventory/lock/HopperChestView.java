package com.impact.realisticinventory.lock;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.stream.IntStream;

/**
 * What a vanilla hopper sees of a Keyed Chest (single or double): every slot while it's unlocked, and none while either
 * half is locked. Vanilla's double-chest container lets hoppers take from both halves without asking each one, so the
 * block hands hoppers this view instead.
 */
record HopperChestView(Container chest, boolean isGuarded) implements WorldlyContainer {
    private static final int[] NO_SLOTS = new int[0];

    @Override
    public int[] getSlotsForFace(Direction side) {
        return isGuarded ? NO_SLOTS : IntStream.range(0, chest.getContainerSize()).toArray();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !isGuarded && chest.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !isGuarded;
    }

    @Override
    public int getContainerSize() {
        return chest.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return chest.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return chest.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return chest.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return chest.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        chest.setItem(slot, stack);
    }

    @Override
    public void setChanged() {
        chest.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return chest.stillValid(player);
    }

    @Override
    public void clearContent() {
        chest.clearContent();
    }
}
