package com.impact.realisticvitality.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.thirst.DrinkValue;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/**
 * Draws {@link WaterDropsTooltip}: a full drop per 2 thirst points and a half drop for an odd one, the thirst HUD's own
 * drops, like AppleSkin's shanks. Thirst a food costs shows as a red number; Hydration as a blue number after the drops.
 */
public final class ClientWaterDropsTooltip implements ClientTooltipComponent {
    private static final ResourceLocation TEXTURE = ResourceIds.of(VitalityMod.MOD_ID, "textures/gui/thirst.png");
    private static final int TEXTURE_SIZE = 32;
    private static final int ICON_SIZE = 9;
    private static final int ICON_SPACING = 9;
    private static final int FULL_U = 9;
    private static final int HALF_U = 18;
    private static final int EMPTY_U = 0;
    private static final int ROW_HEIGHT = 10;
    private static final int TEXT_GAP = 2;
    private static final int MAXIMUM_DROPS = 10;

    private final DrinkValue value;

    public ClientWaterDropsTooltip(WaterDropsTooltip tooltip) {
        this.value = tooltip.value();
    }

    @Override
    public int getHeight() {
        return ROW_HEIGHT;
    }

    @Override
    public int getWidth(Font font) {
        return dropCount() * ICON_SPACING + TEXT_GAP + font.width(suffix());
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        int drops = dropCount();
        int thirst = Math.abs(value.thirst());
        for (int drop = 0; drop < drops; drop++) {
            int left = x + drop * ICON_SPACING;
            graphics.blit(TEXTURE, left, y, EMPTY_U, 0, ICON_SIZE, ICON_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
            boolean isHalf = drop * 2 + 1 == thirst;
            if (value.thirst() > 0) {
                graphics.blit(TEXTURE, left, y, isHalf ? HALF_U : FULL_U, 0, ICON_SIZE, ICON_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
            }
        }
        graphics.drawString(font, suffix(), x + drops * ICON_SPACING + TEXT_GAP, y + 1, 0xFFFFFF, true);
    }

    private int dropCount() {
        return Math.min(MAXIMUM_DROPS, Math.max(1, (Math.abs(value.thirst()) + 1) / 2));
    }

    // "-1" in red for thirst a food costs; "+1.5" in aqua for Hydration.
    private Component suffix() {
        if (value.thirst() < 0) {
            return Component.literal(Integer.toString(value.thirst())).withStyle(ChatFormatting.RED);
        }
        if (value.hydration() > 0.0F) {
            return Component.literal(String.format(Locale.ROOT, "+%.1f", value.hydration())).withStyle(ChatFormatting.AQUA);
        }
        return Component.empty();
    }
}
