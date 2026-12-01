package com.impact.realisticvitality.air;

import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.item.BreathingArmorMaterial;

/** The masks worn on the head, and what each does against smoke and thin air. */
public enum BreathingMask {
    /** Damp, it halves smoky air's bubble loss. */
    CLOTH_MASK(VitalityGear.CLOTH_MASK, BreathingArmorMaterial.CLOTH, false, false),
    /** With a Charcoal Filter, smoky air counts as good. Lets an Air Tank supply air. */
    RESPIRATOR(VitalityGear.RESPIRATOR, BreathingArmorMaterial.RESPIRATOR, true, false),
    /** Scrubs smoke itself, wearing its own durability (no filter); tanks last twice as long with it. */
    REBREATHER(VitalityGear.REBREATHER, BreathingArmorMaterial.REBREATHER, false, true),
    /** A Rebreather that lasts far longer. Fire-resistant. */
    NETHERITE_REBREATHER(VitalityGear.NETHERITE_REBREATHER, BreathingArmorMaterial.NETHERITE_REBREATHER, false, true);

    public final VitalityGear gear;
    public final String itemPath;
    public final BreathingArmorMaterial material;
    public final boolean takesFilter;
    public final boolean isRebreather;

    BreathingMask(VitalityGear gear, BreathingArmorMaterial material, boolean takesFilter, boolean isRebreather) {
        this.gear = gear;
        this.itemPath = gear.itemPath;
        this.material = material;
        this.takesFilter = takesFilter;
        this.isRebreather = isRebreather;
    }

    /** Respirators and Rebreathers carry the hose an Air Tank needs; a Cloth Mask doesn't. */
    public boolean connectsTanks() {
        return this != CLOTH_MASK;
    }

    /** How many times longer an Air Tank lasts with this mask. */
    public double tankLifeMultiplier() {
        return isRebreather ? VitalityServerConfig.get().breathing.rebreatherTankMultiplier.get() : 1.0;
    }
}
