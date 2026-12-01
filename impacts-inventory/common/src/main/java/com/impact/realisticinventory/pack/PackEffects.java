package com.impact.realisticinventory.pack;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.encumbrance.PackWeights;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;



/**
 * What packs and weight do to moving, every tick. Walking is slowed by the worn packs' own slowness ({@code packs.slowness},
 * lightened by Feathering) and by the Heavy Load level, in one modifier. Heavy Loads also add exhaustion (so hunger and
 * thirst drain faster), stop sprinting and swimming up from the levels that say so, and lower jumps; Pull Ups slows falls.
 * Movement runs on both sides, so the client predicts the same motion.
 */
public final class PackEffects {
    private static final UUID SLOWNESS_ID = UUID.fromString("7d0f2b8e-3c5a-4e61-9b1f-5a8c2d4e6f10");
    private static final String SLOWNESS_NAME = "impactsinventory:pack_slowness";
    private static final int TICKS_PER_SECOND = 20;
    private static final double GRAVITY_PER_TICK = 0.08;
    private static final double STILL_SINKING = -0.02;
    private static final double SAME_AMOUNT = 1.0E-6;
    private static final int PULL_UPS_STRONG_FROM = 3;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final Map<UUID, Integer> LAST_LEVEL = new ConcurrentHashMap<>();

    private PackEffects() {
    }

    /** Server, once a tick per player: the walking speed modifier, extra exhaustion once a second, and level changes logged. */
    public static void tick(Player player) {
        int level = Encumbrance.level(player);
        applySlowness(player, level);
        if (player.tickCount % TICKS_PER_SECOND == 0) {
            Encumbrance.settingsOf(level).ifPresent(settings -> player.causeFoodExhaustion(settings.extraExhaustionPerSecond.get().floatValue()));
        }
        Integer lastLevel = LAST_LEVEL.put(player.getUUID(), level);
        if (lastLevel != null && lastLevel != level && ImpactsLog.enabled(InventoryMod.MOD_ID, InventoryLogCategories.PACKS)) {
            LOG.debug(InventoryLogCategories.PACKS, "heavy load changed", "player", player.getGameProfile().getName(), "level", level,
                    "carried", String.format(Locale.ROOT, "%.2f", CarriedWeight.of(player)), "capacity", Encumbrance.capacity(player));
        }
    }

    /** Both sides, every tick: no sprinting or swimming up where the Heavy Load forbids it, and Pull Ups' slower falls. */
    public static void tickMovement(Player player) {
        Encumbrance.settingsOf(Encumbrance.level(player)).ifPresent(settings -> {
            if (!settings.canSprint.get() && player.isSprinting()) {
                player.setSprinting(false);
            }
            if (!settings.canSwimUp.get() && player.isInWater() && player.getDeltaMovement().y > STILL_SINKING) {
                player.setDeltaMovement(player.getDeltaMovement().with(Direction.Axis.Y, STILL_SINKING));
            }
        });
        slowFall(player);
    }

    /** The share of a jump the Heavy Load leaves (1 for a full jump, 0 for none). */
    public static double jumpShare(Player player) {
        return 1.0 - Encumbrance.settingsOf(Encumbrance.level(player)).map(settings -> settings.jumpLoss.get()).orElse(0.0);
    }

    /** The factor fall damage is multiplied by: more under a Heavy Load, less with Pull Ups. */
    public static float fallDamageFactor(Player player) {
        double heavier = 1.0 + Encumbrance.settingsOf(Encumbrance.level(player)).map(settings -> settings.fallDamageBonus.get()).orElse(0.0);
        int pullUps = pullUpsLevel(player);
        InventoryServerConfig.PackEnchantmentSettings settings = InventoryServerConfig.get().packEnchantments;
        double cut = pullUps == 0 ? 0.0 : pullUps >= PULL_UPS_STRONG_FROM ? settings.pullUpsHighFallDamageCut.get() : settings.pullUpsLowFallDamageCut.get();
        return (float) (heavier * (1.0 - cut));
    }

    private static void applySlowness(Player player, int level) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }
        double kept = 1.0;
        if (Encumbrance.isTracked(player)) {
            for (WornOn place : WornOn.values()) {
                kept *= 1.0 - PackWeights.slownessOf(WornSlots.get(player, place));
            }
            kept *= 1.0 - Encumbrance.settingsOf(level).map(settings -> settings.slowness.get()).orElse(0.0);
        }
        double amount = kept - 1.0;
        AttributeModifier current = movementSpeed.getModifier(SLOWNESS_ID);
        boolean isUpToDate = amount == 0.0 ? current == null : current != null && Math.abs(current.getAmount() - amount) < SAME_AMOUNT;
        if (isUpToDate) {
            return;
        }
        movementSpeed.removeModifier(SLOWNESS_ID);
        if (amount != 0.0) {
            movementSpeed.addTransientModifier(new AttributeModifier(SLOWNESS_ID, SLOWNESS_NAME, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    // Pull Ups takes a share of gravity away while falling: always at I and II, unless sneaking from III.
    private static void slowFall(Player player) {
        int pullUps = pullUpsLevel(player);
        boolean isFalling = player.getDeltaMovement().y < 0 && !player.onGround() && !player.isInWater() && !player.getAbilities().flying
                && !player.isFallFlying();
        if (pullUps == 0 || !isFalling) {
            return;
        }
        InventoryServerConfig.PackEnchantmentSettings settings = InventoryServerConfig.get().packEnchantments;
        boolean isStrong = pullUps >= PULL_UPS_STRONG_FROM;
        if (isStrong && player.isShiftKeyDown()) {
            return;
        }
        double slowing = isStrong ? settings.pullUpsHighFallSlowing.get() : settings.pullUpsLowFallSlowing.get();
        player.setDeltaMovement(player.getDeltaMovement().add(0.0, GRAVITY_PER_TICK * slowing, 0.0));
    }

    // The strongest Pull Ups among the worn packs.
    private static int pullUpsLevel(Player player) {
        int strongest = 0;
        for (WornOn place : WornOn.values()) {
            strongest = Math.max(strongest, PackEnchantments.level(WornSlots.get(player, place), PackEnchantments.Kind.PULL_UPS));
        }
        return strongest;
    }

    /** Forgets a player who left. */
    public static void forget(Player player) {
        LAST_LEVEL.remove(player.getUUID());
    }
}
