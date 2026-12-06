package com.impact.realisticvitality.forge.link;

import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import com.impact.realisticvitality.link.ThirstLink;
import com.thirstwastaken2.api.ThirstApi;
import com.thirstwastaken2.api.ThirstEvents;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * Vitality's link to Thirst Was Taken 2, through its API ({@code ThirstApi}, {@code ThirstEvents}). Salt water bottles,
 * a purity's quenched share, grading water at a position and a drink's sickness aren't in the API, so those come from its
 * public purity class. That class has no compatibility promise: if an update changes the two calls Vitality can do
 * without, they are logged once and Vitality falls back to its own grading and sickness instead of crashing.
 */
public final class ThirstWasTaken2Link implements ThirstLink {
    private static final int THIRST_INDEX = 0;
    private static final int QUENCHED_INDEX = 1;
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);

    private volatile boolean isSamplingBroken;
    private volatile boolean isSicknessBroken;

    @Override
    public boolean isThirsty(Player player) {
        return ThirstApi.isEnabled(player);
    }

    @Override
    public void drink(Player player, int thirst, int quenched) {
        ThirstApi.drink(player, thirst, quenched);
    }

    @Override
    public void addExhaustion(Player player, float amount) {
        ThirstApi.addExhaustion(player, amount);
    }

    @Override
    public int purity(ItemStack stack) {
        return ThirstApi.purity(stack);
    }

    @Override
    public boolean isSaltWater(ItemStack stack) {
        return ThirstApi.isSalt(stack);
    }

    @Override
    public ItemStack waterBottle(int purity) {
        return ThirstApi.waterBottle(purity);
    }

    @Override
    public ItemStack saltWaterBottle() {
        return WaterPurity.setQuality(ThirstApi.waterBottle(ThirstApi.minPurity()), WaterQuality.SALT);
    }

    @Override
    public DrinkPoints bottlePoints(int purity) {
        int[] values = ThirstApi.thirstValues(ThirstApi.waterBottle(purity));
        if (values == null) {
            return new DrinkPoints(0, 0);
        }
        return new DrinkPoints(values[THIRST_INDEX], WaterPurity.quenched(WaterQuality.fresh(purity), values[QUENCHED_INDEX]));
    }

    @Override
    public OptionalInt sampleAt(Level level, BlockPos position) {
        if (isSamplingBroken) {
            return OptionalInt.empty();
        }
        try {
            WaterQuality quality = WaterPurity.sampleAt(level, position);
            return OptionalInt.of(quality instanceof WaterQuality.Fresh fresh ? fresh.purity() : SALT_WATER);
        } catch (LinkageError changedUpstream) {
            isSamplingBroken = true;
            LOG.warn(VitalityLogCategories.PURITY, "thirst grading unreachable, using Vitality's", "call", "WaterPurity.sampleAt",
                    "error", changedUpstream.toString());
            return OptionalInt.empty();
        }
    }

    @Override
    public boolean applyDrinkEffects(Player player, ItemStack water) {
        if (isSicknessBroken) {
            return false;
        }
        try {
            WaterPurity.applyEffects(player, water);
            return true;
        } catch (LinkageError changedUpstream) {
            isSicknessBroken = true;
            LOG.warn(VitalityLogCategories.PURITY, "thirst sickness unreachable, using Vitality's", "call", "WaterPurity.applyEffects",
                    "error", changedUpstream.toString());
            return false;
        }
    }

    @Override
    public void onWaterDrunk(WaterDrinkListener listener) {
        ThirstEvents.DRINK.register((player, stack, amounts) -> {
            Optional<DrinkPoints> changed = listener.onDrink(player, stack, new DrinkPoints(amounts.thirst(), amounts.quenched()));
            if (changed.isEmpty()) {
                amounts.cancel();
                return;
            }
            amounts.setThirst(changed.get().thirst());
            amounts.setQuenched(changed.get().quenched());
        });
    }
}
