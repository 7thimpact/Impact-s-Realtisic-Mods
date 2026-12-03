package com.impact.realisticvitality.thirst;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;

/**
 * Natural fresh water Thirst Was Taken 2 hands out (its Murky or Clean), taken where soot runs in ({@code #impactsvitality:dirties_water} around
 * it), is Dirty from {@code purity.dirtyFrom} blocks and Filthy from {@code purity.filthyFrom}. Thirst Was Taken 2
 * samples the water a bottle or bucket is filled from, then stamps the filled item; Vitality looks at the same block and
 * grades the item after it: Dirty is a mark on its Murky water, Filthy is its Dirty water.
 */
public final class SootyWater {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    private static final ThreadLocal<WaterPurity> SOURCE_GRADE = new ThreadLocal<>();

    private SootyWater() {
    }

    /** Thirst Was Taken 2 sampled the water at this hit. */
    public static void rememberSource(Level level, BlockHitResult hit) {
        boolean isWater = hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
        if (level.isClientSide || !isWater) {
            return;
        }
        SOURCE_GRADE.set(WaterSources.byGround(level, hit.getBlockPos()));
    }

    /** Thirst Was Taken 2 stamped the filled item: natural water from a sooty source becomes Dirty or Filthy. */
    public static void gradeBySource(ItemStack filled) {
        WaterPurity sourceGrade = SOURCE_GRADE.get();
        SOURCE_GRADE.remove();
        Optional<WaterPurity> filledGrade = WaterGrades.of(filled);
        boolean isNaturalFreshWater = filledGrade.filter(grade -> grade == WaterPurity.CLEAN || grade == WaterPurity.UNCLEAN).isPresent();
        if (sourceGrade == null || !sourceGrade.hasSoot() || !isNaturalFreshWater) {
            return;
        }
        apply(filled, sourceGrade);
        LOG.debug(VitalityLogCategories.PURITY, "water graded by soot", "item", ResourceIds.itemId(filled.getItem()), "grade", sourceGrade.serializedName);
    }

    /** Thirst Was Taken 2 dropped its sample without filling anything. */
    public static void forget() {
        SOURCE_GRADE.remove();
    }

    private static void apply(ItemStack filled, WaterPurity sootyGrade) {
        VitalityLinks.thirst().setPurity(filled, WaterGrades.thirstPurity(sootyGrade));
        WaterGrades.setMark(filled, sootyGrade);
    }
}
