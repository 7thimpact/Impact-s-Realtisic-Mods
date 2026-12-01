package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The pack screen's sort button: partial stacks merge, and everything lines up from the first slot by item ID (which
 * keeps each mod's items together), then by NBT so alike stacks sit side by side.
 * Nothing is lost: the pack had room for every item before, and merging only frees slots.
 */
public final class PackSorting {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final Comparator<ItemStack> ITEM_ORDER = Comparator
            .comparing((ItemStack stack) -> ResourceIds.itemId(stack.getItem()).toString())
            .thenComparing(stack -> String.valueOf(stack.getTag()))
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

    private PackSorting() {
    }

    /** Server, from the sort button: sorts the open pack, if the player's open menu is one. */
    public static void sortOpenPack(ServerPlayer player) {
        if (!(player.containerMenu instanceof PackMenu menu) || !menu.stillValid(player)) {
            return;
        }
        // Each open pack is sorted within itself: their items stay apart.
        int stacksBefore = menu.sections().stream().mapToInt(section -> sort(section.container())).sum();
        menu.broadcastChanges();
        LOG.debug(InventoryLogCategories.PACKS, "pack sorted", "player", player.getGameProfile().getName(), "packs", menu.sections().size(),
                "stacksBefore", stacksBefore, "stacksAfter", menu.sections().stream().mapToInt(section -> countStacks(section.container())).sum());
    }

    /** Merges and orders the container's stacks from its first slot. Returns how many stacks it held before. */
    public static int sort(Container pack) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            ItemStack stack = pack.getItem(slot);
            if (!stack.isEmpty()) {
                stacks.add(stack.copy());
            }
        }
        List<ItemStack> sorted = merged(stacks);
        sorted.sort(ITEM_ORDER);
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            pack.setItem(slot, slot < sorted.size() ? sorted.get(slot) : ItemStack.EMPTY);
        }
        pack.setChanged();
        return stacks.size();
    }

    // Each stack tops up an earlier alike stack that has room before it takes a slot of its own.
    private static List<ItemStack> merged(List<ItemStack> stacks) {
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack incoming : stacks) {
            for (ItemStack existing : merged) {
                int room = existing.getMaxStackSize() - existing.getCount();
                if (room > 0 && ItemStack.isSameItemSameTags(existing, incoming)) {
                    int moved = Math.min(room, incoming.getCount());
                    existing.grow(moved);
                    incoming.shrink(moved);
                }
            }
            if (!incoming.isEmpty()) {
                merged.add(incoming);
            }
        }
        return merged;
    }

    private static int countStacks(Container pack) {
        int count = 0;
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            count += pack.getItem(slot).isEmpty() ? 0 : 1;
        }
        return count;
    }
}
