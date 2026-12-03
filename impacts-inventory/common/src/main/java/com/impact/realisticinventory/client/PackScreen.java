package com.impact.realisticinventory.client;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.inventory.InventoryLayout;
import com.impact.realisticinventory.pack.PackMenu;
import com.impact.realisticinventory.pack.PackMenuLayout;
import com.impact.realisticinventory.pack.PackRows;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

import java.util.Optional;

/**
 * The open packs, laid out like a chest: 9-wide rows, the back pack's first and the chest pack's under a divider
 * naming each when both are worn, scrolling past 6 rows (mouse wheel or the scroll bar). The pockets and hands sit
 * below, with a sort button at the top right. B or N (or the inventory key) closes it.
 */
public final class PackScreen extends AbstractContainerScreen<PackMenu> {
    private static final int LABEL_ABOVE_POCKETS = 11;
    private static final int LABEL_COLOR = 0x404040;
    private static final int DIVIDER_LINE_COLOR = 0xFF8B8B8B;
    private static final int DIVIDER_TEXT_OFFSET = 5;
    private static final int MAIN_HAND_AFTER_POCKETS = InventoryLayout.POCKET_COUNT;
    private static final int SORT_BUTTON_RIGHT_MARGIN = 7;
    private static final int SORT_BUTTON_TOP = 4;
    private static final int TRACK_INSET = 1;
    private static final int THUMB_HEIGHT = 15;
    private static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int PANEL_LIGHT = 0xFFFFFFFF;
    private static final int PANEL_DARK = 0xFF555555;
    private static final int TRACK_COLOR = 0xFF8B8B8B;
    private static final int THUMB_COLOR = 0xFFDBDBDB;
    private static final int WEIGHT_RIGHT_MARGIN = 8;
    private static final int WEIGHT_LABEL_GAP = 4;
    private static final int SCROLL_STRIP_WIDTH = PackMenuLayout.SCROLL_BAR_WIDTH + 4;
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    private boolean isDraggingThumb;
    private Optional<Integer> weightIconLeft = Optional.empty();

    public PackScreen(PackMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = menu.layout().screenWidth();
        imageHeight = menu.layout().screenHeight();
        titleLabelY = PackMenuLayout.TITLE_Y;
        inventoryLabelY = menu.layout().pocketsTop() - LABEL_ABOVE_POCKETS;
    }

    @Override
    protected void init() {
        super.init();
        int chestRight = leftPos + imageWidth - (menu.rows().isScrollable() ? PackMenuLayout.SCROLL_BAR_WIDTH : 0);
        addRenderableWidget(new SortPackButton(chestRight - SORT_BUTTON_RIGHT_MARGIN - SortPackButton.WIDTH, topPos + SORT_BUTTON_TOP));
        LOG.debug(InventoryLogCategories.SCREEN, "pack screen opened", "packs", menu.sections().size(), "rows", menu.rows().rowCount());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        renderWeightTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        GuiTexturePieces.drawEmptyPanel(graphics, leftPos, topPos, imageHeight);
        if (menu.rows().isScrollable()) {
            drawScrollBar(graphics);
        }
        menu.slots.stream().filter(Slot::isActive).forEach(slot -> GuiTexturePieces.drawSlotFrame(graphics, leftPos + slot.x, topPos + slot.y));
        Slot mainHand = menu.slots.get(menu.viewSlotCount() + MAIN_HAND_AFTER_POCKETS);
        GuiTexturePieces.drawActiveHandFrame(graphics, leftPos + mainHand.x, topPos + mainHand.y);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        if (minecraft != null && minecraft.player != null) {
            renderWeight(graphics, minecraft.player);
        }
        drawDividers(graphics);
    }

    // Right of the inventory label: the icon and its text, or the icon alone (text on hover) when the text would run into the label.
    private void renderWeight(GuiGraphics graphics, Player player) {
        int chestWidth = imageWidth - (menu.rows().isScrollable() ? PackMenuLayout.SCROLL_BAR_WIDTH : 0);
        int labelRight = inventoryLabelX + font.width(playerInventoryTitle) + WEIGHT_LABEL_GAP;
        int readoutLeft = chestWidth - WEIGHT_RIGHT_MARGIN - WeightReadout.widthInScreen(font, player);
        if (readoutLeft >= labelRight) {
            WeightReadout.renderInScreen(graphics, font, player, readoutLeft, inventoryLabelY);
            weightIconLeft = Optional.empty();
            return;
        }
        int iconLeft = chestWidth - WEIGHT_RIGHT_MARGIN - WeightReadout.ICON_SIZE;
        WeightReadout.renderIconInScreen(graphics, player, iconLeft, inventoryLabelY);
        weightIconLeft = Optional.of(iconLeft);
    }

    private void renderWeightTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (weightIconLeft.isEmpty() || minecraft == null || minecraft.player == null) {
            return;
        }
        int iconLeft = leftPos + weightIconLeft.get();
        int iconTop = topPos + inventoryLabelY;
        boolean isOverIcon = mouseX >= iconLeft && mouseX < iconLeft + WeightReadout.ICON_SIZE && mouseY >= iconTop && mouseY < iconTop + WeightReadout.ICON_SIZE;
        if (isOverIcon) {
            WeightReadout.hoverText(minecraft.player).ifPresent(text -> graphics.renderTooltip(font, text, mouseX, mouseY));
        }
    }

    // Each pack's name on its divider row, over a thin line.
    private void drawDividers(GuiGraphics graphics) {
        PackRows rows = menu.rows();
        for (int viewRow = 0; viewRow < rows.visibleRows(); viewRow++) {
            PackRows.Row row = rows.row(menu.view().scroll() + viewRow);
            if (!row.isDivider()) {
                continue;
            }
            int rowTop = PackMenuLayout.PACK_TOP + viewRow * PackMenuLayout.SLOT_SPACING;
            Component name = menu.sections().get(row.section()).name();
            graphics.drawString(font, name, PackMenuLayout.PACK_LEFT, rowTop + DIVIDER_TEXT_OFFSET, LABEL_COLOR, false);
            int lineLeft = PackMenuLayout.PACK_LEFT + font.width(name) + 4;
            int lineRight = PackMenuLayout.PACK_LEFT + PackRows.COLUMNS * PackMenuLayout.SLOT_SPACING - 2;
            int lineY = rowTop + DIVIDER_TEXT_OFFSET + font.lineHeight / 2;
            graphics.fill(lineLeft, lineY, lineRight, lineY + 1, DIVIDER_LINE_COLOR);
        }
    }

    // A strip on the right of the chest rows: a sunken track and a raised thumb at the scroll position.
    private void drawScrollBar(GuiGraphics graphics) {
        int stripLeft = leftPos + menu.layout().scrollBarX();
        int stripTop = topPos + PackMenuLayout.PACK_TOP - 4;
        int stripBottom = topPos + PackMenuLayout.PACK_TOP + menu.layout().packRowsHeight() + 4;
        drawRaisedBox(graphics, stripLeft, stripTop, stripLeft + SCROLL_STRIP_WIDTH, stripBottom, PANEL_COLOR);
        int trackLeft = trackLeft();
        graphics.fill(trackLeft, trackTop(), trackLeft + trackWidth(), trackBottom(), TRACK_COLOR);
        int thumbTop = thumbTop();
        drawRaisedBox(graphics, trackLeft + TRACK_INSET, thumbTop, trackLeft + trackWidth() - TRACK_INSET, thumbTop + THUMB_HEIGHT, THUMB_COLOR);
    }

    private static void drawRaisedBox(GuiGraphics graphics, int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, bottom, PANEL_DARK);
        graphics.fill(left, top, right - 1, bottom - 1, PANEL_LIGHT);
        graphics.fill(left + 1, top + 1, right - 1, bottom - 1, color);
    }

    private int trackLeft() {
        return leftPos + menu.layout().scrollBarX() + 3;
    }

    private int trackWidth() {
        return SCROLL_STRIP_WIDTH - 6;
    }

    private int trackTop() {
        return topPos + PackMenuLayout.PACK_TOP - 1;
    }

    private int trackBottom() {
        return topPos + PackMenuLayout.PACK_TOP + menu.layout().packRowsHeight() + 1;
    }

    private int thumbTop() {
        int travel = trackBottom() - trackTop() - THUMB_HEIGHT;
        int maximumScroll = Math.max(1, menu.rows().maximumScroll());
        return trackTop() + travel * menu.view().scroll() / maximumScroll;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!menu.rows().isScrollable() || delta == 0.0) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        scrollTo(menu.view().scroll() - (int) Math.signum(delta));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (menu.rows().isScrollable() && isOverTrack(mouseX, mouseY)) {
            isDraggingThumb = true;
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDraggingThumb) {
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDraggingThumb = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isOverTrack(double mouseX, double mouseY) {
        return mouseX >= trackLeft() && mouseX < trackLeft() + trackWidth() && mouseY >= trackTop() && mouseY < trackBottom();
    }

    private void scrollToMouse(double mouseY) {
        float share = (float) (mouseY - trackTop() - THUMB_HEIGHT / 2.0) / (trackBottom() - trackTop() - THUMB_HEIGHT);
        scrollTo(Math.round(Mth.clamp(share, 0.0F, 1.0F) * menu.rows().maximumScroll()));
    }

    // Scrolls here at once and tells the server (as a menu button click), so both show the same pack slots.
    private void scrollTo(int row) {
        int target = Mth.clamp(row, 0, menu.rows().maximumScroll());
        if (target == menu.view().scroll() || minecraft == null || minecraft.gameMode == null) {
            return;
        }
        menu.view().scrollTo(target);
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, target);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (InventoryKeys.placeOpenedBy(keyCode, scanCode).isPresent()) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
