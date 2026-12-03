package com.palimpsest.block;

import com.palimpsest.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 80 Brand-New Biomechanical, Holographic, Infected & Era-Fossil Plants across all 14 PALIMPSEST Biomes!
 */
public final class ExpansionFloraBlocks {

    public static final Map<String, DeferredBlock<Block>> ALL = new LinkedHashMap<>();
    public static final List<DeferredBlock<Block>> BRUTALIST_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> HOLO_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> INFECTED_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> CLASSICAL_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> VICTORIAN_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> AQUATIC_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> VERTICAL_FLORA = new ArrayList<>();
    public static final List<DeferredBlock<Block>> EXOTIC_FLORA = new ArrayList<>();

    static {
        // 12 Brutalist & Service Shafts Plants
        addGroup(BRUTALIST_FLORA, MapColor.PLANT, new Object[][]{
                {"rust_fern", 0}, {"wire_moss", 3}, {"steel_lichen", 2}, {"oil_cap_mushroom", 7},
                {"slag_sprout", 8}, {"rebar_vine", 0}, {"vent_mold", 5}, {"scrap_thistle", 0},
                {"concrete_clover", 2}, {"static_grass", 6}, {"solder_bloom", 9}, {"dust_reed", 0}
        });
        // 12 Holographic Sector Plants
        addGroup(HOLO_FLORA, MapColor.COLOR_CYAN, new Object[][]{
                {"holo_fern", 11}, {"holo_lotus", 13}, {"pixel_orchid", 12}, {"scanline_reed", 10},
                {"prism_moss", 11}, {"wireframe_lily", 12}, {"photon_sprout", 13}, {"data_clover", 10},
                {"vector_grass", 9}, {"hologram_tulip", 12}, {"neon_mycelium", 11}, {"grid_blossom", 13}
        });
        // 14 Infected / Corrupted Glitch Plants
        addGroup(INFECTED_FLORA, MapColor.COLOR_MAGENTA, new Object[][]{
                {"infected_spore_pod", 10}, {"crimson_tendril_plant", 7}, {"glitch_weed", 11}, {"corrupted_blossom", 12},
                {"silicon_polyp", 9}, {"necrotic_fern", 4}, {"tumor_fungus", 10}, {"static_thorn", 8},
                {"viral_lotus", 12}, {"blight_reed", 6}, {"error_flower", 13}, {"flesh_moss", 5},
                {"mutant_stalk", 8}, {"parasite_bloom", 11}
        });
        // 8 Classical Ruins Plants
        addGroup(CLASSICAL_FLORA, MapColor.COLOR_GREEN, new Object[][]{
                {"marble_ivy", 3}, {"laurel_sprout", 4}, {"petrified_rose", 6}, {"golden_olive_shoot", 8},
                {"temple_fern", 3}, {"column_moss", 2}, {"amber_lily", 9}, {"statue_vine", 2}
        });
        // 8 Gothic Victorian Plants
        addGroup(VICTORIAN_FLORA, MapColor.GOLD, new Object[][]{
                {"soot_rose", 5}, {"brass_thorn", 4}, {"steam_fern", 6}, {"clockwork_ivy", 7},
                {"boiler_shroom", 9}, {"velvet_nightshade", 6}, {"amber_orchid", 10}, {"ash_bell", 5}
        });
        // 10 Aquatic Aqueducts & Conduit Jungle Plants
        addGroup(AQUATIC_FLORA, MapColor.COLOR_LIGHT_BLUE, new Object[][]{
                {"aqueduct_kelp", 8}, {"crystal_anemone", 12}, {"copper_reed", 5}, {"coolant_lily", 11},
                {"hydro_moss", 7}, {"biolum_seaweed", 13}, {"pipe_barnacle_bloom", 9}, {"condensate_fern", 7},
                {"aqua_lotus", 12}, {"silt_grass", 4}
        });
        // 8 Vertical Elevators & Labyrinth Stairs Plants
        addGroup(VERTICAL_FLORA, MapColor.COLOR_PURPLE, new Object[][]{
                {"cable_orchid", 9}, {"shaft_moss", 5}, {"void_bellflower", 11}, {"escher_fern", 7},
                {"gravity_bloom", 12}, {"echo_mushroom", 10}, {"chasm_vine", 4}, {"spiral_reed", 6}
        });
        // 8 Megadeck, Monolith, Tectonic Fissure & Abyssal Void Plants
        addGroup(EXOTIC_FLORA, MapColor.GOLD, new Object[][]{
                {"arc_grass", 11}, {"monolith_lichen", 6}, {"fissure_blossom", 10}, {"basalt_fern", 5},
                {"abyssal_star_flower", 13}, {"void_lotus", 12}, {"dark_crystal_sprout", 11}, {"quantum_poppy", 13}
        });
    }

    private ExpansionFloraBlocks() {}

    public static void init() {
        // Trigger static block registering all 80 plants
    }

    private static void addGroup(List<DeferredBlock<Block>> target, MapColor color, Object[][] defs) {
        for (Object[] d : defs) {
            String id = (String) d[0];
            int light = (Integer) d[1];
            DeferredBlock<Block> blk = ModBlocks.BLOCKS.register(id, () -> new ExpansionBlockBehaviors.PalimpsestFloraBlock(
                    light >= 9,
                    BlockBehaviour.Properties.of()
                            .mapColor(color)
                            .instabreak()
                            .noCollission()
                            .noOcclusion()
                            .lightLevel(s -> light)
                            .sound(light >= 10 ? SoundType.AMETHYST : SoundType.GRASS)
            ));
            ModItems.ITEMS.register(id, () -> new BlockItem(blk.get(), new Item.Properties()));
            ALL.put(id, blk);
            target.add(blk);
        }
    }

    public static Block pickForSector(com.palimpsest.worldgen.PalimpsestNoise.SectorType sec, int hash) {
        List<DeferredBlock<Block>> list = switch (sec) {
            case HOLOGRAPHIC_SECTOR -> HOLO_FLORA;
            case CORRUPTED_INFECTION -> INFECTED_FLORA;
            case CLASSICAL_RUINS -> CLASSICAL_FLORA;
            case GOTHIC_VICTORIAN -> VICTORIAN_FLORA;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> AQUATIC_FLORA;
            case VERTICAL_ELEVATORS, LABYRINTH_STAIRS -> VERTICAL_FLORA;
            case MEGADECK_EXPANSE, MONOLITH_FIELD, TECTONIC_FISSURE, ABYSSAL_VOID -> EXOTIC_FLORA;
            default -> BRUTALIST_FLORA;
        };
        return list.get(Math.floorMod(hash, list.size())).get();
    }
}
