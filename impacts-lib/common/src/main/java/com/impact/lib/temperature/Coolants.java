package com.impact.lib.temperature;

import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/** Items that chill the container they're in ({@code temperature.coolants}): ice, snow, ice cubes. */
public final class Coolants {
    private static final String SEPARATOR = "=";
    private static volatile List<String> cachedEntries = List.of();
    private static volatile Map<ResourceLocation, Double> fahrenheitByItem = Map.of();

    private Coolants() {
    }

    /** The coldest coolant in the container, if it holds any. */
    public static OptionalDouble coldestIn(Container container) {
        Map<ResourceLocation, Double> coolants = coolants();
        OptionalDouble coldest = OptionalDouble.empty();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            Double fahrenheit = coolants.get(ResourceIds.itemId(stack.getItem()));
            if (fahrenheit != null && (coldest.isEmpty() || fahrenheit < coldest.getAsDouble())) {
                coldest = OptionalDouble.of(fahrenheit);
            }
        }
        return coldest;
    }

    /** The °F a coolant keeps its container at, or nothing for other items. */
    public static OptionalDouble of(ItemStack stack) {
        Double fahrenheit = coolants().get(ResourceIds.itemId(stack.getItem()));
        return fahrenheit == null ? OptionalDouble.empty() : OptionalDouble.of(fahrenheit);
    }

    private static Map<ResourceLocation, Double> coolants() {
        List<String> entries = LibServerConfig.get().temperature.coolants.get();
        if (!entries.equals(cachedEntries)) {
            fahrenheitByItem = parse(entries);
            cachedEntries = List.copyOf(entries);
        }
        return fahrenheitByItem;
    }

    private static Map<ResourceLocation, Double> parse(List<String> entries) {
        Map<ResourceLocation, Double> parsed = new HashMap<>();
        for (String entry : entries) {
            parseEntry(entry).ifPresent(coolant -> parsed.put(coolant.itemId(), coolant.fahrenheit()));
        }
        return Map.copyOf(parsed);
    }

    private static Optional<Coolant> parseEntry(String entry) {
        String[] parts = entry.split(SEPARATOR, 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        Optional<ResourceLocation> itemId = ResourceIds.tryParse(parts[0].trim());
        try {
            double fahrenheit = Double.parseDouble(parts[1].trim());
            return itemId.map(id -> new Coolant(id, fahrenheit));
        } catch (NumberFormatException notANumber) {
            return Optional.empty();
        }
    }

    private record Coolant(ResourceLocation itemId, double fahrenheit) {
    }
}
