package com.impact.realisticfood.food;

import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;

/**
 * The ways to cook food that is already cooked: dried (furnace, or more heat on roasted or baked food), toasted
 * (campfire and spit, shown as "Roasted"), baked (smoker), seared (Cooking Slab) and boiled. The toasted style keeps
 * its old ID prefix so worlds keep their items.
 */
public enum FoodStyle {
    DRIED("dried", FoodFeature.DRIED),
    TOASTED("toasted", FoodFeature.TOASTED),
    BOILED("boiled", FoodFeature.BOILED),
    BAKED("baked", FoodFeature.BAKED),
    SEARED("seared", FoodFeature.SEARED);

    /** The ID prefix ({@code impactsfood:dried_bread}) and the tag name ({@code impactsfood:dried_foods}). */
    public final String prefix;
    public final FoodFeature feature;

    FoodStyle(String prefix, FoodFeature feature) {
        this.prefix = prefix;
        this.feature = feature;
    }

    public FoodServerConfig.StyleValues settings() {
        FoodServerConfig.StyleSettings styles = FoodServerConfig.get().styles;
        return switch (this) {
            case DRIED -> styles.dried;
            case TOASTED -> styles.toasted;
            case BOILED -> styles.boiled;
            case BAKED -> styles.baked;
            case SEARED -> styles.seared;
        };
    }

    /** The factor on the chance of the base food's harmful effects: boiling makes food safer. */
    public double harmfulEffectChanceFactor() {
        return this == BOILED ? FoodServerConfig.get().styles.boiledNegativeEffectChance.get() : 1.0;
    }

    public String itemPath(FoodBase base) {
        return prefix + "_" + base.path;
    }
}
