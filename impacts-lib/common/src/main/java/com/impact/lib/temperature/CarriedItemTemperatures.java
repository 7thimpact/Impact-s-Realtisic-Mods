package com.impact.lib.temperature;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Items a player carries (inventory, both hands, the cursor) move toward the temperature around the player: the air,
 * or the water they're in. Packs insulate what's inside them, so pack contents are left alone. Runs once a second.
 */
public final class CarriedItemTemperatures {
    private static final int UPDATE_INTERVAL_TICKS = 20;

    private CarriedItemTemperatures() {
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % UPDATE_INTERVAL_TICKS != 0 || player.isSpectator()) {
            return;
        }
        Inventory inventory = player.getInventory();
        if (!isAnythingChanging(inventory, player.containerMenu.getCarried())) {
            return;
        }
        double surroundings = player.isInWater()
                ? Surroundings.waterAt(player.level(), player.blockPosition())
                : Surroundings.airAt(player.level(), player.blockPosition());
        double rounding = ItemTemperatures.roundingFor(player.level().getGameTime());
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            ItemStack kept = ItemTemperatures.exchange(stack, surroundings, UPDATE_INTERVAL_TICKS, 1.0, rounding);
            if (kept != stack) {
                inventory.setItem(slot, kept);
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        ItemStack keptCarried = ItemTemperatures.exchange(carried, surroundings, UPDATE_INTERVAL_TICKS, 1.0, rounding);
        if (keptCarried != carried) {
            player.containerMenu.setCarried(keptCarried);
        }
    }

    // Working out the surroundings is the costly part, so it's skipped when nothing carried has a temperature to change.
    private static boolean isAnythingChanging(Inventory inventory, ItemStack carried) {
        if (ItemTemperatures.needsUpdate(carried)) {
            return true;
        }
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (ItemTemperatures.needsUpdate(inventory.getItem(slot))) {
                return true;
            }
        }
        return false;
    }
}
