package com.impact.realisticinventory.pack;

import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/** A wool bag: dyes like leather armor (in a crafting grid, or Crafting's Dye Vat), and keeps its dye through upgrades. */
public final class DyeablePackItem extends PackItem implements DyeableLeatherItem {
    public DyeablePackItem(PackKind kind) {
        super(kind);
    }

    /**
     * Undyed, a wool bag starts from its wool's color, not leather brown. This override lives here, not in PackItem:
     * reobfuscation gives the interface's method its SRG name, and a PackItem method of the same name would be renamed
     * too while calls to it through PackItem kept the readable name (NoSuchMethodError in the released jar).
     */
    @Override
    public int getColor(ItemStack stack) {
        return displayColor(stack);
    }
}
