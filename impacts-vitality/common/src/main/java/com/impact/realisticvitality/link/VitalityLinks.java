package com.impact.realisticvitality.link;

/** The loader module's links to thirst, Thin Air and Cold Sweat, set once during mod construction. */
public final class VitalityLinks {
    private static volatile ThirstLink thirst;
    private static volatile AirLink air;
    private static volatile TemperatureLink temperature;

    private VitalityLinks() {
    }

    public static void set(ThirstLink thirstLink, AirLink airLink, TemperatureLink temperatureLink) {
        thirst = thirstLink;
        air = airLink;
        temperature = temperatureLink;
    }

    public static ThirstLink thirst() {
        if (thirst == null) {
            throw new IllegalStateException("Vitality's thirst link is used before the loader module set it.");
        }
        return thirst;
    }

    public static AirLink air() {
        if (air == null) {
            throw new IllegalStateException("Vitality's Thin Air link is used before the loader module set it.");
        }
        return air;
    }

    public static TemperatureLink temperature() {
        if (temperature == null) {
            throw new IllegalStateException("Vitality's Cold Sweat link is used before the loader module set it.");
        }
        return temperature;
    }
}
