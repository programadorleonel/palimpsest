package com.palimpsest.entity;

import com.palimpsest.client.renderer.PalimpsestGeoRenderer;
import com.palimpsest.item.LoreArchiveItems;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SectorEcologyRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * v1.1.0 — 4 Varied, Detailed Articulated GeckoLib 3D Colossal Robots!
 *  1. colossus_builder_mk2    — Patrolling Mega-Builder Gantry Titan (neutral unless provoked)
 *  2. ruined_titan_automaton  — Weathered Dormant-until-Provoked Ancient War Colossus (shockwave slam)
 *  3. safeguard_goliath       — Heavy Aggressive Safeguard Siege Mech (crimson plasma beam + heavy armor)
 *  4. maintenance_crawler_rig — Hexapod Industrial Maintenance Rig with Crane & Arc Turret
 * All 4 inherit PalimpsestMobBase -> automatic EntityAiThrottler optimization!
 */
public final class ColossalRobotEntities {

    public record RobotSpec(
            String id, float width, float height, float scale, float shadow,
            double maxHp, double speed, double damage, double armor,
            boolean alwaysHostile, boolean rangedBeam, boolean shockwaveSlam,
            int beamColor, int eggPrimary, int eggSecondary
    ) {}

    public static final Map<String, RobotSpec> SPECS = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>>> ALL_TYPES = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<DeferredSpawnEggItem>> ALL_EGGS = new LinkedHashMap<>();

    public static final DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> COLOSSUS_BUILDER_MK2 = reg(
            new RobotSpec("colossus_builder_mk2", 2.4F, 5.4F, 1.38F, 1.45F, 220.0, 0.20, 18.0, 14.0,
                    false, false, true, 0xFFCC44, 0x4A4E54, 0xF5B731));
    public static final DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> RUINED_TITAN_AUTOMATON = reg(
            new RobotSpec("ruined_titan_automaton", 2.3F, 5.2F, 1.35F, 1.40F, 260.0, 0.18, 22.0, 16.0,
                    false, false, true, 0xFF7B33, 0x524B42, 0xD97736));
    public static final DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> SAFEGUARD_GOLIATH = reg(
            new RobotSpec("safeguard_goliath", 2.2F, 5.0F, 1.32F, 1.35F, 240.0, 0.24, 20.0, 15.0,
                    true, true, true, 0xFF2244, 0xD8DCE4, 0xFF2442));
    public static final DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> MAINTENANCE_CRAWLER_RIG = reg(
            new RobotSpec("maintenance_crawler_rig", 2.6F, 3.6F, 1.28F, 1.50F, 195.0, 0.23, 15.0, 12.0,
                    true, true, false, 0x5CE6FF, 0x2F363E, 0x5CE6FF));

    private ColossalRobotEntities() {}

    public static void init() {
        // Forces static initialization so all 4 Colossal Robots & Spawn Eggs register on ModEntities / ModItems!
    }

    private static DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> reg(RobotSpec spec) {
        SPECS.put(spec.id, spec);
        DeferredHolder<EntityType<?>, EntityType<ColossalRobotEntity>> holder = ModEntities.ENTITY_TYPES.register(
                spec.id,
                () -> EntityType.Builder.<ColossalRobotEntity>of((t, l) -> new ColossalRobotEntity(t, l, spec), MobCategory.MONSTER)
                        .sized(spec.width, spec.height)
                        .clientTrackingRange(32)
                        .build(spec.id)
        );
        ALL_TYPES.put(spec.id, holder);
        ALL_EGGS.put(spec.id, ModItems.ITEMS.register(spec.id + "_spawn_egg",
                () -> new DeferredSpawnEggItem(holder, spec.eggPrimary, spec.eggSecondary, new Item.Properties())));
        return holder;
    }

    public static EntityType<ColossalRobotEntity> pickRobotForSector(PalimpsestNoise.SectorType sec, RandomSource rand) {
        return switch (sec) {
            case BRUTALIST_INDUSTRIAL, MEGADECK_EXPANSE ->
                    rand.nextBoolean() ? COLOSSUS_BUILDER_MK2.get() : SAFEGUARD_GOLIATH.get();
            case CLASSICAL_RUINS, IVORY_CITADEL, GOTHIC_VICTORIAN, MONOLITH_FIELD, TECTONIC_FISSURE ->
                    rand.nextBoolean() ? RUINED_TITAN_AUTOMATON.get() : COLOSSUS_BUILDER_MK2.get();
            case SERVICE_SHAFTS, AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE, VERTICAL_ELEVATORS ->
                    rand.nextBoolean() ? MAINTENANCE_CRAWLER_RIG.get() : COLOSSUS_BUILDER_MK2.get();
            case CYBER_MEGACITY, HOLOGRAPHIC_SECTOR, CORRUPTED_INFECTION, BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID, LABYRINTH_STAIRS ->
                    rand.nextBoolean() ? SAFEGUARD_GOLIATH.get() : MAINTENANCE_CRAWLER_RIG.get();
        };
    }

    public static void registerAttributes(EntityAttributeCreationEvent e) {
        for (var entry : ALL_TYPES.entrySet()) {
            RobotSpec s = SPECS.get(entry.getKey());
            e.put(entry.getValue().get(), Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, s.maxHp)
                    .add(Attributes.MOVEMENT_SPEED, s.speed)
                    .add(Attributes.ATTACK_DAMAGE, s.damage)
                    .add(Attributes.ARMOR, s.armor)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.92D)
                    .add(Attributes.FOLLOW_RANGE, 48.0D)
                    .add(Attributes.STEP_HEIGHT, 2.0D)
                    .build());
        }
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent e) {
        for (var holder : ALL_TYPES.values()) {
            e.register(holder.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        for (var entry : ALL_TYPES.entrySet()) {
            RobotSpec s = SPECS.get(entry.getKey());
            e.registerEntityRenderer(entry.getValue().get(),
                    ctx -> new PalimpsestGeoRenderer<>(ctx, s.id, s.id, s.shadow, s.scale));
        }
    }

    public static class ColossalRobotEntity extends PalimpsestMobBase {
        private final RobotSpec spec;
        private boolean specGoalsRegistered = false;
        private int specialCooldown = 40;

        public ColossalRobotEntity(EntityType<? extends Monster> type, Level level, RobotSpec spec) {
            super(type, level, spec.id);
            this.spec = spec;
            this.xpReward = 45;
            if (level != null && !level.isClientSide) {
                this.registerSpecGoals();
            }
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, false));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.65D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
            this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            // Mob.<init> invokes registerGoals() before subclass field `this.spec` is assigned;
            // constructor invokes registerSpecGoals() immediately after assigning `this.spec`.
            if (this.spec != null) {
                this.registerSpecGoals();
            }
        }

        private void registerSpecGoals() {
            if (this.specGoalsRegistered || this.spec == null) return;
            this.specGoalsRegistered = true;
            if (this.spec.alwaysHostile) {
                this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
                if ("safeguard_goliath".equals(this.spec.id)) {
                    this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 12, true, false,
                            com.palimpsest.event.LivingEcosystemDirector::isSiliconFaction));
                }
            } else if ("ruined_titan_automaton".equals(this.spec.id)) {
                // Dormant Ruined Titan wakes up and engages if player encroaches within 14m!
                this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                        p -> p.distanceToSqr(this) < 14.0 * 14.0));
            }
        }

        @Override
        protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
            this.playSound(ModSounds.COLOSSUS_SEISMIC_STEP.get(), 1.85F, 0.82F + this.random.nextFloat() * 0.16F);
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            if (!(this.level() instanceof ServerLevel sl)) return;
            if (specialCooldown > 0) specialCooldown--;
            if (this.tickCount % 180 == 0 && this.random.nextFloat() < 0.65F) {
                sl.playSound(null, this.blockPosition(), ModSounds.COLOSSUS_SONAR_PING.get(),
                        SoundSource.HOSTILE, 1.35F, 0.88F + this.random.nextFloat() * 0.18F);
            }

            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive() || specialCooldown > 0) return;

            double distSq = this.distanceToSqr(target);
            if (spec.rangedBeam && distSq >= 36.0 && distSq <= 1600.0 && this.hasLineOfSight(target)) {
                specialCooldown = 55;
                triggerSpecialAnim();
                Vec3 from = this.position().add(0, this.getBbHeight() * 0.72, 0);
                Vec3 to = target.getEyePosition();
                BeamVisualPayload payload = new BeamVisualPayload(
                        from.x, from.y, from.z, to.x, to.y, to.z, 3, spec.beamColor == 0x5CE6FF ? 1 : 0);
                for (ServerPlayer sp : sl.players()) {
                    if (sp.distanceToSqr(this) < 140.0 * 140.0) {
                        PacketDistributor.sendToPlayer(sp, payload);
                    }
                }
                target.hurt(this.damageSources().mobAttack(this), (float) (spec.damage * 0.72));
                sl.playSound(null, this.blockPosition(), ModSounds.GBE_FIRE.get(), SoundSource.HOSTILE, 1.3F, 0.72F);
            } else if (spec.shockwaveSlam && distSq <= 64.0) {
                specialCooldown = 70;
                this.triggerAnim("action_controller", "attack");
                sl.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4F, 0.55F);
                sl.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 6, 2.4, 0.4, 2.4, 0.05);
                for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(7.5))) {
                    if (p.isCreative() || p.isSpectator()) continue;
                    p.hurt(this.damageSources().mobAttack(this), (float) (spec.damage * 0.65));
                    Vec3 away = p.position().subtract(this.position()).normalize().scale(0.85).add(0, 0.35, 0);
                    p.setDeltaMovement(p.getDeltaMovement().add(away));
                    p.hurtMarked = true;
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel sl, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(sl, source, recentlyHit);
            PalimpsestNoise.SectorType sec = PalimpsestNoise.classifySector(getBlockX(), getBlockY(), getBlockZ());
            this.spawnAtLocation(new ItemStack(SectorEcologyRegistry.getSectorMaterial(sec), 2 + sl.random.nextInt(3)));
            this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 1 + sl.random.nextInt(2)));
            this.spawnAtLocation(new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), 4 + sl.random.nextInt(5)));
            Item lore = switch (spec.id) {
                case "colossus_builder_mk2" -> LoreArchiveItems.BUILDER_DIRECTIVE_TAPE.get();
                case "ruined_titan_automaton" -> LoreArchiveItems.TOHA_ARCHIVE_DRIVE.get();
                case "safeguard_goliath" -> LoreArchiveItems.SAFEGUARD_BLACKBOX.get();
                default -> LoreArchiveItems.NETSPHERE_LOG_CHIP.get();
            };
            this.spawnAtLocation(new ItemStack(lore, 1));
        }

        @Override
        public boolean removeWhenFarAway(double distanceToClosestPlayer) {
            return distanceToClosestPlayer > 140.0 * 140.0;
        }
    }
}
