package com.impact.realisticvitality;

/** Impact's Realistic Vitality: extra water grades, ways to carry water and air, and breathing gear, on Cold Sweat, Thin Air and Thirst Was Taken. */
public final class VitalityMod {
    public static final String MOD_ID = "impactsvitality";
    /** Impact's Realistic Crafting: when installed, Vitality's gear recipes switch to its parts. */
    public static final String CRAFTING_MOD_ID = "impactscrafting";
    /** Impact's Realistic Inventory: tanks and the Hydration Pack fit its back slot. */
    public static final String INVENTORY_MOD_ID = "impactsinventory";
    /** Cold Sweat (required): owns body temperature; the Straw Hat is one of its insulators. */
    public static final String COLD_SWEAT_MOD_ID = "cold_sweat";
    /** Thin Air (required): owns air quality; Vitality's masks and tanks work through it. */
    public static final String THIN_AIR_MOD_ID = "thinair";
    /** Thirst Was Taken (edition 1). One of the two thirst mods is required. Edition 2 wins when both are installed. */
    public static final String THIRST_WAS_TAKEN_MOD_ID = "thirst";
    /** Thirst Was Taken 2. One of the two thirst mods is required. This one wins when both are installed. */
    public static final String THIRST_MOD_ID = "thirstwastaken2";
    /** Curios (required by Lib): head, back and charm slots for Vitality's gear. */
    public static final String CURIOS_MOD_ID = "curios";

    private VitalityMod() {
    }
}
