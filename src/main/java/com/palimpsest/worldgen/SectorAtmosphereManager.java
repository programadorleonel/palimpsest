package com.palimpsest.worldgen;

import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;

/**
 * Per-Sector Climate & Environmental Phenomena Manager!
 * Gives every BLAME! biome a distinct atmospheric signature:
 *  - Megadeck Expanse: High-energy storm plain with frequent random REAL Lightning Bolts!
 *  - Ivory Citadel: Drifting bright white vapor ribbons across arched canyons!
 *  - Cyber Megacity: Neon electrical drizzle sparks & low urban hum!
 *  - Black Horizon / Obsidian Expanse: Deep gravitational pulses & void ash motes!
 *  - Corrupted Infection: Corrupted crimson spore clouds & glitch bursts!
 *  - Aquatic / Conduit Jungle / Victorian: Pressurized steam vents & condensate splashes!
 *  - Holographic Sector: Cyan digital phase pulses!
 */
public final class SectorAtmosphereManager {

    private SectorAtmosphereManager() {}

    public static void tickSectorClimate(ServerLevel level, ServerPlayer player, PalimpsestNoise.SectorType sector, long gameTime) {
        // v1.2.1 Throttle climate particle packets to every 40 ticks (2s) max — cuts server->client particle flood >60%!
        if (gameTime % 40 != 0) return;
        if (SafeZoneRegistry.isInsideAnySafeZone(level, player.getX(), player.getY(), player.getZ())) return;
        RandomSource r = level.getRandom();

        switch (sector) {
            case MEGADECK_EXPANSE -> {
                // High-Energy Storm Plain: Real random Lightning Bolts + electrical arcs!
                if (gameTime % 80 == 0 && r.nextFloat() < 0.55F) {
                    double ang = r.nextDouble() * Math.PI * 2.0;
                    double dist = 16.0 + r.nextDouble() * 34.0;
                    double lx = player.getX() + Math.cos(ang) * dist;
                    double lz = player.getZ() + Math.sin(ang) * dist;
                    BlockPos strikePos = new BlockPos((int) Math.floor(lx), player.getBlockY(), (int) Math.floor(lz));
                    if (level.isLoaded(strikePos) && !SafeZoneRegistry.isInsideHostileExclusionZone(level, lx, player.getY(), lz)) {
                        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                        if (bolt != null) {
                            bolt.moveTo(lx, player.getY(), lz);
                            bolt.setVisualOnly(false);
                            level.addFreshEntity(bolt);
                        }
                    }
                }
                double ax = player.getX() + (r.nextDouble() - 0.5) * 36.0;
                double az = player.getZ() + (r.nextDouble() - 0.5) * 36.0;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, ax, player.getY() + 2.0 + r.nextDouble() * 12.0, az, 10, 1.8, 3.5, 1.8, 0.14);
            }
            case IVORY_CITADEL -> {
                double vx = player.getX() + (r.nextDouble() - 0.5) * 32.0;
                double vy = player.getY() - 2.0 + r.nextDouble() * 10.0;
                double vz = player.getZ() + (r.nextDouble() - 0.5) * 32.0;
                level.sendParticles(ParticleTypes.CLOUD, vx, vy, vz, 6, 3.2, 0.25, 0.8, 0.01);
            }
            case CYBER_MEGACITY -> {
                double sx = player.getX() + (r.nextDouble() - 0.5) * 28.0;
                double sz = player.getZ() + (r.nextDouble() - 0.5) * 28.0;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, sx, player.getY() + 10.0, sz, 7, 3.0, 2.0, 3.0, 0.05);
                if (gameTime % 120 == 0) {
                    level.playSound(null, player.blockPosition(), ModSounds.HOLOGRAM_HUM.get(), SoundSource.AMBIENT, 0.45F, 0.85F + r.nextFloat() * 0.3F);
                }
            }
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> {
                double vx = player.getX() + (r.nextDouble() - 0.5) * 26.0;
                double vz = player.getZ() + (r.nextDouble() - 0.5) * 26.0;
                level.sendParticles(ParticleTypes.ASH, vx, player.getY() + 4.0 + r.nextDouble() * 8.0, vz, 9, 4.0, 2.5, 4.0, 0.02);
                if (gameTime % 160 == 0) {
                    level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 0.6F, 0.55F);
                }
            }
            case CORRUPTED_INFECTION -> {
                double cx = player.getX() + (r.nextDouble() - 0.5) * 24.0;
                double cz = player.getZ() + (r.nextDouble() - 0.5) * 24.0;
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, cx, player.getY() + 2.0 + r.nextDouble() * 5.0, cz, 10, 3.0, 2.0, 3.0, 0.04);
                level.sendParticles(ParticleTypes.PORTAL, cx, player.getY() + 1.5, cz, 5, 1.5, 1.5, 1.5, 0.10);
            }
            case CONDUIT_JUNGLE, GOTHIC_VICTORIAN, AQUATIC_AQUEDUCTS -> {
                double px = player.getX() + (r.nextDouble() - 0.5) * 22.0;
                double pz = player.getZ() + (r.nextDouble() - 0.5) * 22.0;
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, player.getY() + 1.0, pz, 4, 1.2, 0.6, 1.2, 0.03);
                if (sector == PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS) {
                    level.sendParticles(ParticleTypes.FALLING_WATER, px, player.getY() + 8.0, pz, 6, 3.0, 1.0, 3.0, 0.0);
                }
            }
            case HOLOGRAPHIC_SECTOR -> {
                double hx = player.getX() + (r.nextDouble() - 0.5) * 24.0;
                double hz = player.getZ() + (r.nextDouble() - 0.5) * 24.0;
                level.sendParticles(ParticleTypes.END_ROD, hx, player.getY() + 2.0 + r.nextDouble() * 5.0, hz, 5, 2.2, 0.4, 2.2, 0.01);
            }
            case TECTONIC_FISSURE -> {
                double tx = player.getX() + (r.nextDouble() - 0.5) * 24.0;
                double tz = player.getZ() + (r.nextDouble() - 0.5) * 24.0;
                level.sendParticles(ParticleTypes.LAVA, tx, player.getY() + 1.0 + r.nextDouble() * 6.0, tz, 4, 2.5, 1.5, 2.5, 0.05);
                level.sendParticles(ParticleTypes.ASH, tx, player.getY() + 4.0, tz, 7, 3.0, 2.0, 3.0, 0.03);
                if (gameTime % 160 == 0) {
                    level.playSound(null, player.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.AMBIENT, 0.7F, 0.45F);
                }
            }
            case VERTICAL_ELEVATORS -> {
                double ex = player.getX() + (r.nextDouble() - 0.5) * 20.0;
                double ez = player.getZ() + (r.nextDouble() - 0.5) * 20.0;
                level.sendParticles(ParticleTypes.CLOUD, ex, player.getY() - 3.0, ez, 4, 1.6, 4.5, 1.6, 0.12);
            }
            case LABYRINTH_STAIRS -> {
                double lx = player.getX() + (r.nextDouble() - 0.5) * 22.0;
                double lz = player.getZ() + (r.nextDouble() - 0.5) * 22.0;
                level.sendParticles(ParticleTypes.ENCHANT, lx, player.getY() + 2.5 + r.nextDouble() * 5.0, lz, 10, 2.4, 2.0, 2.4, 0.2);
            }
            case CLASSICAL_RUINS -> {
                double cx = player.getX() + (r.nextDouble() - 0.5) * 24.0;
                double cz = player.getZ() + (r.nextDouble() - 0.5) * 24.0;
                level.sendParticles(ParticleTypes.WAX_ON, cx, player.getY() + 2.0 + r.nextDouble() * 6.0, cz, 5, 2.8, 1.8, 2.8, 0.02);
            }
            case MONOLITH_FIELD -> {
                double mx = player.getX() + (r.nextDouble() - 0.5) * 28.0;
                double mz = player.getZ() + (r.nextDouble() - 0.5) * 28.0;
                level.sendParticles(ParticleTypes.WHITE_ASH, mx, player.getY() + 3.0 + r.nextDouble() * 8.0, mz, 8, 3.5, 2.5, 3.5, 0.03);
                if (gameTime % 160 == 0) {
                    level.playSound(null, player.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.AMBIENT, 0.45F, 0.6F);
                }
            }
            case SERVICE_SHAFTS -> {
                double sx = player.getX() + (r.nextDouble() - 0.5) * 16.0;
                double sz = player.getZ() + (r.nextDouble() - 0.5) * 16.0;
                level.sendParticles(ParticleTypes.DRIPPING_WATER, sx, player.getY() + 4.5, sz, 5, 2.0, 0.5, 2.0, 0.0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, sx, player.getY() + 2.5, sz, 3, 1.0, 0.5, 1.0, 0.05);
            }
            default -> {
                double dx = player.getX() + (r.nextDouble() - 0.5) * 24.0;
                double dz = player.getZ() + (r.nextDouble() - 0.5) * 24.0;
                level.sendParticles(ParticleTypes.WHITE_ASH, dx, player.getY() + 5.0, dz, 5, 3.0, 2.0, 3.0, 0.01);
                if (r.nextFloat() < 0.35F) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, dx, player.getY() + 7.0, dz, 4, 0.8, 0.8, 0.8, 0.10);
                }
            }
        }
    }
}
