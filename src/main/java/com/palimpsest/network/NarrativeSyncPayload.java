package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.data.PalimpsestNarrativeData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Synchronizes the player's persistent BLAME! 4-Act Campaign state, unlocked Codex logs,
 * Safeguard Alert Level, and Recognized Bearer flag from server to client.
 */
public record NarrativeSyncPayload(
        int currentAct,
        int storyStepsMask,
        int unlockedLogsMask,
        int safeguardAlert,
        int signaturesDelivered,
        int siliconDecrypted,
        boolean recognizedBearer
) implements CustomPacketPayload {

    public static final Type<NarrativeSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "narrative_sync")
    );

    public static final StreamCodec<ByteBuf, NarrativeSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.currentAct);
                buf.writeInt(p.storyStepsMask);
                buf.writeInt(p.unlockedLogsMask);
                buf.writeInt(p.safeguardAlert);
                buf.writeInt(p.signaturesDelivered);
                buf.writeInt(p.siliconDecrypted);
                buf.writeBoolean(p.recognizedBearer);
            },
            buf -> new NarrativeSyncPayload(
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readBoolean()
            )
    );

    public static NarrativeSyncPayload fromData(PalimpsestNarrativeData d) {
        return new NarrativeSyncPayload(
                d.currentAct(), d.storyStepsMask(), d.unlockedLogsMask(),
                d.safeguardAlert(), d.signaturesDelivered(), d.siliconDecrypted(),
                d.recognizedBearer()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
