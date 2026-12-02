package com.impact.realisticvitality.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticvitality.VitalityMod;

/** Vitality's CLIENT file: the HUD. */
public final class VitalityClientConfig {
    private static volatile VitalityClientConfig registered;

    public final DisplaySettings display;
    public final ConfigFile file;

    private VitalityClientConfig(ConfigSpecBuilder builder) {
        builder.pushSection("display", "How Vitality's HUD looks.");
        display = new DisplaySettings(builder);
        builder.popSection();
        file = builder.register();
    }

    public static VitalityClientConfig register() {
        registered = new VitalityClientConfig(ImpactsConfig.builder(VitalityMod.MOD_ID, ConfigType.CLIENT));
        return registered;
    }

    public static VitalityClientConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Vitality's client config is read before it was registered.");
        }
        return registered;
    }

    public static final class DisplaySettings {
        public final ConfigValue<Boolean> isPressureGaugeShown;

        private DisplaySettings(ConfigSpecBuilder builder) {
            isPressureGaugeShown = builder.defineBoolean("pressureGauge", true,
                    "Show a carried Pressure Gauge's dial (the fullest tank's PSI) beside the hotbar.");
        }
    }
}
