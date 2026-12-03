package com.impact.realisticinventory.cart;

import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/** The blocks on one Wagon's deck, by spot ({@link DeckSpots}). Saved with the wagon under {@code Deck}. */
public final class WagonDeck {
    private static final String SPOT_KEY = "Spot";

    private final List<Optional<DeckBlock>> spots = new ArrayList<>(Collections.nCopies(DeckSpots.SPOT_COUNT, Optional.empty()));

    public Optional<DeckBlock> at(int spot) {
        return spots.get(spot);
    }

    public boolean isFree(int spot) {
        return spots.get(spot).isEmpty();
    }

    public boolean isEmpty() {
        return spots.stream().allMatch(Optional::isEmpty);
    }

    public OptionalInt firstFreeSpot() {
        return IntStream.range(0, DeckSpots.SPOT_COUNT).filter(this::isFree).findFirst();
    }

    /** The filled spot furthest along the deck: the last one loaded when blocks went on in order. */
    public OptionalInt lastFilledSpot() {
        return IntStream.range(0, DeckSpots.SPOT_COUNT).map(index -> DeckSpots.SPOT_COUNT - 1 - index).filter(spot -> !isFree(spot)).findFirst();
    }

    public void put(int spot, DeckBlock block) {
        spots.set(spot, Optional.of(block));
    }

    public Optional<DeckBlock> take(int spot) {
        Optional<DeckBlock> taken = spots.get(spot);
        spots.set(spot, Optional.empty());
        return taken;
    }

    /** Takes every block off, for when the wagon breaks. */
    public List<DeckBlock> takeAll() {
        List<DeckBlock> taken = spots.stream().flatMap(Optional::stream).toList();
        Collections.fill(spots, Optional.empty());
        return taken;
    }

    public int blockCount() {
        return (int) spots.stream().filter(Optional::isPresent).count();
    }

    /** What every block on the deck and everything stored in them weigh. */
    public double weight() {
        return spots.stream().flatMap(Optional::stream).mapToDouble(DeckBlock::weight).sum();
    }

    public ListTag save() {
        ListTag saved = new ListTag();
        for (int spot = 0; spot < DeckSpots.SPOT_COUNT; spot++) {
            int savedSpot = spot;
            spots.get(spot).ifPresent(block -> {
                CompoundTag entry = block.save();
                entry.putByte(SPOT_KEY, (byte) savedSpot);
                saved.add(entry);
            });
        }
        return saved;
    }

    /** What clients need to draw the deck: each block's state, without what's stored in it. */
    public ListTag saveForClients() {
        ListTag saved = save();
        saved.forEach(entry -> ((CompoundTag) entry).remove(DeckBlock.BLOCK_ENTITY_KEY));
        return saved;
    }

    public void load(ListTag saved, HolderGetter<Block> blocks) {
        Collections.fill(spots, Optional.empty());
        for (Tag entry : saved) {
            CompoundTag spotTag = (CompoundTag) entry;
            int spot = spotTag.getByte(SPOT_KEY);
            if (spot >= 0 && spot < DeckSpots.SPOT_COUNT) {
                spots.set(spot, DeckBlock.load(spotTag, blocks));
            }
        }
    }
}
