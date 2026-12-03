package com.impact.realisticinventory.pack;

import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.util.StringRepresentable;

/**
 * The bags, from the sling bag to the large backpack. Each upgrade keeps the smaller bag's contents (and the wool bags
 * their dye). Wool bags take any color and weigh less than their leather counterparts, but hold 2 less. Every bag weighs
 * something ({@code packs.weights}); the large backpack also slows walking ({@code packs.slowness}). The Enderpack holds
 * nothing itself: it opens its wearer's Ender Chest, and weighs nothing.
 */
public enum PackKind implements StringRepresentable {
    SLING_BAG("sling_bag", PackLook.SATCHEL, Material.LEATHER, true),
    LEATHER_BACKPACK("leather_backpack", PackLook.BACKPACK, Material.LEATHER, true),
    WOOL_BACKPACK("wool_backpack", PackLook.BACKPACK, Material.WOOL, true),
    LEATHER_DUFFLE_BAG("leather_duffle_bag", PackLook.EXPLORERS_PACK, Material.LEATHER, false),
    WOOL_DUFFLE_BAG("wool_duffle_bag", PackLook.EXPLORERS_PACK, Material.WOOL, false),
    LARGE_BACKPACK("large_backpack", PackLook.EXPEDITION_PACK, Material.LEATHER, false),
    ENDERPACK("enderpack", PackLook.ENDER_PACK, Material.ENDER, false);

    /** Vanilla's undyed leather color. */
    private static final int LEATHER_BROWN = 0xA06540;
    private static final int UNDYED_WOOL = 0xE9E4D6;
    private static final int LARGE_BACKPACK_CANVAS = 0x6F5A3C;
    private static final int ENDER_PURPLE = 0x3E2F5B;

    private final String itemPath;
    private final PackLook look;
    private final Material material;
    private final boolean fitsOnChest;

    PackKind(String itemPath, PackLook look, Material material, boolean fitsOnChest) {
        this.itemPath = itemPath;
        this.look = look;
        this.material = material;
        this.fitsOnChest = fitsOnChest;
    }

    /** What a bag is made of: wool takes dye; the Enderpack is its own thing. */
    public enum Material {
        LEATHER, WOOL, ENDER
    }

    public String itemPath() {
        return itemPath;
    }

    public PackLook look() {
        return look;
    }

    /** The name in a placed pack's block state. */
    @Override
    public String getSerializedName() {
        return itemPath;
    }

    /** The small bags fit on the chest (Curios's body slot) as well as the back: the sling bag and the backpacks. */
    public boolean fitsOnChest() {
        return fitsOnChest;
    }

    /** Only wool bags take dye. */
    public boolean isDyeable() {
        return material == Material.WOOL;
    }

    public boolean opensEnderChest() {
        return material == Material.ENDER;
    }

    /** The color of an undyed bag: leather brown, off-white wool, canvas for the large backpack, ender purple. */
    public int defaultColor() {
        return switch (this) {
            case SLING_BAG, LEATHER_BACKPACK, LEATHER_DUFFLE_BAG -> LEATHER_BROWN;
            case WOOL_BACKPACK, WOOL_DUFFLE_BAG -> UNDYED_WOOL;
            case LARGE_BACKPACK -> LARGE_BACKPACK_CANVAS;
            case ENDERPACK -> ENDER_PURPLE;
        };
    }

    /** How many slots the bag has: 3, 9, 7, 18, 16 and 27 by default (server config), and none for the Enderpack. */
    public int slotCount() {
        InventoryServerConfig.PackSettings settings = InventoryServerConfig.get().packs;
        return switch (this) {
            case SLING_BAG -> settings.slingBagSlots.get();
            case LEATHER_BACKPACK -> settings.backpackSlots.get();
            case WOOL_BACKPACK -> Math.max(1, settings.backpackSlots.get() - settings.woolSlotsLess.get());
            case LEATHER_DUFFLE_BAG -> settings.duffleBagSlots.get();
            case WOOL_DUFFLE_BAG -> Math.max(1, settings.duffleBagSlots.get() - settings.woolSlotsLess.get());
            case LARGE_BACKPACK -> settings.largeBackpackSlots.get();
            case ENDERPACK -> 0;
        };
    }
}
