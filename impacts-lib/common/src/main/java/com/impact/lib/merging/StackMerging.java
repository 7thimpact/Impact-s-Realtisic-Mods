package com.impact.lib.merging;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Stacks that vanilla wouldn't merge because one NBT key differs, but a mod's {@link StackMergeRule} says may.
 * <p>
 * Lib hooks vanilla's "same item, same tags" check (inventories, menus, hoppers) and Forge's "can these stack" check
 * (most modded inventories). When every key but the rule's matches and the rule agrees, the stacks count as the same.
 * The comparison never changes either stack. It only remembers the pair, on this thread, until one of them grows: the
 * stack that grows takes the rule's merged value, and the other keeps its own.
 * <p>
 * Vanilla's change check ({@code ItemStack.matches}, which menus use to sync slots) stays strict, so a changed value
 * still reaches the client.
 */
public final class StackMerging {
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final List<StackMergeRule> RULES = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<PendingMerge> PENDING_MERGE = new ThreadLocal<>();
    private static final ThreadLocal<int[]> STRICT_COMPARISON_DEPTH = ThreadLocal.withInitial(() -> new int[1]);
    // Well under one tick (50 ms): a merge compares and grows within microseconds.
    private static final long PAIR_LIFETIME_NANOS = 10_000_000L;
    private static volatile long lastSeenGameTime;

    private StackMerging() {
    }

    /**
     * Two stacks a rule judged mergeable, and the value the one that grows takes. Vanilla grows the stack right after
     * comparing, so a pair older than {@link #PAIR_LIFETIME_NANOS} no longer counts.
     */
    private record PendingMerge(ItemStack first, ItemStack second, String key, Optional<Tag> mergedValue, long pairedAtNanos) {
        boolean involves(ItemStack stack) {
            return stack == first || stack == second;
        }
    }

    public static void register(StackMergeRule rule) {
        RULES.add(rule);
    }

    /** Takes a rule away again (GameTests, so a test's rule doesn't reach other tests). */
    public static void unregister(StackMergeRule rule) {
        RULES.remove(rule);
        PENDING_MERGE.remove();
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

    /**
     * Called from vanilla's and Forge's tag comparisons when they say no: whether a rule lets the stacks merge after
     * all. Changes neither stack.
     */
    public static boolean isMergeable(ItemStack first, ItemStack second) {
        if (RULES.isEmpty() || first.isEmpty() || second.isEmpty() || !first.is(second.getItem()) || isComparingStrictly()) {
            return false;
        }
        for (StackMergeRule rule : RULES) {
            if (tagsMatchApartFrom(first.getTag(), second.getTag(), rule.key()) && rule.canMerge(first, second, lastSeenGameTime)) {
                PENDING_MERGE.set(new PendingMerge(first, second, rule.key(), rule.mergedValue(first, second), System.nanoTime()));
                return true;
            }
        }
        return false;
    }

    /**
     * Called as a stack's count is about to change: if the stack is growing in a merge a rule allowed, it takes the
     * rule's merged value first. A stack that shrinks (the one merged in) keeps its own.
     */
    public static void onCountChanging(ItemStack stack, int newCount) {
        if (RULES.isEmpty()) {
            return;
        }
        PendingMerge pending = PENDING_MERGE.get();
        if (pending == null || newCount <= stack.getCount() || !pending.involves(stack)) {
            return;
        }
        if (System.nanoTime() - pending.pairedAtNanos() > PAIR_LIFETIME_NANOS) {
            PENDING_MERGE.remove();
            return;
        }
        PENDING_MERGE.remove();
        if (pending.mergedValue().isEmpty()) {
            return;
        }
        stack.getOrCreateTag().put(pending.key(), pending.mergedValue().get().copy());
        if (ImpactsLog.enabled(ImpactsLib.MOD_ID, LibLogCategories.MERGING)) {
            LOG.debug(LibLogCategories.MERGING, "stacks merged", "item", ResourceIds.itemId(stack.getItem()), "key", pending.key());
        }
    }

    /** Vanilla's {@code ItemStack.matches} begins: it asks whether anything changed, so rules don't apply inside it. */
    public static void beginStrictComparison() {
        STRICT_COMPARISON_DEPTH.get()[0]++;
    }

    public static void endStrictComparison() {
        int[] depth = STRICT_COMPARISON_DEPTH.get();
        depth[0] = Math.max(0, depth[0] - 1);
    }

    private static boolean isComparingStrictly() {
        return STRICT_COMPARISON_DEPTH.get()[0] > 0;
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
        public Optional<Tag> mergedValue(ItemStack first, ItemStack second) {
            boolean firstHasKey = hasKey(first);
            boolean secondHasKey = hasKey(second);
            if (!firstHasKey && !secondHasKey) {
                return Optional.empty();
            }
            long lowest = Math.min(valueOr(first, Long.MAX_VALUE), valueOr(second, Long.MAX_VALUE));
            return Optional.of(LongTag.valueOf(lowest));
        }

        private boolean hasKey(ItemStack stack) {
            return stack.hasTag() && stack.getTag().contains(key);
        }

        private long valueOr(ItemStack stack, long fallback) {
            return hasKey(stack) ? stack.getTag().getLong(key) : fallback;
        }
    }
}
