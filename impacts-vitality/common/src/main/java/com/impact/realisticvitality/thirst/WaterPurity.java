package com.impact.realisticvitality.thirst;

import java.util.Arrays;
import java.util.Optional;

/**
 * How clean water is, from best to worst. Mixing two waters gives the worse one: one sip of salt water spoils a
 * canteen. Pure and Clean are safe (Pure only matters to things that ask for it); Decent is rain, almost safe; Unclean
 * is untreated water; Dirty and Filthy have soot in them from the ground around where they were taken, and need a Water
 * Filter before boiling helps. Salt water is its own kind.
 */
public enum WaterPurity {
    /** Distilled. Saved as {@code purified}, as before, so old canteens and tanks keep their water. */
    PURIFIED("purified"),
    CLEAN("clean"),
    DECENT("decent"),
    UNCLEAN("unclean"),
    DIRTY("dirty"),
    FILTHY("filthy"),
    SALT("salt");

    /** The name saved in NBT and written in logs. */
    public final String serializedName;

    WaterPurity(String serializedName) {
        this.serializedName = serializedName;
    }

    public WaterPurity mixedWith(WaterPurity other) {
        return ordinal() >= other.ordinal() ? this : other;
    }

    /** Pure and Clean water never make you Parched or sick. */
    public boolean isSafe() {
        return this == PURIFIED || this == CLEAN;
    }

    /** Decent, Unclean, Dirty and Filthy water can make you Parched; salt water hurts in its own way. */
    public boolean canMakeParched() {
        return this == DECENT || this == UNCLEAN || this == DIRTY || this == FILTHY;
    }

    /** Dirty and Filthy water have soot in them: they can make you throw up, and boiling alone won't clean them. */
    public boolean hasSoot() {
        return this == DIRTY || this == FILTHY;
    }

    /**
     * What a Water Filter makes of it: the charcoal catches soot, so Dirty and Filthy water come out Unclean (boil it
     * after); anything else, salt water too, comes out Clean. Pure water stays Pure.
     */
    public WaterPurity filtered() {
        return switch (this) {
            case DIRTY, FILTHY -> UNCLEAN;
            case PURIFIED -> PURIFIED;
            default -> CLEAN;
        };
    }

    public static Optional<WaterPurity> bySerializedName(String name) {
        return Arrays.stream(values()).filter(purity -> purity.serializedName.equals(name)).findFirst();
    }
}
