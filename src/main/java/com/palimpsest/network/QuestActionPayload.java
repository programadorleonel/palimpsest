package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> Server mission & navigation menu action:
 *  action 0 = Select active tracked quest (param = questId)
 *  action 1 = Translocate directly to the selected mission's sector (param = questId)
 *  action 2 = Translocate directly to a Sector ID from the Radar/Codex map (param = sectorId 0..6)
 */
public record QuestActionPayload(int action, int param) implements CustomPacketPayload {

    public static final Type<QuestActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "quest_action")
    );

    public static final StreamCodec<ByteBuf, QuestActionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> { buf.writeInt(p.action); buf.writeInt(p.param); },
            buf -> new QuestActionPayload(buf.readInt(), buf.readInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
