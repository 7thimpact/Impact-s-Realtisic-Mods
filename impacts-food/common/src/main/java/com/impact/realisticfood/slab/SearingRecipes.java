package com.impact.realisticfood.slab;

import com.impact.lib.ResourceIds;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.registry.ModRegistrar;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.cooking.CookingTimes;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodStyle;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The {@code impactsfood:searing} recipe type: raw food cooks on a Cooking Slab, cooked food sears, and seared or dried
 * food burns into Burnt Scraps. Data generation names its recipes with {@link #recipeId}, and each one's time follows
 * {@code cookingSlabs.rawCookTicks}, {@code searTicks} or {@code burnTicks}.
 */
public final class SearingRecipes {
    public static final ResourceLocation ID = ResourceIds.of(FoodMod.MOD_ID, "searing");
    private static final String FOLDER = "searing/";
    private static Supplier<RecipeType<SearingRecipe>> recipeType;
    private static Supplier<SearingRecipe.Serializer> serializer;

    private SearingRecipes() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        ModRegistrar registrar = LoaderPlatform.current().registrar(FoodMod.MOD_ID);
        recipeType = registrar.register(Registries.RECIPE_TYPE, ID.getPath(), SearingRecipes::newRecipeType);
        serializer = registrar.register(Registries.RECIPE_SERIALIZER, ID.getPath(), SearingRecipe.Serializer::new);
        registerCookingTimes();
    }

    public static RecipeType<SearingRecipe> recipeType() {
        return recipeType.get();
    }

    public static SearingRecipe.Serializer serializer() {
        return serializer.get();
    }

    public static Optional<SearingRecipe> find(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(recipeType(), new SimpleContainer(stack), level);
    }

    /** {@code impactsfood:searing/<result>_from_<input>}. */
    public static ResourceLocation recipeId(String resultPath, String inputPath) {
        return ResourceIds.of(FoodMod.MOD_ID, FOLDER + resultPath + "_from_" + inputPath);
    }

    /** {@code impactsfood:searing/burnt_food}: one recipe burns every seared and dried food. */
    public static ResourceLocation burntRecipeId() {
        return ResourceIds.of(FoodMod.MOD_ID, FOLDER + FixedFood.BURNT_FOOD.itemPath);
    }

    private static void registerCookingTimes() {
        for (FoodBase base : FoodBase.values()) {
            CookingTimes.register(recipeId(FoodStyle.SEARED.itemPath(base), base.path), () -> FoodServerConfig.get().cookingSlabs.searTicks.get());
            base.rawPath().ifPresent(rawPath -> CookingTimes.register(recipeId(base.path, rawPath),
                    () -> FoodServerConfig.get().cookingSlabs.rawCookTicks.get()));
        }
        CookingTimes.register(burntRecipeId(), () -> FoodServerConfig.get().cookingSlabs.burnTicks.get());
    }

    private static RecipeType<SearingRecipe> newRecipeType() {
        return new RecipeType<>() {
            @Override
            public String toString() {
                return ID.toString();
            }
        };
    }
}
