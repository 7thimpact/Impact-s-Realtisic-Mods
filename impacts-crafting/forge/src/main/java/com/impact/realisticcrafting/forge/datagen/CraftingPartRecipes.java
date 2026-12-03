package com.impact.realisticcrafting.forge.datagen;

import com.impact.lib.forge.datagen.ToolCraftingRecipeBuilder;
import com.impact.lib.wood.WoodData;
import com.impact.lib.wood.WoodKind;
import com.impact.realisticcrafting.config.OverhaulCategory;
import com.impact.realisticcrafting.item.CraftingPart;
import com.impact.realisticcrafting.item.CraftingTool;
import com.impact.realisticcrafting.item.PebbleKind;
import com.impact.realisticcrafting.registry.CraftingItems;
import com.impact.realisticcrafting.registry.CraftingTags;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Consumer;

import static com.impact.realisticcrafting.forge.datagen.CraftingRecipeOutputs.has;
import static com.impact.realisticcrafting.forge.datagen.CraftingRecipeOutputs.id;
import static com.impact.realisticcrafting.forge.datagen.CraftingRecipeOutputs.overhaulRecipe;
import static com.impact.realisticcrafting.forge.datagen.CraftingRecipeOutputs.partRecipe;

/**
 * The starting recipes: planks and sticks (replacing vanilla's), the per-wood Trimmed Planks, Trimmed Sticks, Shaped
 * Stone, Stone Hinges, Twine and String Clumps, the Bone Needle and the Flint Chisel. Trimming wood gives Wood Scraps
 * (Crafting's tool-crafting overrides give none for crimson and warped wood).
 */
final class CraftingPartRecipes {
    private static final int TRIMMED_PLANKS_PER_LOG = 2;
    private static final int STICKS_PER_TWO_PLANKS = 4;
    private static final int TRIMMED_STICKS_PER_PLANKS = 2;
    private static final int HINGES_PER_STONE = 2;
    private static final int PEBBLES_PER_SHAPED_STONE = 4;
    private static final int PEBBLES_FROM_STONE = 4;
    private static final Ingredient TRIMMING_TOOLS = Ingredient.of(CraftingTags.TRIMMING_TOOLS);
    private static final Ingredient WOOD_TRIMMING_TOOLS = Ingredient.of(CraftingTags.WOOD_TRIMMING_TOOLS);

    private CraftingPartRecipes() {
    }

    static void build(Consumer<FinishedRecipe> output) {
        WoodData.VANILLA_WOODS.forEach(wood -> planksAndTrimmedPlanks(output, wood));
        sticks(output);
        trimmedSticks(output);
        Consumer<FinishedRecipe> partOutput = partRecipe(output);
        shapedStoneAndPebbles(partOutput);
        trimming(ToolCraftingRecipeBuilder.of(CraftingItems.part(CraftingPart.STONE_HINGE), HINGES_PER_STONE)
                .requires(CraftingItems.part(CraftingPart.SHAPED_STONE)), false)
                .save(partOutput, id(CraftingPart.STONE_HINGE.path));
        trimming(ToolCraftingRecipeBuilder.of(CraftingItems.tool(CraftingTool.BONE_NEEDLE)).requires(Items.BONE), false)
                .save(partOutput, id(CraftingTool.BONE_NEEDLE.path));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, CraftingItems.tool(CraftingTool.FLINT_CHISEL))
                .pattern("F")
                .pattern("S")
                .define('F', Items.FLINT)
                .define('S', CraftingItems.part(CraftingPart.TRIMMED_STICK))
                .unlockedBy("has_trimmed_stick", has(CraftingItems.part(CraftingPart.TRIMMED_STICK)))
                .save(partOutput, id(CraftingTool.FLINT_CHISEL.path));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, CraftingItems.part(CraftingPart.TWINE))
                .pattern("S")
                .pattern("S")
                .define('S', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING))
                .save(partOutput, id(CraftingPart.TWINE.path));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, CraftingItems.part(CraftingPart.STRING_CLUMP))
                .pattern("SS")
                .define('S', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING))
                .save(partOutput, id(CraftingPart.STRING_CLUMP.path));
    }

    // Pebbles alone press into Shaped Stone. A pebble knocked against its stone chips off fresh pebbles: the pebble is
    // used up into them, so they all come out whole and stack.
    private static void shapedStoneAndPebbles(Consumer<FinishedRecipe> partOutput) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CraftingItems.part(CraftingPart.SHAPED_STONE))
                .requires(Ingredient.of(CraftingTags.PEBBLES), PEBBLES_PER_SHAPED_STONE)
                .unlockedBy("has_pebble", has(CraftingTags.PEBBLES))
                .save(partOutput, id(CraftingPart.SHAPED_STONE.path));
        for (PebbleKind kind : PebbleKind.values()) {
            Item pebble = CraftingItems.pebble(kind);
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pebble, PEBBLES_FROM_STONE)
                    .requires(Ingredient.of(CraftingTags.PEBBLES))
                    .requires(kind.packedBlock())
                    .unlockedBy("has_pebble", has(CraftingTags.PEBBLES))
                    .save(partOutput, id(kind.itemPath + "s_from_stone"));
        }
    }

    // A bare log gives 1 planks by hand, so a new player is never stuck; with a trimming tool it gives 2.
    private static void planksAndTrimmedPlanks(Consumer<FinishedRecipe> output, ResourceLocation wood) {
        Item planks = WoodData.vanillaItem(wood, WoodKind.PLANKS).orElseThrow();
        Consumer<FinishedRecipe> woodOutput = overhaulRecipe(output, OverhaulCategory.WOOD);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks)
                .requires(WoodData.logTag(wood))
                .group("planks")
                .unlockedBy("has_logs", has(WoodData.logTag(wood)))
                .save(woodOutput, id(wood.getPath() + "_planks_by_hand"));
        woodTrimming(ToolCraftingRecipeBuilder.of(planks, TRIMMED_PLANKS_PER_LOG).requires(Ingredient.of(WoodData.logTag(wood))))
                .save(woodOutput, id(wood.getPath() + "_planks"));
        woodTrimming(ToolCraftingRecipeBuilder.of(WoodData.of(CraftingItems.trimmedPlanks(), wood)).requires(planks))
                .save(partRecipe(output), id("trimmed_" + wood.getPath() + "_planks"));
    }

    // Vanilla sticks stay an item but need a trimming tool: vanilla's shape (2 planks stacked), at 1 planks to 2 sticks.
    // A single planks with a trimming tool makes Trimmed Planks instead.
    private static void sticks(Consumer<FinishedRecipe> output) {
        trimming(ToolCraftingRecipeBuilder.of(Items.STICK, STICKS_PER_TWO_PLANKS).pattern("P").pattern("P").define('P', Ingredient.of(ItemTags.PLANKS)), true)
                .save(overhaulRecipe(output, OverhaulCategory.WOOD), id("sticks"));
        trimming(ToolCraftingRecipeBuilder.of(Items.STICK, 1).pattern("B").pattern("B").define('B', Items.BAMBOO), false)
                .save(overhaulRecipe(output, OverhaulCategory.WOOD), id("stick_from_bamboo"));
    }

    private static void trimmedSticks(Consumer<FinishedRecipe> output) {
        trimming(ToolCraftingRecipeBuilder.of(CraftingItems.part(CraftingPart.TRIMMED_STICK), TRIMMED_STICKS_PER_PLANKS)
                .requires(CraftingItems.trimmedPlanks()), true)
                .save(partRecipe(output), id(CraftingPart.TRIMMED_STICK.path));
    }

    // Wood also trims with an axe.
    private static ToolCraftingRecipeBuilder woodTrimming(ToolCraftingRecipeBuilder recipe) {
        recipe.tool(WOOD_TRIMMING_TOOLS);
        recipe.byproduct(CraftingItems.part(CraftingPart.WOOD_SCRAPS), 1, 1.0F);
        return recipe;
    }

    private static ToolCraftingRecipeBuilder trimming(ToolCraftingRecipeBuilder recipe, boolean givesWoodScraps) {
        recipe.tool(TRIMMING_TOOLS);
        if (givesWoodScraps) {
            recipe.byproduct(CraftingItems.part(CraftingPart.WOOD_SCRAPS), 1, 1.0F);
        }
        return recipe;
    }
}
