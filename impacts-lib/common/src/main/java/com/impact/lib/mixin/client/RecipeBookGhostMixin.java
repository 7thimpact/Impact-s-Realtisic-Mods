package com.impact.lib.mixin.client;

import com.impact.lib.crafting.RecipeBookIngredients;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The recipe book's ghost shows a tool-crafting recipe's tools in their cells. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookGhostMixin {
    @Redirect(method = "setupGhostRecipe",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Recipe;getIngredients()Lnet/minecraft/core/NonNullList;"))
    private NonNullList<Ingredient> impactslib$bookIngredients(Recipe<?> recipe) {
        return RecipeBookIngredients.of(recipe);
    }
}
