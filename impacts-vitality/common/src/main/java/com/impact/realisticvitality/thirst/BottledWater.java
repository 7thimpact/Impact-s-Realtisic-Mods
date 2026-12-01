package com.impact.realisticvitality.thirst;

/**
 * Vitality's water bottles, one per kind of water. Each picks up its purity when it's filled. Cold and Frozen aren't
 * bottles of their own: any bottle can be cold or frozen through its temperature (Lib's item temperatures). The old
 * Cold Water bottle stays registered and turns into Pure Water with a cold temperature wherever it is.
 */
public enum BottledWater {
    FILTHY("filthy_water", WaterPurity.FILTHY, 0x4A4430),
    DIRTY("dirty_water", WaterPurity.DIRTY, 0x6B6646),
    UNCLEAN("unclean_water", WaterPurity.UNCLEAN, 0x6F8C5C),
    DECENT("decent_water", WaterPurity.DECENT, 0x5E8FB0),
    CLEAN("clean_water", WaterPurity.CLEAN, 0x4C80DA),
    SALT("salt_water", WaterPurity.SALT, 0x5C93BF),
    PURIFIED("purified_water", WaterPurity.PURIFIED, 0x3F76E4),
    /** No longer made: turns into Pure Water with a cold temperature. */
    COLD("cold_water", WaterPurity.PURIFIED, 0xA6DCF7);

    public final String itemPath;
    public final WaterPurity purity;
    /** The tint of the liquid in the bottle. */
    public final int liquidColor;

    BottledWater(String itemPath, WaterPurity purity, int liquidColor) {
        this.itemPath = itemPath;
        this.purity = purity;
        this.liquidColor = liquidColor;
    }

    /** Whether this bottle is still made (the old Cold Water bottle isn't). */
    public boolean isMade() {
        return this != COLD;
    }

    /** The bottle you get when you fill a glass bottle with water of this purity. */
    public static BottledWater filledWith(WaterPurity purity) {
        return switch (purity) {
            case PURIFIED -> PURIFIED;
            case CLEAN -> CLEAN;
            case DECENT -> DECENT;
            case UNCLEAN -> UNCLEAN;
            case DIRTY -> DIRTY;
            case FILTHY -> FILTHY;
            case SALT -> SALT;
        };
    }
}
