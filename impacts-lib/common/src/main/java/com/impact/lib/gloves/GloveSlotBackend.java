package com.impact.lib.gloves;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Where a player wears gloves: Curios's hands slot, from Lib's Forge module. */
@FunctionalInterface
public interface GloveSlotBackend {
    /** The gloves the player wears, or an empty stack. */
    ItemStack wornGloves(Player player);
}
