package com.impact.realisticvitality.item;

import com.impact.lib.ResourceIds;
import com.impact.lib.item.ImpactsItems;
import com.impact.lib.log.ImpactsLog;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.debug.VitalityLogCategories;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/**
 * An item Vitality no longer makes, because Cold Sweat, Thin Air or Thirst Was Taken 2 has its own. It stays registered
 * so old worlds keep it, out of the creative tab, and turns into its replacement as soon as a player carries it.
 */
public final class RetiredItem extends Item {
    private static final ImpactsLog LOG = ImpactsLog.of(VitalityMod.MOD_ID);
    private final Supplier<ItemStack> replacement;

    public RetiredItem(Supplier<ItemStack> replacement) {
        super(new Item.Properties());
        this.replacement = replacement;
    }

    /** One of what this item turns into. */
    public ItemStack replacement() {
        return replacement.get();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity carrier, int slot, boolean isSelected) {
        if (level.isClientSide || !(carrier instanceof Player player) || stack.isEmpty()) {
            return;
        }
        int count = stack.getCount();
        ItemStack replaced = replacement.get();
        stack.setCount(0);
        // Bottles don't stack, so the replacement comes in as many stacks as it needs.
        for (int left = count; left > 0; left -= replaced.getMaxStackSize()) {
            ItemStack part = replaced.copy();
            part.setCount(Math.min(left, replaced.getMaxStackSize()));
            ImpactsItems.giveOrDrop(player, part);
        }
        LOG.debug(VitalityLogCategories.GEAR, "retired item replaced", "player", player.getScoreboardName(), "item", ResourceIds.itemId(this),
                "into", ResourceIds.itemId(replaced.getItem()), "count", count);
    }
}
