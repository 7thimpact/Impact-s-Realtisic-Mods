package com.impact.lib.weight;

import com.impact.lib.ImpactsLib;
import com.impact.lib.ResourceIds;
import com.impact.lib.config.LibServerConfig;
import com.impact.lib.debug.LibLogCategories;
import com.impact.lib.log.ImpactsLog;
import com.impact.lib.network.MessageCodec;
import com.impact.lib.network.NetworkChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Every item's weight, worked out by {@link WeightCalculator} on the server at start and after every {@code /reload},
 * and sent to each client as it joins (so tooltips and Inventory's weight readout match the server). Inventory sums
 * these for encumbrance.
 */
public final class ItemWeights {
    private static final ImpactsLog LOG = ImpactsLog.of(ImpactsLib.MOD_ID);
    private static final String SEPARATOR = "=";
    // Weights travel as floats.
    private static final double SAME_WEIGHT = 1.0E-5;
    private static volatile Map<Item, ItemWeight> weights = Map.of();
    private static volatile NetworkChannel channel;

    private ItemWeights() {
    }

    /** Lib's network message: every item's weight, by item ID. */
    public record WeightTable(Map<ResourceLocation, Float> weights) {
    }

    /** Registers the message on Lib's channel. Called once, during Lib's mod construction. */
    public static void register(NetworkChannel libChannel) {
        channel = libChannel;
        libChannel.registerClientbound(WeightTable.class, new Codec(), ItemWeights::onTable);
    }

    /** One item's weight: what one of it weighs, times the stack's count. */
    public static double of(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0.0;
        }
        return weightOf(stack.getItem()).map(ItemWeight::weight).orElse(0.0) * stack.getCount();
    }

    /** One item's weight and where it came from, once the table is computed (or received). */
    public static Optional<ItemWeight> weightOf(Item item) {
        return Optional.ofNullable(weights.get(item));
    }

    /** Server: works the table out again from the live recipes and config, and sends it to everyone. */
    public static void recompute(MinecraftServer server) {
        LibServerConfig.WeightSettings settings = LibServerConfig.get().weights;
        WeightCalculator.RawDefaults rawDefaults = new WeightCalculator.RawDefaults(settings.blockStackWeight.get(), settings.itemStackWeight.get());
        weights = Map.copyOf(WeightCalculator.compute(ResourceIds.allItems(), server.getRecipeManager(), server.registryAccess(),
                parseOverrides(settings.overrides.get()), rawDefaults));
        long fromRecipes = weights.values().stream().filter(weight -> weight.source() == WeightSource.RECIPE).count();
        LOG.debug(LibLogCategories.WEIGHT, "weights computed", "items", weights.size(), "fromRecipes", fromRecipes);
        if (channel != null) {
            channel.sendToAllPlayers(table());
        }
    }

    /** Server: sends the table to one player (as they join). */
    public static void sendTo(ServerPlayer player) {
        if (channel != null && !weights.isEmpty()) {
            channel.sendToPlayer(player, table());
        }
    }

    private static WeightTable table() {
        Map<ResourceLocation, Float> byId = new HashMap<>();
        weights.forEach((item, weight) -> byId.put(ResourceIds.itemId(item), (float) weight.weight()));
        return new WeightTable(byId);
    }

    // The table replaces the client's. On an integrated server the client shares the server's table: matching weights
    // keep their source, which only the server knows.
    private static void onTable(WeightTable table) {
        Map<Item, ItemWeight> current = weights;
        Map<Item, ItemWeight> received = new HashMap<>();
        table.weights().forEach((itemId, weight) -> ResourceIds.item(itemId).ifPresent(item -> {
            ItemWeight known = current.get(item);
            boolean isUnchanged = known != null && Math.abs(known.weight() - weight) < SAME_WEIGHT;
            received.put(item, isUnchanged ? known : new ItemWeight(weight, WeightSource.RECIPE));
        }));
        weights = Map.copyOf(received);
    }

    private static Map<ResourceLocation, Double> parseOverrides(List<String> entries) {
        Map<ResourceLocation, Double> overrides = new HashMap<>();
        for (String entry : entries) {
            String[] parts = entry.split(SEPARATOR, 2);
            if (parts.length != 2) {
                continue;
            }
            Optional<ResourceLocation> itemId = ResourceIds.tryParse(parts[0].trim());
            try {
                double weight = Double.parseDouble(parts[1].trim());
                itemId.ifPresent(id -> overrides.put(id, weight));
            } catch (NumberFormatException notANumber) {
                LOG.debug(LibLogCategories.WEIGHT, "override ignored", "entry", entry);
            }
        }
        return overrides;
    }

    private static final class Codec implements MessageCodec<WeightTable> {
        @Override
        public void encode(WeightTable message, FriendlyByteBuf buffer) {
            buffer.writeMap(message.weights(), FriendlyByteBuf::writeResourceLocation, (output, weight) -> output.writeFloat(weight));
        }

        @Override
        public WeightTable decode(FriendlyByteBuf buffer) {
            return new WeightTable(buffer.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readFloat));
        }
    }
}
