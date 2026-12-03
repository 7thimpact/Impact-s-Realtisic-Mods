package com.impact.realisticinventory.chest;

import com.impact.realisticinventory.pack.InventoryTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The Leather-Lined Chest and Barrel hold only what feeds or waters you: anything edible, and the drinks and water
 * containers in {@code #impactsinventory:lined_storage_accepts} (water bottles, milk, other mods' canteens by tag or ID).
 * Their slots refuse everything else ({@code SlotLocksMixin} asks {@link LinedStorageContainer}), and so do hoppers.
 */
public final class LinedStorage {
    public static final int ROWS = 6;
    public static final int SLOT_COUNT = ROWS * 9;

    private LinedStorage() {
    }

    public static boolean accepts(ItemStack stack) {
        return stack.isEmpty() || stack.isEdible() || stack.is(InventoryTags.LINED_STORAGE_ACCEPTS);
    }

    /** The menu over a lined container: a vanilla six-row chest menu, under Inventory's own menu type. */
    public static ChestMenu menu(int containerId, Inventory playerInventory, LinedStorageContainer container) {
        return new ChestMenu(Chests.linedMenuType(), containerId, playerInventory, container, ROWS);
    }

    /** The client's copy: its stand-in container refuses the same items, so the client predicts the refusals. */
    static ChestMenu clientMenu(int containerId, Inventory playerInventory) {
        return menu(containerId, playerInventory, new ClientLinedContainer());
    }

    private static final class ClientLinedContainer extends SimpleContainer implements LinedStorageContainer {
        private ClientLinedContainer() {
            super(SLOT_COUNT);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return accepts(stack);
        }
    }
}
