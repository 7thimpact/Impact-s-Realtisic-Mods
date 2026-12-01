package com.impact.realisticvitality.item;

import net.minecraft.world.item.Item;

/**
 * Carried anywhere, or in Curios's charm slot, it shows the fullest Air Tank's pressure in a small dial beside the
 * hotbar.
 */
public final class PressureGaugeItem extends Item {
    public PressureGaugeItem() {
        super(new Item.Properties().stacksTo(1));
    }
}
