package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.encumbrance.PackWeights;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;
import java.util.stream.IntStream;

/**
 * How much a cart slows whoever moves it: a share per strength's worth of weight inside (better wheels carry more),
 * plus the Slowness levels a player pulling a Wagon by hand gets. Applied as one movement speed modifier, which also
 * slows a ridden mob.
 */
public final class CartSlowness {
    private static final UUID SLOWNESS_ID = UUID.fromString("5d4f3c1e-7a2b-4c9d-8e6f-1a2b3c4d5e70");
    private static final String SLOWNESS_NAME = "Impact's cart load";
    private static final double SHARE_PER_SLOWNESS_LEVEL = 0.15;
    private static final double SAME_AMOUNT = 1.0E-6;

    private CartSlowness() {
    }

    /** The weight of everything in a cart's slots, with what's packed inside bags and shulker boxes, as if carried. */
    public static double loadOf(Container contents) {
        return IntStream.range(0, contents.getContainerSize()).mapToDouble(slot -> PackWeights.weightOf(contents.getItem(slot))).sum();
    }

    /** The share of speed a mover loses moving this cart with this load. */
    public static double shareFor(CartKind kind, double load, Entity mover) {
        InventoryServerConfig.CartSettings settings = InventoryServerConfig.get().carts;
        double fromWeight = load / kind.strength() * settings.slownessPerWeight.get();
        boolean isPulledByHand = kind.isPulled && mover instanceof Player;
        double byHand = isPulledByHand ? settings.playerPullSlowness.get() * SHARE_PER_SLOWNESS_LEVEL : 0.0;
        return Math.min(settings.maximumSlowness.get(), fromWeight + byHand);
    }

    /** Sets the mover's speed modifier to this share, touching it only when it changed. */
    public static void apply(Entity mover, double share) {
        AttributeInstance movementSpeed = movementSpeedOf(mover);
        if (movementSpeed == null) {
            return;
        }
        AttributeModifier current = movementSpeed.getModifier(SLOWNESS_ID);
        boolean isUpToDate = share <= 0.0 ? current == null : current != null && Math.abs(current.getAmount() + share) < SAME_AMOUNT;
        if (isUpToDate) {
            return;
        }
        movementSpeed.removeModifier(SLOWNESS_ID);
        if (share > 0.0) {
            movementSpeed.addTransientModifier(new AttributeModifier(SLOWNESS_ID, SLOWNESS_NAME, -share, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    /** Lifts the slowdown once the mover lets go. */
    public static void clear(Entity mover) {
        apply(mover, 0.0);
    }

    private static AttributeInstance movementSpeedOf(Entity mover) {
        return mover instanceof LivingEntity living ? living.getAttribute(Attributes.MOVEMENT_SPEED) : null;
    }
}
