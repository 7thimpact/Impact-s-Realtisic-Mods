package com.impact.realisticinventory.forge.compat.carryon;

import com.impact.realisticinventory.carry.CarriedBlocks;

/**
 * Turns on Inventory's Carry On support. Called only when Carry On is installed; kept apart from the mod's main class
 * so nothing refers to Carry On's classes when it isn't.
 */
public final class CarryOnCompat {
    public static final String MOD_ID = "carryon";

    private CarryOnCompat() {
    }

    public static void register() {
        CarriedBlocks.useBackend(new CarryOnCarriedBlocks());
    }
}
