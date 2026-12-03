package com.palimpsest.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Centralized Safe Zone Authority for PALIMPSEST:
 *  - Primary Origin Sanctuary Dome at (0, 64, 0), radius 24 (Epoch 0).
 *  - Thematic Sector Safe Zone Outpost in EVERY Voronoi Sector at (centerX + 52, sector.defaultArrivalY, centerZ), radius 17!
 * Used uniformly by worldgen, guaranteed spawn placement, MobSpawnEvent.PositionCheck blocking,
 * hostile entity repulsion, and client HUD indicators!
 */
public final class SafeZoneRegistry {

    public static final int SPAWN_SAFE_RADIUS = 24;
    public static final int SECTOR_SAFE_OFFSET_X = 72;
    public static final int SECTOR_SAFE_RADIUS = 20;
    public static final int PORTABLE_SAFE_RADIUS = 14;

    private static volatile java.util.List<BlockPos> PLAYER_SAFE_ZONES = java.util.List.of();

    public record SafeZoneInfo(BlockPos center, int radius, PalimpsestNoise.SectorType sector, boolean isOriginSpawn) {}

    private SafeZoneRegistry() {}

    public static void setPlayerSafeZones(java.util.List<BlockPos> zones) {
        PLAYER_SAFE_ZONES = zones == null ? java.util.List.of() : java.util.List.copyOf(zones);
    }

    /** Computes the Safe Zone center for any Voronoi Sector hub (non-origin sectors place it 52m East of Boss Arena!). */
    public static BlockPos safeZoneCenterForHub(int hubX, int hubZ, PalimpsestNoise.SectorType sector) {
        if (hubX == 0 && hubZ == 0) {
            return new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0);
        }
        return new BlockPos(hubX + SECTOR_SAFE_OFFSET_X, sector.defaultArrivalY, hubZ);
    }

    /** Returns the SafeZoneInfo if (x, y, z) lies inside ANY Safe Zone (including Player-Placed Portable Safe Domes!). */
    public static SafeZoneInfo findContainingSafeZone(Level level, double x, double y, double z, int extraMargin) {
        if (level == null || !PalimpsestBiomes.isInPalimpsest(level)) return null;

        // 0. Player-Built Portable Safe Zone Domes (works at ANY epoch & ANY coordinate!)
        double pR = PORTABLE_SAFE_RADIUS + extraMargin;
        double pR2 = pR * pR;
        for (BlockPos pz : PLAYER_SAFE_ZONES) {
            double dx = x - (pz.getX() + 0.5);
            double dy = y - (pz.getY() + 0.5);
            double dz = z - (pz.getZ() + 0.5);
            if (dx * dx + dz * dz <= pR2 && Math.abs(dy) <= pR) {
                return new SafeZoneInfo(pz, PORTABLE_SAFE_RADIUS,
                        PalimpsestNoise.classifySector(pz.getX(), pz.getY(), pz.getZ()), false);
            }
        }

        if (PalimpsestChunkGenerator.ACTIVE_EPOCH != 0L) return null;

        // 1. Primary Origin Spawn Safe Dome
        double spR = SPAWN_SAFE_RADIUS + extraMargin;
        if (x * x + z * z <= spR * spR && Math.abs(y - PalimpsestChunkGenerator.SPAWN_Y) <= spR) {
            return new SafeZoneInfo(new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0),
                    SPAWN_SAFE_RADIUS, PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, true);
        }

        // 2. Per-Sector Thematic Safe Zone Outpost
        PalimpsestNoise.SectorSample sample = PalimpsestNoise.sampleSector((int) Math.floor(x), (int) Math.floor(z));
        if (sample.centerX() == 0 && sample.centerZ() == 0) return null;

        BlockPos secCenter = safeZoneCenterForHub(sample.centerX(), sample.centerZ(), sample.primary());
        double dx = x - secCenter.getX();
        double dy = y - secCenter.getY();
        double dz = z - secCenter.getZ();
        double r = SECTOR_SAFE_RADIUS + extraMargin;
        if (dx * dx + dz * dz <= r * r && Math.abs(dy) <= r) {
            return new SafeZoneInfo(secCenter, SECTOR_SAFE_RADIUS, sample.primary(), false);
        }
        return null;
    }

    public static boolean isInsideAnySafeZone(Level level, double x, double y, double z) {
        return findContainingSafeZone(level, x, y, z, 0) != null;
    }

    public static boolean isInsideHostileExclusionZone(Level level, double x, double y, double z) {
        return findContainingSafeZone(level, x, y, z, 6) != null;
    }
}
