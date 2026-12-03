package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> Server one-click blueprint synthesis request from SynthesizerScreen.
 */
public record SynthesizeItemPayload(int recipeIndex) implements CustomPacketPayload {

    public static final Type<SynthesizeItemPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "synthesize_item")
    );

    public static final StreamCodec<ByteBuf, SynthesizeItemPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeInt(p.recipeIndex),
            buf -> new SynthesizeItemPayload(buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
