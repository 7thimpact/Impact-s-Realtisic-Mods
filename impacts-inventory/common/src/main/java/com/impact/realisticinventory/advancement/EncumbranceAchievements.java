package com.impact.realisticinventory.advancement;

import com.impact.lib.counter.ImpactsCounters;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.encumbrance.EncumbranceState;
import com.impact.realisticinventory.pack.InventoryTags;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.WornPack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * The checks behind the encumbrance achievements (Mods.md): becoming encumbered, blocks walked under a load, a deathly
 * load at bedrock level, valuables carried at cave level, sinking, surviving a fall on half a heart, dropping valuables
 * and trying to sleep. Server side.
 */
public final class EncumbranceAchievements {
    /** "No, they didn't bring us here at all": within this many blocks of the world's bottom. */
    public static final int BEDROCK_LEVEL_BLOCKS = 5;
    /** "Please Speed I need this": below this height, out of the sky's sight. */
    public static final int CAVE_LEVEL_Y = 50;
    /** "Gravity knows your name": half a heart. */
    public static final float HALF_A_HEART = 1.0F;
    private static final int VALUABLES_CHECK_INTERVAL_TICKS = 20;
    // Teleports and riding aren't walking: a tick's move longer than this doesn't count.
    private static final double MAXIMUM_WALK_PER_TICK_BLOCKS = 1.0;
    private static final Map<UUID, Tracking> TRACKING = new ConcurrentHashMap<>();

    private EncumbranceAchievements() {
    }

    /** Once a tick per player. */
    public static void tick(ServerPlayer player) {
        EncumbranceState state = Encumbrance.state(player);
        Tracking tracking = TRACKING.computeIfAbsent(player.getUUID(), playerId -> new Tracking(player.position()));
        if (tracking.lastState == EncumbranceState.NONE && state != EncumbranceState.NONE) {
            InventoryTriggers.BECAME_ENCUMBERED.trigger(player);
        }
        tracking.lastState = state;
        countWalking(player, state, tracking);
        if (state == EncumbranceState.DEATHLY_ENCUMBERED && player.getBlockY() <= player.level().getMinBuildHeight() + BEDROCK_LEVEL_BLOCKS) {
            InventoryTriggers.DEATHLY_AT_BEDROCK.trigger(player);
        }
        boolean isValuablesCheckDue = player.tickCount % VALUABLES_CHECK_INTERVAL_TICKS == 0;
        if (isValuablesCheckDue && state.isAtLeast(EncumbranceState.OVER_ENCUMBERED) && isAtCaveLevel(player) && carriesValuables(player)) {
            InventoryTriggers.VALUABLES_UNDERGROUND.trigger(player);
        }
        if (state.isAtLeast(EncumbranceState.OVER_ENCUMBERED) && player.isUnderWater() && !canSwim(state)) {
            InventoryTriggers.SANK.trigger(player);
        }
    }

    /** The deathly load hurt the player. */
    public static void onHurtByLoad(ServerPlayer player) {
        InventoryTriggers.HURT_BY_LOAD.trigger(player);
    }

    /** The player threw an item out (the drop key, or out of a screen). */
    public static void onItemTossed(ServerPlayer player, ItemStack tossed) {
        if (Encumbrance.state(player) == EncumbranceState.DEATHLY_ENCUMBERED && tossed.is(InventoryTags.VALUABLES)) {
            InventoryTriggers.DROPPED_VALUABLES.trigger(player);
        }
    }

    /** The player is about to take fall damage. */
    public static void onFallDamage(ServerPlayer player, float damage) {
        float healthAfter = player.getHealth() - damage;
        boolean survivesOnHalfAHeart = healthAfter > 0.0F && healthAfter <= HALF_A_HEART;
        if (survivesOnHalfAHeart && Encumbrance.state(player) != EncumbranceState.NONE) {
            InventoryTriggers.SURVIVED_HEAVY_FALL.trigger(player);
        }
    }

    /** The player tried to get into a bed. */
    public static void onTriedToSleep(ServerPlayer player) {
        if (Encumbrance.state(player) != EncumbranceState.NONE) {
            InventoryTriggers.SLEPT_ENCUMBERED.trigger(player);
        }
    }

    /** Forgets a player who left. */
    public static void forget(ServerPlayer player) {
        TRACKING.remove(player.getUUID());
    }

    // Whole blocks walked on the ground go to Lib's counters; the fraction carries over to the next tick.
    private static void countWalking(ServerPlayer player, EncumbranceState state, Tracking tracking) {
        Vec3 position = player.position();
        double movedBlocks = Math.hypot(position.x - tracking.lastPosition.x, position.z - tracking.lastPosition.z);
        tracking.lastPosition = position;
        boolean isWalking = player.onGround() && !player.isPassenger() && movedBlocks <= MAXIMUM_WALK_PER_TICK_BLOCKS;
        if (state == EncumbranceState.NONE || !isWalking) {
            return;
        }
        tracking.encumberedBlocks += movedBlocks;
        tracking.encumberedBlocks = addWholeBlocks(player, InventoryTriggers.ENCUMBERED_BLOCKS_COUNTER, tracking.encumberedBlocks);
        if (state.isAtLeast(EncumbranceState.OVER_ENCUMBERED)) {
            tracking.overEncumberedBlocks += movedBlocks;
            tracking.overEncumberedBlocks = addWholeBlocks(player, InventoryTriggers.OVER_ENCUMBERED_BLOCKS_COUNTER, tracking.overEncumberedBlocks);
        }
    }

    // Returns what's left under one block.
    private static double addWholeBlocks(ServerPlayer player, String counter, double blocks) {
        int wholeBlocks = (int) blocks;
        if (wholeBlocks > 0) {
            ImpactsCounters.add(player, counter, null, wholeBlocks);
        }
        return blocks - wholeBlocks;
    }

    private static boolean canSwim(EncumbranceState state) {
        return state.settings().map(settings -> settings.canSwim.get()).orElse(true);
    }

    private static boolean isAtCaveLevel(ServerPlayer player) {
        return player.getBlockY() < CAVE_LEVEL_Y && !player.level().canSeeSky(player.blockPosition());
    }

    /** Valuables in the hands, pockets or any worn pack. */
    public static boolean carriesValuables(ServerPlayer player) {
        boolean isCarried = IntStream.range(0, player.getInventory().getContainerSize())
                .anyMatch(index -> player.getInventory().getItem(index).is(InventoryTags.VALUABLES));
        return isCarried || WornPack.worn(player).stream()
                .flatMap(pack -> PackContents.stacksIn(pack).stream())
                .anyMatch(stack -> stack.is(InventoryTags.VALUABLES));
    }

    private static final class Tracking {
        private EncumbranceState lastState = EncumbranceState.NONE;
        private Vec3 lastPosition;
        private double encumberedBlocks;
        private double overEncumberedBlocks;

        private Tracking(Vec3 position) {
            this.lastPosition = position;
        }
    }
}
