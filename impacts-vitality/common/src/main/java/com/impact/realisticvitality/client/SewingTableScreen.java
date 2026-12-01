package com.impact.realisticvitality.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticvitality.lang.VitalityTranslations;
import com.impact.realisticvitality.sewing.SewingTableMenu;
import com.impact.realisticvitality.temperature.Insulation;
import com.impact.realisticvitality.temperature.Insulations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The Sewing Table's screen, built from pieces of vanilla's textures: the three inputs, an arrow, the result, and the
 * armor's warmth and cooling before and after.
 */
public final class SewingTableScreen extends AbstractContainerScreen<SewingTableMenu> {
    private static final ResourceLocation INVENTORY_TEXTURE = AbstractContainerScreen.INVENTORY_LOCATION;
    private static final ResourceLocation FURNACE_TEXTURE = ResourceIds.of("minecraft", "textures/gui/container/furnace.png");
    private static final int SCREEN_WIDTH = 176;
    private static final int SCREEN_HEIGHT = 166;
    private static final int TEXTURE_SIZE = 256;
    // Rows of vanilla's inventory texture: the top edge, a blank panel row, and the player's inventory down to the bottom edge.
    private static final int TOP_EDGE_HEIGHT = 7;
    private static final int BLANK_ROW_V = 80;
    private static final int PLAYER_PART_V = 83;
    private static final int SLOT_FRAME_U = 7;
    private static final int SLOT_FRAME_V = 83;
    private static final int SLOT_FRAME_SIZE = 18;
    // The furnace's empty progress arrow.
    private static final int ARROW_U = 79;
    private static final int ARROW_V = 34;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 17;
    private static final int ARROW_X = 85;
    private static final int RESULT_FRAME_OVERHANG = 5;
    private static final int PANEL_DARK = 0xFF373737;
    private static final int PANEL_LIGHT = 0xFFFFFFFF;
    private static final int SLOT_COLOR = 0xFF8B8B8B;
    private static final int LABEL_COLOR = 0x404040;
    private static final int BETTER_COLOR = 0x1E6B9E;
    private static final int WORSE_COLOR = 0xA02020;
    private static final int WARMTH_LINE_Y = 20;
    private static final int COOLING_LINE_Y = 31;
    private static final int TEXT_LEFT = 8;

    public SewingTableScreen(SewingTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = SCREEN_WIDTH;
        imageHeight = SCREEN_HEIGHT;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(INVENTORY_TEXTURE, leftPos, topPos, 0, 0, SCREEN_WIDTH, TOP_EDGE_HEIGHT);
        graphics.blit(INVENTORY_TEXTURE, leftPos, topPos + TOP_EDGE_HEIGHT, SCREEN_WIDTH, PLAYER_PART_V - TOP_EDGE_HEIGHT, 0, BLANK_ROW_V,
                SCREEN_WIDTH, 1, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(INVENTORY_TEXTURE, leftPos, topPos + PLAYER_PART_V, 0, PLAYER_PART_V, SCREEN_WIDTH, SCREEN_HEIGHT - PLAYER_PART_V);
        for (int input : new int[] {SewingTableMenu.ARMOR_X, SewingTableMenu.MATERIAL_X, SewingTableMenu.THREAD_X}) {
            graphics.blit(INVENTORY_TEXTURE, leftPos + input - 1, topPos + SewingTableMenu.SLOTS_Y - 1, SLOT_FRAME_U, SLOT_FRAME_V,
                    SLOT_FRAME_SIZE, SLOT_FRAME_SIZE);
        }
        graphics.blit(FURNACE_TEXTURE, leftPos + ARROW_X, topPos + SewingTableMenu.SLOTS_Y, ARROW_U, ARROW_V, ARROW_WIDTH, ARROW_HEIGHT);
        drawResultFrame(graphics);
    }

    // A big sunken frame like the crafting table's result slot.
    private void drawResultFrame(GuiGraphics graphics) {
        int left = leftPos + SewingTableMenu.RESULT_X - RESULT_FRAME_OVERHANG;
        int top = topPos + SewingTableMenu.SLOTS_Y - RESULT_FRAME_OVERHANG;
        int size = SewingTableMenu.SLOT_SIZE - 2 + 2 * RESULT_FRAME_OVERHANG;
        graphics.fill(left, top, left + size, top + size, PANEL_LIGHT);
        graphics.fill(left, top, left + size - 1, top + size - 1, PANEL_DARK);
        graphics.fill(left + 1, top + 1, left + size - 1, top + size - 1, SLOT_COLOR);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        ItemStack armor = menu.getSlot(SewingTableMenu.ARMOR_SLOT).getItem();
        if (armor.isEmpty()) {
            graphics.drawString(font, Component.translatable(VitalityTranslations.SEWING_HINT), TEXT_LEFT, WARMTH_LINE_Y, LABEL_COLOR, false);
            return;
        }
        ItemStack result = menu.getSlot(SewingTableMenu.RESULT_SLOT).getItem();
        Insulation before = Insulations.ofArmorPiece(armor);
        Insulation after = result.isEmpty() ? before : Insulations.ofArmorPiece(result);
        drawComparison(graphics, VitalityTranslations.SEWING_WARMTH, before.warmth(), after.warmth(), WARMTH_LINE_Y);
        drawComparison(graphics, VitalityTranslations.SEWING_COOLING, before.cooling(), after.cooling(), COOLING_LINE_Y);
    }

    private void drawComparison(GuiGraphics graphics, String key, double before, double after, int y) {
        int color = after > before ? BETTER_COLOR : after < before ? WORSE_COLOR : LABEL_COLOR;
        Component line = Component.translatable(key, points(before), points(after));
        graphics.drawString(font, line, TEXT_LEFT, y, color, false);
    }

    // "3", or "2.5" for a fraction.
    private static String points(double amount) {
        return amount == Math.rint(amount) ? Long.toString(Math.round(amount)) : Double.toString(amount);
    }
}
