package com.impact.realisticinventory.wheelwright;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * A shaped 3x3 recipe made at the Wheelwright's Bench rather than a crafting table. It reads and matches exactly like a
 * shaped crafting recipe; only its type differs, so crafting tables never see it.
 */
public final class WheelwrightRecipe extends ShapedRecipe {
    public WheelwrightRecipe(ShapedRecipe shape) {
        super(shape.getId(), shape.getGroup(), shape.category(), shape.getWidth(), shape.getHeight(), shape.getIngredients(),
                shape.getResultItem(RegistryAccess.EMPTY), shape.showNotification());
    }

    @Override
    public RecipeType<?> getType() {
        return Wheelwright.recipeType();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Wheelwright.serializer();
    }

    // The bench has no recipe book; JEI shows these on its own page.
    @Override
    public boolean isSpecial() {
        return true;
    }

    /** Reads and writes the recipe exactly like a shaped recipe. */
    public static final class Serializer implements RecipeSerializer<WheelwrightRecipe> {
        @Override
        public WheelwrightRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            return new WheelwrightRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(recipeId, json));
        }

        @Override
        public WheelwrightRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            return new WheelwrightRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(recipeId, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, WheelwrightRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
