package com.impact.realisticvitality.air;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityCommonConfig;
import com.impact.realisticvitality.config.VitalityGear;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.AirLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.player.LookTarget;
import com.impact.realisticvitality.registry.VitalityItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** A glass bottle used in Thin Air's good (green) air, aimed at nothing, bottles it. */
public final class AirBottling {
    private static final double DRAGONS_BREATH_REACH_BLOCKS = 2.0;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private AirBottling() {
    }

    /** PASS unless the bottle bottles air. */
    public static InteractionResult tryBottleAir(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.GLASS_BOTTLE) || !VitalityCommonConfig.get().isOn(VitalityGear.BOTTLED_AIR)) {
            return InteractionResult.PASS;
        }
        boolean isGoodAir = VitalityLinks.air().qualityAt(level, player.getEyePosition()) == AirLink.Quality.GREEN;
        // Aimed at a block (a beehive that isn't full) or a fluid, or beside the dragon's breath, the bottle does what vanilla's does.
        boolean isAimedAtNothing = LookTarget.isAimedAtNothing(level, player, ClipContext.Fluid.ANY);
        if (!isGoodAir || !isAimedAtNothing || isNearDragonsBreath(level, player)) {
            return InteractionResult.PASS;
        }
        level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.6F, 1.6F);
        if (!level.isClientSide) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(VitalityItems.bottledAir())));
            LOG.debug(VitalityLogCategories.GEAR, "air bottled", "player", player.getScoreboardName());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // Vanilla's glass bottle looks for the dragon's breath this far around the player.
    private static boolean isNearDragonsBreath(Level level, Player player) {
        AABB reach = player.getBoundingBox().inflate(DRAGONS_BREATH_REACH_BLOCKS);
        return !level.getEntitiesOfClass(AreaEffectCloud.class, reach, cloud -> cloud.isAlive() && cloud.getOwner() instanceof EnderDragon).isEmpty();
    }
}
