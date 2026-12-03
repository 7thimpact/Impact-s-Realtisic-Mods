package com.impact.lib.forge;

import com.impact.lib.gloves.Gloves;
import com.impact.lib.merging.StackMerging;
import com.impact.lib.temperature.CarriedItemTemperatures;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;

/** Forge's events for Lib's item and container temperatures. */
final class LibTemperatureEvents {
    private LibTemperatureEvents() {
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onContainerOpened);
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onContainerClosed);
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(LibTemperatureEvents::onBlockBroken);
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            CarriedItemTemperatures.tick(player);
            ContainerTemperatureHooks.onPlayerTick(player);
            Gloves.onPlayerTick(player);
        }
    }

    // Stack merge rules compare against the time now (Food's freshness labels).
    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            StackMerging.updateGameTime(event.getServer().overworld().getGameTime());
        }
    }

    private static void onContainerOpened(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ContainerTemperatureHooks.onMenuOpened(player, event.getContainer());
        }
    }

    private static void onContainerClosed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ContainerTemperatureHooks.onMenuClosed(player, event.getContainer());
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (ContainerTemperatureHooks.tryAttachThermometer(player, event.getPos(), event.getItemStack())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ContainerTemperatureHooks.onBlockBroken(level, event.getPos());
        }
    }
}
