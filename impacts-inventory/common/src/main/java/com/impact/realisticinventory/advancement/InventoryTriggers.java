package com.impact.realisticinventory.advancement;

import com.impact.lib.ResourceIds;
import com.impact.lib.advancement.EventTrigger;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticinventory.InventoryMod;

import java.util.List;

/**
 * Inventory's advancement triggers. The spec's four ({@code slot_switched}, {@code pickup_refused}, {@code pack_worn},
 * {@code pack_placed}) plus three for achievements no vanilla trigger can express: {@code quick_draw},
 * {@code pockets_filled} and {@code travel_light}, and the encumbrance achievements' events.
 */
public final class InventoryTriggers {
    public static final SlotSwitchedTrigger SLOT_SWITCHED = new SlotSwitchedTrigger();
    public static final PackWornTrigger PACK_WORN = new PackWornTrigger();
    public static final EventTrigger PICKUP_REFUSED = new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, "pickup_refused"));
    public static final EventTrigger PACK_PLACED = new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, "pack_placed"));
    /** Hit a mob within a second of switching slots. */
    public static final EventTrigger QUICK_DRAW = new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, "quick_draw"));
    /** Every pocket holds something. */
    public static final EventTrigger POCKETS_FILLED = new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, "pockets_filled"));
    /** Entered the Nether with empty pockets and no pack. */
    public static final EventTrigger TRAVEL_LIGHT = new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, "travel_light"));
    /** Became encumbered (any state) after not being. */
    public static final EventTrigger BECAME_ENCUMBERED = event("became_encumbered");
    /** Took damage from being deathly-encumbered. */
    public static final EventTrigger HURT_BY_LOAD = event("hurt_by_load");
    /** Dropped something valuable ({@code #impactsinventory:valuables}) while deathly-encumbered. */
    public static final EventTrigger DROPPED_VALUABLES = event("dropped_valuables");
    /** Became deathly-encumbered at bedrock level. */
    public static final EventTrigger DEATHLY_AT_BEDROCK = event("deathly_at_bedrock");
    /** Sank in water, too heavy to swim. */
    public static final EventTrigger SANK = event("sank");
    /** Over-encumbered with valuables carried, at cave level. */
    public static final EventTrigger VALUABLES_UNDERGROUND = event("valuables_underground");
    /** Survived a fall on half a heart while encumbered. */
    public static final EventTrigger SURVIVED_HEAVY_FALL = event("survived_heavy_fall");
    /** Tried to sleep while encumbered. */
    public static final EventTrigger SLEPT_ENCUMBERED = event("slept_encumbered");
    /** Lib counter behind "Second Nature". */
    public static final String SLOT_SWITCHES_COUNTER = InventoryMod.MOD_ID + ":slot_switches";
    /** Lib counters of whole blocks walked encumbered (any state), and over-encumbered or worse. */
    public static final String ENCUMBERED_BLOCKS_COUNTER = InventoryMod.MOD_ID + ":encumbered_blocks";
    public static final String OVER_ENCUMBERED_BLOCKS_COUNTER = InventoryMod.MOD_ID + ":over_encumbered_blocks";

    private InventoryTriggers() {
    }

    /** Registers every trigger with vanilla. Runs once, on the main thread, before any world loads. */
    public static void registerAll() {
        List.of(SLOT_SWITCHED, PACK_WORN, PICKUP_REFUSED, PACK_PLACED, QUICK_DRAW, POCKETS_FILLED, TRAVEL_LIGHT, BECAME_ENCUMBERED,
                        HURT_BY_LOAD, DROPPED_VALUABLES, DEATHLY_AT_BEDROCK, SANK, VALUABLES_UNDERGROUND, SURVIVED_HEAVY_FALL, SLEPT_ENCUMBERED)
                .forEach(trigger -> LoaderPlatform.current().registerCriterionTrigger(trigger));
    }

    private static EventTrigger event(String path) {
        return new EventTrigger(ResourceIds.of(InventoryMod.MOD_ID, path));
    }
}
