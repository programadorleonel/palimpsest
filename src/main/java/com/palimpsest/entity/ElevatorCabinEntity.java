package com.palimpsest.entity;

import com.palimpsest.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Physical 3D Rideable Megastructure Elevator Cabin Entity (GeckoLib animated).
 * Smoothly glides vertically along megastructure guide rails at ~9.6 m/s with ease-in/out,
 * rail sparks, industrial hum, and automatic docking at the destination elevator_platform!
 */
public class ElevatorCabinEntity extends Entity implements GeoEntity {

    private static final EntityDataAccessor<Float> DATA_TARGET_Y =
            SynchedEntityData.defineId(ElevatorCabinEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_DIR =
            SynchedEntityData.defineId(ElevatorCabinEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.elevator_cabin.idle");
    private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("animation.elevator_cabin.move");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int idleTicks = 0;

    public ElevatorCabinEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void configureTrip(double targetY, int dir) {
        this.entityData.set(DATA_TARGET_Y, (float) targetY);
        this.entityData.set(DATA_DIR, dir);
        this.idleTicks = 0;
    }

    public void setTargetY(double targetY) {
        this.entityData.set(DATA_TARGET_Y, (float) targetY);
        this.entityData.set(DATA_DIR, targetY >= this.getY() ? 1 : -1);
        this.idleTicks = 0;
    }

    public double getTargetY() { return this.entityData.get(DATA_TARGET_Y); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TARGET_Y, 64.0F);
        builder.define(DATA_DIR, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(DATA_TARGET_Y, tag.getFloat("target_y"));
        this.entityData.set(DATA_DIR, tag.getInt("dir"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("target_y", this.entityData.get(DATA_TARGET_Y));
        tag.putInt("dir", this.entityData.get(DATA_DIR));
    }

    @Override
    public boolean canBeCollidedWith() { return true; }

    @Override
    public boolean isPickable() { return true; }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return this.position().add(0.0, 0.35, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        this.fallDistance = 0.0F;

        double targetY = getTargetY();
        double diff = targetY - this.getY();

        if (Math.abs(diff) > 0.12) {
            double speed = Math.min(0.55, Math.max(0.14, Math.abs(diff) * 0.22));
            double vy = Math.signum(diff) * speed;
            this.setDeltaMovement(0.0, vy, 0.0);
            this.move(MoverType.SELF, new Vec3(0.0, vy, 0.0));
            this.idleTicks = 0;

            for (Entity p : this.getPassengers()) {
                p.fallDistance = 0.0F;
            }

            if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
                if (this.tickCount % 12 == 0) {
                    sl.playSound(null, this.blockPosition(), ModSounds.AMBIENT_VERTICAL.get(), SoundSource.BLOCKS, 0.45F, 1.35F);
                }
                if (this.tickCount % 3 == 0) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            this.getX() + (this.random.nextBoolean() ? 1.1 : -1.1),
                            this.getY() + 0.5,
                            this.getZ() + (this.random.nextBoolean() ? 1.1 : -1.1),
                            2, 0.05, 0.15, 0.05, 0.02);
                }
            }
        } else {
            // Arrived cleanly at destination landing!
            if (this.entityData.get(DATA_DIR) != 0) {
                this.setPos(this.getX(), targetY, this.getZ());
                this.setDeltaMovement(Vec3.ZERO);
                this.entityData.set(DATA_DIR, 0);
                if (!this.level().isClientSide) {
                    this.level().playSound(null, this.blockPosition(), ModSounds.SHIELD_BLOCK.get(), SoundSource.BLOCKS, 0.9F, 0.95F);
                    for (Entity p : new java.util.ArrayList<>(this.getPassengers())) {
                        p.stopRiding();
                        p.setPos(this.getX(), targetY + 0.15, this.getZ());
                        p.fallDistance = 0.0F;
                    }
                }
            }
            if (!this.level().isClientSide) {
                idleTicks++;
                if (idleTicks > 25 && this.getPassengers().isEmpty()) {
                    this.discard();
                }
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "cabin_controller", 2, state -> {
            boolean moving = this.entityData.get(DATA_DIR) != 0;
            return state.setAndContinue(moving ? MOVE : IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }
}
