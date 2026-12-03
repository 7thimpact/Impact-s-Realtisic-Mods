package com.impact.realisticinventory.pack;

import com.impact.realisticinventory.inventory.InventoryLayout;

/**
 * Where the pack screen puts things. The packs' rows sit at the top like a chest's, 9 slots wide and up to 6 rows
 * tall (with a scroll bar on the right when there are more); the player's pockets and hands sit below them in the
 * same places as in the inventory screen. Both the menu and the screen use these numbers.
 */
public final class PackMenuLayout {
    public static final int SLOT_SPACING = 18;
    public static final int TITLE_Y = 6;
    public static final int PACK_TOP = 18;
    public static final int PACK_LEFT = 8;
    public static final int SCROLL_BAR_WIDTH = 14;
    private static final int CHEST_WIDTH = 176;
    private static final int PLAYER_SECTION_GAP = 14;
    private static final int POCKETS_LEFT = 71;
    private static final int HANDS_LEFT = 71;
    private static final int HANDS_BELOW_POCKETS = 4;
    private static final int BOTTOM_MARGIN = 7;

    private final PackRows rows;

    public PackMenuLayout(PackRows rows) {
        this.rows = rows;
    }

    /** The chest's width, with room for the scroll bar when the packs have more rows than fit. */
    public int screenWidth() {
        return CHEST_WIDTH + (rows.isScrollable() ? SCROLL_BAR_WIDTH : 0);
    }

    public int viewSlotX(int viewSlot) {
        return PACK_LEFT + viewSlot % PackRows.COLUMNS * SLOT_SPACING;
    }

    public int viewSlotY(int viewSlot) {
        return PACK_TOP + viewSlot / PackRows.COLUMNS * SLOT_SPACING;
    }

    public int packRowsHeight() {
        return rows.visibleRows() * SLOT_SPACING;
    }

    /** The scroll bar's left edge, right of the 9th column. */
    public int scrollBarX() {
        return CHEST_WIDTH - 4;
    }

    public int pocketsTop() {
        return PACK_TOP + packRowsHeight() + PLAYER_SECTION_GAP;
    }

    public int pocketX(int column) {
        return POCKETS_LEFT + column * SLOT_SPACING;
    }

    public int pocketY(int row) {
        return pocketsTop() + row * SLOT_SPACING;
    }

    public int handsTop() {
        return pocketsTop() + InventoryLayout.POCKET_ROWS * SLOT_SPACING + HANDS_BELOW_POCKETS;
    }

    /** The off hand sits left of the main hand, as on the HUD. */
    public int offHandX() {
        return HANDS_LEFT;
    }

    public int mainHandX() {
        return HANDS_LEFT + SLOT_SPACING;
    }

    public int screenHeight() {
        return handsTop() + SLOT_SPACING + BOTTOM_MARGIN;
    }
}
