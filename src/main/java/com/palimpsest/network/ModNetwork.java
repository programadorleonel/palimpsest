package com.palimpsest.network;

import com.palimpsest.client.ClientPacketHandlers;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(ProgressSyncPayload.TYPE, ProgressSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleProgress(p)));

        registrar.playToClient(BeamVisualPayload.TYPE, BeamVisualPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleBeam(p)));

        registrar.playToClient(IntroTriggerPayload.TYPE, IntroTriggerPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleIntro(p)));

        registrar.playToClient(SectorBannerPayload.TYPE, SectorBannerPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleSectorBanner(p)));

        registrar.playToClient(RagdollDeathPayload.TYPE, RagdollDeathPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleRagdoll(p)));

        registrar.playToClient(DebrisBurstPayload.TYPE, DebrisBurstPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleDebris(p)));

        registrar.playToClient(QuestSyncPayload.TYPE, QuestSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleQuestSync(p)));

        registrar.playToClient(StratumBandSyncPayload.TYPE, StratumBandSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleStratumBandSync(p)));

        registrar.playToClient(BandClearPayload.TYPE, BandClearPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleBandClear(p)));

        registrar.playToClient(EpochSyncPayload.TYPE, EpochSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleEpochSync(p)));

        registrar.playToClient(NarrativeSyncPayload.TYPE, NarrativeSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleNarrativeSync(p)));

        registrar.playToClient(WorldStateSyncPayload.TYPE, WorldStateSyncPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> ClientPacketHandlers.handleWorldStateSync(p)));

        registrar.playToServer(QuestActionPayload.TYPE, QuestActionPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) ServerPacketHandlers.handleQuestAction(sp, p);
                }));

        registrar.playToServer(SynthesizeItemPayload.TYPE, SynthesizeItemPayload.STREAM_CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) ServerPacketHandlers.handleSynthesize(sp, p);
                }));
    }
}
