package com.impact.lib.mixin;

import com.impact.lib.crafting.RecipeBookIngredients;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The recipe book counts and places a tool-crafting recipe's tools too. */
@Mixin(targets = "net.minecraft.world.entity.player.StackedContents$RecipePicker")
public abstract class RecipePickerBookMixin {
    @Redirect(method = {"<init>", "tryPick"}, require = 2, allow = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/Recipe;getIngredients()Lnet/minecraft/core/NonNullList;"))
    private NonNullList<Ingredient> impactslib$bookIngredients(Recipe<?> recipe) {
        return RecipeBookIngredients.of(recipe);
    }
}
