package com.impact.realisticvitality.item;

import com.impact.realisticvitality.config.VitalityServerConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Bottled Air: breathing it in gives back a full breath and leaves the glass bottle. Stacks to 16. */
public final class BottledAirItem extends Item {
    /** Vanilla\'s air supply is 300 for 10 bubbles. */
    private static final int AIR_PER_BUBBLE = 30;
    private static final int STACK_SIZE = 16;

    public BottledAirItem() {
        super(new Item.Properties().stacksTo(STACK_SIZE));
    }

    /** One breath empties the whole bottle at once: all its bubbles back ({@code breathing.bottledAirBubbles}), no hold. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        int bubbles = VitalityServerConfig.get().breathing.bottledAirBubbles.get();
        player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + bubbles * AIR_PER_BUBBLE));
        level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 1.4F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardStat(Stats.ITEM_USED.get(this));
        }
        if (player.getAbilities().instabuild) {
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
        }
        return InteractionResultHolder.sidedSuccess(ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)), level.isClientSide);
    }
}
