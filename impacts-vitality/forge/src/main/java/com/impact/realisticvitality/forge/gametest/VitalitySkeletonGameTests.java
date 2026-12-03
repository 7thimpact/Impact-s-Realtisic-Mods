package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.ImpactsLib;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityClientConfig;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityFeatures;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.ThirstEdition;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The mod registers with Lib, finds the three mods it builds on, and its config files load with their defaults. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalitySkeletonGameTests {
    static final String LIB_NAMESPACE = ImpactsLib.MOD_ID;
    static final String EMPTY_TEMPLATE = "empty";

    private VitalitySkeletonGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void registersWithLib(GameTestHelper helper) {
        helper.assertTrue(ImpactsLib.registeredImpactMods().contains(VitalityMod.MOD_ID), "Vitality should register itself with Lib");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void runsOnTheThreeModsItBuildsOn(GameTestHelper helper) {
        helper.assertTrue(ImpactsLib.isLoaded(VitalityMod.COLD_SWEAT_MOD_ID), "Cold Sweat is loaded");
        helper.assertTrue(ImpactsLib.isLoaded(VitalityMod.THIN_AIR_MOD_ID), "Thin Air is loaded");
        helper.assertTrue(ImpactsLib.isLoaded(VitalityMod.THIRST_MOD_ID), "Thirst Was Taken 2 is loaded");
        helper.assertFalse(ThirstEdition.isFirst(), "Thirst Was Taken 2 is the thirst edition when it is installed");
        helper.assertTrue(VitalityLinks.thirst() != null && VitalityLinks.air() != null && VitalityLinks.temperature() != null,
                "The links to thirst, Thin Air and Cold Sweat are set");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void registersEveryLogCategory(GameTestHelper helper) {
        ImpactsLog log = ImpactsLog.of(VitalityMod.MOD_ID);
        VitalityLogCategories.ALL.forEach(category ->
                helper.assertTrue(log.registeredCategories().contains(category), "Vitality should register the log category " + category));
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void configsUseTheirDefaults(GameTestHelper helper) {
        VitalityCommonConfig common = VitalityCommonConfig.get();
        for (VitalityGear gearItem : VitalityGear.values()) {
            helper.assertTrue(common.gear.get(gearItem).defaultValue(), "gear." + gearItem.configKey + " should default to true");
        }
        helper.assertTrue(common.debug.isDebugEnabled(), "debug.enabled should default to true");
        VitalityServerConfig server = VitalityServerConfig.get();
        helper.assertTrue(server.purity.decentQuenchedFactor.defaultValue() == 0.75, "Decent water quenches three-quarters as much");
        helper.assertTrue(server.purity.filthyFrom.defaultValue() == 3, "Water by 3 sooty blocks is Filthy");
        helper.assertTrue(server.breathing.airTankRatingPsi.defaultValue() == 3000, "An Air Tank is rated 3000 PSI");
        helper.assertTrue(server.containers.woodenBucketDrinks.defaultValue() == 4, "A Wooden Bucket holds 4 drinks");
        helper.assertTrue(VitalityClientConfig.get().display.isPressureGaugeShown.defaultValue(), "The Pressure Gauge's dial shows by default");
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void everyFeatureNameResolves(GameTestHelper helper) {
        for (String featureName : VitalityFeatures.conditionNames()) {
            helper.assertTrue(VitalityFeatures.byConditionName(featureName).orElseThrow().getAsBoolean(), featureName + " should be on by default");
        }
        helper.assertTrue(VitalityFeatures.byConditionName("pressure_gauge").isPresent(), "Gear is named by its item ID");
        helper.assertTrue(VitalityFeatures.byConditionName("canteen").isEmpty(), "Retired gear has no switch");
        helper.succeed();
    }
}
