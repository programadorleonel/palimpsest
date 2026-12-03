package com.palimpsest.block;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PalimpsestMod.MOD_ID);

    // Dry tight player footstep audio (contrasts with huge reverb enemy steps per Section 10.2!)
    public static final SoundType PALIMPSEST_DRY_STONE = new DeferredSoundType(
            0.85F, 0.95F,
            () -> SoundEvents.DEEPSLATE_BREAK,
            ModSounds.PLAYER_DRY_STEP,
            () -> SoundEvents.DEEPSLATE_PLACE,
            () -> SoundEvents.DEEPSLATE_HIT,
            ModSounds.PLAYER_DRY_STEP
    );

    public static final SoundType PALIMPSEST_DRY_METAL = new DeferredSoundType(
            0.9F, 0.9F,
            () -> SoundEvents.NETHERITE_BLOCK_BREAK,
            ModSounds.PLAYER_DRY_STEP,
            () -> SoundEvents.NETHERITE_BLOCK_PLACE,
            () -> SoundEvents.NETHERITE_BLOCK_HIT,
            ModSounds.PLAYER_DRY_STEP
    );

    // Core Megastructure & Industrial Machinery
    public static final DeferredBlock<Block> MEGASTRUCTURE_BLOCK = register("megastructure_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1.0F, 3600000.0F).noLootTable().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> INDUSTRIAL_CONCRETE = register("industrial_concrete",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(3.5F, 8.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> AGED_CONCRETE = register("aged_concrete",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.8F, 9.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> DARK_STRUCTURAL_STEEL = register("dark_structural_steel",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> CORRODED_METAL = register("corroded_metal",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(4.5F, 10.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> RUSTED_GRATE = register("rusted_grate",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(3.0F, 6.0F).noOcclusion().sound(com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL)));
    public static final DeferredBlock<Block> HEAVY_PIPE = register("heavy_pipe",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0F, 9.0F).sound(com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL)));
    public static final DeferredBlock<Block> DATA_CABLE = register("data_cable",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.5F, 5.0F).lightLevel(s -> 3).sound(com.palimpsest.sound.PalimpsestSoundTypes.TENSIONED_CABLE)));
    public static final DeferredBlock<Block> GLOWING_CONDUIT = register("glowing_conduit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 4.0F).lightLevel(s -> 15).sound(com.palimpsest.sound.PalimpsestSoundTypes.ARMORED_GLASS)));
    public static final DeferredBlock<Block> GOLDEN_CONDUIT = register("golden_conduit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).lightLevel(s -> 15).sound(com.palimpsest.sound.PalimpsestSoundTypes.ARMORED_GLASS)));
    public static final DeferredBlock<Block> SILICON_CONDUIT = register("silicon_conduit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(3.0F, 6.0F).lightLevel(s -> 12).sound(com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH)));
    public static final DeferredBlock<Block> REACTOR_CORE = register("reactor_core",
            () -> new ReactorCoreBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(6.0F, 15.0F).lightLevel(s -> 15).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> MACHINERY_CORE = register("machinery_core",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5.5F, 14.0F).lightLevel(s -> 4).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> BRASS_GEARWORK = register("brass_gearwork",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.5F, 11.0F).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> STEAM_VENT = register("steam_vent",
            () -> new SteamVentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 9.0F).sound(PALIMPSEST_DRY_METAL)));

    // Era Fossils — Classical, Victorian, Organic & Abyssal
    public static final DeferredBlock<Block> CLASSICAL_MARBLE = register("classical_marble",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(3.0F, 8.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> CARVED_INSCRIPTION = register("carved_inscription",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(3.5F, 9.0F).lightLevel(s -> 5).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> FACELESS_STATUE = register("faceless_statue",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(4.0F, 10.0F).sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> ROSE_WINDOW_METAL = register("rose_window_metal",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.5F, 8.0F).noOcclusion().lightLevel(s -> 10).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> PETRIFIED_WOOD = register("petrified_wood",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 7.0F).sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> CRYSTALLIZED_ALGAE = register("crystallized_algae",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.5F, 3.0F).lightLevel(s -> 13).sound(SoundType.AMETHYST)));
    public static final DeferredBlock<Block> METAL_CORAL = register("metal_coral",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2.5F, 5.0F).lightLevel(s -> 6).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> METALLIC_VINE = register("metallic_vine",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.5F, 3.0F).noOcclusion().sound(SoundType.CHAIN)));
    public static final DeferredBlock<Block> BIOLUM_FUNGUS = register("biolum_fungus",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.8F, 1.0F).noOcclusion().noCollission().lightLevel(s -> 13).sound(SoundType.FUNGUS)));
    public static final DeferredBlock<Block> GIANT_BIOLUM_CAP = register("giant_biolum_cap",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.2F, 2.0F).noOcclusion().lightLevel(s -> 14).sound(SoundType.FUNGUS)));
    public static final DeferredBlock<Block> RUIN_SPROUT = register("ruin_sprout",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.5F, 0.5F).noOcclusion().noCollission().lightLevel(s -> 4).sound(SoundType.GRASS)));
    public static final DeferredBlock<Block> MOSSY_ROOTS = register("mossy_roots",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0F, 2.0F).noOcclusion().sound(SoundType.ROOTS)));
    public static final DeferredBlock<Block> ANOMALY_PAD = register("anomaly_pad",
            () -> new AnomalyPadBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(6.0F, 24.0F).lightLevel(s -> 10).sound(PALIMPSEST_DRY_METAL)));

    // 3D Architectural Lighting Fixtures (Focal Light Sources)
    public static final DeferredBlock<Block> LIGHT_SLIT = register("light_slit",
            () -> new ArchitecturalLightBlock(ArchitecturalLightBlock.FixtureKind.SLIT,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 8.0F).noOcclusion().lightLevel(s -> 15).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> INDUSTRIAL_FLOODLIGHT = register("industrial_floodlight",
            () -> new ArchitecturalLightBlock(ArchitecturalLightBlock.FixtureKind.FLOODLIGHT,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(3.5F, 9.0F).noOcclusion().lightLevel(s -> 15).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> VICTORIAN_LAMP = register("victorian_lamp",
            () -> new ArchitecturalLightBlock(ArchitecturalLightBlock.FixtureKind.VICTORIAN_LAMP,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0F, 8.0F).noOcclusion().lightLevel(s -> 15).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> CLASSICAL_BRAZIER = register("classical_brazier",
            () -> new ArchitecturalLightBlock(ArchitecturalLightBlock.FixtureKind.BRAZIER,
                    BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(3.5F, 9.0F).noOcclusion().lightLevel(s -> 15).sound(PALIMPSEST_DRY_STONE)));

    // Animated 3D World Props (Rendered smoothly in-world via AnimatedPropRenderer)
    public static final DeferredBlock<Block> ROTATING_GEAR_PROP = register("rotating_gear_prop",
            () -> new AnimatedPropBlock(AnimatedPropBlock.PropKind.GEAR,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.5F, 12.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ROTATING_VALVE_PROP = register("rotating_valve_prop",
            () -> new AnimatedPropBlock(AnimatedPropBlock.PropKind.VALVE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(4.0F, 10.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));

    // Interactive Survival, Lore Holograms & Monumental Boss Arena Blocks
    public static final DeferredBlock<Block> INDUSTRIAL_CRATE = register("industrial_crate",
            () -> new IndustrialCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 6.0F).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> NETSPHERE_TERMINAL = register("netsphere_terminal",
            () -> new NetsphereTerminalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(8.0F, 24.0F).lightLevel(s -> 9).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SECTOR_BEACON = register("sector_beacon",
            () -> new SectorBeaconBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(10.0F, 36.0F).lightLevel(s -> 14).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HOLOGRAM_WALL = register("hologram_wall",
            () -> new HologramWallBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4.0F, 12.0F).noOcclusion().lightLevel(s -> 12).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> LORE_PROJECTOR = register("lore_projector",
            () -> new LoreProjectorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.5F, 14.0F).noOcclusion().lightLevel(s -> 13).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SYNTHESIZER_BENCH = register("synthesizer_bench",
            () -> new SynthesizerBenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 12.0F).noOcclusion().lightLevel(s -> 7).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SECTOR_ANCHOR = register("sector_anchor",
            () -> new SectorAnchorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(6.0F, 20.0F).noOcclusion().lightLevel(s -> 13).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> BOSS_ALTAR = register("boss_altar",
            () -> new BossAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(12.0F, 50.0F).noOcclusion().lightLevel(s -> 14).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> BLAST_DOOR = register("blast_door",
            () -> new BlastDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(7.0F, 24.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> MOLTEN_SLAG_EDGE = register("molten_slag_edge",
            () -> new MoltenEdgeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 8.0F).lightLevel(s -> 15).randomTicks().sound(PALIMPSEST_DRY_STONE)));
    public static final DeferredBlock<Block> CONDENSED_WATER = register("condensed_water",
            () -> new FiniteFluidBlock(3, false, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.2F).noOcclusion().noCollission().lightLevel(s -> 5).sound(SoundType.SLIME_BLOCK)));
    public static final DeferredBlock<Block> COOLANT_OIL = register("coolant_oil",
            () -> new FiniteFluidBlock(6, true, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.4F).noOcclusion().noCollission().sound(SoundType.HONEY_BLOCK)));

    // Functional BLAME! Elevators & High-Speed Industrial Shaft Ladders
    public static final DeferredBlock<Block> INDUSTRIAL_LADDER = register("industrial_ladder",
            () -> new IndustrialLadderBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ELEVATOR_PLATFORM = register("elevator_platform",
            () -> new ElevatorPlatformBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(5.0F, 16.0F).lightLevel(s -> 9).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ELEVATOR_CALL_BUTTON = register("elevator_call_button",
            () -> new ElevatorCallButtonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 10.0F).noOcclusion().lightLevel(s -> 11).sound(PALIMPSEST_DRY_METAL)));

    // v1.2.0 Living Megastructure: 3x3 Industrial Fabricator, Portable Safe Dome, Reactive Hazards & 3D Mineable Resource Veins!
    public static final DeferredBlock<Block> INDUSTRIAL_FABRICATOR = register("industrial_fabricator",
            () -> new IndustrialFabricatorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 10.0F).noOcclusion().lightLevel(s -> 8).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> PORTABLE_SAFE_DOME = register("portable_safe_dome",
            () -> new PortableSafeDomeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4.5F, 18.0F).noOcclusion().lightLevel(s -> 14).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> CRACKED_CATWALK_GRATE = register("cracked_catwalk_grate",
            () -> new CrackedCatwalkGrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 3.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SALVAGE_ALLOY_VEIN = register("salvage_alloy_vein",
            () -> new ResourceVeinBlock(ResourceVeinBlock.VeinKind.SALVAGE_ALLOY,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.6F, 8.0F).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ENERGIZED_CONDUIT_VEIN = register("energized_conduit_vein",
            () -> new ResourceVeinBlock(ResourceVeinBlock.VeinKind.ENERGIZED_CONDUIT,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4.0F, 10.0F).lightLevel(s -> 9).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> PRESSURIZED_BRASS_VEIN = register("pressurized_brass_vein",
            () -> new ResourceVeinBlock(ResourceVeinBlock.VeinKind.PRESSURIZED_BRASS,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.0F, 10.0F).lightLevel(s -> 5).requiresCorrectToolForDrops().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> QUANTUM_CRYSTAL_VEIN = register("quantum_crystal_vein",
            () -> new ResourceVeinBlock(ResourceVeinBlock.VeinKind.QUANTUM_CRYSTAL,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5.5F, 14.0F).lightLevel(s -> 12).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)));

    // v1.3.0 Varied Tiered Tech Storage Chests (5 distinct sizes, 3D shapes & capacities: 18 to 54 slots!)
    public static final DeferredBlock<Block> SCRAP_SUPPLY_CRATE = register("scrap_supply_crate",
            () -> new PalimpsestStorageBlock(PalimpsestStorageBlock.StorageTier.SCRAP_CRATE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 8.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> BRASS_LOCKBOX = register("brass_lockbox",
            () -> new PalimpsestStorageBlock(PalimpsestStorageBlock.StorageTier.BRASS_LOCKBOX,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.8F, 24.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> STEEL_STORAGE_LOCKER = register("steel_storage_locker",
            () -> new PalimpsestStorageBlock(PalimpsestStorageBlock.StorageTier.STEEL_LOCKER,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.5F, 32.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> TOHA_CARGO_VAULT = register("toha_cargo_vault",
            () -> new PalimpsestStorageBlock(PalimpsestStorageBlock.StorageTier.TOHA_VAULT,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(6.0F, 120.0F).noOcclusion().lightLevel(s -> 5).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> QUANTUM_ARCHIVE_CHEST = register("quantum_archive_chest",
            () -> new PalimpsestStorageBlock(PalimpsestStorageBlock.StorageTier.QUANTUM_ARCHIVE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(7.5F, 240.0F).noOcclusion().lightLevel(s -> 11).sound(PALIMPSEST_DRY_METAL)));

    // v1.3.0 Base Building, Safe Zone Demarcation & Cyber-Brutalist Interior Decor (13 Blocks!)
    public static final DeferredBlock<Block> SAFE_ZONE_PYLON = register("safe_zone_pylon",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.SAFE_ZONE_PYLON,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 12.0F).noOcclusion().lightLevel(s -> 13).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> BASE_SLEEPING_POD = register("base_sleeping_pod",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.BASE_SLEEPING_POD,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 12.0F).noOcclusion().lightLevel(s -> 9).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HOLO_MAP_TABLE = register("holo_map_table",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.HOLO_MAP_TABLE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(4.0F, 16.0F).noOcclusion().lightLevel(s -> 12).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> FLUORESCENT_TUBE_LAMP = register("fluorescent_tube_lamp",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.FLUORESCENT_TUBE_LAMP,
                    BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.5F, 4.0F).noOcclusion().lightLevel(s -> 15).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> AMBER_BEACON_LAMP = register("amber_beacon_lamp",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.AMBER_BEACON_LAMP,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.0F, 6.0F).noOcclusion().lightLevel(s -> 14).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> REINFORCED_GLASS_PANE = register("reinforced_glass_pane",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.REINFORCED_GLASS_PANE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(4.0F, 24.0F).noOcclusion().isViewBlocking((s, l, p) -> false).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> STEEL_WORK_DESK = register("steel_work_desk",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.STEEL_WORK_DESK,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 10.0F).noOcclusion().lightLevel(s -> 6).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> INDUSTRIAL_CHAIR = register("industrial_chair",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.INDUSTRIAL_CHAIR,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 8.0F).noOcclusion().sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ARMOR_DISPLAY_RACK = register("armor_display_rack",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.ARMOR_DISPLAY_RACK,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 10.0F).noOcclusion().lightLevel(s -> 7).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> WEAPON_WALL_MOUNT = register("weapon_wall_mount",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.WEAPON_WALL_MOUNT,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 8.0F).noOcclusion().lightLevel(s -> 5).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HYDROPONIC_PLANTER = register("hydroponic_planter",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.HYDROPONIC_PLANTER,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.0F, 8.0F).noOcclusion().lightLevel(s -> 10).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> SERVER_MONITOR_CONSOLE = register("server_monitor_console",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.SERVER_MONITOR_CONSOLE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.5F, 12.0F).noOcclusion().lightLevel(s -> 10).sound(PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HAZARD_FLOOR_TILE = register("hazard_floor_tile",
            () -> new BaseDecorBlock(BaseDecorBlock.DecorKind.HAZARD_FLOOR_TILE,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.5F, 12.0F).sound(PALIMPSEST_DRY_STONE)));

    private ModBlocks() {}

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> supplier) {
        DeferredBlock<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
