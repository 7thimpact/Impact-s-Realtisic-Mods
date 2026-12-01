package com.impact.realisticvitality.forge.datagen;

import com.impact.lib.forge.datagen.ConditionalRecipes;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.forge.condition.FeatureEnabledCondition;
import com.impact.realisticvitality.item.WeatherClothing;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.ICondition;

import java.util.function.Consumer;

/**
 * The weather clothing and the Sewing Table from vanilla materials, while Crafting isn't installed: Fur from rabbit hide
 * with leather, Linen from wheat with string, and the table from planks with string and an iron nugget for the needle.
 */
final class VitalityClothingRecipes {
    private VitalityClothingRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        furClothing(output);
        linenClothing(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, VitalityBlocks.sewingTable())
                .pattern("SN")
                .pattern("PP")
                .pattern("PP")
                .define('S', Items.STRING)
                .define('N', Items.IRON_NUGGET)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_string", has(Items.STRING))
                .save(gearOutput(output, VitalityGear.SEWING_TABLE));
    }

    private static void furClothing(Consumer<FinishedRecipe> output) {
        furShaped(WeatherClothing.FUR_HOOD, "HHH", "L L").save(gearOutput(output, VitalityGear.FUR_HOOD));
        furShaped(WeatherClothing.FUR_COAT, "H H", "HLH", "HHH").save(gearOutput(output, VitalityGear.FUR_COAT));
        furShaped(WeatherClothing.FUR_TROUSERS, "HLH", "H H", "H H").save(gearOutput(output, VitalityGear.FUR_TROUSERS));
        furShaped(WeatherClothing.FUR_BOOTS, "L L", "H H").save(gearOutput(output, VitalityGear.FUR_BOOTS));
    }

    private static void linenClothing(Consumer<FinishedRecipe> output) {
        linenShaped(WeatherClothing.LINEN_WRAP, "WWW", "S S").save(gearOutput(output, VitalityGear.LINEN_WRAP));
        linenShaped(WeatherClothing.LINEN_SHIRT, "S S", "WWW", "WWW").save(gearOutput(output, VitalityGear.LINEN_SHIRT));
        linenShaped(WeatherClothing.LINEN_TROUSERS, "WSW", "W W", "W W").save(gearOutput(output, VitalityGear.LINEN_TROUSERS));
        linenShaped(WeatherClothing.SANDALS, "S S", "W W").save(gearOutput(output, VitalityGear.SANDALS));
    }

    // H is rabbit hide, L leather.
    private static ShapedRecipeBuilder furShaped(WeatherClothing piece, String... rows) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, VitalityItems.clothing(piece));
        for (String row : rows) {
            builder.pattern(row);
        }
        return builder.define('H', Items.RABBIT_HIDE)
                .define('L', Items.LEATHER)
                .unlockedBy("has_rabbit_hide", has(Items.RABBIT_HIDE));
    }

    // W is wheat (its straw is woven), S string.
    private static ShapedRecipeBuilder linenShaped(WeatherClothing piece, String... rows) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, VitalityItems.clothing(piece));
        for (String row : rows) {
            builder.pattern(row);
        }
        return builder.define('W', Items.WHEAT)
                .define('S', Items.STRING)
                .unlockedBy("has_wheat", has(Items.WHEAT));
    }

    private static Consumer<FinishedRecipe> gearOutput(Consumer<FinishedRecipe> output, VitalityGear gear) {
        return conditional(output, FeatureEnabledCondition.of(gear.itemPath), ConditionalRecipes.modNotLoaded(VitalityMod.CRAFTING_MOD_ID));
    }

    private static InventoryChangeTrigger.TriggerInstance has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Consumer<FinishedRecipe> conditional(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(ConditionalRecipes.withConditions(recipe, conditions));
    }
}
