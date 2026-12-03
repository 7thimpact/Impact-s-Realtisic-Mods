package com.impact.realisticfood.raw;

import com.impact.lib.ResourceIds;
import com.impact.lib.config.KeyValueEntries;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticfood.FoodMod;
import com.impact.realisticfood.advancement.FoodTriggers;
import com.impact.realisticfood.config.FoodFeature;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.debug.FoodLogCategories;
import com.impact.realisticfood.registry.FoodTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Eating dangerously raw food ({@code #impactsfood:dangerously_raw}) or always unsafe food
 * ({@code #impactsfood:always_unsafe}, cooked or not) gives Hunger and Nausea, then {@code rawFood.randomEffectCount}
 * (2) of Poison, Weakness and Slowness, picked at random. {@code rawFood.chance} (1.0, with per-food chances in
 * {@code rawFood.overrides}) decides whether it happens. Applied once the food is eaten, so vanilla's food values and
 * other mods' food tweaks are untouched.
 */
public final class RawFoodRisk {
    private static final ImpactsLog LOG = ImpactsLog.of(FoodMod.MOD_ID);

    private RawFoodRisk() {
    }

    /** Called when a player finishes eating. True when the food made them sick. */
    public static boolean onEaten(ServerPlayer player, ItemStack eaten) {
        boolean isAlwaysUnsafe = eaten.is(FoodTags.ALWAYS_UNSAFE);
        boolean isDangerouslyRaw = eaten.is(FoodTags.DANGEROUSLY_RAW);
        if (!isAlwaysUnsafe && !isDangerouslyRaw) {
            return false;
        }
        if (isDangerouslyRaw) {
            FoodTriggers.ATE_DANGEROUSLY_RAW.trigger(player);
        }
        if (isAlwaysUnsafe) {
            FoodTriggers.ATE_ALWAYS_UNSAFE.trigger(player);
        }
        if (!FoodFeature.RAW_FOOD_RISK.isOn()) {
            return false;
        }
        FoodServerConfig.RawFoodSettings settings = FoodServerConfig.get().rawFood;
        String foodId = ResourceIds.itemId(eaten.getItem()).toString();
        double chance = KeyValueEntries.findDouble(settings.overrides.get(), foodId).orElse(settings.chance.get());
        float roll = player.getRandom().nextFloat();
        boolean isSick = roll < chance;
        List<String> givenEffects = isSick ? makeSick(player, settings) : List.of();
        LOG.debug(FoodLogCategories.RAW, "unsafe food eaten", "player", player.getGameProfile().getName(), "food", foodId,
                "chance", chance, "roll", roll, "effects", givenEffects);
        return isSick;
    }

    private static List<String> makeSick(ServerPlayer player, FoodServerConfig.RawFoodSettings settings) {
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, settings.durationTicks.get()));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, settings.nauseaTicks.get()));
        List<MobEffect> randomEffects = new ArrayList<>(List.of(MobEffects.POISON, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN));
        Collections.shuffle(randomEffects, new Random(player.getRandom().nextLong()));
        List<MobEffect> picked = randomEffects.subList(0, Math.min(settings.randomEffectCount.get(), randomEffects.size()));
        picked.forEach(effect -> player.addEffect(new MobEffectInstance(effect, settings.randomEffectTicks.get())));
        FoodTriggers.RAW_FOOD_SICKNESS.trigger(player);
        List<String> givenEffects = new ArrayList<>(List.of("hunger", "nausea"));
        picked.forEach(effect -> givenEffects.add(effect.getDescriptionId()));
        return givenEffects;
    }
}
