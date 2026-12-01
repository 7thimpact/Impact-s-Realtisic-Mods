package com.impact.realisticcrafting.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticcrafting.CraftingMod;
import com.impact.realisticcrafting.debug.CraftingLogCategories;
import com.impact.realisticcrafting.registry.CraftingItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


/**
 * The fired bucket mold. Used with iron ingots in the other hand, it takes {@link #INGOTS_PER_BUCKET} of them and
 * becomes a filled mold, ready to melt; the crafting-grid recipe does the same.
 */
public final class BucketMoldItem extends Item {
    public static final int INGOTS_PER_BUCKET = 3;
    /** Forge's shared iron ingot tag, so other mods' iron ingots fill it too. */
    private static final TagKey<Item> IRON_INGOTS = TagKey.create(Registries.ITEM, ResourceIds.of("forge", "ingots/iron"));
    private static final ImpactsLog LOG = ImpactsLog.of(CraftingMod.MOD_ID);

    public BucketMoldItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack mold = player.getItemInHand(hand);
        ItemStack ingots = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        boolean hasEnoughIngots = ingots.is(IRON_INGOTS) && (ingots.getCount() >= INGOTS_PER_BUCKET || player.getAbilities().instabuild);
        if (!hasEnoughIngots) {
            return InteractionResultHolder.pass(mold);
        }
        level.playSound(player, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.8F, 1.0F);
        if (level.isClientSide) {
            return InteractionResultHolder.success(mold);
        }
        if (!player.getAbilities().instabuild) {
            ingots.shrink(INGOTS_PER_BUCKET);
        }
        ItemStack filled = new ItemStack(CraftingItems.bucketMold(BucketMold.FILLED));
        LOG.debug(CraftingLogCategories.BUCKET, "bucket mold filled", "player", player.getScoreboardName(), "ingots", INGOTS_PER_BUCKET);
        if (mold.getCount() == 1) {
            return InteractionResultHolder.consume(filled);
        }
        mold.shrink(1);
        ImpactsItems.giveOrDrop(player, filled);
        return InteractionResultHolder.consume(mold);
    }
}
