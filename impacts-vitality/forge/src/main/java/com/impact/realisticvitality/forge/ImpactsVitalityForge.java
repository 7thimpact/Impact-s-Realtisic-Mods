package com.impact.realisticvitality.forge;

import com.impact.lib.forge.ForgeModConstruction;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.VitalityStartup;
import com.impact.realisticvitality.forge.link.ThinAirLink;
import com.impact.realisticvitality.forge.link.ThirstWasTaken2Link;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.thirst.Drinking;
import com.impact.realisticvitality.forge.client.VitalityForgeClient;
import com.impact.realisticvitality.forge.compat.curios.VitalityCurios;
import com.impact.realisticvitality.forge.condition.FeatureEnabledCondition;
import com.impact.realisticvitality.forge.datagen.VitalityDataGenerators;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/** Impact's Realistic Vitality on Forge: connects the loader-independent parts to Forge's events. */
@Mod(VitalityMod.MOD_ID)
public final class ImpactsVitalityForge {
    public ImpactsVitalityForge(FMLJavaModLoadingContext context) {
        VitalityLinks.set(new ThirstWasTaken2Link(), new ThinAirLink());
        ForgeModConstruction.run(context, VitalityStartup::onModConstruction);
        VitalityLinks.thirst().onWaterDrunk(Drinking::onWaterDrunk);
        context.getModEventBus().addListener(VitalityDataGenerators::onGatherData);
        context.getModEventBus().addListener(ImpactsVitalityForge::onRegister);
        VitalityForgeEvents.register();
        if (ModList.get().isLoaded(VitalityMod.CURIOS_MOD_ID)) {
            VitalityCurios.register(context.getModEventBus());
        }
        if (FMLEnvironment.dist.isClient()) {
            VitalityForgeClient.register(context.getModEventBus());
        }
    }

    private static void onRegister(RegisterEvent event) {
        // Forge asks for condition serializers to be registered while recipe serializers register.
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS)) {
            CraftingHelper.register(FeatureEnabledCondition.Serializer.INSTANCE);
        }
    }
}
