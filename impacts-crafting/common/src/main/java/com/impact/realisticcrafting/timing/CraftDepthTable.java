package com.impact.realisticcrafting.timing;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import com.impact.realisticcrafting.recipe.CraftingRecipeTypes;
import com.impact.realisticcrafting.recipe.GuardedRecipeReads;
import com.impact.realisticcrafting.recipe.HammeringRecipe;
import com.impact.realisticcrafting.registry.CraftingTags;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/**
 * How deep each item sits in the crafting tree, built from the live recipe set on the server (at start and after every
 * reload). Base materials are depth 0: {@code #impactscrafting:base_materials}, anything a cooking recipe makes, and
 * anything no crafting or hammering recipe makes. A crafting recipe's output is 1 deeper than its deepest ingredient (an
 * ingredient counts its shallowest item; tools and items that come back from the craft don't count); a hammering recipe
 * passes its loose item's depth on. The table settles as a fixpoint, so loops (ingot and block) take the shortest path,
 * and a packing loop with no way in counts its unpacked material as base (wheat from a hay block).
 */
public final class CraftDepthTable {
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);
    private static final List<RecipeType<?>> COOKING_TYPES = List.of(RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING,
            RecipeType.CAMPFIRE_COOKING);
    private static volatile Map<Item, Integer> depths = Map.of();

    private CraftDepthTable() {
    }

    public static OptionalInt depthOf(Item item) {
        Integer depth = depths.get(item);
        return depth == null ? OptionalInt.empty() : OptionalInt.of(depth);
    }

    /** 1 + the deepest counted ingredient, or empty when the table can't place one (no ingredients, or stuck in a loop). */
    public static OptionalInt recipeDepth(Recipe<?> recipe) {
        return GuardedRecipeReads.ingredientsOf(recipe)
                .map(CraftDepthTable::countedItems)
                .map(counted -> deepestIngredient(counted, depths))
                .filter(OptionalInt::isPresent)
                .map(deepest -> OptionalInt.of(deepest.getAsInt() + 1))
                .orElse(OptionalInt.empty());
    }

    public static void rebuild(RecipeManager recipes, RegistryAccess registryAccess) {
        long startNanos = System.nanoTime();
        List<CraftingRecipe> craftingRecipes = recipes.getAllRecipesFor(RecipeType.CRAFTING);
        List<ReadRecipe> readRecipes = craftingRecipes.stream()
                .map(recipe -> read(recipe, registryAccess))
                .flatMap(Optional::stream)
                .toList();
        List<HammeringRecipe> hammeringRecipes = recipes.getAllRecipesFor(CraftingRecipeTypes.hammering());
        Map<Item, Integer> solved = new HashMap<>(baseMaterials(recipes, registryAccess, readRecipes, hammeringRecipes));
        settle(solved, readRecipes, hammeringRecipes);
        while (seedPackingLoops(solved, readRecipes)) {
            settle(solved, readRecipes, hammeringRecipes);
        }
        depths = Collections.unmodifiableMap(solved);
        logRebuild(readRecipes, craftingRecipes.size() - readRecipes.size(), solved, (System.nanoTime() - startNanos) / 1_000_000L);
    }

    // A crafting recipe as the table needs it, read once: a recipe that fails to give its result or ingredients is left out.
    private static Optional<ReadRecipe> read(CraftingRecipe recipe, RegistryAccess registryAccess) {
        Optional<ItemStack> result = GuardedRecipeReads.resultOf(recipe, registryAccess);
        Optional<List<Ingredient>> ingredients = GuardedRecipeReads.ingredientsOf(recipe);
        if (result.isEmpty() || ingredients.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ReadRecipe(result.get().getItem(), result.get().getCount(), countedItems(ingredients.get())));
    }

    private static void settle(Map<Item, Integer> solved, List<ReadRecipe> readRecipes, List<HammeringRecipe> hammeringRecipes) {
        boolean hasChanged = true;
        while (hasChanged) {
            hasChanged = false;
            for (ReadRecipe recipe : readRecipes) {
                OptionalInt deepest = deepestIngredient(recipe.countedIngredients(), solved);
                if (deepest.isPresent()) {
                    hasChanged |= propose(solved, recipe.output(), deepest.getAsInt() + 1);
                }
            }
            for (HammeringRecipe recipe : hammeringRecipes) {
                OptionalInt looseDepth = shallowest(itemsAccepted(recipe.input()), solved);
                if (looseDepth.isPresent()) {
                    hasChanged |= propose(solved, recipe.result().getItem(), looseDepth.getAsInt());
                }
            }
        }
    }

    // A packing loop with no other way in (wheat <-> hay block, slimeball <-> slime block) never settles, so the
    // unpacked material (the side a recipe makes several of from one other item) counts as a base material.
    private static boolean seedPackingLoops(Map<Item, Integer> solved, List<ReadRecipe> readRecipes) {
        Map<Item, Set<Item>> madeFromOne = new HashMap<>();
        readRecipes.forEach(recipe -> singleIngredientItem(recipe).ifPresent(source ->
                madeFromOne.computeIfAbsent(recipe.output(), output -> new HashSet<>()).add(source)));
        boolean hasSeeded = false;
        for (ReadRecipe recipe : readRecipes) {
            Optional<Item> source = singleIngredientItem(recipe);
            boolean isUnpacking = recipe.outputCount() > 1 && source.isPresent()
                    && madeFromOne.getOrDefault(source.get(), Set.of()).contains(recipe.output());
            if (isUnpacking && !solved.containsKey(recipe.output())) {
                solved.put(recipe.output(), 0);
                hasSeeded = true;
            }
        }
        return hasSeeded;
    }

    // The one item every counted ingredient of the recipe accepts, when there is exactly one.
    private static Optional<Item> singleIngredientItem(ReadRecipe recipe) {
        Set<Item> items = new HashSet<>();
        recipe.countedIngredients().forEach(items::addAll);
        return items.size() == 1 ? items.stream().findFirst() : Optional.empty();
    }

    private static Map<Item, Integer> baseMaterials(RecipeManager recipes, RegistryAccess registryAccess, List<ReadRecipe> readRecipes,
                                                    List<HammeringRecipe> hammeringRecipes) {
        Set<Item> crafted = new HashSet<>();
        readRecipes.forEach(recipe -> crafted.add(recipe.output()));
        hammeringRecipes.forEach(recipe -> crafted.add(recipe.result().getItem()));
        Set<Item> cooked = new HashSet<>();
        COOKING_TYPES.forEach(type -> recipes.getRecipes().stream()
                .filter(recipe -> recipe.getType() == type)
                .forEach(recipe -> GuardedRecipeReads.resultOf(recipe, registryAccess).ifPresent(result -> cooked.add(result.getItem()))));
        Map<Item, Integer> base = new HashMap<>();
        registryAccess.registryOrThrow(Registries.ITEM).forEach(item -> {
            boolean isBase = !crafted.contains(item) || cooked.contains(item) || new ItemStack(item).is(CraftingTags.BASE_MATERIALS);
            if (isBase) {
                base.put(item, 0);
            }
        });
        return base;
    }

    private static boolean propose(Map<Item, Integer> solved, Item output, int depth) {
        Integer known = solved.get(output);
        if (known != null && known <= depth) {
            return false;
        }
        solved.put(output, depth);
        return true;
    }

    private static OptionalInt deepestIngredient(List<List<Item>> countedIngredients, Map<Item, Integer> solved) {
        if (countedIngredients.isEmpty()) {
            return OptionalInt.empty();
        }
        int deepest = 0;
        for (List<Item> ingredientItems : countedIngredients) {
            OptionalInt ingredientDepth = shallowest(ingredientItems, solved);
            if (ingredientDepth.isEmpty()) {
                return OptionalInt.empty();
            }
            deepest = Math.max(deepest, ingredientDepth.getAsInt());
        }
        return OptionalInt.of(deepest);
    }

    private static OptionalInt shallowest(List<Item> ingredientItems, Map<Item, Integer> solved) {
        return ingredientItems.stream()
                .map(solved::get)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .min();
    }

    // The items each counted ingredient accepts.
    private static List<List<Item>> countedItems(List<Ingredient> ingredients) {
        return ingredients.stream()
                .map(GuardedRecipeReads::itemsOf)
                .filter(CraftDepthTable::counts)
                .map(CraftDepthTable::itemsOf)
                .toList();
    }

    private static List<Item> itemsAccepted(Ingredient ingredient) {
        return itemsOf(GuardedRecipeReads.itemsOf(ingredient));
    }

    private static List<Item> itemsOf(ItemStack[] stacks) {
        return Arrays.stream(stacks).map(ItemStack::getItem).toList();
    }

    // Tools in the grid don't count: Lib's tools aren't ingredients at all, and items that come back from the craft are skipped.
    private static boolean counts(ItemStack[] ingredientItems) {
        if (ingredientItems.length == 0) {
            return false;
        }
        return !Arrays.stream(ingredientItems).allMatch(stack -> LoaderPlatform.current().craftingRemainder(stack).is(stack.getItem()));
    }

    private static void logRebuild(List<ReadRecipe> readRecipes, int skippedRecipes, Map<Item, Integer> solved, long milliseconds) {
        long unplaced = readRecipes.stream().filter(recipe -> deepestIngredient(recipe.countedIngredients(), solved).isEmpty()).count();
        Map.Entry<Item, Integer> deepestItem = solved.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
        LOG.debug(CraftingLogCategories.DEPTH, "depth table rebuilt", "recipes", readRecipes.size(), "skipped", skippedRecipes, "items", solved.size(),
                "deepest", deepestItem == null ? "none" : ResourceIds.itemId(deepestItem.getKey()) + "=" + deepestItem.getValue(),
                "onFallback", unplaced, "ms", milliseconds);
        if (LOG.isVerbose(CraftingLogCategories.DEPTH)) {
            solved.forEach((item, depth) -> LOG.verbose(CraftingLogCategories.DEPTH, "depth", "item", ResourceIds.itemId(item), "depth", depth));
        }
    }

    /** A crafting recipe read once for the table: its output, and the items each counted ingredient accepts. */
    private record ReadRecipe(Item output, int outputCount, List<List<Item>> countedIngredients) {
    }
}
