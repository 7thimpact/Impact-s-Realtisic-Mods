package com.impact.realisticfood.network;

import com.impact.lib.network.MessageCodec;
import com.impact.realisticfood.boiling.SoupState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client, about once a second for each busy pot nearby: where its water's surface is, whether it boils, and
 * whether it holds a soup, so the client can draw bubbles and guess the result of a click, and what's in it, drawn
 * floating on the water.
 */
public record PotStateMessage(BlockPos position, Vec3 surfaceCenter, boolean isBoiling, SoupState soupState, List<ItemStack> floatingItems) {
    /** The most items drawn floating in a pot; a cauldron holds more, but more would only crowd the surface. */
    public static final int MAXIMUM_FLOATING_ITEMS = 8;

    public static final MessageCodec<PotStateMessage> CODEC = new MessageCodec<>() {
        @Override
        public void encode(PotStateMessage message, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(message.position());
            buffer.writeDouble(message.surfaceCenter().x);
            buffer.writeDouble(message.surfaceCenter().y);
            buffer.writeDouble(message.surfaceCenter().z);
            buffer.writeBoolean(message.isBoiling());
            buffer.writeEnum(message.soupState());
            buffer.writeVarInt(message.floatingItems().size());
            message.floatingItems().forEach(buffer::writeItem);
        }

        @Override
        public PotStateMessage decode(FriendlyByteBuf buffer) {
            BlockPos position = buffer.readBlockPos();
            Vec3 surfaceCenter = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
            boolean isBoiling = buffer.readBoolean();
            SoupState soupState = buffer.readEnum(SoupState.class);
            int floatingCount = Math.min(buffer.readVarInt(), MAXIMUM_FLOATING_ITEMS);
            List<ItemStack> floatingItems = new ArrayList<>();
            for (int index = 0; index < floatingCount; index++) {
                floatingItems.add(buffer.readItem());
            }
            return new PotStateMessage(position, surfaceCenter, isBoiling, soupState, List.copyOf(floatingItems));
        }
    };
}
