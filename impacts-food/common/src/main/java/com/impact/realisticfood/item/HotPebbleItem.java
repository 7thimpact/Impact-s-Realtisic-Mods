package com.impact.realisticfood.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A pebble heated on a lit campfire, for stone boiling (only obtainable with Impact's Realistic Crafting). It keeps the
 * pebble it was heated from, uses and all. It comes off the fire at {@code stoneBoiling.pebbleHeatFahrenheit} and cools
 * toward its surroundings with Lib's item temperatures (fast in snow or water, slowly in hot places); once it's no longer
 * hot enough to boil water ({@code pebbleBoilsAboveFahrenheit}) it turns back into its pebble, as it does once it has
 * heated a stone-boiling pot.
 */
public final class HotPebbleItem extends Item {
    public static final String TOOLTIP_KEY = "tooltip." + FoodMod.MOD_ID + ".hot_pebble";
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);
    private static final ResourceLocation CRAFTING_STONE_PEBBLE = ResourceIds.of(FoodMod.CRAFTING_MOD_ID, "stone_pebble");
    private static final String PEBBLE_KEY = "Pebble";
    private static final int FULL_BAR_WIDTH = 13;
    private static final int GLOW_BAR_COLOR = 0xFF7A1F;

    public HotPebbleItem() {
        super(new Item.Properties().stacksTo(1));
    }

    /** A Hot Pebble heated from one of the pebbles in the stack, fresh off the fire. */
    public static ItemStack heatedFrom(Item hotPebble, ItemStack pebble) {
        ItemStack heated = new ItemStack(hotPebble);
        heated.getOrCreateTag().put(PEBBLE_KEY, pebble.copyWithCount(1).save(new CompoundTag()));
        ItemTemperatures.set(heated, FoodServerConfig.get().stoneBoiling.pebbleHeatFahrenheit.get());
        return heated;
    }

    /**
     * The pebble it was heated from. A Hot Pebble that never was one (a command's) cools into Crafting's Stone Pebble,
     * or into nothing when Crafting isn't installed; callers keep the Hot Pebble then.
     */
    public static ItemStack cooled(ItemStack hotPebble) {
        CompoundTag tag = hotPebble.getTag();
        if (tag != null && tag.contains(PEBBLE_KEY)) {
            return ItemStack.of(tag.getCompound(PEBBLE_KEY));
        }
        return ResourceIds.item(CRAFTING_STONE_PEBBLE).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    /**
     * Lib's item temperature change for the Hot Pebble: below boiling it turns back into its pebble. One without a
     * temperature (a command's) starts fresh off the fire.
     */
    public static Optional<ItemStack> cooledAt(ItemStack hotPebble, double fahrenheit) {
        CompoundTag tag = hotPebble.getTag();
        boolean knowsItsPebble = tag != null && tag.contains(PEBBLE_KEY);
        if (ItemTemperatures.get(hotPebble).isEmpty() && !knowsItsPebble) {
            return startCommandPebble(hotPebble);
        }
        if (fahrenheit > FoodServerConfig.get().stoneBoiling.pebbleBoilsAboveFahrenheit.get()) {
            return Optional.empty();
        }
        ItemStack pebble = cooled(hotPebble);
        if (pebble.isEmpty()) {
            return Optional.empty();
        }
        LOG.debug(FoodLogCategories.STONE_BOILING, "pebble cooled", "pebble", ResourceIds.itemId(pebble.getItem()), "fahrenheit", Math.round(fahrenheit));
        return Optional.of(pebble);
    }

    // A command's Hot Pebble learns its Stone Pebble and starts fresh off the fire; without Crafting there's no pebble to
    // cool into, so it stays as it is.
    private static Optional<ItemStack> startCommandPebble(ItemStack hotPebble) {
        ItemStack pebble = cooled(hotPebble);
        if (!pebble.isEmpty()) {
            hotPebble.getOrCreateTag().put(PEBBLE_KEY, pebble.save(new CompoundTag()));
            ItemTemperatures.set(hotPebble, FoodServerConfig.get().stoneBoiling.pebbleHeatFahrenheit.get());
        }
        return Optional.empty();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    // The bar is the heat left above boiling, emptying as the pebble cools.
    @Override
    public int getBarWidth(ItemStack stack) {
        FoodServerConfig.StoneBoilingSettings settings = FoodServerConfig.get().stoneBoiling;
        double start = settings.pebbleHeatFahrenheit.get();
        double boiling = settings.pebbleBoilsAboveFahrenheit.get();
        OptionalInt fahrenheit = ItemTemperatures.get(stack);
        double heatLeft = fahrenheit.isPresent() ? (fahrenheit.getAsInt() - boiling) / Math.max(1.0, start - boiling) : 1.0;
        return (int) Math.round(FULL_BAR_WIDTH * Math.max(0.0, Math.min(1.0, heatLeft)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return GLOW_BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GOLD));
    }
}
