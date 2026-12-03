package com.impact.realisticinventory.network;

import com.impact.lib.network.MessageCodec;
import net.minecraft.network.FriendlyByteBuf;

/** Client to server: number key {@code pocket + 1} was pressed, swap the main hand with that pocket. */
public record PocketSwapMessage(int pocket) {
    public static final MessageCodec<PocketSwapMessage> CODEC = new MessageCodec<>() {
        @Override
        public void encode(PocketSwapMessage message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.pocket());
        }

        @Override
        public PocketSwapMessage decode(FriendlyByteBuf buffer) {
            return new PocketSwapMessage(buffer.readVarInt());
        }
    };
}
