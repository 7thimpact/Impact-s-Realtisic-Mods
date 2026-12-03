package com.impact.lib.mixin.client;

import com.impact.lib.crafting.RecipeBookIngredients;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The recipe book's pop-up of alternatives draws a tool-crafting recipe with its tools. */
@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
public abstract class OverlayRecipeButtonMixin {
    @Redirect(method = "calculateIngredientsPositions",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Recipe;getIngredients()Lnet/minecraft/core/NonNullList;"))
    private NonNullList<Ingredient> impactslib$bookIngredients(Recipe<?> recipe) {
        return RecipeBookIngredients.of(recipe);
    }
}
