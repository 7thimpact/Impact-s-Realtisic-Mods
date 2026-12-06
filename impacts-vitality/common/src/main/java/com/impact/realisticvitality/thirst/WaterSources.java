package com.impact.realisticvitality.thirst;

import com.impact.lib.ImpactsLib;
import com.impact.realisticvitality.config.TaggedEntries;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.OptionalInt;

/**
 * What water is where it's taken. Thirst Was Taken 2 grades it: by biome, height, the sky above, mud and farms nearby,
 * and the ground under it ({@link GroundSoiling}); a cauldron holds the grade it was filled with. Where the thirst mod
 * grades no water in the world (Thirst Was Taken 1), Vitality grades it itself. Water boiling where it lies (says Lib)
 * is Clean.
 */
public final class WaterSources {
    private WaterSources() {
    }

    /** The water in the world or in a cauldron at the position. */
    public static WaterPurity purityAt(Level level, BlockPos position) {
        WaterPurity found = foundAt(level, position);
        return ImpactsLib.isBoiling(level, position) ? found.boiled() : found;
    }

    /** Water in another mod's vessel (Food's campfire bucket, through Lib): Unclean, or Clean while it boils. */
    public static WaterPurity vesselPurity(Level level, BlockPos position) {
        return ImpactsLib.isBoiling(level, position) ? WaterPurity.CLEAN : WaterPurity.UNCLEAN;
    }

    /**
     * Vitality's own grading, for a thirst mod that grades no water in the world: a cauldron's water is Unclean, water in
     * salt-water biomes is salty, and other water is Unclean, made worse by the ground under it.
     */
    public static WaterPurity ownGrading(Level level, BlockPos position) {
        if (!level.getFluidState(position).is(FluidTags.WATER)) {
            return WaterPurity.UNCLEAN;
        }
        if (isSalty(level.getBiome(position))) {
            return WaterPurity.SALT;
        }
        return WaterPurity.UNCLEAN.lowered(GroundSoiling.gradesLost(level, position));
    }

    public static boolean isSalty(Holder<Biome> biome) {
        return TaggedEntries.contains(VitalityServerConfig.get().purity.saltWaterBiomes.get(), biome::is,
                tagId -> biome.is(TagKey.create(Registries.BIOME, tagId)));
    }

    private static WaterPurity foundAt(Level level, BlockPos position) {
        OptionalInt sampled = VitalityLinks.thirst().sampleAt(level, position);
        return sampled.isPresent() ? WaterGrades.fromSample(sampled.getAsInt()) : ownGrading(level, position);
    }
}
