package com.impact.realisticfood.boiling;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * Hot cauldrons hurt. Standing inside a boiling cauldron burns like standing in fire ({@code boiling.insideDamage});
 * touching (standing against) a hot one deals a small hit every {@code boiling.touchIntervalTicks}
 * ({@code boiling.touchDamage}).
 */
public final class HotCauldrons {
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);
    /** How far outside a cauldron's sides an entity still counts as touching it. */
    private static final double TOUCH_REACH = 0.05;
    /** The cauldron's rim: anything with its feet at or above this stands on it, not in it. */
    private static final double RIM_HEIGHT = 1.0;

    private HotCauldrons() {
    }

    /** Vanilla's per-tick "entity inside" call for a water cauldron. */
    public static void onEntityInside(ServerLevel level, BlockPos position, Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.fireImmune() || !isBelowRim(position, living)) {
            return;
        }
        if (!CauldronPots.isBoiling(level, position)) {
            return;
        }
        boolean isHurt = living.hurt(level.damageSources().inFire(), FoodServerConfig.get().boiling.insideDamage.get().floatValue());
        if (isHurt) {
            LOG.debug(FoodLogCategories.BOILING, "burned inside cauldron", "pos", position, "entity", living.getType().getDescriptionId());
        }
    }

    /** Hurts whatever touches the outside of a hot cauldron. Its pot's tick calls this. */
    public static void hurtTouching(ServerLevel level, BlockPos position) {
        if (level.getGameTime() % FoodServerConfig.get().boiling.touchIntervalTicks.get() != 0) {
            return;
        }
        float damage = FoodServerConfig.get().boiling.touchDamage.get().floatValue();
        AABB touchZone = new AABB(position).inflate(TOUCH_REACH, 0.0, TOUCH_REACH);
        for (LivingEntity touching : level.getEntitiesOfClass(LivingEntity.class, touchZone, entity -> isOutside(position, entity))) {
            if (!touching.fireImmune() && touching.hurt(level.damageSources().hotFloor(), damage)) {
                LOG.debug(FoodLogCategories.BOILING, "touched hot cauldron", "pos", position, "entity", touching.getType().getDescriptionId());
            }
        }
    }

    private static boolean isBelowRim(BlockPos position, Entity entity) {
        return entity.getY() < position.getY() + RIM_HEIGHT;
    }

    // Entities whose middle is over the cauldron are in it (or on its rim), not against its side.
    private static boolean isOutside(BlockPos position, Entity entity) {
        boolean isOverCauldron = Math.floor(entity.getX()) == position.getX() && Math.floor(entity.getZ()) == position.getZ();
        return !isOverCauldron && isBelowRim(position, entity);
    }
}
