package com.impact.realisticvitality.air;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Tanks over their rating are a risk: each second one is pumped or breathed from, it may burst
 * ({@code breathing.tankBurstChancePerSecond}). A burst empties the tank (it isn't destroyed), hurts and knocks back
 * whoever wears it, with a bang.
 */
public final class TankBursts {
    private static final double KNOCKBACK = 0.6;
    private static final int PARTICLES = 20;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private TankBursts() {
    }

    public static boolean roll(ServerPlayer player) {
        return player.getRandom().nextDouble() < VitalityServerConfig.get().breathing.tankBurstChancePerSecond.get();
    }

    /** The tank on a player bursts: empty, and the player hurt and pushed. */
    public static void burst(ServerPlayer player, AirTank kind, ItemStack tank, String how) {
        kind.setPressure(tank, 0);
        player.hurt(player.damageSources().generic(), VitalityServerConfig.get().breathing.tankBurstDamage.get().floatValue());
        Vec3 push = player.getLookAngle().scale(-KNOCKBACK);
        player.push(push.x, KNOCKBACK / 2, push.z);
        player.hurtMarked = true;
        effects(player.serverLevel(), player.blockPosition());
        LOG.debug(VitalityLogCategories.AIR, "tank burst", "player", player.getScoreboardName(), "tank", kind.itemPath, "how", how);
    }

    /** A tank bursts in a block (a compressor): empty, with a bang. */
    public static void burstInBlock(ServerLevel level, BlockPos position, AirTank kind, ItemStack tank) {
        kind.setPressure(tank, 0);
        effects(level, position);
        LOG.debug(VitalityLogCategories.AIR, "tank burst", "tank", kind.itemPath, "how", "pumped over its rating", "pos", position.toShortString());
    }

    private static void effects(ServerLevel level, BlockPos position) {
        level.playSound(null, position, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6F, 1.6F);
        level.sendParticles(ParticleTypes.CLOUD, position.getX() + 0.5, position.getY() + 1.0, position.getZ() + 0.5, PARTICLES, 0.3, 0.3, 0.3, 0.1);
    }
}
