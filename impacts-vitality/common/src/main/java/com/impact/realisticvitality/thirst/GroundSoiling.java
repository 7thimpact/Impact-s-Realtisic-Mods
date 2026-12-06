package com.impact.realisticvitality.thirst;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.registry.VitalityTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Water lying on dirt, sand, gravel and the like ({@code #impactsvitality:dirties_water}, below it or on its four sides)
 * picks it up: one grade worse from {@code purity.dirtyFrom} such blocks, two from {@code purity.filthyFrom}. Applied to
 * Thirst Was Taken 2's own grading of water in the world, so bottles, buckets, its bowls, waterskins and flasks, drinking by
 * hand, its sickness and Vitality's containers all get the same grade.
 */
public final class GroundSoiling {
    private static final int MIN_PURITY = 0;
    private static final int GRADES_LOST_WHERE_DIRTY = 1;
    private static final int GRADES_LOST_WHERE_FILTHY = 2;
    private static final List<Direction> TOUCHED_SIDES = List.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private GroundSoiling() {
    }

    /** How many grades the ground around water at the position takes off it: 0, 1 or 2. */
    public static int gradesLost(Level level, BlockPos position) {
        long soilingNeighbors = TOUCHED_SIDES.stream().filter(side -> level.getBlockState(position.relative(side)).is(VitalityTags.DIRTIES_WATER)).count();
        VitalityServerConfig.PuritySettings settings = VitalityServerConfig.get().purity;
        if (soilingNeighbors >= settings.filthyFrom.get()) {
            return GRADES_LOST_WHERE_FILTHY;
        }
        return soilingNeighbors >= settings.dirtyFrom.get() ? GRADES_LOST_WHERE_DIRTY : 0;
    }

    /**
     * Thirst Was Taken 2's purity (0 dirty to 3 pure) for the water at the position, after the ground soils it. Only water
     * in the world is soiled, not a cauldron's, and only on the server, which decides what a container holds.
     */
    public static int soiledPurity(Level level, BlockPos position, int purity) {
        if (level.isClientSide || !level.getFluidState(position).is(FluidTags.WATER)) {
            return purity;
        }
        int gradesLost = gradesLost(level, position);
        if (gradesLost == 0) {
            return purity;
        }
        int soiled = Math.max(MIN_PURITY, purity - gradesLost);
        LOG.debug(VitalityLogCategories.PURITY, "water soiled by ground", "pos", position.toShortString(), "from", purity, "to", soiled);
        return soiled;
    }
}
