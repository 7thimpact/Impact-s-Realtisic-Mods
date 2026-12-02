package com.impact.realisticfood.client;

import com.impact.lib.client.ExpandableTooltip;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.lang.FoodTranslations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Where to go next with vanilla foods and ingredients, one short line each behind Lib's "[Hold SHIFT]": cutting,
 * grinding, soups, boiling, frying and the three cooking styles. Each hint shows only while its feature is on.
 */
public final class PreparationHints {
    private static final Map<Item, List<Hint>> HINTS = Map.ofEntries(
            Map.entry(Items.WHEAT, List.of(new Hint(FoodFeature.BAKING, FoodTranslations.HINT_WHEAT))),
            Map.entry(Items.POTATO, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_POTATO))),
            Map.entry(Items.CARROT, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_SLICES))),
            Map.entry(Items.BEETROOT, List.of(new Hint(FoodFeature.SOUPS, FoodTranslations.HINT_BEETROOT))),
            Map.entry(Items.BEEF, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_MEAT_CUTS))),
            Map.entry(Items.PORKCHOP, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_MEAT_CUTS))),
            Map.entry(Items.MUTTON, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_MEAT_CUTS))),
            Map.entry(Items.CHICKEN, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_MEAT_PIECES))),
            Map.entry(Items.RABBIT, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_RABBIT))),
            Map.entry(Items.COD, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_FISH))),
            Map.entry(Items.SALMON, List.of(new Hint(FoodFeature.CUTTING, FoodTranslations.HINT_FISH))),
            Map.entry(Items.EGG, List.of(new Hint(FoodFeature.BOILING, FoodTranslations.HINT_EGG))),
            Map.entry(Items.BONE, List.of(new Hint(FoodFeature.SOUPS, FoodTranslations.HINT_BONE))),
            Map.entry(Items.BROWN_MUSHROOM, List.of(new Hint(FoodFeature.SOUPS, FoodTranslations.HINT_MUSHROOM))),
            Map.entry(Items.RED_MUSHROOM, List.of(new Hint(FoodFeature.SOUPS, FoodTranslations.HINT_MUSHROOM))),
            Map.entry(Items.BOWL, List.of(new Hint(FoodFeature.SOUPS, FoodTranslations.HINT_BOWL_SOUP),
                    new Hint(FoodFeature.ICE_CUBES, FoodTranslations.EMPTY_BOWL_TOOLTIP))));

    private PreparationHints() {
    }

    /** Adds the item's hints, folded behind "[Hold SHIFT]", when any of them is on. */
    public static void appendTo(ItemStack stack, List<Component> lines) {
        List<Component> texts = new ArrayList<>();
        HINTS.getOrDefault(stack.getItem(), List.of()).stream()
                .filter(hint -> hint.feature().isOn())
                .forEach(hint -> texts.add(Component.translatable(hint.translationKey())));
        if (isStyledBase(stack) && FoodFeature.STYLES.isOn()) {
            texts.add(Component.translatable(FoodTranslations.HINT_STYLES));
        }
        if (texts.isEmpty()) {
            return;
        }
        ExpandableTooltip tooltip = ExpandableTooltip.create().section(Component.translatable(FoodTranslations.HINT_TITLE), texts.get(0));
        texts.stream().skip(1).forEach(tooltip::text);
        tooltip.appendTo(lines);
    }

    // Vanilla foods that dry, toast and boil into Food's styled versions.
    private static boolean isStyledBase(ItemStack stack) {
        return Arrays.stream(FoodBase.values()).anyMatch(base -> stack.is(base.baseItem()));
    }

    private record Hint(FoodFeature feature, String translationKey) {
    }
}
