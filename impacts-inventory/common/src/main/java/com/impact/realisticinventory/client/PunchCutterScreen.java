package com.impact.realisticinventory.client;

import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.lock.KeyCuts;
import com.impact.realisticinventory.lock.PunchCutterLayout;
import com.impact.realisticinventory.lock.PunchCutterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The Iron Punch Cutter's screen: the pattern slot (a cut Key or Lock sets the pins), the iron slot, five pins each with a raise (+) and lower (-) button and its depth
 * between them, the cut piece's slot, the Key and Lock buttons, and the player's pockets and hands. Each button sends a
 * menu button click; the server changes the pins and the client sees them through the menu's synced data.
 */
public final class PunchCutterScreen extends AbstractContainerScreen<PunchCutterMenu> {
    private static final int LABEL_COLOR = 0x404040;
    private static final int DEPTH_COLOR = 0x202020;
    private static final int PIN_TRACK_COLOR = 0xFF8B8B8B;
    private static final int PIN_CUT_COLOR = 0xFF3A3A3A;
    private static final int PIN_TRACK_WIDTH = 4;
    private static final int PIN_TRACK_TOP = 31;
    private static final int PIN_TRACK_HEIGHT = 18;
    private static final int MAIN_HAND_AFTER_POCKETS = 4;
    private static final Component RAISE = Component.literal("+");
    private static final Component LOWER = Component.literal("-");

    public PunchCutterScreen(PunchCutterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = PunchCutterLayout.SCREEN_WIDTH;
        imageHeight = PunchCutterLayout.screenHeight();
        titleLabelY = PunchCutterLayout.TITLE_Y;
        inventoryLabelY = PunchCutterLayout.pocketY(0) - 11;
    }

    @Override
    protected void init() {
        super.init();
        for (int pin = 0; pin < KeyCuts.PIN_COUNT; pin++) {
            int buttonLeft = leftPos + PunchCutterLayout.pinX(pin);
            addPinButton(RAISE, buttonLeft, topPos + PunchCutterLayout.RAISE_BUTTON_Y, pin);
            addPinButton(LOWER, buttonLeft, topPos + PunchCutterLayout.LOWER_BUTTON_Y, PunchCutterMenu.FIRST_LOWER_BUTTON + pin);
        }
        InventoryServerConfig.LockSettings costs = InventoryServerConfig.get().locks;
        addCutButton(InventoryTranslations.CUT_KEY_BUTTON, PunchCutterLayout.KEY_BUTTON_X, PunchCutterMenu.CUT_KEY_BUTTON,
                costs.keyIronCost.get(), costs.keyLevelCost.get());
        addCutButton(InventoryTranslations.CUT_LOCK_BUTTON, PunchCutterLayout.LOCK_BUTTON_X, PunchCutterMenu.CUT_LOCK_BUTTON,
                costs.lockIronCost.get(), costs.lockLevelCost.get());
    }

    private void addPinButton(Component label, int left, int top, int buttonId) {
        addRenderableWidget(Button.builder(label, button -> click(buttonId))
                .bounds(left, top, PunchCutterLayout.PIN_BUTTON_SIZE, PunchCutterLayout.PIN_BUTTON_SIZE).build());
    }

    // Each cut button tells what it costs, like an enchanting table's offers.
    private void addCutButton(String labelKey, int left, int buttonId, int ironCost, int levelCost) {
        addRenderableWidget(Button.builder(Component.translatable(labelKey), button -> click(buttonId))
                .tooltip(Tooltip.create(Component.translatable(InventoryTranslations.CUT_COST_TOOLTIP, ironCost, levelCost)))
                .bounds(leftPos + left, topPos + PunchCutterLayout.CUT_BUTTONS_Y, PunchCutterLayout.CUT_BUTTON_WIDTH, PunchCutterLayout.CUT_BUTTON_HEIGHT)
                .build());
    }

    private void click(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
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
        Slot mainHand = menu.slots.get(PunchCutterMenu.CUTTER_SLOT_COUNT + MAIN_HAND_AFTER_POCKETS);
        GuiTexturePieces.drawActiveHandFrame(graphics, leftPos + mainHand.x, topPos + mainHand.y);
    }

    // Each pin's depth as a number beside a little track that fills as the cut deepens.
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        for (int pin = 0; pin < KeyCuts.PIN_COUNT; pin++) {
            int pinLeft = PunchCutterLayout.pinX(pin);
            int depth = menu.depth(pin);
            String depthText = Integer.toString(depth);
            graphics.drawString(font, depthText, pinLeft + 1, PunchCutterLayout.DEPTH_Y - font.lineHeight / 2, DEPTH_COLOR, false);
            int trackLeft = pinLeft + PunchCutterLayout.PIN_BUTTON_SIZE - PIN_TRACK_WIDTH;
            graphics.fill(trackLeft, PIN_TRACK_TOP, trackLeft + PIN_TRACK_WIDTH, PIN_TRACK_TOP + PIN_TRACK_HEIGHT, PIN_TRACK_COLOR);
            int cutHeight = PIN_TRACK_HEIGHT * depth / KeyCuts.DEEPEST_CUT;
            graphics.fill(trackLeft, PIN_TRACK_TOP, trackLeft + PIN_TRACK_WIDTH, PIN_TRACK_TOP + cutHeight, PIN_CUT_COLOR);
        }
    }
}
