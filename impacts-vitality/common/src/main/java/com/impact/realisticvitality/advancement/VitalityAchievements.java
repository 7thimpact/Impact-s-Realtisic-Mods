package com.impact.realisticvitality.advancement;

import com.impact.lib.counter.ImpactsCounters;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.player.Headwear;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;

import java.util.Map;

/** Achievement checks that aren't a single event: once a second, and after each drink. */
public final class VitalityAchievements {
    private static final long DAY_TICKS = 24000L;
    private static final long NOON_TICKS = 6000L;
    /** "Noon" is the hour around midday. */
    private static final long NOON_HALF_WIDTH = 500L;
    /** Deserts, badlands and savannas are this hot or hotter in vanilla's biome temperatures. */
    private static final float DESERT_HEAT = 2.0F;

    private VitalityAchievements() {
    }

    /** Once a second: worn gear. */
    public static void onSecond(ServerPlayer player) {
        if (isWearingStrawHatInDesertNoon(player)) {
            gearUsed(player, "straw_hat_in_desert_noon");
        }
    }

    /** After every drink of water: the drink counter behind "Well Watered". */
    public static void onDrink(ServerPlayer player) {
        int drinks = ImpactsCounters.add(player, VitalityTriggers.DRINKS_COUNTER, null, 1);
        if (drinks >= VitalityServerConfig.get().counters.wellWateredDrinks.get()) {
            VitalityTriggers.WELL_WATERED.trigger(player);
        }
    }

    public static void gearUsed(ServerPlayer player, String gear) {
        VitalityTriggers.GEAR_USED.trigger(player, Map.of("gear", gear));
    }

    private static boolean isWearingStrawHatInDesertNoon(ServerPlayer player) {
        if (Headwear.find(player, stack -> stack.is(VitalityItems.strawHat())).isEmpty()) {
            return false;
        }
        long timeOfDay = player.level().getDayTime() % DAY_TICKS;
        boolean isNoon = Math.abs(timeOfDay - NOON_TICKS) <= NOON_HALF_WIDTH;
        Biome biome = player.level().getBiome(player.blockPosition()).value();
        boolean isDesert = biome.getBaseTemperature() >= DESERT_HEAT && !biome.hasPrecipitation();
        return isNoon && isDesert && player.level().canSeeSky(player.blockPosition().above());
    }
}
