package com.impact.realisticvitality.forge.client;

import com.impact.realisticvitality.client.PressureGaugeHud;
import com.impact.realisticvitality.client.StrawHatBrim;
import com.impact.realisticvitality.client.VitalityTooltips;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.network.VitalityNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.lwjgl.glfw.GLFW;

/** Vitality's client-only hooks on Forge. Loaded only on the physical client. */
public final class VitalityForgeClient {
    private static final String PRESSURE_GAUGE_OVERLAY = "pressure_gauge";
    private static final KeyMapping SIP_PACK_KEY = new KeyMapping(VitalityTranslations.SIP_PACK_KEY, KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, VitalityTranslations.KEY_CATEGORY);

    private VitalityForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(VitalityForgeClient::onRegisterOverlays);
        modEventBus.addListener(VitalityForgeClient::onRegisterKeys);
        modEventBus.addListener(VitalityForgeClient::onRegisterLayerDefinitions);
        modEventBus.addListener(VitalityForgeClient::onAddLayers);
        MinecraftForge.EVENT_BUS.addListener(VitalityForgeClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(VitalityForgeClient::onItemTooltip);
    }

    private static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(StrawHatBrim.LAYER, StrawHatBrim::createLayer);
    }

    // The Straw Hat's brim on both player skins.
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            if (event.getPlayerSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new StrawHatBrim<>(renderer, event.getEntityModels()));
            }
        }
    }

    private static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), PRESSURE_GAUGE_OVERLAY, (gui, graphics, partialTick, screenWidth, screenHeight) -> {
            if (!gui.getMinecraft().options.hideGui && gui.shouldDrawSurvivalElements()) {
                gui.setupOverlayRenderState(true, false);
                PressureGaugeHud.render(graphics, screenWidth, screenHeight);
            }
        });
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(SIP_PACK_KEY);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (SIP_PACK_KEY.consumeClick()) {
            VitalityNetwork.sendPackSip();
        }
    }

    private static void onItemTooltip(ItemTooltipEvent event) {
        VitalityTooltips.addLines(event.getItemStack(), event.getToolTip());
    }
}
