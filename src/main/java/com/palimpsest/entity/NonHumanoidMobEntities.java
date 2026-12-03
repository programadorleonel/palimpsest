package com.palimpsest.entity;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * 5 Distinct Non-Humanoid Biomechanical / Alien Megastructure Entities:
 *  1. GravTurretEntity        — Floating tri-bladed octahedral gyro-turret firing volumetric lasers.
 *  2. SiliconHarvesterEntity  — Tall quadrupedal biomechanical stilt-strider with scythe & shard burst.
 *  3. AbyssalMedusaEntity     — Hovering amphibious bioluminescent bell-dome with 6 tentacles & EMP pulses.
 *  4. PipeCrawlerEntity       — Low-profile 6-segment armored wall-climbing centipede.
 *  5. ChorusObeliskEntity     — Floating counter-rotating 3-tier golden resonance monolith.
 */
public final class NonHumanoidMobEntities {

    private NonHumanoidMobEntities() {}

    /** Helper: gently hovers a no-gravity sentinel at a desired clearance above solid blocks. */
    private static void stabilizeHover(Monster mob, double desiredClearance, double bobSpeed, double bobAmp) {
        mob.fallDistance = 0.0F;
        if (mob.level().isClientSide) return;

        LivingEntity target = mob.getTarget();
        double desiredY = mob.getY();
        if (target != null && target.isAlive()) {
            desiredY = target.getY() + desiredClearance;
        } else {
            BlockPos pos = mob.blockPosition();
            for (int dy = 1; dy <= 10; dy++) {
                if (!mob.level().getBlockState(pos.below(dy)).isAir()) {
                    desiredY = (pos.getY() - dy) + 1.0 + desiredClearance;
                    break;
                }
            }
        }
        desiredY += Math.sin(mob.tickCount * bobSpeed) * bobAmp;
        double vy = Math.max(-0.18, Math.min(0.18, (desiredY - mob.getY()) * 0.14));
        Vec3 vel = mob.getDeltaMovement();
        mob.setDeltaMovement(vel.x * 0.90, vy, vel.z * 0.90);
    }

    // -------------------------------------------------------------------------
    // 1. GRAVITATIONAL TURRET (Torreta Gravitacional)
    // -------------------------------------------------------------------------
    public static class GravTurretEntity extends PalimpsestMobBase {
        private int fireCooldown = 40;

        public GravTurretEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "grav_turret");
            this.xpReward = 20;
            this.setNoGravity(true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 44.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.28D)
                    .add(Attributes.ATTACK_DAMAGE, 7.0D)
                    .add(Attributes.ARMOR, 8.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                    .add(Attributes.FOLLOW_RANGE, 48.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 28.0F));
            this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    e -> e instanceof Player p && !p.getData(ModAttachments.PROGRESS).hasGeneAuthorization()));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SectorDefenseEntities.SiliconLifeEntity.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            stabilizeHover(this, 2.6, 0.09, 0.25);
            if (this.level().isClientSide && this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.1,
                        this.getY() + 0.75,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.1, 0, 0.02, 0);
            }
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) return;

            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = this.distanceToSqr(target);
            Vec3 toTarget = target.position().subtract(this.position());
            Vec3 flatDir = new Vec3(toTarget.x, 0, toTarget.z);
            if (flatDir.lengthSqr() > 0.001) {
                flatDir = flatDir.normalize();
                // Orbit smoothly at 10-16m range
                Vec3 orbit = new Vec3(-flatDir.z, 0, flatDir.x).scale(0.08);
                double radial = distSq > 256.0 ? 0.12 : (distSq < 64.0 ? -0.10 : 0.0);
                this.setDeltaMovement(this.getDeltaMovement().add(flatDir.x * radial + orbit.x, 0, flatDir.z * radial + orbit.z));
            }

            if (--fireCooldown <= 0 && distSq <= 34.0 * 34.0 && this.hasLineOfSight(target)) {
                fireCooldown = 48 + this.random.nextInt(22);
                this.triggerAnim("action_controller", "attack");
                Vec3 start = this.getEyePosition();
                Vec3 end = target.getEyePosition().subtract(0, 0.3, 0);
                if (this.level() instanceof ServerLevel sl) {
                    PacketDistributor.sendToPlayersTrackingEntity(this,
                            new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 1, 1));
                    sl.playSound(null, this.blockPosition(), ModSounds.RAILGUN_FIRE.get(), SoundSource.HOSTILE, 1.3F, 1.35F);
                }
                target.hurt(this.damageSources().mobAttack(this), 7.0F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.60F) this.spawnAtLocation(new ItemStack(ModItems.DATA_CONDUCTOR.get(), 1));
            if (this.random.nextFloat() < 0.28F) this.spawnAtLocation(new ItemStack(ModItems.ENERGY_CELL.get(), 1));
        }

        @Override
        protected SoundEvent getAmbientSound() { return ModSounds.NETWORK_ALERT.get(); }
    }

    // -------------------------------------------------------------------------
    // 2. SILICON HARVESTER (Colheitadeira de Silício)
    // -------------------------------------------------------------------------
    public static class SiliconHarvesterEntity extends PalimpsestMobBase {
        private int shardCooldown = 65;

        public SiliconHarvesterEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "silicon_harvester");
            this.xpReward = 26;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 52.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.33D)
                    .add(Attributes.ATTACK_DAMAGE, 9.5D)
                    .add(Attributes.ARMOR, 7.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                    .add(Attributes.FOLLOW_RANGE, 50.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.22D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 22.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SectorDefenseEntities.SafeguardExterminatorEntity.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && --shardCooldown <= 0) {
                double distSq = this.distanceToSqr(target);
                if (distSq > 36.0 && distSq < 576.0 && this.hasLineOfSight(target)) {
                    shardCooldown = 70 + this.random.nextInt(30);
                    this.triggerSpecialAnim();
                    Vec3 start = this.getEyePosition().add(0, 0.4, 0);
                    Vec3 end = target.getEyePosition().subtract(0, 0.2, 0);
                    if (this.level() instanceof ServerLevel sl) {
                        PacketDistributor.sendToPlayersTrackingEntity(this,
                                new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 1, 0));
                        sl.playSound(null, this.blockPosition(), ModSounds.SHARD_RIFLE_FIRE.get(), SoundSource.HOSTILE, 1.4F, 0.85F);
                    }
                    target.hurt(this.damageSources().mobAttack(this), 6.5F);
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                    // Stride lunge forward
                    Vec3 lunge = target.position().subtract(this.position()).normalize();
                    this.setDeltaMovement(lunge.x * 0.72, 0.28, lunge.z * 0.72);
                    this.hurtMarked = true;
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.35F) this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get(), 1));
            if (this.random.nextFloat() < 0.20F) this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 1));
        }
    }

    // -------------------------------------------------------------------------
    // 3. ABYSSAL MEDUSA (Medusa Abissal)
    // -------------------------------------------------------------------------
    public static class AbyssalMedusaEntity extends PalimpsestMobBase {
        private int empCooldown = 55;

        public AbyssalMedusaEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "abyssal_medusa");
            this.xpReward = 22;
            this.setNoGravity(true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 40.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.25D)
                    .add(Attributes.ATTACK_DAMAGE, 6.5D)
                    .add(Attributes.ARMOR, 4.0D)
                    .add(Attributes.FOLLOW_RANGE, 44.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 20.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) { return false; }

        @Override
        public void aiStep() {
            super.aiStep();
            stabilizeHover(this, 2.0, 0.06, 0.45);
            if (this.level().isClientSide && this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.GLOW,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.3,
                        this.getY() + 0.5 + this.random.nextDouble() * 0.9,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.3, 0, -0.03, 0);
            }
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) return;

            this.getLookControl().setLookAt(target, 25.0F, 25.0F);
            Vec3 toTarget = target.position().subtract(this.position());
            double distSq = toTarget.lengthSqr();
            if (distSq > 9.0) {
                Vec3 dir = new Vec3(toTarget.x, 0, toTarget.z).normalize();
                this.setDeltaMovement(this.getDeltaMovement().add(dir.x * 0.075, 0, dir.z * 0.075));
            }

            if (--empCooldown <= 0 && distSq <= 64.0) {
                empCooldown = 62 + this.random.nextInt(25);
                this.triggerSpecialAnim();
                if (this.level() instanceof ServerLevel sl) {
                    sl.playSound(null, this.blockPosition(), ModSounds.RESONANCE_WAVE.get(), SoundSource.HOSTILE, 1.3F, 1.5F);
                    for (int i = 0; i < 24; i++) {
                        double ang = (Math.PI * 2.0 * i) / 24.0;
                        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                this.getX() + Math.cos(ang) * 2.5, this.getY() + 1.0, this.getZ() + Math.sin(ang) * 2.5,
                                2, 0.15, 0.15, 0.15, 0.08);
                    }
                    List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.5),
                            e -> e != this && !(e instanceof AbyssalMedusaEntity) && e.isAlive());
                    for (LivingEntity v : victims) {
                        v.hurt(this.damageSources().magic(), 6.5F);
                        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    }
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.75F) this.spawnAtLocation(new ItemStack(ModItems.PURIFIED_ALGAE.get(), 1 + this.random.nextInt(2)));
            if (this.random.nextFloat() < 0.60F) this.spawnAtLocation(new ItemStack(ModItems.BIOSYNTH_MEAT.get(), 1));
        }

        @Override
        protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT_AQUATIC.get(); }
    }

    // -------------------------------------------------------------------------
    // 4. PIPE CRAWLER (Rastejador de Dutos)
    // -------------------------------------------------------------------------
    public static class PipeCrawlerEntity extends PalimpsestMobBase {
        private static final EntityDataAccessor<Boolean> CLIMBING =
                SynchedEntityData.defineId(PipeCrawlerEntity.class, EntityDataSerializers.BOOLEAN);

        public PipeCrawlerEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "pipe_crawler");
            this.xpReward = 16;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 34.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.38D)
                    .add(Attributes.ATTACK_DAMAGE, 7.5D)
                    .add(Attributes.ARMOR, 8.0D)
                    .add(Attributes.FOLLOW_RANGE, 44.0D);
        }

        @Override
        protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder b) {
            super.defineSynchedData(b);
            b.define(CLIMBING, false);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.42F));
            this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.95D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void tick() {
            super.tick();
            if (!this.level().isClientSide) {
                this.entityData.set(CLIMBING, this.horizontalCollision);
            }
        }

        @Override
        public boolean onClimbable() { return this.entityData.get(CLIMBING); }

        @Override
        public boolean doHurtTarget(Entity target) {
            boolean hit = super.doHurtTarget(target);
            if (hit && target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
            }
            return hit;
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.65F) this.spawnAtLocation(new ItemStack(ModItems.BRASS_ALLOY.get(), 1 + this.random.nextInt(2)));
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }
    }

    // -------------------------------------------------------------------------
    // 5. CHORUS OBELISK (Obelisco de Ressonância)
    // -------------------------------------------------------------------------
    public static class ChorusObeliskEntity extends PalimpsestMobBase {
        private int waveCooldown = 60;

        public ChorusObeliskEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "chorus_obelisk");
            this.xpReward = 28;
            this.setNoGravity(true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 62.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.22D)
                    .add(Attributes.ATTACK_DAMAGE, 8.5D)
                    .add(Attributes.ARMOR, 10.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D)
                    .add(Attributes.FOLLOW_RANGE, 48.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 28.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            stabilizeHover(this, 2.2, 0.05, 0.32);
            if (this.level().isClientSide && this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.END_ROD,
                        this.getX() + (this.random.nextDouble() - 0.5) * 1.2,
                        this.getY() + 1.3 + (this.random.nextDouble() - 0.5) * 1.2,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 1.2, 0, 0.03, 0);
            }
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) return;

            this.getLookControl().setLookAt(target, 20.0F, 20.0F);
            Vec3 toTarget = target.position().subtract(this.position());
            double distSq = toTarget.lengthSqr();
            if (distSq > 144.0) {
                Vec3 dir = new Vec3(toTarget.x, 0, toTarget.z).normalize();
                this.setDeltaMovement(this.getDeltaMovement().add(dir.x * 0.055, 0, dir.z * 0.055));
            }

            if (--waveCooldown <= 0 && distSq <= 28.0 * 28.0 && this.hasLineOfSight(target)) {
                waveCooldown = 68 + this.random.nextInt(24);
                this.triggerSpecialAnim();
                Vec3 start = this.position().add(0, 1.8, 0);
                Vec3 end = target.getEyePosition().subtract(0, 0.2, 0);
                if (this.level() instanceof ServerLevel sl) {
                    PacketDistributor.sendToPlayersTrackingEntity(this,
                            new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 2, 2));
                    sl.playSound(null, this.blockPosition(), ModSounds.RESONANCE_WAVE.get(), SoundSource.HOSTILE, 1.5F, 0.75F);
                }
                target.hurt(this.damageSources().magic(), 8.0F);
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 45, 0));
                Vec3 push = toTarget.normalize().scale(0.85);
                target.push(push.x, 0.35, push.z);
                target.hurtMarked = true;
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.60F) this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get(), 1));
            if (this.random.nextFloat() < 0.45F) this.spawnAtLocation(new ItemStack(ModItems.DATA_CONDUCTOR.get(), 1));
            if (this.random.nextFloat() < 0.18F) this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 1));
        }

        @Override
        protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT_CLASSICAL.get(); }
    }
}
