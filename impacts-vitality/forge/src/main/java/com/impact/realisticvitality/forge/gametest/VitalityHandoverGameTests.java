package com.impact.realisticvitality.forge.gametest;

import com.impact.lib.gametest.ConfigOverrides;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.air.AirTicks;
import com.impact.realisticvitality.compat.HandoverMode;
import com.impact.realisticvitality.compat.Handovers;
import com.impact.realisticvitality.compat.NeedHandover;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.config.VitalityNeed;
import com.impact.realisticvitality.network.NeedSwitchesMessage;
import com.impact.realisticvitality.temperature.TemperatureTicks;
import com.impact.realisticvitality.thirst.ThirstDrain;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Needs handed to Cold Sweat, Thirst Was Taken or Thin Air: Vitality's own system for the need stops, its gear stays. */
@GameTestHolder(VitalityMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VitalityHandoverGameTests {
    private static final String LIB_NAMESPACE = VitalitySkeletonGameTests.LIB_NAMESPACE;
    private static final String EMPTY_TEMPLATE = VitalitySkeletonGameTests.EMPTY_TEMPLATE;

    private VitalityHandoverGameTests() {
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void needsRunUnlessTheirModIsInstalled(GameTestHelper helper) {
        for (NeedHandover handover : NeedHandover.values()) {
            helper.assertTrue(Handovers.isHandedOver(handover) == Handovers.isOtherModLoaded(handover),
                    "By default " + handover.need.configKey + " is handed over exactly when " + handover.otherModName + " is installed");
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = LIB_NAMESPACE, template = EMPTY_TEMPLATE)
    public static void aHandedOverNeedStopsButKeepsItsGear(GameTestHelper helper) {
        VitalityCommonConfig config = VitalityCommonConfig.get();
        ConfigOverrides.withValue(config.handovers.get(NeedHandover.TEMPERATURE), HandoverMode.ALWAYS,
                () -> ConfigOverrides.withValue(config.handovers.get(NeedHandover.THIRST), HandoverMode.ALWAYS,
                        () -> ConfigOverrides.withValue(config.handovers.get(NeedHandover.AIR), HandoverMode.ALWAYS, () -> {
                            helper.assertFalse(TemperatureTicks.isOn(), "Temperature handed to Cold Sweat stops Vitality's body temperature");
                            helper.assertFalse(ThirstDrain.isOn(), "Thirst handed to Thirst Was Taken stops Vitality's thirst");
                            helper.assertFalse(AirTicks.isOn(), "Air handed to Thin Air stops Vitality's air");
                            NeedSwitchesMessage switches = NeedSwitchesMessage.fromConfig();
                            for (VitalityNeed need : VitalityNeed.values()) {
                                helper.assertFalse(switches.isOn(need), "Clients hide the " + need.configKey + " HUD");
                            }
                            helper.assertTrue(config.isOn(VitalityGear.CANTEEN) && config.isOn(VitalityGear.FUR_COAT) && config.isOn(VitalityGear.RESPIRATOR),
                                    "The gear and its recipes stay");
                        })));
        ConfigOverrides.withValue(config.handovers.get(NeedHandover.THIRST), HandoverMode.NEVER,
                () -> helper.assertTrue(ThirstDrain.isOn(), "NEVER keeps Vitality's thirst running"));
        helper.succeed();
    }
}
