package com.impact.realisticvitality.thirst;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.VitalityLinks;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Dirty and Filthy water can make you throw up ({@code purity.vomitChances}): the drink is lost, you lose thirst through
 * Thirst Was Taken 2's exhaustion, hunger points and saturation, and feel sick for a while.
 */
public final class Vomiting {
    private static final int PARTICLES = 12;
    private static final double MOUTH_REACH = 0.5;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private Vomiting() {
    }

    /** Rolls the grade's chance; on a hit, the player throws up. Returns whether they did. */
    public static boolean roll(ServerPlayer player, WaterPurity grade) {
        double chance = PurityChances.of(VitalityServerConfig.get().purity.vomitChances.get(), grade);
        if (player.getRandom().nextDouble() >= chance) {
            return false;
        }
        throwUp(player);
        return true;
    }

    public static void throwUp(ServerPlayer player) {
        VitalityServerConfig.PuritySettings settings = VitalityServerConfig.get().purity;
        VitalityLinks.thirst().addExhaustion(player, settings.vomitExhaustion.get().floatValue());
        FoodData food = player.getFoodData();
        food.setFoodLevel(Math.max(0, food.getFoodLevel() - settings.vomitHunger.get()));
        food.setSaturation(0.0F);
        if (settings.vomitNauseaTicks.get() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, settings.vomitNauseaTicks.get()));
        }
        Vec3 mouth = player.getEyePosition().add(player.getLookAngle().scale(MOUTH_REACH));
        player.serverLevel().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ROTTEN_FLESH)),
                mouth.x, mouth.y - 0.2, mouth.z, PARTICLES, 0.1, 0.1, 0.1, 0.05);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0F, 0.5F);
        LOG.debug(VitalityLogCategories.DRINK, "threw up", "player", player.getScoreboardName(), "food", food.getFoodLevel());
    }
}
