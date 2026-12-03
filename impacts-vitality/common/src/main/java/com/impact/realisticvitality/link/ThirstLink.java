package com.impact.realisticvitality.link;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * What Vitality needs from Thirst Was Taken 2, which owns the thirst bar and water purity. The loader module implements
 * it with Thirst Was Taken 2's API; Vitality's grades sit on top of its purity (0 dirty to 3 pure, or salty).
 */
public interface ThirstLink {
    int NOT_WATER = -1;

    /** Whether the player's thirst is on (not creative, not turned off). */
    boolean isThirsty(Player player);

    /** Adds thirst and quenched points. */
    void drink(Player player, int thirst, int quenched);

    void addExhaustion(Player player, float amount);

    /** The purity of the water a stack holds, 0 to 3, or {@link #NOT_WATER} (salt water counts as not water here). */
    int purity(ItemStack stack);

    boolean isSaltWater(ItemStack stack);

    /** A water bottle of that purity, 0 to 3. */
    ItemStack waterBottle(int purity);

    /** Sets the purity, 0 to 3, of the fresh water a stack holds. */
    void setPurity(ItemStack stack, int purity);

    /** A water bottle of salt water. */
    ItemStack saltWaterBottle();

    /** Thirst and quenched points one bottle of water of that purity gives, before what Vitality's grades change. */
    DrinkPoints bottlePoints(int purity);

    /** Registers what happens whenever a player drinks water through Thirst Was Taken 2. */
    void onWaterDrunk(WaterDrinkListener listener);

    record DrinkPoints(int thirst, int quenched) {
    }

    @FunctionalInterface
    interface WaterDrinkListener {
        /** Returns the points the drink gives instead, or nothing to cancel it. */
        Optional<DrinkPoints> onDrink(Player player, ItemStack drunk, DrinkPoints points);
    }
}
