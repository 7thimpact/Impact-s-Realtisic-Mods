package com.impact.realisticvitality.thirst;

import com.impact.lib.ImpactsLib;
import com.impact.realisticvitality.config.TaggedEntries;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.registry.VitalityTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

/**
 * What water is where it's taken: Clean where it boils (says Lib), salty in ocean and beach biomes, and otherwise
 * Unclean, or Dirty and Filthy where it touches dirt, sand, gravel and the like ({@code #impactsvitality:dirties_water})
 * below or on its sides: soot that only a Water Filter takes out.
 */
public final class WaterSources {
    private static final List<Direction> TOUCHED_SIDES = List.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);

    private WaterSources() {
    }

    public static WaterPurity purityAt(Level level, BlockPos position) {
        if (ImpactsLib.isBoiling(level, position)) {
            return WaterPurity.CLEAN;
        }
        if (isSalty(level.getBiome(position))) {
            return WaterPurity.SALT;
        }
        return byGround(level, position);
    }

    /** Water in a cauldron is never salty or sooty: Unclean, or Clean while it boils. */
    public static WaterPurity cauldronPurity(Level level, BlockPos position) {
        return ImpactsLib.isBoiling(level, position) ? WaterPurity.CLEAN : WaterPurity.UNCLEAN;
    }

    /** Unclean, Dirty or Filthy, by how many sooty blocks the water touches below and on its sides. */
    public static WaterPurity byGround(Level level, BlockPos position) {
        long sootyNeighbors = TOUCHED_SIDES.stream().filter(side -> level.getBlockState(position.relative(side)).is(VitalityTags.DIRTIES_WATER)).count();
        VitalityServerConfig.PuritySettings settings = VitalityServerConfig.get().purity;
        if (sootyNeighbors >= settings.filthyFrom.get()) {
            return WaterPurity.FILTHY;
        }
        return sootyNeighbors >= settings.dirtyFrom.get() ? WaterPurity.DIRTY : WaterPurity.UNCLEAN;
    }

    public static boolean isSalty(Holder<Biome> biome) {
        return TaggedEntries.contains(VitalityServerConfig.get().purity.saltWaterBiomes.get(), biome::is,
                tagId -> biome.is(TagKey.create(Registries.BIOME, tagId)));
    }
}
