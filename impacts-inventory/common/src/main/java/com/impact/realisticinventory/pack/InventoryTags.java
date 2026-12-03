package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Inventory's item and block tags. */
public final class InventoryTags {
    /** Inventory's own packs: they fit the back slot and can't go inside another pack. */
    public static final TagKey<Item> PACKS = TagKey.create(Registries.ITEM, ResourceIds.of(InventoryMod.MOD_ID, "packs"));
    /** What counts as valuable for the encumbrance achievements: diamonds, emeralds, gold, netherite and the like. */
    public static final TagKey<Item> VALUABLES = TagKey.create(Registries.ITEM, ResourceIds.of(InventoryMod.MOD_ID, "valuables"));

    /** What the Leather-Lined Chest and Barrel take besides anything edible: drinks and water containers. Packs may add more. */
    public static final TagKey<Item> LINED_STORAGE_ACCEPTS = TagKey.create(Registries.ITEM, ResourceIds.of(InventoryMod.MOD_ID, "lined_storage_accepts"));

    private InventoryTags() {
    }
    /** Blocks that never ride on a Wagon's deck, on top of the ones that can't (multi-part, unbreakable, operator-only). */
    public static final TagKey<Block> WAGON_DECK_REFUSES = TagKey.create(Registries.BLOCK, ResourceIds.of(InventoryMod.MOD_ID, "wagon_deck_refuses"));
}
