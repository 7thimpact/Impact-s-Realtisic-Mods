package com.impact.realisticvitality.thirst;

import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.TemperatureWord;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * Cold and frozen drinks, by their own temperature (Lib's item temperatures) rather than separate bottles: any water
 * bottle can be Cold (it cools you as you drink it) or Freezing (frozen solid: it can't be drunk until it thaws). The
 * old Cold Water bottle turns into Pure Water at {@link #CHILLED_FAHRENHEIT}.
 */
public final class ColdWater {
    /** What chilling with ice or snow brings a drink to: Cold, not frozen. */
    public static final double CHILLED_FAHRENHEIT = 38.0;

    private ColdWater() {
    }

    /** Called once every mod is ready (the items exist): the old Cold Water bottle becomes Pure Water that's cold, wherever it is. */
    public static void registerOldBottleChange() {
        ItemTemperatures.registerChange(VitalityItems.waterBottle(BottledWater.COLD), (stack, fahrenheit) -> Optional.of(chilled(BottledWater.PURIFIED, stack.getCount())));
    }

    /** A bottle of the water, chilled. */
    public static ItemStack chilled(BottledWater water, int count) {
        ItemStack bottle = VitalityItems.bottle(water);
        bottle.setCount(count);
        ItemTemperatures.set(bottle, CHILLED_FAHRENHEIT);
        return bottle;
    }

    /** Cold or colder by its own temperature (the old Cold Water bottle counts). */
    public static boolean isCold(ItemStack stack) {
        if (VitalityItems.bottledWater(stack).filter(water -> water == BottledWater.COLD).isPresent()) {
            return true;
        }
        OptionalInt own = ItemTemperatures.get(stack);
        if (own.isEmpty()) {
            return false;
        }
        TemperatureWord word = TemperatureWord.of(own.getAsInt());
        return word == TemperatureWord.COLD || word == TemperatureWord.FREEZING;
    }

    /** Frozen solid: Freezing by its own temperature. */
    public static boolean isFrozen(ItemStack stack) {
        OptionalInt own = ItemTemperatures.get(stack);
        return own.isPresent() && TemperatureWord.of(own.getAsInt()) == TemperatureWord.FREEZING;
    }
}
