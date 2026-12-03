package com.palimpsest.network;

import com.palimpsest.PalimpsestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * v1.2.0 Live Megastructure World State Sync Payload!
 * Synchronizes the active Power Grid Phase (0=NOMINAL, 1=POWER_SURGE, 2=BLACKOUT),
 * remaining ticks in current phase, transition flicker ticks, and active player-built Portable Safe Zones.
 */
public record WorldStateSyncPayload(
        int powerPhase,
        int phaseTicksRemaining,
        int flickerTicks,
        List<BlockPos> playerSafeZones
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
            List<BlockPos> zones = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                zones.add(buf.readBlockPos());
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
                buf.writeBlockPos(value.playerSafeZones().get(i));
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
