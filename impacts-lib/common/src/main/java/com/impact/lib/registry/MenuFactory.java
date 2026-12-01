package com.impact.lib.registry;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Builds the client's copy of a menu that needs nothing beyond its container ID and the player's inventory. */
@FunctionalInterface
public interface MenuFactory<M extends AbstractContainerMenu> {
    M create(int containerId, Inventory playerInventory);
}
