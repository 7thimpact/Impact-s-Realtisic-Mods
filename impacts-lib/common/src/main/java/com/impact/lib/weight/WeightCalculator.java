package com.impact.lib.weight;

import com.impact.lib.ResourceIds;
import com.impact.lib.mixin.SmithingTransformRecipeAccessor;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Works out every item's weight from the recipes: an item weighs what its lightest recipe's ingredients weigh, divided
 * by how many the recipe makes, so 3 iron ingots weigh what a bucket weighs without either being configured. Raw items
 * (no recipe makes them) weigh the raw block or raw item default divided by their stack size. Overrides win, and flow
 * into everything made from them. Loops (ingot to nugget to ingot) settle on the lightest path.
 */
public final class WeightCalculator {
    private static final int MAXIMUM_ROUNDS = 64;
    private static final double SAME_WEIGHT = 1.0E-9;

    private WeightCalculator() {
    }

    /** The raw defaults: a full stack of a raw block, and of any other raw item. */
    public record RawDefaults(double blockStackWeight, double itemStackWeight) {
    }

    /** One recipe as the calculator sees it: its consumed ingredients and its result. */
    private record WeighedRecipe(List<Ingredient> ingredients, Item result, int resultCount) {
    }

    public static Map<Item, ItemWeight> compute(Collection<Item> items, RecipeManager recipes, RegistryAccess registries,
                                                Map<ResourceLocation, Double> overrides, RawDefaults rawDefaults) {
        List<WeighedRecipe> weighedRecipes = weighedRecipes(recipes, registries);
        Set<Item> made = weighedRecipes.stream().map(WeighedRecipe::result).collect(Collectors.toSet());
        Map<Item, ItemWeight> weights = new HashMap<>();
        for (Item item : items) {
            Double override = overrides.get(ResourceIds.itemId(item));
            if (override != null) {
                weights.put(item, new ItemWeight(override, WeightSource.OVERRIDE));
            }
        }
        Set<Item> provisional = new HashSet<>();
        assignRawWeights(items, weights, rawDefaults, item -> !made.contains(item), Optional.empty());
        settleRecipeWeights(weighedRecipes, weights, provisional);
        // What's left is made only in loops with no raw start (9 raw iron and a raw iron block) or from such loops. Plain
        // items get a provisional raw weight first (so a block weighs nine of its items), then any blocks still left; the
        // first recipe that can be weighed replaces a provisional weight, heavier or lighter.
        assignRawWeights(items, weights, rawDefaults, item -> !(item instanceof BlockItem), Optional.of(provisional));
        settleRecipeWeights(weighedRecipes, weights, provisional);
        assignRawWeights(items, weights, rawDefaults, item -> true, Optional.of(provisional));
        settleRecipeWeights(weighedRecipes, weights, provisional);
        return weights;
    }

    // Raw weights for the chosen items that have none yet. Given a provisional set, they're only placeholders until a recipe weighs them.
    private static void assignRawWeights(Collection<Item> items, Map<Item, ItemWeight> weights, RawDefaults rawDefaults, Predicate<Item> isChosen,
                                         Optional<Set<Item>> provisional) {
        for (Item item : items) {
            if (!weights.containsKey(item) && isChosen.test(item)) {
                weights.put(item, new ItemWeight(rawWeight(item, rawDefaults), WeightSource.RAW));
                provisional.ifPresent(placeholders -> placeholders.add(item));
            }
        }
    }

    /** A raw item's weight: its kind's full-stack weight divided by its stack size. */
    public static double rawWeight(Item item, RawDefaults rawDefaults) {
        double stackWeight = item instanceof BlockItem ? rawDefaults.blockStackWeight() : rawDefaults.itemStackWeight();
        return stackWeight / Math.max(1, new ItemStack(item).getMaxStackSize());
    }

    // Rounds of "lightest known recipe" until nothing changes. A recipe counts once every ingredient has a weight.
    private static void settleRecipeWeights(List<WeighedRecipe> weighedRecipes, Map<Item, ItemWeight> weights, Set<Item> provisional) {
        for (int round = 0; round < MAXIMUM_ROUNDS; round++) {
            boolean hasChanged = false;
            for (WeighedRecipe recipe : weighedRecipes) {
                hasChanged |= applyRecipe(recipe, weights, provisional);
            }
            if (!hasChanged) {
                return;
            }
        }
    }

    private static boolean applyRecipe(WeighedRecipe recipe, Map<Item, ItemWeight> weights, Set<Item> provisional) {
        ItemWeight current = weights.get(recipe.result());
        if (current != null && current.source() == WeightSource.OVERRIDE) {
            return false;
        }
        OptionalDouble ingredientsWeight = ingredientsWeight(recipe.ingredients(), weights);
        if (ingredientsWeight.isEmpty()) {
            return false;
        }
        double weight = ingredientsWeight.getAsDouble() / recipe.resultCount();
        boolean isReplacing = current == null || provisional.contains(recipe.result()) || weight < current.weight() - SAME_WEIGHT;
        if (!isReplacing) {
            return false;
        }
        provisional.remove(recipe.result());
        weights.put(recipe.result(), new ItemWeight(weight, WeightSource.RECIPE));
        return true;
    }

    private static OptionalDouble ingredientsWeight(List<Ingredient> ingredients, Map<Item, ItemWeight> weights) {
        double total = 0.0;
        for (Ingredient ingredient : ingredients) {
            OptionalDouble lightest = lightestMatch(ingredient, weights);
            if (lightest.isEmpty()) {
                return OptionalDouble.empty();
            }
            total += lightest.getAsDouble();
        }
        return OptionalDouble.of(total);
    }

    // Any item the ingredient accepts can be used, so it counts as its lightest known one.
    private static OptionalDouble lightestMatch(Ingredient ingredient, Map<Item, ItemWeight> weights) {
        OptionalDouble lightest = OptionalDouble.empty();
        for (ItemStack option : ingredient.getItems()) {
            ItemWeight weight = weights.get(option.getItem());
            if (weight != null && (lightest.isEmpty() || weight.weight() < lightest.getAsDouble())) {
                lightest = OptionalDouble.of(weight.weight());
            }
        }
        return lightest;
    }

    private static List<WeighedRecipe> weighedRecipes(RecipeManager recipes, RegistryAccess registries) {
        List<WeighedRecipe> weighed = new ArrayList<>();
        for (Recipe<?> recipe : recipes.getRecipes()) {
            weigh(recipe, registries).ifPresent(weighed::add);
        }
        return weighed;
    }

    private static Optional<WeighedRecipe> weigh(Recipe<?> recipe, RegistryAccess registries) {
        ItemStack result = recipe.getResultItem(registries);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        List<Ingredient> ingredients = consumedIngredients(recipe);
        if (ingredients.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new WeighedRecipe(ingredients, result.getItem(), result.getCount()));
    }

    private static List<Ingredient> consumedIngredients(Recipe<?> recipe) {
        if (recipe instanceof SmithingTransformRecipe upgrade) {
            SmithingTransformRecipeAccessor parts = (SmithingTransformRecipeAccessor) upgrade;
            return List.of(parts.impactslib$base(), parts.impactslib$addition());
        }
        return recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
    }
}
