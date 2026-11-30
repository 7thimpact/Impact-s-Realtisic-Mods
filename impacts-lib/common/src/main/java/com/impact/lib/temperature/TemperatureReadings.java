package com.impact.lib.temperature;

import com.impact.lib.client.TemperatureReadingsClient;
import com.impact.lib.network.MessageCodec;
import com.impact.lib.network.NetworkChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Container temperatures sent to the client. Opening a container sends its word (Cold, Warm...), or the exact reading
 * when a Thermometer is attached. While a player looks at a container, their client asks about it once a second, and
 * the server answers with the exact reading when a Thermometer is attached to it.
 */
public final class TemperatureReadings {
    private static final double LOOK_REACH_SQUARED = 8.0 * 8.0;
    private static volatile NetworkChannel channel;

    private TemperatureReadings() {
    }

    /** The open container's temperature: an exact reading only when a Thermometer is attached. */
    public record ScreenReading(int containerId, double fahrenheit, boolean isExact) {
    }

    /** The client looks at a block. */
    public record LookRequest(BlockPos position) {
    }

    /** The exact reading of a looked-at container with a Thermometer, or nothing. */
    public record LookReading(BlockPos position, OptionalDouble fahrenheit) {
    }

    /** Registers the messages on Lib's channel. Called once, during Lib's mod construction. */
    public static void register(NetworkChannel libChannel) {
        channel = libChannel;
        libChannel.registerClientbound(ScreenReading.class, new ScreenReadingCodec(), message -> TemperatureReadingsClient.onScreenReading(message));
        libChannel.registerServerbound(LookRequest.class, new LookRequestCodec(), TemperatureReadings::onLookRequest);
        libChannel.registerClientbound(LookReading.class, new LookReadingCodec(), message -> TemperatureReadingsClient.onLookReading(message));
    }

    /** Server: a player opened a menu on this container; tells their client its temperature. */
    public static void sendScreenReading(ServerPlayer player, int containerId, ServerLevel level, BlockPos position, Container container) {
        if (channel == null) {
            return;
        }
        double fahrenheit = ContainerTemperatures.temperatureOf(level, position, container);
        boolean isExact = ContainerTemperatures.of(level).thermometerAt(position).isPresent();
        channel.sendToPlayer(player, new ScreenReading(containerId, fahrenheit, isExact));
    }

    /** Client: asks about the looked-at block. */
    public static void requestLookReading(BlockPos position) {
        if (channel != null) {
            channel.sendToServer(new LookRequest(position));
        }
    }

    private static void onLookRequest(LookRequest request, ServerPlayer player) {
        BlockPos position = request.position();
        ServerLevel level = player.serverLevel();
        boolean isInReach = player.distanceToSqr(position.getCenter()) <= LOOK_REACH_SQUARED && level.isLoaded(position);
        Optional<Container> container = isInReach ? containerAt(level, position) : Optional.empty();
        boolean hasThermometer = container.isPresent() && ContainerTemperatures.of(level).thermometerAt(position).isPresent();
        OptionalDouble reading = hasThermometer
                ? OptionalDouble.of(ContainerTemperatures.temperatureOf(level, position, container.get())) : OptionalDouble.empty();
        channel.sendToPlayer(player, new LookReading(position, reading));
    }

    private static Optional<Container> containerAt(ServerLevel level, BlockPos position) {
        BlockEntity blockEntity = level.getBlockEntity(position);
        return blockEntity instanceof Container container ? Optional.of(container) : Optional.empty();
    }

    private static final class ScreenReadingCodec implements MessageCodec<ScreenReading> {
        @Override
        public void encode(ScreenReading message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.containerId());
            buffer.writeDouble(message.fahrenheit());
            buffer.writeBoolean(message.isExact());
        }

        @Override
        public ScreenReading decode(FriendlyByteBuf buffer) {
            return new ScreenReading(buffer.readVarInt(), buffer.readDouble(), buffer.readBoolean());
        }
    }

    private static final class LookRequestCodec implements MessageCodec<LookRequest> {
        @Override
        public void encode(LookRequest message, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(message.position());
        }

        @Override
        public LookRequest decode(FriendlyByteBuf buffer) {
            return new LookRequest(buffer.readBlockPos());
        }
    }

    private static final class LookReadingCodec implements MessageCodec<LookReading> {
        @Override
        public void encode(LookReading message, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(message.position());
            buffer.writeBoolean(message.fahrenheit().isPresent());
            message.fahrenheit().ifPresent(buffer::writeDouble);
        }

        @Override
        public LookReading decode(FriendlyByteBuf buffer) {
            BlockPos position = buffer.readBlockPos();
            boolean hasReading = buffer.readBoolean();
            return new LookReading(position, hasReading ? OptionalDouble.of(buffer.readDouble()) : OptionalDouble.empty());
        }
    }
}
