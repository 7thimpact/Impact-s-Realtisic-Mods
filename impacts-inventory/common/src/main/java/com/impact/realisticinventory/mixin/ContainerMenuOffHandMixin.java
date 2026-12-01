package com.impact.realisticinventory.mixin;

import com.impact.realisticinventory.inventory.ContainerOffHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla's storage, crafting and furnace screens show the player's off hand too. The slot is added at the end of the
 * menu on both sides, so slot indexes still match, and shift-clicks from it go into the container.
 */
@Mixin({ChestMenu.class, ShulkerBoxMenu.class, DispenserMenu.class, HopperMenu.class, CraftingMenu.class, AbstractFurnaceMenu.class})
abstract class ContainerMenuOffHandMixin extends AbstractContainerMenu {
    protected ContainerMenuOffHandMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void impactsinventory$addOffHand(CallbackInfo callback) {
        ContainerOffHand.slotFor(slots).ifPresent(this::addSlot);
    }
}
