package com.impact.realisticinventory.client;

import com.impact.lib.hud.HudBounds;
import com.impact.lib.hud.HudLayout;
import com.impact.realisticinventory.config.InventoryCommonConfig;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.encumbrance.EncumbranceState;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Optional;

/**
 * How encumbered the player is, on screen: a kettlebell icon colored by the state (an empty outline when unencumbered).
 * Players get the icon alone; in creative mode, or with the common setting {@code encumbrance.debugText}, the state's
 * name and the carried weight show beside it. The icon sits left of the hands on the HUD while encumbered, and in the
 * inventory and pack screens always.
 */
public final class WeightReadout {
    public static final int ICON_SIZE = 9;
    private static final int ICON_GAP = 4;
    private static final int TEXT_GAP = 2;
    private static final int OUTLINE_COLOR = 0xFF202020;
    private static final int EMPTY_COLOR = 0xFF8B8B8B;
    private static final int SCREEN_TEXT_COLOR = 0x404040;
    private static final int HUD_TEXT_COLOR = 0xFFFFFF;

    private WeightReadout() {
    }

    /** HUD: the icon left of the hands while encumbered (and its text in creative or with debug text on). */
    public static void renderOnHud(GuiGraphics graphics, int screenWidth, int screenHeight) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean isTextShown = isTextShown(player);
        EncumbranceState state = isTextShown ? Encumbrance.potentialState(player) : Encumbrance.state(player);
        if (state == EncumbranceState.NONE) {
            return;
        }
        HudBounds hands = HudLayout.hotbarBounds(screenWidth, screenHeight);
        Font font = Minecraft.getInstance().font;
        int iconTop = hands.top() + (hands.height() - ICON_SIZE) / 2;
        int iconLeft = hands.left() - ICON_GAP - ICON_SIZE;
        drawKettlebell(graphics, iconLeft, iconTop, state);
        if (isTextShown) {
            Component text = text(player, state);
            graphics.drawString(font, text, iconLeft - TEXT_GAP - font.width(text), iconTop + 1, HUD_TEXT_COLOR, true);
        }
    }

    /** In a screen: the icon at the given position, and its text to the right when shown. Returns the width drawn. */
    public static int renderInScreen(GuiGraphics graphics, Font font, Player player, int x, int y) {
        EncumbranceState state = Encumbrance.potentialState(player);
        drawKettlebell(graphics, x, y, state);
        if (!isTextShown(player)) {
            return ICON_SIZE;
        }
        Component text = text(player, state);
        graphics.drawString(font, text, x + ICON_SIZE + TEXT_GAP, y + 1, SCREEN_TEXT_COLOR, false);
        return ICON_SIZE + TEXT_GAP + font.width(text);
    }

    /** In a screen without room for the text: the icon alone. The text is then {@link #hoverText}, shown over the icon. */
    public static void renderIconInScreen(GuiGraphics graphics, Player player, int x, int y) {
        drawKettlebell(graphics, x, y, Encumbrance.potentialState(player));
    }

    /** The text beside the icon, when it's shown at all (creative mode, or debug text on). */
    public static Optional<Component> hoverText(Player player) {
        return isTextShown(player) ? Optional.of(text(player, Encumbrance.potentialState(player))) : Optional.empty();
    }

    /** The width {@link #renderInScreen} will take for this player. */
    public static int widthInScreen(Font font, Player player) {
        if (!isTextShown(player)) {
            return ICON_SIZE;
        }
        return ICON_SIZE + TEXT_GAP + font.width(text(player, Encumbrance.potentialState(player)));
    }

    /** "Over-encumbered 42.0 / 25" (or "Not encumbered 3.1 / 25"). */
    private static Component text(Player player, EncumbranceState state) {
        String carried = String.format(Locale.ROOT, "%.1f", CarriedWeight.of(player));
        String capacity = String.format(Locale.ROOT, "%.0f", Encumbrance.capacity(player));
        return Component.translatable(InventoryTranslations.ENCUMBRANCE_READOUT, Component.translatable(InventoryTranslations.stateName(state)),
                carried, capacity);
    }

    private static boolean isTextShown(Player player) {
        return player.isCreative() || InventoryCommonConfig.get().isEncumbranceTextShown.get();
    }

    // A small kettlebell: a handle loop over a round weight, filled with the state's color.
    private static void drawKettlebell(GuiGraphics graphics, int left, int top, EncumbranceState state) {
        int fill = state == EncumbranceState.NONE ? EMPTY_COLOR : state.iconColor;
        graphics.fill(left + 2, top, left + 7, top + 1, OUTLINE_COLOR);
        graphics.fill(left + 2, top, left + 3, top + 3, OUTLINE_COLOR);
        graphics.fill(left + 6, top, left + 7, top + 3, OUTLINE_COLOR);
        graphics.fill(left + 1, top + 3, left + 8, top + 9, OUTLINE_COLOR);
        graphics.fill(left, top + 4, left + 9, top + 8, OUTLINE_COLOR);
        graphics.fill(left + 2, top + 4, left + 7, top + 8, fill);
        graphics.fill(left + 1, top + 5, left + 8, top + 7, fill);
    }
}
