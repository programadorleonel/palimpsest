package com.palimpsest.entity;

import com.palimpsest.PalimpsestMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, PalimpsestMod.MOD_ID);

    // 7 Regular Sector Defenses & Builders
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.SafeguardExterminatorEntity>> SAFEGUARD_EXTERMINATOR =
            register("safeguard_exterminator", SectorDefenseEntities.SafeguardExterminatorEntity::new, MobCategory.MONSTER, 0.75F, 2.05F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.StoneSentinelEntity>> STONE_SENTINEL =
            register("stone_sentinel", SectorDefenseEntities.StoneSentinelEntity::new, MobCategory.MONSTER, 1.0F, 2.7F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.SteamAutomatonEntity>> STEAM_AUTOMATON =
            register("steam_automaton", SectorDefenseEntities.SteamAutomatonEntity::new, MobCategory.MONSTER, 1.1F, 2.6F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.EnergyWraithEntity>> ENERGY_WRAITH =
            register("energy_wraith", SectorDefenseEntities.EnergyWraithEntity::new, MobCategory.MONSTER, 0.85F, 2.2F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.AqueductStalkerEntity>> AQUEDUCT_STALKER =
            register("aqueduct_stalker", SectorDefenseEntities.AqueductStalkerEntity::new, MobCategory.MONSTER, 0.9F, 1.9F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorDefenseEntities.SiliconLifeEntity>> SILICON_LIFE =
            register("silicon_life", SectorDefenseEntities.SiliconLifeEntity::new, MobCategory.MONSTER, 0.9F, 2.65F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<BuilderEntity>> BUILDER =
            register("builder", BuilderEntity::new, MobCategory.CREATURE, 2.2F, 4.3F, 24);
    public static final DeferredHolder<EntityType<?>, EntityType<PathBuilderEntity>> PATH_BUILDER =
            register("path_builder", PathBuilderEntity::new, MobCategory.CREATURE, 1.25F, 2.05F, 22);
    public static final DeferredHolder<EntityType<?>, EntityType<ElevatorCabinEntity>> ELEVATOR_CABIN =
            ENTITY_TYPES.register("elevator_cabin", () -> EntityType.Builder.<ElevatorCabinEntity>of(ElevatorCabinEntity::new, MobCategory.MISC)
                    .sized(2.6F, 0.7F).clientTrackingRange(24).updateInterval(1).build("elevator_cabin"));

    // 5 Non-Humanoid Biomechanical / Alien Entities
    public static final DeferredHolder<EntityType<?>, EntityType<NonHumanoidMobEntities.GravTurretEntity>> GRAV_TURRET =
            register("grav_turret", NonHumanoidMobEntities.GravTurretEntity::new, MobCategory.MONSTER, 1.15F, 1.6F, 20);
    public static final DeferredHolder<EntityType<?>, EntityType<NonHumanoidMobEntities.SiliconHarvesterEntity>> SILICON_HARVESTER =
            register("silicon_harvester", NonHumanoidMobEntities.SiliconHarvesterEntity::new, MobCategory.MONSTER, 1.25F, 2.85F, 20);
    public static final DeferredHolder<EntityType<?>, EntityType<NonHumanoidMobEntities.AbyssalMedusaEntity>> ABYSSAL_MEDUSA =
            register("abyssal_medusa", NonHumanoidMobEntities.AbyssalMedusaEntity::new, MobCategory.MONSTER, 1.2F, 2.1F, 20);
    public static final DeferredHolder<EntityType<?>, EntityType<NonHumanoidMobEntities.PipeCrawlerEntity>> PIPE_CRAWLER =
            register("pipe_crawler", NonHumanoidMobEntities.PipeCrawlerEntity::new, MobCategory.MONSTER, 1.15F, 0.72F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<NonHumanoidMobEntities.ChorusObeliskEntity>> CHORUS_OBELISK =
            register("chorus_obelisk", NonHumanoidMobEntities.ChorusObeliskEntity::new, MobCategory.MONSTER, 1.1F, 2.9F, 22);

    // 6 Living Ecosystem Fauna
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.MaintenanceDroneEntity>> MAINTENANCE_DRONE =
            register("maintenance_drone", LivingFaunaEntities.MaintenanceDroneEntity::new, MobCategory.CREATURE, 0.75F, 0.85F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.BiolumRayEntity>> BIOLUM_RAY =
            register("biolum_ray", LivingFaunaEntities.BiolumRayEntity::new, MobCategory.CREATURE, 1.1F, 0.6F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.SiliconBeetleEntity>> SILICON_BEETLE =
            register("silicon_beetle", LivingFaunaEntities.SiliconBeetleEntity::new, MobCategory.CREATURE, 0.85F, 0.65F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.QuantumMothEntity>> QUANTUM_MOTH =
            register("quantum_moth", LivingFaunaEntities.QuantumMothEntity::new, MobCategory.CREATURE, 0.7F, 0.7F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.WorkerAutomatonEntity>> WORKER_AUTOMATON =
            register("worker_automaton", LivingFaunaEntities.WorkerAutomatonEntity::new, MobCategory.CREATURE, 0.8F, 1.45F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<LivingFaunaEntities.CableEelEntity>> CABLE_EEL =
            register("cable_eel", LivingFaunaEntities.CableEelEntity::new, MobCategory.CREATURE, 0.9F, 0.75F, 18);

    // 5 Lore Anomalies (4 GDD NPCs + Persistent Multiplayer Ending B NPC)
    public static final DeferredHolder<EntityType<?>, EntityType<AnomalyNpcEntities.ArchitectNpcEntity>> THE_ARCHITECT =
            register("the_architect", AnomalyNpcEntities.ArchitectNpcEntity::new, MobCategory.CREATURE, 0.65F, 1.95F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<AnomalyNpcEntities.MonkNpcEntity>> THE_MONK =
            register("the_monk", AnomalyNpcEntities.MonkNpcEntity::new, MobCategory.CREATURE, 0.65F, 1.95F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<AnomalyNpcEntities.ChildNpcEntity>> THE_CHILD =
            register("the_child", AnomalyNpcEntities.ChildNpcEntity::new, MobCategory.CREATURE, 0.55F, 1.35F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<AnomalyNpcEntities.EngineerNpcEntity>> THE_ENGINEER =
            register("the_engineer", AnomalyNpcEntities.EngineerNpcEntity::new, MobCategory.CREATURE, 0.65F, 1.95F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<AnomalyNpcEntities.IntegratedAnomalyEntity>> INTEGRATED_ANOMALY =
            register("integrated_anomaly", AnomalyNpcEntities.IntegratedAnomalyEntity::new, MobCategory.CREATURE, 0.65F, 1.95F, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorSurvivorNpc>> SECTOR_SURVIVOR =
            register("sector_survivor", SectorSurvivorNpc::new, MobCategory.CREATURE, 0.65F, 1.95F, 18);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorMerchantNpc>> SECTOR_MERCHANT =
            register("sector_merchant", SectorMerchantNpc::new, MobCategory.CREATURE, 0.65F, 1.95F, 18);

    // 11 Sub-Bosses & Sector Bosses (including 3 NEW Sector Bosses!)
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.LictorSubBoss>> THE_LICTOR =
            register("the_lictor", SectorBossEntities.LictorSubBoss::new, MobCategory.MONSTER, 1.4F, 3.8F, 22);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.MnemosyneBoss>> MNEMOSYNE =
            register("mnemosyne", SectorBossEntities.MnemosyneBoss::new, MobCategory.MONSTER, 1.8F, 4.2F, 24);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.InspectorSubBoss>> THE_INSPECTOR =
            register("the_inspector", SectorBossEntities.InspectorSubBoss::new, MobCategory.MONSTER, 0.9F, 2.4F, 22);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.MotherMachineBoss>> MOTHER_MACHINE =
            register("mother_machine", SectorBossEntities.MotherMachineBoss::new, MobCategory.MONSTER, 2.5F, 4.5F, 24);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.DiverSubBoss>> THE_DIVER =
            register("the_diver", SectorBossEntities.DiverSubBoss::new, MobCategory.MONSTER, 1.1F, 2.5F, 22);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.DuctLeviathanBoss>> DUCT_LEVIATHAN =
            register("duct_leviathan", SectorBossEntities.DuctLeviathanBoss::new, MobCategory.MONSTER, 2.4F, 3.8F, 24);
    public static final DeferredHolder<EntityType<?>, EntityType<NewSectorBosses.NetworkArchonBoss>> NETWORK_ARCHON =
            register("network_archon", NewSectorBosses.NetworkArchonBoss::new, MobCategory.MONSTER, 1.6F, 4.1F, 26);
    public static final DeferredHolder<EntityType<?>, EntityType<SafeguardExarchBoss>> SAFEGUARD_EXARCH =
            register("safeguard_exarch", SafeguardExarchBoss::new, MobCategory.MONSTER, 2.2F, 3.8F, 28);
    public static final DeferredHolder<EntityType<?>, EntityType<NewSectorBosses.CounterweightBoss>> THE_COUNTERWEIGHT =
            register("the_counterweight", NewSectorBosses.CounterweightBoss::new, MobCategory.MONSTER, 1.9F, 4.3F, 26);
    public static final DeferredHolder<EntityType<?>, EntityType<NewSectorBosses.ImpossibleCartographerBoss>> IMPOSSIBLE_CARTOGRAPHER =
            register("impossible_cartographer", NewSectorBosses.ImpossibleCartographerBoss::new, MobCategory.MONSTER, 1.5F, 3.9F, 26);
    public static final DeferredHolder<EntityType<?>, EntityType<SectorBossEntities.FirstErrorSubBoss>> THE_FIRST_ERROR =
            register("the_first_error", SectorBossEntities.FirstErrorSubBoss::new, MobCategory.MONSTER, 1.0F, 2.8F, 24);
    public static final DeferredHolder<EntityType<?>, EntityType<ThePalimpsestBoss>> THE_PALIMPSEST =
            register("the_palimpsest", ThePalimpsestBoss::new, MobCategory.MONSTER, 2.6F, 5.0F, 28);

    private ModEntities() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String id, EntityType.EntityFactory<T> factory, MobCategory cat, float w, float h, int range) {
        return ENTITY_TYPES.register(id, () -> EntityType.Builder.of(factory, cat).sized(w, h).clientTrackingRange(range).build(id));
    }

    public static void registerAttributes(EntityAttributeCreationEvent e) {
        e.put(SAFEGUARD_EXTERMINATOR.get(), SectorDefenseEntities.SafeguardExterminatorEntity.createAttributes().build());
        e.put(STONE_SENTINEL.get(), SectorDefenseEntities.StoneSentinelEntity.createAttributes().build());
        e.put(STEAM_AUTOMATON.get(), SectorDefenseEntities.SteamAutomatonEntity.createAttributes().build());
        e.put(ENERGY_WRAITH.get(), SectorDefenseEntities.EnergyWraithEntity.createAttributes().build());
        e.put(AQUEDUCT_STALKER.get(), SectorDefenseEntities.AqueductStalkerEntity.createAttributes().build());
        e.put(SILICON_LIFE.get(), SectorDefenseEntities.SiliconLifeEntity.createAttributes().build());
        e.put(BUILDER.get(), BuilderEntity.createAttributes().build());
        e.put(PATH_BUILDER.get(), PathBuilderEntity.createAttributes().build());
        e.put(GRAV_TURRET.get(), NonHumanoidMobEntities.GravTurretEntity.createAttributes().build());
        e.put(SILICON_HARVESTER.get(), NonHumanoidMobEntities.SiliconHarvesterEntity.createAttributes().build());
        e.put(ABYSSAL_MEDUSA.get(), NonHumanoidMobEntities.AbyssalMedusaEntity.createAttributes().build());
        e.put(PIPE_CRAWLER.get(), NonHumanoidMobEntities.PipeCrawlerEntity.createAttributes().build());
        e.put(CHORUS_OBELISK.get(), NonHumanoidMobEntities.ChorusObeliskEntity.createAttributes().build());

        e.put(MAINTENANCE_DRONE.get(), LivingFaunaEntities.MaintenanceDroneEntity.createAttributes().build());
        e.put(BIOLUM_RAY.get(), LivingFaunaEntities.BiolumRayEntity.createAttributes().build());
        e.put(SILICON_BEETLE.get(), LivingFaunaEntities.SiliconBeetleEntity.createAttributes().build());
        e.put(QUANTUM_MOTH.get(), LivingFaunaEntities.QuantumMothEntity.createAttributes().build());
        e.put(WORKER_AUTOMATON.get(), LivingFaunaEntities.WorkerAutomatonEntity.createAttributes().build());
        e.put(CABLE_EEL.get(), LivingFaunaEntities.CableEelEntity.createAttributes().build());

        e.put(THE_ARCHITECT.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(THE_MONK.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(THE_CHILD.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(THE_ENGINEER.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(INTEGRATED_ANOMALY.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(SECTOR_SURVIVOR.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());
        e.put(SECTOR_MERCHANT.get(), AnomalyNpcEntities.BaseAnomalyNpc.createNpcAttributes().build());

        e.put(THE_LICTOR.get(), SectorBossEntities.LictorSubBoss.createAttributes().build());
        e.put(MNEMOSYNE.get(), SectorBossEntities.MnemosyneBoss.createAttributes().build());
        e.put(THE_INSPECTOR.get(), SectorBossEntities.InspectorSubBoss.createAttributes().build());
        e.put(MOTHER_MACHINE.get(), SectorBossEntities.MotherMachineBoss.createAttributes().build());
        e.put(THE_DIVER.get(), SectorBossEntities.DiverSubBoss.createAttributes().build());
        e.put(DUCT_LEVIATHAN.get(), SectorBossEntities.DuctLeviathanBoss.createAttributes().build());
        e.put(NETWORK_ARCHON.get(), NewSectorBosses.NetworkArchonBoss.createAttributes().build());
        e.put(SAFEGUARD_EXARCH.get(), SafeguardExarchBoss.createAttributes().build());
        e.put(THE_COUNTERWEIGHT.get(), NewSectorBosses.CounterweightBoss.createAttributes().build());
        e.put(IMPOSSIBLE_CARTOGRAPHER.get(), NewSectorBosses.ImpossibleCartographerBoss.createAttributes().build());
        e.put(THE_FIRST_ERROR.get(), SectorBossEntities.FirstErrorSubBoss.createAttributes().build());
        e.put(THE_PALIMPSEST.get(), ThePalimpsestBoss.createAttributes().build());
        ExpansionEntities.registerAttributes(e);
        ColossalRobotEntities.registerAttributes(e);
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent e) {
        registerMonster(e, SAFEGUARD_EXTERMINATOR.get());
        registerMonster(e, STONE_SENTINEL.get());
        registerMonster(e, STEAM_AUTOMATON.get());
        registerMonster(e, ENERGY_WRAITH.get());
        registerMonster(e, AQUEDUCT_STALKER.get());
        registerMonster(e, SILICON_LIFE.get());
        registerMonster(e, GRAV_TURRET.get());
        registerMonster(e, SILICON_HARVESTER.get());
        registerMonster(e, ABYSSAL_MEDUSA.get());
        registerMonster(e, PIPE_CRAWLER.get());
        registerMonster(e, CHORUS_OBELISK.get());
        registerCreature(e, BUILDER.get());
        registerCreature(e, PATH_BUILDER.get());
        registerCreature(e, MAINTENANCE_DRONE.get());
        registerCreature(e, BIOLUM_RAY.get());
        registerCreature(e, SILICON_BEETLE.get());
        registerCreature(e, QUANTUM_MOTH.get());
        registerCreature(e, WORKER_AUTOMATON.get());
        registerCreature(e, CABLE_EEL.get());
        registerCreature(e, THE_ARCHITECT.get());
        registerCreature(e, THE_MONK.get());
        registerCreature(e, THE_CHILD.get());
        registerCreature(e, THE_ENGINEER.get());
        registerCreature(e, SECTOR_SURVIVOR.get());
        registerCreature(e, SECTOR_MERCHANT.get());
        ExpansionEntities.registerSpawnPlacements(e);
        ColossalRobotEntities.registerSpawnPlacements(e);
    }

    private static <T extends Monster> void registerMonster(RegisterSpawnPlacementsEvent e, EntityType<T> t) {
        e.register(t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Mob> void registerCreature(RegisterSpawnPlacementsEvent e, EntityType<T> t) {
        e.register(t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
