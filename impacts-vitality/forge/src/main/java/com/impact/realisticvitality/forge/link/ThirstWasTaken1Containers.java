package com.impact.realisticvitality.forge.link;

import com.impact.realisticvitality.registry.VitalityItems;
import com.impact.realisticvitality.thirst.WaterContainer;
import dev.ghen.thirst.api.ThirstHelper;
import dev.ghen.thirst.foundation.common.event.RegisterThirstValueEvent;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps Thirst Was Taken 1 from also counting Vitality's containers. Its register event only adds a drink when the
 * item is absent, so this replaces the drink map and writes zeros over anything already there. The event is posted
 * when the server starts, after this listener is registered.
 */
public final class ThirstWasTaken1Containers {
    private ThirstWasTaken1Containers() {
    }

    public static void onRegisterValues(RegisterThirstValueEvent event) {
        silence(WaterContainer.WOODEN_CUP);
        silence(WaterContainer.TIDEBOUND_CANTEEN);
        silence(WaterContainer.HYDRATION_PACK);
    }

    private static void silence(WaterContainer container) {
        Map<Item, Number[]> drinks = new HashMap<>(ThirstHelper.VALID_DRINKS);
        drinks.put(VitalityItems.container(container), new Number[] {0, 0});
        ThirstHelper.VALID_DRINKS = drinks;
    }
}
