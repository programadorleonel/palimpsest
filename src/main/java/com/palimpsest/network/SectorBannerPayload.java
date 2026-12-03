package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SectorBannerPayload(String title, String subtitle, int sectorId) implements CustomPacketPayload {

    public static final Type<SectorBannerPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "sector_banner")
    );

    public static final StreamCodec<ByteBuf, SectorBannerPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SectorBannerPayload::title,
            ByteBufCodecs.STRING_UTF8, SectorBannerPayload::subtitle,
            ByteBufCodecs.VAR_INT, SectorBannerPayload::sectorId,
            SectorBannerPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
