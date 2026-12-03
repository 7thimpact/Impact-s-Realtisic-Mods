package com.impact.realisticfood.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.cooking.CookingMethod;
import com.impact.realisticfood.cooking.StyleCooking;
import com.impact.realisticfood.food.FixedFood;
import com.impact.realisticfood.food.FoodBase;
import com.impact.realisticfood.food.FoodStyle;
import com.impact.realisticfood.forge.condition.FeatureEnabledCondition;
import com.impact.realisticfood.registry.FoodItems;
import com.impact.realisticfood.registry.FoodTags;
import com.impact.realisticfood.slab.SearingRecipes;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Mods.md's cooking tree: cooked food dries in a furnace, bakes in a smoker, roasts on a campfire, sears on a Cooking
 * Slab and boils; raw food boils straight into its boiled version and cooks on a Cooking Slab; roasted and baked food
 * dries with more heat; dried and seared food burns; finished food boils into a Mushy Glob; and the new raw foods
 * cook. Vanilla's own raw-to-cooked recipes stay as they are.
 */
final class FoodStyleRecipes {
    private static final float STYLE_EXPERIENCE = 0.1F;
    private static final float RAW_EXPERIENCE = 0.35F;
    private static final float BURNT_EXPERIENCE = 0.0F;
    private static final String BOILING_FOLDER = "boiling/";
    private static final int MUSH_BOIL_TICKS = 200;

    private FoodStyleRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        for (FoodBase base : FoodBase.values()) {
            firstStyles(output, base);
            driedAgain(output, base);
            boiled(output, base);
            searing(output, base);
        }
        newRawFoods(output);
        overcooking(output);
    }

    // Cooked food dries in a furnace, bakes in a smoker and roasts on a campfire.
    private static void firstStyles(Consumer<FinishedRecipe> output, FoodBase base) {
        Ingredient cooked = Ingredient.of(base.baseItem());
        for (CookingMethod method : CookingMethod.values()) {
            FoodStyle style = StyleCooking.firstStyle(method);
            FoodItems.styled(base, style).ifPresent(styled ->
                    cookingBuilder(method, cooked, styled, STYLE_EXPERIENCE, dryHeatTicks(method))
                            .unlockedBy("has_" + base.path, InventoryChangeTrigger.TriggerInstance.hasItems(base.baseItem()))
                            .save(styleOutput(output, style), StyleCooking.styledRecipeId(base, style, method)));
        }
    }

    // Roasted and baked food dries with more heat of any kind (dried kelp's burn instead, as it's already dried).
    private static void driedAgain(Consumer<FinishedRecipe> output, FoodBase base) {
        Optional<Item> dried = FoodItems.styled(base, FoodStyle.DRIED);
        if (dried.isEmpty()) {
            return;
        }
        for (FoodStyle fromStyle : StyleCooking.DRIES_AGAIN) {
            Item from = FoodItems.styled(base, fromStyle).orElseThrow();
            for (CookingMethod method : CookingMethod.values()) {
                cookingBuilder(method, Ingredient.of(from), dried.get(), STYLE_EXPERIENCE, dryHeatTicks(method))
                        .unlockedBy("has_" + fromStyle.itemPath(base), InventoryChangeTrigger.TriggerInstance.hasItems(from))
                        .save(styleOutput(output, FoodStyle.DRIED), StyleCooking.driedAgainRecipeId(base, fromStyle, method));
            }
        }
    }

    // On a Cooking Slab, raw food cooks into its base food and cooked food sears.
    private static void searing(Consumer<FinishedRecipe> output, FoodBase base) {
        Consumer<FinishedRecipe> slabOutput = conditional(output, new FeatureEnabledCondition(FoodFeature.COOKING_SLABS));
        Item seared = FoodItems.styled(base, FoodStyle.SEARED).orElseThrow();
        searingBuilder(Ingredient.of(base.baseItem()), seared, STYLE_EXPERIENCE, FoodServerConfig.get().cookingSlabs.searTicks.defaultValue())
                .save(conditional(output, styleConditions(FoodStyle.SEARED, new FeatureEnabledCondition(FoodFeature.COOKING_SLABS))), SearingRecipes.recipeId(FoodStyle.SEARED.itemPath(base), base.path));
        base.rawItem().ifPresent(raw -> searingBuilder(Ingredient.of(raw), base.baseItem(), RAW_EXPERIENCE,
                FoodServerConfig.get().cookingSlabs.rawCookTicks.defaultValue())
                .save(slabOutput, SearingRecipes.recipeId(base.path, base.rawPath().orElseThrow())));
    }

    private static SearingRecipeBuilder searingBuilder(Ingredient input, ItemLike result, float experience, int ticks) {
        return SearingRecipeBuilder.searing(input, result, experience, ticks);
    }

    // Cooked food boils into its boiled version, and so does its raw form, in one step.
    private static void boiled(Consumer<FinishedRecipe> output, FoodBase base) {
        Item boiled = FoodItems.styled(base, FoodStyle.BOILED).orElseThrow();
        Consumer<FinishedRecipe> boiledOutput = conditional(output, styleConditions(FoodStyle.BOILED, new FeatureEnabledCondition(FoodFeature.BOILING)));
        BoilingRecipeBuilder.boiling(Ingredient.of(base.baseItem()), boiled, base.boilTime.cookedBoilTicks())
                .save(boiledOutput, boilingId(boiled, base.baseItem()));
        base.rawItem().ifPresent(raw -> BoilingRecipeBuilder.boiling(Ingredient.of(raw), boiled, base.boilTime.rawBoilTicks)
                .save(boiledOutput, boilingId(boiled, raw)));
    }

    private static void newRawFoods(Consumer<FinishedRecipe> output) {
        rawCooking(output, Items.TROPICAL_FISH, FixedFood.COOKED_TROPICAL_FISH, List.of(CookingMethod.values()));
        rawCooking(output, Items.ROTTEN_FLESH, FixedFood.COOKED_ROTTEN_FLESH, List.of(CookingMethod.values()));
        rawCooking(output, Items.PUFFERFISH, FixedFood.COOKED_PUFFERFISH, List.of(CookingMethod.values()));
        rawCooking(output, Items.POISONOUS_POTATO, FixedFood.BAKED_POISONOUS_POTATO, List.of(CookingMethod.values()));
        rawCooking(output, Items.SPIDER_EYE, FixedFood.COOKED_SPIDER_EYE, List.of(CookingMethod.values()));
        // An egg would crack in a furnace; it fries on a campfire.
        rawCooking(output, Items.EGG, FixedFood.FRIED_EGG, List.of(CookingMethod.CAMPFIRE));
    }

    private static void rawCooking(Consumer<FinishedRecipe> output, Item raw, FixedFood cooked, List<CookingMethod> methods) {
        Ingredient input = Ingredient.of(raw);
        Item result = FoodItems.fixedFood(cooked);
        for (CookingMethod method : methods) {
            cookingBuilder(method, input, result, RAW_EXPERIENCE, StyleCooking.rawTicks(method).defaultValue())
                    .unlockedBy("has_" + ResourceIds.itemId(raw).getPath(), InventoryChangeTrigger.TriggerInstance.hasItems(raw))
                    .save(output, StyleCooking.rawRecipeId(cooked.itemPath, method));
        }
    }

    // Dry heat burns dried food, fried eggs, buns and flatbread (and dried kelp's versions, as kelp is already dried); a
    // Cooking Slab also burns seared food. Boiling any finished food makes a Mushy Glob.
    private static void overcooking(Consumer<FinishedRecipe> output) {
        Consumer<FinishedRecipe> overcookingOutput = conditional(output, new FeatureEnabledCondition(FoodFeature.STYLES),
                new FeatureEnabledCondition(FoodFeature.OVERCOOKING));
        Item burntFood = FoodItems.fixedFood(FixedFood.BURNT_FOOD);
        List<Item> dryFinishedFoods = List.of(FoodItems.fixedFood(FixedFood.FRIED_EGG), FoodItems.fixedFood(FixedFood.DOUGH_BUN),
                FoodItems.fixedFood(FixedFood.FLATBREAD));
        // Dried kelp is already dried, so a furnace burns it; smokers, campfires and slabs bake, roast and sear it first.
        List<Item> driedKelpVersions = StyleCooking.DRIES_AGAIN.stream().map(style -> FoodItems.styled(FoodBase.DRIED_KELP, style).orElseThrow()).toList();
        List<Item> burnsWithAnyHeat = Stream.concat(dryFinishedFoods.stream(), driedKelpVersions.stream()).toList();
        for (CookingMethod method : CookingMethod.values()) {
            List<Item> burnsHere = method == CookingMethod.SMELTING ? Stream.concat(burnsWithAnyHeat.stream(), Stream.of(Items.DRIED_KELP)).toList()
                    : burnsWithAnyHeat;
            cookingBuilder(method, anyOf(List.of(FoodTags.DRIED_FOODS), burnsHere), burntFood, BURNT_EXPERIENCE, dryHeatTicks(method))
                    .unlockedBy("has_styled_food", hasAny(FoodTags.STYLED_FOODS))
                    .save(overcookingOutput, StyleCooking.burntRecipeId(method));
        }
        Ingredient burnsOnSlab = anyOf(List.of(FoodTags.DRIED_FOODS, FoodTags.SEARED_FOODS), burnsWithAnyHeat);
        searingBuilder(burnsOnSlab, burntFood, BURNT_EXPERIENCE, FoodServerConfig.get().cookingSlabs.burnTicks.defaultValue())
                .save(conditional(overcookingOutput, new FeatureEnabledCondition(FoodFeature.COOKING_SLABS)), SearingRecipes.burntRecipeId());
        Ingredient boilsIntoMush = anyOf(List.of(FoodTags.STYLED_FOODS), Stream.concat(dryFinishedFoods.stream(),
                Stream.of(FoodItems.fixedFood(FixedFood.BOILED_EGG), FoodItems.fixedFood(FixedFood.DUMPLING), burntFood)).toList());
        BoilingRecipeBuilder.boiling(boilsIntoMush, FoodItems.fixedFood(FixedFood.MUSH), MUSH_BOIL_TICKS)
                .save(conditional(overcookingOutput, new FeatureEnabledCondition(FoodFeature.BOILING)),
                        ResourceIds.of(FoodMod.MOD_ID, BOILING_FOLDER + FixedFood.MUSH.itemPath));
    }

    private static SimpleCookingRecipeBuilder cookingBuilder(CookingMethod method, Ingredient input, ItemLike result, float experience, int ticks) {
        return switch (method) {
            case SMELTING -> SimpleCookingRecipeBuilder.smelting(input, RecipeCategory.FOOD, result, experience, ticks);
            case SMOKING -> SimpleCookingRecipeBuilder.smoking(input, RecipeCategory.FOOD, result, experience, ticks);
            case CAMPFIRE -> SimpleCookingRecipeBuilder.campfireCooking(input, RecipeCategory.FOOD, result, experience, ticks);
        };
    }

    private static Ingredient anyOf(List<TagKey<Item>> tags, List<Item> items) {
        Stream<Ingredient.Value> tagValues = tags.stream().map(Ingredient.TagValue::new);
        Stream<Ingredient.Value> itemValues = items.stream().map(item -> new Ingredient.ItemValue(new ItemStack(item)));
        return Ingredient.fromValues(Stream.concat(tagValues, itemValues));
    }

    private static InventoryChangeTrigger.TriggerInstance hasAny(TagKey<Item> tag) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tag).build());
    }

    private static int dryHeatTicks(CookingMethod method) {
        return StyleCooking.dryHeatTicks(method).defaultValue();
    }

    /** {@code impactsfood:boiling/<result>_from_<input>}. */
    private static ResourceLocation boilingId(Item result, Item input) {
        return ResourceIds.of(FoodMod.MOD_ID, BOILING_FOLDER + ResourceIds.itemId(result).getPath() + "_from_" + ResourceIds.itemId(input).getPath());
    }

    private static ICondition[] styleConditions(FoodStyle style, ICondition... extraConditions) {
        Stream<ICondition> styleSwitches = Stream.of(new FeatureEnabledCondition(FoodFeature.STYLES), new FeatureEnabledCondition(style.feature));
        return Stream.concat(styleSwitches, Stream.of(extraConditions)).toArray(ICondition[]::new);
    }

    private static Consumer<FinishedRecipe> styleOutput(Consumer<FinishedRecipe> output, FoodStyle style) {
        return conditional(output, styleConditions(style));
    }

    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(ConditionalRecipes.withConditions(recipe, conditions));
    }
}
