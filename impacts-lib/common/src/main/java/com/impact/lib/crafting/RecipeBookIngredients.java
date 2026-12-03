package com.impact.lib.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

/** What vanilla's recipe book reads as a recipe's ingredients: a tool-crafting recipe's layout with its tools, else the recipe's own. */
public final class RecipeBookIngredients {
    private RecipeBookIngredients() {
    }

    public static NonNullList<Ingredient> of(Recipe<?> recipe) {
        return recipe instanceof ToolCraftingRecipe toolRecipe ? toolRecipe.bookIngredients() : recipe.getIngredients();
    }
}
