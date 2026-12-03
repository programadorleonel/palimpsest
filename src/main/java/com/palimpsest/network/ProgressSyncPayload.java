package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.data.PalimpsestProgressData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ProgressSyncPayload(
        boolean hasGeneAuth,
        int memorySync,
        int threatLevel,
        int verticalDepth,
        int defeatedBosses,
        boolean abyssalUnlocked,
        int teleportJamTicks
) implements CustomPacketPayload {

    public static final Type<ProgressSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "progress_sync")
    );

    public static final StreamCodec<ByteBuf, ProgressSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.hasGeneAuth);
                buf.writeInt(p.memorySync);
                buf.writeInt(p.threatLevel);
                buf.writeInt(p.verticalDepth);
                buf.writeInt(p.defeatedBosses);
                buf.writeBoolean(p.abyssalUnlocked);
                buf.writeInt(p.teleportJamTicks);
            },
            buf -> new ProgressSyncPayload(
                    buf.readBoolean(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readInt()
            )
    );

    public static ProgressSyncPayload fromData(PalimpsestProgressData d) {
        return new ProgressSyncPayload(
                d.hasGeneAuthorization(),
                d.memorySyncPercent(),
                d.networkThreatLevel(),
                d.verticalLayerDepth(),
                d.defeatedMainBossCount(),
                d.isAbyssalUnlocked(),
                d.teleportJamTicks()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
