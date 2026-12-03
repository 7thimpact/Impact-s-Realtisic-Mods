package com.impact.realisticinventory.client;

import com.impact.realisticinventory.wheelwright.WheelwrightLayout;
import com.impact.realisticinventory.wheelwright.WheelwrightMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The Wheelwright's Bench's screen: a crafting table's grid, arrow and result, with the player's pockets and hands below. */
public final class WheelwrightScreen extends AbstractContainerScreen<WheelwrightMenu> {
    private static final int MAIN_HAND_AFTER_POCKETS = 4;
    private static final int INVENTORY_LABEL_ABOVE_POCKETS = 11;

    public WheelwrightScreen(WheelwrightMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = WheelwrightLayout.SCREEN_WIDTH;
        imageHeight = WheelwrightLayout.screenHeight();
        titleLabelY = WheelwrightLayout.TITLE_Y;
        inventoryLabelY = WheelwrightLayout.pocketY(0) - INVENTORY_LABEL_ABOVE_POCKETS;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        GuiTexturePieces.drawEmptyPanel(graphics, leftPos, topPos, imageHeight);
        menu.slots.forEach(slot -> GuiTexturePieces.drawSlotFrame(graphics, leftPos + slot.x, topPos + slot.y));
        GuiTexturePieces.drawCraftingArrow(graphics, leftPos + WheelwrightLayout.ARROW_X, topPos + WheelwrightLayout.ARROW_Y);
        Slot mainHand = menu.slots.get(WheelwrightMenu.BENCH_SLOT_COUNT + MAIN_HAND_AFTER_POCKETS);
        GuiTexturePieces.drawActiveHandFrame(graphics, leftPos + mainHand.x, topPos + mainHand.y);
    }
}
