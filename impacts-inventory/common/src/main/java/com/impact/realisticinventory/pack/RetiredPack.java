package com.impact.realisticinventory.pack;

/**
 * The packs from before the Mods.md overhaul (4.0.a). Their items stay registered, hidden and without recipes, so old
 * worlds load, and each one turns into its new bag as soon as it's carried, worn or opened, with everything inside.
 * The Netherite Pack's extra 9 slots come out through Lib's Give or drop.
 */
public enum RetiredPack {
    SATCHEL("satchel", PackKind.SLING_BAG, false),
    BACKPACK("backpack", PackKind.LEATHER_BACKPACK, false),
    FRAME_PACK("frame_pack", PackKind.LEATHER_DUFFLE_BAG, false),
    EXPLORERS_PACK("explorers_pack", PackKind.LEATHER_DUFFLE_BAG, false),
    EXPEDITION_PACK("expedition_pack", PackKind.LARGE_BACKPACK, false),
    NETHERITE_PACK("netherite_pack", PackKind.LARGE_BACKPACK, true),
    ENDER_PACK("ender_pack", PackKind.ENDERPACK, false);

    private final String itemPath;
    private final PackKind replacement;
    private final boolean isFireproof;

    RetiredPack(String itemPath, PackKind replacement, boolean isFireproof) {
        this.itemPath = itemPath;
        this.replacement = replacement;
        this.isFireproof = isFireproof;
    }

    public String itemPath() {
        return itemPath;
    }

    public PackKind replacement() {
        return replacement;
    }

    /** The Netherite Pack still survives lava until it's converted, so one dropped on death can be fished out. */
    public boolean isFireproof() {
        return isFireproof;
    }
}
