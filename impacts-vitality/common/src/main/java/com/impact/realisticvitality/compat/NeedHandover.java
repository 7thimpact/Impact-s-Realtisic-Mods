package com.impact.realisticvitality.compat;

import com.impact.realisticvitality.config.VitalityNeed;

import java.util.List;

/**
 * The mods Vitality hands a need over to: temperature to Cold Sweat, thirst to Thirst Was Taken (either version), the
 * air system to Thin Air. The need's items stay; only Vitality's own system for it stops.
 */
public enum NeedHandover {
    TEMPERATURE(VitalityNeed.TEMPERATURE, "temperatureToColdSweat", "Cold Sweat", List.of("cold_sweat")),
    THIRST(VitalityNeed.THIRST, "thirstToThirstWasTaken", "Thirst Was Taken", List.of("thirst", "thirstwastaken2")),
    AIR(VitalityNeed.AIR, "airToThinAir", "Thin Air", List.of("thinair"));

    public final VitalityNeed need;
    /** The config key under {@code compat}. */
    public final String configKey;
    public final String otherModName;
    /** The other mod's IDs; any one of them being loaded counts. */
    public final List<String> otherModIds;

    NeedHandover(VitalityNeed need, String configKey, String otherModName, List<String> otherModIds) {
        this.need = need;
        this.configKey = configKey;
        this.otherModName = otherModName;
        this.otherModIds = otherModIds;
    }

    public static NeedHandover of(VitalityNeed need) {
        for (NeedHandover handover : values()) {
            if (handover.need == need) {
                return handover;
            }
        }
        throw new IllegalArgumentException("No handover for " + need);
    }
}
