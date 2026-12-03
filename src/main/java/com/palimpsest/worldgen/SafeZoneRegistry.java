package com.palimpsest.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Centralized Safe Zone Authority for PALIMPSEST (v1.3.0):
 *  - Primary Origin Sanctuary Dome at (0, 64, 0), radius 24 (Epoch 0).
 *  - Thematic Sector Safe Zone Outpost in EVERY Voronoi Sector at (centerX + 72, sector.defaultArrivalY, centerZ), radius 20.
 *  - Player-Built Named & Upgradeable Portable Safe Zones (Radius 14m -> 20m -> 28m) with live 3D holographic perimeter demarcation!
 */
public final class SafeZoneRegistry {

    public static final int SPAWN_SAFE_RADIUS = 24;
    public static final int SECTOR_SAFE_OFFSET_X = 72;
    public static final int SECTOR_SAFE_RADIUS = 20;
    public static final int PORTABLE_SAFE_RADIUS = 14;

    public record PlayerSafeZone(BlockPos pos, String name, int radius, boolean showPerimeter) {}

    public record SafeZoneInfo(BlockPos center, int radius, PalimpsestNoise.SectorType sector, boolean isOriginSpawn) {}

    private static volatile List<PlayerSafeZone> PLAYER_SAFE_ZONE_ENTRIES = List.of();

    private SafeZoneRegistry() {}

    public static void setPlayerSafeZoneEntries(List<PlayerSafeZone> zones) {
        PLAYER_SAFE_ZONE_ENTRIES = (zones == null) ? List.of() : List.copyOf(zones);
    }

    public static List<PlayerSafeZone> getPlayerSafeZoneEntries() {
        return PLAYER_SAFE_ZONE_ENTRIES;
    }

    /** Computes the Safe Zone center for any Voronoi Sector hub. */
    public static BlockPos safeZoneCenterForHub(int hubX, int hubZ, PalimpsestNoise.SectorType sector) {
        if (hubX == 0 && hubZ == 0) {
            return new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0);
        }
        return new BlockPos(hubX + SECTOR_SAFE_OFFSET_X, sector.defaultArrivalY, hubZ);
    }

    /** Returns the SafeZoneInfo if (x, y, z) lies inside ANY Safe Zone (including Player-Placed Portable Safe Domes!). */
    public static SafeZoneInfo findContainingSafeZone(Level level, double x, double y, double z, int extraMargin) {
        if (level == null || !PalimpsestBiomes.isInPalimpsest(level)) return null;

        // 0. Player-Built Portable Safe Zone Domes (works at ANY epoch & ANY coordinate, with per-base upgraded radius!)
        for (PlayerSafeZone entry : PLAYER_SAFE_ZONE_ENTRIES) {
            BlockPos pz = entry.pos();
            double pR = entry.radius() + extraMargin;
            double dx = x - (pz.getX() + 0.5);
            double dy = y - (pz.getY() + 0.5);
            double dz = z - (pz.getZ() + 0.5);
            if (dx * dx + dz * dz <= pR * pR && Math.abs(dy) <= pR) {
                return new SafeZoneInfo(pz, entry.radius(),
                        PalimpsestNoise.classifySectorFast(pz.getX(), pz.getZ()), false);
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
