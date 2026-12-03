package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Mode: 0 = PALIMPSEST 2089 Opening Intro, 1 = Ending A [DESTRUIR], 2 = Ending B [INTEGRAR].
 */
public record IntroTriggerPayload(int mode) implements CustomPacketPayload {

    public static final Type<IntroTriggerPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "intro_trigger")
    );

    public static final StreamCodec<ByteBuf, IntroTriggerPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeInt(p.mode),
            buf -> new IntroTriggerPayload(buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
