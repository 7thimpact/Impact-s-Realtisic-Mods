package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.RecipeCoverage;
import com.impact.realisticvitality.VitalityMod;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

/**
 * Every Vitality item has a recipe, with or without Impact's Realistic Crafting, except the ones made by hand in the world
 * (listed here). An item that loses its recipe, such as one whose only recipe needs Crafting's parts, fails this test.
 */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityRecipeCoverageGameTests {
    /**
     * Items made in the world instead of by a recipe: bottles filled at water (filthy, dirty, unclean, salt), from a Rain
     * Barrel (decent) or a Copper Still (pure), or from the air; the Loose Air Tank, which only exists to be hammered with
     * Impact's Realistic Crafting (its recipe needs Crafting's parts); and the old Cold Water bottle, no longer made.
     */
    private static final Set<String> HAND_MADE = Set.of("filthy_water", "dirty_water", "unclean_water", "decent_water", "salt_water", "purified_water",
            "cold_water", "bottled_air", "loose_air_tank");

    private VitalityRecipeCoverageGameTests() {
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyItemHasARecipeOrIsMadeByHand(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Set<ResourceLocation> uncovered = RecipeCoverage.uncovered(VitalityMod.MOD_ID, server.getRecipeManager(), server.registryAccess(), HAND_MADE);
        helper.assertTrue(uncovered.isEmpty(), "Items with no recipe: " + uncovered);
        helper.succeed();
    }
}
