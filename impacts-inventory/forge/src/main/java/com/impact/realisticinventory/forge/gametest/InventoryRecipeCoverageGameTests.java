package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.gametest.RecipeCoverage;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.cart.CartKind;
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
import java.util.stream.Stream;

/**
 * Every Inventory item has a recipe, with or without Impact's Realistic Crafting, except the ones made by hand in the world
 * (listed here). An item that loses its recipe, such as one whose only recipe needs Crafting's parts, fails this test.
 */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventoryRecipeCoverageGameTests {
    private static final String RETIRED_HARNESS = "harness";
    // Keys and Locks are punched at the Iron Punch Cutter instead.
    private static final String KEY = "key";
    private static final String LOCK = "lock";
    /**
     * Items with no recipe on purpose: the retired packs and Harness, which only old worlds hold, what the punch cutter
     * makes, and the finished carts, built in place from a body and wheels (a broken finished cart gives its item back).
     */
    private static final Set<String> HAND_MADE = Stream.of(
                    Arrays.stream(RetiredPack.values()).map(RetiredPack::itemPath),
                    Stream.of(RETIRED_HARNESS, KEY, LOCK),
                    Arrays.stream(CartKind.values()).map(kind -> kind.path))
            .flatMap(paths -> paths)
            .collect(Collectors.toSet());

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
