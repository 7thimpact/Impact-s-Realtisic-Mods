package com.impact.realisticvitality.compat;

import com.impact.lib.ImpactsLib;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityNeed;
import com.impact.realisticvitality.debug.VitalityLogCategories;

/**
 * Whether each of Vitality's needs runs, or is left to another mod: a need runs while its switch is on and it isn't
 * handed over. A handover keeps the need's items, recipes and gear; it stops Vitality's own ticking, HUD and effects.
 */
public final class Handovers {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private Handovers() {
    }

    /** Whether Vitality's own system for the need runs. */
    public static boolean isRunning(VitalityNeed need) {
        return VitalityCommonConfig.get().isOn(need) && !isHandedOver(NeedHandover.of(need));
    }

    public static boolean isHandedOver(NeedHandover handover) {
        HandoverMode mode = VitalityCommonConfig.get().handovers.get(handover).get();
        return switch (mode) {
            case ALWAYS -> true;
            case NEVER -> false;
            case AUTO -> isOtherModLoaded(handover);
        };
    }

    public static boolean isOtherModLoaded(NeedHandover handover) {
        return handover.otherModIds.stream().anyMatch(ImpactsLib::isLoaded);
    }

    /** One line per handover at startup: whether the other mod is there and what Vitality does about it. */
    public static void logAtStartup() {
        for (NeedHandover handover : NeedHandover.values()) {
            LOG.debug(VitalityLogCategories.COMPAT, "need handover", "need", handover.need.configKey, "mod", handover.otherModName,
                    "installed", isOtherModLoaded(handover), "mode", VitalityCommonConfig.get().handovers.get(handover).get(),
                    "handedOver", isHandedOver(handover));
        }
    }
}
