package com.impact.realisticfood.spoiling;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.temperature.ItemAging;
import com.impact.lib.temperature.TemperatureWord;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;
import java.util.OptionalLong;

/**
 * Food spoils. Each food stack carries the game time it spoils at ({@value #EXPIRES_KEY}), set the first time Lib lets
 * time pass for it and kept to the hour so stacks still merge. Warmth moves that time: Freezing food doesn't age at all,
 * Cold food at half the pace, Warm and Hot food faster ({@code spoiling.*Rate}). At that time the food turns into
 * Rotten Flesh (meat and fish), a Spoiled Stew (bowls) or Rotten Food. Lib runs this for carried items, items on the
 * ground, and container contents when a container is opened, so nothing ticks in unloaded chunks.
 */
public final class Spoiling implements ItemAging {
    public static final String EXPIRES_KEY = FoodMod.MOD_ID + ":expires";
    public static final long TICKS_PER_HOUR = 1000L;
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);

    @Override
    public boolean ages(ItemStack stack) {
        return spoils(stack) && FoodFeature.SPOILING.isOn();
    }

    /** Whether the item spoils at all: every edible item and {@code #impactsfood:spoils}, but not {@code #impactsfood:never_spoils}. */
    public static boolean spoils(ItemStack stack) {
        if (stack.isEmpty() || stack.is(FoodTags.NEVER_SPOILS)) {
            return false;
        }
        boolean isFood = stack.isEdible() || stack.is(FoodTags.SPOILS);
        return isFood && ShelfLives.ticksFor(stack) > 0;
    }

    @Override
    public ItemStack aged(ItemStack stack, double fahrenheit, long elapsedTicks, long gameTime, double rounding) {
        OptionalLong expires = expiresAt(stack);
        if (expires.isEmpty()) {
            setExpiresAt(stack, toHour(gameTime + ShelfLives.ticksFor(stack)));
            return stack;
        }
        // Slower than usual pushes the spoiling time later, faster pulls it nearer; kept to whole hours with the tick's
        // shared rounding, so on average small steps add up and equal stacks stay equal.
        double shiftHours = elapsedTicks * (1.0 - rateAt(fahrenheit)) / TICKS_PER_HOUR;
        long shiftedExpiry = expires.getAsLong() + (long) Math.floor(shiftHours + rounding) * TICKS_PER_HOUR;
        if (gameTime >= shiftedExpiry) {
            return spoiled(stack);
        }
        if (shiftedExpiry != expires.getAsLong()) {
            setExpiresAt(stack, shiftedExpiry);
        }
        return stack;
    }

    /** How many times the usual pace food spoils at this temperature. */
    public static double rateAt(double fahrenheit) {
        FoodServerConfig.SpoilingSettings settings = FoodServerConfig.get().spoiling;
        return switch (TemperatureWord.of(fahrenheit)) {
            case FREEZING -> settings.freezingRate.get();
            case COLD -> settings.coldRate.get();
            case AVERAGE -> settings.averageRate.get();
            case WARM -> settings.warmRate.get();
            case HOT -> settings.hotRate.get();
        };
    }

    public static OptionalLong expiresAt(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(EXPIRES_KEY)) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(tag.getLong(EXPIRES_KEY));
    }

    /**
     * Starts the food's shelf life now, kept to the hour like Lib's first aging, unless it has already started. Food
     * made at once (a Cooking Slab's batch) then carries one spoiling time, so its stacks merge.
     */
    public static void startShelfLife(ItemStack stack, long gameTime) {
        if (!spoils(stack) || expiresAt(stack).isPresent()) {
            return;
        }
        setExpiresAt(stack, toHour(gameTime + ShelfLives.ticksFor(stack)));
    }

    public static void setExpiresAt(ItemStack stack, long gameTime) {
        stack.getOrCreateTag().putLong(EXPIRES_KEY, gameTime);
    }

    /** The share of its shelf life the food has left at this game time, or nothing for food that hasn't started spoiling. */
    public static Optional<Double> shareLeft(ItemStack stack, long gameTime) {
        OptionalLong expires = expiresAt(stack);
        long shelfLife = ShelfLives.ticksFor(stack);
        if (expires.isEmpty() || shelfLife <= 0) {
            return Optional.empty();
        }
        return Optional.of(Math.max(0.0, Math.min(1.0, (double) (expires.getAsLong() - gameTime) / shelfLife)));
    }

    /** What the stack turns into once spoiled, the same count of it. */
    public static ItemStack spoiled(ItemStack stack) {
        ItemStack rotten = new ItemStack(spoiledItem(stack), stack.getCount());
        LOG.debug(FoodLogCategories.SPOILING, "food spoiled", "food", ResourceIds.itemId(stack.getItem()), "count", stack.getCount(),
                "into", ResourceIds.itemId(rotten.getItem()));
        return rotten;
    }

    private static Item spoiledItem(ItemStack stack) {
        if (stack.is(FoodTags.SPOILS_TO_ROTTEN_FLESH)) {
            return Items.ROTTEN_FLESH;
        }
        if (stack.is(FoodTags.SPOILS_IN_BOWL)) {
            return FoodItems.fixedFood(FixedFood.SPOILED_STEW);
        }
        return FoodItems.fixedFood(FixedFood.ROTTEN_FOOD);
    }

    private static long toHour(long gameTime) {
        return Math.floorDiv(gameTime, TICKS_PER_HOUR) * TICKS_PER_HOUR;
    }
}
