package com.impact.lib.temperature;

import com.impact.lib.config.LibServerConfig;
import com.impact.lib.heat.HeatSources;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Where items and containers get their temperature from: the air at a spot (Lib's own model unless a mod registered a
 * better {@link AmbientProvider}), and water, which pulls an item in it toward the water's own temperature.
 */
public final class Surroundings {
    private static final int HEAT_RADIUS = 3;
    private static final double SNOWY_WATER_FAHRENHEIT = 35.0;
    private static volatile AmbientProvider provider = Surroundings::libAmbient;

    private Surroundings() {
    }

    /** Replaces Lib's simple air model. Vitality calls this during its mod construction. */
    public static void useAmbientProvider(AmbientProvider ambientProvider) {
        provider = ambientProvider;
    }

    /** The air temperature at a spot. */
    public static double airAt(Level level, BlockPos position) {
        return provider.fahrenheitAt(level, position);
    }

    /** The temperature of water at a spot: colder where it's cold enough to snow. */
    public static double waterAt(Level level, BlockPos position) {
        boolean isSnowy = level.getBiome(position).value().coldEnoughToSnow(position);
        return isSnowy ? SNOWY_WATER_FAHRENHEIT : LibServerConfig.get().temperature.waterTemperature.get();
    }

    /** Lib's own model: the biome, colder up high, warmer next to lit heat sources and colder next to cold blocks. */
    public static double libAmbient(Level level, BlockPos position) {
        LibServerConfig.TemperatureSettings settings = LibServerConfig.get().temperature;
        double biome = settings.biomeBase.get() + settings.biomeScale.get() * level.getBiome(position).value().getBaseTemperature();
        int blocksAbove = Math.max(0, position.getY() - settings.coolingAboveY.get());
        return biome - blocksAbove / settings.blocksPerDegreeAbove.get() + nearbyBlocks(level, position, settings);
    }

    private static double nearbyBlocks(Level level, BlockPos center, LibServerConfig.TemperatureSettings settings) {
        double warmest = 0.0;
        double coldest = 0.0;
        for (BlockPos position : BlockPos.betweenClosed(center.offset(-HEAT_RADIUS, -HEAT_RADIUS, -HEAT_RADIUS), center.offset(HEAT_RADIUS, HEAT_RADIUS, HEAT_RADIUS))) {
            double closeness = closeness(center, position);
            if (closeness <= 0.0) {
                continue;
            }
            if (HeatSources.isHeated(level, position)) {
                warmest = Math.max(warmest, settings.heatSourceWarmth.get() * closeness);
            } else if (HeatSources.isCold(level, position)) {
                coldest = Math.max(coldest, settings.coldSourceChill.get() * closeness);
            }
        }
        return warmest - coldest;
    }

    // Right next to the spot a block counts fully, fading to nothing past the radius.
    private static double closeness(BlockPos center, BlockPos position) {
        double distance = Math.sqrt(center.distSqr(position));
        return Math.max(0.0, Math.min(1.0, 1.0 - (distance - 1.0) / HEAT_RADIUS));
    }
}
