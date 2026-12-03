package com.impact.realisticfood.cooking;

import com.impact.lib.ResourceIds;
import com.impact.lib.config.ConfigValue;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.food.BakingIngredient;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodStyle;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Recipe IDs and cooking times for the cooking styles: cooked food dries in a furnace, bakes in a smoker and roasts on
 * a campfire; roasted and baked food dries with more heat; dried food burns; and Food's new raw foods (tropical fish,
 * rotten flesh, pufferfish, poisonous potatoes, spider eyes, eggs) cook. Data
 * generation names its recipes with these IDs, and each recipe's time follows the server config.
 */
public final class StyleCooking {
    private static final String STYLES_FOLDER = "styles/";
    private static final String COOKING_FOLDER = "cooking/";
    private static final String BAKING_FOLDER = "baking/";
    /** The doughs, which bake like raw food: Dough into a Dough Bun or Flatbread, Loaf Dough into Bread or 3 Flatbread. */
    public static final List<BakingIngredient> DOUGHS = List.of(BakingIngredient.DOUGH, BakingIngredient.LOAF_DOUGH);
    private static final String FROM = "_from_";
    /** The styles more heat dries: roasted and baked food. */
    public static final List<FoodStyle> DRIES_AGAIN = List.of(FoodStyle.TOASTED, FoodStyle.BAKED);
    /** The new raw foods: tropical fish and rotten flesh cook into Food's own cooked versions. */
    public static final List<FixedFood> COOKED_FROM_RAW = List.of(FixedFood.COOKED_TROPICAL_FISH, FixedFood.COOKED_ROTTEN_FLESH,
            FixedFood.COOKED_PUFFERFISH, FixedFood.BAKED_POISONOUS_POTATO, FixedFood.COOKED_SPIDER_EYE);

    private StyleCooking() {
    }

    /** Called once, during mod construction. */
    public static void register() {
        for (FoodBase base : FoodBase.values()) {
            for (CookingMethod method : CookingMethod.values()) {
                CookingTimes.register(styledRecipeId(base, firstStyle(method), method), () -> dryHeatTicks(method).get());
                registerDryingAgain(base, method);
            }
        }
        for (CookingMethod method : CookingMethod.values()) {
            CookingTimes.register(burntRecipeId(method), () -> dryHeatTicks(method).get());
            COOKED_FROM_RAW.forEach(cooked -> CookingTimes.register(rawRecipeId(cooked.itemPath, method), () -> rawTicks(method).get()));
        }
        CookingTimes.register(rawRecipeId(FixedFood.FRIED_EGG.itemPath, CookingMethod.CAMPFIRE), () -> rawTicks(CookingMethod.CAMPFIRE).get());
        for (BakingIngredient dough : DOUGHS) {
            for (CookingMethod method : CookingMethod.values()) {
                CookingTimes.register(bakingRecipeId(dough, method), () -> rawTicks(method).get());
            }
        }
    }

    /** Cooked food's first style in each: a furnace dries it, a smoker bakes it, a campfire roasts it. */
    public static FoodStyle firstStyle(CookingMethod method) {
        return switch (method) {
            case SMELTING -> FoodStyle.DRIED;
            case SMOKING -> FoodStyle.BAKED;
            case CAMPFIRE -> FoodStyle.TOASTED;
        };
    }

    // Roasted and baked food dries with more heat of any kind.
    private static void registerDryingAgain(FoodBase base, CookingMethod method) {
        if (!base.has(FoodStyle.DRIED)) {
            return;
        }
        for (FoodStyle fromStyle : DRIES_AGAIN) {
            CookingTimes.register(driedAgainRecipeId(base, fromStyle, method), () -> dryHeatTicks(method).get());
        }
    }

    /** {@code impactsfood:styles/dried_<base>_from_<style>_<method>}: roasted or baked food drying with more heat. */
    public static ResourceLocation driedAgainRecipeId(FoodBase base, FoodStyle fromStyle, CookingMethod method) {
        return ResourceIds.of(FoodMod.MOD_ID, STYLES_FOLDER + FoodStyle.DRIED.itemPath(base) + FROM + fromStyle.prefix + "_" + method.recipeSuffix);
    }

    /** {@code impactsfood:baking/<dough>_<method>}: Dough and Loaf Dough baking in a furnace or smoker, or on a campfire. */
    public static ResourceLocation bakingRecipeId(BakingIngredient dough, CookingMethod method) {
        return ResourceIds.of(FoodMod.MOD_ID, BAKING_FOLDER + dough.itemPath + "_" + method.recipeSuffix);
    }

    /** {@code impactsfood:styles/<styled item>_from_<method>}. */
    public static ResourceLocation styledRecipeId(FoodBase base, FoodStyle style, CookingMethod method) {
        return ResourceIds.of(FoodMod.MOD_ID, STYLES_FOLDER + style.itemPath(base) + FROM + method.recipeSuffix);
    }

    /** {@code impactsfood:styles/burnt_food_from_<method>}. */
    public static ResourceLocation burntRecipeId(CookingMethod method) {
        return ResourceIds.of(FoodMod.MOD_ID, STYLES_FOLDER + FixedFood.BURNT_FOOD.itemPath + FROM + method.recipeSuffix);
    }

    /** {@code impactsfood:cooking/<result>_from_<method>}, for Food's new raw foods. */
    public static ResourceLocation rawRecipeId(String resultPath, CookingMethod method) {
        return ResourceIds.of(FoodMod.MOD_ID, COOKING_FOLDER + resultPath + FROM + method.recipeSuffix);
    }

    /** Cooking food that is already cooked: its first style, drying again, or burning. */
    public static ConfigValue<Integer> dryHeatTicks(CookingMethod method) {
        FoodServerConfig.StyleSettings styles = FoodServerConfig.get().styles;
        return switch (method) {
            case SMELTING -> styles.dryTicks;
            case SMOKING -> styles.smokerDryTicks;
            case CAMPFIRE -> styles.toastTicks;
        };
    }

    public static ConfigValue<Integer> rawTicks(CookingMethod method) {
        FoodServerConfig.StyleSettings styles = FoodServerConfig.get().styles;
        return switch (method) {
            case SMELTING -> styles.rawFurnaceTicks;
            case SMOKING -> styles.rawSmokerTicks;
            case CAMPFIRE -> styles.rawCampfireTicks;
        };
    }
}
