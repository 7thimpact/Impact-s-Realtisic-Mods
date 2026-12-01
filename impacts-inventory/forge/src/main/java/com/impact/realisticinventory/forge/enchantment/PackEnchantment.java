package com.impact.realisticinventory.forge.enchantment;

import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * A pack enchantment (Floating Bag, Pull Ups, Feathering): only for packs that hold something, from the enchanting
 * table, books and the anvil. What it does is in {@link PackEnchantments}.
 */
public final class PackEnchantment extends Enchantment {
    private static final int LEVEL_COST_STEP = 10;
    private static final int COST_RANGE = 15;
    private static final int FEATHERING_BASE_COST = 5;
    private static final int FEATHERING_COST_STEP = 15;

    private final PackEnchantments.Kind kind;

    public PackEnchantment(PackEnchantments.Kind kind) {
        super(kind == PackEnchantments.Kind.FEATHERING ? Rarity.RARE : Rarity.UNCOMMON, EnchantmentCategory.BREAKABLE, new EquipmentSlot[0]);
        this.kind = kind;
    }

    public PackEnchantments.Kind kind() {
        return kind;
    }

    @Override
    public int getMaxLevel() {
        return kind.maximumLevel;
    }

    @Override
    public int getMinCost(int level) {
        if (kind == PackEnchantments.Kind.FEATHERING) {
            return FEATHERING_BASE_COST + (level - 1) * FEATHERING_COST_STEP;
        }
        return 1 + (level - 1) * LEVEL_COST_STEP;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + COST_RANGE;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return isEnchantablePack(stack);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return isEnchantablePack(stack);
    }

    /** Floating Bag and Pull Ups exclude each other. */
    @Override
    protected boolean checkCompatibility(Enchantment other) {
        boolean isFloatingAndPulling = other instanceof PackEnchantment otherPack
                && kind != PackEnchantments.Kind.FEATHERING && otherPack.kind != PackEnchantments.Kind.FEATHERING;
        return super.checkCompatibility(other) && !isFloatingAndPulling;
    }

    private static boolean isEnchantablePack(ItemStack stack) {
        return stack.getItem() instanceof PackItem pack && !pack.kind().opensEnderChest();
    }
}
