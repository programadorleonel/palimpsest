package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Tiny 11-byte packet instructing the client (and Sodium 0.8+) to unload a distant vertical band
 * (> 512m away vertically) back to empty air sections, enforcing a strict vertical memory/GPU ceiling!
 */
public record BandClearPayload(int chunkX, int chunkZ, int startSectionIdx, int sectionCount) implements CustomPacketPayload {

    public static final Type<BandClearPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "band_clear")
    );

    public static final StreamCodec<ByteBuf, BandClearPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.chunkX);
                buf.writeInt(p.chunkZ);
                buf.writeShort(p.startSectionIdx);
                buf.writeByte(p.sectionCount);
            },
            buf -> new BandClearPayload(buf.readInt(), buf.readInt(), buf.readShort(), buf.readByte())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
