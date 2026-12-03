package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Vitality's seven grades on Thirst Was Taken 2's water. Its four qualities carry most of them: Dirty (0) is Filthy,
 * Murky (1) is Unclean, Clean (2) is Clean and Pure (3) is Pure, or salty. Vitality marks the two it doesn't have on the
 * stack: Dirty (Murky water taken where soot runs in) and Decent (Clean, rain). A mark only counts while the purity
 * still matches it, so water boiled or filtered by Thirst Was Taken 2 loses it on its own.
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
            case UNCLEAN, DIRTY -> 1;
            case FILTHY -> 0;
            case SALT -> ThirstLink.NOT_WATER;
        };
    }

    public static WaterPurity fromThirstPurity(int purity) {
        return switch (purity) {
            case 3 -> WaterPurity.PURIFIED;
            case 2 -> WaterPurity.CLEAN;
            case 1 -> WaterPurity.UNCLEAN;
            default -> WaterPurity.FILTHY;
        };
    }

    /** A Thirst Was Taken 2 water bottle of the grade. */
    public static ItemStack bottle(WaterPurity grade) {
        ThirstLink thirst = VitalityLinks.thirst();
        ItemStack bottle = grade == WaterPurity.SALT ? thirst.saltWaterBottle() : thirst.waterBottle(thirstPurity(grade));
        setMark(bottle, grade);
        return bottle;
    }

    /** Whether a grade is a mark on top of Thirst Was Taken 2's quality: Dirty and Decent. */
    public static boolean isMarked(WaterPurity grade) {
        return grade == WaterPurity.DIRTY || grade == WaterPurity.DECENT;
    }

    /** Marks Dirty and Decent water; any other grade clears the mark. Other mods' keys are left alone. */
    public static void setMark(ItemStack stack, WaterPurity grade) {
        if (isMarked(grade)) {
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
