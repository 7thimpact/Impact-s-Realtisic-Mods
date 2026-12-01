package com.impact.realisticfood.spoiling;

import com.impact.lib.ResourceIds;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** Eating Stale or Spoiling food can give Hunger ({@code spoiling.staleSicknessChance}, {@code spoilingSicknessChance}). */
public final class SpoiledFoodSickness {
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);

    private SpoiledFoodSickness() {
    }

    /** Called when a player finishes eating. True when the food made them sick. */
    public static boolean onEaten(ServerPlayer player, ItemStack eaten) {
        if (!FoodFeature.SPOILING.isOn()) {
            return false;
        }
        Optional<Double> shareLeft = Spoiling.shareLeft(eaten, player.level().getGameTime());
        if (shareLeft.isEmpty()) {
            return false;
        }
        Freshness freshness = Freshness.of(shareLeft.get());
        FoodServerConfig.SpoilingSettings settings = FoodServerConfig.get().spoiling;
        double chance = switch (freshness) {
            case FRESH -> 0.0;
            case STALE -> settings.staleSicknessChance.get();
            case SPOILING, SPOILED -> settings.spoilingSicknessChance.get();
        };
        float roll = player.getRandom().nextFloat();
        boolean isSick = roll < chance;
        if (isSick) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, settings.sicknessTicks.get()));
        }
        if (chance > 0.0) {
            LOG.debug(FoodLogCategories.SPOILING, "old food eaten", "player", player.getScoreboardName(), "food", ResourceIds.itemId(eaten.getItem()),
                    "freshness", freshness, "chance", chance, "hunger", isSick);
        }
        return isSick;
    }
}
