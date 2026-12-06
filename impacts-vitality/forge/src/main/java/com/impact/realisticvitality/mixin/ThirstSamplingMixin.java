package com.impact.realisticvitality.mixin;

import com.impact.realisticvitality.thirst.GroundSoiling;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Thirst Was Taken 2 grades every water it hands out in {@code WaterPurity.sampleAt}: bottles, buckets, its bowl,
 * waterskin, canteen and flasks, and drinking by hand. Vitality lowers that grade where the ground soils the water
 * ({@link GroundSoiling}), so the grade is Thirst Was Taken 2's own everywhere. A Forge-module mixin, since it names that
 * mod's classes; applied only when {@code ThirstSamplingTarget} finds the method as Vitality knows it, and never required,
 * so a changed Thirst Was Taken 2 turns the soiling off instead of stopping the game.
 */
@Mixin(targets = "com.thirstwastaken2.purity.WaterPurity", remap = false)
abstract class ThirstSamplingMixin {
    @Inject(method = "sampleAt", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void impactsvitality$soilByGround(Level level, BlockPos position, CallbackInfoReturnable<WaterQuality> callback) {
        if (!(callback.getReturnValue() instanceof WaterQuality.Fresh fresh)) {
            return;
        }
        int soiled = GroundSoiling.soiledPurity(level, position, fresh.purity());
        if (soiled != fresh.purity()) {
            callback.setReturnValue(WaterQuality.fresh(soiled));
        }
    }
}
