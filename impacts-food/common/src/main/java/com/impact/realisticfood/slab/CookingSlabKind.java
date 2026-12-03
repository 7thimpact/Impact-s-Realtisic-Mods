package com.impact.realisticfood.slab;

import com.impact.realisticfood.config.FoodServerConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

/**
 * The Cooking Slabs: seven stone ones, each made from four of its polished slabs and repaired with its polished block,
 * and the Iron Cooking Slab, made from two iron blocks, three times as durable and repaired with iron ingots. Vanilla
 * has no polished stone or sandstone, so those use their smooth versions.
 */
public enum CookingSlabKind {
    ANDESITE("andesite", () -> Items.POLISHED_ANDESITE_SLAB, () -> Items.POLISHED_ANDESITE, "polished_andesite", "polished_andesite"),
    DIORITE("diorite", () -> Items.POLISHED_DIORITE_SLAB, () -> Items.POLISHED_DIORITE, "polished_diorite", "polished_diorite"),
    GRANITE("granite", () -> Items.POLISHED_GRANITE_SLAB, () -> Items.POLISHED_GRANITE, "polished_granite", "polished_granite"),
    BLACKSTONE("blackstone", () -> Items.POLISHED_BLACKSTONE_SLAB, () -> Items.POLISHED_BLACKSTONE, "polished_blackstone", "polished_blackstone"),
    STONE("stone", () -> Items.SMOOTH_STONE_SLAB, () -> Items.SMOOTH_STONE, "smooth_stone", "smooth_stone_slab_side"),
    SANDSTONE("sandstone", () -> Items.SMOOTH_SANDSTONE_SLAB, () -> Items.SMOOTH_SANDSTONE, "sandstone_top", "sandstone_top"),
    RED_SANDSTONE("red_sandstone", () -> Items.SMOOTH_RED_SANDSTONE_SLAB, () -> Items.SMOOTH_RED_SANDSTONE, "red_sandstone_top", "red_sandstone_top"),
    IRON("iron", () -> Items.IRON_BLOCK, () -> Items.IRON_INGOT, "iron_block", "iron_block");

    /** {@code impactsfood:andesite_cooking_slab}. */
    public final String path;
    public final String displayName;
    private final Supplier<Item> craftedFrom;
    private final Supplier<Item> repairItem;
    /** Vanilla block textures for the slab's top and sides: {@code minecraft:block/<name>}. */
    public final String topTexture;
    public final String sideTexture;

    CookingSlabKind(String material, Supplier<Item> craftedFrom, Supplier<Item> repairItem, String topTexture, String sideTexture) {
        this.path = material + "_cooking_slab";
        this.displayName = displayNameOf(material) + " Cooking Slab";
        this.craftedFrom = craftedFrom;
        this.repairItem = repairItem;
        this.topTexture = topTexture;
        this.sideTexture = sideTexture;
    }

    public boolean isIron() {
        return this == IRON;
    }

    /** The polished slab (four make one Cooking Slab), or the iron block (two make the Iron Cooking Slab). */
    public Item craftedFrom() {
        return craftedFrom.get();
    }

    public Item repairItem() {
        return repairItem.get();
    }

    public int maximumDurability() {
        FoodServerConfig.CookingSlabSettings settings = FoodServerConfig.get().cookingSlabs;
        return settings.durability.get() * (isIron() ? settings.ironDurabilityMultiplier.get() : 1);
    }

    /** How much durability one repair item gives back. */
    public int repairPerItem() {
        FoodServerConfig.CookingSlabSettings settings = FoodServerConfig.get().cookingSlabs;
        return isIron() ? settings.ironRepairPerIngot.get() : settings.stoneRepairPerBlock.get();
    }

    private static String displayNameOf(String material) {
        StringBuilder name = new StringBuilder();
        for (String word : material.split("_")) {
            name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return name.toString();
    }
}
