package com.palimpsest.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.palimpsest.block.Architectural3DBlocks;
import com.palimpsest.block.BlastDoorBlock;
import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.block.ExpansionFloraBlocks;
import com.palimpsest.block.HologramWallBlock;
import com.palimpsest.block.ModBlocks;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * PALIMPSEST Dense 14-Biome Infinite Vertical-Band Megastructure ChunkGenerator:
 *  - ZERO ungenerated gaps or disconnected dead-ends (edge-to-edge arterial network + headroom tunnel carving!).
 *  - HIGH architectural density across ALL 4 sub-floors (localY = 0..63, 64..127, 128..191, 192..255) of every biome,
 *    showcasing the 90 new architectural/holographic/infected blocks & 80 new biomechanical plants!
 *  - Spawn Sanctuary enclosed by a glowing translucent Holographic Safe Zone Protection Dome!
 *  - Multi-Altitude Monumental Boss Arenas placed across upper & lower vertical floors!
 *  - New Sector 12: HOLOGRAPHIC_SECTOR (solid vs. non-collidable fake hologram trap floors!)
 *  - New Sector 13: CORRUPTED_INFECTION (glitched/infected chaotic splice of ALL existing biomes!)
 */
public class PalimpsestChunkGenerator extends ChunkGenerator {

    public static final MapCodec<PalimpsestChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
    ).apply(instance, PalimpsestChunkGenerator::new));

    public static final int BAND_HEIGHT = 128;
    public static final int BAND_SECTIONS = BAND_HEIGHT / 16;
    public static final int MIN_Y = -2032;
    public static final int GEN_DEPTH = 4064;
    public static final int MAX_Y = MIN_Y + GEN_DEPTH;
    public static final int MIN_BAND = -16;
    public static final int MAX_BAND = 15;
    public static final long EPOCH_SPAN = 3840L;
    public static final int STRATUM_HEIGHT = 256;
    public static final int MACRO_CELL = 256;
    public static final int SPAWN_Y = 64;

    public static volatile int ACTIVE_CENTER_BAND = 0;
    public static volatile long ACTIVE_EPOCH = 0L;

    private static final long SEED = 0x50414C494D505332L;

    /** Thread-safe immutable Palette singleton shared across all C2ME worker threads (zero per-chunk alloc!). */
    private static volatile Palette cachedPalette;

    private static Palette getPalette() {
        Palette p = cachedPalette;
        if (p == null) {
            synchronized (PalimpsestChunkGenerator.class) {
                p = cachedPalette;
                if (p == null) {
                    p = new Palette();
                    cachedPalette = p;
                }
            }
        }
        return p;
    }

    public PalimpsestChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    public static int bandForY(int y) {
        return Math.max(MIN_BAND, Math.min(MAX_BAND, Math.floorDiv(y, BAND_HEIGHT)));
    }

    public static int bandMinY(int bandId) {
        return Math.max(MIN_Y, bandId * BAND_HEIGHT);
    }

    public static int bandMaxY(int bandId) {
        return Math.min(MAX_Y, (bandId + 1) * BAND_HEIGHT);
    }

    public static int bandBit(int bandId) {
        return 1 << (bandId - MIN_BAND);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {}

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {}

    @Override
    public int getGenDepth() { return GEN_DEPTH; }

    @Override
    public int getSeaLevel() { return -180; }

    @Override
    public int getMinY() { return MIN_Y; }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        final int centerBand = ACTIVE_CENTER_BAND;
        final long epoch = ACTIVE_EPOCH;
        return CompletableFuture.supplyAsync(() -> generateChunkLazyAsync(chunk, centerBand, epoch), Util.backgroundExecutor());
    }

    private ChunkAccess generateChunkLazyAsync(ChunkAccess chunk, int centerBand, long epoch) {
        int bLow = Math.max(MIN_BAND, centerBand - 1);
        int bHigh = Math.min(MAX_BAND, centerBand + 1);
        int minBuildY = Math.max(chunk.getMinBuildHeight(), bandMinY(bLow));
        int maxBuildY = Math.min(chunk.getMaxBuildHeight(), bandMaxY(bHigh));

        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        fillYRangeIntoSections(
                chunk.getPos().x, chunk.getPos().z,
                minBuildY, maxBuildY, epoch,
                chunk.getSections(), chunk.getMinSection(),
                oceanFloor, worldSurface, chunk
        );

        int mask = 0;
        for (int b = bLow; b <= bHigh; b++) mask |= bandBit(b);
        VerticalStratumEngine.recordInitialBandMask(chunk.getPos().toLong(), mask, epoch);
        return chunk;
    }

    public void generateVerticalBand(int chunkX, int chunkZ, int bandId, long epoch, LevelChunkSection[] targetSections) {
        int startY = bandMinY(bandId);
        int endY = bandMaxY(bandId);
        fillYRangeIntoSections(
                chunkX, chunkZ,
                startY, endY, epoch,
                targetSections, startY >> 4,
                null, null, null
        );
    }

    /** Cached palette of core + expansion blocks for zero-allocation tight column generation. */
    private static final class Palette {
        final BlockState mega = ModBlocks.MEGASTRUCTURE_BLOCK.get().defaultBlockState();
        final BlockState concrete = ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState();
        final BlockState aged = ModBlocks.AGED_CONCRETE.get().defaultBlockState();
        final BlockState steel = ModBlocks.DARK_STRUCTURAL_STEEL.get().defaultBlockState();
        final BlockState corroded = ModBlocks.CORRODED_METAL.get().defaultBlockState();
        final BlockState grate = ModBlocks.RUSTED_GRATE.get().defaultBlockState();
        final BlockState pipeX = ModBlocks.HEAVY_PIPE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        final BlockState pipeY = ModBlocks.HEAVY_PIPE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        final BlockState pipeZ = ModBlocks.HEAVY_PIPE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        final BlockState cableX = ModBlocks.DATA_CABLE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        final BlockState cableY = ModBlocks.DATA_CABLE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        final BlockState cableZ = ModBlocks.DATA_CABLE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        final BlockState lightSlit = ModBlocks.LIGHT_SLIT.get().defaultBlockState();
        final BlockState floodlight = ModBlocks.INDUSTRIAL_FLOODLIGHT.get().defaultBlockState();
        final BlockState vicLamp = ModBlocks.VICTORIAN_LAMP.get().defaultBlockState();
        final BlockState brazier = ModBlocks.CLASSICAL_BRAZIER.get().defaultBlockState();
        final BlockState goldLight = ModBlocks.GOLDEN_CONDUIT.get().defaultBlockState();
        final BlockState siliconLight = ModBlocks.SILICON_CONDUIT.get().defaultBlockState();
        final BlockState glowingConduit = ModBlocks.GLOWING_CONDUIT.get().defaultBlockState();
        final BlockState reactor = ModBlocks.REACTOR_CORE.get().defaultBlockState();
        final BlockState machinery = ModBlocks.MACHINERY_CORE.get().defaultBlockState();
        final BlockState gearwork = ModBlocks.BRASS_GEARWORK.get().defaultBlockState();
        final BlockState animatedGear = ModBlocks.ROTATING_GEAR_PROP.get().defaultBlockState();
        final BlockState animatedValve = ModBlocks.ROTATING_VALVE_PROP.get().defaultBlockState();
        final BlockState steamVent = ModBlocks.STEAM_VENT.get().defaultBlockState();
        final BlockState blastDoorN = ModBlocks.BLAST_DOOR.get().defaultBlockState().setValue(BlastDoorBlock.FACING, Direction.NORTH);
        final BlockState condensedWater = ModBlocks.CONDENSED_WATER.get().defaultBlockState();
        final BlockState coolantOil = ModBlocks.COOLANT_OIL.get().defaultBlockState();
        final BlockState marble = ModBlocks.CLASSICAL_MARBLE.get().defaultBlockState();
        final BlockState inscription = ModBlocks.CARVED_INSCRIPTION.get().defaultBlockState();
        final BlockState statue = ModBlocks.FACELESS_STATUE.get().defaultBlockState();
        final BlockState roseWindow = ModBlocks.ROSE_WINDOW_METAL.get().defaultBlockState();
        final BlockState petrified = ModBlocks.PETRIFIED_WOOD.get().defaultBlockState();
        final BlockState algae = ModBlocks.CRYSTALLIZED_ALGAE.get().defaultBlockState();
        final BlockState metalCoral = ModBlocks.METAL_CORAL.get().defaultBlockState();
        final BlockState metalVine = ModBlocks.METALLIC_VINE.get().defaultBlockState();
        final BlockState fungus = ModBlocks.BIOLUM_FUNGUS.get().defaultBlockState();
        final BlockState giantFungus = ModBlocks.GIANT_BIOLUM_CAP.get().defaultBlockState();
        final BlockState sprout = ModBlocks.RUIN_SPROUT.get().defaultBlockState();
        final BlockState mossRoot = ModBlocks.MOSSY_ROOTS.get().defaultBlockState();
        final BlockState anomalyPad = ModBlocks.ANOMALY_PAD.get().defaultBlockState();
        final BlockState crate = ModBlocks.INDUSTRIAL_CRATE.get().defaultBlockState();
        final BlockState terminal = ModBlocks.NETSPHERE_TERMINAL.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        final BlockState beacon = ModBlocks.SECTOR_BEACON.get().defaultBlockState();
        final BlockState bench = ModBlocks.SYNTHESIZER_BENCH.get().defaultBlockState();
        final BlockState anchor = ModBlocks.SECTOR_ANCHOR.get().defaultBlockState();
        final BlockState loreProjector = ModBlocks.LORE_PROJECTOR.get().defaultBlockState();
        final BlockState bossAltar = ModBlocks.BOSS_ALTAR.get().defaultBlockState();
        final BlockState holoN = ModBlocks.HOLOGRAM_WALL.get().defaultBlockState().setValue(HologramWallBlock.FACING, Direction.NORTH);
        final BlockState holoS = ModBlocks.HOLOGRAM_WALL.get().defaultBlockState().setValue(HologramWallBlock.FACING, Direction.SOUTH);
        final BlockState holoE = ModBlocks.HOLOGRAM_WALL.get().defaultBlockState().setValue(HologramWallBlock.FACING, Direction.EAST);
        final BlockState holoW = ModBlocks.HOLOGRAM_WALL.get().defaultBlockState().setValue(HologramWallBlock.FACING, Direction.WEST);
        final BlockState elevatorPlatform = ModBlocks.ELEVATOR_PLATFORM.get().defaultBlockState();
        final BlockState elevatorButtonN = ModBlocks.ELEVATOR_CALL_BUTTON.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        final BlockState ladderS = ModBlocks.INDUSTRIAL_LADDER.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        final BlockState stone = Blocks.STONE.defaultBlockState();
        final BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        final BlockState cobbleSlate = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        final BlockState water = Blocks.WATER.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();

        // Expansion blocks
        final BlockState holoSolidFloor = ExpansionBlocks.HOLO_SOLID_FLOOR.get().defaultBlockState();
        final BlockState holoFakeFloor = ExpansionBlocks.HOLO_FAKE_FLOOR.get().defaultBlockState();
        final BlockState holoSolidBridge = ExpansionBlocks.HOLO_SOLID_BRIDGE.get().defaultBlockState();
        final BlockState holoFakeBridge = ExpansionBlocks.HOLO_FAKE_BRIDGE.get().defaultBlockState();
        final BlockState holoSafeBarrier = ExpansionBlocks.HOLO_SAFE_BARRIER.get().defaultBlockState();
        final BlockState holoGridWall = ExpansionBlocks.HOLO_GRID_WALL.get().defaultBlockState();
        final BlockState holoPillar = ExpansionBlocks.HOLO_PILLAR.get().defaultBlockState();
        final BlockState holoDataPanel = ExpansionBlocks.HOLO_DATA_PANEL.get().defaultBlockState();
        final BlockState holoWarnStrip = ExpansionBlocks.HOLO_WARNING_STRIP.get().defaultBlockState();
        final BlockState holoEmitter = ExpansionBlocks.HOLO_EMITTER_BASE.get().defaultBlockState();
        final BlockState holoPhaseGrate = ExpansionBlocks.HOLO_PHASE_GRATE.get().defaultBlockState();
        final BlockState holoBeaconNode = ExpansionBlocks.HOLO_BEACON_NODE.get().defaultBlockState();

        final BlockState infConcrete = ExpansionBlocks.INFECTED_CONCRETE.get().defaultBlockState();
        final BlockState infSteel = ExpansionBlocks.INFECTED_STEEL.get().defaultBlockState();
        final BlockState infBiomass = ExpansionBlocks.INFECTED_BIOMASS.get().defaultBlockState();
        final BlockState infCyst = ExpansionBlocks.INFECTED_CYST.get().defaultBlockState();
        final BlockState infTendril = ExpansionBlocks.INFECTED_TENDRIL_BLOCK.get().defaultBlockState();
        final BlockState infGrate = ExpansionBlocks.INFECTED_GRATE.get().defaultBlockState();
        final BlockState infMembrane = ExpansionBlocks.INFECTED_MEMBRANE.get().defaultBlockState();
        final BlockState infBone = ExpansionBlocks.INFECTED_BONE_PLATE.get().defaultBlockState();
        final BlockState glitchMatrix = ExpansionBlocks.GLITCH_MATRIX_BLOCK.get().defaultBlockState();
        final BlockState glitchWire = ExpansionBlocks.GLITCH_WIREFRAME.get().defaultBlockState();
        final BlockState glitchStatic = ExpansionBlocks.GLITCH_STATIC_BLOCK.get().defaultBlockState();
        final BlockState glitchVoid = ExpansionBlocks.GLITCH_VOID_TILE.get().defaultBlockState();
        final BlockState glitchFrag = ExpansionBlocks.GLITCH_FRAGMENT_PANEL.get().defaultBlockState();
        final BlockState glitchLeak = ExpansionBlocks.GLITCH_DATA_LEAK.get().defaultBlockState();
        final BlockState corrMarble = ExpansionBlocks.CORRUPTED_MARBLE.get().defaultBlockState();
        final BlockState corrGear = ExpansionBlocks.CORRUPTED_GEARWORK.get().defaultBlockState();
        final BlockState corrPipe = ExpansionBlocks.CORRUPTED_PIPE.get().defaultBlockState();
        final BlockState siliconPod = ExpansionBlocks.SILICON_ASSIMILATION_POD.get().defaultBlockState();

        final BlockState tohaFurnace = ExpansionBlocks.TOHA_GRAVITY_FURNACE.get().defaultBlockState();
        final BlockState zeroG = ExpansionBlocks.ZERO_G_CORRIDOR_BLOCK.get().defaultBlockState();
        final BlockState downloadCrystal = ExpansionBlocks.SAFEGUARD_DOWNLOAD_CRYSTAL.get().defaultBlockState();
        final BlockState builderBeacon = ExpansionBlocks.BUILDER_SCHEMATIC_BEACON.get().defaultBlockState();
        final BlockState ribbedConcrete = ExpansionBlocks.RIBBED_CONCRETE.get().defaultBlockState();
        final BlockState boltedSteel = ExpansionBlocks.BOLTED_STEEL_PLATE.get().defaultBlockState();
        final BlockState hazardSteel = ExpansionBlocks.HAZARD_STRIPE_STEEL.get().defaultBlockState();
        final BlockState catwalkMesh = ExpansionBlocks.CATWALK_MESH.get().defaultBlockState();
        final BlockState serverActive = ExpansionBlocks.SERVER_RACK_ACTIVE.get().defaultBlockState();
        final BlockState capacitorBank = ExpansionBlocks.CAPACITOR_BANK.get().defaultBlockState();
        final BlockState ventGrille = ExpansionBlocks.HEAVY_VENT_GRILLE.get().defaultBlockState();
        final BlockState cyanStrip = ExpansionBlocks.CYAN_STRIP_LIGHT.get().defaultBlockState();
        final BlockState amberLight = ExpansionBlocks.AMBER_WARNING_LIGHT.get().defaultBlockState();
        final BlockState copperBoiler = ExpansionBlocks.COPPER_BOILER_PLATE.get().defaultBlockState();
        final BlockState sootBrick = ExpansionBlocks.SOOT_BRICK.get().defaultBlockState();
        final BlockState vicIron = ExpansionBlocks.VICTORIAN_IRONWORK.get().defaultBlockState();
        final BlockState flutedMarble = ExpansionBlocks.FLUTED_MARBLE_COLUMN.get().defaultBlockState();
        final BlockState gildedFrieze = ExpansionBlocks.GILDED_FRIEZE.get().defaultBlockState();
        final BlockState ancientMosaic = ExpansionBlocks.ANCIENT_MOSAIC.get().defaultBlockState();
        final BlockState basaltSteel = ExpansionBlocks.TECTONIC_BASALT_STEEL.get().defaultBlockState();
        final BlockState fissureOre = ExpansionBlocks.FISSURE_ORE_VEIN.get().defaultBlockState();
        final BlockState monolithCore = ExpansionBlocks.MONOLITH_CORE_STONE.get().defaultBlockState();
        final BlockState monolithSeam = ExpansionBlocks.MONOLITH_SEAM_PLATE.get().defaultBlockState();
        final BlockState megadeckPanel = ExpansionBlocks.MEGADECK_PANEL.get().defaultBlockState();
        final BlockState megadeckCap = ExpansionBlocks.MEGADECK_CAPACITOR_TILE.get().defaultBlockState();
        final BlockState abyssalAlloy = ExpansionBlocks.ABYSSAL_OBSIDIAN_ALLOY.get().defaultBlockState();
        final BlockState abyssalStar = ExpansionBlocks.ABYSSAL_STARLIGHT_NODE.get().defaultBlockState();
        final BlockState copperBundle = ExpansionBlocks.COPPER_PIPE_BUNDLE.get().defaultBlockState();
        final BlockState maintConsole = ExpansionBlocks.MAINTENANCE_CONSOLE.get().defaultBlockState();
        final BlockState galvanized = ExpansionBlocks.GALVANIZED_DECK.get().defaultBlockState();
        final BlockState coolFluor = ExpansionBlocks.COOL_FLUORESCENT_PANEL.get().defaultBlockState();
        final BlockState fisherBarrier = ExpansionBlocks.ELECTRO_FISHER_BARRIER.get().defaultBlockState();
        final BlockState redStrobe = ExpansionBlocks.RED_ALERT_STROBE.get().defaultBlockState();
        final BlockState moltenSlag = ModBlocks.MOLTEN_SLAG_EDGE.get().defaultBlockState();

        // v1.1.0 3D Architectural Blocks: Walkable Stairs, Slabs, Walls, Framed Windows, Pipes, Panels & Hologram Altar!
        final BlockState stairsConcrete = Architectural3DBlocks.BRUTALIST_CONCRETE_STAIRS.get().defaultBlockState();
        final BlockState stairsSteel = Architectural3DBlocks.DARK_STEEL_STAIRS.get().defaultBlockState();
        final BlockState stairsMarble = Architectural3DBlocks.CLASSICAL_MARBLE_STAIRS.get().defaultBlockState();
        final BlockState stairsVictorian = Architectural3DBlocks.VICTORIAN_BRICK_STAIRS.get().defaultBlockState();
        final BlockState stairsHolo = Architectural3DBlocks.HOLO_BRIDGE_STAIRS.get().defaultBlockState();
        final BlockState stairsMonolith = Architectural3DBlocks.MONOLITH_SLATE_STAIRS.get().defaultBlockState();

        final BlockState slabConcrete = Architectural3DBlocks.BRUTALIST_CONCRETE_SLAB.get().defaultBlockState();
        final BlockState slabSteel = Architectural3DBlocks.DARK_STEEL_SLAB.get().defaultBlockState();
        final BlockState slabMarble = Architectural3DBlocks.CLASSICAL_MARBLE_SLAB.get().defaultBlockState();
        final BlockState slabVictorian = Architectural3DBlocks.VICTORIAN_BRICK_SLAB.get().defaultBlockState();
        final BlockState slabHolo = Architectural3DBlocks.HOLO_BRIDGE_SLAB.get().defaultBlockState();
        final BlockState slabMonolith = Architectural3DBlocks.MONOLITH_SLATE_SLAB.get().defaultBlockState();

        final BlockState wallConcrete = Architectural3DBlocks.BRUTALIST_CONCRETE_WALL.get().defaultBlockState();
        final BlockState wallSteel = Architectural3DBlocks.DARK_STEEL_WALL.get().defaultBlockState();
        final BlockState wallMarble = Architectural3DBlocks.CLASSICAL_MARBLE_WALL.get().defaultBlockState();
        final BlockState wallBrass = Architectural3DBlocks.VICTORIAN_BRASS_WALL.get().defaultBlockState();

        final BlockState winIndN = Architectural3DBlocks.INDUSTRIAL_WINDOW_FRAME.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.NORTH);
        final BlockState winIndE = Architectural3DBlocks.INDUSTRIAL_WINDOW_FRAME.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.EAST);
        final BlockState winNeonN = Architectural3DBlocks.NEON_ATRIUM_WINDOW.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.NORTH);
        final BlockState winNeonE = Architectural3DBlocks.NEON_ATRIUM_WINDOW.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.EAST);
        final BlockState winGothN = Architectural3DBlocks.GOTHIC_ARCHED_WINDOW.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.NORTH);
        final BlockState winGothE = Architectural3DBlocks.GOTHIC_ARCHED_WINDOW.get().defaultBlockState().setValue(Architectural3DBlocks.FramedWindowBlock.FACING, Direction.EAST);

        final BlockState gratePanel = Architectural3DBlocks.BRUTALIST_GRATE_PANEL.get().defaultBlockState();
        final BlockState pipeElbow = Architectural3DBlocks.MODULAR_PIPE_ELBOW.get().defaultBlockState();
        final BlockState bulkheadPanel = Architectural3DBlocks.RIBBED_BULKHEAD_PANEL.get().defaultBlockState();
        final BlockState loreTerminal = Architectural3DBlocks.LORE_DATA_TERMINAL.get().defaultBlockState();
        final BlockState holoAltar = Architectural3DBlocks.HOLOGRAM_SHRINE_ALTAR.get().defaultBlockState();
        final BlockState fallenTraveler = Architectural3DBlocks.FALLEN_TRAVELER_REMAINS.get().defaultBlockState();
        final BlockState dormantBuilder = Architectural3DBlocks.DORMANT_BUILDER_CHASSIS.get().defaultBlockState();

        // v1.2.0 Living Megastructure: 3x3 Fabricator, Collapsing Cracked Grate & 4 Mineable 3D Resource Veins!
        final BlockState fabricator = ModBlocks.INDUSTRIAL_FABRICATOR.get().defaultBlockState();
        final BlockState crackedGrate = ModBlocks.CRACKED_CATWALK_GRATE.get().defaultBlockState();
        final BlockState veinSalvage = ModBlocks.SALVAGE_ALLOY_VEIN.get().defaultBlockState();
        final BlockState veinConduit = ModBlocks.ENERGIZED_CONDUIT_VEIN.get().defaultBlockState();
        final BlockState veinBrass = ModBlocks.PRESSURIZED_BRASS_VEIN.get().defaultBlockState();
        final BlockState veinQuantum = ModBlocks.QUANTUM_CRYSTAL_VEIN.get().defaultBlockState();

        BlockState stairFor(PalimpsestNoise.SectorType sec, Direction dir) {
            BlockState base = switch (sec) {
                case CLASSICAL_RUINS, IVORY_CITADEL -> stairsMarble;
                case GOTHIC_VICTORIAN -> stairsVictorian;
                case HOLOGRAPHIC_SECTOR, CYBER_MEGACITY -> stairsHolo;
                case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID, MONOLITH_FIELD -> stairsMonolith;
                case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE, MEGADECK_EXPANSE -> stairsSteel;
                default -> stairsConcrete;
            };
            return base.setValue(StairBlock.FACING, dir);
        }

        BlockState wallFor(PalimpsestNoise.SectorType sec) {
            return switch (sec) {
                case CLASSICAL_RUINS, IVORY_CITADEL -> wallMarble;
                case GOTHIC_VICTORIAN -> wallBrass;
                case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE, MEGADECK_EXPANSE, CYBER_MEGACITY -> wallSteel;
                default -> wallConcrete;
            };
        }

        BlockState windowFor(PalimpsestNoise.SectorType sec, boolean eastWestWall) {
            return switch (sec) {
                case CYBER_MEGACITY, HOLOGRAPHIC_SECTOR -> eastWestWall ? winNeonE : winNeonN;
                case GOTHIC_VICTORIAN, CLASSICAL_RUINS, IVORY_CITADEL -> eastWestWall ? winGothE : winGothN;
                default -> eastWestWall ? winIndE : winIndN;
            };
        }

        BlockState coolFluorescent(Palette ignored) { return coolFluor; }
        BlockState electroFisherBarrier(Palette ignored) { return fisherBarrier; }
        BlockState redAlert(Palette ignored) { return redStrobe; }
        BlockState moltenEdge(Palette ignored) { return moltenSlag; }

        BlockState infectedOrGlitch(int wx, int y, int wz) {
            return switch (PalimpsestNoise.hashInt(wx, y, wz, SEED + 4444L, 4)) {
                case 0 -> infBiomass;
                case 1 -> glitchMatrix;
                case 2 -> infCyst;
                default -> infConcrete;
            };
        }
    }

    private void fillYRangeIntoSections(
            int chunkX, int chunkZ,
            int minBuildY, int maxBuildY,
            long activeEpoch,
            LevelChunkSection[] sections, int minSectionY,
            Heightmap oceanFloor, Heightmap worldSurface,
            ChunkAccess beOwner
    ) {
        Palette p = getPalette();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int chunkMinX = chunkX << 4;
        int chunkMinZ = chunkZ << 4;

        // v1.2.0 Precompute thread-safe 4x16x4 Trilinear 3D Noise Field ONCE per chunk!
        PalimpsestNoise3D.ChunkNoiseField noiseField = PalimpsestNoise3D.threadLocalField();
        noiseField.fillForChunk(chunkMinX, chunkMinZ, minBuildY, maxBuildY, activeEpoch, SEED);

        // v1.2.1 4-Corner Uniform-Sector Fast Path (skips 252 redundant Voronoi evaluations on ~85% of chunks!)
        PalimpsestNoise.SectorSample c00 = PalimpsestNoise.sampleSector(chunkMinX, chunkMinZ);
        PalimpsestNoise.SectorSample c10 = PalimpsestNoise.sampleSector(chunkMinX + 15, chunkMinZ);
        PalimpsestNoise.SectorSample c01 = PalimpsestNoise.sampleSector(chunkMinX, chunkMinZ + 15);
        PalimpsestNoise.SectorSample c11 = PalimpsestNoise.sampleSector(chunkMinX + 15, chunkMinZ + 15);
        boolean uniformChunkSector = c00.blendWeight() <= 0.01 && c10.blendWeight() <= 0.01
                && c01.blendWeight() <= 0.01 && c11.blendWeight() <= 0.01
                && c00.primary() == c10.primary() && c00.primary() == c01.primary() && c00.primary() == c11.primary()
                && c00.centerX() == c11.centerX() && c00.centerZ() == c11.centerZ();

        for (int lx = 0; lx < 16; lx++) {
            int wx = chunkMinX + lx;
            int cellX = Math.floorDiv(wx, MACRO_CELL);
            int inX = Math.floorMod(wx, MACRO_CELL);
            int dx = inX - 128;
            int absDx = Math.abs(dx);
            int edgeX = Math.min(inX, MACRO_CELL - 1 - inX);

            for (int lz = 0; lz < 16; lz++) {
                int wz = chunkMinZ + lz;
                int cellZ = Math.floorDiv(wz, MACRO_CELL);
                int inZ = Math.floorMod(wz, MACRO_CELL);
                int dz = inZ - 128;
                int absDz = Math.abs(dz);
                int edgeZ = Math.min(inZ, MACRO_CELL - 1 - inZ);

                int distSq = dx * dx + dz * dz;
                int cheb = Math.max(absDx, absDz);

                PalimpsestNoise.SectorSample sample = uniformChunkSector ? c00 : PalimpsestNoise.sampleSector(wx, wz);
                PalimpsestNoise.SectorType primary = sample.primary();
                PalimpsestNoise.SectorType secondary = sample.secondary();
                double blend = uniformChunkSector ? 0.0 : sample.blendWeight();

                PalimpsestNoise.SectorType effectiveSector;
                if (blend > 0.02) {
                    double blendNoise = PalimpsestNoise.hashDouble(wx >> 2, 13, wz >> 2, SEED);
                    effectiveSector = (blendNoise < blend) ? secondary : primary;
                } else {
                    effectiveSector = primary;
                }

                int spX = Math.abs(wx);
                int spZ = Math.abs(wz);
                int spCheb = Math.max(spX, spZ);

                int arenaDx = wx - sample.centerX();
                int arenaDz = wz - sample.centerZ();
                int arenaDistSq = arenaDx * arenaDx + arenaDz * arenaDz;
                boolean inOriginSpawn = (sample.centerX() == 0 && sample.centerZ() == 0);
                boolean inBossArena = (!inOriginSpawn && arenaDistSq <= 1764); // R=42 Colossal Multi-Level Boss Colosseum!
                int arenaBaseY = primary.defaultArrivalY;

                // Unique Characterized Per-Sector Safe Zone Village / Enclave (72m East of Sector Hub!)
                int sszDx = wx - (sample.centerX() + SafeZoneRegistry.SECTOR_SAFE_OFFSET_X);
                int sszDz = wz - sample.centerZ();
                int sszDistSq = sszDx * sszDx + sszDz * sszDz;
                boolean inSectorSafeZone = (!inOriginSpawn && sszDistSq <= (SafeZoneRegistry.SECTOR_SAFE_RADIUS + 4) * (SafeZoneRegistry.SECTOR_SAFE_RADIUS + 4));

                // v1.1.7 Rare Self-Contained Derelict Urban Building Complex (1 in 16 macro-cells = ~6.25%, 64x64 footprint, 6 stories!)
                int urbanRoll = PalimpsestNoise.hashInt(cellX, 53, cellZ, SEED + 7717L, 16);
                boolean hasUrbanComplex = (!inOriginSpawn && !inBossArena && !inSectorSafeZone && urbanRoll == 0);
                boolean inUrbanComplexFootprint = hasUrbanComplex && inX >= 32 && inX < 96 && inZ >= 32 && inZ < 96;

                // Rare Themed POI Outpost with Supply Crates (1 in 16 macro-cells = ~6.25%, mutually exclusive with Urban Complex!)
                int poiRoll = PalimpsestNoise.hashInt(cellX, 97, cellZ, SEED + 9091L, 16);
                boolean hasPoi = (!inOriginSpawn && !inBossArena && !inSectorSafeZone && !hasUrbanComplex && poiRoll == 0);
                int poiDx = inX - 164, poiDz = inZ - 96;
                boolean inPoiFootprint = hasPoi && Math.abs(poiDx) <= 9 && Math.abs(poiDz) <= 9;

                // Sporadic Colossal Brutalist Ruins / Inactive Block-Built Giant Colossi (3 in 18 cells = ~16.6%, centered at inX=96, inZ=160)
                int macroRoll = PalimpsestNoise.hashInt(cellX, 71, cellZ, SEED + 8081L, 18);
                boolean hasColossus = (!inOriginSpawn && !inBossArena && !inSectorSafeZone && !hasUrbanComplex && !hasPoi && macroRoll <= 2);
                int colDx = inX - 96, colDz = inZ - 160;
                boolean inColossusFootprint = hasColossus && Math.abs(colDx) <= 22 && Math.abs(colDz) <= 22;

                // v1.2.0 De-Gridified Organic Traversal Network: Cardinal cell-edge arteries + winding domain-warped skybridges!
                int warpBridgeX = Math.round(PalimpsestNoise3D.warpedFbm2(wz * 0.0055, 19.3, SEED + 3331L) * 24.0F);
                int warpBridgeZ = Math.round(PalimpsestNoise3D.warpedFbm2(wx * 0.0055, 73.1, SEED + 3337L) * 24.0F);
                int warpedMainX = inX + warpBridgeX;
                int warpedMainZ = inZ + warpBridgeZ;
                boolean onOrganicBridge = (warpedMainX >= 126 && warpedMainX <= 130) || (warpedMainZ >= 126 && warpedMainZ <= 130);
                boolean onTraversalGrid =
                        edgeX <= 3 || edgeZ <= 3
                        || (inX >= 60 && inX <= 68 && inZ >= 60 && inZ <= 68)
                        || (inX >= 188 && inX <= 196 && inZ >= 188 && inZ <= 196)
                        || (inX >= 60 && inX <= 68 && inZ >= 188 && inZ <= 196)
                        || (inX >= 188 && inX <= 196 && inZ >= 60 && inZ <= 68)
                        || (inX >= 121 && inX <= 125)
                        || (inZ >= 189 && inZ <= 195);

                int cachedSecIdx = -1;
                LevelChunkSection cachedSec = null;
                BlockState prevSolidBelow = p.air;
                int cachedStratumForSub = Integer.MIN_VALUE;
                int subRegion = 1;

                for (int localY = minBuildY; localY < maxBuildY; localY++) {
                    long trueY = activeEpoch * EPOCH_SPAN + localY;
                    int y = (int) trueY;
                    int stratum = (int) Math.floorDiv(trueY, (long) STRATUM_HEIGHT);
                    int local256 = Math.floorMod(trueY, STRATUM_HEIGHT);
                    if (stratum != cachedStratumForSub) {
                        cachedStratumForSub = stratum;
                        subRegion = PalimpsestNoise.sampleSubRegion(wx, wz, stratum);
                    }
                    BlockState state;

                    // 1. Dedicated Spawn Express Elevator Shaft at (0, wz=16) spanning ALL altitudes!
                    if (activeEpoch == 0L && inOriginSpawn && spX <= 2 && Math.abs(wz - 16) <= 2) {
                        int ex = spX;
                        int ez = Math.abs(wz - 16);
                        boolean isLanding = (local256 == 23 || local256 == 63 || local256 == 127 || local256 == 191);
                        boolean isBtn = (local256 == 24 || local256 == 64 || local256 == 128 || local256 == 192);
                        if (ex == 2 && ez == 2) state = (Math.floorMod(y, 16) == 0) ? p.lightSlit : p.steel;
                        else if (isLanding && ex <= 1 && ez <= 1) state = p.elevatorPlatform;
                        else if (isBtn && ex == 2 && ez == 1) state = p.elevatorButtonN;
                        else state = p.air;
                    }
                    // 2. Holographic Safe Zone Dome Sanctuary at Spawn (Epoch 0, Y = 54..90)
                    else if (activeEpoch == 0L && inOriginSpawn && spCheb <= 26 && localY >= 54 && localY <= 90) {
                        state = buildSpawnSanctuary(wx, localY, wz, spX, spZ, spCheb, p);
                    }
                    // 3. Colossal Multi-Level Boss Colosseum at each Sector's exact defaultArrivalY!
                    else if (activeEpoch == 0L && inBossArena && localY >= arenaBaseY - 8 && localY <= arenaBaseY + 54) {
                        state = buildBossArena(arenaDx, localY - arenaBaseY, arenaDz, arenaDistSq, primary, p);
                    }
                    // 3.5 Unique Characterized Per-Sector Safe Zone Village / Enclave (every non-origin Sector!)
                    else if (activeEpoch == 0L && inSectorSafeZone && localY >= arenaBaseY - 6 && localY <= arenaBaseY + 24) {
                        state = buildSectorSafeZone(sszDx, localY - arenaBaseY, sszDz, sszDistSq, primary, p);
                    }
                    // 4. Pure Monumental Sector Architecture + RARE Self-Contained Derelict Buildings, Colossal Ruins & POIs!
                    else {
                        if (inUrbanComplexFootprint && local256 >= 24 && local256 < 96 && isUrbanInteriorBiome(effectiveSector)) {
                            // Rare self-contained 64x64 6-story derelict brutalist building complex (~1 per 16 macro-cells!)
                            state = buildUrbanInteriorOverlay(wx, y, local256, stratum, wz, effectiveSector, p);
                        } else {
                            state = buildSectorBlock(effectiveSector, wx, y, local256, stratum, wz, cellX, cellZ,
                                    inX, inZ, dx, dz, absDx, absDz, edgeX, edgeZ, distSq, cheb, p);
                            // Sub-Region 2 (RUINED_COLLAPSE): procedural battle-scarred ruins, breached concrete & rubble!
                            if (subRegion == 2 && !state.isAir() && state != p.water && state != p.condensedWater
                                    && state != p.coolantOil && state != p.crate && state != p.loreTerminal) {
                                int ruinHash = PalimpsestNoise.hashInt(wx >> 1, y >> 1, wz >> 1, SEED + 31337L, 12);
                                if (ruinHash == 0 && Math.floorMod(local256, 32) > 2) state = p.air;
                                else if (ruinHash == 1) state = p.corroded;
                                else if (ruinHash == 2 && state == p.concrete) state = p.aged;
                            }
                        }

                        // Sporadic Colossal Brutalist Ruins, Molten GBE Impact Craters & Giant Inactive Block-Built Colossi!
                        if (inColossusFootprint && local256 >= 60 && local256 <= 118) {
                            BlockState lm = buildColossalLandmark(colDx, local256 - 63, colDz, macroRoll, effectiveSector, p);
                            if (lm != null) state = lm;
                        }

                        // Rare Themed Sector POI (Sporadic Village/Shelter, 2-Story Dungeon Vault, or Observation Tower with Loot Crates!)
                        if (inPoiFootprint && local256 >= 62 && local256 <= 86) {
                            int poiKind = PalimpsestNoise.hashInt(cellX, stratum, cellZ, SEED + 9923L, 3);
                            BlockState poi = buildSectorPoi(poiDx, local256 - 63, poiDz, poiKind, effectiveSector, p);
                            if (poi != null) state = poi;
                        }

                        // 100% Biome-Adaptive Universal Connected Traversal Overlay (real walkable stairs + headroom tunnels!)
                        if (onTraversalGrid) {
                            BlockState trav = buildConnectedTraversalOverlay(inX, inZ, edgeX, edgeZ, local256, y, effectiveSector, p);
                            if (trav != null) {
                                state = trav;
                            }
                        } else if (onOrganicBridge && (local256 == 63 || local256 == 127 || local256 == 191 || (local256 >= 64 && local256 <= 67))) {
                            // Domain-warped curving skybridge crossing megacaverns organically (with occasional cracked hazard grates!)
                            if (local256 == 63 || local256 == 127 || local256 == 191) {
                                float bFrac = noiseField.fracture(lx, localY, lz);
                                boolean edgeRail = (warpedMainX == 126 || warpedMainX == 130 || warpedMainZ == 126 || warpedMainZ == 130);
                                if (!edgeRail && bFrac > 0.78F && ((wx + wz) & 3) == 0) {
                                    state = p.crackedGrate;
                                } else {
                                    state = edgeRail ? p.boltedSteel : p.catwalkMesh;
                                }
                            } else if (local256 == 64 && (warpedMainX == 126 || warpedMainX == 130 || warpedMainZ == 126 || warpedMainZ == 130)
                                    && Math.floorMod(wx + wz, 6) != 0) {
                                state = p.wallFor(effectiveSector);
                            } else {
                                state = p.air;
                            }
                        }

                        // v1.2.0 3D NOISE REVOLUTION: Macro-Cavern Contrast, Spaghetti Crawlspaces, Ridged Fractures, Cascades & Mineable Veins!
                        boolean protectedFeature = onTraversalGrid || onOrganicBridge || inUrbanComplexFootprint || inPoiFootprint || inColossusFootprint
                                || state == p.crate || state == p.loreTerminal || state == p.terminal || state == p.tohaFurnace
                                || state == p.elevatorPlatform || state == p.elevatorButtonN || state == p.ladderS
                                || state == p.fallenTraveler || state == p.dormantBuilder || state == p.bench || state == p.fabricator;
                        if (!protectedFeature) {
                            float macroVoid = noiseField.macroVoid(lx, localY, lz);
                            float fracture = noiseField.fracture(lx, localY, lz);
                            float noodle = noiseField.noodle(lx, localY, lz);
                            float vein = noiseField.vein(lx, localY, lz);

                            if (macroVoid > 0.34F && effectiveSector != PalimpsestNoise.SectorType.OBSIDIAN_EXPANSE
                                    && effectiveSector != PalimpsestNoise.SectorType.HOLOGRAPHIC_SECTOR) {
                                // 1. Sweeping 3D Cathedral-Scale Megacavern carving right across rigid grids!
                                if (!state.isAir() && state != p.water && state != p.condensedWater && state != p.coolantOil) {
                                    if (macroVoid > 0.39F) {
                                        // Hanging fluid cascades pouring down dramatic fractured megacavern rims!
                                        if (fracture > 0.84F && (effectiveSector == PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS
                                                || effectiveSector == PalimpsestNoise.SectorType.CONDUIT_JUNGLE
                                                || effectiveSector == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL
                                                || effectiveSector == PalimpsestNoise.SectorType.GOTHIC_VICTORIAN)) {
                                            state = (stratum <= -2 || effectiveSector == PalimpsestNoise.SectorType.GOTHIC_VICTORIAN)
                                                    ? p.coolantOil : p.condensedWater;
                                        } else {
                                            state = p.air;
                                        }
                                    } else if (state == p.catwalkMesh || state == p.galvanized || state == p.grate) {
                                        // Reactive collapsing hazard grates along sheared chasm ledges!
                                        state = p.crackedGrate;
                                    } else {
                                        // Weathered exposed steel/corroded edge framing the chasm!
                                        state = (fracture > 0.65F) ? p.corroded : p.boltedSteel;
                                    }
                                }
                            } else if (macroVoid < -0.45F && isUrbanInteriorBiome(effectiveSector)) {
                                // 2. Claustrophobic Dense Brutalist Bulkhead Massif pierced by winding 3D Spaghetti Tunnels!
                                if (noodle < 0.145F) {
                                    state = (noodle > 0.132F && Math.floorMod(wx + y + wz, 29) == 0) ? p.lightSlit : p.air;
                                } else if (state.isAir()) {
                                    state = (fracture > 0.72F) ? p.ribbedConcrete : (stratum < 0 ? p.aged : p.concrete);
                                }
                            }

                            // 3. Continuous Ridged 3D Fault Cracks & Organic Weathering Blobs (kills single-block salt/pepper repetition!)
                            if (!state.isAir() && state != p.water && state != p.condensedWater && state != p.coolantOil) {
                                if (fracture > 0.86F && Math.floorMod(local256, 32) > 2) {
                                    state = p.air;
                                } else if (fracture > 0.77F && (state == p.concrete || state == p.ribbedConcrete)) {
                                    state = (effectiveSector == PalimpsestNoise.SectorType.CLASSICAL_RUINS) ? p.mossRoot : p.corroded;
                                }
                                // 4. True 3D Mineable Resource Veins embedded organically in walls, pillars & fractured ledges!
                                else if (vein > 0.43F && (state == p.concrete || state == p.aged || state == p.ribbedConcrete
                                        || state == p.boltedSteel || state == p.basaltSteel || state == p.sootBrick
                                        || state == p.marble || state == p.monolithCore || state == p.abyssalAlloy)) {
                                    if (vein > 0.62F && (trueY < -120L || fracture > 0.62F)) {
                                        state = p.veinQuantum;
                                    } else if (vein > 0.54F) {
                                        state = (effectiveSector == PalimpsestNoise.SectorType.GOTHIC_VICTORIAN
                                                || effectiveSector == PalimpsestNoise.SectorType.CLASSICAL_RUINS
                                                || effectiveSector == PalimpsestNoise.SectorType.CONDUIT_JUNGLE)
                                                ? p.veinBrass : p.veinConduit;
                                    } else {
                                        state = p.veinSalvage;
                                    }
                                }
                            }
                        }

                        if (!state.isAir() && blend > 0.06 && state != p.water && state != p.condensedWater && state != p.coolantOil) {
                            state = applyOrganicTransitionBlend(state, secondary, wx, y, wz, p);
                        }

                        // v1.1.1 BLAME! Environmental Storytelling: Colossal Ancient GBE Bore Scar punching dead-straight through dozens of walls!
                        if (!onTraversalGrid && !inPoiFootprint && ((cellX + cellZ + stratum) & 3) == 1) {
                            int scarDz = inZ - 154;
                            int scarDy = local256 - 78;
                            int scarR2 = scarDz * scarDz + scarDy * scarDy;
                            if (scarR2 <= 5) {
                                state = p.air;
                            } else if (scarR2 <= 10 && !state.isAir() && state != p.water && state != p.condensedWater) {
                                state = (((wx + y + wz) & 3) == 0) ? p.moltenSlag : p.corroded;
                            }
                        }

                        // Strict EXCLUSIVE Per-Biome Flora Scattering (NO random cross-biome bleed!)
                        if (state.isAir() && !prevSolidBelow.isAir()
                                && prevSolidBelow != p.water && prevSolidBelow != p.condensedWater && prevSolidBelow != p.coolantOil
                                && prevSolidBelow != p.holoFakeFloor && prevSolidBelow != p.holoFakeBridge && prevSolidBelow != p.glitchVoid
                                && prevSolidBelow != p.elevatorPlatform && prevSolidBelow != p.ladderS && prevSolidBelow != p.zeroG
                                && !(prevSolidBelow.getBlock() instanceof StairBlock)
                                && !onTraversalGrid && !inPoiFootprint) {
                            int fh = PalimpsestNoise.hashInt(wx, y, wz, SEED + 9991L, 46);
                            if (fh == 0) {
                                state = SectorEcologyRegistry.pickExclusiveFlora(effectiveSector,
                                        PalimpsestNoise.hashInt(wx, y + 7, wz, SEED + 5511L, 64)).defaultBlockState();
                            }
                        }
                    }

                    // Track solid surface below for flora placement (ignore flora itself so plants don't stack!)
                    prevSolidBelow = (!state.isAir() && !(state.getBlock() instanceof com.palimpsest.block.ExpansionBlockBehaviors.PalimpsestFloraBlock))
                            ? state : p.air;

                    if (!state.isAir()) {
                        int sectionIdx = (localY >> 4) - minSectionY;
                        if (sectionIdx < 0 || sectionIdx >= sections.length) continue;
                        if (sectionIdx != cachedSecIdx) {
                            cachedSecIdx = sectionIdx;
                            cachedSec = sections[sectionIdx];
                        }
                        if (cachedSec != null) {
                            cachedSec.setBlockState(lx, localY & 15, lz, state, false);
                        }
                        // Auto-instantiate BlockEntities (BlastDoor, HologramWall, HologramAltar, LoreProjector, AnimatedProps) via MutableBlockPos!
                        if (beOwner != null && state.hasBlockEntity() && state.getBlock() instanceof net.minecraft.world.level.block.EntityBlock eb) {
                            mutablePos.set(wx, localY, wz);
                            net.minecraft.world.level.block.entity.BlockEntity be = eb.newBlockEntity(mutablePos.immutable(), state);
                            if (be != null) beOwner.setBlockEntity(be);
                        }
                        if (oceanFloor != null) oceanFloor.update(lx, localY, lz, state);
                        if (worldSurface != null) worldSurface.update(lx, localY, lz, state);
                    }
                }
            }
        }
    }

    private static boolean isUrbanInteriorBiome(PalimpsestNoise.SectorType sec) {
        return sec != PalimpsestNoise.SectorType.ABYSSAL_VOID
                && sec != PalimpsestNoise.SectorType.BLACK_HORIZON
                && sec != PalimpsestNoise.SectorType.OBSIDIAN_EXPANSE
                && sec != PalimpsestNoise.SectorType.HOLOGRAPHIC_SECTOR;
    }

    /**
     * v1.1.0 Continuous Modular Windowed Urban Interiors (Eliminates Floating Isolated Platforms!):
     * Generates cohesive multi-story Megacity rooms, enclosed corridors, framed 3D industrial/neon/gothic windows
     * overlooking chasms, walkable interior StairBlock stairwells connecting floors without parkour, overhead pipes,
     * ribbed bulkhead paneling, lore data terminals, and salvage supply crates!
     */
    private BlockState buildUrbanInteriorOverlay(
            int wx, int y, int local256, int stratum, int wz, PalimpsestNoise.SectorType sector, Palette p
    ) {
        // 16x16 horizontal modular room grid x 12-block floor height (continuous multi-story city!)
        int rx = Math.floorMod(wx, 16);
        int rz = Math.floorMod(wz, 16);
        int roomX = Math.floorDiv(wx, 16);
        int roomZ = Math.floorDiv(wz, 16);
        int story = Math.floorDiv(local256, 12);
        int ry = Math.floorMod(local256, 12); // 0 = floor, 1..10 = room interior, 11 = ceiling slab

        // Biome-adaptive structural materials
        BlockState wallMat = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.marble;
            case GOTHIC_VICTORIAN -> p.sootBrick;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> p.corroded;
            case CORRUPTED_INFECTION -> p.infConcrete;
            case CYBER_MEGACITY, MEGADECK_EXPANSE -> p.ribbedConcrete;
            case TECTONIC_FISSURE -> p.basaltSteel;
            default -> p.concrete;
        };
        BlockState trimMat = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.gildedFrieze;
            case GOTHIC_VICTORIAN -> p.gearwork;
            case CYBER_MEGACITY -> p.amberLight;
            case CORRUPTED_INFECTION -> p.glitchMatrix;
            default -> p.boltedSteel;
        };
        BlockState floorMat = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.marble;
            case GOTHIC_VICTORIAN -> p.sootBrick;
            case CYBER_MEGACITY, MEGADECK_EXPANSE -> p.galvanized;
            case CORRUPTED_INFECTION -> p.infConcrete;
            default -> p.aged;
        };
        BlockState lamp = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.brazier;
            case GOTHIC_VICTORIAN -> p.vicLamp;
            case CYBER_MEGACITY -> p.cyanStrip;
            case CORRUPTED_INFECTION -> p.infCyst;
            default -> p.floodlight;
        };

        // Carve dramatic open light-wells / atrium canyons every 4x4 room block so windows look into colossal vistas!
        boolean isAtriumShaft = (Math.floorMod(roomX, 4) == 0 && Math.floorMod(roomZ, 4) == 0);
        if (isAtriumShaft) {
            // Spanning skybridge walkways crossing the open atrium every 2nd story with safety WallBlock railings!
            if ((story & 1) == 0 && (rx >= 6 && rx <= 9 || rz >= 6 && rz <= 9)) {
                if (ry == 0) return (rx == 6 || rx == 9 || rz == 6 || rz == 9) ? trimMat : floorMat;
                if (ry == 1 && ((rx == 6 || rx == 9) && (rz < 6 || rz > 9) || (rz == 6 || rz == 9) && (rx < 6 || rx > 9))) {
                    return p.wallFor(sector);
                }
            }
            if ((rx == 0 || rx == 15) && (rz == 0 || rz == 15)) return (ry == 6) ? lamp : trimMat;
            return p.air;
        }

        // Room floor & ceiling decks
        if (ry == 0) {
            // Stairwell opening on stair rooms (every 3rd room has a full walkable 12-step interior StairBlock staircase!)
            boolean isStairRoom = (Math.floorMod(roomX + roomZ, 3) == 0);
            if (isStairRoom && rx >= 11 && rx <= 13 && rz >= 2 && rz <= 13) return p.air;
            if (rx == 0 || rx == 15 || rz == 0 || rz == 15) return trimMat;
            return ((rx == 7 || rx == 8 || rz == 7 || rz == 8) && sector == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL) ? p.catwalkMesh : floorMat;
        }
        if (ry == 11) {
            boolean isStairRoom = (Math.floorMod(roomX + roomZ, 3) == 0);
            if (isStairRoom && rx >= 11 && rx <= 13 && rz >= 2 && rz <= 13) return p.air;
            if (rx == 8 && rz == 8) return lamp;
            if (rx == 3 || rz == 3) return p.pipeElbow;
            return wallMat;
        }

        // Exterior & partition walls with wide connecting doorways AND framed 3D industrial/neon/gothic windows!
        boolean onXWall = (rx == 0 || rx == 15);
        boolean onZWall = (rz == 0 || rz == 15);
        if (onXWall || onZWall) {
            if (onXWall && onZWall) return (ry == 5) ? p.bulkheadPanel : trimMat; // Corner columns
            int along = onXWall ? rz : rx;
            // Open connected corridor archways (width 4, height 4) linking neighboring rooms seamlessly!
            boolean neighborIsAtrium = (onXWall && Math.floorMod(roomZ, 4) == 0 && Math.floorMod(roomX + (rx == 0 ? -1 : 1), 4) == 0)
                    || (onZWall && Math.floorMod(roomX, 4) == 0 && Math.floorMod(roomZ + (rz == 0 ? -1 : 1), 4) == 0);
            if (!neighborIsAtrium && along >= 6 && along <= 9 && ry >= 1 && ry <= 4) {
                // Occasional synchronized Blast Door between urban sectors!
                if (ry <= 3 && Math.floorMod(roomX * 5 + roomZ * 7 + story, 5) == 0 && (rx == 0 || rz == 0)) {
                    return p.blastDoorN.setValue(BlastDoorBlock.FACING, onXWall ? Direction.EAST : Direction.NORTH);
                }
                return p.air;
            }
            // Framed 3D Industrial / Neon / Gothic Windows on upper story wall bands & atrium-facing facades!
            if (ry >= 3 && ry <= 8 && along >= 3 && along <= 12 && (along != 7 && along != 8)) {
                if (neighborIsAtrium || ry >= 5) {
                    return p.windowFor(sector, onXWall);
                }
            }
            if (ry == 2 || ry == 9) return p.bulkheadPanel;
            return wallMat;
        }

        // Walkable Interior StairBlock Staircase (every 3rd room connects floor story -> story+1 smoothly with ZERO jumping!)
        boolean isStairRoom = (Math.floorMod(roomX + roomZ, 3) == 0);
        if (isStairRoom && rx >= 11 && rx <= 13 && rz >= 2 && rz <= 13) {
            int step = rz - 2; // 0..11 climbing North -> South!
            if (ry == step) return p.stairFor(sector, Direction.SOUTH);
            if (ry == step - 1) return floorMat;
            return p.air;
        }
        // Safety WallBlock railing alongside interior stairwell
        if (isStairRoom && rx == 10 && rz >= 2 && rz <= 13 && ry == 1) return p.wallFor(sector);

        // v1.1.7 Sparse BLAME! Derelict Interior Furnishing (~75% empty eerie concrete rooms; rare salvage, terminals & relics!)
        int decorRoll = PalimpsestNoise.hashInt(roomX, story * 13 + stratum, roomZ, SEED + 7071L, 32);
        if (ry == 1) {
            if (rx == 3 && rz == 3 && decorRoll <= 1) return p.crate;
            if (rx == 3 && rz == 12 && decorRoll == 2) return p.loreTerminal;
            if (rx == 6 && rz == 3 && decorRoll == 3) return p.maintConsole;
            if (rx == 6 && rz == 12 && decorRoll == 4) return p.serverActive;
            if (rx == 4 && rz == 8 && decorRoll == 5) return p.bench;
            // Environmental Storytelling Micro-Scene 1: Collapsed wanderer leaning against corridor wall!
            if (rx == 1 && rz == 13 && decorRoll == 6) {
                return p.fallenTraveler.setValue(Architectural3DBlocks.EnvironmentalRelicBlock.FACING, Direction.EAST);
            }
            // Environmental Storytelling Micro-Scene 2: Frozen Builder unit halted mid-construction!
            if (rx == 7 && rz == 7 && decorRoll == 7) {
                return p.dormantBuilder.setValue(Architectural3DBlocks.EnvironmentalRelicBlock.FACING, Direction.SOUTH);
            }
        }
        // Unfinished suspended steel girder beside Frozen Builder micro-scene!
        if (decorRoll == 7 && rx == 8 && rz == 7 && ry >= 1 && ry <= 4) return p.boltedSteel;
        if (decorRoll == 7 && rx >= 7 && rx <= 9 && rz == 7 && ry == 5) return p.hazardSteel;
        if (ry == 10 && (rx == 3 || rz == 3)) return (rx == 3 && rz == 3) ? p.pipeElbow : (rx == 3 ? p.pipeZ : p.pipeX);
        if (ry >= 1 && ry <= 3 && rx == 5 && rz >= 5 && rz <= 7 && decorRoll == 8) return p.gratePanel;
        return p.air;
    }

    private BlockState buildSectorBlock(
            PalimpsestNoise.SectorType sector,
            int wx, int y, int local256, int stratum, int wz, int cellX, int cellZ,
            int inX, int inZ, int dx, int dz, int absDx, int absDz, int edgeX, int edgeZ, int distSq, int cheb,
            Palette p
    ) {
        return switch (sector) {
            case AQUATIC_AQUEDUCTS -> buildAquatic(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, edgeX, edgeZ, p);
            case VERTICAL_ELEVATORS -> buildVerticalElevators(wx, y, local256, stratum, wz, cellX, cellZ, inX, inZ, dx, dz, absDx, absDz, cheb, p);
            case LABYRINTH_STAIRS -> buildLabyrinthStairs(wx, y, local256, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case GOTHIC_VICTORIAN -> buildGothicVictorian(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case CLASSICAL_RUINS -> buildClassicalRuins(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case ABYSSAL_VOID -> buildAbyssalVoid(wx, y, local256, stratum, wz, cellX, cellZ, inX, inZ, dx, dz, absDx, absDz, p);
            case MEGADECK_EXPANSE -> buildMegadeckExpanse(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case MONOLITH_FIELD -> buildMonolithField(wx, y, local256, stratum, wz, inX, inZ, p);
            case CONDUIT_JUNGLE -> buildConduitJungle(wx, y, local256, stratum, wz, inX, inZ, p);
            case TECTONIC_FISSURE -> buildTectonicFissure(wx, y, local256, stratum, wz, inX, inZ, dx, absDx, p);
            case SERVICE_SHAFTS -> buildServiceShafts(wx, y, local256, wz, p);
            case HOLOGRAPHIC_SECTOR -> buildHolographicSector(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case CORRUPTED_INFECTION -> buildCorruptedInfection(wx, y, local256, stratum, wz, cellX, cellZ, inX, inZ, dx, dz, absDx, absDz, edgeX, edgeZ, distSq, cheb, p);
            case CYBER_MEGACITY -> buildCyberMegacity(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case IVORY_CITADEL -> buildIvoryCitadel(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case BLACK_HORIZON -> buildBlackHorizon(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            case OBSIDIAN_EXPANSE -> buildObsidianExpanse(wx, y, local256, stratum, wz, inX, inZ, dx, dz, absDx, absDz, p);
            default -> buildBrutalist(wx, y, local256, stratum, wz, cellX, cellZ, inX, inZ, dx, dz, absDx, absDz, edgeX, edgeZ, distSq, p);
        };
    }

    private BlockState applyOrganicTransitionBlend(BlockState state, PalimpsestNoise.SectorType secondary, int wx, int y, int wz, Palette p) {
        long h = PalimpsestNoise.hash3(wx, y, wz, SEED + 888L) & 15L;
        if (h > 3) return state;
        return switch (secondary) {
            case CLASSICAL_RUINS -> (state == p.concrete || state == p.aged) ? (h == 0 ? p.mossRoot : p.marble) : state;
            case GOTHIC_VICTORIAN -> (state == p.concrete) ? (h == 0 ? p.gearwork : p.sootBrick) : state;
            case AQUATIC_AQUEDUCTS -> (state == p.concrete || state == p.aged) ? (h == 0 ? p.metalCoral : p.corroded) : state;
            case HOLOGRAPHIC_SECTOR -> (h == 0) ? p.holoSolidFloor : (h == 1 ? p.holoGridWall : state);
            case CORRUPTED_INFECTION -> (h == 0) ? p.infectedOrGlitch(wx, y, wz) : p.infConcrete;
            default -> state;
        };
    }

    // =========================================================================
    // SPAWN HOLOGRAPHIC SAFE ZONE DOME (Radius 22 Translucent Protective Shield!)
    // =========================================================================
    private BlockState buildSpawnSanctuary(int wx, int y, int wz, int ax, int az, int cheb, Palette p) {
        int dy = y - 64;
        int sphereSq = wx * wx + wz * wz + dy * dy;

        // Translucent Cyan-Gold Holographic Protection Dome shell enclosing Spawn!
        if (dy >= 0 && sphereSq >= 441 && sphereSq <= 496) {
            // 4 Illuminated open entry archways (N/S/E/W) connecting smoothly onto the 4 viaduct highways!
            boolean inGate = ((ax <= 3 && az >= 18) || (az <= 3 && ax >= 18)) && dy <= 5;
            if (inGate) {
                if (dy == 5 || ax == 3 || az == 3) return p.holoBeaconNode;
                return p.air;
            }
            if (dy == 0) return p.holoEmitter;
            if (dy == 1 && (ax % 4 == 0 || az % 4 == 0)) return p.holoWarnStrip;
            if (dy == 21 && ax <= 2 && az <= 2) return p.holoBeaconNode;
            return p.holoSafeBarrier;
        }

        // Main Sanctuary Floor Deck & Utility Equipment (inside radius 21)
        if (cheb <= 20 && wx * wx + wz * wz <= 440) {
            if (y == 63) {
                if (wx * wx + wz * wz >= 380) return p.holoSolidFloor;
                if (ax == 6 || az == 6 || ax == 14 || az == 14) return p.boltedSteel;
                if (ax <= 1 && az <= 1) return p.gearwork;
                return p.concrete;
            }
            if (y == 62) return p.concrete;
            if (y == 61 && cheb <= 16) return p.steel;
            if (y >= 58 && y <= 60 && cheb <= 6) return (ax == 0 || az == 0) ? p.machinery : p.concrete;
            if (y == 64) {
                if ((wx == -8 && wz == -8) || (wx == -8 && wz == 8)) return p.crate;
                if (wx == -10 && wz == 0) return p.terminal;
                if (wx == 9 && wz == 0) return p.beacon;
                if (wx == -5 && wz == -10) return p.bench;
                if (wx == -3 && wz == -10) return p.fabricator;   // v1.2.0 Native 3x3 Industrial Crafting Workbench at Spawn!
                if (wx == 5 && wz == -10) return p.anchor;
                if (wx == 0 && wz == -8) return p.holoAltar;      // v1.1.0 Holographic NPC Shrine Altar at Spawn!
                if (wx == -6 && wz == -6) return p.loreTerminal;  // v1.1.0 Urban Netsphere Lore Data Terminal!
                if (wx == 8 && wz == 8) return p.tohaFurnace;     // BLAME! Toha Heavy Industries Gravity Furnace!
                if (wx == 8 && wz == -8) return p.builderBeacon;  // BLAME! Builder Schematic Beacon!
                if (ax == 12 && az == 12) return p.floodlight;
                if ((wx == 11 && wz == 6) || (wx == 11 && wz == -6)) return p.animatedGear;
                if (ax == 15 && az == 4) return p.maintConsole;
            }
            if (wx == -12 && Math.abs(wz) <= 4 && y >= 65 && y <= 68) {
                if (y == 65 || y == 68 || Math.abs(wz) == 4) return p.steel;
                return p.holoE;
            }
            if (wz == -13 && Math.abs(wx) <= 2 && y >= 64 && y <= 67) {
                if (y == 67 || Math.abs(wx) == 2) return p.steel;
                return p.blastDoorN;
            }
            return p.air;
        }

        // 4 Connected Viaduct Approaches reaching directly into the Universal Cell-Edge Highway!
        boolean onX = az <= 3;
        boolean onZ = ax <= 3;
        if (onX || onZ) {
            int side = onX ? az : ax;
            // Guaranteed Act I Environmental Storytelling Micro-Scene just outside the East Safe Gate!
            if (y == 64 && wx == 24 && wz == 2) {
                return p.fallenTraveler.setValue(Architectural3DBlocks.EnvironmentalRelicBlock.FACING, Direction.NORTH);
            }
            if (y == 64 && wx == -24 && wz == -2) {
                return p.dormantBuilder.setValue(Architectural3DBlocks.EnvironmentalRelicBlock.FACING, Direction.SOUTH);
            }
            if (y == 64 && side == 3) return p.hazardSteel;
            if (y == 63) return side == 2 ? p.steel : p.concrete;
            if (y == 62) return p.concrete;
            if (y == 60 || y == 59) {
                if (side == 1 || side == 2) return onX ? p.pipeX : p.pipeZ;
                if (side == 0 && y == 60) return onX ? p.cableX : p.cableZ;
            }
        }
        return p.air;
    }

    // =========================================================================
    // COLOSSAL MULTI-LEVEL BOSS COLOSSEUM (v1.1.0 — 3 Tiers, Walkable Ramps, Cover Pillars & Halo Ring!)
    // =========================================================================
    private BlockState buildBossArena(int dx, int relY, int dz, int distSq, PalimpsestNoise.SectorType sector, Palette p) {
        BlockState primaryMat = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.marble;
            case GOTHIC_VICTORIAN -> p.sootBrick;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> p.corroded;
            case ABYSSAL_VOID, BLACK_HORIZON, OBSIDIAN_EXPANSE -> p.abyssalAlloy;
            case HOLOGRAPHIC_SECTOR -> p.holoSolidFloor;
            case CORRUPTED_INFECTION -> p.infConcrete;
            case CYBER_MEGACITY, MEGADECK_EXPANSE -> p.galvanized;
            default -> p.concrete;
        };
        BlockState accentMat = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.gildedFrieze;
            case GOTHIC_VICTORIAN -> p.gearwork;
            case ABYSSAL_VOID, BLACK_HORIZON, OBSIDIAN_EXPANSE -> p.anomalyPad;
            case HOLOGRAPHIC_SECTOR -> p.holoWarnStrip;
            case CORRUPTED_INFECTION -> p.glitchMatrix;
            case CYBER_MEGACITY -> p.amberLight;
            default -> p.boltedSteel;
        };
        BlockState lamp = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.brazier;
            case GOTHIC_VICTORIAN -> p.vicLamp;
            case HOLOGRAPHIC_SECTOR, CYBER_MEGACITY -> p.holoBeaconNode;
            case CORRUPTED_INFECTION -> p.infCyst;
            default -> p.floodlight;
        };

        int absDx = Math.abs(dx), absDz = Math.abs(dz);
        if (distSq <= 1444) { // R = 38m Colossal Colosseum!
            // Structural foundation & tiered base bowl
            if (relY == -1) {
                if (distSq >= 1225 || absDx <= 1 || absDz <= 1 || (distSq >= 225 && distSq <= 270)) return accentMat;
                return primaryMat;
            }
            if (relY == -2) return p.mega;
            if (relY >= -6 && relY < -2 && distSq <= (1444 - (-2 - relY) * 220)) return primaryMat;

            // Ground Floor Altar, Supplies, Forge & Lore Terminal
            if (relY == 0) {
                if (dx == 0 && dz == 0) return p.bossAltar;
                if (dx == 0 && dz == 20) return p.beacon;
                if (dx == 0 && dz == -18) return p.loreTerminal;
                if (dx == 16 && dz == 0) return p.tohaFurnace;
                if ((absDx == 12 && absDz == 12)) return p.crate;
                if (sector == PalimpsestNoise.SectorType.GOTHIC_VICTORIAN && absDx == 22 && dz == 0) return p.animatedGear;
                if (sector == PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS && absDx == 22 && dz == 0) return p.animatedValve;
            }

            // 8 Tactical Mid-Arena Cover Pillars (R = 16m, 11m tall with dramatic vertical light slits!)
            boolean onCoverPillar = ((absDx >= 15 && absDx <= 17 && absDz <= 1)
                    || (absDz >= 15 && absDz <= 17 && absDx <= 1)
                    || (absDx >= 11 && absDx <= 13 && absDz >= 11 && absDz <= 13));
            if (onCoverPillar && relY >= 0 && relY <= 10) {
                if (relY == 5 && (absDx == 16 || absDz == 16 || (absDx == 12 && absDz == 12))) return lamp;
                return (relY == 0 || relY == 10) ? accentMat : p.bulkheadPanel;
            }

            // 4 Sweeping Walkable StairBlock Ramps (N/S/E/W) climbing smoothly from Tier 0 (Y=0) -> Tier 1 Balcony (Y=+10)!
            if (absDx <= 2 && dz >= 18 && dz <= 27) {
                int step = dz - 18; // climbs outward South
                if (relY == step) return p.stairFor(sector, Direction.SOUTH);
                if (relY < step && relY >= 0) return primaryMat;
            }
            if (absDx <= 2 && dz <= -18 && dz >= -27) {
                int step = (-dz) - 18; // climbs outward North
                if (relY == step) return p.stairFor(sector, Direction.NORTH);
                if (relY < step && relY >= 0) return primaryMat;
            }
            if (absDz <= 2 && dx >= 18 && dx <= 27) {
                int step = dx - 18; // climbs outward East
                if (relY == step) return p.stairFor(sector, Direction.EAST);
                if (relY < step && relY >= 0) return primaryMat;
            }
            if (absDz <= 2 && dx <= -18 && dx >= -27) {
                int step = (-dx) - 18; // climbs outward West
                if (relY == step) return p.stairFor(sector, Direction.WEST);
                if (relY < step && relY >= 0) return primaryMat;
            }

            // Tier 1 Elevated Combat Balcony Ring (relY = 10, R = 27..37m) + WallBlock Parapets!
            if (distSq >= 729 && distSq <= 1369) {
                if (relY == 9) return (distSq <= 810 || distSq >= 1296) ? accentMat : primaryMat;
                if (relY == 10 && distSq <= 784 && absDx > 3 && absDz > 3) return p.wallFor(sector);
                if (relY == 10 && absDx == 24 && absDz == 24) return p.crate;
            }

            // Tier 2 Upper Brutalist Overlook Gallery (relY = 20, R = 32..38m)
            if (distSq >= 1024 && distSq <= 1444) {
                if (relY == 19) return accentMat;
                if (relY == 20 && distSq <= 1089) return p.wallFor(sector);
                if (relY == 21 && (absDx == 34 || absDz == 34) && (absDx <= 1 || absDz <= 1)) return lamp;
            }

            // 12 Monumental Colosseum Perimeter Pillars (relY = 0..48) + Overhead Illuminated Halo Ring (relY = 46..48)!
            if (distSq >= 1156 && distSq <= 1444) {
                if (relY >= 46 && relY <= 48) {
                    return (relY == 47 && ((dx + dz) & 3) == 0) ? lamp : accentMat;
                }
                boolean pillarAngle = (absDx <= 2 || absDz <= 2 || Math.abs(absDx - absDz) <= 2);
                if (pillarAngle && relY >= 0 && relY <= 45) {
                    if (relY % 12 == 6 && (absDx == 36 || absDz == 36)) return lamp;
                    return (relY % 8 == 0) ? accentMat : primaryMat;
                }
                // Framed industrial windows between upper colosseum pillars
                if (relY >= 24 && relY <= 36 && distSq >= 1369) {
                    return p.windowFor(sector, absDx > absDz);
                }
            }
            return p.air;
        }
        // Grand cardinal viaduct approaches linking Arena directly to Sector Safe Zone Village & Arterial Network!
        if ((absDx <= 3 || absDz <= 3) && relY == -1) {
            return (absDx == 3 || absDz == 3) ? accentMat : primaryMat;
        }
        if ((absDx == 3 && absDz > 38) || (absDz == 3 && absDx > 38)) {
            if (relY == 0) return p.wallFor(sector);
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 0: BRUTALIST INDUSTRIAL (DENSIFIED MULTI-LEVEL MEGASTRUCTURE!)
    // =========================================================================
    private BlockState buildBrutalist(
            int wx, int y, int localY, int stratum, int wz, int cellX, int cellZ, int inX, int inZ,
            int dx, int dz, int absDx, int absDz, int edgeX, int edgeZ, int distSq, Palette p
    ) {
        BlockState wallMat = (stratum <= -2) ? p.aged : p.concrete;
        BlockState steelMat = (stratum <= -2) ? p.corroded : p.boltedSteel;

        // Corner Megapiers (continuous across all strata)
        if (edgeX < 7 && edgeZ < 7) {
            if (Math.floorMod(y, 64) == 24 && (edgeX == 6 || edgeZ == 6)) return p.lightSlit;
            if (Math.floorMod(y, 16) == 0) return p.machinery;
            return (edgeX == 6 || edgeZ == 6) ? p.ribbedConcrete : wallMat;
        }

        // Dense 4-tier industrial gallery decks (localY = 23, 63, 127, 191) with industrial bays & server rooms!
        int subY = Math.floorMod(localY, 64);
        int gx = Math.floorMod(wx, 48);
        int gz = Math.floorMod(wz, 48);
        int gCellX = Math.floorDiv(wx, 48);
        int gCellZ = Math.floorDiv(wz, 48);
        int bayKind = PalimpsestNoise.hashInt(gCellX, Math.floorDiv(y, 64), gCellZ, SEED + 101L, 5);

        if (bayKind <= 2) {
            // Enclosed brutalist machine room / mezzanine deck
            if (subY == 23 && gx >= 4 && gx <= 43 && gz >= 4 && gz <= 43) {
                if (gx == 4 || gx == 43 || gz == 4 || gz == 43) return p.hazardSteel;
                return ((gx + gz) % 4 == 0) ? p.catwalkMesh : p.galvanized;
            }
            // Support pillars at bay corners
            if ((gx <= 3 || gx >= 44) && (gz <= 3 || gz >= 44)) {
                if (subY == 32 && (gx == 3 || gz == 3)) return p.amberLight;
                return (subY % 8 == 0) ? p.steel : p.ribbedConcrete;
            }
            // Interior machinery / server banks / crates / download crystal (v1.1.7: rare functional equipment, mostly stark concrete!)
            int bayLootRoll = PalimpsestNoise.hashInt(gCellX, Math.floorDiv(y, 64) * 7 + 19, gCellZ, SEED + 4109L, 10);
            if (bayLootRoll == 0 && subY >= 24 && subY <= 29 && gx >= 14 && gx <= 18 && gz >= 14 && gz <= 26) {
                if (subY == 24 && gx == 16 && gz == 20) return p.crate;
                if (subY == 24 && gx == 14 && gz == 14 && bayKind == 0) return p.downloadCrystal;
                return (bayKind == 1) ? p.serverActive : p.capacitorBank;
            }
            if (bayLootRoll == 1 && subY == 24 && gx == 30 && gz == 30) return p.maintConsole;
            if (subY == 24 && gx == 22 && gz == 36 && bayLootRoll <= 2) return p.steamVent;
            // Overhead trusses & cross-pipes
            if (subY == 54 && (gx == 24 || gz == 24)) return (gx == 24) ? p.pipeZ : p.pipeX;
            if (subY == 56 && (gx == 12 || gz == 12)) return p.steel;
        } else if (bayKind == 3) {
            // Diagonal structural cross-beams & hanging gantries
            int diag = Math.abs((gx - 24) - (gz - 24));
            if (diag <= 3 && subY >= 18 && subY <= 24) return (subY == 24) ? p.catwalkMesh : steelMat;
            if (gx >= 20 && gx <= 28 && gz >= 20 && gz <= 28 && subY == 23) return p.boltedSteel;
            if (gx == 24 && gz == 24 && subY == 24) return p.animatedGear;
        }

        // Central Reactor Shaft Landmark inside every 256x256 cell
        if (distSq <= 484 && distSq >= 256) {
            if ((absDx <= 4 || absDz <= 4) && Math.floorMod(y, 48) < 16) return p.air;
            if (Math.floorMod(y, 24) == 0) return p.machinery;
            return wallMat;
        }
        if (distSq <= 25 && Math.floorMod(y, 32) == 0) return p.reactor;
        if (subY >= 21 && subY <= 24 && distSq <= 1444 && distSq >= 484) {
            if (subY == 24) {
                if (absDx == 28 && dz == 0) return p.steamVent;
                if (dx == 0 && absDz == 28) return p.animatedGear;
                if (dx == 26 && dz == 6) return p.terminal;
                if (dx == -26 && Math.abs(dz) <= 2) return p.holoN;
                return p.air;
            }
            return (subY == 23 && distSq >= 1296) ? steelMat : wallMat;
        }

        // Cross-sky catwalk bridges on every 64m floor
        if (subY == 23 && (Math.floorMod(inX, 48) <= 3 || Math.floorMod(inZ, 48) <= 3)) {
            return p.catwalkMesh;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 1: AQUATIC AQUEDUCTS (DENSIFIED MULTI-TIER CANALS & PUMP ROOMS!)
    // =========================================================================
    private BlockState buildAquatic(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, int edgeX, int edgeZ, Palette p
    ) {
        BlockState fluid = (stratum <= -3) ? p.coolantOil : ((stratum & 1) == 0 ? p.water : p.condensedWater);
        int subY = Math.floorMod(localY, 128);

        // Two stacked flooded aqueduct basins per 256m stratum (subY 0..42)!
        if (subY >= 2 && subY <= 40) {
            if (absDx >= 88 && absDx <= 108) {
                if (subY == 36 && absDx == 88 && Math.floorMod(inZ, 24) == 0) return p.floodlight;
                return (Math.floorMod(y, 16) == 0) ? p.corroded : p.aged;
            }
            if (absDx < 88) {
                if (subY <= 6) return (absDz < 18 && absDx < 18) ? fluid : p.corroded;
                if (subY >= 7 && subY <= 14 && ((wx * 11 + wz * 17) & 31) == 0) return (subY <= 10) ? p.metalCoral : p.algae;
                if (subY <= 28) return fluid;
            }
        }
        // Upper dry pump galleries & bolted pipe catwalks (subY 46..126)
        int gx = Math.floorMod(wx, 40), gz = Math.floorMod(wz, 40);
        if (subY == 63 && (gx <= 18 || gz <= 18)) {
            if (gx == 18 || gz == 18) return p.hazardSteel;
            return ((gx + gz) % 3 == 0) ? p.grate : p.corroded;
        }
        if (subY == 64 && gx == 9 && gz == 9) {
            int aqRoll = PalimpsestNoise.hashInt(Math.floorDiv(wx, 40), stratum, Math.floorDiv(wz, 40), SEED + 2211L, 12);
            return (aqRoll == 0) ? p.crate : (aqRoll <= 3 ? p.animatedValve : p.air);
        }
        if (gx <= 3 && gz <= 3) return (subY % 12 == 0) ? p.copperBundle : p.pipeY;

        // Diagonal aqueduct mega-pipes
        int diag1 = Math.floorMod(inX + y, 128) - 64;
        int d1Sq = diag1 * diag1 + (Math.floorMod(inZ, 96) - 48) * (Math.floorMod(inZ, 96) - 48);
        if (d1Sq <= 36) {
            if (d1Sq <= 16) return (Math.floorMod(y, 4) == 0) ? fluid : p.air;
            return (Math.floorMod(y, 12) == 0) ? p.copperBundle : p.pipeX;
        }

        // Giant Rotating Hydraulic Valve Wheels
        int vDy = subY - 84, vDz = inZ - 128;
        int wR2 = vDy * vDy + vDz * vDz;
        if (absDx >= 84 && absDx <= 90 && wR2 <= 441) {
            if (wR2 <= 25) return p.animatedValve;
            if (wR2 >= 324) return p.gearwork;
            if (Math.abs(vDy) <= 2 || Math.abs(vDz) <= 2) return p.steel;
        }
        if (edgeX < 6 && edgeZ < 6) return p.pipeY;
        return p.air;
    }

    // =========================================================================
    // SECTOR 2: VERTICAL ELEVATORS (DENSE SHAFT LANDINGS, COUNTERWEIGHTS & CARS!)
    // =========================================================================
    private BlockState buildVerticalElevators(
            int wx, int y, int localY, int stratum, int wz, int cellX, int cellZ, int inX, int inZ,
            int dx, int dz, int absDx, int absDz, int cheb, Palette p
    ) {
        if (cheb >= 112) {
            if (cheb == 112 && Math.floorMod(y, 48) == 0 && (Math.floorMod(inX, 24) == 0 || Math.floorMod(inZ, 24) == 0)) return p.lightSlit;
            return (Math.floorMod(y, 12) < 3) ? p.boltedSteel : p.aged;
        }
        // Express Functional Elevator Core at cell center
        if (absDx <= 2 && absDz <= 2) {
            int floorMod = Math.floorMod(localY, 64);
            if (absDx == 2 && absDz == 2) return p.steel;
            if (floorMod == 0 && absDx <= 1 && absDz <= 1) return p.elevatorPlatform;
            if (floorMod == 1 && dx == 2 && dz == 0) return p.elevatorButtonN;
            if (floorMod == 3 && absDx == 2 && dz == 0) return p.cyanStrip;
            return p.air;
        }
        // Dense vertical steel hoist cables & counterweight rails
        int cx = Math.floorMod(wx, 48) - 24;
        int cz = Math.floorMod(wz, 48) - 24;
        if (Math.abs(cx) <= 2 && Math.abs(cz) <= 2) {
            return (Math.abs(cx) == 2 && Math.abs(cz) == 2) ? p.steel : p.cableY;
        }
        // Suspended elevator cabins & multi-level maintenance balconies every 48m vertically!
        int slot = Math.floorDiv(y, 48);
        int carY = Math.floorMod(y, 48);
        int gx = Math.floorDiv(wx, 64), gz = Math.floorDiv(wz, 64);
        int lcx = Math.floorMod(wx, 64) - 32, lcz = Math.floorMod(wz, 64) - 32;
        int cCheb = Math.max(Math.abs(lcx), Math.abs(lcz));
        if (cCheb <= 12 && carY >= 12 && carY <= 26 && PalimpsestNoise.hashInt(gx, slot, gz, SEED + 17L, 3) == 0) {
            int ey = carY - 14;
            if (ey == 0) return (cCheb >= 11) ? p.hazardSteel : p.galvanized;
            if (ey == -1 || ey == -2) return p.corroded;
            if (ey == 1) {
                if (cCheb == 12 && Math.abs(lcx) > 3 && Math.abs(lcz) > 3) return p.steel;
                if (lcx == 0 && lcz == 0) return p.animatedGear;
                if (lcx == 8 && lcz == 8 && PalimpsestNoise.hashInt(gx, slot, gz, SEED + 119L, 8) == 0) return p.crate;
                return p.air;
            }
            if (Math.abs(lcx) == 12 && Math.abs(lcz) == 12 && ey > 1 && ey < 11) return p.steel;
            if (ey == 11) return (cCheb <= 5) ? p.machinery : p.catwalkMesh;
        }
        // Perimeter observation rings every 64m
        if (Math.floorMod(localY, 64) == 23 && (cheb >= 92 || absDx <= 4 || absDz <= 4)) {
            return (cheb == 92) ? p.hazardSteel : p.catwalkMesh;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 3: LABYRINTH STAIRS (DENSE PIRANESI/ESCHER INTERLOCKING STAIRS!)
    // =========================================================================
    private BlockState buildLabyrinthStairs(
            int wx, int y, int localY, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Tighter 32m Piranesi stair grid across X and Z + floating landings & arches!
        int bandZ = Math.floorMod(inZ, 32);
        if (bandZ >= 12 && bandZ <= 18) {
            int stairY = Math.floorMod(inX + Math.floorDiv(inZ, 32) * 37, 96);
            int yMod = Math.floorMod(y, 96);
            if (yMod == stairY || yMod == stairY - 1) return (bandZ == 12 || bandZ == 18) ? p.boltedSteel : p.aged;
            if (yMod == stairY + 1 && bandZ == 14 && Math.floorMod(inX, 19) == 0) return p.fungus;
            if (yMod == stairY + 1 && bandZ == 16 && Math.floorMod(inX, 43) == 0) return p.anomalyPad;
        }
        int bandX = Math.floorMod(inX, 32);
        if (bandX >= 12 && bandX <= 18) {
            int stairY = Math.floorMod(95 - inZ + Math.floorDiv(inX, 32) * 41, 96);
            int yMod = Math.floorMod(y, 96);
            if (yMod == stairY || yMod == stairY - 1) return (bandX == 12 || bandX == 18) ? p.steel : p.concrete;
            if (yMod == stairY + 1 && bandX == 15 && Math.floorMod(inZ, 23) == 0) return p.giantFungus;
        }
        // Monumental Escher square pillars & cross-landings every 32x32x48
        if (bandX < 5 && bandZ < 5) {
            if (Math.floorMod(y, 48) == 24) return p.lightSlit;
            return (Math.floorMod(y, 8) == 0) ? p.ribbedConcrete : p.aged;
        }
        if (Math.floorMod(y, 48) == 0 && bandX <= 10 && bandZ <= 10) {
            return (bandX == 10 || bandZ == 10) ? p.steel : p.concrete;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 4: GOTHIC VICTORIAN (DENSE MULTI-FLOOR STEAM CATHEDRALS & BOILERS!)
    // =========================================================================
    private BlockState buildGothicVictorian(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Two stacked grand Victorian cathedral levels per 256m stratum (subY = 0..127)!
        int subY = Math.floorMod(localY, 128);
        if (subY >= 20 && subY <= 23) {
            // Nave floor + side aisle decks (almost full coverage, small dramatic lightwells only)
            if (absDx > 52 && absDx < 66 && Math.floorMod(inZ, 32) > 10 && Math.floorMod(inZ, 32) < 22) return p.air;
            return (subY == 23 && (absDx <= 4 || absDz <= 4)) ? p.gearwork : p.sootBrick;
        }
        if (subY == 63 && absDx >= 40 && absDx <= 116) {
            // Upper Victorian mezzanine balconies with ironwork railings!
            return (absDx == 40) ? p.vicIron : p.aged;
        }
        if (subY == 24 && absDx == 24 && Math.floorMod(inZ, 32) == 0) return p.steamVent;
        if (subY == 24 && absDx == 16 && Math.floorMod(inZ, 48) == 0) return p.vicLamp;
        if (subY == 24 && absDx == 46 && Math.floorMod(inZ, 48) == 24) return p.copperBoiler;

        int bayZ = Math.floorMod(inZ, 32) - 16;
        // Ribbed Gothic Arches rising across the entire width!
        if (Math.abs(bayZ) <= 2 && subY >= 24 && subY <= 122) {
            int innerHalf = (subY <= 78) ? 72 : Math.max(0, (int) (72.0 * (1.0 - Math.pow((subY - 78.0) / 46.0, 1.35))));
            if (absDx >= innerHalf && absDx <= innerHalf + 7) {
                return (absDx == innerHalf) ? p.gearwork : p.sootBrick;
            }
        }
        // Nave colonnade pillars + rotating clockwork gears
        if (absDx >= 36 && absDx <= 42 && Math.abs(bayZ) <= 3) {
            if (subY == 36 && absDx == 36 && bayZ == 0) return p.animatedGear;
            return (Math.floorMod(y, 16) == 0) ? p.gearwork : p.aged;
        }
        // Outer stained rose-window walls + boiler vaults beyond absDx = 96
        if (absDx >= 96 && absDx <= 104 && subY >= 24 && subY <= 124) {
            int rDy = subY - 74, rDz = Math.floorMod(inZ, 64) - 32;
            int r2 = rDy * rDy + rDz * rDz;
            if (r2 <= 400) {
                if (absDx == 97 || absDx == 98) return p.roseWindow;
                if (absDx == 102 && r2 <= 225 && Math.floorMod(rDy, 12) == 0 && Math.floorMod(rDz, 12) == 0) return p.vicLamp;
                return p.air;
            }
            if (Math.abs(bayZ) <= 2 && subY >= 28 && subY <= 44 && absDx <= 99) {
                return (absDx == 98 && bayZ == 0 && subY >= 30 && subY <= 40) ? p.statue : p.air;
            }
            return p.sootBrick;
        }
        if (absDx > 104 && (subY == 23 || subY == 63 || subY == 95)) {
            return (Math.floorMod(inZ, 16) <= 2) ? p.copperBoiler : p.aged;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 5: CLASSICAL RUINS (DENSE STACKED TEMPLE COURTYARDS & AQUEDUCT ARCHES!)
    // =========================================================================
    private BlockState buildClassicalRuins(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        BlockState stoneMat = (stratum <= -2) ? p.aged : p.marble;
        int subY = Math.floorMod(localY, 128);

        // Full-width multi-tier temple terraces (NO outer void skip!)
        if (subY >= 20 && subY <= 23) {
            if (subY == 23) {
                if (Math.floorMod(inX, 16) == 0 || Math.floorMod(inZ, 16) == 0) return p.gildedFrieze;
                if (((wx * 13 + wz * 19) & 31) == 0) return p.ancientMosaic;
                if (((wx * 7 + wz * 11) & 63) == 0) return p.mossRoot;
                return stoneMat;
            }
            return p.concrete;
        }
        // Upper marble portico walkways & roofs (subY = 80..86)
        if (subY >= 80 && subY <= 84 && (Math.floorMod(inX, 48) <= 14 || Math.floorMod(inZ, 48) <= 14)) {
            return (subY == 84) ? p.gildedFrieze : stoneMat;
        }
        // Dense fluted Roman/Elven colonnades every 24m across the entire cell!
        int cx = Math.floorMod(inX, 24) - 12;
        int cz = Math.floorMod(inZ, 24) - 12;
        if (subY >= 24 && subY <= 80 && cx * cx + cz * cz <= 6) {
            int breakH = (PalimpsestNoise.hashInt(Math.floorDiv(inX, 24), Math.floorDiv(y, 128), Math.floorDiv(inZ, 24), SEED, 6) == 0) ? 56 : 80;
            if (subY < breakH) return (subY == 24) ? p.mossRoot : p.flutedMarble;
            if (subY == breakH) return p.sprout;
        }
        // Temple braziers, statues, crates & petrified olive groves
        if (subY == 24 && Math.floorMod(inX, 32) == 16 && Math.floorMod(inZ, 32) == 16) return p.brazier;
        if (subY >= 24 && subY <= 30 && Math.floorMod(inX, 48) == 24 && Math.floorMod(inZ, 48) == 24) return p.statue;

        int tx = Math.floorMod(wx, 48) - 24, tz = Math.floorMod(wz, 48) - 24;
        int tr2 = tx * tx + tz * tz;
        if (subY >= 24 && subY <= 52 && Math.floorMod(Math.floorDiv(wx, 48) + Math.floorDiv(wz, 48), 2) == 0) {
            if (subY <= 40 && tr2 <= 3) return p.petrified;
            if (subY >= 38 && subY <= 50) {
                int span = (subY - 36);
                if ((Math.abs(tx) == span && Math.abs(tz) <= 1) || (Math.abs(tz) == span && Math.abs(tx) <= 1)) return p.petrified;
            }
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 6: ABYSSAL VOID (DENSIFIED FLOATING OBSIDIAN CITADELS & BRIDGES!)
    // =========================================================================
    private BlockState buildAbyssalVoid(
            int wx, int y, int localY, int stratum, int wz, int cellX, int cellZ,
            int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Dense grid of floating dark-matter monolith islands every 48x48x48 linked by starlight bridges!
        int gx = Math.floorDiv(wx, 48), gz = Math.floorDiv(wz, 48), gy = Math.floorDiv(y, 48);
        int lx = Math.floorMod(wx, 48) - 24, lz = Math.floorMod(wz, 48) - 24, ly = Math.floorMod(y, 48);

        int rad = 10 + PalimpsestNoise.hashInt(gx, gy, gz, SEED + 301L, 7);
        if (Math.abs(lx) <= rad && Math.abs(lz) <= rad && ly >= 14 && ly <= 26) {
            if (ly == 26) {
                if (Math.abs(lx) <= 2 && Math.abs(lz) <= 2) return p.anomalyPad;
                if (Math.abs(lx) == rad && Math.abs(lz) == rad) return p.abyssalStar;
                return p.abyssalAlloy;
            }
            if (ly >= 20 || (Math.abs(lx) <= rad - (20 - ly) && Math.abs(lz) <= rad - (20 - ly))) {
                return (ly == 25) ? p.aged : p.mega;
            }
        }
        // Narrow suspended abyssal catwalks linking islands together!
        if (ly == 26 && (Math.abs(lx) <= 1 || Math.abs(lz) <= 1)) {
            return (Math.abs(lx) == 1 && Math.abs(lz) == 1) ? p.goldLight : p.catwalkMesh;
        }
        if (Math.abs(lx) == 22 && Math.abs(lz) == 22) return p.cableY;
        return p.air;
    }

    // =========================================================================
    // SECTOR 7: MEGADECK EXPANSE (DENSIFIED TOHA HEAVY DECKS & PYLONS!)
    // =========================================================================
    private BlockState buildMegadeckExpanse(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Two monumental megadecks per 256m stratum (subY = 0..127) with dense pylons, substations & sky-gantries!
        int subY = Math.floorMod(localY, 128);
        if (subY >= 20 && subY <= 23) {
            if (subY == 23) {
                if (Math.floorMod(inX, 24) == 0 || Math.floorMod(inZ, 24) == 0) {
                    return (Math.floorMod(inX + inZ, 12) == 0) ? p.megadeckCap : p.boltedSteel;
                }
                return p.megadeckPanel;
            }
            return (subY == 20) ? p.steel : p.aged;
        }
        // Under-deck maintenance corridors (subY = 8..19)
        if (subY >= 8 && subY <= 19) {
            if (subY == 8) return p.aged;
            if (Math.floorMod(inX, 32) <= 2 && Math.floorMod(inZ, 32) <= 2) return p.steel;
            if (subY == 18 && Math.floorMod(inZ, 24) == 0) return p.pipeX;
        }
        // Rare Substations, transformer banks & Toha Gravity Furnaces scattered across the vast open deck (1 in 14 tiles!)
        int gx = Math.floorMod(wx, 64), gz = Math.floorMod(wz, 64);
        int subStationRoll = PalimpsestNoise.hashInt(Math.floorDiv(wx, 64), stratum * 5 + 3, Math.floorDiv(wz, 64), SEED + 5153L, 14);
        if (subStationRoll == 0 && subY >= 24 && subY <= 36 && gx >= 22 && gx <= 34 && gz >= 22 && gz <= 34) {
            if (gx == 22 || gx == 34 || gz == 22 || gz == 34) {
                if (subY <= 27 && (gx == 28 || gz == 28)) return p.air;
                return (subY == 36) ? p.hazardSteel : p.boltedSteel;
            }
            if (subY == 36) return p.galvanized;
            if (subY == 24 && gx == 28 && gz == 28) return p.tohaFurnace;
            if (subY == 24 && gx == 25 && gz == 25) return p.capacitorBank;
            return p.air;
        }
        // Overhead power-grid ceiling slab (subY = 114..120)
        if (subY >= 114 && subY <= 120) {
            if (subY == 114 && Math.floorMod(inX, 32) == 0 && Math.floorMod(inZ, 32) == 0) return p.floodlight;
            return (subY == 114 || subY == 120) ? p.steel : p.aged;
        }
        // Slanted Trapezoid Pylons every 128m!
        if (subY >= 24 && subY <= 113) {
            int slant = (subY - 24) / 2;
            int px = Math.abs((Math.floorMod(inX, 128) - 56) - slant / 2);
            int pz = Math.abs(Math.floorMod(inZ, 128) - 64);
            if (px <= 11 && pz <= 18) {
                return (px == 11 || pz == 18) && (subY % 16 == 0) ? p.cyanStrip : p.concrete;
            }
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 8: MONOLITH FIELD (DENSE TILTED CUBOIDS, BRIDGES & CONDUITS!)
    // =========================================================================
    private BlockState buildMonolithField(int wx, int y, int localY, int stratum, int wz, int inX, int inZ, Palette p) {
        int gx = Math.floorDiv(wx, 32), gz = Math.floorDiv(wz, 32);
        int lx = Math.floorMod(wx, 32) - 16, lz = Math.floorMod(wz, 32) - 16;
        int tier = Math.floorDiv(localY, 128);
        int subY = Math.floorMod(localY, 128);

        int halfW = 10 + PalimpsestNoise.hashInt(gx, stratum * 7 + tier * 3, gz, SEED + 401L, 5);
        int halfD = 10 + PalimpsestNoise.hashInt(gx, stratum * 11 + tier * 5, gz, SEED + 409L, 5);
        int baseH = 38 + PalimpsestNoise.hashInt(gx, stratum * 13 + tier * 9, gz, SEED + 419L, 58);
        int tiltX = PalimpsestNoise.hashInt(gx, stratum * 19 + tier, gz, SEED + 431L, 5) - 2;
        int tiltZ = PalimpsestNoise.hashInt(gx, stratum * 23 + tier, gz, SEED + 433L, 5) - 2;

        int topY = baseH + (lx * tiltX + lz * tiltZ) / 4;
        int botY = Math.max(4, baseH - 54);

        if (Math.abs(lx) <= halfW && Math.abs(lz) <= halfD && subY >= botY && subY <= topY) {
            boolean edge = (Math.abs(lx) == halfW || Math.abs(lz) == halfD);
            if (subY == topY) {
                if (edge && Math.floorMod(wx + wz, 14) == 0) return p.floodlight;
                return edge ? p.monolithSeam : p.monolithCore;
            }
            if (edge && Math.floorMod(y, 14) == 0) return p.monolithSeam;
            if (edge && Math.floorMod(wx * 3 + wz * 5 + y, 27) == 0) return p.metalVine;
            return (Math.floorMod(gx + gz, 3) == 0) ? p.aged : p.monolithCore;
        }
        // Crevice bridges & hanging cables connecting adjacent monolith tops!
        if (Math.abs(lz) <= 1 && (subY == 23 || subY == 63)) return p.catwalkMesh;
        if (Math.abs(lx) <= 1 && (subY == 23 || subY == 63)) return p.catwalkMesh;
        int sag = (lx * lx + lz * lz) / 56;
        if ((Math.abs(lz) == 4 && subY == 52 - sag) || (Math.abs(lx) == 4 && subY == 88 - sag)) {
            return (Math.abs(lz) == 4) ? p.cableX : p.cableZ;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 9: CONDUIT JUNGLE (ULTRA-DENSE MEGA-PIPE TANGLE & CATWALKS!)
    // =========================================================================
    private BlockState buildConduitJungle(int wx, int y, int localY, int stratum, int wz, int inX, int inZ, Palette p) {
        int subY = Math.floorMod(localY, 128);
        // 4 interlocking sinusoidal horizontal/vertical pipe networks per 128m!
        int waveZ1 = 32 + (int) Math.round(Math.sin((wx + stratum * 40) * 0.036) * 24.0);
        int waveY1 = 36 + (int) Math.round(Math.cos((wx - stratum * 25) * 0.028) * 18.0);
        int r1Sq = (Math.floorMod(inZ, 96) - waveZ1) * (Math.floorMod(inZ, 96) - waveZ1) + (subY - waveY1) * (subY - waveY1);
        if (r1Sq <= 49) {
            if (r1Sq <= 16) return p.air;
            return (Math.floorMod(wx, 10) == 0) ? p.copperBundle : p.pipeX;
        }
        if (Math.abs(Math.floorMod(inZ, 96) - waveZ1) <= 2 && subY == waveY1 + 8) return p.catwalkMesh;

        int waveX2 = 48 + (int) Math.round(Math.sin((wz + stratum * 53) * 0.034) * 26.0);
        int waveY2 = 86 + (int) Math.round(Math.cos((wz + stratum * 19) * 0.026) * 20.0);
        int r2Sq = (Math.floorMod(inX, 96) - waveX2) * (Math.floorMod(inX, 96) - waveX2) + (subY - waveY2) * (subY - waveY2);
        if (r2Sq <= 56) {
            if (r2Sq <= 20) return p.air;
            if (Math.floorMod(wz, 14) == 0) return (subY == waveY2) ? p.animatedValve : p.corroded;
            return p.pipeZ;
        }
        if (Math.abs(Math.floorMod(inX, 96) - waveX2) <= 2 && subY == waveY2 + 8) return p.catwalkMesh;

        // Dense vertical hydraulic risers every 40x40 with cage-ladders!
        int rx = Math.floorMod(wx, 40) - 20, rz = Math.floorMod(wz, 40) - 20;
        int vSq = rx * rx + rz * rz;
        if (vSq <= 25) {
            if (vSq <= 9) return p.air;
            return (Math.floorMod(y, 10) == 0) ? p.corroded : p.pipeY;
        }
        if (rx == 0 && rz == 6) return p.ladderS;
        if (Math.abs(rx) == 7 && rz == 0 && Math.floorMod(y, 24) == 0) return p.floodlight;
        return p.air;
    }

    // =========================================================================
    // SECTOR 10: TECTONIC FISSURE (CRAGGY CLIFFS, STEEL TOWERS & STACKED BRIDGES!)
    // =========================================================================
    private BlockState buildTectonicFissure(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int absDx, Palette p
    ) {
        int crag = (int) Math.round(Math.sin(wz * 0.055 + y * 0.03) * 10.0 + Math.cos(wz * 0.14 - y * 0.07) * 5.0);
        int cliffEdge = 48 + crag;

        // Dense stacked steel sky-bridges every 32m vertically!
        int bridgeTier = Math.floorMod(localY, 32);
        if (bridgeTier >= 18 && bridgeTier <= 23 && Math.abs(Math.floorMod(inZ, 36) - 18) <= 4) {
            int bz = Math.abs(Math.floorMod(inZ, 36) - 18);
            if (bridgeTier == 20) return (bz == 4) ? p.boltedSteel : p.galvanized;
            if (bridgeTier == 19) return p.steel;
            if (bridgeTier == 18 && bz <= 2) return p.pipeX;
            if (bridgeTier >= 21 && bridgeTier <= 23) {
                if (bz == 4 && bridgeTier == 21) return (Math.floorMod(wx, 12) == 0) ? p.floodlight : p.steel;
                return p.air;
            }
        }
        if (absDx >= cliffEdge) {
            long h = PalimpsestNoise.hash3(wx >> 1, y >> 1, wz >> 1, SEED + 701L) & 15L;
            if (h == 0) return p.fissureOre;
            if (absDx <= cliffEdge + 2 && h <= 3) return p.cobbleSlate;
            return (h < 7) ? p.basaltSteel : (h < 12 ? p.deepslate : p.stone);
        }
        // Multiple towering central steel spires rising inside the canyon!
        int spireX = Math.abs(Math.floorMod(dx + 32, 40) - 20);
        int spireZ = Math.abs(Math.floorMod(inZ, 44) - 22);
        if (spireX <= 11 && spireZ <= 10) {
            if (spireX <= 7 && spireZ <= 6 && bridgeTier >= 21 && bridgeTier <= 25) return p.air;
            if (spireX == 11 && spireZ == 0 && Math.floorMod(y, 16) == 0) return p.lightSlit;
            return (Math.floorMod(y, 12) == 0 || spireX >= 10) ? p.boltedSteel : p.concrete;
        }
        return p.air;
    }

    // =========================================================================
    // SECTOR 11: SERVICE SHAFTS (ULTRA-DENSE CLAUSTROPHOBIC DUCT LATTICE!)
    // =========================================================================
    private BlockState buildServiceShafts(int wx, int y, int localY, int wz, Palette p) {
        int gx = Math.floorMod(wx, 24);
        int gz = Math.floorMod(wz, 24);
        int gy = Math.floorMod(localY, 24);

        boolean inCorrX = (gz <= 6);
        boolean inCorrZ = (gx <= 6);
        boolean inShaft = (gx <= 6 && gz <= 6);

        if (inShaft) {
            boolean useElevator = (((Math.floorDiv(wx, 24) + Math.floorDiv(wz, 24)) & 1) == 0);
            boolean shell = (gx == 0 || gx == 6 || gz == 0 || gz == 6);
            if (shell) {
                if (gy >= 1 && gy <= 4 && ((gz >= 2 && gz <= 4) || (gx >= 2 && gx <= 4))) return p.air;
                if ((gx == 3 || gz == 3) && Math.floorMod(y, 12) == 0) return p.lightSlit;
                return (Math.floorMod(y, 6) == 0) ? p.boltedSteel : p.aged;
            }
            if (useElevator) {
                if (gy == 0 && gx >= 2 && gx <= 4 && gz >= 2 && gz <= 4) return p.elevatorPlatform;
                if (gy == 1 && gx == 5 && gz == 3) return p.elevatorButtonN;
            } else {
                if (gx == 3 && gz == 1) return p.ladderS;
            }
            return p.air;
        }
        if ((inCorrX || inCorrZ) && gy <= 6) {
            int across = inCorrX ? gz : gx;
            int along = inCorrX ? wx : wz;
            if (gy == 0) {
                if (across == 0 || across == 6) return p.aged;
                return (across == 3 && Math.floorMod(along, 6) < 2) ? p.condensedWater : p.grate;
            }
            if (gy == 6) return (across == 2 || across == 4) ? (inCorrX ? p.pipeX : p.pipeZ) : p.aged;
            if (across == 0 || across == 6) {
                if (gy == 3 && Math.floorMod(along, 10) == 0) return p.lightSlit;
                return (gy == 2 && Math.floorMod(along, 8) == 0) ? p.ventGrille : p.concrete;
            }
            if (Math.floorMod(along, 24) == 12 && gy >= 1 && gy <= 4) {
                if (across == 1 || across == 5) return p.steel;
                if (across >= 2 && across <= 4) return p.blastDoorN;
            }
            return p.air;
        }
        if (gx >= 11 && gx <= 13 && gz >= 11 && gz <= 13) return p.pipeY;
        if (gy == 12 && (gx == 12 || gz == 12)) return (gx == 12) ? p.pipeZ : p.pipeX;
        return p.air;
    }

    // =========================================================================
    // NEW SECTOR 12: HOLOGRAPHIC SECTOR (WATCH YOUR STEP — REAL VS FAKE FLOORS!)
    // =========================================================================
    private BlockState buildHolographicSector(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Dense multi-tiered holographic platforms every 32m vertically!
        int subY = Math.floorMod(localY, 32);
        int tx = Math.floorMod(wx, 24);
        int tz = Math.floorMod(wz, 24);
        int cellTx = Math.floorDiv(wx, 24);
        int cellTz = Math.floorDiv(wz, 24);
        int floorIdx = Math.floorDiv(y, 32);

        // Glowing holographic structural pillars at every 24x24 grid intersection (ALWAYS SOLID!)
        if (tx <= 1 && tz <= 1) {
            if (subY == 0) return p.holoEmitter;
            if (subY == 16) return p.holoBeaconNode;
            return p.holoPillar;
        }

        // Main Holographic Deck Floor at subY == 23 (and secondary bridge at subY == 7)
        if (subY == 23 || subY == 7) {
            // Solid emitter spines along tx==0..2 or tz==0..2 so observant players can ALWAYS follow safe beams!
            if (tx <= 2 || tz <= 2) {
                return (tx == 2 || tz == 2) ? p.holoWarnStrip : p.holoSolidBridge;
            }
            // Checkerboard 4x4 holographic tiles mixing REAL solid floors & FAKE non-collidable trap floors!
            int patchX = Math.floorDiv(wx, 4);
            int patchZ = Math.floorDiv(wz, 4);
            int roll = PalimpsestNoise.hashInt(patchX, floorIdx * 17 + subY, patchZ, SEED + 7777L, 10);
            if (roll < 5) {
                return (subY == 7) ? p.holoSolidBridge : p.holoSolidFloor;
            } else if (roll < 8) {
                // DECEPTIVE ILLUSION TRAP FLOOR — NO COLLISION! Player falls right through if careless!
                return (subY == 7) ? p.holoFakeBridge : p.holoFakeFloor;
            } else if (roll == 8) {
                return p.holoPhaseGrate;
            }
            return p.air;
        }

        // Translucent glowing holographic partition walls, data consoles & zero-G boost pads
        if (subY >= 24 && subY <= 29) {
            if (tx == 12 && tz >= 6 && tz <= 18 && ((cellTx + cellTz + floorIdx) & 1) == 0) {
                if (subY == 29 || tz == 6 || tz == 18) return p.holoEmitter;
                return (subY == 26 && tz == 12) ? p.holoDataPanel : p.holoGridWall;
            }
            if (subY == 24 && tx == 6 && tz == 6 && PalimpsestNoise.hashInt(cellTx, floorIdx, cellTz, SEED + 771L, 4) == 0) {
                return p.zeroG;
            }
            if (subY == 24 && tx == 18 && tz == 18 && PalimpsestNoise.hashInt(cellTx, floorIdx, cellTz, SEED + 773L, 20) == 0) {
                return p.crate;
            }
        }
        return p.air;
    }

    // =========================================================================
    // NEW SECTOR 13: CORRUPTED INFECTION (GLITCHED MASHUP OF ALL OTHER BIOMES!)
    // =========================================================================
    private BlockState buildCorruptedInfection(
            int wx, int y, int localY, int stratum, int wz, int cellX, int cellZ,
            int inX, int inZ, int dx, int dz, int absDx, int absDz, int edgeX, int edgeZ, int distSq, int cheb, Palette p
    ) {
        // 1. Chaotically splice 32x32x32 architectural fragments from ALL 12 other biomes!
        int spliceId = PalimpsestNoise.hashInt(wx >> 5, y >> 5, wz >> 5, SEED + 6661L, 12);
        PalimpsestNoise.SectorType spliced = PalimpsestNoise.SectorType.byId(spliceId);
        // Shift coordinates slightly per splice chunk for uncanny glitched offset geometry!
        int glX = wx + (PalimpsestNoise.hashInt(wx >> 5, 1, wz >> 5, SEED + 667L, 17) - 8);
        int glZ = wz + (PalimpsestNoise.hashInt(wx >> 5, 2, wz >> 5, SEED + 668L, 17) - 8);
        BlockState base = buildSectorBlock(spliced, glX, y, localY, stratum, glZ, cellX, cellZ,
                Math.floorMod(glX, MACRO_CELL), Math.floorMod(glZ, MACRO_CELL), dx, dz, absDx, absDz, edgeX, edgeZ, distSq, cheb, p);

        // 2. Add infected biomechanical floor bridges & glitch cubes so the biome is rich & dense!
        int subY = Math.floorMod(localY, 48);
        if (base.isAir()) {
            int gx = Math.floorMod(wx, 24), gz = Math.floorMod(wz, 24);
            if (subY == 23 && (gx <= 10 || gz <= 10)) {
                int gh = PalimpsestNoise.hashInt(wx >> 2, y >> 2, wz >> 2, SEED + 669L, 10);
                if (gh == 0) return p.glitchVoid;       // Glitch-hole trap tile!
                if (gh <= 2) return p.glitchMatrix;
                if (gh <= 5) return p.infBiomass;
                return p.infConcrete;
            }
            // Floating glitched error-code monolith cubes & infected tendrils
            if (gx >= 15 && gx <= 20 && gz >= 15 && gz <= 20 && subY >= 26 && subY <= 31) {
                int ch = PalimpsestNoise.hashInt(wx >> 4, y >> 4, wz >> 4, SEED + 671L, 5);
                if (ch == 0) return p.glitchWire;
                if (ch == 1) return p.glitchStatic;
            }
            // Silicon Assimilation Pods scattered on infected decks!
            if (subY == 24 && gx == 5 && gz == 5 && PalimpsestNoise.hashInt(wx >> 4, y >> 4, wz >> 4, SEED + 677L, 5) == 0) {
                return p.siliconPod;
            }
            return p.air;
        }

        // 3. Mutate ~48% of spliced biome blocks into pulsing infected flesh, silicon veins & reality glitches!
        int mut = PalimpsestNoise.hashInt(wx, y, wz, SEED + 6666L, 20);
        if (mut == 0) return p.infCyst;
        if (mut == 1) return p.glitchLeak;
        if (mut == 2) return p.glitchMatrix;
        if (mut == 3) return p.glitchWire;
        if (mut == 4) return p.infBiomass;
        if (mut == 5) return p.infTendril;
        if (mut == 6) return p.infSteel;
        if (mut == 7) return p.infConcrete;
        if (mut == 8) return p.glitchFrag;
        if (mut == 9) return (base == p.marble) ? p.corrMarble : ((base == p.gearwork) ? p.corrGear : ((base == p.pipeX || base == p.pipeY || base == p.pipeZ) ? p.corrPipe : p.infBone));
        return base;
    }

    // =========================================================================
    // NEW SECTOR 14: CYBER MEGACITY (IMAGE 2 — NEON SLOPED ATRIUM & ESCALATORS!)
    // =========================================================================
    private BlockState buildCyberMegacity(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        int subY = Math.floorMod(localY, 128);
        // Steeply sloped towering commercial atrium walls on West & East (exact Image 2 profile!)
        int wallX = (subY <= 56) ? (36 + (56 - subY) / 3) : (36 + (subY - 56) / 2);
        if (absDx >= wallX) {
            boolean face = (absDx <= wallX + 2);
            if (face) {
                // Glowing neon kanji/commercial signage strips & illuminated skyscraper windows!
                if ((subY == 28 || subY == 52 || subY == 84) && Math.floorMod(inZ, 12) >= 2 && Math.floorMod(inZ, 12) <= 9) {
                    return (Math.floorMod(inZ, 24) < 12) ? p.holoDataPanel : p.amberLight;
                }
                if (Math.floorMod(inZ, 8) == 0 && Math.floorMod(subY, 6) == 2) return p.cyanStrip;
                if (Math.floorMod(subY, 14) == 0) return p.boltedSteel;
                return p.ribbedConcrete;
            }
            // Sparse commercial sub-arcades carved inside the atrium flanks (rare loot caches!)
            if (subY >= 24 && subY <= 30 && absDx >= wallX + 3 && absDx <= wallX + 14 && Math.floorMod(inZ, 16) >= 3 && Math.floorMod(inZ, 16) <= 13) {
                if (subY == 24 && absDx == wallX + 10 && Math.floorMod(inZ, 16) == 8
                        && PalimpsestNoise.hashInt(wx >> 4, stratum, wz >> 4, SEED + 8819L, 12) == 0) return p.crate;
                return p.air;
            }
            return (Math.floorMod(y, 12) == 0) ? p.steel : p.aged;
        }
        // Central elevated narrow monumental escalator bridge spine descending into the atrium (Image 2!)
        if (absDx <= 5) {
            int escY = 23 + Math.abs(Math.floorMod(inZ, 64) - 32);
            if (subY == escY || subY == escY - 1) return (absDx == 5) ? p.cyanStrip : p.galvanized;
            if (subY == escY + 1 && absDx == 5 && Math.floorMod(inZ, 8) == 0) return p.amberLight;
        }
        // Crowded lower commercial plaza floor (subY = 21..23) & overhead suspended neon walkways (subY = 78)
        if (subY >= 21 && subY <= 23) {
            if (subY == 23 && (absDx == 12 || Math.floorMod(inZ, 24) == 0)) return p.hazardSteel;
            return (subY == 23) ? p.galvanized : p.aged;
        }
        if (subY == 78 && Math.floorMod(inZ, 32) <= 4) {
            return (Math.floorMod(inZ, 32) == 0 || Math.floorMod(inZ, 32) == 4) ? p.amberLight : p.catwalkMesh;
        }
        if (subY == 24 && absDx == 22 && Math.floorMod(inZ, 28) == 0
                && PalimpsestNoise.hashInt(wx >> 4, stratum, wz >> 4, SEED + 8821L, 8) == 0) return p.maintConsole;
        return p.air;
    }

    // =========================================================================
    // NEW SECTOR 15: IVORY CITADEL (IMAGE 3 — STARK WHITE ARCHED CANYON & BRIDGES!)
    // =========================================================================
    private BlockState buildIvoryCitadel(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        int subY = Math.floorMod(localY, 128);
        // Monumental stark off-white alabaster/chalk stepped canyon fortress walls (Image 3!)
        int canyonHalf = (subY < 48) ? 38 : (subY < 88 ? 48 : 58);
        if (absDx >= canyonHalf) {
            // Rhythmic dark arched recessed alcoves & galleries along the stark white walls!
            int bayZ = Math.floorMod(inZ, 12) - 6;
            int tierY = Math.floorMod(subY, 24);
            boolean inArch = (absDx <= canyonHalf + 5) && Math.abs(bayZ) <= 3 && tierY >= 4 && tierY <= 18
                    && (tierY <= 14 || (bayZ * bayZ + (tierY - 14) * (tierY - 14)) <= 12);
            if (inArch) {
                if (absDx == canyonHalf + 5 && tierY == 10 && bayZ == 0) return p.brazier;
                return p.air;
            }
            if (tierY == 0 && absDx <= canyonHalf + 2) return p.gildedFrieze;
            if (Math.floorMod(inZ, 12) == 0 && absDx == canyonHalf) return p.flutedMarble;
            return (Math.floorMod(wx + y + wz, 9) == 0) ? p.aged : p.marble;
        }
        // Slender dark-stone curved arched sky-bridges crisscrossing the stark white chasm (Image 3!)
        int brMod = Math.floorMod(inZ, 40);
        if (brMod >= 18 && brMod <= 22) {
            int brBase = 23 + (Math.floorDiv(inZ, 40) % 3) * 32;
            int archLift = Math.max(0, 7 - (absDx * absDx) / 190);
            int deckY = brBase + archLift;
            if (subY == deckY) return (brMod == 18 || brMod == 22) ? p.steel : p.aged;
            if (subY < deckY && subY >= deckY - 3 - (absDx / 12)) return p.aged;
            if (subY == deckY + 1 && (brMod == 18 || brMod == 22) && absDx % 12 == 0) return p.brazier;
        }
        // Canyon floor promenade at subY = 18..20
        if (subY >= 18 && subY <= 20) return (subY == 20 && absDx % 16 == 0) ? p.gildedFrieze : p.marble;
        return p.air;
    }

    // =========================================================================
    // NEW SECTOR 16: BLACK HORIZON (IMAGE 4 — PITCH-BLACK SKY, CRACKED CRUST & TILTED SPIRE!)
    // =========================================================================
    private BlockState buildBlackHorizon(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        // Colossal tilted matte-grey mega-spire climbing unbroken across ALL strata into the black void (Image 4!)
        int spireShift = Math.floorDiv(y, 7);
        int sx = Math.floorMod(inX - spireShift, 256) - 128;
        int sz = dz;
        if (Math.abs(sx) <= 9 && Math.abs(sz) <= 9) {
            boolean edge = (Math.abs(sx) == 9 || Math.abs(sz) == 9);
            if (edge && Math.floorMod(y, 28) == 0) return p.steel;
            return (Math.floorMod(y, 12) == 0) ? p.aged : p.monolithCore;
        }
        // Sweeping gently-sloped fractured light-grey concrete continental shell split by dark rifts!
        int subY = Math.floorMod(localY, 128);
        int slopeH = 22 + (inX / 10) + (int) Math.round(Math.sin(wz * 0.025) * 4.0);
        int rift = Math.abs((inX - 118) + (inZ - 128) / 3);
        if (rift > 6 && subY >= slopeH - 6 && subY <= slopeH) {
            if (subY == slopeH) return (rift == 7) ? p.steel : p.concrete;
            return p.aged;
        }
        // Ruined cylindrical concrete silos & tilted monolith blocks emerging from the crust (Image 4!)
        int gx = Math.floorMod(wx, 64) - 32, gz = Math.floorMod(wz, 64) - 32;
        int cylSq = gx * gx + gz * gz;
        if (cylSq <= 64 && subY >= slopeH && subY <= slopeH + 22) {
            if (cylSq <= 36 && subY > slopeH + 2) return p.air;
            return (subY == slopeH + 22) ? p.steel : p.ribbedConcrete;
        }
        if (Math.abs(inX - 172) <= 10 && Math.abs(inZ - 92) <= 10 && subY >= slopeH && subY <= slopeH + 28) {
            return (subY == slopeH + 28) ? p.monolithSeam : p.concrete;
        }
        return p.air;
    }

    // =========================================================================
    // NEW SECTOR 17: OBSIDIAN EXPANSE (IMAGE 5 — BLACK VOID PLAIN, SOLITARY TOWER & RIBBED TUNNELS!)
    // =========================================================================
    private BlockState buildObsidianExpanse(
            int wx, int y, int localY, int stratum, int wz, int inX, int inZ, int dx, int dz, int absDx, int absDz, Palette p
    ) {
        int subY = Math.floorMod(localY, 128);
        // Vast gently-sloped flat matte grey gridded concrete expanse stretching under pitch-black sky (Image 5!)
        int plainY = 23 + (inZ / 24);
        if (subY >= plainY - 4 && subY <= plainY) {
            if (subY == plainY) {
                if (Math.floorMod(inX, 20) == 0 || Math.floorMod(inZ, 20) == 0) return p.boltedSteel;
                return p.megadeckPanel;
            }
            return p.aged;
        }
        // Iconic stark white-concrete TILTED SOLITARY OUTPOST WATCHTOWER with illuminated summit door (Image 5!)
        int tiltX = (subY - plainY) / 5;
        int tx = (inX - 156) - tiltX;
        int tz = inZ - 118;
        if (subY >= plainY && subY <= plainY + 46 && Math.abs(tx) <= 11 && Math.abs(tz) <= 8) {
            if (subY >= plainY + 43 && subY <= plainY + 46 && tx >= 5 && tx <= 9 && Math.abs(tz) <= 2) {
                if (tx == 5 && Math.abs(tz) <= 1 && subY <= plainY + 45) return p.coolFluorescent(p);
                return p.concrete;
            }
            if (subY <= plainY + 42) {
                if (Math.abs(tx) <= 6 && Math.abs(tz) <= 4 && subY > plainY + 1 && subY < plainY + 40) {
                    if (tx == 0 && tz == -4) return p.ladderS;
                    return p.air;
                }
                return (Math.abs(tx) == 11 || Math.abs(tz) == 8) ? p.marble : p.concrete;
            }
        }
        // Distant Colossal Ribbed Arched Mega-Tunnel curving across the horizon (left background of Image 5!)
        int archCenterX = 48 + (int) Math.round(Math.sin(wz * 0.018) * 18.0);
        int adx = inX - archCenterX;
        int ady = subY - plainY;
        int archR2 = adx * adx + ady * ady;
        if (ady >= 0 && archR2 >= 169 && archR2 <= 256) {
            return (Math.floorMod(wz, 6) <= 1) ? p.boltedSteel : p.ribbedConcrete;
        }
        return p.air;
    }

    // =========================================================================
    // v1.1.0 UNIQUE CHARACTERIZED SAFE ZONE VILLAGES / ENCLAVES (6 Biome Architectural Themes!)
    // Every Safe Zone includes: Hologram NPC Altar, Lore Data Terminal, Framed 3D Windows,
    // Walkable Stairs, Wall Railings, Survivor Cabins, Forge, Workbench, Crates & Safe Dome!
    // =========================================================================
    private BlockState buildSectorSafeZone(int dx, int relY, int dz, int distSq, PalimpsestNoise.SectorType sector, Palette p) {
        int sphereSq = dx * dx + dz * dz + Math.max(0, relY) * Math.max(0, relY);
        int R = SafeZoneRegistry.SECTOR_SAFE_RADIUS; // 20m Enclave!
        int style = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> 1;
            case GOTHIC_VICTORIAN -> 2;
            case CYBER_MEGACITY, HOLOGRAPHIC_SECTOR -> 3;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> 4;
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID, MONOLITH_FIELD, CORRUPTED_INFECTION -> 5;
            default -> 0;
        };

        BlockState wallMat = switch (style) {
            case 1 -> p.marble;
            case 2 -> p.sootBrick;
            case 3 -> p.boltedSteel;
            case 4 -> p.copperBoiler;
            case 5 -> p.abyssalAlloy;
            default -> p.ribbedConcrete;
        };
        BlockState floorMat = switch (style) {
            case 1 -> p.ancientMosaic;
            case 2 -> p.aged;
            case 3 -> p.galvanized;
            case 4 -> p.catwalkMesh;
            case 5 -> p.monolithCore;
            default -> p.galvanized;
        };
        BlockState trimMat = switch (style) {
            case 1 -> p.gildedFrieze;
            case 2 -> p.gearwork;
            case 3 -> p.cyanStrip;
            case 4 -> p.hazardSteel;
            case 5 -> p.monolithSeam;
            default -> p.boltedSteel;
        };
        BlockState lampMat = switch (style) {
            case 1 -> p.brazier;
            case 2 -> p.vicLamp;
            case 3 -> p.amberLight;
            case 4 -> p.coolFluorescent(p);
            case 5 -> p.abyssalStar;
            default -> p.floodlight;
        };
        BlockState domeMat = (style == 1) ? p.electroFisherBarrier(p) : p.holoSafeBarrier;

        // 1. Translucent Glowing Holographic Safe Dome protecting the entire Enclave Village (4 cardinal gates!)
        if (relY >= 0 && sphereSq >= (R - 1) * (R - 1) && sphereSq <= (R + 1) * (R + 1)) {
            boolean gate = ((Math.abs(dx) <= 2 && Math.abs(dz) >= R - 3) || (Math.abs(dz) <= 2 && Math.abs(dx) >= R - 3)) && relY <= 4;
            if (gate) return (relY == 4 || Math.abs(dx) == 2 || Math.abs(dz) == 2) ? p.holoBeaconNode : p.air;
            if (relY == 0) return p.holoEmitter;
            return domeMat;
        }

        // 2. Interior Safe Zone Enclave Village (dist <= R-1)
        if (distSq <= (R - 1) * (R - 1)) {
            int adx = Math.abs(dx), adz = Math.abs(dz);

            // Foundation deck & thematic floor patterns
            if (relY == -2) return p.boltedSteel;
            if (relY == -1) {
                if (distSq >= (R - 3) * (R - 3)) return p.holoSolidFloor;
                if (style == 4 && adx >= 5 && adx <= 8 && adz >= 5 && adz <= 8) return p.condensedWater; // Hydro channels!
                if (adx <= 2 || adz <= 2) return trimMat; // Cardinal promenade paving
                return ((dx + dz) & 3) == 0 ? wallMat : floorMat;
            }

            // Central Stepped Shrine Podium around (0,0) with Beacon, Hologram NPC Altar & Lore Terminal!
            if (adx <= 3 && adz <= 3) {
                if (relY == 0) {
                    if (dx == 0 && dz == 0) return p.beacon;
                    if (dx == 0 && dz == -2) return p.holoAltar;      // Floating 3D Translucent Emissive Hologram NPC!
                    if (dx == 0 && dz == 2) return p.loreTerminal;    // Interactive BLAME! Lore Data Terminal!
                    if (adx == 3 && dz == 0) return p.stairFor(sector, dx < 0 ? Direction.EAST : Direction.WEST);
                    if (adz == 3 && dx == 0) return p.stairFor(sector, dz < 0 ? Direction.SOUTH : Direction.NORTH);
                    if (adx == 3 && adz == 3) return lampMat;
                    return trimMat;
                }
                if (relY == 1) {
                    if (dx == 0 && dz == -2) return p.air; // Clear air above Hologram Altar for floating 3D figure!
                    if (adx == 3 && adz == 3) return p.wallFor(sector);
                }
            }

            // Two Thematic Enclave Cabins / Guildhouses on West (dx=-13..-6) & East (dx=6..13), North side (dz=-12..-4)
            boolean inWestHouse = (dx >= -13 && dx <= -6 && dz >= -12 && dz <= -4);
            boolean inEastHouse = (dx >= 6 && dx <= 13 && dz >= -12 && dz <= -4);
            if ((inWestHouse || inEastHouse) && relY >= 0 && relY <= 6) {
                int lx = inWestHouse ? (dx + 13) : (dx - 6); // 0..7
                int lz = dz + 12;                            // 0..8
                boolean isWall = (lx == 0 || lx == 7 || lz == 0 || lz == 8);
                if (relY == 6) {
                    if (lx == 3 && lz == 4) return lampMat;
                    return (lx == 0 || lx == 7 || lz == 0 || lz == 8) ? trimMat : wallMat;
                }
                if (isWall) {
                    // South-facing entrance facing central plaza (lz == 8, lx == 3..4, relY 0..2)
                    if (lz == 8 && (lx == 3 || lx == 4) && relY <= 2) return p.air;
                    // Framed 3D Industrial / Neon / Gothic Windows!
                    if (relY >= 1 && relY <= 3 && ((lz == 8 && (lx == 1 || lx == 6)) || ((lx == 0 || lx == 7) && (lz == 3 || lz == 5)))) {
                        return p.windowFor(sector, lx == 0 || lx == 7);
                    }
                    if (relY == 4 && (lx == 0 || lx == 7 || lz == 0 || lz == 8)) return trimMat;
                    return (lx == 0 && lz == 0 || lx == 7 && lz == 8) ? trimMat : wallMat;
                }
                // Interior furnishings: Workshop in West House, Merchant Supply & Lore Hall in East House!
                if (relY == 0) {
                    if (inWestHouse) {
                        if (lx == 2 && lz == 2) return p.tohaFurnace;
                        if (lx == 4 && lz == 2) return p.fabricator; // v1.2.0 3x3 Crafting Workbench inside EVERY Safe Zone!
                        if (lx == 5 && lz == 2) return p.bench;
                        if (lx == 2 && lz == 5) return p.crate;
                        if (lx == 5 && lz == 5) return p.builderBeacon;
                    } else {
                        if (lx == 2 && lz == 2) return p.crate;
                        if (lx == 5 && lz == 2) return p.crate;
                        if (lx == 3 && lz == 1) return p.serverActive;
                        if (lx == 5 && lz == 5) return p.maintConsole;
                    }
                }
                return p.air;
            }

            // South Courtyard Pavilions / Colonnades (dz=5..12): Biome-Specific Signature Feature!
            boolean southWestBay = (dx >= -11 && dx <= -5 && dz >= 6 && dz <= 11);
            boolean southEastBay = (dx >= 5 && dx <= 11 && dz >= 6 && dz <= 11);
            if ((southWestBay || southEastBay) && relY >= 0 && relY <= 5) {
                int bx = southWestBay ? (dx + 11) : (dx - 5); // 0..6
                int bz = dz - 6;                              // 0..5
                boolean corner = (bx == 0 || bx == 6) && (bz == 0 || bz == 5);
                if (relY == 5) return (bx == 3 && bz == 2) ? lampMat : trimMat;
                if (corner) return (style == 1) ? p.flutedMarble : trimMat;
                if (relY == 0 && (bx == 0 || bx == 6 || bz == 5) && bx != 3) return p.wallFor(sector);
                if (relY == 0 && bx == 3 && bz == 3) return southWestBay ? p.crate : p.bulkheadPanel;
                return p.air;
            }

            // Courtyard Streetlights & Pipe/Grate Detailing
            if (relY == 0 && adx == 4 && adz == 4) return p.wallFor(sector);
            if (relY == 1 && adx == 4 && adz == 4) return lampMat;
            if (relY == 0 && style == 4 && adx == 9 && dz == 0) return p.pipeElbow;
            if (relY == 0 && style == 0 && adx == 9 && dz == 0) return p.gratePanel;
            return p.air;
        }

        // 3. Solid Walkable Bridge with Wall Railings connecting Safe Zone Enclave straight to Traversal Grid!
        if (Math.abs(dz) <= 2 && dx < 0) {
            if (relY == -1) return (Math.abs(dz) == 2) ? trimMat : floorMat;
            if (relY == 0 && Math.abs(dz) == 2 && Math.floorMod(dx, 4) == 0) return p.wallFor(sector);
            if (relY >= 0 && relY <= 4) return p.air;
        }
        return p.air;
    }

    // =========================================================================
    // COLOSSAL BRUTALIST RUINS & GIANT INACTIVE BLOCK-BUILT COLOSSI!
    // =========================================================================
    private BlockState buildColossalLandmark(int dx, int relY, int dz, int kind, PalimpsestNoise.SectorType sector, Palette p) {
        if (kind == 0) {
            // GIANT INACTIVE BLOCK-BUILT SAFEGUARD TITAN COLOSSUS (48 blocks tall integrated into terrain!)
            // Legs (relY = 0..16), Armored Torso (17..34), Broad Shoulders & Arms (26..36), Monolith Visor Head (35..46)
            if (relY >= 0 && relY <= 16 && Math.abs(dz) <= 5 && ((dx >= -10 && dx <= -3) || (dx >= 3 && dx <= 10))) {
                return (Math.floorMod(relY, 5) == 0) ? p.boltedSteel : p.ribbedConcrete;
            }
            if (relY >= 17 && relY <= 34 && Math.abs(dx) <= 11 && Math.abs(dz) <= 7) {
                // Hollow dormant chest reactor cavity
                if (relY >= 23 && relY <= 29 && Math.abs(dx) <= 3 && dz <= -4) {
                    return (relY == 26 && dx == 0 && dz == -4) ? p.amberLight : p.air;
                }
                return (Math.abs(dx) == 11 || Math.abs(dz) == 7) ? p.boltedSteel : p.aged;
            }
            if (relY >= 22 && relY <= 35 && Math.abs(dx) >= 12 && Math.abs(dx) <= 19 && Math.abs(dz) <= 5) {
                return (relY >= 32) ? p.hazardSteel : p.steel;
            }
            if (relY >= 35 && relY <= 45 && Math.abs(dx) <= 6 && Math.abs(dz) <= 6) {
                if (relY == 40 && dz == -6 && Math.abs(dx) <= 4) return p.redAlert(p); // Dormant crimson slit visor!
                return p.boltedSteel;
            }
            return null;
        } else if (kind == 1) {
            // CATASTROPHIC GRAVITATIONAL BEAM IMPACT CRATER (24m sheared molten circular bore!)
            int r2 = dx * dx + (relY - 10) * (relY - 10) + dz * dz;
            if (r2 <= 100) return p.air;
            if (r2 <= 144) return (((dx + relY + dz) & 3) == 0) ? p.moltenEdge(p) : p.corroded;
            return null;
        } else {
            // PARTIALLY COLLAPSED MEGA-ARCH RUIN WITH EXPOSED REBAR GIRDERS!
            int archR2 = dx * dx + relY * relY;
            if (Math.abs(dz) <= 4 && relY >= 0 && archR2 >= 256 && archR2 <= 361 && dx < 12) {
                return (Math.abs(dz) == 4) ? p.boltedSteel : p.aged;
            }
            return null;
        }
    }

    // =========================================================================
    // RARE THEMED SECTOR POIs (3 Sporadic Archetypes: Village Shelter, 2-Story Dungeon Vault, Industrial Watchtower!)
    // =========================================================================
    private BlockState buildSectorPoi(int dx, int relY, int dz, int poiKind, PalimpsestNoise.SectorType sector, Palette p) {
        BlockState wall = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.marble;
            case GOTHIC_VICTORIAN -> p.sootBrick;
            case HOLOGRAPHIC_SECTOR -> p.holoGridWall;
            case CORRUPTED_INFECTION -> p.infConcrete;
            case CYBER_MEGACITY -> p.boltedSteel;
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> p.abyssalAlloy;
            default -> p.ribbedConcrete;
        };
        BlockState trim = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.gildedFrieze;
            case GOTHIC_VICTORIAN -> p.gearwork;
            case HOLOGRAPHIC_SECTOR -> p.holoWarnStrip;
            case CORRUPTED_INFECTION -> p.glitchMatrix;
            case CYBER_MEGACITY -> p.amberLight;
            default -> p.hazardSteel;
        };

        if (poiKind == 0) {
            // ARCHETYPE 0: SURVIVOR VILLAGE / CLUSTERED OUTPOST SHELTER (twin modular cabins + plaza + 4 crates)
            if (relY == 0) return (Math.abs(dx) == 8 || Math.abs(dz) == 8) ? trim : p.galvanized;
            if (relY == -1) return p.steel;
            if (relY >= 1 && relY <= 6) {
                boolean westCabin = (dx >= -8 && dx <= -1 && dz >= -8 && dz <= 6);
                boolean eastCabin = (dx >= 2 && dx <= 8 && dz >= -8 && dz <= 4);
                if (westCabin) {
                    boolean wWall = (dx == -8 || dx == -1 || dz == -8 || dz == 6);
                    if (relY == 6) return (dx == -4 && dz == -1) ? p.floodlight : wall;
                    if (wWall) {
                        if (dz == 6 && dx >= -5 && dx <= -3 && relY <= 4) return p.blastDoorN;
                        if (relY >= 2 && relY <= 4 && (dz == -1 || dx == -4)) return p.windowFor(sector, dx == -8 || dx == -1);
                        return wall;
                    }
                    if (relY == 1) {
                        if ((dx == -6 && dz == -6) || (dx == -3 && dz == -6)) return p.crate;
                        if (dx == -6 && dz == 2) return p.bench;
                        if (dx == -3 && dz == 2) return p.loreTerminal;
                    }
                    return p.air;
                }
                if (eastCabin) {
                    boolean eWall = (dx == 2 || dx == 8 || dz == -8 || dz == 4);
                    if (relY == 6) return (dx == 5 && dz == -2) ? p.floodlight : wall;
                    if (eWall) {
                        if (dz == 4 && dx >= 4 && dx <= 6 && relY <= 4) return p.blastDoorN;
                        if (relY >= 2 && relY <= 4 && (dz == -2 || dx == 5)) return p.windowFor(sector, dx == 2 || dx == 8);
                        return (dx == 8 && dz == -8) ? trim : wall;
                    }
                    if (relY == 1) {
                        if ((dx == 4 && dz == -6) || (dx == 6 && dz == -6)) return p.crate;
                        if (dx == 6 && dz == 1) return p.maintConsole;
                    }
                    return p.air;
                }
                if (relY == 1 && dx == 0 && dz == 7) return p.floodlight;
                return p.air;
            }
            return null;
        } else if (poiKind == 1) {
            // ARCHETYPE 1: 2-STORY FORTIFIED DUNGEON VAULT (dual floors, internal ladder, framed windows, Lore Terminal & 5 crates!)
            if (relY == 0) return (Math.abs(dx) == 8 || Math.abs(dz) == 8) ? trim : p.galvanized;
            if (relY == -1) return p.steel;
            if (relY >= 1 && relY <= 13) {
                boolean isWall = (Math.abs(dx) == 8 || Math.abs(dz) == 8);
                if (relY == 7) {
                    if (isWall) return trim;
                    if (dx >= -1 && dx <= 1 && dz >= 4 && dz <= 6) return p.air; // Ladder opening
                    return p.galvanized;
                }
                if (relY == 13) return (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? p.floodlight : wall;
                if (isWall) {
                    if (dz == 8 && Math.abs(dx) <= 1 && relY <= 4) return p.blastDoorN;
                    if ((relY == 3 || relY == 4 || relY == 9 || relY == 10) && (Math.abs(dx) == 4 || Math.abs(dz) == 4)) {
                        return p.windowFor(sector, Math.abs(dx) == 8);
                    }
                    return (Math.abs(dx) == 8 && Math.abs(dz) == 8) ? trim : wall;
                }
                if (dx == 0 && dz == 6 && relY <= 11) return p.ladderS;
                if (relY == 1) {
                    if ((dx == -5 && dz == -5) || (dx == 5 && dz == -5) || (dx == 0 && dz == -6)) return p.crate;
                    if (dx == -5 && dz == 4) return p.loreTerminal;
                    if (dx == 5 && dz == 4) return p.bench;
                }
                if (relY == 8) {
                    if ((dx == -5 && dz == -5) || (dx == 5 && dz == -5)) return p.crate;
                    if (dx == 0 && dz == -6) return p.tohaFurnace;
                }
                return p.air;
            }
            return null;
        } else {
            // ARCHETYPE 2: INDUSTRIAL WATCHTOWER & WORKSHOP SPIRE (22m tall beacon tower + framed lookout windows + Lore Terminal!)
            if (relY == 0) return (Math.abs(dx) == 8 || Math.abs(dz) == 8) ? trim : p.galvanized;
            if (relY == -1) return p.steel;
            if (relY >= 1 && relY <= 21) {
                int half = (relY <= 6) ? 7 : ((relY >= 15) ? 6 : 4);
                if (Math.abs(dx) > half || Math.abs(dz) > half) return null;
                boolean isWall = (Math.abs(dx) == half || Math.abs(dz) == half);
                if (relY == 7 || relY == 15) {
                    if (isWall) return trim;
                    if (dx == 0 && dz == -3) return p.air;
                    return p.galvanized;
                }
                if (relY == 21) return (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? p.floodlight : wall;
                if (isWall) {
                    if (relY <= 4 && dz == half && Math.abs(dx) <= 1) return p.blastDoorN;
                    if (relY >= 17 && relY <= 19 && (Math.abs(dx) <= 3 || Math.abs(dz) <= 3)) {
                        return p.windowFor(sector, Math.abs(dx) == half);
                    }
                    if (relY % 5 == 0) return trim;
                    return wall;
                }
                if (dx == 0 && dz == -3 && relY <= 18) return p.ladderS;
                if (relY == 1) {
                    if ((dx == -5 && dz == -5) || (dx == 5 && dz == -5)) return p.crate;
                    if (dx == 4 && dz == 4) return p.bench;
                }
                if (relY == 16) {
                    if ((dx == -4 && dz == -4) || (dx == 4 && dz == -4)) return p.crate;
                    if (dx == 0 && dz == 0) return p.loreTerminal;
                }
                return p.air;
            }
            return null;
        }
    }

    // =========================================================================
    // UNIVERSAL 100% BIOME-ADAPTIVE ZERO-DEAD-END CONNECTED TRAVERSAL NETWORK!
    // =========================================================================
    private BlockState buildConnectedTraversalOverlay(
            int inX, int inZ, int edgeX, int edgeZ, int localY, int y, PalimpsestNoise.SectorType sector, Palette p
    ) {
        boolean isFloor = (localY == 23 || localY == 63 || localY == 127 || localY == 191);
        boolean isRail = (localY == 24 || localY == 64 || localY == 128 || localY == 192);
        boolean isHeadroom = (localY >= 24 && localY <= 27) || (localY >= 64 && localY <= 67)
                || (localY >= 128 && localY <= 131) || (localY >= 192 && localY <= 195);

        // Adaptive Sector Material Palette for seamless thematic transitions across all 18 biomes!
        BlockState pathFloor = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.marble;
            case GOTHIC_VICTORIAN -> p.sootBrick;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> p.corroded;
            case HOLOGRAPHIC_SECTOR -> p.holoSolidBridge;
            case CORRUPTED_INFECTION -> p.infConcrete;
            case CYBER_MEGACITY -> p.galvanized;
            case BLACK_HORIZON, OBSIDIAN_EXPANSE -> p.monolithCore;
            case ABYSSAL_VOID -> p.abyssalAlloy;
            case MEGADECK_EXPANSE -> p.megadeckPanel;
            default -> p.concrete;
        };
        BlockState pathEdge = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.gildedFrieze;
            case GOTHIC_VICTORIAN -> p.gearwork;
            case HOLOGRAPHIC_SECTOR -> p.holoWarnStrip;
            case CORRUPTED_INFECTION -> p.infSteel;
            case CYBER_MEGACITY -> p.amberLight;
            case BLACK_HORIZON, OBSIDIAN_EXPANSE -> p.monolithSeam;
            case ABYSSAL_VOID -> p.goldLight;
            case MEGADECK_EXPANSE -> p.megadeckCap;
            default -> p.boltedSteel;
        };
        BlockState pathLamp = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> p.brazier;
            case GOTHIC_VICTORIAN -> p.vicLamp;
            case HOLOGRAPHIC_SECTOR -> p.holoBeaconNode;
            case CORRUPTED_INFECTION -> p.infCyst;
            case CYBER_MEGACITY -> p.cyanStrip;
            case ABYSSAL_VOID, BLACK_HORIZON, OBSIDIAN_EXPANSE -> p.abyssalStar;
            default -> p.floodlight;
        };

        // 1. TWO FUNCTIONAL ELEVATOR SHAFTS per 256x256 cell at (64, 64) and (192, 192)
        int e1dx = Math.abs(inX - 64), e1dz = Math.abs(inZ - 64);
        int e2dx = Math.abs(inX - 192), e2dz = Math.abs(inZ - 192);
        if ((e1dx <= 2 && e1dz <= 2) || (e2dx <= 2 && e2dz <= 2)) {
            int ex = (e1dx <= 2 && e1dz <= 2) ? e1dx : e2dx;
            int ez = (e1dx <= 2 && e1dz <= 2) ? e1dz : e2dz;
            if (ex == 2 && ez == 2) return (Math.floorMod(y, 16) == 0) ? pathLamp : pathEdge;
            if (isFloor && ex <= 1 && ez <= 1) return p.elevatorPlatform;
            if (isRail && ex == 2 && ez == 1) return p.elevatorButtonN;
            if (ex <= 1 && ez <= 1) return p.air;
            return null;
        }

        // 2. ZERO-G VERTICAL FLOAT LIFT TUBE at (64, 192)
        int zdx = Math.abs(inX - 64), zdz = Math.abs(inZ - 192);
        if (zdx <= 2 && zdz <= 2) {
            boolean wall = (zdx == 2 || zdz == 2);
            if (wall) {
                if (isHeadroom && (zdx == 0 || zdz == 0)) return p.air;
                return (Math.floorMod(y, 12) == 0) ? pathLamp : p.holoGridWall;
            }
            if (isFloor && zdx <= 1 && zdz <= 1) return p.zeroG;
            return p.air;
        }

        // 3. TIGHT VERTICAL CAGE-LADDER WELL at (192, 64)
        int ldx = inX - 192, ldz = inZ - 64;
        if (Math.abs(ldx) <= 2 && Math.abs(ldz) <= 2) {
            boolean wall = (Math.abs(ldx) == 2 || Math.abs(ldz) == 2);
            if (wall) {
                if ((ldx == -2 && ldz == 0 && isHeadroom) || (ldz == 2 && ldx == 0 && isHeadroom)) return p.air;
                if (ldx == 0 && ldz == -2 && Math.floorMod(y, 24) == 0) return pathLamp;
                return (Math.floorMod(y, 8) == 0) ? pathEdge : pathFloor;
            }
            if (ldx == 0 && ldz == -1) return p.ladderS;
            return p.air;
        }

        // 4. CLAUSTROPHOBIC ENCLOSED SERVICE TUNNEL WITH SEQUENTIAL BLAST DOORS along inZ = 189..195 at Y=24 & Y=128
        if (inZ >= 189 && inZ <= 195 && ((localY >= 22 && localY <= 28) || (localY >= 126 && localY <= 132))) {
            int tz = inZ - 192;
            int ty = (localY < 80) ? (localY - 23) : (localY - 127);
            if (ty == -1) return pathEdge;
            if (ty == 0) {
                if (Math.abs(tz) == 3) return pathFloor;
                return (Math.abs(tz) == 0 && Math.floorMod(inX, 7) < 2) ? p.condensedWater : p.grate;
            }
            if (ty == 5) return (Math.abs(tz) == 1) ? p.pipeX : pathFloor;
            if (Math.abs(tz) == 3) {
                if (ty == 3 && Math.floorMod(inX, 16) == 0) return pathLamp;
                return (ty == 2 && Math.floorMod(inX, 12) == 0) ? p.pipeX : pathFloor;
            }
            // Sequential synchronized corridor Blast Doors spaced every 32 blocks along the tunnel!
            if (Math.floorMod(inX, 32) == 16 && ty >= 1 && ty <= 3) {
                if (Math.abs(tz) == 2) return p.boltedSteel;
                if (Math.abs(tz) <= 1) return p.blastDoorN.setValue(BlastDoorBlock.FACING, Direction.EAST);
            }
            if (ty == 4 && Math.abs(tz) == 2) return p.cableX;
            return p.air;
        }

        // 5. v1.1.0 ZERO-PARKOUR WALKABLE SWITCHBACK STAIRCASE (Real Oriented StairBlocks + Wall Railings!) along inX = 121..125
        if (inX >= 121 && inX <= 125) {
            int stepY = Math.floorMod(inZ, 64);
            int tier = Math.floorDiv(localY, 64);
            boolean ascendingSouth = ((tier & 1) == 0);
            int targetStep = tier * 64 + (ascendingSouth ? stepY : (63 - stepY));
            boolean isRailingCol = (inX == 121 || inX == 125);
            if (isRailingCol) {
                if (localY == targetStep) return pathEdge;
                if (localY == targetStep + 1) return (Math.floorMod(inZ, 12) == 0) ? pathLamp : p.wallFor(sector);
                if (localY >= targetStep + 2 && localY <= targetStep + 4) return p.air;
            } else {
                if (localY == targetStep) {
                    return p.stairFor(sector, ascendingSouth ? Direction.SOUTH : Direction.NORTH);
                }
                if (localY == targetStep - 1) return pathFloor;
                if (localY >= targetStep + 1 && localY <= targetStep + 4) return p.air;
            }
        }

        // 6. GUARANTEED BIOME-ADAPTIVE EDGE-TO-EDGE ARTERIAL WALKWAYS + 3D WALL RAILINGS + 4-BLOCK HEADROOM CARVING!
        boolean onEdgeX = (edgeZ <= 2);
        boolean onEdgeZ = (edgeX <= 2);
        boolean onMainX = (inZ >= 126 && inZ <= 130);
        boolean onMainZ = (inX >= 126 && inX <= 130);
        boolean onSecX = (inZ >= 62 && inZ <= 66) || (inZ >= 190 && inZ <= 194);
        boolean onSecZ = (inX >= 62 && inX <= 66) || (inX >= 190 && inX <= 194);

        if ((onEdgeX || onEdgeZ || onMainX || onMainZ || onSecX || onSecZ) && (isFloor || isHeadroom)) {
            boolean edge = (onEdgeX && edgeZ == 2) || (onEdgeZ && edgeX == 2)
                    || (onMainX && (inZ == 126 || inZ == 130))
                    || (onMainZ && (inX == 126 || inX == 130))
                    || (onSecX && (inZ == 62 || inZ == 66 || inZ == 190 || inZ == 194))
                    || (onSecZ && (inX == 62 || inX == 66 || inX == 190 || inX == 194));
            if (isFloor) {
                return edge ? pathEdge : ((Math.floorMod(inX + inZ, 4) == 0 && sector == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL) ? p.catwalkMesh : pathFloor);
            }
            boolean atJunction = ((onEdgeX || onMainX || onSecX) && (onEdgeZ || onMainZ || onSecZ));
            if (isRail && edge && !atJunction) {
                if (Math.floorMod(inX + inZ, 24) == 0) return pathLamp;
                if (Math.floorMod(inX + inZ, 3) != 0) return p.wallFor(sector);
            }
            return p.air;
        }
        return null;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return SPAWN_Y;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int minY = level.getMinBuildHeight();
        int height = level.getHeight();
        BlockState[] states = new BlockState[height];
        BlockState air = Blocks.AIR.defaultBlockState();
        java.util.Arrays.fill(states, air);
        int idx = SPAWN_Y - 1 - minY;
        if (idx >= 0 && idx < height) {
            states[idx] = ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, net.minecraft.core.BlockPos pos) {
        PalimpsestNoise.SectorType st = PalimpsestNoise.classifySector(pos.getX(), pos.getY(), pos.getZ());
        long trueY = ACTIVE_EPOCH * EPOCH_SPAN + pos.getY();
        info.add("PALIMPSEST Sector: " + st.displayTitle + " | TrueY=" + trueY + " | Epoch=" + ACTIVE_EPOCH);
    }
}
