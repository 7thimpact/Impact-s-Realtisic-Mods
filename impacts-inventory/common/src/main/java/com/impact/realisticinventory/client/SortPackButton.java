package com.impact.realisticinventory.client;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.lang.InventoryTranslations;
import com.impact.realisticinventory.network.InventoryNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** The small button at the top right of the pack screen that sorts the pack (merging partial stacks). */
final class SortPackButton extends Button {
    static final int WIDTH = 12;
    static final int HEIGHT = 10;
    private static final ResourceLocation ICON_TEXTURE = ResourceIds.of(InventoryMod.MOD_ID, "textures/gui/sort_pack.png");
    private static final int ICON_SIZE = 8;

    SortPackButton(int x, int y) {
        super(x, y, WIDTH, HEIGHT, Component.empty(), button -> InventoryNetwork.requestSortPack(), DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable(InventoryTranslations.SORT_PACK_BUTTON)));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        int iconLeft = getX() + (WIDTH - ICON_SIZE) / 2;
        int iconTop = getY() + (HEIGHT - ICON_SIZE) / 2;
        graphics.blit(ICON_TEXTURE, iconLeft, iconTop, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
    }
}
