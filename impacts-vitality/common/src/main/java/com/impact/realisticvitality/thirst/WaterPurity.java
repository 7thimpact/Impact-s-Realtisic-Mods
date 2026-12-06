package com.impact.realisticvitality.thirst;

import java.util.Arrays;
import java.util.Optional;

/**
 * How clean water is, from best to worst: Thirst Was Taken 2's grades, so a grade means the same thing in every
 * container. Pure and Clean are safe; Unclean is its Murky, untreated water; Dirty can make you throw up. Salt water is
 * its own kind. Mixing two waters gives the worse one: one sip of salt water spoils a canteen.
 */
public enum WaterPurity {
    /** Distilled. Saved as {@code purified}, as before, so old canteens and tanks keep their water. */
    PURIFIED("purified", 0x3F76E4),
    CLEAN("clean", 0x4C80DA),
    /** Thirst Was Taken 2's Murky. Saved as {@code unclean}, as before. */
    UNCLEAN("unclean", 0x6F8C5C),
    DIRTY("dirty", 0x6B6646),
    SALT("salt", 0x5C93BF);

    /** Grades Vitality had before it used Thirst Was Taken 2's, read from old saves as the grade that replaced them. */
    private static final String RETIRED_FILTHY = "filthy";
    private static final String RETIRED_DECENT = "decent";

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

    /** Dirty water can make you throw up. */
    public boolean isDirty() {
        return this == DIRTY;
    }

    /** Fresh water this many grades worse, never past Dirty. Salt water has no grade to lose. */
    public WaterPurity lowered(int grades) {
        if (this == SALT) {
            return this;
        }
        return values()[Math.min(ordinal() + grades, DIRTY.ordinal())];
    }

    /** What boiling leaves: Unclean and Dirty water come out Clean; Pure, Clean and salt water stay as they are. */
    public WaterPurity boiled() {
        return this == UNCLEAN || this == DIRTY ? CLEAN : this;
    }

    public static Optional<WaterPurity> bySerializedName(String name) {
        if (RETIRED_FILTHY.equals(name)) {
            return Optional.of(DIRTY);
        }
        if (RETIRED_DECENT.equals(name)) {
            return Optional.of(CLEAN);
        }
        return Arrays.stream(values()).filter(purity -> purity.serializedName.equals(name)).findFirst();
    }
}
