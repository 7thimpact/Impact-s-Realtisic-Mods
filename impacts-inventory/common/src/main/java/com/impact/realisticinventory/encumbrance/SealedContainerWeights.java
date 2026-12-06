package com.impact.realisticinventory.encumbrance;

import com.impact.lib.ResourceIds;
import com.impact.realisticinventory.config.InventoryServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Other mods' containers that keep their contents outside the item (Sophisticated Backpacks saves them in world data),
 * so nothing in the item's NBT says what's inside. Each weighs a flat amount from
 * {@code encumbrance.sealedContainerWeights} on top of its own weight, so carrying one is never free.
 */
public final class SealedContainerWeights {
    private static final String SEPARATOR = "=";
    private static volatile ParsedSetting parsed = new ParsedSetting(List.of(), Map.of());

    private SealedContainerWeights() {
    }

    // The setting's entries as read, and the weights parsed from them; parsed again only when the setting changes.
    private record ParsedSetting(List<String> entries, Map<ResourceLocation, Double> weightsByItem) {
    }

    /** The flat weight this stack adds for the contents nobody can see, times its count; 0 for everything else. */
    public static double of(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0.0;
        }
        Double weight = weightsByItem().get(ResourceIds.itemId(stack.getItem()));
        return weight == null ? 0.0 : weight * stack.getCount();
    }

    private static Map<ResourceLocation, Double> weightsByItem() {
        List<String> entries = InventoryServerConfig.get().encumbrance.sealedContainerWeights.get();
        ParsedSetting current = parsed;
        if (!current.entries().equals(entries)) {
            current = new ParsedSetting(List.copyOf(entries), parse(entries));
            parsed = current;
        }
        return current.weightsByItem();
    }

    private static Map<ResourceLocation, Double> parse(List<String> entries) {
        Map<ResourceLocation, Double> weights = new HashMap<>();
        for (String entry : entries) {
            parseEntry(entry).ifPresent(parsedEntry -> weights.put(parsedEntry.itemId(), parsedEntry.weight()));
        }
        return Map.copyOf(weights);
    }

    private record Entry(ResourceLocation itemId, double weight) {
    }

    private static Optional<Entry> parseEntry(String entry) {
        String[] parts = entry.split(SEPARATOR, 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        Optional<ResourceLocation> itemId = ResourceIds.tryParse(parts[0].trim());
        try {
            double weight = Double.parseDouble(parts[1].trim());
            return itemId.map(id -> new Entry(id, weight));
        } catch (NumberFormatException notANumber) {
            return Optional.empty();
        }
    }
}
