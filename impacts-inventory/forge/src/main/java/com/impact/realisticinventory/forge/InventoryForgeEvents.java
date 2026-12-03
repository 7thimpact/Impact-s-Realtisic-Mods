package com.impact.realisticinventory.forge;

import com.impact.realisticinventory.advancement.AchievementChecks;
import com.impact.realisticinventory.advancement.EncumbranceAchievements;
import com.impact.realisticinventory.cart.CartEntity;
import com.impact.realisticinventory.encumbrance.DeathlyLoad;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.hotbar.HandRefill;
import com.impact.realisticinventory.hotbar.HandSwitch;
import com.impact.realisticinventory.hotbar.PocketSwap;
import com.impact.realisticinventory.inventory.InventoryLocks;
import com.impact.realisticinventory.inventory.LockedSlotOverflow;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.lock.KeyedChestBlock;
import com.impact.realisticinventory.pack.PackEffects;
import com.impact.realisticinventory.pack.PlacedPacks;
import com.impact.realisticinventory.pack.RetiredPacks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSwapItemsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Connects Inventory's game logic to Forge's game events. */
final class InventoryForgeEvents {
    private InventoryForgeEvents() {
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onSwapHands);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onItemTossed);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onLivingHurt);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onPlayerMovementTick);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onJump);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onFall);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onLoggedOut);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onLivingDamage);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onSleepInBed);
        MinecraftForge.EVENT_BUS.addListener(InventoryForgeEvents::onBreakBlock);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, InventoryForgeEvents::onInteractWithCart);
    }

    /**
     * A cart answers every right-click itself, wherever it's aimed at, before Carry On (which would lift it on an
     * empty-handed sneak-right-click, the gesture that opens it) or anything else sees the click.
     */
    private static void onInteractWithCart(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof CartEntity cart) {
            event.setCancellationResult(cart.interact(event.getEntity(), event.getHand()));
            event.setCanceled(true);
        }
    }

    /** A locked Keyed Chest can't be broken, or taken by mods that ask first (Carry On), without its key. */
    private static void onBreakBlock(BlockEvent.BreakEvent event) {
        if (KeyedChestBlock.isGuardedFrom(event.getPlayer(), event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    /** Both sides: Heavy Loads and Pull Ups change how the player moves, so the client predicts it too. */
    private static void onPlayerMovementTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            PackEffects.tickMovement(event.player);
        }
    }

    private static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        double share = PackEffects.jumpShare(player);
        if (share < 1.0) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, motion.y * share, motion.z);
        }
    }

    private static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            event.setDamageMultiplier(event.getDamageMultiplier() * PackEffects.fallDamageFactor(player));
        }
    }

    // Final fall damage, after armor and Pull Ups: for "Gravity knows your name".
    private static void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().is(DamageTypeTags.IS_FALL)) {
            EncumbranceAchievements.onFallDamage(player, event.getAmount());
        }
    }

    /** Nobody sleeps while encumbered (and trying counts for "You'll break it you know"). */
    private static void onSleepInBed(PlayerSleepInBedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        EncumbranceAchievements.onTriedToSleep(player);
        if (Encumbrance.isTooHeavyToSleep(player)) {
            event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
            player.displayClientMessage(Component.translatable(InventoryTranslations.TOO_HEAVY_TO_SLEEP), true);
        }
    }

    private static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PackEffects.forget(event.getEntity());
        if (event.getEntity() instanceof ServerPlayer player) {
            DeathlyLoad.forget(player);
            PocketSwap.forget(player);
            EncumbranceAchievements.forget(player);
        }
    }

    /** Vanilla's swap-hands key (F, or the scroll wheel) swaps the hands; Inventory counts the swap. */
    private static void onSwapHands(LivingSwapItemsEvent.Hands event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HandSwitch.onHandsSwapped(player);
        }
    }

    private static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            AchievementChecks.onPlayerHurtEntity(player, event.getEntity());
        }
    }

    /**
     * Sneak-right-click on a placed pack with an empty main hand picks it up. Vanilla skips blocks while sneaking with
     * anything in either hand, so this runs before it.
     */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        boolean isMainHand = event.getHand() == InteractionHand.MAIN_HAND;
        if (isMainHand && PlacedPacks.pickUp(event.getEntity(), event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            LockedSlotOverflow.tick(player);
            PackEffects.tick(player);
            if (DeathlyLoad.tick(player)) {
                EncumbranceAchievements.onHurtByLoad(player);
            }
            RetiredPacks.convertWorn(player);
            EncumbranceAchievements.tick(player);
            HandRefill.tick(player);
            PocketSwap.tick(player);
            AchievementChecks.checkPockets(player);
        }
    }

    private static void onItemTossed(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            HandRefill.onItemTossed(player);
            EncumbranceAchievements.onItemTossed(player, event.getEntity().getItem());
        }
    }
}
