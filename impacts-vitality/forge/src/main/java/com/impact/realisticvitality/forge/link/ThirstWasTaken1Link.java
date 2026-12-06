package com.impact.realisticvitality.forge.link;

import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.link.ThirstLink;
import dev.ghen.thirst.api.ThirstHelper;
import dev.ghen.thirst.content.purity.WaterPurity;
import dev.ghen.thirst.foundation.common.capability.IThirst;
import dev.ghen.thirst.foundation.common.capability.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * Vitality's link to Thirst Was Taken (edition 1). Its purity is 0 to 3 and it has no salt water, so salt is a mark
 * on the stack. It also has no drink event; added grades are applied by {@code ThirstWasTakenDrinkMixin}.
 */
public final class ThirstWasTaken1Link implements ThirstLink {
    /** The stack mark for salt water, which edition 1 doesn't have. */
    static final String SALT_KEY = VitalityMod.MOD_ID + ":salt";

    @Override
    public boolean isThirsty(Player player) {
        return thirstOf(player).map(IThirst::getShouldTickThirst).orElse(false);
    }

    @Override
    public void drink(Player player, int thirst, int quenched) {
        thirstOf(player).ifPresent(playerThirst -> playerThirst.drink(player, thirst, quenched));
    }

    @Override
    public void addExhaustion(Player player, float amount) {
        thirstOf(player).ifPresent(playerThirst -> playerThirst.addExhaustion(player, amount));
    }

    @Override
    public int purity(ItemStack stack) {
        if (isSaltWater(stack)) {
            return NOT_WATER;
        }
        if (!WaterPurity.hasPurity(stack) && !WaterPurity.isWaterFilledContainer(stack)) {
            return NOT_WATER;
        }
        int purity = WaterPurity.getPurity(stack);
        if (purity < WaterPurity.MIN_PURITY || purity > WaterPurity.MAX_PURITY) {
            return NOT_WATER;
        }
        return purity;
    }

    @Override
    public boolean isSaltWater(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(SALT_KEY);
    }

    @Override
    public ItemStack waterBottle(int purity) {
        ItemStack bottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        return WaterPurity.addPurity(bottle, purity);
    }

    @Override
    public ItemStack saltWaterBottle() {
        ItemStack bottle = waterBottle(WaterPurity.MIN_PURITY);
        bottle.getOrCreateTag().putBoolean(SALT_KEY, true);
        return bottle;
    }

    @Override
    public DrinkPoints bottlePoints(int purity) {
        ItemStack bottle = waterBottle(purity);
        if (!ThirstHelper.itemRestoresThirst(bottle)) {
            return new DrinkPoints(0, 0);
        }
        return new DrinkPoints(ThirstHelper.getThirst(bottle), ThirstHelper.getQuenched(bottle));
    }

    @Override
    public OptionalInt sampleAt(Level level, BlockPos position) {
        // Edition 1 grades water only as it fills its own items, so Vitality grades the world's water itself.
        return OptionalInt.empty();
    }

    @Override
    public boolean applyDrinkEffects(Player player, ItemStack water) {
        // Edition 1 has no sickness to hand a drink to; Vitality rolls its own.
        return false;
    }

    @Override
    public void onWaterDrunk(WaterDrinkListener listener) {
        // Edition 1 posts no drink event. ThirstWasTakenDrinkMixin calls Drinking for the grades it lacks.
    }

    private static Optional<IThirst> thirstOf(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
    }
}
