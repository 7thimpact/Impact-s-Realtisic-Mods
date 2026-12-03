package com.impact.realisticvitality.forge;

import com.impact.realisticvitality.air.AirBottling;
import com.impact.realisticvitality.air.TankAir;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.player.ConditionMotions;
import com.impact.realisticvitality.player.VitalityExemptions;
import com.impact.realisticvitality.player.VitalityPlayerTicks;
import com.impact.realisticvitality.thirst.VesselFilling;
import com.impact.realisticvitality.thirst.WoodenBuckets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Vitality's game events on Forge's event bus. */
final class VitalityForgeEvents {
    /** Vanilla's air refill per tick out of water. */
    private static final int VANILLA_REFILL_AIR = 4;

    private VitalityForgeEvents() {
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(VitalityForgeEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(VitalityForgeEvents::onPlayerLoggedOut);
        // Last, after Thin Air (through Puzzles Lib) has said whether the player can breathe here.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, VitalityForgeEvents::onLivingBreathe);
        // Early, so no other mod hands out a vanilla water bottle first; other items pass straight through.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, VitalityForgeEvents::onRightClickItem);
        MinecraftForge.EVENT_BUS.addListener(VitalityForgeEvents::onRightClickBlock);
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        // Every tick, not once a second: a hydration-pack sip lasts 32 ticks and would start and stop late otherwise.
        ConditionMotions.update(player, VitalityLinks.temperature());
        VitalityPlayerTicks.tick(player);
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TankAir.forget(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) {
            ConditionMotions.forget(player);
        }
    }

    // Underwater, or where Thin Air's air runs out: a worn hose mask and a tank with air let the player breathe as in good air.
    private static void onLivingBreathe(LivingBreatheEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || VitalityExemptions.isExempt(player)) {
            return;
        }
        boolean isLosingAir = !event.canBreathe() || event.getConsumeAirAmount() > 0 && !event.canRefillAir();
        if (!TankAir.needsTankAir(player, event.canBreathe()) && !isLosingAir || !TankAir.supplyAir(player)) {
            return;
        }
        event.setCanBreathe(true);
        event.setCanRefillAir(true);
        event.setConsumeAirAmount(0);
        event.setRefillAirAmount(Math.max(event.getRefillAirAmount(), VANILLA_REFILL_AIR));
    }

    // A glass bottle aimed at nothing in good air bottles it. Crafting's Water-filled Wooden Bucket aimed at the air is drunk
    // from, or poured over yourself when sneaking.
    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        InteractionResult result = AirBottling.tryBottleAir(event.getLevel(), event.getEntity(), event.getHand());
        if (result == InteractionResult.PASS) {
            result = WoodenBuckets.tryUseAtAir(event.getLevel(), event.getEntity(), event.getHand());
        }
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    // A bottle or container used on another mod's water vessel (Food's campfire bucket) fills from it.
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        InteractionResult filling = VesselFilling.tryFill(event.getLevel(), event.getPos(), event.getEntity(), event.getHand());
        if (filling != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(filling);
        }
    }
}
