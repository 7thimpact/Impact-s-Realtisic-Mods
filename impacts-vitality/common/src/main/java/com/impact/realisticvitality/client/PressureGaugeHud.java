package com.impact.realisticvitality.client;

import com.impact.realisticvitality.air.TankAir;
import com.impact.realisticvitality.config.VitalityClientConfig;
import com.impact.realisticvitality.player.CarriedItems;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The Pressure Gauge's dial: with a gauge carried (or worn as a charm), the fullest tank's PSI beside the hotbar, on the
 * side away from the off-hand slot. Green at or above its rating, yellow past half, red below.
 */
public final class PressureGaugeHud {
    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int OFFHAND_SLOT_WIDTH = 29;
    private static final int GAP = 6;
    private static final int ICON_SIZE = 16;
    private static final int TEXT_GAP = 2;
    private static final int BOTTOM_OFFSET = 19;
    private static final int TEXT_DROP = 4;
    private static final int FULL_COLOR = 0x55FF55;
    private static final int HALF_COLOR = 0xFFFF55;
    private static final int LOW_COLOR = 0xFF5555;

    private PressureGaugeHud() {
    }

    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !VitalityClientConfig.get().display.isPressureGaugeShown.get()
                || !CarriedItems.isCarried(player, VitalityItems.pressureGauge())) {
            return;
        }
        Optional<TankAir.TankReading> reading = TankAir.fullestTank(player);
        if (reading.isEmpty()) {
            return;
        }
        boolean isOffhandOnRight = player.getMainArm() == HumanoidArm.LEFT && !player.getOffhandItem().isEmpty();
        int left = screenWidth / 2 + HOTBAR_HALF_WIDTH + GAP + (isOffhandOnRight ? OFFHAND_SLOT_WIDTH : 0);
        int top = screenHeight - BOTTOM_OFFSET;
        graphics.renderItem(new ItemStack(VitalityItems.pressureGauge()), left, top);
        String psi = String.valueOf(reading.get().pressure());
        graphics.drawString(Minecraft.getInstance().font, psi, left + ICON_SIZE + TEXT_GAP, top + TEXT_DROP, colorOf(reading.get()), true);
    }

    private static int colorOf(TankAir.TankReading reading) {
        double share = (double) reading.pressure() / reading.rating();
        if (share >= 1.0) {
            return FULL_COLOR;
        }
        return share >= 0.5 ? HALF_COLOR : LOW_COLOR;
    }
}
