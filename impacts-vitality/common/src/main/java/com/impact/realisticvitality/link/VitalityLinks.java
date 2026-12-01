package com.impact.realisticvitality.link;

/** The loader module's links to Thirst Was Taken 2 and Thin Air, set once during mod construction. */
public final class VitalityLinks {
    private static volatile ThirstLink thirst;
    private static volatile AirLink air;

    private VitalityLinks() {
    }

    public static void set(ThirstLink thirstLink, AirLink airLink) {
        thirst = thirstLink;
        air = airLink;
    }

    public static ThirstLink thirst() {
        if (thirst == null) {
            throw new IllegalStateException("Vitality's Thirst Was Taken 2 link is used before the loader module set it.");
        }
        return thirst;
    }

    public static AirLink air() {
        if (air == null) {
            throw new IllegalStateException("Vitality's Thin Air link is used before the loader module set it.");
        }
        return air;
    }
}
