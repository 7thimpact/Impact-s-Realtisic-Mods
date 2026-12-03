package com.impact.realisticinventory.encumbrance;

import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * How encumbered a player is: none up to their weight limit (more with Strength), then encumbered, over-encumbered and
 * deathly-encumbered as the carried weight passes each state's share of it ({@code encumbrance.<state>.at}). Creative
 * and spectator players, and everyone while {@code encumbrance.enabled} is off, are never encumbered.
 */
public final class Encumbrance {
    private static final EncumbranceState[] HEAVIEST_FIRST = {
            EncumbranceState.DEATHLY_ENCUMBERED, EncumbranceState.OVER_ENCUMBERED, EncumbranceState.ENCUMBERED};

    private Encumbrance() {
    }

    /** The weight this player carries without being encumbered. */
    public static double capacity(Player player) {
        InventoryServerConfig.EncumbranceSettings settings = InventoryServerConfig.get().encumbrance;
        MobEffectInstance strength = player.getEffect(MobEffects.DAMAGE_BOOST);
        int strengthLevels = strength == null ? 0 : strength.getAmplifier() + 1;
        return settings.capacity.get() + strengthLevels * settings.strengthBonus.get();
    }

    /** The state for a carried weight and capacity. */
    public static EncumbranceState stateFor(double carried, double capacity) {
        for (EncumbranceState state : HEAVIEST_FIRST) {
            boolean isPastThreshold = state.settings().map(settings -> carried > capacity * settings.at.get()).orElse(false);
            if (isPastThreshold) {
                return state;
            }
        }
        return EncumbranceState.NONE;
    }

    /** This player's state right now: what slows and hurts them. */
    public static EncumbranceState state(Player player) {
        if (!isTracked(player)) {
            return EncumbranceState.NONE;
        }
        return potentialState(player);
    }

    /** The state this player's load would give, even in creative mode: for showing it, never for its effects. */
    public static EncumbranceState potentialState(Player player) {
        if (!InventoryServerConfig.get().encumbrance.isEnabled.get()) {
            return EncumbranceState.NONE;
        }
        return stateFor(CarriedWeight.of(player), capacity(player));
    }

    /** The settings of this player's state right now, or nothing when they aren't encumbered. */
    public static Optional<InventoryServerConfig.EncumbranceSettings.StateSettings> settingsOf(Player player) {
        return state(player).settings();
    }

    /** Nobody sleeps while encumbered: the load has to come off first. */
    public static boolean isTooHeavyToSleep(Player player) {
        return state(player) != EncumbranceState.NONE;
    }

    /** Whether weight matters for this player: encumbrance is on and they're in survival or adventure. */
    public static boolean isTracked(Player player) {
        return InventoryServerConfig.get().encumbrance.isEnabled.get() && !player.isCreative() && !player.isSpectator();
    }
}
