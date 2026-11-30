package com.impact.realisticvitality.forge.gametest;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.temperature.BodyTemperature;
import com.impact.realisticvitality.temperature.Insulation;
import com.impact.realisticvitality.temperature.Insulations;
import com.impact.realisticvitality.thirst.BottledWater;
import com.impact.realisticvitality.thirst.DrinkValue;
import com.impact.realisticvitality.thirst.DrinkValues;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The numbers behind Vitality's QoL tooltips, read the way the client reads them for a tooltip: thirst and Hydration per
 * food or drink, warming and cooling foods, and each armor piece's warmth and cooling.
 */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityTooltipGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;

    private VitalityTooltipGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void foodsAndDrinksShowWhatTheyDoToThirst(GameTestHelper helper) {
        helper.assertTrue(DrinkValues.of(VitalityItems.bottle(BottledWater.PURIFIED)).equals(Optional.of(new DrinkValue(6, 4.0F))),
                "Purified Water shows +6 thirst and +4 Hydration");
        helper.assertTrue(DrinkValues.of(new ItemStack(Items.BREAD)).equals(Optional.of(new DrinkValue(-1, 0.0F))),
                "Bread shows the thirst it costs");
        helper.assertTrue(DrinkValues.of(new ItemStack(Items.STONE)).isEmpty(), "Stone shows nothing");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void warmingAndCoolingFoodsShowTheirChange(GameTestHelper helper) {
        helper.assertTrue(BodyTemperature.foodTemperatureChange(new ItemStack(Items.MUSHROOM_STEW)).equals(OptionalDouble.of(15.0)),
                "A soup warms by 15");
        helper.assertTrue(BodyTemperature.foodTemperatureChange(new ItemStack(Items.MELON_SLICE)).equals(OptionalDouble.of(-15.0)),
                "A melon slice cools by 15");
        helper.assertTrue(BodyTemperature.foodTemperatureChange(new ItemStack(Items.BREAD)).isEmpty(), "Bread doesn't change it");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void armorShowsItsWarmthAndCooling(GameTestHelper helper) {
        helper.assertTrue(Insulations.ofArmorPiece(new ItemStack(Items.LEATHER_CHESTPLATE)).equals(new Insulation(3.0, 0.0)),
                "A leather chestplate shows +3 warmth");
        helper.assertTrue(Insulations.ofArmorPiece(new ItemStack(Items.LEATHER_BOOTS)).equals(new Insulation(2.0, 0.0)),
                "Leather boots show +2 warmth");
        helper.assertTrue(Insulations.ofArmorPiece(new ItemStack(Items.CHAINMAIL_HELMET)).equals(new Insulation(0.0, 1.0)),
                "Chainmail shows +1 cooling");
        helper.assertTrue(Insulations.ofArmorPiece(new ItemStack(Items.IRON_LEGGINGS)).equals(new Insulation(-1.0, -1.0)),
                "Iron conducts heat: -1 warmth and cooling");
        helper.assertTrue(Insulations.ofArmorPiece(new ItemStack(Items.DIAMOND_HELMET)).equals(Insulation.NONE), "Diamond shows nothing");
        helper.succeed();
    }
}
