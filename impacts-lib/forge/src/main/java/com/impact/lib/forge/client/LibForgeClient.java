package com.impact.lib.forge.client;

import com.impact.lib.client.HoldProgressRenderer;
import com.impact.lib.client.TemperatureReadingsClient;
import com.impact.lib.forge.client.animation.PlayerAnimatorHoldMotions;
import com.impact.lib.grinding.BowlLook;
import com.impact.lib.grinding.Grinding;
import com.impact.lib.merging.StackMerging;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

/** Lib's client side on Forge: the hold-to-use progress bar, and playerAnimator arm motions when that mod is installed. */
public final class LibForgeClient {
    private static final String PLAYER_ANIMATOR_MOD_ID = "playeranimator";
    private static final String HOLD_PROGRESS_OVERLAY = "hold_progress";
    private static final String CONTAINER_READING_OVERLAY = "container_temperature";
    private static final String HELD_READING_OVERLAY = "held_temperature";

    private LibForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(LibForgeClient::onRegisterOverlays);
        modEventBus.addListener(LibForgeClient::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(LibForgeClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(LibForgeClient::onContainerForeground);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, LibForgeClient::onItemTooltip);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            TemperatureReadingsClient.tick();
            Minecraft client = Minecraft.getInstance();
            if (client.level != null) {
                StackMerging.updateGameTime(client.level.getGameTime());
            }
        }
    }

    private static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        TemperatureReadingsClient.renderScreenReading(event.getGuiGraphics(), screen.getMenu().containerId, screen.getXSize());
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        TemperatureReadingsClient.appendTooltip(event.getItemStack(), event.getToolTip());
    }

    private static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), HOLD_PROGRESS_OVERLAY,
                (gui, graphics, partialTick, screenWidth, screenHeight) -> HoldProgressRenderer.render(graphics, screenWidth, screenHeight));
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), CONTAINER_READING_OVERLAY,
                (gui, graphics, partialTick, screenWidth, screenHeight) -> TemperatureReadingsClient.renderLookReading(graphics, screenWidth, screenHeight));
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), HELD_READING_OVERLAY,
                (gui, graphics, partialTick, screenWidth, screenHeight) -> TemperatureReadingsClient.renderHeldReading(graphics, screenWidth, screenHeight));
    }

    // The playerAnimator class is only touched when that mod is present, so Lib never needs it.
    // The grinder bowls pick their model by what they hold.
    private static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded(PLAYER_ANIMATOR_MOD_ID)) {
            PlayerAnimatorHoldMotions.register();
        }
        event.enqueueWork(() -> {
            for (Item bowl : List.of(Grinding.woodenBowl(), Grinding.stoneBowl())) {
                ItemProperties.register(bowl, BowlLook.PROPERTY, (stack, level, entity, seed) -> BowlLook.of(stack).propertyValue());
            }
        });
    }
}
