package com.impact.lib.mixin;

import com.impact.lib.merging.StackMerging;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stacks a mod's merge rule allows to merge count as having the same tags, and the stack that grows in such a merge
 * takes the rule's value (see {@link StackMerging}). Vanilla's change check stays strict.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMergeMixin {
    @Inject(method = "isSameItemSameTags", at = @At("RETURN"), cancellable = true)
    private static void impactslib$mergeByRule(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValueZ() && StackMerging.isMergeable(first, second)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"))
    private static void impactslib$beginStrictComparison(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> callback) {
        StackMerging.beginStrictComparison();
    }

    @Inject(method = "matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
    private static void impactslib$endStrictComparison(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> callback) {
        StackMerging.endStrictComparison();
    }

    @Inject(method = "setCount", at = @At("HEAD"))
    private void impactslib$takeMergedValue(int count, CallbackInfo callback) {
        StackMerging.onCountChanging((ItemStack) (Object) this, count);
    }
}
