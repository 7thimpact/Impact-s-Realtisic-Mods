package com.impact.realisticvitality.thirst;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Thirst Was Taken 2's dirty water taken where soot runs in ({@code purity.filthyFrom} blocks of
 * {@code #impactsvitality:dirties_water} around it) is Filthy. Thirst Was Taken 2 samples the water a bottle or bucket
 * is filled from, then stamps the filled item; Vitality looks at the same block and marks the item after it.
 */
public final class FilthyWater {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    private static final ThreadLocal<Boolean> IS_SOURCE_FILTHY = new ThreadLocal<>();

    private FilthyWater() {
    }

    /** Thirst Was Taken 2 sampled the water at this hit. */
    public static void rememberSource(Level level, BlockHitResult hit) {
        boolean isWater = hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
        if (level.isClientSide || !isWater) {
            return;
        }
        IS_SOURCE_FILTHY.set(WaterSources.byGround(level, hit.getBlockPos()) == WaterPurity.FILTHY);
    }

    /** Thirst Was Taken 2 stamped the filled item: Dirty water from a filthy source becomes Filthy. */
    public static void markIfFilthy(ItemStack filled) {
        Boolean isFilthy = IS_SOURCE_FILTHY.get();
        IS_SOURCE_FILTHY.remove();
        if (isFilthy == null || !isFilthy || WaterGrades.of(filled).filter(grade -> grade == WaterPurity.DIRTY).isEmpty()) {
            return;
        }
        WaterGrades.setMark(filled, WaterPurity.FILTHY);
        LOG.debug(VitalityLogCategories.PURITY, "water marked filthy", "item", ResourceIds.itemId(filled.getItem()));
    }

    /** Thirst Was Taken 2 dropped its sample without filling anything. */
    public static void forget() {
        IS_SOURCE_FILTHY.remove();
    }
}
