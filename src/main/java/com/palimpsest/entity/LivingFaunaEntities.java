package com.palimpsest.entity;

import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.fluids.FluidType;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Supplier;

/**
 * 6 Living Ecosystem Fauna bringing the Megastructure Sectors to life!
 * Each features bespoke articulated 3D GeckoLib models, ambient behaviors, and survival loot drops.
 */
public final class LivingFaunaEntities {

    private LivingFaunaEntities() {}

    public abstract static class BaseLivingFauna extends PathfinderMob implements GeoEntity {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private final RawAnimation idleAnim;
        private final RawAnimation walkAnim;
        private final Supplier<? extends Item> primaryDrop;
        private final Supplier<? extends Item> secondaryDrop;
        private final boolean hoverer;

        protected BaseLivingFauna(
                EntityType<? extends PathfinderMob> type,
                Level level,
                String key,
                Supplier<? extends Item> primaryDrop,
                Supplier<? extends Item> secondaryDrop,
                boolean hoverer
        ) {
            super(type, level);
            this.idleAnim = RawAnimation.begin().thenLoop("animation." + key + ".idle");
            this.walkAnim = RawAnimation.begin().thenLoop("animation." + key + ".walk");
            this.primaryDrop = primaryDrop;
            this.secondaryDrop = secondaryDrop;
            this.hoverer = hoverer;
            if (hoverer) {
                this.setNoGravity(true);
            }
        }

        @Override
        public boolean isEffectiveAi() {
            return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (hoverer && !this.level().isClientSide) {
                // Smooth gentle floating oscillation & vertical drift without plunging into abysses
                double phase = (this.tickCount + this.getId() * 13) * 0.08;
                double vy = Math.sin(phase) * 0.04;
                if (!this.level().getBlockState(this.blockPosition().below(2)).isAir()) {
                    vy = Math.max(vy, 0.05);
                } else if (this.level().getBlockState(this.blockPosition().below(8)).isAir()) {
                    vy = Math.min(vy, -0.02);
                }
                this.setDeltaMovement(this.getDeltaMovement().x * 0.92, vy, this.getDeltaMovement().z * 0.92);
                this.fallDistance = 0.0F;
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            this.spawnAtLocation(new ItemStack(primaryDrop.get(), 1 + this.random.nextInt(2)));
            if (this.random.nextFloat() < 0.55F) {
                this.spawnAtLocation(new ItemStack(secondaryDrop.get(), 1));
            }
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            AnimationController<BaseLivingFauna> ctrl = new AnimationController<>(this, "move_controller", 3, state ->
                    state.setAndContinue(state.isMoving() || hoverer ? walkAnim : idleAnim));
            ctrl.setSoundKeyframeHandler(ev -> {
                if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound());
            });
            ctrl.setParticleKeyframeHandler(ev -> {
                if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect());
            });
            controllers.add(ctrl);
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }

    /** 1. Maintenance Drone (Brutalist & Vertical Sectors) — hovering cyan-visor scanner drone. */
    public static class MaintenanceDroneEntity extends BaseLivingFauna {
        public MaintenanceDroneEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "maintenance_drone", ModItems.DATA_CONDUCTOR, ModItems.STRUCTURAL_SCRAP, true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 24.0D).add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.ARMOR, 4.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.9D, 30));
            this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 12.0F));
            this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        }

        @Override
        public boolean isEffectiveAi() {
            return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (this.level().isClientSide && this.tickCount % 14 == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.3, this.getZ(), 0, -0.02, 0);
            }
            // v1.2.0 Live Maintenance Drone Welding AI: hovers to nearby damaged gaps & visibly welds structural patches!
            if (!this.level().isClientSide && this.tickCount % 110 == 0 && this.level() instanceof ServerLevel sl) {
                net.minecraft.core.BlockPos center = this.blockPosition();
                for (int tries = 0; tries < 8; tries++) {
                    net.minecraft.core.BlockPos target = center.offset(
                            this.random.nextInt(5) - 2, this.random.nextInt(3) - 2, this.random.nextInt(5) - 2);
                    if (sl.getBlockState(target).isAir()
                            && (!sl.getBlockState(target.north()).isAir() && !sl.getBlockState(target.south()).isAir()
                            || !sl.getBlockState(target.east()).isAir() && !sl.getBlockState(target.west()).isAir())) {
                        // Do not seal directly on top of a player
                        if (sl.getNearestPlayer(this, 3.0) == null) {
                            sl.setBlock(target, com.palimpsest.block.ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState(), 3);
                            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                    target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.06);
                            sl.playSound(null, target, ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 0.55F, 1.35F);
                        }
                        break;
                    }
                }
            }
        }
    }

    /** 2. Bioluminescent Ray (Aquatic Aqueducts) — gliding aquatic glowing manta/jellyfish ray. */
    public static class BiolumRayEntity extends BaseLivingFauna {
        public BiolumRayEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "biolum_ray", ModItems.BIOSYNTH_MEAT, ModItems.PURIFIED_ALGAE, true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 22.0D).add(Attributes.MOVEMENT_SPEED, 0.27D);
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) {
            return false;
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.95D, 25));
            this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        }
    }

    /** 3. Silicon Beetle (Brutalist & Abyssal Sectors) — skittish metallic scavenger beetle. */
    public static class SiliconBeetleEntity extends BaseLivingFauna {
        public SiliconBeetleEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "silicon_beetle", ModItems.STRUCTURAL_SCRAP, ModItems.BIOSYNTH_MEAT, false);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 18.0D).add(Attributes.MOVEMENT_SPEED, 0.34D).add(Attributes.ARMOR, 6.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7.0F, 1.2D, 1.45D));
            this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
            this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        }
    }

    /** 4. Quantum Moth (Classical Ruins & Labyrinth) — fluttering golden luminous moth. */
    public static class QuantumMothEntity extends BaseLivingFauna {
        public QuantumMothEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "quantum_moth", ModItems.EDIBLE_BIOLUM_MUSHROOM, ModItems.MEMORY_SHARD, true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 14.0D).add(Attributes.MOVEMENT_SPEED, 0.31D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.0D, 20));
            this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 10.0F));
        }

        @Override
        public boolean isEffectiveAi() {
            return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (this.level().isClientSide && this.tickCount % 12 == 0) {
                this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.4, this.getZ(), 0, 0.01, 0);
            }
        }
    }

    /** 5. Worker Automaton (Gothic Victorian Sector) — friendly brass helper robot handing over spare alloy. */
    public static class WorkerAutomatonEntity extends BaseLivingFauna {
        private int giftCooldown = 0;

        public WorkerAutomatonEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "worker_automaton", ModItems.BRASS_ALLOY, ModItems.STRUCTURAL_SCRAP, false);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 45.0D).add(Attributes.MOVEMENT_SPEED, 0.24D).add(Attributes.ARMOR, 8.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85D));
            this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
            this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        }

        @Override
        public boolean isEffectiveAi() {
            return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (giftCooldown > 0) giftCooldown--;
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!this.level().isClientSide && hand == InteractionHand.MAIN_HAND) {
                this.level().playSound(null, this.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 0.7F, 1.35F);
                if (giftCooldown <= 0) {
                    giftCooldown = 1200;
                    this.spawnAtLocation(new ItemStack(ModItems.BRASS_ALLOY.get(), 1));
                    player.displayClientMessage(Component.literal("[AUTÔMATO OPERÁRIO] *bipe metálico amigável* — Entregou 1x Liga de Latão excedente.")
                            .withStyle(ChatFormatting.GOLD), true);
                } else {
                    player.displayClientMessage(Component.literal("[AUTÔMATO OPERÁRIO] Calibrando engrenagens da Catedral...").withStyle(ChatFormatting.GRAY), true);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
    }

    /** 6. Cable Eel (Vertical Elevators & Abyssal Shafts) — undulating electric metallic eel gliding along cables. */
    public static class CableEelEntity extends BaseLivingFauna {
        public CableEelEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "cable_eel", ModItems.DATA_CONDUCTOR, ModItems.BIOSYNTH_MEAT, true);
        }

        public static AttributeSupplier.Builder createAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 28.0D).add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.ARMOR, 4.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.05D, 25));
            this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 5.0F, 1.1D, 1.3D));
        }

        @Override
        protected net.minecraft.sounds.SoundEvent getAmbientSound() {
            return SoundEvents.GUARDIAN_AMBIENT_LAND;
        }
    }
}
