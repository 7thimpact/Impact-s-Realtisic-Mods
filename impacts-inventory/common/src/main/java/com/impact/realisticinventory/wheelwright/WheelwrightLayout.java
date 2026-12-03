package com.impact.realisticinventory.wheelwright;

import com.impact.realisticinventory.inventory.InventoryLayout;

/**
 * Where the Wheelwright's Bench screen puts things: the 3x3 grid on the left and the result on the right, where a
 * crafting table has them, and the player's pockets and hands below, where the inventory screen has them. Both the menu
 * and the screen use these numbers.
 */
public final class WheelwrightLayout {
    public static final int SCREEN_WIDTH = 176;
    public static final int SLOT_SPACING = 18;
    public static final int TITLE_Y = 6;
    public static final int GRID_SIZE = 3;
    public static final int GRID_LEFT = 30;
    public static final int GRID_TOP = 17;
    public static final int RESULT_X = 124;
    public static final int RESULT_Y = 35;
    public static final int ARROW_X = 90;
    public static final int ARROW_Y = 35;
    public static final int POCKETS_LEFT = 71;
    public static final int POCKETS_TOP = 86;
    private static final int HANDS_BELOW_POCKETS = 4;
    private static final int BOTTOM_MARGIN = 7;

    private WheelwrightLayout() {
    }

    public static int gridX(int column) {
        return GRID_LEFT + column * SLOT_SPACING;
    }

    public static int gridY(int row) {
        return GRID_TOP + row * SLOT_SPACING;
    }

    public static int pocketX(int column) {
        return POCKETS_LEFT + column * SLOT_SPACING;
    }

    public static int pocketY(int row) {
        return POCKETS_TOP + row * SLOT_SPACING;
    }

    public static int handsTop() {
        return POCKETS_TOP + InventoryLayout.POCKET_ROWS * SLOT_SPACING + HANDS_BELOW_POCKETS;
    }

    public static int offHandX() {
        return POCKETS_LEFT;
    }

    public static int mainHandX() {
        return POCKETS_LEFT + SLOT_SPACING;
    }

    public static int screenHeight() {
        return handsTop() + SLOT_SPACING + BOTTOM_MARGIN;
    }
}
