package com.palimpsest.worldgen;

import com.palimpsest.block.ExpansionFloraBlocks;
import com.palimpsest.entity.ExpansionEntities;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.item.ExpansionArmorsAndTools;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

/**
 * Strict Per-Biome Exclusive Flora, Fauna & Armor Progression Material Registry!
 * Eliminates random global spawns — EVERY biome has its own dedicated flora slice & mob ecology.
 * (ONLY Builders & PathBuilders are allowed to appear globally across all 18 sectors!)
 */
public final class SectorEcologyRegistry {

    private SectorEcologyRegistry() {}

    /** Picks a plant strictly exclusive to the given Sector (zero cross-biome bleed!). */
    public static Block pickExclusiveFlora(PalimpsestNoise.SectorType sec, int hash) {
        List<DeferredBlock<Block>> pool = switch (sec) {
            case BRUTALIST_INDUSTRIAL -> ExpansionFloraBlocks.BRUTALIST_FLORA.subList(0, 6);
            case SERVICE_SHAFTS -> ExpansionFloraBlocks.BRUTALIST_FLORA.subList(6, 12);
            case HOLOGRAPHIC_SECTOR -> ExpansionFloraBlocks.HOLO_FLORA.subList(0, 8);
            case CYBER_MEGACITY -> ExpansionFloraBlocks.HOLO_FLORA.subList(8, 12);
            case CORRUPTED_INFECTION -> ExpansionFloraBlocks.INFECTED_FLORA;
            case CLASSICAL_RUINS -> ExpansionFloraBlocks.CLASSICAL_FLORA.subList(0, 5);
            case IVORY_CITADEL -> ExpansionFloraBlocks.CLASSICAL_FLORA.subList(5, 8);
            case GOTHIC_VICTORIAN -> ExpansionFloraBlocks.VICTORIAN_FLORA;
            case AQUATIC_AQUEDUCTS -> ExpansionFloraBlocks.AQUATIC_FLORA.subList(0, 6);
            case CONDUIT_JUNGLE -> ExpansionFloraBlocks.AQUATIC_FLORA.subList(6, 10);
            case VERTICAL_ELEVATORS -> ExpansionFloraBlocks.VERTICAL_FLORA.subList(0, 4);
            case LABYRINTH_STAIRS -> ExpansionFloraBlocks.VERTICAL_FLORA.subList(4, 8);
            case MEGADECK_EXPANSE -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(0, 1);
            case MONOLITH_FIELD -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(1, 2);
            case TECTONIC_FISSURE -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(2, 4);
            case BLACK_HORIZON -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(4, 6);
            case OBSIDIAN_EXPANSE -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(6, 7);
            case ABYSSAL_VOID -> ExpansionFloraBlocks.EXOTIC_FLORA.subList(7, 8);
        };
        return pool.get(Math.floorMod(hash, pool.size())).get();
    }

    /** Exclusive passive fauna strictly native to each of the 18 sectors! */
    public static EntityType<? extends Mob> pickExclusivePassive(PalimpsestNoise.SectorType sec, RandomSource rand) {
        return switch (sec) {
            case BRUTALIST_INDUSTRIAL -> ModEntities.MAINTENANCE_DRONE.get();
            case SERVICE_SHAFTS -> ExpansionEntities.VENT_CRAWLER.get();
            case CLASSICAL_RUINS -> ModEntities.QUANTUM_MOTH.get();
            case IVORY_CITADEL -> ExpansionEntities.MEMORY_ORB.get();
            case GOTHIC_VICTORIAN -> ModEntities.WORKER_AUTOMATON.get();
            case AQUATIC_AQUEDUCTS -> ModEntities.BIOLUM_RAY.get();
            case CONDUIT_JUNGLE -> rand.nextBoolean() ? ExpansionEntities.CONDUIT_STRIDER.get() : ExpansionEntities.PIPE_SLUG.get();
            case VERTICAL_ELEVATORS -> ModEntities.CABLE_EEL.get();
            case LABYRINTH_STAIRS -> ModEntities.SILICON_BEETLE.get();
            case HOLOGRAPHIC_SECTOR -> rand.nextBoolean() ? ExpansionEntities.HOLO_WISP.get() : ExpansionEntities.DATA_JELLY.get();
            case CYBER_MEGACITY -> ExpansionEntities.MICRO_WELDER.get();
            case CORRUPTED_INFECTION -> ExpansionEntities.SPORE_DRIFTER.get();
            case MEGADECK_EXPANSE, MONOLITH_FIELD -> ExpansionEntities.ALLOY_CRAB.get();
            case TECTONIC_FISSURE, BLACK_HORIZON -> ExpansionEntities.SHAFT_OWL.get();
            case OBSIDIAN_EXPANSE, ABYSSAL_VOID -> ExpansionEntities.MEMORY_ORB.get();
        };
    }

    /** Exclusive hostile defense roster strictly native to each of the 18 sectors! */
    public static EntityType<? extends Mob> pickExclusiveHostile(PalimpsestNoise.SectorType sec, RandomSource rand) {
        return switch (sec) {
            case BRUTALIST_INDUSTRIAL -> rand.nextBoolean() ? ModEntities.SAFEGUARD_EXTERMINATOR.get() : ExpansionEntities.SAFEGUARD_ENFORCER.get();
            case SERVICE_SHAFTS -> rand.nextBoolean() ? ExpansionEntities.DUCT_LEECH.get() : ExpansionEntities.SAFEGUARD_HOUND.get();
            case CLASSICAL_RUINS -> ModEntities.STONE_SENTINEL.get();
            case IVORY_CITADEL -> rand.nextBoolean() ? ExpansionEntities.MARBLE_ARCHER.get() : ModEntities.CHORUS_OBELISK.get();
            case GOTHIC_VICTORIAN -> rand.nextBoolean() ? ModEntities.STEAM_AUTOMATON.get() : ExpansionEntities.BOILER_JUGGERNAUT.get();
            case AQUATIC_AQUEDUCTS -> rand.nextBoolean() ? ModEntities.AQUEDUCT_STALKER.get() : ModEntities.ABYSSAL_MEDUSA.get();
            case CONDUIT_JUNGLE -> ModEntities.PIPE_CRAWLER.get();
            case VERTICAL_ELEVATORS -> rand.nextBoolean() ? ExpansionEntities.SAFEGUARD_INTERCEPTOR.get() : ModEntities.GRAV_TURRET.get();
            case LABYRINTH_STAIRS -> rand.nextBoolean() ? ModEntities.SILICON_LIFE.get() : ExpansionEntities.SILICON_WEAVER.get();
            case MEGADECK_EXPANSE -> ExpansionEntities.MEGADECK_STRIDER.get();
            case MONOLITH_FIELD -> rand.nextBoolean() ? ExpansionEntities.MONOLITH_WARDEN.get() : ModEntities.SILICON_HARVESTER.get();
            case TECTONIC_FISSURE -> rand.nextBoolean() ? ExpansionEntities.FISSURE_GOLEM.get() : ExpansionEntities.SILICON_BRUTE.get();
            case HOLOGRAPHIC_SECTOR -> rand.nextBoolean() ? ExpansionEntities.HOLO_MIMIC.get() : ExpansionEntities.HOLO_SENTINEL.get();
            case CORRUPTED_INFECTION -> switch (rand.nextInt(4)) {
                case 0 -> ExpansionEntities.INFECTED_HUSK.get();
                case 1 -> ExpansionEntities.GLITCH_PHANTOM.get();
                case 2 -> ExpansionEntities.CORRUPTED_DRONE.get();
                default -> ExpansionEntities.SILICON_ASSASSIN.get();
            };
            case CYBER_MEGACITY -> rand.nextBoolean() ? ExpansionEntities.SAFEGUARD_SNIPER.get() : ExpansionEntities.SAFEGUARD_ENFORCER.get();
            case BLACK_HORIZON -> rand.nextBoolean() ? ExpansionEntities.ABYSSAL_LEECH.get() : ExpansionEntities.SILICON_STALKER.get();
            case OBSIDIAN_EXPANSE -> rand.nextBoolean() ? ExpansionEntities.MONOLITH_WARDEN.get() : ExpansionEntities.SAFEGUARD_SNIPER.get();
            case ABYSSAL_VOID -> rand.nextBoolean() ? ModEntities.ENERGY_WRAITH.get() : ExpansionEntities.ABYSSAL_LEECH.get();
        };
    }

    /** Returns the exclusive Sector Armor Progression Material dropped in POIs & mobs of this biome! */
    public static Item getSectorMaterial(PalimpsestNoise.SectorType sec) {
        return switch (sec) {
            case BRUTALIST_INDUSTRIAL -> ExpansionArmorsAndTools.MAT_BRUTALIST_ALLOY.get();
            case SERVICE_SHAFTS -> ExpansionArmorsAndTools.MAT_FISHER_MESH.get();
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> ExpansionArmorsAndTools.MAT_HYDRAULIC_PLATE.get();
            case GOTHIC_VICTORIAN -> ExpansionArmorsAndTools.MAT_PRESSURIZED_BRONZE.get();
            case CLASSICAL_RUINS, IVORY_CITADEL -> ExpansionArmorsAndTools.MAT_QUANTUM_MARBLE.get();
            case CYBER_MEGACITY -> ExpansionArmorsAndTools.MAT_MEGACITY_FIBER.get();
            case HOLOGRAPHIC_SECTOR -> ExpansionArmorsAndTools.MAT_HOLO_PRISM.get();
            case MEGADECK_EXPANSE -> ExpansionArmorsAndTools.MAT_TOHA_CORE.get();
            case TECTONIC_FISSURE, MONOLITH_FIELD -> ExpansionArmorsAndTools.MAT_TECTONIC_SLATE.get();
            case CORRUPTED_INFECTION -> ExpansionArmorsAndTools.MAT_SILICON_CHITIN.get();
            case VERTICAL_ELEVATORS, LABYRINTH_STAIRS -> ExpansionArmorsAndTools.MAT_SAFEGUARD_FRAME.get();
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> ExpansionArmorsAndTools.MAT_HORIZON_MATTER.get();
        };
    }
}
