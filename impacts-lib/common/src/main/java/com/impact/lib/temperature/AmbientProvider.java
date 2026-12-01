package com.impact.lib.temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The air temperature at a spot, in °F, as items and containers there feel it. Lib has a simple one (biome, height and
 * nearby heat and cold blocks); Vitality registers its full model, so everything follows the same weather.
 */
@FunctionalInterface
public interface AmbientProvider {
    double fahrenheitAt(Level level, BlockPos position);
}
