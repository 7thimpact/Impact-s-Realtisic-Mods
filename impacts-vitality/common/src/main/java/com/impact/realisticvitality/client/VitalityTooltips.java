package com.impact.realisticvitality.client;

import com.impact.lib.client.ExpandableTooltip;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.RetiredItem;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WoodenBuckets;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Vitality's tooltip lines: the simpler items' notes, the Rain Barrel's how-to and the drinks in Crafting's Wooden Bucket.
 * Water's grade is Thirst Was Taken 2's own, so its tooltip line names it.
 */
public final class VitalityTooltips {
    private VitalityTooltips() {
    }

    public static void addLines(ItemStack stack, List<Component> lines) {
        if (stack.getItem() instanceof RetiredItem) {
            lines.add(gray(VitalityTranslations.RETIRED_TOOLTIP));
        }
        if (stack.is(VitalityItems.strawHat())) {
            lines.add(gray(VitalityTranslations.STRAW_HAT_TOOLTIP));
        }
        if (stack.is(VitalityItems.bottledAir())) {
            lines.add(gray(VitalityTranslations.BOTTLED_AIR_TOOLTIP));
        }
        if (stack.is(VitalityItems.pressureGauge())) {
            lines.add(gray(VitalityTranslations.PRESSURE_GAUGE_TOOLTIP));
        }
        if (stack.is(VitalityBlocks.rainBarrel().asItem())) {
            ExpandableTooltip.create()
                    .section(Component.translatable(VitalityTranslations.HOW_TO_WORK_TITLE), Component.translatable(VitalityTranslations.RAIN_BARREL_WORK))
                    .section(Component.translatable(VitalityTranslations.HOW_TO_TAKE_TITLE), Component.translatable(VitalityTranslations.RAIN_BARREL_TAKE))
                    .appendTo(lines);
        }
        if (WoodenBuckets.isWaterBucket(stack)) {
            Component water = Component.translatable(VitalityTranslations.gradeName(WoodenBuckets.purity(stack)));
            lines.add(Component.translatable(VitalityTranslations.CONTAINER_DRINKS, WoodenBuckets.drinksLeft(stack),
                    VitalityServerConfig.get().containers.woodenBucketDrinks.get(), water).withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component gray(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }
}
