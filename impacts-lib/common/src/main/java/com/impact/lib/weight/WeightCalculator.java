package com.impact.lib.weight;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.mixin.SmithingTransformRecipeAccessor;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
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
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);

    private WeightCalculator() {
    }

    /** The raw defaults: a full stack of a raw block, and of any other raw item. */
    public record RawDefaults(double blockStackWeight, double itemStackWeight) {
    }

    /**
     * One recipe as the calculator sees it: the items each consumed ingredient accepts, and its result. The items are
     * read once, so a recipe that fails to give them is skipped up front instead of failing every round.
     */
    private record WeighedRecipe(List<List<Item>> ingredients, Item result, int resultCount) {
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
        for (Item item : items) {
            if (!weights.containsKey(item) && !made.contains(item)) {
                weights.put(item, new ItemWeight(rawWeight(item, rawDefaults), WeightSource.RAW));
            }
        }
        settleRecipeWeights(weighedRecipes, weights);
        anchorLoops(items, weighedRecipes, weights, rawDefaults);
        return weights;
    }

    /**
     * What's left is made only in loops with no raw start (with Salty's Realistic Forging, ingots come from forging, so
     * ingots, nuggets and blocks are made only from each other). One at a time, the leftover item most recipes use as an
     * ingredient (the ingot, not the nugget or the block) takes its raw weight, and the rest follow from it.
     */
    private static void anchorLoops(Collection<Item> items, List<WeighedRecipe> weighedRecipes, Map<Item, ItemWeight> weights, RawDefaults rawDefaults) {
        Map<Item, Integer> ingredientUses = ingredientUses(weighedRecipes);
        Comparator<Item> anchorOrder = Comparator.<Item, Boolean>comparing(item -> !(item instanceof BlockItem))
                .thenComparing(item -> ingredientUses.getOrDefault(item, 0))
                .thenComparing(item -> ResourceIds.itemId(item).toString(), Comparator.reverseOrder());
        while (true) {
            Optional<Item> anchor = items.stream().filter(item -> !weights.containsKey(item)).max(anchorOrder);
            if (anchor.isEmpty()) {
                return;
            }
            weights.put(anchor.get(), new ItemWeight(rawWeight(anchor.get(), rawDefaults), WeightSource.RAW));
            settleRecipeWeights(weighedRecipes, weights);
        }
    }

    private static Map<Item, Integer> ingredientUses(List<WeighedRecipe> weighedRecipes) {
        Map<Item, Integer> uses = new HashMap<>();
        for (WeighedRecipe recipe : weighedRecipes) {
            recipe.ingredients().stream()
                    .flatMap(List::stream)
                    .distinct()
                    .forEach(item -> uses.merge(item, 1, Integer::sum));
        }
        return uses;
    }

    /** A raw item's weight: its kind's full-stack weight divided by its stack size. */
    public static double rawWeight(Item item, RawDefaults rawDefaults) {
        double stackWeight = item instanceof BlockItem ? rawDefaults.blockStackWeight() : rawDefaults.itemStackWeight();
        return stackWeight / Math.max(1, new ItemStack(item).getMaxStackSize());
    }

    // Rounds of "lightest known recipe" until nothing changes. A recipe counts once every ingredient has a weight.
    private static void settleRecipeWeights(List<WeighedRecipe> weighedRecipes, Map<Item, ItemWeight> weights) {
        for (int round = 0; round < MAXIMUM_ROUNDS; round++) {
            boolean hasChanged = false;
            for (WeighedRecipe recipe : weighedRecipes) {
                hasChanged |= applyRecipe(recipe, weights);
            }
            if (!hasChanged) {
                return;
            }
        }
    }

    private static boolean applyRecipe(WeighedRecipe recipe, Map<Item, ItemWeight> weights) {
        ItemWeight current = weights.get(recipe.result());
        if (current != null && current.source() == WeightSource.OVERRIDE) {
            return false;
        }
        OptionalDouble ingredientsWeight = ingredientsWeight(recipe.ingredients(), weights);
        if (ingredientsWeight.isEmpty()) {
            return false;
        }
        double weight = ingredientsWeight.getAsDouble() / recipe.resultCount();
        boolean isLighter = current == null || weight < current.weight() - SAME_WEIGHT;
        if (!isLighter) {
            return false;
        }
        weights.put(recipe.result(), new ItemWeight(weight, WeightSource.RECIPE));
        return true;
    }

    private static OptionalDouble ingredientsWeight(List<List<Item>> ingredients, Map<Item, ItemWeight> weights) {
        double total = 0.0;
        for (List<Item> ingredient : ingredients) {
            OptionalDouble lightest = lightestMatch(ingredient, weights);
            if (lightest.isEmpty()) {
                return OptionalDouble.empty();
            }
            total += lightest.getAsDouble();
        }
        return OptionalDouble.of(total);
    }

    // Any item the ingredient accepts can be used, so it counts as its lightest known one.
    private static OptionalDouble lightestMatch(List<Item> ingredient, Map<Item, ItemWeight> weights) {
        OptionalDouble lightest = OptionalDouble.empty();
        for (Item option : ingredient) {
            ItemWeight weight = weights.get(option);
            if (weight != null && (lightest.isEmpty() || weight.weight() < lightest.getAsDouble())) {
                lightest = OptionalDouble.of(weight.weight());
            }
        }
        return lightest;
    }

    private static List<WeighedRecipe> weighedRecipes(RecipeManager recipes, RegistryAccess registries) {
        List<WeighedRecipe> weighed = new ArrayList<>();
        int skipped = 0;
        for (Recipe<?> recipe : recipes.getRecipes()) {
            try {
                weigh(recipe, registries).ifPresent(weighed::add);
            } catch (RuntimeException brokenRecipe) {
                skipped++;
                LOG.warn(LibLogCategories.WEIGHT, "recipe skipped, it failed to give its ingredients or result", "recipe", recipe.getId(),
                        "reason", String.valueOf(brokenRecipe));
            }
        }
        if (skipped > 0) {
            LOG.debug(LibLogCategories.WEIGHT, "broken recipes skipped", "count", skipped);
        }
        return weighed;
    }

    private static Optional<WeighedRecipe> weigh(Recipe<?> recipe, RegistryAccess registries) {
        ItemStack result = recipe.getResultItem(registries);
        if (result == null || result.isEmpty()) {
            return Optional.empty();
        }
        List<Ingredient> ingredients = consumedIngredients(recipe);
        if (ingredients.isEmpty() || isRecycling(recipe, ingredients)) {
            return Optional.empty();
        }
        List<List<Item>> acceptedItems = ingredients.stream().map(WeightCalculator::acceptedItems).toList();
        return Optional.of(new WeighedRecipe(acceptedItems, result.getItem(), result.getCount()));
    }

    private static List<Item> acceptedItems(Ingredient ingredient) {
        return Arrays.stream(ingredient.getItems()).map(ItemStack::getItem).distinct().toList();
    }

    // Melting gear down (iron tools and armor into a nugget) isn't how the result is made, and would make a nugget weigh a chestplate.
    private static boolean isRecycling(Recipe<?> recipe, List<Ingredient> ingredients) {
        return recipe instanceof AbstractCookingRecipe && ingredients.stream()
                .flatMap(ingredient -> Arrays.stream(ingredient.getItems()))
                .allMatch(option -> option.getMaxStackSize() == 1);
    }

    private static List<Ingredient> consumedIngredients(Recipe<?> recipe) {
        if (recipe instanceof SmithingTransformRecipe upgrade) {
            SmithingTransformRecipeAccessor parts = (SmithingTransformRecipeAccessor) upgrade;
            return List.of(parts.impactslib$base(), parts.impactslib$addition());
        }
        return recipe.getIngredients().stream().filter(ingredient -> ingredient != null && !ingredient.isEmpty()).toList();
    }
}
