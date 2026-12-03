package com.palimpsest.block;

import com.palimpsest.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 90 Brand-New Architectural, Holographic, Infected/Glitch & BLAME! Functional Blocks!
 * Registered directly into ModBlocks.BLOCKS & ModItems.ITEMS when ExpansionBlocks.init() is invoked.
 */
public final class ExpansionBlocks {

    public static final Map<String, DeferredBlock<Block>> ALL = new LinkedHashMap<>();

    // --- 15 HOLOGRAPHIC SECTOR & SAFE ZONE BLOCKS (including FAKE non-collidable trap floors!) ---
    public static final DeferredBlock<Block> HOLO_SOLID_FLOOR = reg("holo_solid_floor",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.5F, 8.0F).lightLevel(s -> 9).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_FAKE_FLOOR = reg("holo_fake_floor",
            () -> new ExpansionBlockBehaviors.HoloIllusionBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.5F, 4.0F).noOcclusion().noCollission().lightLevel(s -> 9).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_SOLID_BRIDGE = reg("holo_solid_bridge",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.5F, 8.0F).lightLevel(s -> 10).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_FAKE_BRIDGE = reg("holo_fake_bridge",
            () -> new ExpansionBlockBehaviors.HoloIllusionBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5F, 4.0F).noOcclusion().noCollission().lightLevel(s -> 10).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_SAFE_BARRIER = reg("holo_safe_barrier",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(-1.0F, 3600000.0F).noOcclusion().lightLevel(s -> 11).sound(SoundType.AMETHYST)));
    public static final DeferredBlock<Block> HOLO_GRID_WALL = reg("holo_grid_wall",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 6.0F).noOcclusion().lightLevel(s -> 8).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_PILLAR = reg("holo_pillar",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 9.0F).lightLevel(s -> 12).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_STAIRS_BLOCK = reg("holo_stairs_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.5F, 8.0F).lightLevel(s -> 9).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_DATA_PANEL = reg("holo_data_panel",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.5F, 7.0F).lightLevel(s -> 13).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_WARNING_STRIP = reg("holo_warning_strip",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 7.0F).lightLevel(s -> 11).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_EMITTER_BASE = reg("holo_emitter_base",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 14.0F).lightLevel(s -> 10).sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HOLO_GLASS_PANE = reg("holo_glass_pane",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 6.0F).noOcclusion().lightLevel(s -> 7).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_PHASE_GRATE = reg("holo_phase_grate",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.5F, 7.0F).noOcclusion().lightLevel(s -> 9).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> HOLO_BEACON_NODE = reg("holo_beacon_node",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.5F, 12.0F).lightLevel(s -> 15).sound(SoundType.AMETHYST)));
    public static final DeferredBlock<Block> HOLO_DECOY_PROJECTOR_BLOCK = reg("holo_decoy_projector_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 10.0F).lightLevel(s -> 12).sound(ModBlocks.PALIMPSEST_DRY_METAL)));

    // --- 18 INFECTED / CORRUPTED GLITCH BIOME BLOCKS (Acoustic SILICON_BIOMECH & ARMORED_GLASS!) ---
    public static final DeferredBlock<Block> INFECTED_CONCRETE = regSolid("infected_concrete", MapColor.CRIMSON_NYLIUM, 3.8F, 0, com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH);
    public static final DeferredBlock<Block> INFECTED_STEEL = regSolid("infected_steel", MapColor.COLOR_PURPLE, 4.8F, 3, com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL);
    public static final DeferredBlock<Block> INFECTED_BIOMASS = regSolid("infected_biomass", MapColor.COLOR_RED, 2.6F, 5, com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH);
    public static final DeferredBlock<Block> INFECTED_CYST = regSolid("infected_cyst", MapColor.COLOR_MAGENTA, 2.0F, 13, com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH);
    public static final DeferredBlock<Block> INFECTED_TENDRIL_BLOCK = regSolid("infected_tendril_block", MapColor.NETHER, 2.8F, 4, com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH);
    public static final DeferredBlock<Block> INFECTED_GRATE = reg("infected_grate",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(3.0F, 6.0F).noOcclusion().lightLevel(s -> 3).sound(com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL)));
    public static final DeferredBlock<Block> INFECTED_MEMBRANE = reg("infected_membrane",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.8F, 4.0F).noOcclusion().lightLevel(s -> 6).sound(com.palimpsest.sound.PalimpsestSoundTypes.SILICON_BIOMECH)));
    public static final DeferredBlock<Block> INFECTED_BONE_PLATE = regSolid("infected_bone_plate", MapColor.SAND, 4.2F, 0, SoundType.BONE_BLOCK);
    public static final DeferredBlock<Block> GLITCH_MATRIX_BLOCK = regSolid("glitch_matrix_block", MapColor.COLOR_MAGENTA, 4.5F, 12, SoundType.AMETHYST);
    public static final DeferredBlock<Block> GLITCH_WIREFRAME = reg("glitch_wireframe",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(3.0F, 8.0F).noOcclusion().lightLevel(s -> 11).sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> GLITCH_STATIC_BLOCK = regSolid("glitch_static_block", MapColor.COLOR_BLACK, 4.0F, 7, SoundType.GLASS);
    public static final DeferredBlock<Block> GLITCH_VOID_TILE = reg("glitch_void_tile",
            () -> new ExpansionBlockBehaviors.HoloIllusionBlock(true, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(2.0F, 5.0F).noOcclusion().noCollission().lightLevel(s -> 8).sound(SoundType.AMETHYST)));
    public static final DeferredBlock<Block> GLITCH_FRAGMENT_PANEL = regSolid("glitch_fragment_panel", MapColor.COLOR_PURPLE, 4.2F, 5, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> GLITCH_DATA_LEAK = regSolid("glitch_data_leak", MapColor.COLOR_CYAN, 3.0F, 14, SoundType.AMETHYST);
    public static final DeferredBlock<Block> CORRUPTED_MARBLE = regSolid("corrupted_marble", MapColor.TERRACOTTA_PINK, 3.5F, 2, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> CORRUPTED_GEARWORK = regSolid("corrupted_gearwork", MapColor.TERRACOTTA_PURPLE, 4.5F, 4, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> CORRUPTED_PIPE = regSolid("corrupted_pipe", MapColor.COLOR_RED, 4.0F, 3, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> SILICON_ASSIMILATION_POD = reg("silicon_assimilation_pod",
            () -> new ExpansionBlockBehaviors.SiliconAssimilationPodBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(3.5F, 10.0F).lightLevel(s -> 12).sound(SoundType.WART_BLOCK)));

    // --- 7 BLAME! MANGA INNOVATION FUNCTIONAL BLOCKS ---
    public static final DeferredBlock<Block> TOHA_GRAVITY_FURNACE = reg("toha_gravity_furnace",
            () -> new ExpansionBlockBehaviors.TohaGravityFurnaceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(8.0F, 30.0F).lightLevel(s -> 15).sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> ZERO_G_CORRIDOR_BLOCK = reg("zero_g_corridor_block",
            () -> new ExpansionBlockBehaviors.ZeroGCorridorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0F, 16.0F).lightLevel(s -> 13).sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SAFEGUARD_DOWNLOAD_CRYSTAL = reg("safeguard_download_crystal",
            () -> new ExpansionBlockBehaviors.SafeguardDownloadCrystalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(6.0F, 20.0F).lightLevel(s -> 15).sound(SoundType.AMETHYST)));
    public static final DeferredBlock<Block> BUILDER_SCHEMATIC_BEACON = reg("builder_schematic_beacon",
            () -> new ExpansionBlockBehaviors.BuilderSchematicBeaconBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(5.0F, 18.0F).lightLevel(s -> 14).sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> GRAVITY_ANCHOR_PLATE = regSolid("gravity_anchor_plate", MapColor.METAL, 6.0F, 6, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> NET_RELAY_PYLON = regSolid("net_relay_pylon", MapColor.COLOR_CYAN, 5.5F, 12, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> ELECTRO_FISHER_BARRIER = reg("electro_fisher_barrier",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(6.0F, 20.0F).noOcclusion().lightLevel(s -> 12).sound(SoundType.GLASS)));

    // --- 50 ARCHITECTURAL, INDUSTRIAL, ERA & MACHINERY BLOCKS (DENSIFYING ALL 14 BIOMES!) ---
    public static final DeferredBlock<Block> REINFORCED_CONCRETE_SLAB_BLOCK = regSolid("reinforced_concrete_slab_block", MapColor.COLOR_LIGHT_GRAY, 4.0F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> RIBBED_CONCRETE = regSolid("ribbed_concrete", MapColor.COLOR_GRAY, 3.8F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> STAINED_CONCRETE = regSolid("stained_concrete", MapColor.COLOR_GRAY, 3.6F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> FRACTURED_CONCRETE = regSolid("fractured_concrete", MapColor.STONE, 3.2F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> BOLTED_STEEL_PLATE = regSolid("bolted_steel_plate", MapColor.METAL, 5.2F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> RIVETED_HULL = regSolid("riveted_hull", MapColor.COLOR_BLACK, 5.5F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> HAZARD_STRIPE_STEEL = regSolid("hazard_stripe_steel", MapColor.COLOR_YELLOW, 4.5F, 2, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> DARK_ALLOY_BEAM = reg3D("dark_alloy_beam", MapColor.COLOR_BLACK, 5.5F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> GALVANIZED_DECK = regSolid("galvanized_deck", MapColor.COLOR_LIGHT_GRAY, 4.2F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> CATWALK_MESH = reg("catwalk_mesh",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 7.0F).noOcclusion().sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> HEAVY_VENT_GRILLE = reg3D("heavy_vent_grille", MapColor.COLOR_GRAY, 4.0F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> INTAKE_TURBINE_BLOCK = reg3D("intake_turbine_block", MapColor.METAL, 5.0F, 3, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> PRESSURE_BULKHEAD = regSolid("pressure_bulkhead", MapColor.COLOR_BLACK, 6.0F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> REINFORCED_GLASS_BLOCK = reg("reinforced_glass_block",
            () -> new ExpansionBlockBehaviors.HoloBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0F, 12.0F).noOcclusion().sound(SoundType.GLASS)));
    public static final DeferredBlock<Block> AMBER_WARNING_LIGHT = reg3D("amber_warning_light", MapColor.GOLD, 3.0F, 14, SoundType.GLASS);
    public static final DeferredBlock<Block> RED_ALERT_STROBE = reg3D("red_alert_strobe", MapColor.COLOR_RED, 3.0F, 14, SoundType.GLASS);
    public static final DeferredBlock<Block> CYAN_STRIP_LIGHT = reg3D("cyan_strip_light", MapColor.COLOR_CYAN, 2.8F, 15, SoundType.GLASS);
    public static final DeferredBlock<Block> COOL_FLUORESCENT_PANEL = reg3D("cool_fluorescent_panel", MapColor.SNOW, 2.5F, 15, SoundType.GLASS);
    public static final DeferredBlock<Block> SERVER_RACK_ACTIVE = reg3D("server_rack_active", MapColor.COLOR_BLACK, 4.5F, 9, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> SERVER_RACK_DEAD = reg3D("server_rack_dead", MapColor.COLOR_BLACK, 4.5F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> CAPACITOR_BANK = reg3D("capacitor_bank", MapColor.COLOR_CYAN, 5.0F, 10, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> TRANSFORMER_COIL = reg3D("transformer_coil", MapColor.GOLD, 5.0F, 8, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> COOLING_FIN_BLOCK = reg3D("cooling_fin_block", MapColor.COLOR_LIGHT_GRAY, 4.2F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> HYDRAULIC_PISTON_CASING = reg3D("hydraulic_piston_casing", MapColor.TERRACOTTA_GRAY, 5.0F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> COPPER_PIPE_BUNDLE = reg3D("copper_pipe_bundle", MapColor.COLOR_ORANGE, 4.0F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> INSULATED_DUCT = reg3D("insulated_duct", MapColor.COLOR_GRAY, 3.6F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> SEWAGE_GRATE = reg("sewage_grate",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GREEN).strength(3.0F, 6.0F).noOcclusion().sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> OIL_STAINED_PLATE = regSolid("oil_stained_plate", MapColor.COLOR_BLACK, 4.2F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> CABLE_TRAY_BLOCK = reg3D("cable_tray_block", MapColor.COLOR_GRAY, 3.5F, 2, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> FIBER_OPTIC_CONDUIT = reg3D("fiber_optic_conduit", MapColor.COLOR_CYAN, 3.2F, 12, SoundType.GLASS);
    public static final DeferredBlock<Block> BRASS_PIPE_CASING = reg3D("brass_pipe_casing", MapColor.GOLD, 4.5F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> VICTORIAN_IRONWORK = reg("victorian_ironwork",
            () -> new CutoutStructureBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4.0F, 9.0F).noOcclusion().sound(ModBlocks.PALIMPSEST_DRY_METAL)));
    public static final DeferredBlock<Block> SOOT_BRICK = regSolid("soot_brick", MapColor.COLOR_BLACK, 3.8F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> COPPER_BOILER_PLATE = regSolid("copper_boiler_plate", MapColor.TERRACOTTA_ORANGE, 4.8F, 2, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> CLOCKWORK_PANEL = regSolid("clockwork_panel", MapColor.GOLD, 4.5F, 5, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> FLUTED_MARBLE_COLUMN = reg3D("fluted_marble_column", MapColor.QUARTZ, 3.5F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> CRACKED_MARBLE_TILE = regSolid("cracked_marble_tile", MapColor.QUARTZ, 3.0F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> GILDED_FRIEZE = regSolid("gilded_frieze", MapColor.GOLD, 3.8F, 5, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> ANCIENT_MOSAIC = regSolid("ancient_mosaic", MapColor.SAND, 3.2F, 3, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> TECTONIC_BASALT_STEEL = regSolid("tectonic_basalt_steel", MapColor.DEEPSLATE, 5.2F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> FISSURE_ORE_VEIN = regSolid("fissure_ore_vein", MapColor.GOLD, 4.8F, 8, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> STRATA_SHALE = regSolid("strata_shale", MapColor.COLOR_GRAY, 3.5F, 0, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> MONOLITH_CORE_STONE = regSolid("monolith_core_stone", MapColor.STONE, 5.5F, 2, ModBlocks.PALIMPSEST_DRY_STONE);
    public static final DeferredBlock<Block> MONOLITH_SEAM_PLATE = regSolid("monolith_seam_plate", MapColor.COLOR_LIGHT_GRAY, 5.0F, 4, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> MEGADECK_PANEL = regSolid("megadeck_panel", MapColor.COLOR_LIGHT_GRAY, 4.8F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> MEGADECK_CAPACITOR_TILE = regSolid("megadeck_capacitor_tile", MapColor.COLOR_CYAN, 4.8F, 11, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> ABYSSAL_OBSIDIAN_ALLOY = regSolid("abyssal_obsidian_alloy", MapColor.COLOR_BLACK, 6.5F, 2, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> ABYSSAL_STARLIGHT_NODE = reg3D("abyssal_starlight_node", MapColor.GOLD, 5.0F, 14, SoundType.AMETHYST);
    public static final DeferredBlock<Block> SERVICE_HATCH_PANEL = regSolid("service_hatch_panel", MapColor.COLOR_GRAY, 4.2F, 0, ModBlocks.PALIMPSEST_DRY_METAL);
    public static final DeferredBlock<Block> MAINTENANCE_CONSOLE = reg3D("maintenance_console", MapColor.COLOR_CYAN, 4.0F, 9, ModBlocks.PALIMPSEST_DRY_METAL);

    private ExpansionBlocks() {}

    public static void init() {
        // Trigger static field initialization
    }

    private static DeferredBlock<Block> regSolid(String id, MapColor color, float strength, int light, SoundType sound) {
        return reg(id, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(color).strength(strength, strength * 2.2F)
                .lightLevel(s -> light).sound(sound)));
    }

    /** v1.1.2 Non-occluding 3D sculpted machine/pipe/beam/console/light block (zero face-culling holes under Sodium/Iris!). */
    private static DeferredBlock<Block> reg3D(String id, MapColor color, float strength, int light, SoundType sound) {
        return reg(id, () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(color).strength(strength, strength * 2.2F)
                .noOcclusion().lightLevel(s -> light).sound(sound)));
    }

    private static DeferredBlock<Block> reg(String id, Supplier<Block> sup) {
        DeferredBlock<Block> b = ModBlocks.BLOCKS.register(id, sup);
        ModItems.ITEMS.register(id, () -> new BlockItem(b.get(), new Item.Properties()));
        ALL.put(id, b);
        return b;
    }
}
