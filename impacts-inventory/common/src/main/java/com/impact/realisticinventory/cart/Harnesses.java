package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.InventoryMod;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

/** Whether a horse wears a Harness: a vanilla entity tag on the horse, saved with it, under Inventory's own name. */
public final class Harnesses {
    public static final String HARNESSED_TAG = InventoryMod.MOD_ID + ".harnessed";

    private Harnesses() {
    }

    public static boolean isHarnessed(AbstractHorse horse) {
        return horse.getTags().contains(HARNESSED_TAG);
    }

    public static void setHarnessed(AbstractHorse horse, boolean isHarnessed) {
        if (isHarnessed) {
            horse.addTag(HARNESSED_TAG);
            return;
        }
        horse.removeTag(HARNESSED_TAG);
    }
}
