package com.impact.realisticvitality.forge.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.impact.lib.ResourceIds;
import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.lib.forge.datagen.ForeignRecipeBuilder;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.forge.condition.FeatureEnabledCondition;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityRecipeSerializers;
import com.impact.realisticvitality.thirst.ContainerContents;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterPurity;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.function.Consumer;

/**
 * The drink containers', the Rain Barrel's and the Straw Hat's recipes without Crafting installed (the versions made from
 * Crafting's parts are in {@link VitalityCraftingRecipes}), the Wooden Cup purifying on a campfire, and filling containers
 * from bottles in a grid. Thirst Was Taken 2's items are written by ID.
 */
final class VitalityContainerRecipes {
    static final String THIRST_WATERSKIN = "thirstwastaken2:waterskin";
    static final String THIRST_COPPER_CANTEEN = "thirstwastaken2:copper_canteen";
    private static final float CUP_PURIFYING_EXPERIENCE = 0.1F;
    private static final int CUP_PURIFYING_TICKS = 300;

    private VitalityContainerRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        gearRecipes(output);
        cupPurifying(output, WaterPurity.UNCLEAN);
        cupPurifying(output, WaterPurity.SALT);
        SpecialRecipeBuilder.special(VitalityRecipeSerializers.containerFilling()).save(output, VitalityMod.MOD_ID + ":container_filling");
    }

    private static void gearRecipes(Consumer<FinishedRecipe> output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, container(WaterContainer.WOODEN_CUP))
                .requires(Items.BOWL)
                .requires(Items.STICK)
                .unlockedBy("has_bowl", has(Items.BOWL))
                .save(gearOutput(output, WaterContainer.WOODEN_CUP));
        // Thirst Was Taken 2's Copper Canteen inside the prismarine; the same with or without Crafting.
        ForeignRecipeBuilder.of(RecipeSerializer.SHAPED_RECIPE)
                .pattern("PHP")
                .pattern("PCP")
                .key('P', itemIngredient(Items.PRISMARINE_SHARD))
                .key('H', itemIngredient(Items.HEART_OF_THE_SEA))
                .key('C', ForeignRecipeBuilder.item(THIRST_COPPER_CANTEEN))
                .result(itemId(container(WaterContainer.TIDEBOUND_CANTEEN)), 1)
                .save(conditional(output, FeatureEnabledCondition.of(VitalityGear.TIDEBOUND_CANTEEN.itemPath)),
                        ResourceIds.of(VitalityMod.MOD_ID, WaterContainer.TIDEBOUND_CANTEEN.itemPath));
        // Thirst Was Taken 2's Waterskin as the bladder, in a leather harness.
        ForeignRecipeBuilder.of(RecipeSerializer.SHAPED_RECIPE)
                .pattern("LLL")
                .pattern("DWD")
                .pattern("L L")
                .key('L', itemIngredient(Items.LEATHER))
                .key('D', itemIngredient(Items.DIAMOND))
                .key('W', ForeignRecipeBuilder.item(THIRST_WATERSKIN))
                .result(itemId(container(WaterContainer.HYDRATION_PACK)), 1)
                .save(gearOutput(output, VitalityGear.HYDRATION_PACK), ResourceIds.of(VitalityMod.MOD_ID, WaterContainer.HYDRATION_PACK.itemPath));
        waterBlockRecipes(output);
    }

    private static void waterBlockRecipes(Consumer<FinishedRecipe> output) {
        // The barrel with a funnel of planks on top.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, VitalityBlocks.rainBarrel())
                .pattern("P P")
                .pattern(" P ")
                .pattern(" B ")
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BARREL)
                .unlockedBy("has_barrel", has(Items.BARREL))
                .save(gearOutput(output, VitalityGear.RAIN_BARREL));
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, VitalityItems.strawHat())
                .pattern("WWW")
                .pattern("W W")
                .define('W', Items.WHEAT)
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .save(gearOutput(output, VitalityGear.STRAW_HAT));
    }

    private static Consumer<FinishedRecipe> gearOutput(Consumer<FinishedRecipe> output, WaterContainer container) {
        return gearOutput(output, container.gear);
    }

    /** Gear made from vanilla materials while Crafting isn't installed; with Crafting, its version made from Crafting's parts loads. */
    private static Consumer<FinishedRecipe> gearOutput(Consumer<FinishedRecipe> output, VitalityGear gear) {
        return conditional(output, FeatureEnabledCondition.of(gear.itemPath), ConditionalRecipes.modNotLoaded(VitalityMod.CRAFTING_MOD_ID));
    }

    private static void cupPurifying(Consumer<FinishedRecipe> output, WaterPurity purity) {
        ItemStack filled = filledCup(purity);
        ItemStack purified = filledCup(WaterPurity.PURIFIED);
        ResourceLocation id = ResourceIds.of(VitalityMod.MOD_ID, "wooden_cup_purifying_" + purity.serializedName);
        output.accept(new NbtCampfireRecipe(id, filled, purified));
    }

    private static ItemStack filledCup(WaterPurity purity) {
        ItemStack cup = new ItemStack(container(WaterContainer.WOODEN_CUP));
        ContainerContents.water(WaterContainer.WOODEN_CUP.defaultCapacity, purity).writeTo(cup);
        return cup;
    }

    private static Item container(WaterContainer container) {
        return VitalityItems.container(container);
    }

    private static JsonElement itemIngredient(ItemLike item) {
        return ForeignRecipeBuilder.ingredient(Ingredient.of(item));
    }

    private static String itemId(ItemLike item) {
        return ResourceIds.itemId(item.asItem()).toString();
    }

    private static InventoryChangeTrigger.TriggerInstance has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(ConditionalRecipes.withConditions(recipe, conditions));
    }

    /** A campfire recipe whose ingredient and result both carry NBT: a filled cup in, the same cup with purified water out. */
    private record NbtCampfireRecipe(ResourceLocation id, ItemStack input, ItemStack result) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("category", "misc");
            json.add("ingredient", PartialNBTIngredient.of(input.getItem(), input.getTag()).toJson());
            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", ResourceIds.itemId(result.getItem()).toString());
            resultJson.addProperty("nbt", result.getTag().toString());
            json.add("result", resultJson);
            json.addProperty("experience", CUP_PURIFYING_EXPERIENCE);
            json.addProperty("cookingtime", CUP_PURIFYING_TICKS);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return RecipeSerializer.CAMPFIRE_COOKING_RECIPE;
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
