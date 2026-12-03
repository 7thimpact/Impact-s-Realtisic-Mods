package com.impact.realisticcrafting.mixin;

import com.impact.realisticcrafting.recipe.RecipeUnlocks;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every item that lands in a player's inventory (the hook vanilla's recipe advancements use) may unlock recipes. */
@Mixin(InventoryChangeTrigger.class)
abstract class InventoryChangeTriggerMixin {
    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"))
    private void impactscrafting$unlockRecipes(ServerPlayer player, Inventory inventory, ItemStack stack, CallbackInfo callback) {
        RecipeUnlocks.onItemObtained(player, stack);
    }
}
