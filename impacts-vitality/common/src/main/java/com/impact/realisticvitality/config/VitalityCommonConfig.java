package com.impact.realisticvitality.config;

import com.impact.lib.config.ConfigFile;
import com.impact.lib.config.ConfigSpecBuilder;
import com.impact.lib.config.ConfigType;
import com.impact.lib.config.ConfigValue;
import com.impact.lib.config.DebugConfigSection;
import com.impact.lib.config.ImpactsConfig;
import com.impact.realisticvitality.VitalityMod;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Vitality's COMMON file: {@code config/impactslib/impactsvitality-common.toml}. A switch for each gear item (it turns
 * off the item's recipe) and debug settings. Recipe conditions read these, and they load before a world's server config.
 */
public final class VitalityCommonConfig {
    private static volatile VitalityCommonConfig registered;

    public final Map<VitalityGear, ConfigValue<Boolean>> gear;
    public final DebugConfigSection debug;
    public final ConfigFile file;

    private VitalityCommonConfig(ConfigSpecBuilder builder) {
        builder.pushSection("gear", "Each piece of gear can be switched off, along with its recipe (applies on /reload).");
        gear = defineGear(builder);
        builder.popSection();
        debug = DebugConfigSection.define(builder);
        file = builder.register();
    }

    public static VitalityCommonConfig register() {
        registered = new VitalityCommonConfig(ImpactsConfig.builder(VitalityMod.MOD_ID, ConfigType.COMMON));
        return registered;
    }

    public static VitalityCommonConfig get() {
        if (registered == null) {
            throw new IllegalStateException("Vitality's common config is read before it was registered.");
        }
        return registered;
    }

    public boolean isOn(VitalityGear gearItem) {
        return gear.get(gearItem).get();
    }

    private static Map<VitalityGear, ConfigValue<Boolean>> defineGear(ConfigSpecBuilder builder) {
        Map<VitalityGear, ConfigValue<Boolean>> switches = new EnumMap<>(VitalityGear.class);
        for (VitalityGear gearItem : VitalityGear.values()) {
            switches.put(gearItem, builder.defineBoolean(gearItem.configKey, true, "Whether this gear can be made."));
        }
        return Collections.unmodifiableMap(switches);
    }
}
