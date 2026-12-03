package com.impact.realisticfood.slab;

/**
 * A Cooking Slab's four looks as it wears: like new, then cracked at half, a third and a quarter of its durability left.
 * The {@code wear} block state holds the stage, so the model shows it.
 */
public final class SlabWear {
    public static final int LIKE_NEW = 0;
    public static final int HALF_WORN = 1;
    public static final int TWO_THIRDS_WORN = 2;
    public static final int MOST_WORN = 3;
    private static final double HALF_LEFT = 1.0 / 2.0;
    private static final double THIRD_LEFT = 1.0 / 3.0;
    private static final double QUARTER_LEFT = 1.0 / 4.0;

    private SlabWear() {
    }

    public static int stageFor(int durabilityLeft, int maximumDurability) {
        double fractionLeft = (double) durabilityLeft / Math.max(1, maximumDurability);
        if (fractionLeft > HALF_LEFT) {
            return LIKE_NEW;
        }
        if (fractionLeft > THIRD_LEFT) {
            return HALF_WORN;
        }
        return fractionLeft > QUARTER_LEFT ? TWO_THIRDS_WORN : MOST_WORN;
    }
}
