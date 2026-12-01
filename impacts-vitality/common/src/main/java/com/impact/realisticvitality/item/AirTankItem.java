package com.impact.realisticvitality.item;

import com.impact.realisticvitality.air.AirTank;
import com.impact.realisticvitality.lang.VitalityTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** An Air Tank: its bar shows the air left. It works from anywhere in the inventory, or the back slot, with a Respirator on. */
public final class AirTankItem extends Item {
    private static final int OVER_RATED_COLOR = 0xD03020;
    private static final float FULL_BAR = 13.0F;
    private static final int AIR_COLOR = 0xA0D8F0;

    public final AirTank tank;

    public AirTankItem(AirTank tank, Item.Properties properties) {
        super(properties.stacksTo(1));
        this.tank = tank;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return tank.pressure(stack) != tank.rating();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(FULL_BAR * Mth.clamp((float) tank.pressure(stack) / tank.rating(), 0.0F, 1.0F));
    }

    /** Light blue up to the rating; red once it's pumped past it. */
    @Override
    public int getBarColor(ItemStack stack) {
        return tank.isOverRated(stack) ? OVER_RATED_COLOR : AIR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(VitalityTranslations.TANK_PRESSURE, tank.pressure(stack), tank.rating()).withStyle(ChatFormatting.GRAY));
        if (tank.isOverRated(stack)) {
            tooltip.add(Component.translatable(VitalityTranslations.TANK_OVER_RATED).withStyle(ChatFormatting.RED));
        }
        tooltip.add(Component.translatable(VitalityTranslations.TANK_NEEDS_RESPIRATOR).withStyle(ChatFormatting.BLUE));
    }
}
