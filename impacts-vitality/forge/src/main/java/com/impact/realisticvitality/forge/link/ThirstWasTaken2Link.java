package com.impact.realisticvitality.forge.link;

import com.impact.realisticvitality.link.ThirstLink;
import com.thirstwastaken2.api.ThirstApi;
import com.thirstwastaken2.api.ThirstEvents;
import com.thirstwastaken2.purity.WaterPurity;
import com.thirstwastaken2.purity.WaterQuality;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Vitality's link to Thirst Was Taken 2, through its API ({@code ThirstApi}, {@code ThirstEvents}). Salt water bottles
 * and a purity's quenched share aren't in the API, so those two come from its public purity class.
 */
public final class ThirstWasTaken2Link implements ThirstLink {
    private static final int THIRST_INDEX = 0;
    private static final int QUENCHED_INDEX = 1;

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
    public void setPurity(ItemStack stack, int purity) {
        WaterPurity.setQuality(stack, WaterQuality.fresh(purity));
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
