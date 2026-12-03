package com.palimpsest.client.audio;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.EnumMap;
import java.util.Map;

/**
 * v1.1.4 Master Client Dynamic Audio Director (OpenAL TickableSoundInstance Engine)!
 *  - Seamless Crossfading Sector Soundscapes (Megastructure Drone, High-Energy, Urban Ruins, Silicon, Safe Zone)
 *  - Acoustic Safe-Zone Isolation (muffles exterior chaos -> warm allied generator & enclave radio)
 *  - Reactive Safeguard Threat Pulse (68 BPM industrial pulse scaling with Alert Level & nearby hostiles)
 *  - Armor Weight Foley (heavy steel plates/servos vs. light synthetic tactical footsteps)
 *  - Dynamic GBE Charge Loop tracking player & power tier
 *  - Distant Positional Megastructure Groans & Dry Metallic Thunder
 *  - Strict Leak-Free Cleanup on Logout, Dimension Change & Respawn!
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PalimpsestAudioDirector {

    private enum Layer {
        MEGASTRUCTURE,
        HIGH_ENERGY,
        URBAN_RUINS,
        SILICON,
        SAFE_ZONE,
        THREAT_PULSE
    }

    private static final Map<Layer, CrossfadeLoopSoundInstance> ACTIVE_LOOPS = new EnumMap<>(Layer.class);
    private static GbeChargeLoopSoundInstance activeGbeCharge = null;

    private static float nextFoleyWalkDist = 0.0F;
    private static int distantEventTimer = 220;
    private static int tickCounter = 0;
    private static float cachedProxFactor = 0.0F;

    private PalimpsestAudioDirector() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;
        if (mc.isPaused() || player == null || level == null) return;

        if (!PalimpsestBiomes.isInPalimpsest(level)) {
            if (!ACTIVE_LOOPS.isEmpty()) stopAllLoops();
            return;
        }

        tickCounter++;
        SoundManager sm = mc.getSoundManager();

        // 1. Lightweight Geometry Acoustics Probe once per second (open abyss vs. enclosed metal corridor)
        if (tickCounter % 20 == 0) {
            AcousticsProbe.sample(level, player);
        }

        // 2. Determine Active Sector Soundscape + Safe Zone Acoustic Isolation
        boolean inSafeZone = SafeZoneRegistry.isInsideAnySafeZone(level, player.getX(), player.getY(), player.getZ());
        PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(level, player.blockPosition());
        float pitchMod = AcousticsProbe.pitchMod();

        Layer primaryLayer = inSafeZone ? Layer.SAFE_ZONE : switch (sector) {
            case MEGADECK_EXPANSE, CYBER_MEGACITY, HOLOGRAPHIC_SECTOR -> Layer.HIGH_ENERGY;
            case CORRUPTED_INFECTION, LABYRINTH_STAIRS -> Layer.SILICON;
            case CLASSICAL_RUINS, IVORY_CITADEL, GOTHIC_VICTORIAN, AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE, SERVICE_SHAFTS -> Layer.URBAN_RUINS;
            default -> Layer.MEGASTRUCTURE;
        };

        for (Layer layer : new Layer[]{Layer.MEGASTRUCTURE, Layer.HIGH_ENERGY, Layer.URBAN_RUINS, Layer.SILICON, Layer.SAFE_ZONE}) {
            float targetVol = 0.0F;
            if (layer == primaryLayer) {
                targetVol = (layer == Layer.SAFE_ZONE) ? 0.36F : 0.34F;
            } else if (!inSafeZone && layer == Layer.MEGASTRUCTURE && primaryLayer == Layer.URBAN_RUINS) {
                // Subtle distant sub-bass Megastructure undertone underneath open urban vistas
                targetVol = 0.14F * (1.0F - AcousticsProbe.getEnclosure() * 0.65F);
            }
            updateLoop(sm, layer, targetVol, layer == Layer.SAFE_ZONE ? 1.0F : pitchMod, 0.032F);
        }

        // 3. Reactive Safeguard Threat Layer (scans nearby hostiles once/sec instead of every tick!)
        float threatVol = 0.0F;
        float threatPitch = 0.92F;
        if (!inSafeZone && !player.isCreative() && !player.isSpectator()) {
            float alertFactor = Mth.clamp((ClientPalimpsestState.safeguardAlert - 22.0F) / 68.0F, 0.0F, 1.0F);
            if (tickCounter % 20 == 0) {
                cachedProxFactor = 0.0F;
                var hostiles = level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(20.0));
                if (!hostiles.isEmpty()) {
                    double minSq = 20.0 * 20.0;
                    for (Monster m : hostiles) {
                        double d2 = m.distanceToSqr(player);
                        if (d2 < minSq) minSq = d2;
                    }
                    cachedProxFactor = Mth.clamp(1.0F - (float) (Math.sqrt(minSq) / 20.0), 0.0F, 1.0F);
                }
            }
            float intensity = Math.max(alertFactor, cachedProxFactor * 0.72F);
            if (intensity > 0.05F) {
                threatVol = 0.12F + intensity * 0.44F;
                threatPitch = 0.90F + intensity * 0.24F;
            }
        }
        updateLoop(sm, Layer.THREAT_PULSE, threatVol, threatPitch, 0.045F);

        // 4. Armor Weight Foley tied cleanly to player footstep stride (player.walkDist)!
        tickArmorFoley(level, player);

        // 5. Dynamic GBE Continuous Charge Loop while holding & charging GBE
        boolean chargingGbe = player.isUsingItem() && player.getUseItem().getItem() instanceof GravitationalBeamEmitterItem;
        if (chargingGbe) {
            if (activeGbeCharge == null || activeGbeCharge.isStopped() || !sm.isActive(activeGbeCharge)) {
                activeGbeCharge = new GbeChargeLoopSoundInstance(player);
                sm.play(activeGbeCharge);
            }
        } else if (activeGbeCharge != null) {
            activeGbeCharge = null;
        }

        // 6. Distant Colossal Scale Positional Accents (Megastructure Groans & Metallic Thunder)
        if (!inSafeZone && --distantEventTimer <= 0) {
            distantEventTimer = 280 + level.random.nextInt(320);
            double ang = level.random.nextDouble() * Math.PI * 2.0;
            double dist = 32.0 + level.random.nextDouble() * 28.0;
            double sx = player.getX() + Math.cos(ang) * dist;
            double sy = player.getY() + (level.random.nextDouble() - 0.5) * 18.0;
            double sz = player.getZ() + Math.sin(ang) * dist;
            SoundEvent accent = (sector == PalimpsestNoise.SectorType.MEGADECK_EXPANSE
                    || sector == PalimpsestNoise.SectorType.CYBER_MEGACITY)
                    ? ModSounds.DISTANT_THUNDER_METAL.get()
                    : ModSounds.DISTANT_STRUCTURE_GROAN.get();
            level.playLocalSound(sx, sy, sz, accent, SoundSource.AMBIENT, 0.72F, 0.85F + level.random.nextFloat() * 0.25F, false);
        }
    }

    private static void tickArmorFoley(Level level, LocalPlayer player) {
        if (!player.onGround() || player.isCrouching() || player.isPassenger()) {
            nextFoleyWalkDist = player.walkDist + 1.1F;
            return;
        }
        if (player.walkDist < nextFoleyWalkDist - 4.0F) {
            // Reset cleanly on teleport / respawn
            nextFoleyWalkDist = player.walkDist + 1.2F;
            return;
        }
        if (player.walkDist >= nextFoleyWalkDist) {
            nextFoleyWalkDist = player.walkDist + (player.isSprinting() ? 1.55F : 1.85F);
            int armorPieces = 0;
            for (ItemStack arm : player.getArmorSlots()) {
                if (!arm.isEmpty()) armorPieces++;
            }
            boolean heavy = armorPieces >= 2;
            SoundEvent foley = heavy ? ModSounds.ARMOR_HEAVY_STEP.get() : ModSounds.ARMOR_LIGHT_STEP.get();
            float vol = heavy ? (0.18F + armorPieces * 0.045F) : 0.14F;
            float pitch = (heavy ? 0.90F : 1.05F) * AcousticsProbe.pitchMod() + (level.random.nextFloat() - 0.5F) * 0.10F;
            level.playLocalSound(player.getX(), player.getY() + 0.3, player.getZ(), foley, SoundSource.PLAYERS, vol, pitch, false);
        }
    }

    private static void updateLoop(SoundManager sm, Layer layer, float targetVol, float targetPitch, float speed) {
        Minecraft mc = Minecraft.getInstance();
        boolean audible = mc.options.getSoundSourceVolume(SoundSource.MASTER) > 0.01F
                && mc.options.getSoundSourceVolume(SoundSource.AMBIENT) > 0.01F;
        CrossfadeLoopSoundInstance inst = ACTIVE_LOOPS.get(layer);
        if (targetVol > 0.005F && audible) {
            boolean needsStart = (inst == null || inst.isStopped()
                    || (tickCounter % 60 == 0 && !sm.isActive(inst)));
            if (needsStart) {
                if (inst != null) {
                    inst.stopImmediately();
                }
                inst = new CrossfadeLoopSoundInstance(eventFor(layer), SoundSource.AMBIENT, targetPitch);
                ACTIVE_LOOPS.put(layer, inst);
                sm.play(inst);
            }
            inst.setTarget(targetVol, targetPitch, speed);
        } else if (inst != null) {
            inst.setTarget(0.0F, targetPitch, speed * 1.4F);
            if (inst.isStopped() || !audible) {
                inst.stopImmediately();
                ACTIVE_LOOPS.remove(layer);
            }
        }
    }

    private static SoundEvent eventFor(Layer layer) {
        return switch (layer) {
            case MEGASTRUCTURE -> ModSounds.SOUNDSCAPE_MEGASTRUCTURE_DRONE.get();
            case HIGH_ENERGY   -> ModSounds.SOUNDSCAPE_HIGH_ENERGY.get();
            case URBAN_RUINS   -> ModSounds.SOUNDSCAPE_URBAN_RUINS.get();
            case SILICON       -> ModSounds.SOUNDSCAPE_SILICON.get();
            case SAFE_ZONE     -> ModSounds.SOUNDSCAPE_SAFE_ZONE.get();
            case THREAT_PULSE  -> ModSounds.THREAT_PULSE_LOOP.get();
        };
    }

    public static void stopAllLoops() {
        for (CrossfadeLoopSoundInstance inst : ACTIVE_LOOPS.values()) {
            inst.stopImmediately();
        }
        ACTIVE_LOOPS.clear();
        if (activeGbeCharge != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().stop(activeGbeCharge);
            }
            activeGbeCharge = null;
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        stopAllLoops();
    }

    @SubscribeEvent
    public static void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        stopAllLoops();
    }
}
