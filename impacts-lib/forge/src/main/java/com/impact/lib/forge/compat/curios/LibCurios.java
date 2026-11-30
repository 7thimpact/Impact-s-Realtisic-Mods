package com.impact.lib.forge.compat.curios;

import com.impact.lib.ImpactsLib;
import com.impact.lib.backslot.BackSlot;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.gloves.Gloves;
import com.impact.lib.log.ImpactsLog;

/** Lib's Curios support: the shared back slot when no Impact mod provides one, and the gloves' hands slot. */
public final class LibCurios {
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);

    private LibCurios() {
    }

    /** During mod construction: gloves are worn in Curios's hands slot. */
    public static void useHandsSlotForGloves() {
        Gloves.useSlotBackend(new CuriosGloveSlot());
    }

    /** Once every mod is ready: when no Impact mod provides the back slot (Inventory isn't installed), Curios's back slot is it. */
    public static void provideBackSlotIfNoneDoes() {
        if (BackSlot.hasProvider()) {
            return;
        }
        BackSlot.registerBackSlotProvider(ImpactsLib.MOD_ID, new CuriosBackSlotProvider());
        LOG.debug(LibLogCategories.PROVIDERS, "curios back slot used", "slotType", CuriosBackSlotProvider.BACK_SLOT_TYPE);
    }
}
