package com.impact.realisticvitality.air;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.advancement.VitalityTriggers;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityNeed;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.player.AirState;
import com.impact.realisticvitality.player.VitalityState;
import com.impact.realisticvitality.registry.VitalityDamageTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.OptionalInt;

/**
 * Air's per-tick work for a player: the air quality once a second, a bubble lost every so often in bad air (vanilla's
 * refill is held back meanwhile; harder work loses it faster, see {@link Breathing}), and drowning-like damage once the
 * bubbles run out. Underwater, vanilla's drowning applies at the same breathing rate, and an Air Tank with a Respirator
 * or Rebreather keeps the bubbles full while it has air.
 */
public final class AirTicks {
    /** A full bubble row is 300 air; each of its 10 bubbles is 30. */
    public static final int AIR_PER_BUBBLE = 30;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    private static final int TICKS_PER_READING = 20;

    private AirTicks() {
    }

    public static boolean isOn() {
        return VitalityCommonConfig.get().isOn(VitalityNeed.AIR);
    }

    public static void tick(ServerPlayer player) {
        if (!isOn()) {
            return;
        }
        AirState air = VitalityState.of(player).air;
        if (player.isUnderWater() && BreathingGear.hasTankAir(player)) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        if ((player.tickCount + player.getId()) % TICKS_PER_READING == 0) {
            updateQuality(player, air, AirQualities.around(player.level(), player.getBoundingBox()));
            boolean isDrainingWithoutGear = !player.isUnderWater() && AirProtection.bubbleTicksWithoutGear(player, air.quality()).isPresent();
            BreathingGear.tickSecond(player, air.quality(), isDrainingWithoutGear);
        }
        OptionalInt bubbleTicks = player.isUnderWater() ? OptionalInt.empty() : AirProtection.bubbleTicks(player, air.quality());
        if (bubbleTicks.isEmpty()) {
            stopDraining(player, air);
            return;
        }
        drain(player, air, bubbleTicks.getAsInt());
        hurtWhenOut(player, air);
    }

    /**
     * Underwater, from vanilla's own air loss (1 a tick): how much this player actually loses, at their breathing rate.
     * Slow breathing owes fractions that add up over ticks. Called on both sides.
     */
    public static int underwaterAirLoss(Player player, int vanillaLoss) {
        if (!isOn() || vanillaLoss <= 0) {
            return vanillaLoss;
        }
        AirState air = VitalityState.of(player).air;
        double owed = air.underwaterBreath() + vanillaLoss * Breathing.rate(player);
        int lost = (int) Math.floor(owed);
        air.setUnderwaterBreath(owed - lost);
        return lost;
    }

    /** A jump or an attack: a burst of extra breathing ({@code air.jumpBreathTicks}, {@code attackBreathTicks}). */
    public static void onExertion(Player player, int extraTicks) {
        if (isOn() && extraTicks > 0) {
            AirState air = VitalityState.of(player).air;
            air.setDrainProgress(air.drainProgress() + extraTicks);
            air.setUnderwaterBreath(air.underwaterBreath() + extraTicks);
        }
    }

    /** Whether vanilla's air refill is held back: in bad air you're not protected from, out of water. Asked on both sides. */
    public static boolean holdsBackRefill(Player player, AirQuality quality) {
        return isOn() && !player.isUnderWater() && AirProtection.bubbleTicks(player, quality).isPresent();
    }

    public static void updateQuality(ServerPlayer player, AirState air, AirQuality quality) {
        if (quality == air.quality()) {
            return;
        }
        LOG.debug(VitalityLogCategories.AIR, "air quality", "player", player.getScoreboardName(), "from", air.quality().serializedName,
                "to", quality.serializedName, "y", player.getBlockY());
        air.setQuality(quality);
    }

    private static void drain(ServerPlayer player, AirState air, int bubbleTicks) {
        if (!air.isDraining()) {
            air.setDraining(true);
            LOG.debug(VitalityLogCategories.AIR, "bubble drain started", "player", player.getScoreboardName(), "quality", air.quality().serializedName,
                    "ticksPerBubble", bubbleTicks);
        }
        air.setDrainProgress(air.drainProgress() + Breathing.rate(player));
        if (air.drainProgress() < bubbleTicks) {
            return;
        }
        air.setDrainProgress(0.0);
        player.setAirSupply(Math.max(0, player.getAirSupply() - AIR_PER_BUBBLE));
        VitalityTriggers.AIR_LOST.trigger(player, Map.of(
                "cause", air.quality().isSmoke ? "fumes" : "thin",
                "without_gear", VitalityTriggers.fact(BreathingGear.hasNoAirSupport(player))));
    }

    private static void hurtWhenOut(ServerPlayer player, AirState air) {
        if (player.getAirSupply() > 0) {
            air.setDamageTicks(0);
            return;
        }
        VitalityServerConfig.AirSettings settings = VitalityServerConfig.get().air;
        air.setDamageTicks(air.damageTicks() + 1);
        if (air.damageTicks() < settings.damageIntervalTicks.get()) {
            return;
        }
        air.setDamageTicks(0);
        if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        player.hurt(VitalityDamageTypes.source(player, air.quality().damageType()), settings.damage.get().floatValue());
        LOG.debug(VitalityLogCategories.AIR, "air damage", "player", player.getScoreboardName(), "quality", air.quality().serializedName,
                "health", player.getHealth());
    }

    private static void stopDraining(ServerPlayer player, AirState air) {
        air.setDrainProgress(0.0);
        air.setDamageTicks(0);
        if (air.isDraining()) {
            air.setDraining(false);
            LOG.debug(VitalityLogCategories.AIR, "bubble drain stopped", "player", player.getScoreboardName(), "quality", air.quality().serializedName);
        }
    }
}
