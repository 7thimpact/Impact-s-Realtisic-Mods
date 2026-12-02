package com.impact.realisticvitality.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/** The names the {@code impactsvitality:feature_enabled} recipe condition accepts: each gear item by its registry path. */
public final class VitalityFeatures {
    private static final Map<String, BooleanSupplier> SWITCHES_BY_NAME = buildSwitches();

    private VitalityFeatures() {
    }

    public static Optional<BooleanSupplier> byConditionName(String conditionName) {
        return Optional.ofNullable(SWITCHES_BY_NAME.get(conditionName));
    }

    public static Iterable<String> conditionNames() {
        return SWITCHES_BY_NAME.keySet();
    }

    private static Map<String, BooleanSupplier> buildSwitches() {
        Map<String, BooleanSupplier> switches = new LinkedHashMap<>();
        for (VitalityGear gearItem : VitalityGear.values()) {
            switches.put(gearItem.itemPath, () -> VitalityCommonConfig.get().isOn(gearItem));
        }
        return Collections.unmodifiableMap(switches);
    }
}
