package com.impact.lib.mixin;

import com.impact.lib.merging.StackMerging;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stacks a mod's merge rule allows to merge count as having the same tags (see {@link StackMerging}). */
@Mixin(ItemStack.class)
public abstract class ItemStackMergeMixin {
    @Inject(method = "isSameItemSameTags", at = @At("RETURN"), cancellable = true)
    private static void impactslib$mergeByRule(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValueZ() && StackMerging.settleIfMergeable(first, second)) {
            callback.setReturnValue(true);
        }
    }
}
