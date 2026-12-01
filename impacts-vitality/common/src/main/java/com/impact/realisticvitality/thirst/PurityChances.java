package com.impact.realisticvitality.thirst;

import java.util.List;

/** Reads purity=number lists from the config ({@code purity.parchedChanceFactors}, {@code purity.vomitChances}). */
public final class PurityChances {
    private static final String SEPARATOR = "=";

    private PurityChances() {
    }

    /** The number listed for the purity, or 0 when it isn't listed. */
    public static double of(List<String> entries, WaterPurity purity) {
        for (String entry : entries) {
            String[] parts = entry.split(SEPARATOR, 2);
            if (parts.length == 2 && parts[0].trim().equals(purity.serializedName)) {
                try {
                    return Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException notANumber) {
                    return 0.0;
                }
            }
        }
        return 0.0;
    }
}
