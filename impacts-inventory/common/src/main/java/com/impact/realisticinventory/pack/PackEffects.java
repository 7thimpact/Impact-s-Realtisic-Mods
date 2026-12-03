package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.lib.hold.WorkMotions;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.encumbrance.EncumbranceState;
import com.impact.realisticinventory.encumbrance.PackWeights;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
 * lightened by Feathering) and by the encumbrance state, in one modifier. Each state also multiplies exhaustion (so hunger
 * and thirst drain faster, through {@code PlayerExhaustionMixin}) and fall damage, stops sprinting and swimming where it
 * says so, and caps jumps; Pull Ups slows falls. Lib shows each state's lean on the player. Movement runs on both sides,
 * so the client predicts the same motion.
 */
public final class PackEffects {
    private static final UUID SLOWNESS_ID = UUID.fromString("7d0f2b8e-3c5a-4e61-9b1f-5a8c2d4e6f10");
    private static final String SLOWNESS_NAME = "impactsinventory:pack_slowness";
    private static final ResourceLocation MOTION_SOURCE = ResourceIds.of(InventoryMod.MOD_ID, "encumbrance");
    // Vanilla's jump (0.42 blocks a tick upward) peaks about 1.2522 blocks up; height grows with the square of the speed.
    private static final double VANILLA_JUMP_HEIGHT_BLOCKS = 1.2522;
    private static final double GRAVITY_PER_TICK = 0.08;
    private static final double STILL_SINKING = -0.02;
    private static final double SAME_AMOUNT = 1.0E-6;
    private static final int PULL_UPS_STRONG_FROM = 3;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);
    private static final Map<UUID, EncumbranceState> LAST_STATE = new ConcurrentHashMap<>();

    private PackEffects() {
    }

    /** Server, once a tick per player: the walking speed modifier, the lean Lib shows, and state changes logged. */
    public static void tick(Player player) {
        EncumbranceState state = Encumbrance.state(player);
        applySlowness(player, state);
        if (player instanceof ServerPlayer serverPlayer) {
            WorkMotions.show(serverPlayer, MOTION_SOURCE, state.motion);
        }
        EncumbranceState lastState = LAST_STATE.put(player.getUUID(), state);
        if (lastState != null && lastState != state && ImpactsLog.enabled(InventoryMod.MOD_ID, InventoryLogCategories.ENCUMBRANCE)) {
            LOG.debug(InventoryLogCategories.ENCUMBRANCE, "encumbrance changed", "player", player.getGameProfile().getName(),
                    "from", lastState.serializedName(), "to", state.serializedName(),
                    "carried", String.format(Locale.ROOT, "%.2f", CarriedWeight.of(player)), "capacity", Encumbrance.capacity(player));
        }
    }

    /** The factor exhaustion is multiplied by: more the heavier the load. */
    public static float exhaustionFactor(Player player) {
        return Encumbrance.settingsOf(player).map(settings -> settings.exhaustionMultiplier.get().floatValue()).orElse(1.0F);
    }

    /** Both sides, every tick: no sprinting or swimming where the state forbids it (you sink), and Pull Ups' slower falls. */
    public static void tickMovement(Player player) {
        Encumbrance.settingsOf(player).ifPresent(settings -> {
            if (!settings.canSprint.get() && player.isSprinting()) {
                player.setSprinting(false);
            }
            if (!settings.canSwim.get()) {
                sink(player);
            }
        });
        slowFall(player);
        sinkWhileGliding(player);
    }

    // Gliding past the weight limit: the further past it, the faster the glide sinks, with no steps between states.
    private static void sinkWhileGliding(Player player) {
        if (!player.isFallFlying() || !Encumbrance.isTracked(player)) {
            return;
        }
        double excessWeight = CarriedWeight.of(player) - Encumbrance.capacity(player);
        if (excessWeight <= 0.0) {
            return;
        }
        double extraSinking = excessWeight * InventoryServerConfig.get().encumbrance.elytraGravityPerExcessWeight.get();
        player.setDeltaMovement(player.getDeltaMovement().add(0.0, -extraSinking, 0.0));
    }

    /** The share of a jump's upward speed the state leaves, so the jump peaks at its {@code jumpHeightBlocks}. */
    public static double jumpShare(Player player) {
        double heightBlocks = Encumbrance.settingsOf(player).map(settings -> settings.jumpHeightBlocks.get()).orElse(VANILLA_JUMP_HEIGHT_BLOCKS);
        return Math.min(1.0, Math.sqrt(heightBlocks / VANILLA_JUMP_HEIGHT_BLOCKS));
    }

    /** The factor fall damage is multiplied by: more the heavier the load, less with Pull Ups. */
    public static float fallDamageFactor(Player player) {
        double heavier = Encumbrance.settingsOf(player).map(settings -> settings.fallDamageMultiplier.get()).orElse(1.0);
        int pullUps = pullUpsLevel(player);
        InventoryServerConfig.PackEnchantmentSettings settings = InventoryServerConfig.get().packEnchantments;
        double cut = pullUps == 0 ? 0.0 : pullUps >= PULL_UPS_STRONG_FROM ? settings.pullUpsHighFallDamageCut.get() : settings.pullUpsLowFallDamageCut.get();
        return (float) (heavier * (1.0 - cut));
    }

    // Too heavy to swim: no swimming pose, and never upward through water.
    private static void sink(Player player) {
        if (player.isSwimming()) {
            player.setSwimming(false);
        }
        if (player.isInWater() && player.getDeltaMovement().y > STILL_SINKING) {
            player.setDeltaMovement(player.getDeltaMovement().with(Direction.Axis.Y, STILL_SINKING));
        }
    }

    private static void applySlowness(Player player, EncumbranceState state) {
        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return;
        }
        double kept = 1.0;
        if (Encumbrance.isTracked(player)) {
            for (WornOn place : WornOn.values()) {
                kept *= 1.0 - PackWeights.slownessOf(WornSlots.get(player, place));
            }
            kept *= 1.0 - state.settings().map(settings -> settings.slowness.get()).orElse(0.0);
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
        LAST_STATE.remove(player.getUUID());
    }
}
