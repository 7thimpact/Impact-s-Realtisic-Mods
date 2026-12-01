package com.impact.lib.temperature;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * An item stack's own temperature, for food and drink alike: hot from the fire, cold from the snow. Saved as whole °F
 * under {@value #TEMPERATURE_KEY}, so stacks that match still stack. An item without one is at its surroundings'
 * temperature. Items move toward their surroundings over time ({@code temperature.itemCoolingSeconds}): the bigger the
 * gap, the faster, so a hot pebble cools quickly in the snow and slowly in a desert. Once within
 * {@code temperature.settleWithin} of its surroundings an item loses its own temperature.
 */
public final class ItemTemperatures {
    public static final String TEMPERATURE_KEY = ImpactsLib.MOD_ID + ":temperature";
    /**
     * Items that take on a cold or hot container's temperature (foods and drinks, added by Food and Vitality), so they
     * come out of an icy chest still cold. Other items only keep a temperature something gave them.
     */
    public static final TagKey<Item> TAKES_TEMPERATURE = TagKey.create(Registries.ITEM, ResourceIds.of(ImpactsLib.MOD_ID, "takes_temperature"));
    private static final double TICKS_PER_SECOND = 20.0;
    private static final Map<Item, TemperatureChange> CHANGES = new ConcurrentHashMap<>();
    private static final List<ItemAging> AGINGS = new CopyOnWriteArrayList<>();

    private ItemTemperatures() {
    }

    /** What an item turns into at a temperature (a bowl of water freezing, ice cubes melting), or nothing. */
    @FunctionalInterface
    public interface TemperatureChange {
        Optional<ItemStack> changedAt(ItemStack stack, double fahrenheit);
    }

    /** The rounding threshold every stack updated this tick shares, so equal stacks round the same way and keep stacking. */
    public static double roundingFor(long gameTime) {
        return RandomSource.create(gameTime).nextDouble();
    }

    /** Registers what an item turns into as its temperature changes. Called once per item, during mod construction. */
    public static void registerChange(Item item, TemperatureChange change) {
        CHANGES.put(item, change);
    }

    /** Registers something that ages items as time passes (Food's spoiling). Called once, during mod construction. */
    public static void registerAging(ItemAging aging) {
        AGINGS.add(aging);
    }

    /**
     * Whether time passing matters to the stack: it has its own temperature, its item changes with temperature, or
     * something ages it. Others are skipped.
     */
    public static boolean needsUpdate(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return get(stack).isPresent() || CHANGES.containsKey(stack.getItem()) || AGINGS.stream().anyMatch(aging -> aging.ages(stack));
    }

    /**
     * Lets time pass for a stack: it warms or cools toward its surroundings ({@link #exchange}), then ages at its
     * temperature. Returns the stack to keep in its place.
     *
     * @param speedup how many times faster than usual it warms or cools (aging doesn't speed up)
     */
    public static ItemStack passTime(ItemStack stack, double surroundings, long elapsedTicks, double speedup, long gameTime) {
        double rounding = roundingFor(gameTime);
        ItemStack kept = exchange(stack, surroundings, elapsedTicks, speedup, rounding);
        return age(kept, of(kept, surroundings), elapsedTicks, gameTime, rounding);
    }

    /** Only the aging part of {@link #passTime}: for stacks whose temperature something else keeps (insulated packs). */
    public static ItemStack age(ItemStack stack, double fahrenheit, long elapsedTicks, long gameTime, double rounding) {
        ItemStack kept = stack;
        for (ItemAging aging : AGINGS) {
            if (!kept.isEmpty() && aging.ages(kept)) {
                kept = aging.aged(kept, fahrenheit, elapsedTicks, gameTime, rounding);
            }
        }
        return kept;
    }

    /** The stack's own temperature, if it has one. */
    public static OptionalInt get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TEMPERATURE_KEY)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(tag.getInt(TEMPERATURE_KEY));
    }

    /** The stack's temperature: its own, or else its surroundings'. */
    public static double of(ItemStack stack, double surroundings) {
        OptionalInt own = get(stack);
        return own.isPresent() ? own.getAsInt() : surroundings;
    }

    /** Gives the stack a temperature, rounded to whole °F. */
    public static void set(ItemStack stack, double fahrenheit) {
        stack.getOrCreateTag().putInt(TEMPERATURE_KEY, (int) Math.round(fahrenheit));
    }

    /** Takes the stack's own temperature away: it's at its surroundings' again. */
    public static void clear(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        tag.remove(TEMPERATURE_KEY);
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
    }

    /**
     * Moves the stack toward its surroundings for the time that passed, then applies its item's change (freezing,
     * melting) if any. Returns the stack to keep in its place: the same one, changed in place, or a new one.
     *
     * @param speedup  how many times faster than usual (an item lying in water changes faster)
     * @param rounding the tick's shared rounding threshold ({@link #roundingFor}), so equal stacks round the same way
     */
    public static ItemStack exchange(ItemStack stack, double surroundings, long elapsedTicks, double speedup, double rounding) {
        if (stack.isEmpty()) {
            return stack;
        }
        OptionalInt own = get(stack);
        if (own.isPresent()) {
            moveToward(stack, own.getAsInt(), surroundings, elapsedTicks * speedup, rounding);
        }
        TemperatureChange change = CHANGES.get(stack.getItem());
        if (change == null) {
            return stack;
        }
        return change.changedAt(stack, of(stack, surroundings)).orElse(stack);
    }

    private static void moveToward(ItemStack stack, int own, double surroundings, double effectiveTicks, double rounding) {
        LibServerConfig.TemperatureSettings settings = LibServerConfig.get().temperature;
        double coolingTicks = settings.itemCoolingSeconds.get() * TICKS_PER_SECOND;
        double exact = surroundings + (own - surroundings) * Math.exp(-effectiveTicks / coolingTicks);
        if (Math.abs(exact - surroundings) <= settings.settleWithin.get()) {
            clear(stack);
            return;
        }
        set(stack, roundShared(exact, rounding));
    }

    // Rounds up when the fraction beats the tick's shared threshold: on average slow changes still add up, and two equal
    // stacks stay equal.
    private static double roundShared(double exact, double rounding) {
        double whole = Math.floor(exact);
        return exact - whole > rounding ? whole + 1.0 : whole;
    }
}
