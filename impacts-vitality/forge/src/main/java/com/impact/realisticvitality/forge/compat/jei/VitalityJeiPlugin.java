package com.impact.realisticvitality.forge.compat.jei;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.air.BreathingMask;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import com.impact.realisticvitality.thirst.WaterGrades;
import com.impact.realisticvitality.thirst.WaterPurity;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;

/**
 * Vitality's JEI plugin: info pages on its water grades, containers, the Rain Barrel, breathing gear, the Pressure Gauge
 * and the Straw Hat. Recipes show in vanilla's categories. JEI finds it on its own.
 */
@JeiPlugin
public final class VitalityJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = ResourceIds.of(VitalityMod.MOD_ID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ItemStack> waters = List.of(WaterGrades.bottle(WaterPurity.FILTHY), WaterGrades.bottle(WaterPurity.DECENT));
        info(registration, waters, "water");
        info(registration, Arrays.stream(WaterContainer.values()).map(container -> new ItemStack(VitalityItems.container(container))).toList(), "containers");
        info(registration, stacks(VitalityItems.container(WaterContainer.WOODEN_CUP)), "wooden_cup");
        info(registration, stacks(VitalityItems.container(WaterContainer.TIDEBOUND_CANTEEN)), "tidebound_canteen");
        info(registration, stacks(VitalityItems.container(WaterContainer.HYDRATION_PACK)), "hydration_pack");
        info(registration, stacks(VitalityBlocks.rainBarrel()), "rain_barrel");
        info(registration, stacks(VitalityItems.mask(BreathingMask.CLOTH_MASK)), "cloth_mask");
        info(registration, stacks(VitalityItems.mask(BreathingMask.REBREATHER)), "rebreather");
        info(registration, stacks(VitalityItems.mask(BreathingMask.NETHERITE_REBREATHER)), "netherite_rebreather");
        info(registration, stacks(VitalityItems.bottledAir()), "bottled_air");
        info(registration, stacks(VitalityItems.tank(AirTank.AIR_TANK), VitalityItems.tank(AirTank.SHULKER_AIR_TANK)), "air_tank");
        info(registration, stacks(VitalityItems.handAirPump()), "hand_air_pump");
        info(registration, stacks(VitalityBlocks.airCompressor()), "air_compressor");
        info(registration, stacks(VitalityItems.pressureGauge()), "pressure_gauge");
        info(registration, stacks(VitalityItems.strawHat()), "straw_hat");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.useNbtForSubtypes(VitalityItems.retired().toArray(Item[]::new));
    }

    private static void info(IRecipeRegistration registration, List<ItemStack> stacks, String page) {
        registration.addIngredientInfo(stacks, VanillaTypes.ITEM_STACK, Component.translatable(VitalityTranslations.jeiInfo(page)));
    }

    private static List<ItemStack> stacks(ItemLike... items) {
        return Arrays.stream(items).map(ItemStack::new).toList();
    }
}
