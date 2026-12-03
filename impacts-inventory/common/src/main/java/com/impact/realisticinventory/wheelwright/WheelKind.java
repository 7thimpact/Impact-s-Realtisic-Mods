package com.impact.realisticinventory.wheelwright;

import com.impact.realisticinventory.InventoryMod;

/**
 * The cart wheels made at the Wheelwright's Bench: a plain wooden wheel, and one rimmed in copper or iron. The rimmed
 * ones are named apart from Crafting's Iron Wheel, a minecart part.
 */
public enum WheelKind {
    WOODEN("wooden_wheel"),
    COPPER_RIMMED("copper_rimmed_wheel"),
    IRON_RIMMED("iron_rimmed_wheel");

    public final String path;

    WheelKind(String path) {
        this.path = path;
    }

    public String descriptionId() {
        return "item." + InventoryMod.MOD_ID + "." + path;
    }
}
