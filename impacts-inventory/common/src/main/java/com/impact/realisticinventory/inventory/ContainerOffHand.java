package com.impact.realisticinventory.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Optional;

/** The off-hand slot Inventory adds to other containers' menus, beside the player's first hotbar slot. */
public final class ContainerOffHand {
    /** Left of the first hotbar slot, like the gap before vanilla's off-hand slot on the hotbar. */
    private static final int LEFT_OF_HOTBAR = 26;

    private ContainerOffHand() {
    }

    /** A new off-hand slot for a menu with the player's inventory in it, or nothing when it has none or already shows the off hand. */
    public static Optional<Slot> slotFor(List<Slot> slots) {
        Optional<Slot> firstHotbarSlot = slots.stream()
                .filter(slot -> slot.container instanceof Inventory && slot.getContainerSlot() == InventoryLayout.MAIN_HAND_INDEX).findFirst();
        boolean showsOffHand = slots.stream()
                .anyMatch(slot -> slot.container instanceof Inventory && slot.getContainerSlot() == InventoryLayout.OFF_HAND_INDEX);
        if (firstHotbarSlot.isEmpty() || showsOffHand) {
            return Optional.empty();
        }
        Slot hotbar = firstHotbarSlot.get();
        return Optional.of(new Slot(hotbar.container, InventoryLayout.OFF_HAND_INDEX, hotbar.x - LEFT_OF_HOTBAR, hotbar.y));
    }
}
