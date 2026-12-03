package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent from server on entity death to spawn client-side rigid-body dismembered limbs
 * carrying the exact impulse vector of the killing blow / GBE blast.
 */
public record RagdollDeathPayload(
        String entityTexKey,
        double x, double y, double z,
        float scale,
        double impX, double impY, double impZ
) implements CustomPacketPayload {

    public static final Type<RagdollDeathPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "ragdoll_death")
    );

    public static final StreamCodec<ByteBuf, RagdollDeathPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                ByteBufCodecs.STRING_UTF8.encode(buf, p.entityTexKey);
                buf.writeDouble(p.x);
                buf.writeDouble(p.y);
                buf.writeDouble(p.z);
                buf.writeFloat(p.scale);
                buf.writeDouble(p.impX);
                buf.writeDouble(p.impY);
                buf.writeDouble(p.impZ);
            },
            buf -> new RagdollDeathPayload(
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
