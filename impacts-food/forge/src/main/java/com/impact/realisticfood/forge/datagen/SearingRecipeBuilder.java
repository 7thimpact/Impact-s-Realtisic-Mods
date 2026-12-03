package com.impact.realisticfood.forge.datagen;

import com.google.gson.JsonObject;
import com.impact.lib.ResourceIds;
import com.impact.realisticfood.slab.SearingRecipes;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;

/**
 * Writes {@code impactsfood:searing} recipes in the shape of vanilla's cooking recipes. Vanilla's cooking builder only
 * knows vanilla's cooking types, and a Cooking Slab isn't in the recipe book, so these have no unlock advancement.
 */
final class SearingRecipeBuilder {
    private final Ingredient input;
    private final ItemLike result;
    private final float experience;
    private final int cookingTicks;

    private SearingRecipeBuilder(Ingredient input, ItemLike result, float experience, int cookingTicks) {
        this.input = input;
        this.result = result;
        this.experience = experience;
        this.cookingTicks = cookingTicks;
    }

    static SearingRecipeBuilder searing(Ingredient input, ItemLike result, float experience, int cookingTicks) {
        return new SearingRecipeBuilder(input, result, experience, cookingTicks);
    }

    void save(Consumer<FinishedRecipe> output, ResourceLocation recipeId) {
        output.accept(new Result(recipeId, input, result, experience, cookingTicks));
    }

    private record Result(ResourceLocation id, Ingredient input, ItemLike result, float experience, int cookingTicks) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("category", CookingBookCategory.FOOD.getSerializedName());
            json.add("ingredient", input.toJson());
            json.addProperty("result", ResourceIds.itemId(result.asItem()).toString());
            json.addProperty("experience", experience);
            json.addProperty("cookingtime", cookingTicks);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return SearingRecipes.serializer();
        }

        @Override
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
