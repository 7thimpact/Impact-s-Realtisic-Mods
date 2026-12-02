package com.impact.realisticvitality.item;

import com.impact.realisticvitality.air.BreathingMask;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/**
 * A breathing mask worn on the head, or in Curios's head slot. Thin Air protects its wearer through the mask's
 * breathing-equipment tags and wears its durability; the Rebreathers also let an Air Tank supply air.
 */
public final class BreathingMaskItem extends ArmorItem {
    public final BreathingMask mask;

    public BreathingMaskItem(BreathingMask mask, Item.Properties properties) {
        super(mask.material, ArmorItem.Type.HELMET, properties);
        this.mask = mask;
    }
}
