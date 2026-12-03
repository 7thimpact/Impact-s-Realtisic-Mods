package com.impact.lib.merging;

import net.minecraft.world.item.ItemStack;

/**
 * Lets two stacks of the same item merge although one NBT key differs between them, such as Food's spoil time. The
 * rule decides whether they may ({@link #canMerge}) and gives both the value the merged stack keeps ({@link #settle}).
 * Register one with {@link StackMerging#register}.
 */
public interface StackMergeRule {
    /** The NBT key the stacks may differ in. Every other key must match. */
    String key();

    /**
     * Whether these two stacks, equal apart from {@link #key()} (either may lack it), may merge.
     *
     * @param gameTime the game time now, as last seen by Lib on this side
     */
    boolean canMerge(ItemStack first, ItemStack second, long gameTime);

    /** Gives both stacks the same value under {@link #key()}, the one the merged stack keeps. */
    void settle(ItemStack first, ItemStack second);
}
