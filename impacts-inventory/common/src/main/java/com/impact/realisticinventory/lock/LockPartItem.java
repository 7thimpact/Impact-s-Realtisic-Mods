package com.impact.realisticinventory.lock;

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
 * A Key or a Lock, cut at the Iron Punch Cutter. A Lock fits an unlocked Keyed Chest; a Key with the same cuts opens it.
 * Both show their cuts in the tooltip.
 */
public final class LockPartItem extends Item {
    private static final int KEY_STACK_SIZE = 1;
    // Locks with the same cuts stack, for fitting a row of chests to one key.
    private static final int LOCK_STACK_SIZE = 16;

    private final boolean isLock;

    public LockPartItem(boolean isLock) {
        super(new Item.Properties().stacksTo(isLock ? LOCK_STACK_SIZE : KEY_STACK_SIZE));
        this.isLock = isLock;
    }

    public boolean isLock() {
        return isLock;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        KeyCuts.of(stack).ifPresentOrElse(
                cuts -> lines.add(Component.translatable(InventoryTranslations.CUTS_TOOLTIP, cuts.describe()).withStyle(ChatFormatting.GRAY)),
                () -> lines.add(Component.translatable(InventoryTranslations.UNCUT_TOOLTIP).withStyle(ChatFormatting.GRAY)));
        if (isLock) {
            lines.add(Component.translatable(InventoryTranslations.LOCK_TOOLTIP).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
