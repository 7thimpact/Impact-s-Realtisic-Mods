package com.impact.realisticfood.ice;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.temperature.ItemAging;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Ice cubes and bowls of ice melt: each stack keeps the game time it melts at ({@value #MELTS_KEY}, kept to the hour so
 * stacks merge), {@code ice.meltTicks} from when it's first seen at {@code ice.meltReferenceFahrenheit}. Warmer melts it
 * faster, Freezing not at all. Melted ice cubes are gone; a bowl of ice turns back into a bowl of water. In a container
 * ice melts by the air outside, so it keeps the container cold while it lasts (Lib ages coolants by the air).
 */
public final class IceMelting implements ItemAging {
    public static final String MELTS_KEY = FoodMod.MOD_ID + ":melts_at";
    private static final long TICKS_PER_HOUR = 1000L;
    private static final double MELTING_POINT = 32.0;
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);

    @Override
    public boolean ages(ItemStack stack) {
        return stack.is(FoodTags.MELTS) && FoodFeature.ICE_CUBES.isOn();
    }

    @Override
    public ItemStack aged(ItemStack stack, double fahrenheit, long elapsedTicks, long gameTime, double rounding) {
        OptionalLong meltsAt = meltsAt(stack);
        if (meltsAt.isEmpty()) {
            setMeltsAt(stack, Math.floorDiv(gameTime + FoodServerConfig.get().ice.meltTicks.get(), TICKS_PER_HOUR) * TICKS_PER_HOUR);
            return stack;
        }
        double shiftHours = elapsedTicks * (1.0 - rateAt(fahrenheit)) / TICKS_PER_HOUR;
        long shifted = meltsAt.getAsLong() + (long) Math.floor(shiftHours + rounding) * TICKS_PER_HOUR;
        if (gameTime >= shifted) {
            return melted(stack);
        }
        if (shifted != meltsAt.getAsLong()) {
            setMeltsAt(stack, shifted);
        }
        return stack;
    }

    /** How many times the reference pace ice melts at: 0 at or below freezing, then in step with the warmth above it. */
    public static double rateAt(double fahrenheit) {
        double reference = FoodServerConfig.get().ice.meltReferenceFahrenheit.get();
        return Math.max(0.0, fahrenheit - MELTING_POINT) / Math.max(1.0, reference - MELTING_POINT);
    }

    public static OptionalLong meltsAt(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(MELTS_KEY) ? OptionalLong.of(tag.getLong(MELTS_KEY)) : OptionalLong.empty();
    }

    public static void setMeltsAt(ItemStack stack, long gameTime) {
        stack.getOrCreateTag().putLong(MELTS_KEY, gameTime);
    }

    private static ItemStack melted(ItemStack stack) {
        Optional<IceBowl> bowl = Arrays.stream(IceBowl.values()).filter(candidate -> stack.is(candidate.iceBowl())).findFirst();
        ItemStack melted = bowl.map(iceBowl -> new ItemStack(iceBowl.waterBowl(), stack.getCount())).orElse(ItemStack.EMPTY);
        LOG.debug(FoodLogCategories.ICE, "ice melted", "item", ResourceIds.itemId(stack.getItem()), "count", stack.getCount(),
                "into", melted.isEmpty() ? "water" : ResourceIds.itemId(melted.getItem()).toString());
        return melted;
    }
}
