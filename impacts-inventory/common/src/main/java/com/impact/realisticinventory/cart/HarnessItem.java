package com.impact.realisticinventory.cart;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.debug.InventoryLogCategories;
import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Harness: used on a tamed horse (or donkey or mule), it puts the harness on, so the horse can pull a Wagon. Its
 * rider sneak-uses the Wagon with an empty hand to hitch it.
 */
public final class HarnessItem extends Item {
    private static final ImpactsLog LOG = ImpactsLog.of(InventoryMod.MOD_ID);

    public HarnessItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack harness, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AbstractHorse horse) || !horse.isTamed() || Harnesses.isHarnessed(horse)) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Harnesses.setHarnessed(horse, true);
        if (!player.getAbilities().instabuild) {
            harness.shrink(1);
        }
        player.level().playSound(null, horse.blockPosition(), SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.8F, 1.0F);
        LOG.debug(InventoryLogCategories.CARTS, "horse harnessed", "player", player.getScoreboardName(), "horse", horse.getUUID());
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(InventoryTranslations.HARNESS_TOOLTIP).withStyle(ChatFormatting.GRAY));
    }
}
