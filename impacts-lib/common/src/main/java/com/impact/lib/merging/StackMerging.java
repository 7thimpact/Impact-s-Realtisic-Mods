package com.impact.lib.merging;

import com.impact.lib.ImpactsLib;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.ResourceIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Stacks that vanilla wouldn't merge because one NBT key differs, but a mod's {@link StackMergeRule} says may. Lib
 * hooks vanilla's "same item, same tags" check (inventories, menus, hoppers): when every key but the rule's matches and
 * the rule agrees, both stacks are settled to one value and count as the same, so they merge.
 * <p>
 * Settling happens on the comparison itself, before vanilla knows whether there's room, so two stacks that are only
 * compared also end up with the settled value. Rules should only allow merges where that can't be noticed (Food's
 * spoil time within the same freshness label).
 */
public final class StackMerging {
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final List<StackMergeRule> RULES = new CopyOnWriteArrayList<>();
    private static volatile long lastSeenGameTime;

    private StackMerging() {
    }

    public static void register(StackMergeRule rule) {
        RULES.add(rule);
    }

    /**
     * A rule for a whole-number key (a game time, a count) where the merged stack keeps the lower value: Food's spoil
     * time, so topping up an old stack with fresh food never makes it fresher. A stack without the key counts as the
     * other's value.
     */
    public static StackMergeRule keepingLowest(String key, MergeCondition condition) {
        return new KeepLowestRule(key, condition);
    }

    /** Lib's server and client ticks keep this up, for rules that compare against the time now. */
    public static void updateGameTime(long gameTime) {
        lastSeenGameTime = gameTime;
    }

    /** Called from vanilla's tag comparison when it says no: whether a rule lets the stacks merge after all. */
    public static boolean settleIfMergeable(ItemStack first, ItemStack second) {
        if (RULES.isEmpty() || first.isEmpty() || !first.is(second.getItem())) {
            return false;
        }
        for (StackMergeRule rule : RULES) {
            if (tagsMatchApartFrom(first.getTag(), second.getTag(), rule.key()) && rule.canMerge(first, second, lastSeenGameTime)) {
                rule.settle(first, second);
                logSettled(first, rule);
                return true;
            }
        }
        return false;
    }

    private static void logSettled(ItemStack stack, StackMergeRule rule) {
        if (ImpactsLog.enabled(ImpactsLib.MOD_ID, LibLogCategories.MERGING)) {
            LOG.debug(LibLogCategories.MERGING, "stacks settled", "item", ResourceIds.itemId(stack.getItem()), "key", rule.key());
        }
    }

    private static boolean tagsMatchApartFrom(CompoundTag first, CompoundTag second, String key) {
        return Objects.equals(without(first, key), without(second, key));
    }

    // An empty tag counts as no tag, so a stack holding only the key matches one with no tag at all.
    private static CompoundTag without(CompoundTag tag, String key) {
        if (tag == null) {
            return new CompoundTag();
        }
        if (!tag.contains(key)) {
            return tag;
        }
        CompoundTag copy = tag.copy();
        copy.remove(key);
        return copy;
    }

    /** Whether two stacks may merge, given the time now (Food: same freshness label). */
    @FunctionalInterface
    public interface MergeCondition {
        boolean allows(ItemStack first, ItemStack second, long gameTime);
    }

    private record KeepLowestRule(String key, MergeCondition condition) implements StackMergeRule {
        @Override
        public boolean canMerge(ItemStack first, ItemStack second, long gameTime) {
            return condition.allows(first, second, gameTime);
        }

        @Override
        public void settle(ItemStack first, ItemStack second) {
            boolean firstHasKey = first.hasTag() && first.getTag().contains(key);
            boolean secondHasKey = second.hasTag() && second.getTag().contains(key);
            if (!firstHasKey && !secondHasKey) {
                return;
            }
            long lowest = Math.min(valueOr(first, Long.MAX_VALUE), valueOr(second, Long.MAX_VALUE));
            first.getOrCreateTag().putLong(key, lowest);
            second.getOrCreateTag().putLong(key, lowest);
        }

        private long valueOr(ItemStack stack, long fallback) {
            return stack.hasTag() && stack.getTag().contains(key) ? stack.getTag().getLong(key) : fallback;
        }
    }
}
