package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record QuestSyncPayload(
        int completedMask,
        int activeQuestId,
        int targetX,
        int targetY,
        int targetZ,
        int visitedSectorsMask
) implements CustomPacketPayload {

    public static final Type<QuestSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "quest_sync")
    );

    public static final StreamCodec<ByteBuf, QuestSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.completedMask);
                buf.writeInt(p.activeQuestId);
                buf.writeInt(p.targetX);
                buf.writeInt(p.targetY);
                buf.writeInt(p.targetZ);
                buf.writeInt(p.visitedSectorsMask);
            },
            buf -> new QuestSyncPayload(
                    buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
