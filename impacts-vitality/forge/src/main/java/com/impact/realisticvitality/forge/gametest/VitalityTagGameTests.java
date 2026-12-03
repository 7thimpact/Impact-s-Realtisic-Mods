package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ResourceIds;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityTags;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Vitality's items and blocks in vanilla's and Forge's shared tags, and what vanilla does with them. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityTagGameTests {
    private VitalityTagGameTests() {
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void headwearIsHelmetsAndTheCompressorNeedsStone(GameTestHelper helper) {
        for (Item headwear : VitalityItems.headwear()) {
            helper.assertTrue(new ItemStack(headwear).is(Tags.Items.ARMORS_HELMETS), headwear + " is in forge:armors/helmets");
        }
        helper.assertTrue(new ItemStack(VitalityItems.mask(BreathingMask.CLOTH_MASK)).is(ItemTags.DAMPENS_VIBRATIONS), "The wool Cloth Mask muffles vibrations");
        BlockState compressor = VitalityBlocks.airCompressor().defaultBlockState();
        helper.assertFalse(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(compressor), "The Air Compressor drops nothing to a wooden pickaxe");
        helper.assertTrue(new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(compressor), "It drops to a stone pickaxe");
        helper.succeed();
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void coldSweatsThermometerReadsLibsTemperatures(GameTestHelper helper) {
        Item thermometer = ResourceIds.item(ResourceIds.of("cold_sweat", "thermometer")).orElseThrow();
        helper.assertTrue(new ItemStack(thermometer).is(ContainerTemperatureHooks.THERMOMETERS), "Cold Sweat's Thermometer is in #impactslib:thermometers");
        helper.succeed();
    }

    @GameTest(templateNamespace = VitalitySkeletonGameTests.LIB_NAMESPACE, template = VitalitySkeletonGameTests.EMPTY_TEMPLATE)
    public static void masksAreThinAirBreathingEquipment(GameTestHelper helper) {
        ItemStack clothMask = new ItemStack(VitalityItems.mask(BreathingMask.CLOTH_MASK));
        helper.assertTrue(clothMask.is(VitalityTags.BREATHING_EQUIPMENT), "The Cloth Mask is Thin Air breathing equipment");
        helper.assertFalse(clothMask.is(VitalityTags.HEAVY_BREATHING_EQUIPMENT), "but not heavy");
        for (BreathingMask rebreather : new BreathingMask[] {BreathingMask.REBREATHER, BreathingMask.NETHERITE_REBREATHER}) {
            ItemStack worn = new ItemStack(VitalityItems.mask(rebreather));
            helper.assertTrue(worn.is(VitalityTags.BREATHING_EQUIPMENT) && worn.is(VitalityTags.HEAVY_BREATHING_EQUIPMENT),
                    rebreather.itemPath + " is breathing and heavy breathing equipment");
        }
        helper.succeed();
    }
}
