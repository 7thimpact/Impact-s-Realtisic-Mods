package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.RecipeCoverage;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.pack.RetiredPack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Every Inventory item has a recipe, with or without Impact's Realistic Crafting, except the ones made by hand in the world
 * (listed here). An item that loses its recipe, such as one whose only recipe needs Crafting's parts, fails this test.
 */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryRecipeCoverageGameTests {
    /** Items with no recipe on purpose: the retired packs, which only old worlds hold and which turn into new bags. */
    private static final Set<String> HAND_MADE = Arrays.stream(RetiredPack.values()).map(RetiredPack::itemPath).collect(Collectors.toSet());

    private InventoryRecipeCoverageGameTests() {
    }

    @GameTest(templateNamespace = InventorySkeletonGameTests.LIB_NAMESPACE, template = InventorySkeletonGameTests.EMPTY_TEMPLATE)
    public static void everyItemHasARecipeOrIsMadeByHand(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        Set<ResourceLocation> uncovered = RecipeCoverage.uncovered(InventoryMod.MOD_ID, server.getRecipeManager(), server.registryAccess(), HAND_MADE);
        helper.assertTrue(uncovered.isEmpty(), "Items with no recipe: " + uncovered);
        helper.succeed();
    }
}
