package com.impact.realisticvitality.player;

import com.impact.realisticvitality.air.AirQuality;
import net.minecraft.nbt.CompoundTag;

/**
 * Breathing outside water: the ticks until the next bubble is lost to bad air, the damage timer once bubbles run out,
 * and (not saved, read again within a second) the air quality around the player and whether bubbles are draining.
 */
public final class AirState {
    private static final String DRAIN_TICKS_KEY = "DrainTicks";
    private static final String DAMAGE_TICKS_KEY = "DamageTicks";

    // Ticks of breathing toward the next bubble lost: harder work counts more per tick, standing still less.
    private double drainProgress;
    // Not saved: air owed underwater at slow breathing rates, below one point.
    private double underwaterBreath;
    private int damageTicks;
    private AirQuality quality = AirQuality.GOOD;
    private boolean isDraining;

    public double drainProgress() {
        return drainProgress;
    }

    public void setDrainProgress(double progress) {
        drainProgress = progress;
    }

    public double underwaterBreath() {
        return underwaterBreath;
    }

    public void setUnderwaterBreath(double breath) {
        underwaterBreath = breath;
    }

    public int damageTicks() {
        return damageTicks;
    }

    public void setDamageTicks(int ticks) {
        damageTicks = ticks;
    }

    public AirQuality quality() {
        return quality;
    }

    public void setQuality(AirQuality newQuality) {
        quality = newQuality;
    }

    public boolean isDraining() {
        return isDraining;
    }

    public void setDraining(boolean draining) {
        isDraining = draining;
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble(DRAIN_TICKS_KEY, drainProgress);
        tag.putInt(DAMAGE_TICKS_KEY, damageTicks);
        return tag;
    }

    void load(CompoundTag tag) {
        drainProgress = tag.getDouble(DRAIN_TICKS_KEY);
        damageTicks = tag.getInt(DAMAGE_TICKS_KEY);
    }
}
