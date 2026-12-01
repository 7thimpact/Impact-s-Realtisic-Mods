package com.impact.realisticvitality.player;

import com.impact.realisticvitality.advancement.VitalityAchievements;
import com.impact.realisticvitality.air.TankAir;
import net.minecraft.server.level.ServerPlayer;

/** What Vitality does for a player each server tick: once a second, worn-gear achievements and resting tanks. Exempt players (creative, spectators) are skipped. */
public final class VitalityPlayerTicks {
    private static final int TICKS_PER_SECOND = 20;

    private VitalityPlayerTicks() {
    }

    public static void tick(ServerPlayer player) {
        boolean isSecond = player.level().getGameTime() % TICKS_PER_SECOND == 0;
        if (!isSecond || VitalityExemptions.isExempt(player)) {
            return;
        }
        VitalityAchievements.onSecond(player);
        if (!TankAir.isBreathingFromTank(player)) {
            TankAir.restSecond(player);
        }
    }
}
