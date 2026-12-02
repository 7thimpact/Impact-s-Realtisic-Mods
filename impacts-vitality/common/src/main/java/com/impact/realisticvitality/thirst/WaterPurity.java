package com.impact.realisticvitality.thirst;

import java.util.Arrays;
import java.util.Optional;

/**
 * How clean water is, from best to worst. Mixing two waters gives the worse one: one sip of salt water spoils a
 * canteen. Pure and Clean are safe; Decent is rain, almost safe; Unclean is untreated water; Dirty and Filthy have soot
 * in them from the ground around where they were taken, and can make you throw up. Salt water is its own kind.
 */
public enum WaterPurity {
    /** Distilled. Saved as {@code purified}, as before, so old canteens and tanks keep their water. */
    PURIFIED("purified", 0x3F76E4),
    CLEAN("clean", 0x4C80DA),
    DECENT("decent", 0x5E8FB0),
    UNCLEAN("unclean", 0x6F8C5C),
    DIRTY("dirty", 0x6B6646),
    FILTHY("filthy", 0x4A4430),
    SALT("salt", 0x5C93BF);

    /** The name saved in NBT and written in logs. */
    public final String serializedName;
    /** The water's tint in a container's bar. */
    public final int liquidColor;

    WaterPurity(String serializedName, int liquidColor) {
        this.serializedName = serializedName;
        this.liquidColor = liquidColor;
    }

    public WaterPurity mixedWith(WaterPurity other) {
        return ordinal() >= other.ordinal() ? this : other;
    }

    /** Pure and Clean water never make you sick. */
    public boolean isSafe() {
        return this == PURIFIED || this == CLEAN;
    }

    /** Dirty and Filthy water have soot in them: they can make you throw up. */
    public boolean hasSoot() {
        return this == DIRTY || this == FILTHY;
    }

    public static Optional<WaterPurity> bySerializedName(String name) {
        return Arrays.stream(values()).filter(purity -> purity.serializedName.equals(name)).findFirst();
    }
}
