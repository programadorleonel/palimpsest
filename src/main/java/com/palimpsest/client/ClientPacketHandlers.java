package com.palimpsest.client;

import com.palimpsest.client.physics.DebrisParticleManager;
import com.palimpsest.client.physics.RagdollManager;
import com.palimpsest.client.vfx.PalimpsestPostShader;
import com.palimpsest.client.vfx.PalimpsestVfxEngine;
import com.palimpsest.client.vfx.VolumetricBeamRenderer;
import com.palimpsest.client.weapon.FirstPersonWeaponState;
import com.palimpsest.network.BandClearPayload;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.network.DebrisBurstPayload;
import com.palimpsest.network.EpochSyncPayload;
import com.palimpsest.network.IntroTriggerPayload;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.network.QuestSyncPayload;
import com.palimpsest.network.RagdollDeathPayload;
import com.palimpsest.network.SectorBannerPayload;
import com.palimpsest.network.StratumBandSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class ClientPacketHandlers {

    private ClientPacketHandlers() {}

    public static void handleProgress(ProgressSyncPayload p) {
        ClientPalimpsestState.hasGeneAuth = p.hasGeneAuth();
        ClientPalimpsestState.memorySync = p.memorySync();
        ClientPalimpsestState.threatLevel = p.threatLevel();
        ClientPalimpsestState.verticalDepth = p.verticalDepth();
        ClientPalimpsestState.defeatedBosses = p.defeatedBosses();
        ClientPalimpsestState.abyssalUnlocked = p.abyssalUnlocked();
        ClientPalimpsestState.teleportJamTicks = p.teleportJamTicks();
    }

    public static void handleIntro(IntroTriggerPayload p) {
        ClientPalimpsestState.triggerIntro(p.mode());
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            mc.level.playLocalSound(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    p.mode() == 0 ? ModSounds.INTRO_DRONE.get() : ModSounds.ENDING_CHIME.get(),
                    SoundSource.AMBIENT, 0.9F, 0.95F, false
            );
        }
    }

    public static void handleSectorBanner(SectorBannerPayload p) {
        ClientPalimpsestState.triggerBanner(p.title(), p.subtitle());
    }

    public static void handleQuestSync(QuestSyncPayload p) {
        ClientPalimpsestState.questCompletedMask = p.completedMask();
        ClientPalimpsestState.activeQuestId = p.activeQuestId();
        ClientPalimpsestState.questTargetX = p.targetX();
        ClientPalimpsestState.questTargetY = p.targetY();
        ClientPalimpsestState.questTargetZ = p.targetZ();
        ClientPalimpsestState.visitedSectorsMask = p.visitedSectorsMask();
    }

    public static void handleStratumBandSync(StratumBandSyncPayload p) {
        VerticalStratumClientHandler.handleBandSync(p);
    }

    public static void handleBandClear(BandClearPayload p) {
        VerticalStratumClientHandler.handleBandClear(p);
    }

    public static void handleEpochSync(EpochSyncPayload p) {
        VerticalStratumClientHandler.handleEpochSync(p);
    }

    public static void handleNarrativeSync(com.palimpsest.network.NarrativeSyncPayload p) {
        ClientPalimpsestState.currentAct = p.currentAct();
        ClientPalimpsestState.storyStepsMask = p.storyStepsMask();
        ClientPalimpsestState.unlockedLogsMask = p.unlockedLogsMask();
        ClientPalimpsestState.safeguardAlert = p.safeguardAlert();
        ClientPalimpsestState.signaturesDelivered = p.signaturesDelivered();
        ClientPalimpsestState.siliconDecrypted = p.siliconDecrypted();
        ClientPalimpsestState.recognizedBearer = p.recognizedBearer();
    }

    public static void handleWorldStateSync(com.palimpsest.network.WorldStateSyncPayload p) {
        ClientPalimpsestState.powerPhase = p.powerPhase();
        ClientPalimpsestState.powerTicksRemaining = p.phaseTicksRemaining();
        if (p.flickerTicks() > ClientPalimpsestState.powerFlickerTicks) {
            ClientPalimpsestState.powerFlickerTicks = p.flickerTicks();
        }
        com.palimpsest.worldgen.SafeZoneRegistry.setPlayerSafeZoneEntries(p.playerSafeZones());
    }

    public static void handleRagdoll(RagdollDeathPayload p) {
        RagdollManager.spawnDismemberment(p);
        PalimpsestVfxEngine.spawnSparkShower(p.x(), p.y() + 1.0, p.z(), 24, 0.45F, 255, 198, 102);
    }

    public static void handleDebris(DebrisBurstPayload p) {
        DebrisParticleManager.spawnDebrisBurst(p);
        PalimpsestVfxEngine.spawnSparkShower(p.originX(), p.originY(), p.originZ(), 18, 0.52F, 255, 148, 66);
    }

    public static void handleBeam(BeamVisualPayload p) {
        // 1. Spawn true Volumetric 3D Cylindrical Laser + Shockwave Rings + Impact Flare (ZERO square particles!)
        VolumetricBeamRenderer.spawnBeam(p);

        // 2. Spawn bouncing electric motion-trail sparks at impact strike point!
        int sr = p.style() == 1 ? 82 : (p.style() == 2 ? 246 : 255);
        int sg = p.style() == 1 ? 236 : (p.style() == 2 ? 210 : 124);
        int sb = p.style() == 1 ? 255 : (p.style() == 2 ? 112 : 56);
        PalimpsestVfxEngine.spawnSparkShower(p.endX(), p.endY(), p.endZ(), 22 + p.powerLevel() * 10, 0.55F, sr, sg, sb);

        // 3. Camera shake + heavy physical weapon recoil + GLSL screen-space heat distortion shockwave!
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            Vec3 start = new Vec3(p.startX(), p.startY(), p.startZ());
            double dist = mc.player.position().distanceTo(start);
            if (dist < 4.5) {
                float kickZ = (p.style() == 0) ? (0.14F + p.powerLevel() * 0.055F) : 0.12F;
                float kickP = (p.style() == 0) ? (6.5F + p.powerLevel() * 3.2F) : 6.0F;
                FirstPersonWeaponState.triggerRecoil(kickZ, kickP);
            }
            if ((p.style() == 0 || p.style() == 3) && dist < 64.0) {
                float falloff = (float) (1.0 - dist / 64.0);
                ClientPalimpsestState.triggerShake(10 + p.powerLevel() * 4, (1.4F + p.powerLevel() * 1.1F) * falloff);
                PalimpsestPostShader.triggerDistortionShock(Math.min(1.0F, (0.35F + p.powerLevel() * 0.18F) * falloff));
            }
        }
    }
}
