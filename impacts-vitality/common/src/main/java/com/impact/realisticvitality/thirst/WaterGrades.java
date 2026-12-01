package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Vitality's seven grades on Thirst Was Taken 2's water. Its purity carries most of them (0 Dirty, 1 Unclean, 2 Clean,
 * 3 Pure, or salty); Vitality marks the two it doesn't have on the stack: Filthy (purity 0, taken where soot runs in)
 * and Decent (purity 2, rain). A mark only counts while the purity still matches it, so water boiled or filtered by
 * Thirst Was Taken 2 loses it on its own.
 */
public final class WaterGrades {
    public static final String GRADE_KEY = VitalityMod.MOD_ID + ":grade";

    private WaterGrades() {
    }

    /** The grade of the water a stack holds through Thirst Was Taken 2, or nothing when it holds none. */
    public static Optional<WaterPurity> of(ItemStack stack) {
        ThirstLink thirst = VitalityLinks.thirst();
        if (thirst.isSaltWater(stack)) {
            return Optional.of(WaterPurity.SALT);
        }
        int purity = thirst.purity(stack);
        if (purity == ThirstLink.NOT_WATER) {
            return Optional.empty();
        }
        Optional<WaterPurity> marked = mark(stack).filter(grade -> thirstPurity(grade) == purity);
        return Optional.of(marked.orElseGet(() -> fromThirstPurity(purity)));
    }

    /** Thirst Was Taken 2's purity for a grade, or {@link ThirstLink#NOT_WATER} for salt water. */
    public static int thirstPurity(WaterPurity grade) {
        return switch (grade) {
            case PURIFIED -> 3;
            case CLEAN, DECENT -> 2;
            case UNCLEAN -> 1;
            case DIRTY, FILTHY -> 0;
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

    /** A Thirst Was Taken 2 water bottle of the grade. */
    public static ItemStack bottle(WaterPurity grade) {
        ThirstLink thirst = VitalityLinks.thirst();
        ItemStack bottle = grade == WaterPurity.SALT ? thirst.saltWaterBottle() : thirst.waterBottle(thirstPurity(grade));
        setMark(bottle, grade);
        return bottle;
    }

    /** Marks Filthy and Decent water; any other grade clears the mark. Other mods' keys are left alone. */
    public static void setMark(ItemStack stack, WaterPurity grade) {
        if (grade == WaterPurity.FILTHY || grade == WaterPurity.DECENT) {
            stack.getOrCreateTag().putString(GRADE_KEY, grade.serializedName);
            return;
        }
        stack.removeTagKey(GRADE_KEY);
    }

    private static Optional<WaterPurity> mark(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(GRADE_KEY)) {
            return Optional.empty();
        }
        return WaterPurity.bySerializedName(stack.getTag().getString(GRADE_KEY));
    }
}
