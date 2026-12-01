package com.impact.realisticinventory.client;

import com.impact.lib.hud.HudBounds;
import com.impact.lib.hud.HudLayout;
import com.impact.realisticinventory.encumbrance.CarriedWeight;
import com.impact.realisticinventory.encumbrance.Encumbrance;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * The carried weight on screen: a kettlebell left of the hands while carrying a Heavy Load (with its level, colored
 * from yellow to dark red), and "Weight 18.4 / 25" in the inventory and pack screens (red once over the capacity).
 */
public final class WeightReadout {
    private static final int[] LEVEL_COLORS = {0xFFE0C040, 0xFFE08A20, 0xFFD03020, 0xFF801010};
    private static final int ICON_SIZE = 9;
    private static final int ICON_GAP = 4;
    private static final int TEXT_COLOR = 0x404040;
    private static final int OVER_CAPACITY_COLOR = 0xAA2020;
    private static final int HUD_TEXT_COLOR = 0xFFFFFF;

    private WeightReadout() {
    }

    /** HUD: the kettlebell and Heavy Load level, left of the hands, only while encumbered. */
    public static void renderHeavyLoad(GuiGraphics graphics, int screenWidth, int screenHeight) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        int level = Encumbrance.level(player);
        if (level == Encumbrance.UNENCUMBERED) {
            return;
        }
        HudBounds hands = HudLayout.hotbarBounds(screenWidth, screenHeight);
        Font font = Minecraft.getInstance().font;
        String levelText = Integer.toString(level);
        int iconLeft = hands.left() - ICON_GAP - font.width(levelText) - 1 - ICON_SIZE;
        int iconTop = hands.top() + (hands.height() - ICON_SIZE) / 2;
        drawKettlebell(graphics, iconLeft, iconTop, LEVEL_COLORS[Math.min(level, LEVEL_COLORS.length) - 1]);
        graphics.drawString(font, levelText, iconLeft + ICON_SIZE + 1, iconTop + 1, HUD_TEXT_COLOR, true);
    }

    /** In a screen: "Weight 18.4 / 25", from the given position. Returns the text's width. */
    public static int renderInScreen(GuiGraphics graphics, Font font, Player player, int x, int y) {
        Component text = text(player);
        graphics.drawString(font, text, x, y, isOverCapacity(player) ? OVER_CAPACITY_COLOR : TEXT_COLOR, false);
        return font.width(text);
    }

    /** In the inventory screen, beside the pockets: "Weight" over "18.4 / 25". */
    public static void renderBesidePockets(GuiGraphics graphics, Font font, Player player, int x, int y) {
        int color = isOverCapacity(player) ? OVER_CAPACITY_COLOR : TEXT_COLOR;
        graphics.drawString(font, Component.translatable(InventoryTranslations.WEIGHT_LABEL), x, y, TEXT_COLOR, false);
        graphics.drawString(font, carriedOverCapacity(player), x, y + font.lineHeight + 1, color, false);
    }

    /** "Weight 18.4 / 25" for this player. */
    public static Component text(Player player) {
        return Component.translatable(InventoryTranslations.WEIGHT_READOUT, carried(player), capacity(player));
    }

    private static String carriedOverCapacity(Player player) {
        return carried(player) + " / " + capacity(player);
    }

    private static String carried(Player player) {
        return String.format(Locale.ROOT, "%.1f", CarriedWeight.of(player));
    }

    private static String capacity(Player player) {
        return String.format(Locale.ROOT, "%.0f", Encumbrance.capacity(player));
    }

    private static boolean isOverCapacity(Player player) {
        return Encumbrance.isTracked(player) && CarriedWeight.of(player) > Encumbrance.capacity(player);
    }

    // A small kettlebell: a handle loop over a round weight.
    private static void drawKettlebell(GuiGraphics graphics, int left, int top, int color) {
        int outline = 0xFF202020;
        graphics.fill(left + 2, top, left + 7, top + 1, outline);
        graphics.fill(left + 2, top, left + 3, top + 3, outline);
        graphics.fill(left + 6, top, left + 7, top + 3, outline);
        graphics.fill(left + 1, top + 3, left + 8, top + 9, outline);
        graphics.fill(left, top + 4, left + 9, top + 8, outline);
        graphics.fill(left + 2, top + 4, left + 7, top + 8, color);
        graphics.fill(left + 1, top + 5, left + 8, top + 7, color);
    }
}
