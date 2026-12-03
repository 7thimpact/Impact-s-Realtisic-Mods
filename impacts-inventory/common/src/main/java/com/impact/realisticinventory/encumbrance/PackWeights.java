package com.impact.realisticinventory.encumbrance;

import com.impact.lib.weight.ItemWeights;
import com.impact.realisticinventory.config.InventoryServerConfig;
import com.impact.realisticinventory.pack.PackContents;
import com.impact.realisticinventory.pack.PackEnchantments;
import com.impact.realisticinventory.pack.PackItem;
import com.impact.realisticinventory.pack.PackKind;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.OptionalDouble;

/**
 * What packs weigh and how much they slow you, from {@code packs.weights} and {@code packs.slowness}: the pack
 * itself (lightened by Feathering) and what's inside (lightened by {@code encumbrance.packContentsReduction}, then by
 * Floating Bag or Pull Ups). The Ender Pack's contents
 * stay in the Ender Chest and weigh nothing.
 */
public final class PackWeights {
    private static final String SEPARATOR = "=";

    private PackWeights() {
    }

    /** The empty pack's configured weight, before enchantments. */
    public static double ownWeight(PackKind kind) {
        return valueFor(InventoryServerConfig.get().packs.weights.get(), kind).orElse(0.0);
    }

    /** The pack kind's configured slowness when worn, before enchantments. */
    public static double baseSlowness(PackKind kind) {
        return valueFor(InventoryServerConfig.get().packs.slowness.get(), kind).orElse(0.0);
    }

    /** How much slower this worn pack makes walking on its own: its kind's slowness, lightened by Feathering. */
    public static double slownessOf(ItemStack pack) {
        if (!(pack.getItem() instanceof PackItem packItem)) {
            return 0.0;
        }
        return baseSlowness(packItem.kind()) * PackEnchantments.ownShare(pack);
    }

    /** The whole pack's weight: itself and what's inside, the contents lightened by being packed, and each by its enchantments. */
    public static double weightOf(ItemStack pack) {
        if (!(pack.getItem() instanceof PackItem packItem)) {
            return ItemWeights.of(pack) + ContainedItems.of(pack).stream().mapToDouble(PackWeights::weightOf).sum();
        }
        double own = ownWeight(packItem.kind()) * PackEnchantments.ownShare(pack) * pack.getCount();
        double packedShare = 1.0 - InventoryServerConfig.get().encumbrance.packContentsReduction.get();
        return own + contentsWeight(pack) * packedShare * PackEnchantments.contentsShare(pack);
    }

    /** What the pack's contents weigh, before enchantments. */
    public static double contentsWeight(ItemStack pack) {
        List<ItemStack> contents = PackContents.stacksIn(pack);
        return contents.stream().mapToDouble(ItemWeights::of).sum();
    }

    private static OptionalDouble valueFor(List<String> entries, PackKind kind) {
        for (String entry : entries) {
            String[] parts = entry.split(SEPARATOR, 2);
            if (parts.length == 2 && parts[0].trim().equals(kind.itemPath())) {
                try {
                    return OptionalDouble.of(Double.parseDouble(parts[1].trim()));
                } catch (NumberFormatException notANumber) {
                    return OptionalDouble.empty();
                }
            }
        }
        return OptionalDouble.empty();
    }
}
