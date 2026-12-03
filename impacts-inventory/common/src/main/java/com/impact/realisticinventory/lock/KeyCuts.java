package com.impact.realisticinventory.lock;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The cuts of a key or a lock: five pins, each cut 0 to 6 deep. A key opens a lock with the same cuts. They're saved as
 * {@code Cuts} on Inventory's own Key and Lock items, and as {@code LockCuts} on a locked Keyed Chest. The format (five
 * pins, depths 0 to 6) is fixed rather than a config value, since changing it would break every key already cut.
 */
public record KeyCuts(int[] depths) {
    public static final int PIN_COUNT = 5;
    public static final int DEEPEST_CUT = 6;
    public static final String ITEM_KEY = "Cuts";
    private static final String SEPARATOR = "-";

    public KeyCuts {
        depths = Arrays.copyOf(depths, PIN_COUNT);
        for (int pin = 0; pin < PIN_COUNT; pin++) {
            depths[pin] = Math.max(0, Math.min(DEEPEST_CUT, depths[pin]));
        }
    }

    public static KeyCuts uncut() {
        return new KeyCuts(new int[PIN_COUNT]);
    }

    /** The cuts saved on a key or lock item, if it was cut. */
    public static Optional<KeyCuts> of(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? Optional.empty() : read(tag, ITEM_KEY);
    }

    public static Optional<KeyCuts> read(CompoundTag tag, String key) {
        if (!tag.contains(key, Tag.TAG_INT_ARRAY)) {
            return Optional.empty();
        }
        return Optional.of(new KeyCuts(tag.getIntArray(key)));
    }

    public void write(CompoundTag tag, String key) {
        tag.putIntArray(key, depths);
    }

    public ItemStack applyTo(ItemStack stack) {
        write(stack.getOrCreateTag(), ITEM_KEY);
        return stack;
    }

    public boolean matches(KeyCuts other) {
        return Arrays.equals(depths, other.depths);
    }

    /** Like {@code 3-0-6-2-1}, for tooltips and the log. */
    public String describe() {
        return Arrays.stream(depths).mapToObj(Integer::toString).collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof KeyCuts cuts && matches(cuts);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(depths);
    }

    @Override
    public String toString() {
        return describe();
    }
}
