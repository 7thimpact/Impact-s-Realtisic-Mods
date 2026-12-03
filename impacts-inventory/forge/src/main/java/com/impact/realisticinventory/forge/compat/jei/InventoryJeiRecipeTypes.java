package com.impact.realisticinventory.forge.compat.jei;

import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.wheelwright.WheelwrightRecipe;
import mezz.jei.api.recipe.RecipeType;

/** Inventory's JEI categories. */
final class InventoryJeiRecipeTypes {
    static final RecipeType<WheelwrightRecipe> WHEELWRIGHT = RecipeType.create(InventoryMod.MOD_ID, "wheelwright", WheelwrightRecipe.class);

    private InventoryJeiRecipeTypes() {
    }
}
