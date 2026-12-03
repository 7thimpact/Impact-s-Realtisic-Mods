package com.impact.lib.mixin;

import com.impact.lib.crafting.ToolCrafting;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla's recipe book skips worn, enchanted and named items; a tool-crafting tool counts anyway, since the craft gives it back. */
@Mixin(StackedContents.class)
public abstract class StackedContentsToolMixin {
    @Shadow
    public abstract void accountStack(ItemStack stack);

    @Inject(method = "accountSimpleStack", at = @At("HEAD"), cancellable = true)
    private void impactslib$countWornTools(ItemStack stack, CallbackInfo callback) {
        boolean isSkippedByVanilla = stack.isDamaged() || stack.isEnchanted() || stack.hasCustomHoverName();
        if (isSkippedByVanilla && ToolCrafting.isBookTool(stack)) {
            accountStack(stack);
            callback.cancel();
        }
    }
}
