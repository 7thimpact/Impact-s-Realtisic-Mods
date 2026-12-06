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

import java.util.ArrayList;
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
    // Minecraft refuses a server-to-client message over 1 MiB, and a big pack's table is larger, so it travels in parts
    // well under that.
    private static final int MAXIMUM_PART_BYTES = 512 * 1024;
    // A weight's float, plus the ID's length prefix (a VarInt, at most 3 bytes for an ID).
    private static final int ENTRY_OVERHEAD_BYTES = Float.BYTES + 3;
    private static volatile Map<Item, ItemWeight> weights = Map.of();
    private static volatile NetworkChannel channel;
    // Client: the parts of a table received so far, until its last part arrives.
    private static Map<ResourceLocation, Float> receivedParts = new HashMap<>();

    private ItemWeights() {
    }

    /**
     * Lib's network message: one part of the table of every item's weight, by item ID. Part 0 starts a new table, and
     * the client switches to it once part {@code partCount - 1} arrives.
     */
    public record WeightTable(int part, int partCount, Map<ResourceLocation, Float> weights) {
        boolean isFirst() {
            return part == 0;
        }

        boolean isLast() {
            return part == partCount - 1;
        }
    }

    /** Registers the message on Lib's channel. Called once, during Lib's mod construction. */
    public static void register(NetworkChannel libChannel) {
        channel = libChannel;
        libChannel.registerClientbound(WeightTable.class, new Codec(), ItemWeights::onTablePart);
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
    /**
     * Server: works the table out again from the live recipes and config, and sends it to everyone. If working it out
     * fails, the last table stays, so the server still starts.
     */
    public static void recompute(MinecraftServer server) {
        LibServerConfig.WeightSettings settings = LibServerConfig.get().weights;
        WeightCalculator.RawDefaults rawDefaults = new WeightCalculator.RawDefaults(settings.blockStackWeight.get(), settings.itemStackWeight.get());
        try {
            weights = Map.copyOf(WeightCalculator.compute(ResourceIds.allItems(), server.getRecipeManager(), server.registryAccess(),
                    parseOverrides(settings.overrides.get()), rawDefaults));
        } catch (RuntimeException failure) {
            LOG.error(LibLogCategories.WEIGHT, "weights not computed, keeping the last table", "reason", String.valueOf(failure));
            return;
        }
        long fromRecipes = weights.values().stream().filter(weight -> weight.source() == WeightSource.RECIPE).count();
        LOG.debug(LibLogCategories.WEIGHT, "weights computed", "items", weights.size(), "fromRecipes", fromRecipes);
        if (channel != null) {
            List<WeightTable> parts = tableParts();
            parts.forEach(channel::sendToAllPlayers);
            LOG.debug(LibLogCategories.WEIGHT, "weights sent", "parts", parts.size());
        }
    }

    /** Server: sends the table to one player (as they join). */
    public static void sendTo(ServerPlayer player) {
        if (channel != null && !weights.isEmpty()) {
            tableParts().forEach(part -> channel.sendToPlayer(player, part));
        }
    }

    /** The table split into messages, each well under Minecraft's size limit. */
    public static List<WeightTable> tableParts() {
        List<Map<ResourceLocation, Float>> partWeights = new ArrayList<>();
        Map<ResourceLocation, Float> current = new HashMap<>();
        int currentBytes = 0;
        for (Map.Entry<Item, ItemWeight> entry : weights.entrySet()) {
            ResourceLocation itemId = ResourceIds.itemId(entry.getKey());
            int entryBytes = itemId.toString().length() + ENTRY_OVERHEAD_BYTES;
            if (currentBytes + entryBytes > MAXIMUM_PART_BYTES && !current.isEmpty()) {
                partWeights.add(current);
                current = new HashMap<>();
                currentBytes = 0;
            }
            current.put(itemId, (float) entry.getValue().weight());
            currentBytes += entryBytes;
        }
        partWeights.add(current);
        List<WeightTable> parts = new ArrayList<>();
        for (int part = 0; part < partWeights.size(); part++) {
            parts.add(new WeightTable(part, partWeights.size(), partWeights.get(part)));
        }
        return parts;
    }

    // Parts arrive in order on one connection; a new part 0 drops a table that never finished.
    private static void onTablePart(WeightTable part) {
        if (part.isFirst()) {
            receivedParts = new HashMap<>();
        }
        receivedParts.putAll(part.weights());
        if (part.isLast()) {
            onTable(receivedParts);
            receivedParts = new HashMap<>();
        }
    }

    // The table replaces the client's. On an integrated server the client shares the server's table: matching weights
    // keep their source, which only the server knows.
    private static void onTable(Map<ResourceLocation, Float> table) {
        Map<Item, ItemWeight> current = weights;
        Map<Item, ItemWeight> received = new HashMap<>();
        table.forEach((itemId, weight) -> ResourceIds.item(itemId).ifPresent(item -> {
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
            buffer.writeVarInt(message.part());
            buffer.writeVarInt(message.partCount());
            buffer.writeMap(message.weights(), FriendlyByteBuf::writeResourceLocation, (output, weight) -> output.writeFloat(weight));
        }

        @Override
        public WeightTable decode(FriendlyByteBuf buffer) {
            return new WeightTable(buffer.readVarInt(), buffer.readVarInt(), buffer.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readFloat));
        }
    }
}
