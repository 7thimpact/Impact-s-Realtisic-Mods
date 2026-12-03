package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.config.VitalityGear;

/** Vitality's drink containers, beyond Thirst Was Taken 2's. Each remembers its water's grade and how many drinks are left. */
public enum WaterContainer {
    WOODEN_CUP(VitalityGear.WOODEN_CUP, 1, false, false),
    TIDEBOUND_CANTEEN(VitalityGear.TIDEBOUND_CANTEEN, 8, true, false),
    HYDRATION_PACK(VitalityGear.HYDRATION_PACK, 24, false, true);

    public final VitalityGear gear;
    public final String itemPath;
    public final int defaultCapacity;
    /** Refills itself with purified water. */
    public final boolean refillsItself;
    /** Worn in the back slot (or the chest slot without one), and sipped with a key. */
    public final boolean isWorn;

    WaterContainer(VitalityGear gear, int defaultCapacity, boolean refillsItself, boolean isWorn) {
        this.gear = gear;
        this.itemPath = gear.itemPath;
        this.defaultCapacity = defaultCapacity;
        this.refillsItself = refillsItself;
        this.isWorn = isWorn;
    }
}
