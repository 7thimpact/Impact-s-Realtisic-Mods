package com.impact.realisticinventory.pack;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A slot of the pack window. It's switched off (not drawn, not clickable) on a divider row or past a pack's last
 * slot. Packs and shulker boxes (and anything else on the nesting blacklist) can't go in.
 */
final class PackMenuSlot extends Slot {
    private final PackView view;

    PackMenuSlot(PackView view, int viewSlot, int x, int y) {
        super(view, viewSlot, x, y);
        this.view = view;
    }

    @Override
    public boolean isActive() {
        return view.target(getContainerSlot()).isPresent();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return isActive() && PackRules.canGoInPack(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return isActive();
    }
}
