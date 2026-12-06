package com.impact.lib.forge.mixin;

import com.impact.lib.merging.StackMerging;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Most modded inventories (backpacks, storage blocks, pipes into chests) ask Forge, not vanilla, whether two stacks
 * stack. Stacks a mod's merge rule allows to merge count there too (see {@link StackMerging}).
 */
@Mixin(value = ItemHandlerHelper.class, remap = false)
public abstract class ItemHandlerMergeMixin {
    @Inject(method = "canItemStacksStack", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private static void impactslib$mergeByRule(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> callback) {
        if (!callback.getReturnValueZ() && StackMerging.isMergeable(first, second)) {
            callback.setReturnValue(true);
        }
    }
}
