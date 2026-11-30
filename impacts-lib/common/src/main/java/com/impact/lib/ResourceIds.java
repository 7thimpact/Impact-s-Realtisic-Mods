package com.impact.lib;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Creates resource IDs in one place, so later ports change only this class. */
public final class ResourceIds {
    private ResourceIds() {
    }

    // Forge 47.4 marks this constructor for removal in favor of 1.21's fromNamespaceAndPath, which vanilla 1.20.1
    // (the common module) doesn't have yet.
    @SuppressWarnings("removal")
    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    /** Reads an ID written as {@code namespace:path} (or just {@code path} for minecraft), or nothing when it isn't valid. */
    public static Optional<ResourceLocation> tryParse(String text) {
        return Optional.ofNullable(ResourceLocation.tryParse(text));
    }

    // Forge deprecates vanilla's registries in favor of its own. Both hold the same entries, and vanilla's is the
    // one loader-independent code can reach.
    @SuppressWarnings("deprecation")
    public static ResourceLocation itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }

    /** The item registered under the ID, or nothing for an unknown ID (never air). */
    @SuppressWarnings("deprecation")
    public static Optional<Item> item(ResourceLocation itemId) {
        return BuiltInRegistries.ITEM.getOptional(itemId).filter(item -> item != Items.AIR);
    }

    /** Every registered item. */
    @SuppressWarnings("deprecation")
    public static List<Item> allItems() {
        return BuiltInRegistries.ITEM.stream().filter(item -> item != Items.AIR).toList();
    }

    /** Every item a mod registered, by its namespace. */
    @SuppressWarnings("deprecation")
    public static List<Item> itemsOf(String namespace) {
        return BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> entry.getKey().location().getNamespace().equals(namespace))
                .map(Map.Entry::getValue)
                .toList();
    }

    /** The block with this ID, or empty when there's none (air doesn't count). */
    @SuppressWarnings("deprecation")
    public static Optional<Block> block(ResourceLocation blockId) {
        return BuiltInRegistries.BLOCK.getOptional(blockId).filter(block -> block != Blocks.AIR);
    }

    @SuppressWarnings("deprecation")
    public static ResourceLocation blockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }
}
