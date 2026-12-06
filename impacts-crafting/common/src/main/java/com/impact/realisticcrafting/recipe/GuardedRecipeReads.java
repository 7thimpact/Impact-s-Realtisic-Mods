package com.impact.realisticcrafting.recipe;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reads other mods' recipes without trusting them. Crafting scans every crafting recipe in the game (the depth table, a
 * loose tool's parts), and some mods' dynamic recipes throw from {@code getResultItem} or from their ingredients. One such
 * recipe is skipped, with one debug line naming it (log category {@code compat}), instead of stopping the server.
 * It isn't a warning: the recipe still works in the grid, and only the other mod can fix it.
 */
public final class GuardedRecipeReads {
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);
    private static final ItemStack[] NO_ITEMS = new ItemStack[0];
    private static final Set<String> LOGGED_FAILURES = ConcurrentHashMap.newKeySet();

    private GuardedRecipeReads() {
    }

    /** The recipe's result, or empty when the recipe fails to say. */
    public static Optional<ItemStack> resultOf(Recipe<?> recipe, RegistryAccess registryAccess) {
        try {
            ItemStack result = recipe.getResultItem(registryAccess);
            return result == null ? Optional.empty() : Optional.of(result);
        } catch (RuntimeException failure) {
            logOnce(recipe, "result", failure);
            return Optional.empty();
        }
    }

    /** The recipe's ingredients, or empty when the recipe fails to list them. */
    public static Optional<List<Ingredient>> ingredientsOf(Recipe<?> recipe) {
        try {
            return Optional.of(List.copyOf(recipe.getIngredients()));
        } catch (RuntimeException failure) {
            logOnce(recipe, "ingredients", failure);
            return Optional.empty();
        }
    }

    /** The items an ingredient accepts, or none when it fails to list them. */
    public static ItemStack[] itemsOf(Ingredient ingredient) {
        try {
            return ingredient.getItems();
        } catch (RuntimeException failure) {
            String failureText = failure.toString();
            if (LOGGED_FAILURES.add("ingredient:" + failureText)) {
                LOG.debug(CraftingLogCategories.COMPAT, "ingredient skipped", "reason", failureText);
            }
            return NO_ITEMS;
        }
    }

    private static void logOnce(Recipe<?> recipe, String part, RuntimeException failure) {
        String recipeId = String.valueOf(recipe.getId());
        if (LOGGED_FAILURES.add(recipeId)) {
            LOG.debug(CraftingLogCategories.COMPAT, "recipe skipped", "recipe", recipeId, "part", part, "reason", failure.toString());
        }
    }
}
