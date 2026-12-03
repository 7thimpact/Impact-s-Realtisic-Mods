package com.impact.realisticinventory.encumbrance;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The items other mods' containers keep in their own NBT, so what's inside them weighs something: an {@code Items}
 * list on the item (bundles, Tool Belt's belts) or under {@code BlockEntityTag} (shulker boxes and other picked-up
 * containers). Only read, never written.
 */
public final class ContainedItems {
    private static final String ITEMS_KEY = "Items";
    private static final String BLOCK_ENTITY_KEY = "BlockEntityTag";

    private ContainedItems() {
    }

    public static List<ItemStack> of(ItemStack container) {
        CompoundTag tag = container.getTag();
        if (tag == null) {
            return List.of();
        }
        List<ItemStack> contained = new ArrayList<>(read(tag));
        if (tag.contains(BLOCK_ENTITY_KEY, Tag.TAG_COMPOUND)) {
            contained.addAll(read(tag.getCompound(BLOCK_ENTITY_KEY)));
        }
        return contained;
    }

    private static List<ItemStack> read(CompoundTag tag) {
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
}
