package com.impact.realisticvitality.air;

import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.BreathingArmorMaterial;

/**
 * Vitality's masks, worn on the head. Thin Air reads them through its breathing-equipment tags: the Cloth Mask is
 * enough for thin air, the Rebreathers for any bad air. The Rebreathers also carry the hose an Air Tank needs (so does
 * Thin Air's Respirator), and make a tank last longer.
 */
public enum BreathingMask {
    CLOTH_MASK(VitalityGear.CLOTH_MASK, BreathingArmorMaterial.CLOTH, false),
    REBREATHER(VitalityGear.REBREATHER, BreathingArmorMaterial.REBREATHER, true),
    /** A Rebreather that lasts far longer. Fire-resistant. */
    NETHERITE_REBREATHER(VitalityGear.NETHERITE_REBREATHER, BreathingArmorMaterial.NETHERITE_REBREATHER, true);

    public final VitalityGear gear;
    public final String itemPath;
    public final BreathingArmorMaterial material;
    public final boolean isRebreather;

    BreathingMask(VitalityGear gear, BreathingArmorMaterial material, boolean isRebreather) {
        this.gear = gear;
        this.itemPath = gear.itemPath;
        this.material = material;
        this.isRebreather = isRebreather;
    }

    /** Rebreathers carry the hose an Air Tank needs; a Cloth Mask doesn't. */
    public boolean connectsTanks() {
        return isRebreather;
    }

    /** How many times longer an Air Tank lasts with this mask. */
    public double tankLifeMultiplier() {
        return isRebreather ? VitalityServerConfig.get().breathing.rebreatherTankMultiplier.get() : 1.0;
    }
}
