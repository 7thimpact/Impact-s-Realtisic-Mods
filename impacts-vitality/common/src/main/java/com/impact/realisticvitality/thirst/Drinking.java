package com.impact.realisticvitality.thirst;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.advancement.VitalityAchievements;
import com.impact.realisticvitality.advancement.VitalityTriggers;
import com.impact.realisticvitality.config.VitalityServerConfig;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.ThirstLink;
import com.impact.realisticvitality.link.VitalityLinks;
import com.impact.realisticvitality.player.VitalityExemptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * What drinking water does on top of Thirst Was Taken 2, by Vitality's grade: Decent water quenches less, Dirty and
 * Filthy water can make you throw up. Thirst Was Taken 2's own bottles go through its drink event; Vitality's own
 * containers drink here, with a bottle's points for their purity and Vitality's own sickness roll.
 */
public final class Drinking {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    /** Salt water costs this much thirst exhaustion, as it does from Thirst Was Taken 2's bottles. */
    private static final float SALT_WATER_EXHAUSTION = 8.0F;
    private static final int SALT_WATER_NAUSEA_TICKS = 100;

    private Drinking() {
    }

    /** Thirst Was Taken 2's drink event: changes what its water gives by Vitality's grade, or cancels it on throwing up. */
    public static Optional<ThirstLink.DrinkPoints> onWaterDrunk(Player player, ItemStack drunk, ThirstLink.DrinkPoints points) {
        if (!(player instanceof ServerPlayer serverPlayer) || VitalityExemptions.isExempt(player)) {
            return Optional.of(points);
        }
        Optional<WaterPurity> grade = WaterGrades.of(drunk);
        if (grade.isEmpty()) {
            return Optional.of(points);
        }
        boolean hasThrownUp = grade.get().hasSoot() && Vomiting.roll(serverPlayer, grade.get());
        afterDrink(serverPlayer, grade.get(), hasThrownUp, drunk.getItem().toString());
        return hasThrownUp ? Optional.empty() : Optional.of(gradedPoints(points, grade.get()));
    }

    /** One drink of water from one of Vitality's containers. */
    public static void drinkWater(ServerPlayer player, WaterPurity grade, String source) {
        if (VitalityExemptions.isExempt(player)) {
            return;
        }
        ThirstLink thirst = VitalityLinks.thirst();
        boolean hasThrownUp = grade.hasSoot() && Vomiting.roll(player, grade);
        if (!hasThrownUp) {
            ThirstLink.DrinkPoints points = gradedPoints(thirst.bottlePoints(Math.max(0, WaterGrades.thirstPurity(grade))), grade);
            thirst.drink(player, points.thirst(), points.quenched());
            applySickness(player, grade);
        }
        afterDrink(player, grade, hasThrownUp, source);
    }

    private static ThirstLink.DrinkPoints gradedPoints(ThirstLink.DrinkPoints points, WaterPurity grade) {
        if (grade != WaterPurity.DECENT) {
            return points;
        }
        double factor = VitalityServerConfig.get().purity.decentQuenchedFactor.get();
        return new ThirstLink.DrinkPoints(points.thirst(), (int) Math.floor(points.quenched() * factor));
    }

    // Salt water dries you out; unsafe water can give food poisoning.
    private static void applySickness(ServerPlayer player, WaterPurity grade) {
        if (grade == WaterPurity.SALT) {
            VitalityLinks.thirst().addExhaustion(player, SALT_WATER_EXHAUSTION);
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, SALT_WATER_NAUSEA_TICKS));
            return;
        }
        VitalityServerConfig.PuritySettings settings = VitalityServerConfig.get().purity;
        double chance = PurityChances.of(settings.sicknessChances.get(), grade);
        if (settings.sicknessTicks.get() > 0 && player.getRandom().nextDouble() < chance) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, settings.sicknessTicks.get()));
        }
    }

    private static void afterDrink(ServerPlayer player, WaterPurity grade, boolean hasThrownUp, String source) {
        VitalityTriggers.DRANK.trigger(player, Map.of(
                "water", VitalityTriggers.TRUE,
                "purity", grade.serializedName,
                "threw_up", VitalityTriggers.fact(hasThrownUp)));
        VitalityAchievements.onDrink(player);
        LOG.debug(VitalityLogCategories.DRINK, "drink", "player", player.getScoreboardName(), "from", source,
                "grade", grade.serializedName, "threwUp", hasThrownUp);
    }
}
