package com.impact.realisticinventory.lock;

import com.impact.realisticinventory.inventory.InventoryLayout;

/**
 * Where the punch cutter screen puts things: the pattern slot and under it the iron slot on the left, the five pins (each with a raise and a lower
 * button) in the middle, the cut piece on the right, the Key and Lock buttons under the pins, and the player's pockets
 * and hands below, where the inventory screen has them. Both the menu and the screen use these numbers.
 */
public final class PunchCutterLayout {
    public static final int SCREEN_WIDTH = 176;
    public static final int SLOT_SPACING = 18;
    public static final int TITLE_Y = 6;
    public static final int INPUT_X = 14;
    public static final int RESULT_X = 146;
    public static final int PIECE_Y = 40;
    /** The pattern slot, above the iron: a cut Key or Lock there sets the pins. */
    public static final int PATTERN_Y = 18;
    public static final int FIRST_PIN_X = 40;
    public static final int PIN_SPACING = 20;
    public static final int RAISE_BUTTON_Y = 18;
    public static final int DEPTH_Y = 38;
    public static final int LOWER_BUTTON_Y = 50;
    public static final int PIN_BUTTON_SIZE = 12;
    public static final int CUT_BUTTONS_Y = 68;
    public static final int CUT_BUTTON_WIDTH = 46;
    public static final int CUT_BUTTON_HEIGHT = 16;
    public static final int KEY_BUTTON_X = 40;
    public static final int LOCK_BUTTON_X = 90;
    private static final int POCKETS_LEFT = 71;
    private static final int POCKETS_TOP = 94;
    private static final int HANDS_BELOW_POCKETS = 4;
    private static final int BOTTOM_MARGIN = 7;

    private PunchCutterLayout() {
    }

    public static int pinX(int pin) {
        return FIRST_PIN_X + pin * PIN_SPACING;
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
