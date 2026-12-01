package com.impact.realisticfood.ice;

import com.impact.lib.item.ImpactsItems;
import com.impact.realisticfood.config.FoodServerConfig;
import com.impact.realisticfood.registry.FoodItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A Bowl of Ice Cubes: use it to tip the ice cubes out ({@code ice.cubesPerBowl}) and get the bowl back. */
public final class IceCubeBowlItem extends Item {
    private final IceBowl bowl;

    public IceCubeBowlItem(IceBowl bowl) {
        super(new Item.Properties().stacksTo(16));
        this.bowl = bowl;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(held);
        }
        held.shrink(1);
        ImpactsItems.giveOrDrop(player, new ItemStack(FoodItems.iceCubes(), FoodServerConfig.get().ice.cubesPerBowl.get()));
        ImpactsItems.giveOrDrop(player, new ItemStack(bowl.emptyBowl()));
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.6F, 1.4F);
        return InteractionResultHolder.consume(held);
    }
}
