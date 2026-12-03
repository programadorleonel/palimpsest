package com.palimpsest.item;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.entity.ModEntities;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PalimpsestMod.MOD_ID);

    // 11 Animated 3D GeckoLib Weapons & Traversal Gear
    public static final DeferredItem<GravitationalBeamEmitterItem> GRAVITATIONAL_BEAM_EMITTER = ITEMS.register(
            "gravitational_beam_emitter", () -> new GravitationalBeamEmitterItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<GbeMk2Item> GBE_MK2 = ITEMS.register(
            "gbe_mk2", () -> new GbeMk2Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<ElectroRifleItem> ELECTRO_RIFLE = ITEMS.register(
            "electro_rifle", () -> new ElectroRifleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<PlasmaCutterItem> PLASMA_CUTTER = ITEMS.register(
            "plasma_cutter", () -> new PlasmaCutterItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<SteamPilebunkerItem> STEAM_PILEBUNKER = ITEMS.register(
            "steam_pilebunker", () -> new SteamPilebunkerItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<ResonanceCannonItem> RESONANCE_CANNON = ITEMS.register(
            "resonance_cannon", () -> new ResonanceCannonItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<PhaseBladeItem> PHASE_BLADE = ITEMS.register(
            "phase_blade", () -> new PhaseBladeItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<AqueductHarpoonItem> AQUEDUCT_HARPOON = ITEMS.register(
            "aqueduct_harpoon", () -> new AqueductHarpoonItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<KineticPhaseShieldItem> KINETIC_PHASE_SHIELD = ITEMS.register(
            "kinetic_phase_shield", () -> new KineticPhaseShieldItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<GrapplingHookItem> GRAPPLING_HOOK = ITEMS.register(
            "grappling_hook", () -> new GrapplingHookItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<SiliconShardRifleItem> SILICON_SHARD_RIFLE = ITEMS.register(
            "silicon_shard_rifle", () -> new SiliconShardRifleItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Survival Tools, 5-Tier Tech Jackhammers (v1.3.0) & Exosuit 4-Piece Armor
    public static final DeferredItem<PalimpsestMiscItems.PlasmaDrillItem> PLASMA_DRILL = ITEMS.register(
            "plasma_drill", () -> new PalimpsestMiscItems.PlasmaDrillItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<PalimpsestJackhammerItem> SCRAP_JACKHAMMER = ITEMS.register(
            "scrap_jackhammer", () -> new PalimpsestJackhammerItem(PalimpsestJackhammerItem.DrillTier.SCRAP_MK1, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<PalimpsestJackhammerItem> HYDRAULIC_JACKHAMMER = ITEMS.register(
            "hydraulic_jackhammer", () -> new PalimpsestJackhammerItem(PalimpsestJackhammerItem.DrillTier.HYDRAULIC_MK2, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<PalimpsestJackhammerItem> PLASMA_JACKHAMMER = ITEMS.register(
            "plasma_jackhammer", () -> new PalimpsestJackhammerItem(PalimpsestJackhammerItem.DrillTier.PLASMA_MK3, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<PalimpsestJackhammerItem> SONIC_BREAKER_DRILL = ITEMS.register(
            "sonic_breaker_drill", () -> new PalimpsestJackhammerItem(PalimpsestJackhammerItem.DrillTier.SONIC_MK4, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<PalimpsestJackhammerItem> GRAVITON_EXCAVATOR = ITEMS.register(
            "graviton_excavator", () -> new PalimpsestJackhammerItem(PalimpsestJackhammerItem.DrillTier.GRAVITON_MK5, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<PalimpsestMiscItems.TacticalFlashlightItem> TACTICAL_FLASHLIGHT = ITEMS.register(
            "tactical_flashlight", () -> new PalimpsestMiscItems.TacticalFlashlightItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<ArmorItem> EXOSUIT_HELMET = ITEMS.register("exosuit_helmet",
            () -> new ArmorItem(ModArmorMaterials.PALIMPSEST_EXOSUIT, ArmorItem.Type.HELMET, new Item.Properties().durability(680).rarity(Rarity.EPIC)));
    public static final DeferredItem<ArmorItem> EXOSUIT_CHESTPLATE = ITEMS.register("exosuit_chestplate",
            () -> new ArmorItem(ModArmorMaterials.PALIMPSEST_EXOSUIT, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(920).rarity(Rarity.EPIC)));
    public static final DeferredItem<ArmorItem> EXOSUIT_LEGGINGS = ITEMS.register("exosuit_leggings",
            () -> new ArmorItem(ModArmorMaterials.PALIMPSEST_EXOSUIT, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(840).rarity(Rarity.EPIC)));
    public static final DeferredItem<ArmorItem> EXOSUIT_BOOTS = ITEMS.register("exosuit_boots",
            () -> new ArmorItem(ModArmorMaterials.PALIMPSEST_EXOSUIT, ArmorItem.Type.BOOTS, new Item.Properties().durability(720).rarity(Rarity.EPIC)));

    // Survival Foods, Canteen & Medical Gear
    public static final DeferredItem<PalimpsestMiscItems.RationBarItem> RATION_BAR = ITEMS.register(
            "ration_bar", () -> new PalimpsestMiscItems.RationBarItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<PalimpsestMiscItems.SurvivalFoodItem> EDIBLE_BIOLUM_MUSHROOM = ITEMS.register(
            "edible_biolum_mushroom", () -> new PalimpsestMiscItems.SurvivalFoodItem(new Item.Properties().stacksTo(32),
                    PalimpsestMiscItems.biolumMushroomFood(), "Fungo bioluminescente colhido nas vigas. Concede Visão Noturna."));
    public static final DeferredItem<PalimpsestMiscItems.SurvivalFoodItem> PURIFIED_ALGAE = ITEMS.register(
            "purified_algae", () -> new PalimpsestMiscItems.SurvivalFoodItem(new Item.Properties().stacksTo(32),
                    PalimpsestMiscItems.purifiedAlgaeFood(), "Algas cristalizadas purificadas dos Aquedutos. Concede Respiração Aquática."));
    public static final DeferredItem<PalimpsestMiscItems.SurvivalFoodItem> RUIN_SPROUT_SALAD = ITEMS.register(
            "ruin_sprout_salad", () -> new PalimpsestMiscItems.SurvivalFoodItem(new Item.Properties().stacksTo(16),
                    PalimpsestMiscItems.ruinSproutSaladFood(), "Salada de brotos clássicos com regeneração natural e velocidade."));
    public static final DeferredItem<PalimpsestMiscItems.SurvivalFoodItem> SYNTHETIC_STEW = ITEMS.register(
            "synthetic_stew", () -> new PalimpsestMiscItems.SurvivalFoodItem(new Item.Properties().stacksTo(16),
                    PalimpsestMiscItems.syntheticStewFood(), "Ensopado sintético nutritivo de longa duração (+Absorção)."));
    public static final DeferredItem<PalimpsestMiscItems.SurvivalFoodItem> BIOSYNTH_MEAT = ITEMS.register(
            "biosynth_meat", () -> new PalimpsestMiscItems.SurvivalFoodItem(new Item.Properties().stacksTo(32),
                    PalimpsestMiscItems.bioSynthMeatFood(), "Tecido bio-sintético comestível obtido da fauna da Megaestrutura."));
    public static final DeferredItem<PalimpsestMiscItems.CondensedCanteenItem> CONDENSED_CANTEEN = ITEMS.register(
            "condensed_canteen", () -> new PalimpsestMiscItems.CondensedCanteenItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<PalimpsestMiscItems.MedInjectorItem> MED_INJECTOR = ITEMS.register(
            "med_injector", () -> new PalimpsestMiscItems.MedInjectorItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));

    // Salvage Crafting Materials
    public static final DeferredItem<PalimpsestMiscItems.SalvageMaterialItem> STRUCTURAL_SCRAP = ITEMS.register(
            "structural_scrap", () -> new PalimpsestMiscItems.SalvageMaterialItem(new Item.Properties(), "Sucata de aço brutalista recuperada da Megaestrutura."));
    public static final DeferredItem<PalimpsestMiscItems.SalvageMaterialItem> BRASS_ALLOY = ITEMS.register(
            "brass_alloy", () -> new PalimpsestMiscItems.SalvageMaterialItem(new Item.Properties(), "Liga de latão pressurizado de engrenagens vitorianas."));
    public static final DeferredItem<PalimpsestMiscItems.SalvageMaterialItem> DATA_CONDUCTOR = ITEMS.register(
            "data_conductor", () -> new PalimpsestMiscItems.SalvageMaterialItem(new Item.Properties().rarity(Rarity.UNCOMMON), "Cabo supercondutor de dados da Rede (2089)."));
    public static final DeferredItem<PalimpsestMiscItems.SalvageMaterialItem> QUANTUM_CORE = ITEMS.register(
            "quantum_core", () -> new PalimpsestMiscItems.SalvageMaterialItem(new Item.Properties().rarity(Rarity.RARE), "Núcleo quântico condensado de chefes e reatores."));

    // Biome Teleporter, Permanent Soulbound Traversal Harness, Signal Locator, Energy & Progression Relics
    public static final DeferredItem<SectorTranslocatorItem> SECTOR_TRANSLOCATOR = ITEMS.register(
            "sector_translocator", () -> new SectorTranslocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<GravHarnessItem> GRAV_HARNESS = ITEMS.register(
            "grav_harness", () -> new GravHarnessItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<SignalLocatorItem> SIGNAL_LOCATOR = ITEMS.register(
            "signal_locator", () -> new SignalLocatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<PalimpsestMiscItems.EnergyCellItem> ENERGY_CELL = ITEMS.register(
            "energy_cell", () -> new PalimpsestMiscItems.EnergyCellItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<PalimpsestMiscItems.MemoryShardItem> MEMORY_SHARD = ITEMS.register(
            "memory_shard", () -> new PalimpsestMiscItems.MemoryShardItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<PalimpsestMiscItems.GeneInjectorItem> GENE_INJECTOR = ITEMS.register(
            "gene_injector", () -> new PalimpsestMiscItems.GeneInjectorItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<PalimpsestMiscItems.BossRelicItem> CLASSICAL_SEAL = ITEMS.register(
            "classical_seal", () -> new PalimpsestMiscItems.BossRelicItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), "Memória de Mnemosyne — Alexandria Silenciada."));
    public static final DeferredItem<PalimpsestMiscItems.BossRelicItem> VICTORIAN_CORE = ITEMS.register(
            "victorian_core", () -> new PalimpsestMiscItems.BossRelicItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), "Núcleo da Máquina-Mãe — O Vapor Finalmente Parou."));
    public static final DeferredItem<PalimpsestMiscItems.BossRelicItem> AQUATIC_PEARL = ITEMS.register(
            "aquatic_pearl", () -> new PalimpsestMiscItems.BossRelicItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), "Núcleo do Leviathan do Duto — Abismo Silenciado."));

    // Spawn Eggs — Sector Defenses & Builders (7)
    public static final DeferredItem<DeferredSpawnEggItem> SAFEGUARD_SPAWN_EGG = ITEMS.register("safeguard_exterminator_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SAFEGUARD_EXTERMINATOR, 0xD8DCE0, 0x8B2020, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STONE_SENTINEL_SPAWN_EGG = ITEMS.register("stone_sentinel_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.STONE_SENTINEL, 0xD4CFC2, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> STEAM_AUTOMATON_SPAWN_EGG = ITEMS.register("steam_automaton_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.STEAM_AUTOMATON, 0x4A3A2C, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ENERGY_WRAITH_SPAWN_EGG = ITEMS.register("energy_wraith_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ENERGY_WRAITH, 0x0B0E14, 0x5CE0FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> AQUEDUCT_STALKER_SPAWN_EGG = ITEMS.register("aqueduct_stalker_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.AQUEDUCT_STALKER, 0x1E2E34, 0x4CE8D0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SILICON_LIFE_SPAWN_EGG = ITEMS.register("silicon_life_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SILICON_LIFE, 0x241B1E, 0xC85A26, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BUILDER_SPAWN_EGG = ITEMS.register("builder_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BUILDER, 0x3A3F45, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PATH_BUILDER_SPAWN_EGG = ITEMS.register("path_builder_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.PATH_BUILDER, 0x2F3640, 0x5CE6FF, new Item.Properties()));

    // Spawn Eggs — 5 Non-Humanoid Biomechanical Entities!
    public static final DeferredItem<DeferredSpawnEggItem> GRAV_TURRET_SPAWN_EGG = ITEMS.register("grav_turret_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.GRAV_TURRET, 0x1E232B, 0xFF3246, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SILICON_HARVESTER_SPAWN_EGG = ITEMS.register("silicon_harvester_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SILICON_HARVESTER, 0x1B1418, 0xFF6A2B, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ABYSSAL_MEDUSA_SPAWN_EGG = ITEMS.register("abyssal_medusa_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.ABYSSAL_MEDUSA, 0x0F2630, 0x52FFE8, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PIPE_CRAWLER_SPAWN_EGG = ITEMS.register("pipe_crawler_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.PIPE_CRAWLER, 0x3A2E24, 0xE8B44C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CHORUS_OBELISK_SPAWN_EGG = ITEMS.register("chorus_obelisk_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CHORUS_OBELISK, 0x22202A, 0xF0C860, new Item.Properties()));

    // Spawn Eggs — 6 Living Ecosystem Fauna!
    public static final DeferredItem<DeferredSpawnEggItem> MAINTENANCE_DRONE_SPAWN_EGG = ITEMS.register("maintenance_drone_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MAINTENANCE_DRONE, 0x2E343D, 0x5CE6FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BIOLUM_RAY_SPAWN_EGG = ITEMS.register("biolum_ray_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.BIOLUM_RAY, 0x133840, 0x56FFE8, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SILICON_BEETLE_SPAWN_EGG = ITEMS.register("silicon_beetle_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SILICON_BEETLE, 0x2A2024, 0xE88238, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> QUANTUM_MOTH_SPAWN_EGG = ITEMS.register("quantum_moth_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.QUANTUM_MOTH, 0xDED4B8, 0xFFD966, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> WORKER_AUTOMATON_SPAWN_EGG = ITEMS.register("worker_automaton_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.WORKER_AUTOMATON, 0x54402E, 0xE8C872, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CABLE_EEL_SPAWN_EGG = ITEMS.register("cable_eel_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.CABLE_EEL, 0x1A2028, 0x62C4FF, new Item.Properties()));

    // Spawn Eggs — 4 Lore Anomaly NPCs
    public static final DeferredItem<DeferredSpawnEggItem> ARCHITECT_SPAWN_EGG = ITEMS.register("the_architect_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_ARCHITECT, 0x262930, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MONK_SPAWN_EGG = ITEMS.register("the_monk_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_MONK, 0x5A4C3C, 0xE2D8C0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CHILD_SPAWN_EGG = ITEMS.register("the_child_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_CHILD, 0xE8ECEF, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> ENGINEER_SPAWN_EGG = ITEMS.register("the_engineer_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_ENGINEER, 0x14161A, 0x8B2020, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SECTOR_SURVIVOR_SPAWN_EGG = ITEMS.register("sector_survivor_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SECTOR_SURVIVOR, 0x26323E, 0x5CE6FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SECTOR_MERCHANT_SPAWN_EGG = ITEMS.register("sector_merchant_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SECTOR_MERCHANT, 0x2B2418, 0xE8C872, new Item.Properties()));

    // Spawn Eggs — All 11 Sub-Bosses & Sector Bosses (including 3 NEW Sector Bosses!)
    public static final DeferredItem<DeferredSpawnEggItem> LICTOR_SPAWN_EGG = ITEMS.register("the_lictor_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_LICTOR, 0xDDD6C4, 0x8B2020, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MNEMOSYNE_SPAWN_EGG = ITEMS.register("mnemosyne_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MNEMOSYNE, 0xE8E2D0, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> INSPECTOR_SPAWN_EGG = ITEMS.register("the_inspector_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_INSPECTOR, 0x2C2620, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MOTHER_MACHINE_SPAWN_EGG = ITEMS.register("mother_machine_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.MOTHER_MACHINE, 0x3D2E22, 0xFF6820, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> DIVER_SPAWN_EGG = ITEMS.register("the_diver_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_DIVER, 0x3C4A42, 0xC8A96E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> LEVIATHAN_SPAWN_EGG = ITEMS.register("duct_leviathan_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.DUCT_LEVIATHAN, 0x121E24, 0x3CE8D0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> NETWORK_ARCHON_SPAWN_EGG = ITEMS.register("network_archon_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.NETWORK_ARCHON, 0x1A1E24, 0xFF3344, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SAFEGUARD_EXARCH_SPAWN_EGG = ITEMS.register("safeguard_exarch_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.SAFEGUARD_EXARCH, 0x14161B, 0xFF2846, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> COUNTERWEIGHT_SPAWN_EGG = ITEMS.register("the_counterweight_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_COUNTERWEIGHT, 0x2A3038, 0x66D9FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> CARTOGRAPHER_SPAWN_EGG = ITEMS.register("impossible_cartographer_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.IMPOSSIBLE_CARTOGRAPHER, 0x20182B, 0xD699FF, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> FIRST_ERROR_SPAWN_EGG = ITEMS.register("the_first_error_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_FIRST_ERROR, 0x060608, 0x8B2020, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> PALIMPSEST_BOSS_SPAWN_EGG = ITEMS.register("the_palimpsest_spawn_egg", () -> new DeferredSpawnEggItem(ModEntities.THE_PALIMPSEST, 0x060608, 0xC8A96E, new Item.Properties()));

    private ModItems() {}
}
