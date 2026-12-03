package com.impact.realisticcrafting.recipe;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Picking up a material unlocks every Crafting recipe made from it in the recipe book: oak logs unlock oak planks, oak
 * planks unlock Trimmed Oak Planks, and so on. Replaces the old "Next step:" tooltips. A tool that stays in the grid
 * (a pebble, a chisel) isn't an ingredient, so holding one unlocks nothing by itself.
 */
public final class RecipeUnlocks {
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);
    private static volatile Map<Item, List<Recipe<?>>> recipesByIngredient = Map.of();

    private RecipeUnlocks() {
    }

    /** Indexes Crafting's recipes by the items they're made from. At server start and after every reload. */
    public static void rebuild(RecipeManager recipes) {
        Map<Item, Set<Recipe<?>>> index = new HashMap<>();
        for (Recipe<?> recipe : recipes.getRecipes()) {
            if (recipe.getId().getNamespace().equals(CraftingMod.MOD_ID)) {
                indexIngredients(index, recipe);
            }
        }
        Map<Item, List<Recipe<?>>> built = new HashMap<>();
        index.forEach((item, unlocked) -> built.put(item, List.copyOf(unlocked)));
        recipesByIngredient = Map.copyOf(built);
        LOG.debug(CraftingLogCategories.RECIPE_UNLOCKS, "recipe unlocks indexed", "materials", built.size());
    }

    /** An item came into the player's inventory: unlock the recipes it goes into that the player doesn't know yet. */
    public static void onItemObtained(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        List<Recipe<?>> unlocked = new ArrayList<>();
        for (Recipe<?> recipe : recipesByIngredient.getOrDefault(stack.getItem(), List.of())) {
            if (isShownInBook(recipe) && !player.getRecipeBook().contains(recipe)) {
                unlocked.add(recipe);
            }
        }
        if (unlocked.isEmpty()) {
            return;
        }
        player.awardRecipes(unlocked);
        LOG.debug(CraftingLogCategories.RECIPE_UNLOCKS, "recipes unlocked", "player", player.getScoreboardName(),
                "material", ResourceIds.itemId(stack.getItem()), "recipes", unlocked.size());
    }

    // The vanilla recipe book refuses special recipes (Lib's tool-crafting recipes are, until they get book entries).
    private static boolean isShownInBook(Recipe<?> recipe) {
        return !recipe.isSpecial();
    }

    public static List<ResourceLocation> recipesMadeFrom(Item material) {
        return recipesByIngredient.getOrDefault(material, List.of()).stream().map(Recipe::getId).toList();
    }

    private static void indexIngredients(Map<Item, Set<Recipe<?>>> index, Recipe<?> recipe) {
        for (Ingredient ingredient : recipe.getIngredients()) {
            for (ItemStack choice : ingredient.getItems()) {
                index.computeIfAbsent(choice.getItem(), item -> new LinkedHashSet<>()).add(recipe);
            }
        }
    }
}
