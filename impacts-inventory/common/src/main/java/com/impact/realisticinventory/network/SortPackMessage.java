package com.impact.realisticinventory.network;

import com.impact.lib.network.MessageCodec;
import net.minecraft.network.FriendlyByteBuf;

/** Client to server: sort the open pack (the pack screen's sort button). */
public record SortPackMessage() {
    public static final MessageCodec<SortPackMessage> CODEC = new MessageCodec<>() {
        @Override
        public void encode(SortPackMessage message, FriendlyByteBuf buffer) {
        }

        @Override
        public SortPackMessage decode(FriendlyByteBuf buffer) {
            return new SortPackMessage();
        }
    };
}
