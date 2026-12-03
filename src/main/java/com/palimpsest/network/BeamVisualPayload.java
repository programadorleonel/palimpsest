package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Style: 0 = GBE Gravitational Beam, 1 = Electro-Rifle Lightning Chain, 2 = Acoustic Resonance Sonic Wave.
 */
public record BeamVisualPayload(
        double startX, double startY, double startZ,
        double endX, double endY, double endZ,
        int powerLevel,
        int style
) implements CustomPacketPayload {

    public static final Type<BeamVisualPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "beam_visual")
    );

    public static final StreamCodec<ByteBuf, BeamVisualPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeDouble(p.startX);
                buf.writeDouble(p.startY);
                buf.writeDouble(p.startZ);
                buf.writeDouble(p.endX);
                buf.writeDouble(p.endY);
                buf.writeDouble(p.endZ);
                buf.writeInt(p.powerLevel);
                buf.writeInt(p.style);
            },
            buf -> new BeamVisualPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
