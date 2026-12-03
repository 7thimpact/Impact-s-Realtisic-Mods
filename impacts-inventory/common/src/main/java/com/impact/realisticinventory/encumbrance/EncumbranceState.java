package com.impact.realisticinventory.encumbrance;

import com.impact.lib.hold.HoldMotion;
import com.impact.realisticinventory.config.InventoryServerConfig;

import java.util.Locale;
import java.util.Optional;

/** How encumbered a player is, from none to deathly. Each state past none has its own settings and its own lean. */
public enum EncumbranceState {
    NONE(Optional.empty(), 0x00000000),
    ENCUMBERED(Optional.of(HoldMotion.STRAIN), 0xFFE0C040),
    OVER_ENCUMBERED(Optional.of(HoldMotion.HEAVY_STRAIN), 0xFFE07020),
    DEATHLY_ENCUMBERED(Optional.of(HoldMotion.BUCKLE), 0xFF901010);

    /** The lean Lib shows on the player in this state. */
    public final Optional<HoldMotion> motion;
    /** The icon's color (ARGB). */
    public final int iconColor;

    EncumbranceState(Optional<HoldMotion> motion, int iconColor) {
        this.motion = motion;
        this.iconColor = iconColor;
    }

    /** This state's settings, or nothing for {@link #NONE}. */
    public Optional<InventoryServerConfig.EncumbranceSettings.StateSettings> settings() {
        InventoryServerConfig.EncumbranceSettings encumbrance = InventoryServerConfig.get().encumbrance;
        return switch (this) {
            case NONE -> Optional.empty();
            case ENCUMBERED -> Optional.of(encumbrance.encumbered);
            case OVER_ENCUMBERED -> Optional.of(encumbrance.overEncumbered);
            case DEATHLY_ENCUMBERED -> Optional.of(encumbrance.deathlyEncumbered);
        };
    }

    public boolean isAtLeast(EncumbranceState other) {
        return compareTo(other) >= 0;
    }

    /** The name in logs, triggers and translation keys ({@code over_encumbered}). */
    public String serializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
