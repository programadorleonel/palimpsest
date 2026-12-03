package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Synchronizes the unbounded infinite vertical Super-Epoch (each epoch = 3,840 continuous blocks!)
 * when crossing ±1,920 (deltaEpoch = +1 UP, -1 DOWN, or 0 login sync).
 */
public record EpochSyncPayload(long activeEpoch, int deltaEpoch) implements CustomPacketPayload {

    public static final Type<EpochSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "epoch_sync")
    );

    public static final StreamCodec<ByteBuf, EpochSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeLong(p.activeEpoch);
                buf.writeByte(p.deltaEpoch);
            },
            buf -> new EpochSyncPayload(buf.readLong(), buf.readByte())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
