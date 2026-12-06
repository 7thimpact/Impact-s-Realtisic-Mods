package com.impact.realisticvitality.forge;

import com.impact.lib.forge.ForgeModConstruction;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.VitalityStartup;
import com.impact.realisticvitality.forge.link.ColdSweatTemperatureLink;
import com.impact.realisticvitality.forge.link.ThinAirLink;
import com.impact.realisticvitality.forge.link.ThirstWasTaken1Containers;
import com.impact.realisticvitality.forge.link.ThirstWasTaken1Link;
import com.impact.realisticvitality.forge.link.ThirstWasTaken2Link;
import com.impact.realisticvitality.forge.mixin.ThirstSamplingTarget;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.ThirstEdition;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.thirst.Drinking;
import com.impact.realisticvitality.forge.client.VitalityForgeClient;
import com.impact.realisticvitality.forge.compat.curios.VitalityCurios;
import com.impact.realisticvitality.forge.condition.FeatureEnabledCondition;
import com.impact.realisticvitality.forge.datagen.VitalityDataGenerators;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import java.util.Optional;

/** Impact's Realistic Vitality on Forge: connects the loader-independent parts to Forge's events. */
@Mod(VitalityMod.MOD_ID)
public final class ImpactsVitalityForge {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    public ImpactsVitalityForge(FMLJavaModLoadingContext context) {
        boolean hasSecondEdition = ModList.get().isLoaded(VitalityMod.THIRST_MOD_ID);
        boolean hasFirstEdition = ModList.get().isLoaded(VitalityMod.THIRST_WAS_TAKEN_MOD_ID);
        if (!hasSecondEdition && !hasFirstEdition) {
            throw new IllegalStateException("Impact's Realistic Vitality needs Thirst Was Taken or Thirst Was Taken 2.");
        }
        // Edition 2 wins when both are installed. Its link class is the only one loaded in that case.
        ThirstLink thirstLink = hasSecondEdition ? new ThirstWasTaken2Link() : new ThirstWasTaken1Link();
        ThirstEdition.select(hasSecondEdition ? ThirstEdition.Edition.SECOND : ThirstEdition.Edition.FIRST);
        VitalityLinks.set(thirstLink, new ThinAirLink(), new ColdSweatTemperatureLink());
        if (ThirstEdition.isFirst()) {
            MinecraftForge.EVENT_BUS.addListener(ThirstWasTaken1Containers::onRegisterValues);
        }
        ForgeModConstruction.run(context, VitalityStartup::onModConstruction);
        VitalityLinks.thirst().onWaterDrunk(Drinking::onWaterDrunk);
        if (hasSecondEdition) {
            reportWaterGradingHook();
        }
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

    // Without the hook into Thirst Was Taken 2's grading, the ground no longer soils water: worth a warning, not a crash.
    private static void reportWaterGradingHook() {
        Optional<String> problem = ThirstSamplingTarget.problem();
        if (problem.isPresent()) {
            LOG.warn(VitalityLogCategories.PURITY, "ground soiling off", "reason", problem.get());
            return;
        }
        LOG.debug(VitalityLogCategories.PURITY, "ground soiling hooked into thirst grading");
    }

    private static void onRegister(RegisterEvent event) {
        // Forge asks for condition serializers to be registered while recipe serializers register.
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS)) {
            CraftingHelper.register(FeatureEnabledCondition.Serializer.INSTANCE);
        }
    }
}
