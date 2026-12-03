package com.impact.realisticvitality.client;

import com.impact.lib.client.ExpandableTooltip;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.RetiredItem;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import com.impact.realisticvitality.thirst.WoodenBuckets;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

/**
 * Vitality's tooltip lines: the grades Thirst Was Taken 2 names otherwise (Filthy, Dirty and Decent) on its water, the
 * simpler items' notes, the Rain Barrel's how-to and the drinks in Crafting's Wooden Bucket.
 */
public final class VitalityTooltips {
    /** Thirst Was Taken 2's quality words on water. */
    private static final Set<String> THIRST_QUALITY_KEYS = Set.of("thirst.water.dirty", "thirst.water.murky", "thirst.water.clean", "thirst.water.pure");

    private VitalityTooltips() {
    }

    public static void addLines(ItemStack stack, List<Component> lines) {
        WaterGrades.of(stack).filter(VitalityTooltips::isNamedByVitality).ifPresent(grade -> nameGrade(lines, grade));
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

    // Thirst Was Taken 2 names Filthy water "Dirty", and Dirty and Decent water by the quality under their mark.
    private static boolean isNamedByVitality(WaterPurity grade) {
        return grade == WaterPurity.FILTHY || WaterGrades.isMarked(grade);
    }

    /** Puts Vitality's word in place of Thirst Was Taken 2's quality line, in its style; without one, adds a line. */
    private static void nameGrade(List<Component> lines, WaterPurity grade) {
        Component word = Component.translatable(VitalityTranslations.gradeWord(grade));
        for (int index = 0; index < lines.size(); index++) {
            Component line = lines.get(index);
            if (isThirstQualityLine(line)) {
                lines.set(index, word.copy().withStyle(line.getStyle()));
                return;
            }
        }
        lines.add(word.copy().withStyle(ChatFormatting.GRAY));
    }

    private static boolean isThirstQualityLine(Component line) {
        return line.getContents() instanceof TranslatableContents contents && THIRST_QUALITY_KEYS.contains(contents.getKey());
    }

    private static Component gray(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }
}
