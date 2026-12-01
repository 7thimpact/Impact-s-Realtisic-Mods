package com.impact.realisticfood.spoiling;

import com.impact.lib.ResourceIds;
import com.impact.realisticfood.config.FoodServerConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** How long each food keeps at the usual pace, from {@code spoiling.shelfLives}: item=days or #tag=days, first match wins. */
public final class ShelfLives {
    public static final long TICKS_PER_DAY = 24000L;
    private static final String TAG_PREFIX = "#";
    private static volatile List<String> parsedFrom = List.of();
    private static volatile List<ShelfLife> parsed = List.of();

    private ShelfLives() {
    }

    /** The food's shelf life in ticks; 0 when it never spoils. */
    public static long ticksFor(ItemStack food) {
        FoodServerConfig.SpoilingSettings settings = FoodServerConfig.get().spoiling;
        double days = entries(settings.shelfLives.get()).stream()
                .filter(entry -> entry.matches().test(food))
                .findFirst()
                .map(ShelfLife::days)
                .orElse(settings.defaultShelfLifeDays.get());
        return Math.round(days * TICKS_PER_DAY);
    }

    // Parsed once per config list (the list object changes when the config does).
    private static List<ShelfLife> entries(List<String> configured) {
        if (configured != parsedFrom) {
            parsed = parse(configured);
            parsedFrom = configured;
        }
        return parsed;
    }

    private static List<ShelfLife> parse(List<String> configured) {
        List<ShelfLife> entries = new ArrayList<>();
        for (String line : configured) {
            parseLine(line).ifPresent(entries::add);
        }
        return List.copyOf(entries);
    }

    private static Optional<ShelfLife> parseLine(String line) {
        int separator = line.lastIndexOf('=');
        if (separator <= 0) {
            return Optional.empty();
        }
        String key = line.substring(0, separator).trim();
        double days;
        try {
            days = Double.parseDouble(line.substring(separator + 1).trim());
        } catch (NumberFormatException notANumber) {
            return Optional.empty();
        }
        boolean isTag = key.startsWith(TAG_PREFIX);
        Optional<ResourceLocation> id = ResourceIds.tryParse(isTag ? key.substring(TAG_PREFIX.length()) : key);
        if (id.isEmpty()) {
            return Optional.empty();
        }
        Predicate<ItemStack> matches = isTag ? tagMatcher(id.get()) : itemMatcher(id.get());
        return Optional.of(new ShelfLife(matches, days));
    }

    private static Predicate<ItemStack> tagMatcher(ResourceLocation tagId) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, tagId);
        return stack -> stack.is(tag);
    }

    private static Predicate<ItemStack> itemMatcher(ResourceLocation itemId) {
        return stack -> ResourceIds.itemId(stack.getItem()).equals(itemId);
    }

    private record ShelfLife(Predicate<ItemStack> matches, double days) {
    }
}
