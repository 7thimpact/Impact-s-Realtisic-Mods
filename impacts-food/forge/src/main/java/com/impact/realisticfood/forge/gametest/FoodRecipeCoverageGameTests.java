package com.impact.realisticfood.forge.gametest;

import com.impact.lib.gametest.RecipeCoverage;
import com.impact.realisticfood.FoodMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

/**
 * Every Food item has a recipe, with or without Impact's Realistic Crafting, except the ones made by hand in the world
 * (listed here). An item that loses its recipe, such as one whose only recipe needs Crafting's parts, fails this test.
 */
@GameTestHolder(FoodMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodRecipeCoverageGameTests {
    /** Items made in the world instead of by a recipe: pebbles heated in a fire, soup ladled from a cauldron. */
    // Rotten Food and the Spoiled Stew come from spoiling, and ice from freezing bowls of water, not from recipes.
    private static final Set<String> HAND_MADE = Set.of("hot_pebble", "watery_soup", "rotten_food", "spoiled_stew", "bowl_of_ice_cubes",
            "glass_bowl_of_ice_cubes", "ice_cubes");

    private FoodRecipeCoverageGameTests() {
    }

    @GameTest(templateNamespace = FoodSkeletonGameTests.LIB_NAMESPACE, template = FoodSkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyItemHasARecipeOrIsMadeByHand(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Set<ResourceLocation> uncovered = RecipeCoverage.uncovered(FoodMod.MOD_ID, server.getRecipeManager(), server.registryAccess(), HAND_MADE);
        helper.assertTrue(uncovered.isEmpty(), "Items with no recipe: " + uncovered);
        helper.succeed();
    }
}
