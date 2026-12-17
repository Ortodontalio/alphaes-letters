package com.ortodontalio.alphaesletters.handlers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import static com.ortodontalio.alphaesletters.AlphaesLetters.MOD_ID;

public record BlockPositionPayload(BlockPos pos) implements CustomPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockPositionPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, BlockPositionPayload::pos, BlockPositionPayload::new);

    public static final Type<BlockPositionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MOD_ID, "block_pos"));

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
