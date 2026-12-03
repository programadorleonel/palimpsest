package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Compact batched payload streaming blasted megastructure blocks to clients so they shatter
 * into real 3D textured tumbling mesh fragments with terrain collision.
 */
public record DebrisBurstPayload(
        int[] packedCoords,   // length = count * 3 (x, y, z)
        int[] blockStateIds,  // length = count (Block.getId)
        double originX, double originY, double originZ,
        float blastForce
) implements CustomPacketPayload {

    public static final Type<DebrisBurstPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "debris_burst")
    );

    public static final StreamCodec<ByteBuf, DebrisBurstPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                int count = Math.min(48, p.blockStateIds.length);
                buf.writeInt(count);
                for (int i = 0; i < count; i++) {
                    buf.writeInt(p.packedCoords[i * 3]);
                    buf.writeInt(p.packedCoords[i * 3 + 1]);
                    buf.writeInt(p.packedCoords[i * 3 + 2]);
                    buf.writeInt(p.blockStateIds[i]);
                }
                buf.writeDouble(p.originX);
                buf.writeDouble(p.originY);
                buf.writeDouble(p.originZ);
                buf.writeFloat(p.blastForce);
            },
            buf -> {
                int count = Math.min(64, Math.max(0, buf.readInt()));
                int[] coords = new int[count * 3];
                int[] states = new int[count];
                for (int i = 0; i < count; i++) {
                    coords[i * 3] = buf.readInt();
                    coords[i * 3 + 1] = buf.readInt();
                    coords[i * 3 + 2] = buf.readInt();
                    states[i] = buf.readInt();
                }
                return new DebrisBurstPayload(
                        coords, states,
                        buf.readDouble(), buf.readDouble(), buf.readDouble(),
                        buf.readFloat()
                );
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
