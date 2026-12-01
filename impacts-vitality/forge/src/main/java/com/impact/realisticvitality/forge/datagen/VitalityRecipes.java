package com.impact.realisticvitality.forge.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.function.Consumer;

/** Vitality's recipes: the drink containers, the Rain Barrel, the Straw Hat and breathing gear. */
final class VitalityRecipes extends RecipeProvider {
    VitalityRecipes(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> output) {
        VitalityContainerRecipes.build(output);
        VitalityBreathingRecipes.build(output);
        VitalityCraftingRecipes.build(output);
    }
}
