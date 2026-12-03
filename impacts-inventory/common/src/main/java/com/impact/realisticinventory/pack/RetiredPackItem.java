package com.impact.realisticinventory.pack;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * An old pack's item (see {@link RetiredPack}): hidden, without recipes, and replaced by its new bag as soon as it sits in
 * a player's inventory.
 */
public final class RetiredPackItem extends Item {
    private static final int MAXIMUM_STACK_SIZE = 1;

    private final RetiredPack retired;

    public RetiredPackItem(RetiredPack retired) {
        super(propertiesFor(retired));
        this.retired = retired;
    }

    private static Item.Properties propertiesFor(RetiredPack retired) {
        Item.Properties properties = new Item.Properties().stacksTo(MAXIMUM_STACK_SIZE);
        return retired.isFireproof() ? properties.fireResistant() : properties;
    }

    public RetiredPack retired() {
        return retired;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int compartmentSlot, boolean isSelected) {
        if (holder instanceof ServerPlayer player) {
            RetiredPacks.convertCarried(player, stack);
        }
    }
}
