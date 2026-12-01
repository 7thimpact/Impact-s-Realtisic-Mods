package com.impact.realisticcrafting.client;

import com.impact.realisticcrafting.block.TableWear;
import com.impact.realisticcrafting.lang.CraftingTranslations;
import com.impact.realisticcrafting.menu.TieredCraftingMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * A Makeshift Table's screen says how many uses the table has left, under the output slot (the title fills the top):
 * in the labels' gray, and red once the table is falling apart.
 */
public final class TableUsesLabel {
    private static final int LABEL_COLOR = 0x404040;
    private static final int FALLING_APART_COLOR = 0xAA2020;
    private static final int RIGHT_MARGIN = 8;
    // Vanilla's crafting screen: the output slot ends at 57 and the "Inventory" label starts at 72.
    private static final int TOP = 61;

    private TableUsesLabel() {
    }

    /** In the screen's foreground pass, where coordinates are relative to the screen's corner. */
    public static void render(GuiGraphics graphics, Font font, TieredCraftingMenu menu, int screenWidth) {
        int usesLeft = menu.usesLeft();
        Component label = Component.translatable(CraftingTranslations.TABLE_USES_LEFT, usesLeft);
        boolean isFallingApart = TableWear.stageFor(usesLeft, menu.table().maxUses()) == TableWear.FALLING_APART;
        int left = screenWidth - RIGHT_MARGIN - font.width(label);
        graphics.drawString(font, label, left, TOP, isFallingApart ? FALLING_APART_COLOR : LABEL_COLOR, false);
    }
}
