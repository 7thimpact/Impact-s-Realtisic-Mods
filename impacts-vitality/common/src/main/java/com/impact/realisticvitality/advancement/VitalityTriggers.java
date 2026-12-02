package com.impact.realisticvitality.advancement;

import com.impact.lib.ResourceIds;
import com.impact.lib.advancement.EventTrigger;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticvitality.VitalityMod;

import java.util.List;

/**
 * Vitality's advancement triggers. Facts each one carries:
 * <ul>
 *   <li>{@code drank}: {@code water} (true for water), {@code purity} (purified, clean, decent, unclean, dirty, filthy,
 *       salt), {@code threw_up}</li>
 *   <li>{@code gear_used}: {@code gear} (air_tank, straw_hat_in_desert_noon)</li>
 * </ul>
 */
public final class VitalityTriggers {
    public static final FactTrigger DRANK = facts("drank");
    public static final FactTrigger GEAR_USED = facts("gear_used");
    /** {@code counters.wellWateredDrinks} drinks drunk ("Well Watered"). */
    public static final EventTrigger WELL_WATERED = event("well_watered");
    /** Lib counter of drinks drunk. */
    public static final String DRINKS_COUNTER = VitalityMod.MOD_ID + ":drinks";
    public static final String TRUE = "true";
    public static final String FALSE = "false";

    private VitalityTriggers() {
    }

    /** Registers every trigger with vanilla. Runs once, on the main thread, before any world loads. */
    public static void registerAll() {
        List.of(DRANK, GEAR_USED, WELL_WATERED).forEach(trigger -> LoaderPlatform.current().registerCriterionTrigger(trigger));
    }

    public static String fact(boolean isTrue) {
        return isTrue ? TRUE : FALSE;
    }

    private static FactTrigger facts(String path) {
        return new FactTrigger(ResourceIds.of(VitalityMod.MOD_ID, path));
    }

    private static EventTrigger event(String path) {
        return new EventTrigger(ResourceIds.of(VitalityMod.MOD_ID, path));
    }
}
