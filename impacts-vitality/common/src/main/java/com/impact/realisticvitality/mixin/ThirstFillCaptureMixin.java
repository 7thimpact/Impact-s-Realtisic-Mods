package com.impact.realisticvitality.mixin;

import com.impact.realisticvitality.thirst.SootyWater;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Follows Thirst Was Taken 2's fill sampling (it samples the water a bottle or bucket is filled from, then stamps the
 * filled item) so Vitality can grade water taken among soot Dirty or Filthy. Applied only when Thirst Was Taken 2 is installed.
 */
@Mixin(targets = "com.thirstwastaken2.purity.FillCapture", remap = false)
abstract class ThirstFillCaptureMixin {
    @Inject(method = "capture", at = @At("HEAD"))
    private static void impactsvitality$rememberSource(Level level, BlockHitResult hit, CallbackInfoReturnable<BlockHitResult> callback) {
        SootyWater.rememberSource(level, hit);
    }

    @Inject(method = "stamp", at = @At("RETURN"))
    private static void impactsvitality$gradeBySoot(ItemStack filled, CallbackInfoReturnable<ItemStack> callback) {
        SootyWater.gradeBySource(callback.getReturnValue());
    }

    @Inject(method = "clear", at = @At("HEAD"))
    private static void impactsvitality$forget(CallbackInfo callback) {
        SootyWater.forget();
    }
}
