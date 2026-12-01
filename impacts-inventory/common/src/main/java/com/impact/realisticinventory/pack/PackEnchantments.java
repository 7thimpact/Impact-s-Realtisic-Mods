package com.impact.realisticinventory.pack;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.InventoryMod;
import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The pack enchantments and what they do to a pack's weight. Floating Bag and Pull Ups lighten what's inside (Floating
 * Bag more) and exclude each other; Feathering lightens the pack itself. Feathering II with either of the others at V
 * makes the pack weigh nothing and slow nothing. The enchantments are registered by the loader module.
 */
public final class PackEnchantments {
    private static final Map<Kind, Supplier<? extends Enchantment>> REGISTERED = new EnumMap<>(Kind.class);

    private PackEnchantments() {
    }

    public enum Kind {
        /** Lightens the contents; from III a dropped pack floats on water for a while. */
        FLOATING_BAG(5),
        /** Lightens the contents a little less; softens and slows falls. */
        PULL_UPS(5),
        /** Lightens the pack itself. */
        FEATHERING(2);

        public final int maximumLevel;

        Kind(int maximumLevel) {
            this.maximumLevel = maximumLevel;
        }

        /** The enchantment's ID path, such as {@code floating_bag}. */
        public String path() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** The loader module registers each enchantment and hands it over here. */
    public static void register(Kind kind, Supplier<? extends Enchantment> enchantment) {
        REGISTERED.put(kind, enchantment);
    }

    /** The enchantment's level on the pack, read from the stack's enchantments by ID (0 when it has none). */
    public static int level(ItemStack pack, Kind kind) {
        if (pack.isEmpty() || !REGISTERED.containsKey(kind)) {
            return 0;
        }
        ResourceLocation enchantmentId = ResourceIds.of(InventoryMod.MOD_ID, kind.path());
        ListTag enchantments = pack.getEnchantmentTags();
        for (int index = 0; index < enchantments.size(); index++) {
            CompoundTag enchantment = enchantments.getCompound(index);
            if (enchantmentId.equals(EnchantmentHelper.getEnchantmentId(enchantment))) {
                return EnchantmentHelper.getEnchantmentLevel(enchantment);
            }
        }
        return 0;
    }

    /** Feathering II with Floating Bag V or Pull Ups V: the pack and what's in it weigh nothing, and it slows nothing. */
    public static boolean isWeightless(ItemStack pack) {
        boolean isFeatheringMaxed = level(pack, Kind.FEATHERING) >= Kind.FEATHERING.maximumLevel;
        boolean isOtherMaxed = level(pack, Kind.FLOATING_BAG) >= Kind.FLOATING_BAG.maximumLevel
                || level(pack, Kind.PULL_UPS) >= Kind.PULL_UPS.maximumLevel;
        return isFeatheringMaxed && isOtherMaxed;
    }

    /** The share of the contents' weight that still counts. */
    public static double contentsShare(ItemStack pack) {
        if (isWeightless(pack)) {
            return 0.0;
        }
        InventoryServerConfig.PackEnchantmentSettings settings = InventoryServerConfig.get().packEnchantments;
        double lightening = level(pack, Kind.FLOATING_BAG) * settings.floatingBagPerLevel.get() + level(pack, Kind.PULL_UPS) * settings.pullUpsPerLevel.get();
        return Math.max(0.0, 1.0 - lightening);
    }

    /** The share of the pack's own weight (and its own slowness) that still counts. */
    public static double ownShare(ItemStack pack) {
        if (isWeightless(pack)) {
            return 0.0;
        }
        double lightening = level(pack, Kind.FEATHERING) * InventoryServerConfig.get().packEnchantments.featheringPerLevel.get();
        return Math.max(0.0, 1.0 - lightening);
    }
}
