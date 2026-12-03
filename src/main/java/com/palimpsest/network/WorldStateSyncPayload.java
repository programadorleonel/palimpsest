package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * v1.3.0 Live Megastructure World State Sync Payload!
 * Synchronizes Power Grid Phase + full Player-Built Named Safe Zones (position, name, radius & 3D perimeter flag).
 */
public record WorldStateSyncPayload(
        int powerPhase,
        int phaseTicksRemaining,
        int flickerTicks,
        List<SafeZoneRegistry.PlayerSafeZone> playerSafeZones
) implements CustomPacketPayload {

    public static final Type<WorldStateSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "world_state_sync"));

    public static final StreamCodec<FriendlyByteBuf, WorldStateSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WorldStateSyncPayload decode(FriendlyByteBuf buf) {
            int phase = buf.readVarInt();
            int ticks = buf.readVarInt();
            int flicker = buf.readVarInt();
            int count = Math.min(128, Math.max(0, buf.readVarInt()));
            List<SafeZoneRegistry.PlayerSafeZone> zones = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                BlockPos bp = buf.readBlockPos();
                String name = buf.readUtf(32);
                int radius = Math.max(10, Math.min(32, buf.readVarInt()));
                boolean perim = buf.readBoolean();
                zones.add(new SafeZoneRegistry.PlayerSafeZone(bp, name, radius, perim));
            }
            return new WorldStateSyncPayload(phase, ticks, flicker, zones);
        }

        @Override
        public void encode(FriendlyByteBuf buf, WorldStateSyncPayload value) {
            buf.writeVarInt(value.powerPhase());
            buf.writeVarInt(value.phaseTicksRemaining());
            buf.writeVarInt(value.flickerTicks());
            int count = Math.min(128, value.playerSafeZones().size());
            buf.writeVarInt(count);
            for (int i = 0; i < count; i++) {
                SafeZoneRegistry.PlayerSafeZone z = value.playerSafeZones().get(i);
                buf.writeBlockPos(z.pos());
                buf.writeUtf(z.name(), 32);
                buf.writeVarInt(z.radius());
                buf.writeBoolean(z.showPerimeter());
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
