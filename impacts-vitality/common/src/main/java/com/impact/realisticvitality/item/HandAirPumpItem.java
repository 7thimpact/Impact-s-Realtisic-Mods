package com.impact.realisticvitality.item;

import com.impact.lib.client.ExpandableTooltip;
import com.impact.lib.hold.HoldToUse;
import com.impact.realisticvitality.lang.VitalityTranslations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Hand Air Pump, a wooden bellows for the early game: hold right-click with it in the main hand and an Air Tank in
 * the off hand, in good air, and each stroke pumps the tank a little fuller, up to its rating ({@link HandAirPumping}).
 */
public final class HandAirPumpItem extends Item {
    public HandAirPumpItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return HoldToUse.start(level, player, hand);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack pump, int remainingUseTicks) {
        HoldToUse.tick(level, user, pump);
    }

    @Override
    public void releaseUsing(ItemStack pump, Level level, LivingEntity user, int remainingUseTicks) {
        HoldToUse.release(level, user);
    }

    @Override
    public int getUseDuration(ItemStack pump) {
        return HoldToUse.USE_DURATION_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pump) {
        return HoldToUse.USE_ANIMATION;
    }

    @Override
    public void appendHoverText(ItemStack pump, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ExpandableTooltip.create()
                .section(Component.translatable(VitalityTranslations.HAND_PUMP_TITLE), Component.translatable(VitalityTranslations.HAND_PUMP_HOW_TO))
                .appendTo(tooltip);
    }
}
