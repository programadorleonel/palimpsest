package com.palimpsest.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * ZERO-FOG crystal-clear atmospheric vision across all loaded chunks (both FOG_TERRAIN & FOG_SKY),
 * paired with subtle background backdrop sky color, GBE camera shake, sector-specific soundscapes,
 * and intimate close breathing audio when pursued.
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PalimpsestAtmosphereHandler {

    private static float curR = 0.62F, curG = 0.65F, curB = 0.69F;
    private static float curNearRatio = 0.62F, curFarRatio = 1.18F;
    private static int ambientTimer = 140;
    private static int breathTimer = 80;

    private PalimpsestAtmosphereHandler() {}

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null || !PalimpsestBiomes.isInPalimpsest(level)) return;

        PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(level, player.blockPosition());
        float tr, tg, tb;
        switch (sector) {
            case CLASSICAL_RUINS -> { tr = 0.78F; tg = 0.75F; tb = 0.69F; }
            case IVORY_CITADEL -> { tr = 0.90F; tg = 0.89F; tb = 0.86F; }
            case GOTHIC_VICTORIAN -> { tr = 0.42F; tg = 0.34F; tb = 0.27F; }
            case AQUATIC_AQUEDUCTS -> { tr = 0.16F; tg = 0.32F; tb = 0.38F; }
            case CONDUIT_JUNGLE -> { tr = 0.26F; tg = 0.28F; tb = 0.31F; }
            case VERTICAL_ELEVATORS -> { tr = 0.24F; tg = 0.29F; tb = 0.36F; }
            case LABYRINTH_STAIRS -> { tr = 0.28F; tg = 0.26F; tb = 0.36F; }
            case MEGADECK_EXPANSE -> { tr = 0.19F; tg = 0.23F; tb = 0.29F; }
            case MONOLITH_FIELD -> { tr = 0.38F; tg = 0.40F; tb = 0.44F; }
            case TECTONIC_FISSURE -> { tr = 0.26F; tg = 0.19F; tb = 0.17F; }
            case SERVICE_SHAFTS -> { tr = 0.20F; tg = 0.23F; tb = 0.26F; }
            case HOLOGRAPHIC_SECTOR -> { tr = 0.05F; tg = 0.18F; tb = 0.28F; }
            case CORRUPTED_INFECTION -> { tr = 0.18F; tg = 0.05F; tb = 0.12F; }
            case CYBER_MEGACITY -> { tr = 0.06F; tg = 0.09F; tb = 0.15F; }
            case BLACK_HORIZON -> { tr = 0.012F; tg = 0.012F; tb = 0.018F; }
            case OBSIDIAN_EXPANSE -> { tr = 0.015F; tg = 0.016F; tb = 0.024F; }
            case ABYSSAL_VOID -> { tr = 0.018F; tg = 0.014F; tb = 0.028F; }
            default -> { tr = 0.32F; tg = 0.35F; tb = 0.39F; } // BRUTALIST_INDUSTRIAL
        }

        // v1.2.0 Living Power Grid Cycle Fog Color Shift (Blackout abyss vs. High-Voltage Surge cyan glow!)
        int pPhase = ClientPalimpsestState.powerPhase;
        boolean inSafe = com.palimpsest.worldgen.SafeZoneRegistry.isInsideAnySafeZone(level, player.getX(), player.getY(), player.getZ());
        if (!inSafe) {
            if (pPhase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_BLACKOUT) {
                tr *= 0.22F; tg *= 0.24F; tb *= 0.30F;
            } else if (pPhase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_POWER_SURGE) {
                tr = Math.min(1.0F, tr * 0.90F + 0.05F);
                tg = Math.min(1.0F, tg * 1.04F + 0.09F);
                tb = Math.min(1.0F, tb * 1.18F + 0.14F);
            }
        }

        curR = Mth.lerp(0.04F, curR, tr);
        curG = Mth.lerp(0.04F, curG, tg);
        curB = Mth.lerp(0.04F, curB, tb);

        event.setRed(curR);
        event.setGreen(curG);
        event.setBlue(curB);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null || !PalimpsestBiomes.isInPalimpsest(level)) return;

        // v1.1.3 Distant-Horizons-Friendly Cinematic Atmospheric Aerial Perspective per Sector & Depth!
        // Keeps nearby corridors & Boss Colosseums razor-sharp while distant kilometers of Megastructure
        // fade smoothly into cold abyssal mist, damp aqueduct vapor, or static cyan-gold haze!
        PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(level, player.blockPosition());
        float targetNear, targetFar;
        switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL, MONOLITH_FIELD -> { targetNear = 0.72F; targetFar = 1.40F; }
            case MEGADECK_EXPANSE, CYBER_MEGACITY, HOLOGRAPHIC_SECTOR -> { targetNear = 0.64F; targetFar = 1.32F; }
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE, GOTHIC_VICTORIAN -> { targetNear = 0.48F; targetFar = 1.08F; }
            case CORRUPTED_INFECTION, TECTONIC_FISSURE -> { targetNear = 0.44F; targetFar = 1.02F; }
            case ABYSSAL_VOID, BLACK_HORIZON, OBSIDIAN_EXPANSE -> { targetNear = 0.38F; targetFar = 0.96F; }
            default -> { targetNear = 0.58F; targetFar = 1.24F; } // BRUTALIST_INDUSTRIAL / SERVICE_SHAFTS
        }

        // Subterranean deep-stratum compression (below Y = -350m feels denser and more oppressive)
        long trueY = ClientPalimpsestState.activeEpoch * com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN + player.getBlockY();
        if (trueY < -350L) {
            float depthFactor = Mth.clamp((float) ((-350L - trueY) / 1400.0), 0.0F, 0.22F);
            targetNear = Math.max(0.28F, targetNear - depthFactor);
            targetFar = Math.max(0.82F, targetFar - depthFactor * 0.85F);
        }

        // v1.2.0 Blackout closes atmospheric mist inward dramatically outside Safe Zones!
        if (ClientPalimpsestState.powerPhase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_BLACKOUT
                && !com.palimpsest.worldgen.SafeZoneRegistry.isInsideAnySafeZone(level, player.getX(), player.getY(), player.getZ())) {
            targetNear = Math.min(targetNear, 0.16F);
            targetFar = Math.min(targetFar, 0.54F);
        }

        curNearRatio = Mth.lerp(0.03F, curNearRatio, targetNear);
        curFarRatio = Mth.lerp(0.03F, curFarRatio, targetFar);

        float viewDist = Math.max(96.0F, mc.gameRenderer.getRenderDistance());
        event.setNearPlaneDistance(viewDist * curNearRatio);
        event.setFarPlaneDistance(viewDist * curFarRatio);
        event.setFogShape(FogShape.CYLINDER);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float shake = ClientPalimpsestState.getShakeIntensity();
        if (shake > 0.01F && Minecraft.getInstance().level != null) {
            var r = Minecraft.getInstance().level.random;
            event.setYaw(event.getYaw() + (r.nextFloat() - 0.5F) * 2.0F * shake);
            event.setPitch(event.getPitch() + (r.nextFloat() - 0.5F) * 2.0F * shake);
            event.setRoll(event.getRoll() + (r.nextFloat() - 0.5F) * 1.4F * shake);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientPalimpsestState.tick();

        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || mc.level == null || mc.player == null) return;
        if (!PalimpsestBiomes.isInPalimpsest(mc.level)) return;

        if (--ambientTimer <= 0) {
            ambientTimer = 260 + mc.level.random.nextInt(260);
            PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(mc.level, mc.player.blockPosition());
            SoundEvent sound = switch (sector) {
                case AQUATIC_AQUEDUCTS -> ModSounds.AMBIENT_AQUATIC.get();
                case VERTICAL_ELEVATORS -> ModSounds.AMBIENT_VERTICAL.get();
                case LABYRINTH_STAIRS -> ModSounds.AMBIENT_LABYRINTH.get();
                case ABYSSAL_VOID -> ModSounds.AMBIENT_ABYSSAL.get();
                case GOTHIC_VICTORIAN -> ModSounds.AMBIENT_VICTORIAN.get();
                case CLASSICAL_RUINS -> ModSounds.AMBIENT_CLASSICAL.get();
                default -> ModSounds.AMBIENT_BRUTALIST.get();
            };
            mc.level.playLocalSound(
                    mc.player.getX(), mc.player.getY() - 4.0, mc.player.getZ(),
                    sound, SoundSource.AMBIENT, 0.36F, 0.9F + mc.level.random.nextFloat() * 0.2F, false
            );
        }

        if (--breathTimer <= 0) {
            breathTimer = 80;
            boolean dangerNear = !mc.level.getEntitiesOfClass(Monster.class, mc.player.getBoundingBox().inflate(20.0)).isEmpty();
            if (dangerNear) {
                mc.level.playLocalSound(
                        mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        ModSounds.INTIMATE_BREATH.get(), SoundSource.PLAYERS, 0.40F, 0.95F, false
                );
            }
        }
    }
}
