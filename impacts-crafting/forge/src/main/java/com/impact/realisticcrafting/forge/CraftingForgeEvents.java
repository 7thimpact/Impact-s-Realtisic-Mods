package com.impact.realisticcrafting.forge;

import com.impact.realisticcrafting.bed.BedLayering;
import com.impact.realisticcrafting.breaking.HandBreaking;
import com.impact.realisticcrafting.loot.PebbleDrops;
import com.impact.realisticcrafting.recipe.CraftingRecipeAudit;
import com.impact.realisticcrafting.recipe.Hammering;
import com.impact.realisticcrafting.recipe.RecipeUnlocks;
import com.impact.realisticcrafting.recipe.VanillaRecipeReplacements;
import com.impact.realisticcrafting.registry.CraftingItems;
import com.impact.realisticcrafting.timing.CraftDepthTable;
import com.impact.realisticcrafting.timing.CraftTimers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Crafting's game events on Forge's event bus. */
final class CraftingForgeEvents {
    private CraftingForgeEvents() {
    }

    static void register() {
        // Last, so a break another mod cancels never drops a pebble.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, CraftingForgeEvents::onBlockBroken);
        // First, so every other listener (Crafting's own tables included) and every player sees the final recipe set.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CraftingForgeEvents::onServerStartedFirst);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CraftingForgeEvents::onDatapackSyncFirst);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onDatapackSync);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onBlockRightClicked);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onBreakSpeed);
        MinecraftForge.EVENT_BUS.addListener(CraftingForgeEvents::onPlayerLoggedOut);
    }

    // Replaced vanilla recipes that a recipe mod (KubeJS) loaded anyway come out before anything reads the recipes.
    private static void onServerStartedFirst(ServerStartedEvent event) {
        VanillaRecipeReplacements.removeReplacedFrom(event.getServer().getRecipeManager());
    }

    // Runs before the recipes are sent to players after a reload.
    private static void onDatapackSyncFirst(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            VanillaRecipeReplacements.removeReplacedFrom(event.getPlayerList().getServer().getRecipeManager());
        }
    }

    // The depth table, other mods' loose items and the recipe audit follow the live recipes: at start and after every /reload.
    private static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        CraftDepthTable.rebuild(server.getRecipeManager(), server.registryAccess());
        Hammering.registerHoldActions(server.getRecipeManager());
        RecipeUnlocks.rebuild(server.getRecipeManager());
        CraftingRecipeAudit.logAudit(server.getResourceManager(), server.getRecipeManager(), server.registryAccess());
    }

    // A player joining gets the recipes synced too; only a reload (no player) changes them.
    private static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            return;
        }
        MinecraftServer server = event.getPlayerList().getServer();
        CraftDepthTable.rebuild(server.getRecipeManager(), server.registryAccess());
        Hammering.registerHoldActions(server.getRecipeManager());
        RecipeUnlocks.rebuild(server.getRecipeManager());
        CraftingRecipeAudit.logAudit(server.getResourceManager(), server.getRecipeManager(), server.registryAccess());
    }

    // A sheet on a finished vanilla bed recolors it, before the bed's own use (sleeping) runs.
    private static void onBlockRightClicked(PlayerInteractEvent.RightClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!(state.getBlock() instanceof BedBlock)) {
            return;
        }
        InteractionResult result = BedLayering.onBedUsed(event.getLevel(), event.getPos(), state, event.getEntity(), event.getHand());
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            CraftTimers.tick(player);
        }
    }

    // Asked every tick a block is being broken, on both sides; the server also counts wood's splinters from it.
    private static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        event.setNewSpeed(HandBreaking.breakSpeed(event.getEntity(), event.getState(), event.getNewSpeed()));
        if (event.getEntity() instanceof ServerPlayer player) {
            HandBreaking.onBreakingTick(player, event.getState());
        }
    }

    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HandBreaking.forget(event.getEntity());
    }

    // Stone broken by hand rolls no loot at all, so its pebble comes from here instead of the loot modifier.
    private static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof Level level)) {
            return;
        }
        if (event.getPlayer() instanceof ServerPlayer player) {
            HandBreaking.onBlockBroken(player, event.getState());
        }
        int pebbles = PebbleDrops.fromHandBreak(event.getState(), event.getPlayer());
        if (pebbles > 0) {
            Block.popResource(level, event.getPos(), PebbleDrops.pebbleFor(event.getState(), pebbles));
        }
    }
}
