package com.impact.lib.temperature;

import net.minecraft.world.item.ItemStack;

/**
 * Something that happens to items as time passes at a temperature, alongside their warming and cooling (Food's
 * spoiling). Lib runs it wherever item temperatures are kept up: carried items, items on the ground and container
 * contents when the container is caught up.
 */
public interface ItemAging {
    /** Whether this stack ages at all. Lib skips the stacks nothing ages and nothing warms or cools. */
    boolean ages(ItemStack stack);

    /**
     * Ages the stack by the time that passed at its temperature. Returns the stack to keep in its place: the same one,
     * changed in place, or a new one (rotten food, say).
     *
     * @param gameTime the game time now, for stamping stacks seen for the first time
     * @param rounding the tick's shared rounding threshold ({@link ItemTemperatures#roundingFor}), so equal stacks age alike
     */
    ItemStack aged(ItemStack stack, double fahrenheit, long elapsedTicks, long gameTime, double rounding);
}
