package com.impact.realisticfood.ice;

import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticfood.FoodMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import java.util.function.Supplier;

/** The serializer of {@link ChilledFoodRecipe}. */
public final class ChilledFoodRecipes {
    public static final String ID_PATH = "chilled_food";
    private static volatile Supplier<SimpleCraftingRecipeSerializer<ChilledFoodRecipe>> serializer;

    private ChilledFoodRecipes() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        serializer = LoaderPlatform.current().registrar(FoodMod.MOD_ID)
                .register(Registries.RECIPE_SERIALIZER, ID_PATH, () -> new SimpleCraftingRecipeSerializer<>(ChilledFoodRecipe::new));
    }

    public static RecipeSerializer<ChilledFoodRecipe> serializer() {
        return serializer.get();
    }
}
