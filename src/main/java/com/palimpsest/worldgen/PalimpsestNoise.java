package com.palimpsest.worldgen;

import net.minecraft.core.BlockPos;

/**
 * Giant Organic Domain-Warped Voronoi Sector Engine for PALIMPSEST — 18 BLAME! Biomes!
 * Includes the 4 new architectural biomes modeled from the user's BLAME! manga captures:
 *  - CYBER_MEGACITY (Metrópole Subterrânea — Átrio Comercial)
 *  - IVORY_CITADEL  (Cidadela de Alabastro — Arcos Monolíticos)
 *  - BLACK_HORIZON  (Horizonte Negro — Espiral do Abismo)
 *  - OBSIDIAN_EXPANSE (Planície do Vazio — Torre Solitária)
 */
public final class PalimpsestNoise {

    public static final int REGION_SIZE = 1408;
    public static final double BLEND_WIDTH = 148.0;

    public enum SectorType {
        BRUTALIST_INDUSTRIAL(0, "brutalist_industrial", "SETOR BRUTALISTA — MAQUINÁRIO ATIVO", "CAMADA MODERNA // O ARCONTE & EXARCA", 64, 1, 0.24F, "Liga Brutalista"),
        CLASSICAL_RUINS(1, "classical_ruins", "SETOR CLÁSSICO — RUÍNAS ROMANAS / ÉLFICAS", "ANDAR SUPERIOR (+320m) // MNEMOSYNE", 320, 2, 0.30F, "Mármore Quântico"),
        GOTHIC_VICTORIAN(2, "gothic_victorian", "SETOR GÓTICO VITORIANO — CATEDRAL A VAPOR", "ANDAR INFERIOR (-192m) // A MÁQUINA-MÃE", -192, 2, 0.22F, "Bronze Pressurizado"),
        AQUATIC_AQUEDUCTS(3, "aquatic_aqueducts", "SETOR AQUÁTICO — REDE DE AQUEDUTOS", "SUBSTRATO PROFUNDO (-448m) // LEVIATHAN", -448, 2, 0.20F, "Liga Hidráulica"),
        VERTICAL_ELEVATORS(4, "vertical_elevators", "SETOR VERTICAL — SALA DOS ELEVADORES", "POÇO ELEVADO (+576m) // O CONTRAPESO", 576, 5, 0.17F, "Núcleo Salvaguarda"),
        LABYRINTH_STAIRS(5, "labyrinth_stairs", "SETOR LABIRÍNTICO — AS ESCADAS", "GEOMETRIA SUPERIOR (+832m) // O CARTÓGRAFO", 832, 5, 0.16F, "Núcleo Salvaguarda"),
        ABYSSAL_VOID(6, "abyssal_void", "SETOR ABISSAL — O VAZIO CENTRAL", "NÚCLEO PROFUNDO (-960m) // O PALIMPSEST", -960, 6, 0.11F, "Matéria do Horizonte"),
        MEGADECK_EXPANSE(7, "megadeck_expanse", "PLANÍCIE MEGADECK — ZONA DE RAIOS", "TOHA HEAVY (+192m) // TEMPESTADE ELÉTRICA", 192, 3, 0.21F, "Núcleo Toha Heavy"),
        MONOLITH_FIELD(8, "monolith_field", "CAMPO DE MONÓLITOS — BLOCOS DESLOCADOS", "SUPERFÍCIE EM EXPANSÃO (+448m) // CONSTRUTORES", 448, 4, 0.22F, "Placa Tectônica"),
        CONDUIT_JUNGLE(9, "conduit_jungle", "EMARANHADO DE TUBULAÇÕES GIGANTES", "ARTÉRIAS HIDRÁULICAS (-320m) // VAPOR & DUTOS", -320, 2, 0.19F, "Liga Hidráulica"),
        TECTONIC_FISSURE(10, "tectonic_fissure", "FENDA ROCHA-AÇO — CÂNION TECTÔNICO", "RUPTURA GEOLÓGICA (-576m) // VIADUTOS", -576, 4, 0.17F, "Placa Tectônica"),
        SERVICE_SHAFTS(11, "service_shafts", "POÇOS DE SERVIÇO — DUTOS APERTADOS", "SETOR CONFINADO (-64m) // PESCADORES ELÉTRICOS", -64, 1, 0.20F, "Malha dos Pescadores"),
        HOLOGRAPHIC_SECTOR(12, "holographic_sector", "SETOR HOLOGRÁFICO — REDE DE ILUSÃO", "ALTA REDE (+704m) // CUIDADO ONDE PISA!", 704, 3, 0.25F, "Prisma Holográfico"),
        CORRUPTED_INFECTION(13, "corrupted_infection", "SETOR INFECTADO — ANOMALIA CORROMPIDA", "ZONA BUGADA (-704m) // FUSÃO & SILÍCIO", -704, 4, 0.14F, "Carapaça de Silício"),
        CYBER_MEGACITY(14, "cyber_megacity", "METRÓPOLE SUBTERRÂNEA — ÁTRIO COMERCIAL", "CIDADE NEON (+128m) // LETREIROS & ESCADARIAS", 128, 3, 0.19F, "Fibra da Metrópole"),
        IVORY_CITADEL(15, "ivory_citadel", "CIDADELA DE ALABASTRO — ARCOS MONOLÍTICOS", "CÂNION BRANCO (+512m) // PONTES EM ARCO", 512, 2, 0.34F, "Mármore Quântico"),
        BLACK_HORIZON(16, "black_horizon", "HORIZONTE NEGRO — ESPIRAL DO ABISMO", "CÉU ZERO (-832m) // CROSTA RACHADA & PILAR", -832, 6, 0.11F, "Matéria do Horizonte"),
        OBSIDIAN_EXPANSE(17, "obsidian_expanse", "PLANÍCIE DO VAZIO — TORRE SOLITÁRIA", "ZÊNITE NEGRO (+960m) // BASTIÃO & MEGA-TÚNEIS", 960, 6, 0.12F, "Matéria do Horizonte");

        public final int id;
        public final String key;
        public final String displayTitle;
        public final String subtitle;
        public final int defaultArrivalY;
        public final int dangerTier;        // 1 (Low) .. 6 (Extreme Endgame)
        public final float ambientFloor;    // Minimum visual lightmap visibility (0.11..0.34)
        public final String materialLabel;  // Exclusive progression material label for Teleport GUI

        SectorType(int id, String key, String displayTitle, String subtitle, int defaultArrivalY,
                   int dangerTier, float ambientFloor, String materialLabel) {
            this.id = id;
            this.key = key;
            this.displayTitle = displayTitle;
            this.subtitle = subtitle;
            this.defaultArrivalY = defaultArrivalY;
            this.dangerTier = dangerTier;
            this.ambientFloor = ambientFloor;
            this.materialLabel = materialLabel;
        }

        public static SectorType byId(int id) {
            SectorType[] vals = values();
            return vals[Math.floorMod(id, vals.length)];
        }

        public static SectorType byKey(String key) {
            for (SectorType t : values()) {
                if (t.key.equalsIgnoreCase(key) || t.name().equalsIgnoreCase(key)) return t;
            }
            return null;
        }
    }

    public record SectorSample(
            SectorType primary,
            SectorType secondary,
            double blendWeight,
            double distToCenter,
            int centerX,
            int centerZ
    ) {}

    private PalimpsestNoise() {}

    public static long hash3(long x, long y, long z, long seed) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    public static int hashInt(long x, long y, long z, long seed, int bound) {
        if (bound <= 1) return 0;
        return (int) ((hash3(x, y, z, seed) & Long.MAX_VALUE) % bound);
    }

    public static double hashDouble(long x, long y, long z, long seed) {
        return ((hash3(x, y, z, seed) >>> 11) * 0x1.0p-53);
    }

    /**
     * Smooth domain-warped 2D/3D Sub-Region Noise Classifier (v1.1.7)!
     * Preserves vast monumental BLAME! vistas & atmospheric desolation while organically varying:
     *  0 = RARE_URBAN_POCKET (rare derelict urban district eligible for self-contained building complexes)
     *  1 = INDUSTRIAL_COMPLEX (heavy pipes, machinery halls, conduits)
     *  2 = RUINED_COLLAPSE (shattered concrete, breached slabs, exposed steel girders & debris)
     *  3 = MONUMENTAL_PLAZA (grand open architectural vistas & colonnades)
     */
    public static int sampleSubRegion(int blockX, int blockZ, int stratum) {
        double nx = (blockX + Math.sin(blockZ * 0.011 + stratum) * 42.0) / 144.0;
        double nz = (blockZ + Math.cos(blockX * 0.011 - stratum) * 42.0) / 144.0;
        double v = Math.sin(nx * 1.7 + stratum * 0.9) * Math.cos(nz * 1.5 - stratum * 0.7)
                + 0.45 * Math.sin((nx + nz) * 2.6 + stratum * 1.3);
        if (v < -0.95) return 0; // Rare Urban Pocket (~5% instead of 35%)
        if (v < 0.05)  return 1; // Industrial Core Architecture
        if (v < 0.55)  return 2; // Ruined Collapse / Battle-Scarred Zone
        return 3;                // Open Monumental Plaza
    }

    private static double warpX(double x, double z) {
        return x + Math.sin(z * 0.0021) * 125.0 + Math.cos((x + z) * 0.0013) * 75.0;
    }

    private static double warpZ(double x, double z) {
        return z + Math.cos(x * 0.0021) * 125.0 + Math.sin((x - z) * 0.0013) * 75.0;
    }

    private static int siteX(int gx, int gz) {
        if (gx == 0 && gz == 0) return 0;
        int jitter = hashInt(gx, 11, gz, 0x50414C49L, 380) - 190;
        return gx * REGION_SIZE + jitter;
    }

    private static int siteZ(int gx, int gz) {
        if (gx == 0 && gz == 0) return 0;
        int jitter = hashInt(gx, 29, gz, 0x50414C49L, 380) - 190;
        return gz * REGION_SIZE + jitter;
    }

    private static SectorType sectorForCell(int gx, int gz) {
        // Curated 5x5 central ring around Spawn guarantees ALL 18 Biomes immediately accessible!
        if (gx >= -2 && gx <= 2 && gz >= -2 && gz <= 2) {
            if (gx == 0 && gz == 0) return SectorType.BRUTALIST_INDUSTRIAL;
            if (gx == 1 && gz == 0) return SectorType.CLASSICAL_RUINS;
            if (gx == 0 && gz == 1) return SectorType.GOTHIC_VICTORIAN;
            if (gx == -1 && gz == 0) return SectorType.AQUATIC_AQUEDUCTS;
            if (gx == 0 && gz == -1) return SectorType.VERTICAL_ELEVATORS;
            if (gx == 1 && gz == 1) return SectorType.LABYRINTH_STAIRS;
            if (gx == -1 && gz == -1) return SectorType.ABYSSAL_VOID;
            if (gx == 1 && gz == -1) return SectorType.HOLOGRAPHIC_SECTOR;
            if (gx == -1 && gz == 1) return SectorType.CORRUPTED_INFECTION;
            if (gx == 2 && gz == 0) return SectorType.CYBER_MEGACITY;
            if (gx == -2 && gz == 0) return SectorType.CONDUIT_JUNGLE;
            if (gx == 0 && gz == 2) return SectorType.IVORY_CITADEL;
            if (gx == 0 && gz == -2) return SectorType.SERVICE_SHAFTS;
            if (gx == 2 && gz == -1) return SectorType.MEGADECK_EXPANSE;
            if (gx == 2 && gz == 1) return SectorType.MONOLITH_FIELD;
            if (gx == -2 && gz == 1) return SectorType.TECTONIC_FISSURE;
            if (gx == -2 && gz == -1) return SectorType.BLACK_HORIZON;
            if (gx == 1 && gz == -2) return SectorType.OBSIDIAN_EXPANSE;
            if (gx == 2 && gz == 2) return SectorType.BRUTALIST_INDUSTRIAL; // Non-origin Brutalist Boss Arena
            if (gx == -1 && gz == 2) return SectorType.CYBER_MEGACITY;
            if (gx == 1 && gz == 2) return SectorType.IVORY_CITADEL;
            if (gx == -1 && gz == -2) return SectorType.BLACK_HORIZON;
            if (gx == 2 && gz == -2) return SectorType.OBSIDIAN_EXPANSE;
            if (gx == -2 && gz == 2) return SectorType.HOLOGRAPHIC_SECTOR;
            if (gx == -2 && gz == -2) return SectorType.CORRUPTED_INFECTION;
        }
        int roll = hashInt(gx, 77, gz, 0x50414C494DL, 180);
        return SectorType.byId(roll / 10);
    }

    public static SectorSample sampleSector(int blockX, int blockZ) {
        double wx = warpX(blockX, blockZ);
        double wz = warpZ(blockX, blockZ);
        int baseGx = Math.floorDiv((int) Math.floor(wx) + REGION_SIZE / 2, REGION_SIZE);
        int baseGz = Math.floorDiv((int) Math.floor(wz) + REGION_SIZE / 2, REGION_SIZE);

        double bestDistSq = Double.MAX_VALUE;
        double secondDistSq = Double.MAX_VALUE;
        SectorType bestType = SectorType.BRUTALIST_INDUSTRIAL;
        SectorType secondType = SectorType.BRUTALIST_INDUSTRIAL;
        int bestSiteX = 0;
        int bestSiteZ = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gx = baseGx + dx;
                int gz = baseGz + dz;
                int sx = siteX(gx, gz);
                int sz = siteZ(gx, gz);
                double ddx = wx - sx;
                double ddz = wz - sz;
                double dSq = ddx * ddx + ddz * ddz;
                if (dSq < bestDistSq) {
                    secondDistSq = bestDistSq;
                    secondType = bestType;
                    bestDistSq = dSq;
                    bestType = sectorForCell(gx, gz);
                    bestSiteX = sx;
                    bestSiteZ = sz;
                } else if (dSq < secondDistSq) {
                    secondDistSq = dSq;
                    secondType = sectorForCell(gx, gz);
                }
            }
        }

        double d1 = Math.sqrt(bestDistSq);
        double d2 = Math.sqrt(secondDistSq);
        double edgeDist = (d2 - d1) * 0.5;
        double blend = 0.0;
        if (bestType != secondType && edgeDist < BLEND_WIDTH) {
            double t = 1.0 - (edgeDist / BLEND_WIDTH);
            blend = 0.5 * t * t * (3.0 - 2.0 * t);
        }

        double unwarpedDist = Math.hypot(blockX - bestSiteX, blockZ - bestSiteZ);
        return new SectorSample(bestType, secondType, blend, unwarpedDist, bestSiteX, bestSiteZ);
    }

    private static final int SECTOR_CACHE_MASK = 4095;
    private static final long[] SECTOR_CACHE_KEYS = new long[4096];
    private static final byte[] SECTOR_CACHE_VALS = new byte[4096];

    static {
        java.util.Arrays.fill(SECTOR_CACHE_KEYS, Long.MIN_VALUE);
    }

    /**
     * v1.2.1 O(1) Lock-Free Chunk-Granularity Sector Lookup (~100x faster for Sodium BlockColors,
     * Fog, LightTextureMixin & HUD!). Since REGION_SIZE=1408m, 16x16 chunk resolution is indistinguishable
     * visually while eliminating millions of trig/Voronoi calculations per second during chunk meshing!
     */
    public static SectorType classifySectorFast(int blockX, int blockZ) {
        int cx = blockX >> 4;
        int cz = blockZ >> 4;
        long key = (((long) cx) << 32) ^ (cz & 0xFFFFFFFFL);
        int slot = ((cx * 73856093) ^ (cz * 19349663)) & SECTOR_CACHE_MASK;
        if (SECTOR_CACHE_KEYS[slot] == key) {
            return SectorType.byId(SECTOR_CACHE_VALS[slot] & 0xFF);
        }
        SectorType computed = sampleSector((cx << 4) + 8, (cz << 4) + 8).primary();
        SECTOR_CACHE_VALS[slot] = (byte) computed.id;
        SECTOR_CACHE_KEYS[slot] = key;
        return computed;
    }

    public static SectorType classifySector(int blockX, int blockY, int blockZ) {
        return classifySectorFast(blockX, blockZ);
    }

    public static BlockPos findNearestSectorCenter(SectorType target, int fromX, int fromZ) {
        return findNearestSectorCenter(target, fromX, fromZ, false);
    }

    public static BlockPos findNearestSectorCenter(SectorType target, int fromX, int fromZ, boolean skipOrigin) {
        int startGx = Math.floorDiv(fromX + REGION_SIZE / 2, REGION_SIZE);
        int startGz = Math.floorDiv(fromZ + REGION_SIZE / 2, REGION_SIZE);

        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int r = 0; r <= 12; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    int gx = startGx + dx;
                    int gz = startGz + dz;
                    if (skipOrigin && gx == 0 && gz == 0) continue;
                    if (sectorForCell(gx, gz) == target) {
                        int sx = siteX(gx, gz);
                        int sz = siteZ(gx, gz);
                        double dSq = (double) (sx - fromX) * (sx - fromX) + (double) (sz - fromZ) * (sz - fromZ);
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            best = new BlockPos(sx, target.defaultArrivalY, sz);
                        }
                    }
                }
            }
            if (best != null) return best;
        }
        return new BlockPos(0, target.defaultArrivalY, 0);
    }
}
