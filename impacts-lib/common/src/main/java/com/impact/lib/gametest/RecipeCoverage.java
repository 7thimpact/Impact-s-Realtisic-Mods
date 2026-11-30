package com.impact.lib.gametest;

import com.impact.lib.ResourceIds;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * For GameTests: which of a mod's items no loaded recipe (of any type) makes. Each mod lists the items it makes by hand
 * instead (filling a bottle, heating a pebble...), and its test fails when anything else turns up: an item that lost its
 * recipe, for example when Crafting isn't installed and no fallback recipe was written.
 */
public final class RecipeCoverage {
    private RecipeCoverage() {
    }

    /** The IDs of the mod's items that no recipe makes, sorted. */
    public static Set<ResourceLocation> itemsMadeByNoRecipe(String modId, RecipeManager recipes, RegistryAccess registries) {
        Set<Item> recipeResults = recipes.getRecipes().stream()
                .map(recipe -> recipe.getResultItem(registries))
                .filter(result -> !result.isEmpty())
                .map(ItemStack::getItem)
                .collect(Collectors.toSet());
        return ResourceIds.itemsOf(modId).stream()
                .filter(item -> !recipeResults.contains(item))
                .map(ResourceIds::itemId)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** The items no recipe makes that aren't in the mod's list of hand-made items, sorted; empty when every item is covered. */
    public static Set<ResourceLocation> uncovered(String modId, RecipeManager recipes, RegistryAccess registries, Collection<String> handMadePaths) {
        return itemsMadeByNoRecipe(modId, recipes, registries).stream()
                .filter(itemId -> !handMadePaths.contains(itemId.getPath()))
                .collect(Collectors.toCollection(TreeSet::new));
    }
}
