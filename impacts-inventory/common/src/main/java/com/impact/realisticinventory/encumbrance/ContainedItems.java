package com.impact.realisticinventory.encumbrance;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The items other mods' containers keep in their own NBT, so what's inside them weighs something: an {@code Items}
 * list on the item (bundles, Tool Belt's belts), and anything stored under {@code BlockEntityTag} (shulker boxes, a
 * chest taken off a Wagon's deck, a jukebox's record, a modded block's inventory). Block entities name their storage
 * all sorts of ways, so every saved item stack in that data is found, wherever it sits. Only read, never written.
 */
public final class ContainedItems {
    private static final String ITEMS_KEY = "Items";
    private static final String BLOCK_ENTITY_KEY = "BlockEntityTag";
    // What vanilla writes for every saved item stack.
    private static final String ITEM_ID_KEY = "id";
    private static final String ITEM_COUNT_KEY = "Count";

    private ContainedItems() {
    }

    public static List<ItemStack> of(ItemStack container) {
        CompoundTag tag = container.getTag();
        if (tag == null) {
            return List.of();
        }
        List<ItemStack> contained = new ArrayList<>(readItemsList(tag));
        if (tag.contains(BLOCK_ENTITY_KEY, Tag.TAG_COMPOUND)) {
            collectStoredStacks(tag.getCompound(BLOCK_ENTITY_KEY), contained);
        }
        return contained;
    }

    private static List<ItemStack> readItemsList(CompoundTag tag) {
        if (!tag.contains(ITEMS_KEY, Tag.TAG_LIST)) {
            return List.of();
        }
        ListTag entries = tag.getList(ITEMS_KEY, Tag.TAG_COMPOUND);
        List<ItemStack> stacks = new ArrayList<>();
        for (int entry = 0; entry < entries.size(); entry++) {
            ItemStack stack = ItemStack.of(entries.getCompound(entry));
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    // A found stack isn't searched further: what it holds itself is weighed with it (PackWeights.weightOf).
    private static void collectStoredStacks(Tag tag, List<ItemStack> found) {
        if (tag instanceof CompoundTag compound && isItemStack(compound)) {
            ItemStack stack = ItemStack.of(compound);
            if (!stack.isEmpty()) {
                found.add(stack);
            }
            return;
        }
        if (tag instanceof CompoundTag compound) {
            compound.getAllKeys().forEach(key -> collectStoredStacks(compound.get(key), found));
        }
        if (tag instanceof ListTag list) {
            list.forEach(entry -> collectStoredStacks(entry, found));
        }
    }

    private static boolean isItemStack(CompoundTag compound) {
        return compound.contains(ITEM_ID_KEY, Tag.TAG_STRING) && compound.contains(ITEM_COUNT_KEY, Tag.TAG_ANY_NUMERIC);
    }
}
