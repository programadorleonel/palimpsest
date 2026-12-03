package com.palimpsest.entity;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.sound.ModSounds;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

public class BuilderEntity extends PathfinderMob implements GeoEntity {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.builder.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.builder.walk");
    private static final RawAnimation BUILD = RawAnimation.begin().thenPlay("animation.builder.build");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public BuilderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 320.0D).add(Attributes.MOVEMENT_SPEED, 0.17D)
                .add(Attributes.ARMOR, 14.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new RepairGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double dist) { return false; }

    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.AMBIENT_BRUTALIST.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.IRON_GOLEM_HURT; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        AnimationController<BuilderEntity> move = new AnimationController<>(this, "move_controller", 4, s -> s.setAndContinue(s.isMoving() ? WALK : IDLE));
        move.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        move.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });

        AnimationController<BuilderEntity> work = new AnimationController<>(this, "work_controller", 2, s -> PlayState.STOP).triggerableAnim("build", BUILD);
        work.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        work.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });

        c.add(move);
        c.add(work);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }

    private static class RepairGoal extends Goal {
        private final BuilderEntity b;
        private int cd = 80;
        private int work = 0;
        private BlockPos pos;

        RepairGoal(BuilderEntity b) { this.b = b; this.setFlags(EnumSet.of(Flag.LOOK)); }

        @Override
        public boolean canUse() {
            if (--cd > 0) return false;
            BlockPos o = b.blockPosition();
            for (int i = 0; i < 10; i++) {
                int dx = b.random.nextInt(7) - 3;
                int dz = b.random.nextInt(7) - 3;
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
                BlockPos c = o.offset(dx, b.random.nextInt(3) - 1, dz);
                if (b.level().getBlockState(c).isAir()
                        && (!b.level().getBlockState(c.below()).isAir()
                            || !b.level().getBlockState(c.north()).isAir()
                            || !b.level().getBlockState(c.south()).isAir()
                            || !b.level().getBlockState(c.east()).isAir()
                            || !b.level().getBlockState(c.west()).isAir())) {
                    pos = c;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() { work = 38; b.triggerAnim("work_controller", "build"); }

        @Override
        public boolean canContinueToUse() { return work > 0 && pos != null; }

        @Override
        public void tick() {
            work--;
            if (pos == null || !(b.level() instanceof ServerLevel sl)) return;
            b.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (work % 5 == 0) {
                // Visible welding spark beam stretching from the Colossal Builder's tool arm to the repaired block!
                double sx = b.getX(), sy = b.getY() + b.getBbHeight() * 0.55, sz = b.getZ();
                double tx = pos.getX() + 0.5, ty = pos.getY() + 0.5, tz = pos.getZ() + 0.5;
                for (int k = 1; k <= 5; k++) {
                    double frac = k / 5.0;
                    sl.sendParticles(k == 5 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD,
                            sx + (tx - sx) * frac, sy + (ty - sy) * frac, sz + (tz - sz) * frac,
                            k == 5 ? 8 : 1, 0.15, 0.15, 0.15, 0.04);
                }
            }
            if (work == 1 && sl.getBlockState(pos).isAir()) {
                BlockState st = switch (b.random.nextInt(4)) {
                    case 0 -> ModBlocks.MACHINERY_CORE.get().defaultBlockState();
                    case 1 -> ModBlocks.BRASS_GEARWORK.get().defaultBlockState();
                    case 2 -> ModBlocks.DARK_STRUCTURAL_STEEL.get().defaultBlockState();
                    default -> ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState();
                };
                sl.setBlock(pos, st, 3);
                sl.playSound(null, pos, ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 1.1F, 0.85F);
            }
        }

        @Override
        public void stop() { pos = null; cd = 120 + b.random.nextInt(120); }
    }
}
