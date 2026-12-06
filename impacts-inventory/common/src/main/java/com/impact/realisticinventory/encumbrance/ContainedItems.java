package com.impact.realisticinventory.encumbrance;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The items other mods' containers keep in their own NBT, so what's inside them weighs something. Mods name their
 * storage all sorts of ways: an {@code Items} list on the item (bundles, Tool Belt's belts), {@code BlockEntityTag}
 * (shulker boxes, a chest taken off a Wagon's deck), an item handler under a key of the mod's own (Traveler's
 * Backpack's {@code Inventory}), loaded crossbow arrows. So every saved item stack anywhere in the item's NBT is found.
 * Containers that keep their contents outside the item (Sophisticated Backpacks) weigh a flat amount instead
 * ({@link SealedContainerWeights}). Only read, never written; equal NBT is read once ({@link ParsedContents}).
 */
public final class ContainedItems {
    // What vanilla writes for every saved item stack.
    private static final String ITEM_ID_KEY = "id";
    private static final String ITEM_COUNT_KEY = "Count";
    private static final ParsedContents PARSED = new ParsedContents();

    private ContainedItems() {
    }

    /** The stacks saved anywhere in this item's NBT. Shared and cached: read them, never change them. */
    public static List<ItemStack> of(ItemStack container) {
        CompoundTag tag = container.getTag();
        if (tag == null || tag.isEmpty()) {
            return List.of();
        }
        return PARSED.stacksIn(tag, ContainedItems::readStoredStacks);
    }

    // The item's own tag is never a stack itself: only what's stored under its keys.
    private static List<ItemStack> readStoredStacks(CompoundTag itemTag) {
        List<ItemStack> found = new ArrayList<>();
        itemTag.getAllKeys().forEach(key -> collectStoredStacks(itemTag.get(key), found));
        return found;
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
