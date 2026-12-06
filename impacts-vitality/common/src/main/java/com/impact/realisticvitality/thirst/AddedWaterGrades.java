package com.impact.realisticvitality.thirst;

import com.impact.realisticvitality.link.ThirstEdition;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The grade Thirst Was Taken 1 does not have. Its purity is 0 to 3 (dirty, slightly dirty, acceptable, purified), which
 * carries Vitality's Dirty to Pure; salt water is Vitality's, so a drink of it is handled here instead of by that mod.
 */
public final class AddedWaterGrades {
    private AddedWaterGrades() {
    }

    /**
     * When Thirst Was Taken 1 is the thirst mod: drinks the stack Vitality's way and reports that the host drink
     * should not also run. Other stacks, and Thirst Was Taken 2, are left alone.
     */
    public static boolean replaceDrink(Player player, ItemStack stack) {
        if (!ThirstEdition.isFirst()) {
            return false;
        }
        Optional<WaterPurity> grade = WaterGrades.of(stack);
        if (grade.isEmpty() || grade.get() != WaterPurity.SALT) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Drinking.drinkWater(serverPlayer, grade.get(), stack.getItem().toString());
        }
        return true;
    }
}
