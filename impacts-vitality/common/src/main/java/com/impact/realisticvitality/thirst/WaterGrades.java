package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Vitality's grades on the thirst mod's water, one for one: Dirty (0), Unclean (Murky, 1), Clean (2) and Pure (3), or
 * salty. Vitality adds no grades of its own any more: water from dirty ground is simply graded lower by Thirst Was Taken 2
 * itself ({@link GroundSoiling}), so the grade survives every container, cauldron and pot it passes through.
 */
public final class WaterGrades {
    private WaterGrades() {
    }

    /** The grade of the water a stack holds through the thirst mod, or nothing when it holds none. */
    public static Optional<WaterPurity> of(ItemStack stack) {
        ThirstLink thirst = VitalityLinks.thirst();
        if (thirst.isSaltWater(stack)) {
            return Optional.of(WaterPurity.SALT);
        }
        int purity = thirst.purity(stack);
        if (purity == ThirstLink.NOT_WATER) {
            return Optional.empty();
        }
        return Optional.of(fromThirstPurity(purity));
    }

    /** The thirst mod's purity for a grade, or {@link ThirstLink#NOT_WATER} for salt water. */
    public static int thirstPurity(WaterPurity grade) {
        return switch (grade) {
            case PURIFIED -> 3;
            case CLEAN -> 2;
            case UNCLEAN -> 1;
            case DIRTY -> 0;
            case SALT -> ThirstLink.NOT_WATER;
        };
    }

    public static WaterPurity fromThirstPurity(int purity) {
        return switch (purity) {
            case 3 -> WaterPurity.PURIFIED;
            case 2 -> WaterPurity.CLEAN;
            case 1 -> WaterPurity.UNCLEAN;
            default -> WaterPurity.DIRTY;
        };
    }

    /** The grade for what {@link ThirstLink#sampleAt} found: a purity, or {@link ThirstLink#SALT_WATER}. */
    public static WaterPurity fromSample(int sampled) {
        return sampled == ThirstLink.SALT_WATER ? WaterPurity.SALT : fromThirstPurity(sampled);
    }

    /** A thirst mod water bottle of the grade. */
    public static ItemStack bottle(WaterPurity grade) {
        ThirstLink thirst = VitalityLinks.thirst();
        return grade == WaterPurity.SALT ? thirst.saltWaterBottle() : thirst.waterBottle(thirstPurity(grade));
    }
}
