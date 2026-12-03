package com.impact.lib.mixin;

import com.impact.lib.crafting.ToolCrafting;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** When the recipe book fills a grid and finds no unworn copy of a tool-crafting tool, it takes a worn one. */
@Mixin(Inventory.class)
public abstract class InventoryBookToolMixin {
    private static final int NOT_FOUND = -1;

    @Shadow
    @Final
    public NonNullList<ItemStack> items;

    @Inject(method = "findSlotMatchingUnusedItem", at = @At("RETURN"), cancellable = true)
    private void impactslib$findWornTool(ItemStack wanted, CallbackInfoReturnable<Integer> callback) {
        if (callback.getReturnValueI() != NOT_FOUND) {
            return;
        }
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack held = items.get(slot);
            if (held.is(wanted.getItem()) && ToolCrafting.isBookTool(held)) {
                callback.setReturnValue(slot);
                return;
            }
        }
    }
}
