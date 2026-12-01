package com.impact.lib.forge.mixin.client;

import com.impact.lib.ImpactsLib;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * JEI credits a recipe to its mod ("Recipe by ...") when the recipe's ID is in a different namespace from the item it
 * makes. Impact mods re-recipe many vanilla items under their own namespace, so every such recipe showed the line; it's
 * left out for Impact recipes. Applies only when JEI is installed (and still has this class), otherwise it's skipped.
 */
@Pseudo
@Mixin(targets = "mezz.jei.library.gui.recipes.OutputSlotTooltipCallback", remap = false)
public abstract class JeiRecipeCreditMixin {
    @Shadow(remap = false)
    @Final
    private ResourceLocation recipeId;

    @Inject(method = "addRecipeBy", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void impactslib$leaveOutImpactRecipeCredit(CallbackInfo callback) {
        if (recipeId != null && ImpactsLib.isImpactNamespace(recipeId.getNamespace())) {
            callback.cancel();
        }
    }
}
