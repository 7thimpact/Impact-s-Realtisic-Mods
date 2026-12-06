package com.impact.lib.merging;

import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Lets two stacks of the same item merge although one NBT key differs between them, such as Food's spoil time. The
 * rule decides whether they may ({@link #canMerge}) and which value the merged stack keeps ({@link #mergedValue}).
 * Register one with {@link StackMerging#register}.
 * <p>
 * Neither stack is changed while they're compared. The value is written only onto the stack that actually grows in
 * the merge.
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

    /**
     * The value the merged stack keeps under {@link #key()}, worked out from both stacks before they merge. Nothing
     * leaves the growing stack's own value.
     */
    Optional<Tag> mergedValue(ItemStack first, ItemStack second);
}
