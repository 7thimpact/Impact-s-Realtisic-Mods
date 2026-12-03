package com.impact.realisticinventory.mixin;

import com.impact.realisticinventory.pack.PackEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Encumbrance multiplies exhaustion, so hunger drains faster under a load, and so does anything else that runs on
 * exhaustion (Thirst Was Taken's thirst, stamina mods).
 */
@Mixin(Player.class)
public abstract class PlayerExhaustionMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float impactsinventory$scaleByEncumbrance(float exhaustion) {
        return exhaustion * PackEffects.exhaustionFactor((Player) (Object) this);
    }
}
