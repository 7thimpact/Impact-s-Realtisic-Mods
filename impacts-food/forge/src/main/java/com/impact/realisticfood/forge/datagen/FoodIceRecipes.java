package com.impact.realisticfood.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.forge.crafting.WaterBottleIngredient;
import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.lib.forge.datagen.ToolCraftingRecipeBuilder;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.forge.condition.FeatureEnabledCondition;
import com.impact.realisticfood.ice.ChilledFoodRecipes;
import com.impact.realisticfood.ice.IceBowl;
import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.function.Consumer;

/**
 * The ice cube recipes, the same with or without Crafting: the Glass Bowl from glass panes (glass blocks in that shape
 * are vanilla's glass bottles), a bowl of water from a bowl and a water bottle (the bottle comes back), and chilling
 * food with an ice cube.
 */
final class FoodIceRecipes {
    private static final int GLASS_BOWLS_PER_CRAFT = 2;

    private FoodIceRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        Consumer<FinishedRecipe> iceOutput = conditional(output, new FeatureEnabledCondition(FoodFeature.ICE_CUBES));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, FoodItems.glassBowl(), GLASS_BOWLS_PER_CRAFT)
                .pattern("P P")
                .pattern(" P ")
                .define('P', Items.GLASS_PANE)
                .unlockedBy("has_glass_pane", InventoryChangeTrigger.TriggerInstance.hasItems(Items.GLASS_PANE))
                .save(iceOutput);
        for (IceBowl bowl : IceBowl.values()) {
            ToolCraftingRecipeBuilder.of(bowl.waterBowl(), 1)
                    .requires(Ingredient.of(bowl.emptyBowl()))
                    .requires(WaterBottleIngredient.INSTANCE)
                    .remainder(WaterBottleIngredient.INSTANCE, Items.GLASS_BOTTLE)
                    .save(iceOutput, ResourceIds.of(FoodMod.MOD_ID, bowl.waterItemPath));
        }
        SpecialRecipeBuilder.special(ChilledFoodRecipes.serializer()).save(iceOutput, ResourceIds.of(FoodMod.MOD_ID, ChilledFoodRecipes.ID_PATH).toString());
    }

    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(ConditionalRecipes.withConditions(recipe, conditions));
    }
}
