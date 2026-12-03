package com.impact.realisticinventory.encumbrance;

import com.impact.lib.weight.ItemWeights;
import com.impact.realisticinventory.carry.CarriedBlocks;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.pack.WornOn;
import com.impact.realisticinventory.pack.WornSlots;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Everything a player carries, weighed: the hands, the pockets and every other inventory slot, the cursor, worn
 * armor when {@code encumbrance.armorCounts} is on, the packs worn on the back and the chest (with what's inside), and
 * what's worn in other mods' slots when {@code encumbrance.otherWornCounts} is on (a Tool Belt's belt with its tools),
 * and a block carried in the arms with Carry On, with whatever is stored in it.
 * Packs and other mods' containers (belts, bundles, shulker boxes) count with their contents wherever they are. Works the same on the client and the server, from the
 * weights Lib works out from recipes.
 */
public final class CarriedWeight {
    private CarriedWeight() {
    }

    public static double of(Player player) {
        Inventory inventory = player.getInventory();
        double total = 0.0;
        for (ItemStack stack : inventory.items) {
            total += PackWeights.weightOf(stack);
        }
        for (ItemStack stack : inventory.offhand) {
            total += PackWeights.weightOf(stack);
        }
        if (InventoryServerConfig.get().encumbrance.isArmorCounted.get()) {
            for (ItemStack stack : inventory.armor) {
                total += ItemWeights.of(stack);
            }
        }
        total += PackWeights.weightOf(player.containerMenu.getCarried());
        for (WornOn place : WornOn.values()) {
            total += PackWeights.weightOf(WornSlots.get(player, place));
        }
        if (InventoryServerConfig.get().encumbrance.isOtherWornCounted.get()) {
            total += WornSlots.otherWornItems(player).stream().mapToDouble(PackWeights::weightOf).sum();
        }
        total += CarriedBlocks.carriedWeight(player);
        return total;
    }
}
