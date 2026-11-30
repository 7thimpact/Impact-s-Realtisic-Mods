package com.impact.lib.weight;

/** Where an item's weight came from, for {@code /impacts weight} and the logs. */
public enum WeightSource {
    /** Set in {@code weights.overrides}. */
    OVERRIDE,
    /** The sum of its lightest recipe's ingredients, divided by how many the recipe makes. */
    RECIPE,
    /** No recipe makes it: the raw block or raw item default, divided by its stack size. */
    RAW
}
