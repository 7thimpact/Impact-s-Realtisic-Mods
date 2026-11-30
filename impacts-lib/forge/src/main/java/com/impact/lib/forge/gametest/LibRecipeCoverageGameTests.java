package com.impact.lib.forge.gametest;

import com.impact.lib.gametest.RecipeCoverage;
import com.impact.lib.ImpactsLib;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

/**
 * Every Lib item has a recipe, with or without Impact's Realistic Crafting, except the ones made by hand in the world
 * (listed here). An item that loses its recipe, such as one whose only recipe needs Crafting's parts, fails this test.
 */
@GameTestHolder(ImpactsLib.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LibRecipeCoverageGameTests {
    /**
     * Items made in the world instead of by a recipe. The grinders get their recipes from the mods that grind (Food);
     * without one of those installed nothing uses them, so they have none.
     */
    private static final Set<String> HAND_MADE = Set.of("wooden_grinder_bowl", "wooden_grinding_stick", "stone_grinder_bowl", "stone_grinding_stick");

    private LibRecipeCoverageGameTests() {
    }

    @GameTest(template = "empty")
    public static void everyItemHasARecipeOrIsMadeByHand(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Set<ResourceLocation> uncovered = RecipeCoverage.uncovered(ImpactsLib.MOD_ID, server.getRecipeManager(), server.registryAccess(), HAND_MADE);
        helper.assertTrue(uncovered.isEmpty(), "Items with no recipe: " + uncovered);
        helper.succeed();
    }
}
