package com.impact.realisticinventory.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** Inventory milestone 1: the mod registers with Lib and its config files load with the spec's defaults. */
@GameTestHolder(InventoryMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InventorySkeletonGameTests {
    static final String LIB_NAMESPACE = ImpactsLib.MOD_ID;
    static final String EMPTY_TEMPLATE = "empty";
    private static final int SPEC_SLING_BAG_SLOTS = 3;
    private static final int SPEC_BACKPACK_SLOTS = 9;
    private static final int SPEC_DUFFLE_BAG_SLOTS = 18;
    private static final int SPEC_LARGE_BACKPACK_SLOTS = 27;
    private static final int SPEC_WOOL_SLOTS_LESS = 2;

    private InventorySkeletonGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void registersWithLib(GameTestHelper helper) {
        helper.assertTrue(ImpactsLib.registeredImpactMods().contains(InventoryMod.MOD_ID), "Inventory should register itself with Lib");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void serverConfigUsesSpecDefaults(GameTestHelper helper) {
        InventoryServerConfig config = InventoryServerConfig.get();
        helper.assertTrue(config.hotbar.swapCooldownTicks.defaultValue() == 0, "hotbar.swapCooldownTicks should default to 0");
        helper.assertTrue(config.isCreativeVanilla.defaultValue(), "creativeVanilla should default to true");
        helper.assertTrue(config.pickup.isIntoPack.defaultValue(), "pickup.intoPack should default to true");
        helper.assertFalse(config.packs.isShulkerAllowed.defaultValue(), "packs.allowShulkers should default to false");
        helper.assertTrue(config.packs.slowness.defaultValue().equals(List.of("large_backpack=0.05")), "packs.slowness: only the Large Backpack slows walking");
        helper.assertTrue(config.encumbrance.capacity.defaultValue() == 25.0, "encumbrance.capacity should default to 25");
        helper.assertTrue(config.packs.slingBagSlots.defaultValue() == SPEC_SLING_BAG_SLOTS, "Sling Bags hold 3");
        helper.assertTrue(config.packs.backpackSlots.defaultValue() == SPEC_BACKPACK_SLOTS, "Backpacks hold 9");
        helper.assertTrue(config.packs.duffleBagSlots.defaultValue() == SPEC_DUFFLE_BAG_SLOTS, "Duffle Bags hold 18");
        helper.assertTrue(config.packs.largeBackpackSlots.defaultValue() == SPEC_LARGE_BACKPACK_SLOTS, "Large Backpacks hold 27");
        helper.assertTrue(config.packs.woolSlotsLess.defaultValue() == SPEC_WOOL_SLOTS_LESS, "Wool bags hold 2 less");
        helper.assertTrue(config.firstJoin.overflow.defaultValue() == InventoryServerConfig.OverflowTarget.CHEST, "firstJoin.overflow should default to chest");
        helper.succeed();
    }
}
