package com.impact.lib;

import com.impact.lib.advancement.LibTriggers;
import com.impact.lib.attachment.PlayerAttachments;
import com.impact.lib.config.LibClientConfig;
import com.impact.lib.config.LibCommonConfig;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.counter.ImpactsCounters;
import com.impact.lib.crafting.ToolCrafting;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.dump.ImpactsDump;
import com.impact.lib.dump.LibBlockDumpSection;
import com.impact.lib.dump.LibItemDumpSection;
import com.impact.lib.dump.LibPlayerDumpSection;
import com.impact.lib.fuel.CompostRegistry;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.grinding.Grinding;
import com.impact.lib.hold.WorkMotions;
import com.impact.lib.log.DebugLogFile;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.network.LibNetwork;
import com.impact.lib.network.NetworkChannel;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.lib.temperature.TemperatureReadings;
import com.impact.lib.weight.ItemWeights;

import java.nio.file.Path;

/** Lib's startup steps that don't depend on the mod loader. The loader module calls them in this order. */
public final class LibStartup {
    private static final String LOGS_FOLDER_NAME = "logs";
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);

    private LibStartup() {
    }

    /** Mod construction: Lib's log categories, config files, network channel, dump section and debug log file. */
    public static void onModConstruction() {
        LOG.registerCategories(LibLogCategories.ALL);
        ImpactsDump.registerPlayerSection(LibPlayerDumpSection.SECTION_NAME, new LibPlayerDumpSection());
        ImpactsDump.registerItemSection(LibItemDumpSection.SECTION_NAME, new LibItemDumpSection());
        ImpactsDump.registerBlockSection(LibBlockDumpSection.SECTION_NAME, new LibBlockDumpSection());
        LibCommonConfig commonConfig = LibCommonConfig.register();
        LibServerConfig.register();
        LibClientConfig.register();
        NetworkChannel libChannel = LibNetwork.create();
        WorkMotions.register(libChannel);
        TemperatureReadings.register(libChannel);
        ItemWeights.register(libChannel);
        ToolCrafting.register();
        Grinding.register();
        Gloves.register();
        PlayerAttachments.register(ImpactsCounters.COUNTERS);
        ImpactsLog.useFamilyDebugSwitch(commonConfig.isFamilyDebugOn::get);
        commonConfig.file.onLoad(LibStartup::applyDebugLogFile);
        applyDebugLogFile();
    }

    /**
     * Every mod finished common setup (runs on the main thread): registers Lib's advancement triggers, logs the
     * startup summary and tells listeners which Impact mods are present.
     */
    public static void onModsReady() {
        LibTriggers.registerAll();
        CompostRegistry.applyAll();
        Grinding.registerHoldActions();
        StartupSummary.log(ImpactsLib.MOD_ID);
        ImpactsLib.announceModsReady();
    }

    private static void applyDebugLogFile() {
        LibCommonConfig.LogFileSettings logFile = LibCommonConfig.get().logFile;
        Path logsDirectory = LoaderPlatform.current().gameDirectory().resolve(LOGS_FOLDER_NAME);
        DebugLogFile.apply(new DebugLogFile.Settings(logFile.isEnabled.get(), logsDirectory,
                logFile.sizeMegabytes.get(), logFile.fileCount.get()));
    }

}
