package com.impact.lib.client;

import com.impact.lib.config.LibClientConfig;
import com.impact.lib.hud.HudBounds;
import com.impact.lib.hud.HudLayout;
import com.impact.lib.lang.LibTranslations;
import com.impact.lib.temperature.ContainerTemperatureHooks;
import com.impact.lib.temperature.ItemTemperatures;
import com.impact.lib.temperature.TemperatureReadings;
import com.impact.lib.temperature.TemperatureUnit;
import com.impact.lib.temperature.TemperatureWord;
import com.impact.lib.weight.ItemWeights;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * The client side of temperature readings: the open container's word or exact reading in its screen, the exact
 * reading of a looked-at container with a Thermometer under the crosshair, the main-hand item's temperature next to
 * the hotbar while a Thermometer is in the off hand, and the temperature word on items' tooltips.
 */
public final class TemperatureReadingsClient {
    private static final int LOOK_REQUEST_INTERVAL_TICKS = 20;
    private static final int LOOK_READING_LIFETIME_TICKS = 50;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int SCREEN_TEXT_COLOR = 0x404040;
    private static final int SCREEN_MARGIN = 8;
    private static final int SCREEN_TOP = 6;
    private static final int CROSSHAIR_GAP = 10;
    private static final int HOTBAR_GAP = 6;

    private static volatile Optional<TemperatureReadings.ScreenReading> screenReading = Optional.empty();
    private static volatile Optional<TemperatureReadings.LookReading> lookReading = Optional.empty();
    private static volatile long lookReadingTick;
    private static volatile BlockPos lookedAt;
    private static volatile long lastRequestTick;

    private TemperatureReadingsClient() {
    }

    public static void onScreenReading(TemperatureReadings.ScreenReading reading) {
        screenReading = Optional.of(reading);
    }

    public static void onLookReading(TemperatureReadings.LookReading reading) {
        lookReading = Optional.of(reading);
        lookReadingTick = clientTick();
    }

    /** Every client tick: asks the server about the looked-at block entity once a second, and at once when the target changes. */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            lookedAt = null;
            return;
        }
        BlockPos position = hit.getBlockPos();
        if (minecraft.level.getBlockEntity(position) == null) {
            lookedAt = null;
            return;
        }
        long now = clientTick();
        boolean isNewTarget = !position.equals(lookedAt);
        if (isNewTarget || now - lastRequestTick >= LOOK_REQUEST_INTERVAL_TICKS) {
            lookedAt = position.immutable();
            lastRequestTick = now;
            TemperatureReadings.requestLookReading(position);
        }
    }

    /** The exact reading under the crosshair while looking at a container with a Thermometer. */
    public static void renderLookReading(GuiGraphics graphics, int screenWidth, int screenHeight) {
        Optional<TemperatureReadings.LookReading> reading = lookReading;
        boolean isFresh = clientTick() - lookReadingTick <= LOOK_READING_LIFETIME_TICKS;
        if (reading.isEmpty() || !isFresh || lookedAt == null || !reading.get().position().equals(lookedAt)) {
            return;
        }
        OptionalDouble fahrenheit = reading.get().fahrenheit();
        if (fahrenheit.isEmpty()) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        String text = units().format(fahrenheit.getAsDouble());
        graphics.drawString(font, text, (screenWidth - font.width(text)) / 2, screenHeight / 2 + CROSSHAIR_GAP, TEXT_COLOR, true);
    }

    /** In a container's screen (drawn from the panel's top left): the container's word, or its exact reading. */
    public static void renderScreenReading(GuiGraphics graphics, int containerId, int panelWidth) {
        Optional<TemperatureReadings.ScreenReading> reading = screenReading;
        if (reading.isEmpty() || reading.get().containerId() != containerId) {
            return;
        }
        double fahrenheit = reading.get().fahrenheit();
        Component text = reading.get().isExact()
                ? Component.literal(units().format(fahrenheit))
                : Component.translatable(TemperatureWord.of(fahrenheit).translationKey());
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, text, panelWidth - SCREEN_MARGIN - font.width(text), SCREEN_TOP, SCREEN_TEXT_COLOR, false);
    }

    /** Next to the hotbar: the main-hand item's temperature while a Thermometer is in the off hand. */
    public static void renderHeldReading(GuiGraphics graphics, int screenWidth, int screenHeight) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !LibClientConfig.get().temperature.isHeldReadingShown.get() || !player.getOffhandItem().is(ContainerTemperatureHooks.THERMOMETERS)) {
            return;
        }
        OptionalInt fahrenheit = ItemTemperatures.get(player.getMainHandItem());
        if (fahrenheit.isEmpty()) {
            return;
        }
        HudBounds hotbar = HudLayout.hotbarBounds(screenWidth, screenHeight);
        Font font = Minecraft.getInstance().font;
        String text = units().format(fahrenheit.getAsInt());
        int top = hotbar.top() + (hotbar.height() - font.lineHeight) / 2 + 1;
        graphics.drawString(font, text, hotbar.left() + hotbar.width() + HOTBAR_GAP, top, TEXT_COLOR, true);
    }

    /** The temperature word an item with its own temperature shows on its tooltip, and its weight if the client config asks. */
    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        OptionalInt fahrenheit = ItemTemperatures.get(stack);
        if (fahrenheit.isPresent()) {
            tooltip.add(Math.min(1, tooltip.size()), TemperatureWord.of(fahrenheit.getAsInt()).text());
        }
        if (LibClientConfig.get().temperature.isWeightTooltipShown.get() && !stack.isEmpty()) {
            String weight = String.format(Locale.ROOT, "%.2f", ItemWeights.of(stack));
            tooltip.add(Component.translatable(LibTranslations.WEIGHT_TOOLTIP, weight).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static TemperatureUnit units() {
        return LibClientConfig.get().temperature.units.get();
    }

    private static long clientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level == null ? 0 : minecraft.level.getGameTime();
    }
}
