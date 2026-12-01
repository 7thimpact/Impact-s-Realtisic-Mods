package com.impact.realisticvitality.config;

import java.util.Locale;

/** Every piece of water and breathing gear, each with its own switch in the common file (it turns off its recipe). */
public enum VitalityGear {
    WOODEN_CUP("woodenCup"),
    TIDEBOUND_CANTEEN("tideboundCanteen"),
    HYDRATION_PACK("hydrationPack"),
    RAIN_BARREL("rainBarrel"),
    CLOTH_MASK("clothMask"),
    HAND_AIR_PUMP("handAirPump"),
    BOTTLED_AIR("bottledAir"),
    AIR_TANK("airTank"),
    REBREATHER("rebreather"),
    NETHERITE_REBREATHER("netheriteRebreather"),
    SHULKER_AIR_TANK("shulkerAirTank"),
    AIR_COMPRESSOR("airCompressor"),
    PRESSURE_GAUGE("pressureGauge"),
    STRAW_HAT("strawHat");

    /** The config key under {@code gear}. */
    public final String configKey;
    /** The item's registry path, which is also the name the {@code impactsvitality:feature_enabled} condition uses. */
    public final String itemPath;

    VitalityGear(String configKey) {
        this.configKey = configKey;
        this.itemPath = name().toLowerCase(Locale.ROOT);
    }
}
