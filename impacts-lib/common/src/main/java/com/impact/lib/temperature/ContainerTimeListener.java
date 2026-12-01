package com.impact.lib.temperature;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;

/**
 * Told how much time passed for a container's contents since they were last looked at, so a mod can catch them up
 * (Food spoils food and melts ice cubes). Containers don't tick while nobody looks; this runs when one is opened or closed.
 */
@FunctionalInterface
public interface ContainerTimeListener {
    void onTimePassed(ServerLevel level, BlockPos position, Container container, long elapsedTicks, double containerFahrenheit, double airFahrenheit);
}
