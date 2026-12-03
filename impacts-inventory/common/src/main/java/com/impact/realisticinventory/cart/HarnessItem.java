package com.impact.realisticinventory.cart;

import com.impact.realisticinventory.lang.InventoryTranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Harness, retired in 4.0: Wagons now hitch to any saddled mob, so it does nothing. It stays registered, without a
 * recipe or a creative tab entry, so the ones in old worlds aren't deleted.
 */
public final class HarnessItem extends Item {
    public HarnessItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(InventoryTranslations.HARNESS_TOOLTIP).withStyle(ChatFormatting.GRAY));
    }
}
