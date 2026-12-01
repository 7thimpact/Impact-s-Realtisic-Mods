package com.impact.realisticvitality.air;

import com.impact.realisticvitality.config.VitalityServerConfig;
import net.minecraft.world.entity.player.Player;

/**
 * How hard a player is breathing, like hunger's exhaustion: slowly standing still, at the base rate walking, twice as
 * fast sprinting or swimming ({@code breathing.idleBreathing}, {@code walkingBreathing}, {@code hardBreathing}). Air
 * Tanks empty at this rate.
 */
public final class Breathing {
    private static final double MOVING_SQUARED = 0.0001;

    private Breathing() {
    }

    public static double rate(Player player) {
        VitalityServerConfig.BreathingSettings settings = VitalityServerConfig.get().breathing;
        if (player.isSprinting() || player.isSwimming()) {
            return settings.hardBreathing.get();
        }
        boolean isMoving = player.getDeltaMovement().horizontalDistanceSqr() > MOVING_SQUARED || player.walkDist != player.walkDistO;
        return isMoving ? settings.walkingBreathing.get() : settings.idleBreathing.get();
    }
}
