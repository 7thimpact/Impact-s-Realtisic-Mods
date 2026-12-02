package com.impact.realisticvitality.thirst;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.lib.water.WaterVessels;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Filling a bottle or a container from another mod's water vessel through Lib (Food's campfire bucket): one bottle's
 * worth at a time, purified while Lib says the vessel boils, otherwise unclean.
 */
public final class VesselFilling {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private VesselFilling() {
    }

    /** A click on a block with a glass bottle or container. PASS unless the block is a vessel that can give water now. */
    public static InteractionResult tryFill(Level level, BlockPos position, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean takesWater = held.is(Items.GLASS_BOTTLE) || WaterContainers.containerOf(held).isPresent();
        if (!takesWater || !WaterVessels.canFillBottle(level, position)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        WaterPurity purity = WaterSources.cauldronPurity(level, position);
        Optional<ItemStack> filled = filledVersion(held, purity);
        if (filled.isEmpty() || !WaterVessels.takeBottle(level, position)) {
            return InteractionResult.PASS;
        }
        player.setItemInHand(hand, held.is(Items.GLASS_BOTTLE) ? ItemUtils.createFilledResult(held, player, filled.get()) : filled.get());
        level.playSound(null, position, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        LOG.debug(VitalityLogCategories.PURITY, "filled from vessel", "player", player.getScoreboardName(), "grade", purity.serializedName);
        return InteractionResult.CONSUME;
    }

    // A glass bottle becomes a bottle of the vessel's water; a container gains one drink, if it has room and holds water.
    private static Optional<ItemStack> filledVersion(ItemStack held, WaterPurity purity) {
        if (held.is(Items.GLASS_BOTTLE)) {
            return Optional.of(WaterGrades.bottle(purity));
        }
        WaterContainer container = WaterContainers.containerOf(held).orElseThrow();
        ContainerContents contents = ContainerContents.read(held);
        if (contents.drinks() >= WaterContainers.capacity(container)) {
            return Optional.empty();
        }
        return contents.withWater(1, purity, false, false).map(more -> {
            ItemStack filled = held.copy();
            more.writeTo(filled);
            return filled;
        });
    }
}
