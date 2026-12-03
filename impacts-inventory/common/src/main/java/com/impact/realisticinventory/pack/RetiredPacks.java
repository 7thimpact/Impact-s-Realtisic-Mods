package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns old packs into their new bags (see {@link RetiredPack}): the bag gets the old pack's NBT (contents, name,
 * enchantments, and dye where the new bag takes it), and items beyond the new bag's size come out through Give or drop.
 */
public final class RetiredPacks {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private RetiredPacks() {
    }

    /** The new bag for an old pack, or the stack itself when it isn't one. */
    public static ItemStack converted(ItemStack stack) {
        if (!(stack.getItem() instanceof RetiredPackItem retiredItem)) {
            return stack;
        }
        ItemStack bag = new ItemStack(InventoryItems.pack(retiredItem.retired().replacement()), stack.getCount());
        if (stack.getTag() != null) {
            bag.setTag(stack.getTag().copy());
        }
        return bag;
    }

    /** Server: replaces an old pack in the player's inventory (hands, pockets, armor or off hand) with its new bag. */
    public static void convertCarried(ServerPlayer player, ItemStack oldPack) {
        Inventory inventory = player.getInventory();
        for (int index = 0; index < inventory.getContainerSize(); index++) {
            if (inventory.getItem(index) == oldPack) {
                inventory.setItem(index, finishConversion(player, oldPack, "inventory"));
                return;
            }
        }
    }

    /** Server, every tick: old packs worn on the back or chest become their new bags. */
    public static void convertWorn(ServerPlayer player) {
        for (WornOn place : WornOn.values()) {
            ItemStack worn = WornSlots.get(player, place);
            if (worn.getItem() instanceof RetiredPackItem) {
                WornSlots.set(player, place, finishConversion(player, worn, place.name().toLowerCase(Locale.ROOT)));
            }
        }
    }

    private static ItemStack finishConversion(ServerPlayer player, ItemStack oldPack, String where) {
        ItemStack bag = converted(oldPack);
        List<ItemStack> itemsBeyondSize = new ArrayList<>();
        int slotCount = WornPack.slotCount(bag);
        PackContents.write(bag, PackContents.read(bag, slotCount, itemsBeyondSize));
        LOG.debug(InventoryLogCategories.PACKS, "old pack converted", "player", player.getGameProfile().getName(),
                "from", ResourceIds.itemId(oldPack.getItem()), "to", ResourceIds.itemId(bag.getItem()), "where", where,
                "handedOut", itemsBeyondSize.size());
        PackOverflow.handOut(player, itemsBeyondSize);
        return bag;
    }
}
