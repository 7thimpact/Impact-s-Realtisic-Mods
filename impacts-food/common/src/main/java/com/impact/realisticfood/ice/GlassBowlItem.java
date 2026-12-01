package com.impact.realisticfood.ice;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Glass Bowl: dip it in water for a Glass Bowl of Water, which freezes into ice cubes. Soup fits it like any bowl. */
public final class GlassBowlItem extends Item {
    public GlassBowlItem() {
        super(new Item.Properties());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (WaterBowls.tryFillFromWorld(level, player, hand)) {
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
        }
        return InteractionResultHolder.pass(held);
    }
}
