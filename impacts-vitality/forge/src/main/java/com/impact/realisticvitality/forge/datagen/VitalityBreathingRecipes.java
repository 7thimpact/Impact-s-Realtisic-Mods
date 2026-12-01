package com.impact.realisticvitality.forge.datagen;

import com.impact.lib.ResourceIds;
import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.lib.forge.datagen.ForeignRecipeBuilder;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.forge.condition.FeatureEnabledCondition;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityRecipeSerializers;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.function.Consumer;

/**
 * Breathing gear recipes without Crafting installed (the versions made from Crafting's parts are in
 * {@link VitalityCraftingRecipes}), the
 * ones that stay the same with it (Shulker Air Tank, Netherite Rebreather, Pressure Gauge). Thin Air's items are written by ID.
 */
final class VitalityBreathingRecipes {
    static final String THIN_AIR_RESPIRATOR = "thinair:respirator";
    static final String THIN_AIR_BLADDER = "thinair:air_bladder";
    private VitalityBreathingRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, mask(BreathingMask.CLOTH_MASK))
                .pattern("WSW")
                .define('W', ItemTags.WOOL)
                .define('S', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING))
                .save(alone(output, VitalityGear.CLOTH_MASK));
        // A wooden bellows: a stick handle over a planks body, with a leather bag below. The same with or without Crafting.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, VitalityItems.handAirPump())
                .pattern("S")
                .pattern("P")
                .pattern("L")
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .define('L', Items.LEATHER)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(gear(output, VitalityGear.HAND_AIR_PUMP));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, VitalityItems.tank(AirTank.AIR_TANK))
                .pattern("I I")
                .pattern("IGI")
                .pattern(" I ")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(alone(output, VitalityGear.AIR_TANK));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, VitalityBlocks.airCompressor())
                .pattern("CPC")
                .pattern("CFC")
                .define('C', Items.COPPER_INGOT)
                .define('P', Items.PISTON)
                .define('F', Items.FURNACE)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(alone(output, VitalityGear.AIR_COMPRESSOR));
        // Thin Air's Respirator, with its Air Bladder as the reservoir, under a gold frame.
        ForeignRecipeBuilder.of(RecipeSerializer.SHAPED_RECIPE)
                .pattern("GRG")
                .pattern(" B ")
                .key('G', ForeignRecipeBuilder.ingredient(Ingredient.of(Items.GOLD_INGOT)))
                .key('R', ForeignRecipeBuilder.item(THIN_AIR_RESPIRATOR))
                .key('B', ForeignRecipeBuilder.item(THIN_AIR_BLADDER))
                .result(ResourceIds.itemId(VitalityItems.mask(BreathingMask.REBREATHER)).toString(), 1)
                .save(alone(output, VitalityGear.REBREATHER), ResourceIds.of(VitalityMod.MOD_ID, BreathingMask.REBREATHER.itemPath));
        sameWithCrafting(output);
    }

    private static void sameWithCrafting(Consumer<FinishedRecipe> output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, VitalityItems.tank(AirTank.SHULKER_AIR_TANK))
                .requires(VitalityItems.tank(AirTank.AIR_TANK))
                .requires(Items.SHULKER_SHELL, 2)
                .unlockedBy("has_shulker_shell", has(Items.SHULKER_SHELL))
                .save(gear(output, VitalityGear.SHULKER_AIR_TANK));
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(mask(BreathingMask.REBREATHER)),
                        Ingredient.of(Items.NETHERITE_INGOT), RecipeCategory.COMBAT, VitalityItems.mask(BreathingMask.NETHERITE_REBREATHER))
                .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
                .save(gear(output, VitalityGear.NETHERITE_REBREATHER), ResourceIds.of(VitalityMod.MOD_ID, "netherite_rebreather_smithing"));
        // A dial behind glass, on copper, with a redstone needle.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, VitalityItems.pressureGauge())
                .pattern(" G ")
                .pattern("CRC")
                .define('G', Items.GLASS_PANE)
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(gear(output, VitalityGear.PRESSURE_GAUGE));
    }

    private static ItemLike mask(BreathingMask mask) {
        return VitalityItems.mask(mask);
    }

    private static Consumer<FinishedRecipe> alone(Consumer<FinishedRecipe> output, VitalityGear gear) {
        return conditional(output, FeatureEnabledCondition.of(gear.itemPath), ConditionalRecipes.modNotLoaded(VitalityMod.CRAFTING_MOD_ID));
    }

    private static Consumer<FinishedRecipe> gear(Consumer<FinishedRecipe> output, VitalityGear gear) {
        return conditional(output, FeatureEnabledCondition.of(gear.itemPath));
    }

    private static InventoryChangeTrigger.TriggerInstance has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(ConditionalRecipes.withConditions(recipe, conditions));
    }
}
