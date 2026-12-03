package com.impact.realisticvitality.mixin;

import com.impact.realisticvitality.thirst.AddedWaterGrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Thirst Was Taken 1 drinks a stack through {@code PlayerThirst.drink} and has no drink event. Applied only when that
 * mod is the one in use, so a Filthy, Decent or Salt drink is Vitality's and is not also counted by Thirst Was Taken.
 */
@Mixin(targets = "dev.ghen.thirst.content.thirst.PlayerThirst", remap = false)
abstract class ThirstWasTakenDrinkMixin {
    @Inject(method = "drink(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void impactsvitality$applyAddedGrade(ItemStack stack, Player player, CallbackInfo callback) {
        if (!AddedWaterGrades.replaceDrink(player, stack)) {
            return;
        }
        callback.cancel();
    }
}
