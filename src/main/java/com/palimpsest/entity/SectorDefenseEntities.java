package com.palimpsest.entity;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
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

/**
 * All 6 Era-Specific Defense Units of the Rede + Silicon Life predators.
 */
public final class SectorDefenseEntities {

    private SectorDefenseEntities() {}

    /** 1. Brutalist Safeguard Exterminator — fast wall-climbing swarm hunter. */
    public static class SafeguardExterminatorEntity extends PalimpsestMobBase {
        private static final EntityDataAccessor<Boolean> CLIMBING =
                SynchedEntityData.defineId(SafeguardExterminatorEntity.class, EntityDataSerializers.BOOLEAN);

        public SafeguardExterminatorEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "safeguard_exterminator");
            this.xpReward = 12;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 30.0D).add(Attributes.MOVEMENT_SPEED, 0.36D)
                    .add(Attributes.ATTACK_DAMAGE, 6.0D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ARMOR, 4.0D);
        }

        @Override
        protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CLIMBING, false); }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45F));
            this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    e -> e instanceof Player p && !p.getData(ModAttachments.PROGRESS).hasGeneAuthorization()));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                    com.palimpsest.event.LivingEcosystemDirector::isSiliconFaction));
        }

        @Override
        public void tick() {
            super.tick();
            if (!this.level().isClientSide) this.entityData.set(CLIMBING, this.horizontalCollision);
        }

        @Override
        public boolean onClimbable() { return this.entityData.get(CLIMBING); }

        @Override
        protected SoundEvent getAmbientSound() { return ModSounds.NETWORK_ALERT.get(); }
    }

    /** 2. Setor Clássico — Sentinela de Pedra Animada (disciplined marble patrol). */
    public static class StoneSentinelEntity extends PalimpsestMobBase {
        public StoneSentinelEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "stone_sentinel");
            this.xpReward = 16;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 58.0D).add(Attributes.MOVEMENT_SPEED, 0.23D)
                    .add(Attributes.ATTACK_DAMAGE, 9.0D).add(Attributes.ARMOR, 10.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D).add(Attributes.FOLLOW_RANGE, 40.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.75D));
            this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 18.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.35F) this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get()));
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.STONE_HIT; }
    }

    /** 3. Setor Vitoriano — Máquina de Vapor Semi-Consciente (slow, persistent steam hunter). */
    public static class SteamAutomatonEntity extends PalimpsestMobBase {
        public SteamAutomatonEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "steam_automaton");
            this.xpReward = 18;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 64.0D).add(Attributes.MOVEMENT_SPEED, 0.22D)
                    .add(Attributes.ATTACK_DAMAGE, 10.0D).add(Attributes.ARMOR, 12.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D).add(Attributes.FOLLOW_RANGE, 52.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, true));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.75D));
            this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 22.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (this.level().isClientSide && this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getX(), this.getY() + 2.1, this.getZ(), 0, 0.08, 0);
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.35F) this.spawnAtLocation(new ItemStack(ModItems.ENERGY_CELL.get()));
        }

        @Override
        protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT_VICTORIAN.get(); }
    }

    /** 4. Setor Brutalista — Entidade de Energia Pura (hunts heat & movement relentlessly). */
    public static class EnergyWraithEntity extends PalimpsestMobBase {
        public EnergyWraithEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "energy_wraith");
            this.xpReward = 20;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 40.0D).add(Attributes.MOVEMENT_SPEED, 0.34D)
                    .add(Attributes.ATTACK_DAMAGE, 8.0D).add(Attributes.FOLLOW_RANGE, 56.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.95D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            this.fallDistance = 0.0F;
            if (this.getDeltaMovement().y < -0.15) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.65, 1.0));
            }
            if (this.level().isClientSide && this.random.nextInt(2) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.9,
                        this.getY() + 1.1,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.9, 0, 0.04, 0);
            }
        }
    }

    /** 5. Setor Aquático — Criatura Cega dos Aquedutos (territorial amphibious hunter). */
    public static class AqueductStalkerEntity extends PalimpsestMobBase {
        public AqueductStalkerEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "aqueduct_stalker");
            this.xpReward = 18;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 46.0D).add(Attributes.MOVEMENT_SPEED, 0.32D)
                    .add(Attributes.ATTACK_DAMAGE, 8.5D).add(Attributes.ARMOR, 5.0D).add(Attributes.FOLLOW_RANGE, 44.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
            this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.9D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) { return false; }
    }

    /** 6. Silicon Life — tall asymmetric cybernetic predator with erratic lunges. */
    public static class SiliconLifeEntity extends PalimpsestMobBase {
        private int dashCooldown = 50;

        public SiliconLifeEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level, "silicon_life");
            this.xpReward = 22;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 56.0D).add(Attributes.MOVEMENT_SPEED, 0.31D)
                    .add(Attributes.ATTACK_DAMAGE, 10.0D).add(Attributes.ARMOR, 6.0D).add(Attributes.FOLLOW_RANGE, 46.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                    com.palimpsest.event.LivingEcosystemDirector::isSafeguardFaction));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && --dashCooldown <= 0 && this.onGround() && this.distanceToSqr(target) < 225.0) {
                dashCooldown = 55 + this.random.nextInt(40);
                Vec3 dir = target.position().subtract(this.position()).normalize();
                double side = (this.random.nextBoolean() ? 1.0 : -1.0) * 0.35;
                this.setDeltaMovement(dir.x * 0.95 - dir.z * side, 0.34, dir.z * 0.95 + dir.x * side);
                this.hurtMarked = true;
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
            super.dropCustomDeathLoot(level, source, recent);
            if (this.random.nextFloat() < 0.45F) this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get()));
        }
    }
}
