package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Compact zero-teleportation vertical chunk-band update carrying ONLY the 7 or 8 newly generated
 * LevelChunkSections (128 vertical blocks) for a chunk at its true world Y coordinates!
 */
public record StratumBandSyncPayload(
        int chunkX,
        int chunkZ,
        int startSectionIdx,
        int sectionCount,
        byte[] sectionBytes
) implements CustomPacketPayload {

    public static final Type<StratumBandSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "stratum_band_sync")
    );

    public static final StreamCodec<FriendlyByteBuf, StratumBandSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.chunkX);
                buf.writeInt(p.chunkZ);
                buf.writeShort(p.startSectionIdx);
                buf.writeByte(p.sectionCount);
                buf.writeByteArray(p.sectionBytes);
            },
            buf -> new StratumBandSyncPayload(
                    buf.readInt(),
                    buf.readInt(),
                    buf.readShort(),
                    buf.readByte(),
                    buf.readByteArray(524288)
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
