package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.encumbrance.PackWeights;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * One block riding on a Wagon's deck, with its block entity's data (a chest's contents, a furnace's fuel) when it has
 * one. Taken off, it becomes the block's item carrying that data under vanilla's {@code BlockEntityTag}, which vanilla
 * puts back into the block entity when the item is placed, so nothing inside is lost on the way.
 */
public record DeckBlock(BlockState state, CompoundTag blockEntityData) {
    private static final String STATE_KEY = "State";
    static final String BLOCK_ENTITY_KEY = "BlockEntity";

    /** The block's item, carrying the block entity's data so placing it restores what was inside. */
    public ItemStack asItem() {
        ItemStack stack = new ItemStack(state.getBlock());
        if (!blockEntityData.isEmpty()) {
            stack.addTagElement(BlockItem.BLOCK_ENTITY_TAG, blockEntityData.copy());
        }
        return stack;
    }

    /** What the block and everything stored in it weigh, the same as carrying its item would. */
    public double weight() {
        return PackWeights.weightOf(asItem());
    }

    /** A block item's block, ready for the deck, with the data the item carries. */
    public static DeckBlock fromItem(BlockItem item, ItemStack stack) {
        CompoundTag carried = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
        return new DeckBlock(item.getBlock().defaultBlockState(), carried == null ? new CompoundTag() : carried.copy());
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put(STATE_KEY, NbtUtils.writeBlockState(state));
        if (!blockEntityData.isEmpty()) {
            tag.put(BLOCK_ENTITY_KEY, blockEntityData.copy());
        }
        return tag;
    }

    /** Empty when the saved block is gone (its mod was removed), so the spot frees up instead of holding air. */
    public static Optional<DeckBlock> load(CompoundTag tag, HolderGetter<Block> blocks) {
        BlockState state = NbtUtils.readBlockState(blocks, tag.getCompound(STATE_KEY));
        if (state.isAir()) {
            return Optional.empty();
        }
        CompoundTag blockEntityData = tag.contains(BLOCK_ENTITY_KEY, Tag.TAG_COMPOUND) ? tag.getCompound(BLOCK_ENTITY_KEY) : new CompoundTag();
        return Optional.of(new DeckBlock(state, blockEntityData));
    }
}
