package com.impact.realisticinventory.pack;

import net.minecraft.world.item.DyeableLeatherItem;

/** A wool bag: dyes like leather armor (in a crafting grid, or Crafting's Dye Vat), and keeps its dye through upgrades. */
// PackItem's getColor (the dye, or the wool's own color) takes the place of the interface's default.
public final class DyeablePackItem extends PackItem implements DyeableLeatherItem {
    public DyeablePackItem(PackKind kind) {
        super(kind);
    }
}
