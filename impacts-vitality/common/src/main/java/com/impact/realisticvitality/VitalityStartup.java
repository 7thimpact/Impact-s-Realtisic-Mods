package com.impact.realisticvitality;

import com.impact.lib.ImpactsLib;
import com.impact.lib.StartupSummary;
import com.impact.lib.command.ImpactsCommands;
import com.impact.lib.event.ImpactsEvents;
import com.impact.lib.hold.HoldToUse;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.advancement.VitalityTriggers;
import com.impact.realisticvitality.command.VitalityCommand;
import com.impact.realisticvitality.config.VitalityClientConfig;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.item.HandAirPumping;
import com.impact.realisticvitality.link.ThirstEdition;
import com.impact.realisticvitality.network.VitalityNetwork;
import com.impact.realisticvitality.registry.VitalityBlocks;
import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.registry.VitalityRecipeSerializers;
import com.impact.realisticvitality.thirst.WaterContainers;
import com.impact.realisticvitality.thirst.WoodenBuckets;

/** Vitality's startup steps that don't depend on the mod loader. */
public final class VitalityStartup {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private VitalityStartup() {
    }

    /** Mod construction: registers with Lib, then the log categories, config files, blocks, items, the network channel and the {@code /impacts vitality} command. */
    public static void onModConstruction() {
        ImpactsLib.registerImpactMod(VitalityMod.MOD_ID);
        LOG.registerCategories(VitalityLogCategories.ALL);
        VitalityCommonConfig.register();
        VitalityServerConfig.register();
        VitalityClientConfig.register();
        VitalityBlocks.register();
        VitalityItems.register();
        VitalityRecipeSerializers.register();
        VitalityNetwork.create();
        ImpactsCommands.addSubcommand(VitalityCommand::build);
        ImpactsEvents.onWaterFilled(WoodenBuckets::onWaterFilled);
        ImpactsLib.onModsReady(impactMods -> {
            WaterContainers.registerCauldronInteractions();
            HoldToUse.register(VitalityItems.handAirPump(), new HandAirPumping());
            VitalityTriggers.registerAll();
            logStartup();
        });
    }

    private static void logStartup() {
        StartupSummary.log(VitalityMod.MOD_ID);
        LOG.debug(VitalityLogCategories.COMPAT, "srf", "found", ImpactsLib.isLoaded(StartupSummary.SALTYS_REALISTIC_FORGING_MOD_ID));
        LOG.debug(VitalityLogCategories.COMPAT, "add-on of", "coldSweat", ImpactsLib.isLoaded(VitalityMod.COLD_SWEAT_MOD_ID),
                "thinAir", ImpactsLib.isLoaded(VitalityMod.THIN_AIR_MOD_ID),
                "thirstWasTaken", ImpactsLib.isLoaded(VitalityMod.THIRST_WAS_TAKEN_MOD_ID),
                "thirstWasTaken2", ImpactsLib.isLoaded(VitalityMod.THIRST_MOD_ID),
                "thirstEdition", ThirstEdition.selectedName());
    }
}
