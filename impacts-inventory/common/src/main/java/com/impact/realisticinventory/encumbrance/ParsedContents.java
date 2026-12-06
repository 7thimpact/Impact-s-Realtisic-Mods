package com.impact.realisticinventory.encumbrance;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The item stacks read out of container items' NBT, remembered by the NBT's content. Weighing runs several times a
 * tick for every player, and reading a stack out of NBT is the costly part (Forge gathers its capabilities each time),
 * so equal NBT is read once. A changed tag is a new key, so a pack whose contents change is read again; the oldest
 * entries go once {@link #MAXIMUM_ENTRIES} is reached. Only weights are worked out from what it returns, live, so
 * new weight tables and config apply at once. The stacks it returns are shared: read them, never change them.
 */
final class ParsedContents {
    private static final int MAXIMUM_ENTRIES = 512;

    private final Map<CompoundTag, List<ItemStack>> stacksByTag = new LinkedHashMap<>(MAXIMUM_ENTRIES, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<CompoundTag, List<ItemStack>> eldest) {
            return size() > MAXIMUM_ENTRIES;
        }
    };

    /** The stacks {@code read} finds in this tag, read once per distinct tag. */
    List<ItemStack> stacksIn(CompoundTag tag, Function<CompoundTag, List<ItemStack>> read) {
        List<ItemStack> remembered = remembered(tag);
        if (remembered != null) {
            return remembered;
        }
        CompoundTag key = tag.copy();
        List<ItemStack> stacks = List.copyOf(read.apply(key));
        remember(key, stacks);
        return stacks;
    }

    // The client and the integrated server weigh players on their own threads.
    private synchronized List<ItemStack> remembered(CompoundTag tag) {
        return stacksByTag.get(tag);
    }

    private synchronized void remember(CompoundTag key, List<ItemStack> stacks) {
        stacksByTag.put(key, stacks);
    }
}
