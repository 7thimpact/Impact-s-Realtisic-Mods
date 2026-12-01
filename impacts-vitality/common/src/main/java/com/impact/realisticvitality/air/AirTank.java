package com.impact.realisticvitality.air;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.config.VitalityServerConfig;
import net.minecraft.world.item.ItemStack;

/**
 * The two air tanks, carried anywhere (or worn in the back slot) with a Respirator or Rebreather on: they supply air in
 * thin air and underwater. A tank holds air as pressure in PSI against its rating ({@code breathing.airTankRatingPsi}):
 * at its rating it lasts {@code airTankTicks} at a walking pace. A compressor can pump it past its rating (up to
 * {@code tankMaximumOverfill}), and a tank over its rating can burst while pumped or breathed from.
 */
public enum AirTank {
    AIR_TANK(VitalityGear.AIR_TANK),
    SHULKER_AIR_TANK(VitalityGear.SHULKER_AIR_TANK);

    /** PSI in the tank. */
    public static final String PRESSURE_KEY = VitalityMod.MOD_ID + ":psi";
    /** Tanks used to store ticks of air; read once and turned into PSI. */
    private static final String OLD_AIR_TICKS_KEY = VitalityMod.MOD_ID + ":air";

    public final VitalityGear gear;
    public final String itemPath;

    AirTank(VitalityGear gear) {
        this.gear = gear;
        this.itemPath = gear.itemPath;
    }

    /** The rated pressure, in PSI. */
    public int rating() {
        VitalityServerConfig.BreathingSettings settings = VitalityServerConfig.get().breathing;
        return this == AIR_TANK ? settings.airTankRatingPsi.get() : settings.shulkerAirTankRatingPsi.get();
    }

    /** The most a compressor can pump into it. */
    public int maximumPressure() {
        return (int) Math.round(rating() * VitalityServerConfig.get().breathing.tankMaximumOverfill.get());
    }

    /** Ticks of air a tank at its rating supplies at a walking pace. */
    public int ratedTicks() {
        VitalityServerConfig.BreathingSettings settings = VitalityServerConfig.get().breathing;
        return this == AIR_TANK ? settings.airTankTicks.get() : settings.shulkerAirTankTicks.get();
    }

    /** PSI a second of walking-pace breathing uses. */
    public double psiPerSecond() {
        return rating() * 20.0 / ratedTicks();
    }

    /** A tank with no NBT yet is full to its rating: tanks come out of the crafting grid ready to use. */
    public int pressure(ItemStack tank) {
        if (tank.hasTag() && tank.getTag().contains(PRESSURE_KEY)) {
            return tank.getTag().getInt(PRESSURE_KEY);
        }
        if (tank.hasTag() && tank.getTag().contains(OLD_AIR_TICKS_KEY)) {
            return (int) Math.round(tank.getTag().getInt(OLD_AIR_TICKS_KEY) * (double) rating() / ratedTicks());
        }
        return rating();
    }

    public void setPressure(ItemStack tank, int psi) {
        tank.getOrCreateTag().putInt(PRESSURE_KEY, Math.max(0, Math.min(maximumPressure(), psi)));
        tank.removeTagKey(OLD_AIR_TICKS_KEY);
    }

    public boolean isOverRated(ItemStack tank) {
        return pressure(tank) > rating();
    }
}
