package com.palimpsest.entity;

import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Shared GeckoLib animated base for PALIMPSEST enemies.
 * Includes cavernous reverb footsteps, full GeckoLib 4.7.6 Sound & Particle Keyframe handlers,
 * and salvage drops feeding the PALIMPSEST survival loop.
 */
public abstract class PalimpsestMobBase extends Monster implements GeoEntity {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final RawAnimation idleAnim;
    private final RawAnimation walkAnim;
    private final RawAnimation attackAnim;
    private final RawAnimation specialAnim;

    protected PalimpsestMobBase(EntityType<? extends Monster> type, Level level, String animKey) {
        super(type, level);
        this.idleAnim = RawAnimation.begin().thenLoop("animation." + animKey + ".idle");
        this.walkAnim = RawAnimation.begin().thenLoop("animation." + animKey + ".walk");
        this.attackAnim = RawAnimation.begin().thenPlay("animation." + animKey + ".attack");
        this.specialAnim = RawAnimation.begin().thenPlay("animation." + animKey + ".special");
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.ENEMY_DISTANT_STEP.get(), 0.75F, 0.75F + this.random.nextFloat() * 0.25F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            this.triggerAnim("action_controller", "attack");
        }
        return hit;
    }

    protected void triggerSpecialAnim() {
        if (!this.level().isClientSide) {
            this.triggerAnim("action_controller", "special");
        }
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextFloat() < 0.65F) {
            this.spawnAtLocation(new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), 1 + this.random.nextInt(2)));
        }
        if (this.random.nextFloat() < 0.30F) {
            this.spawnAtLocation(new ItemStack(ModItems.DATA_CONDUCTOR.get(), 1));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<PalimpsestMobBase> moveCtrl = new AnimationController<>(this, "move_controller", 3, state -> {
            if (state.isMoving()) return state.setAndContinue(this.walkAnim);
            return state.setAndContinue(this.idleAnim);
        });
        attachKeyframeHandlers(moveCtrl);

        AnimationController<PalimpsestMobBase> actionCtrl = new AnimationController<>(this, "action_controller", 1, state -> PlayState.STOP)
                .triggerableAnim("attack", this.attackAnim)
                .triggerableAnim("special", this.specialAnim);
        attachKeyframeHandlers(actionCtrl);

        controllers.add(moveCtrl);
        controllers.add(actionCtrl);
    }

    private void attachKeyframeHandlers(AnimationController<PalimpsestMobBase> ctrl) {
        ctrl.setSoundKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientKeyframeHandler.playEntitySound(this, event.getKeyframeData().getSound());
            }
        });
        ctrl.setParticleKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientKeyframeHandler.spawnEntityParticle(this, event.getKeyframeData().getEffect());
            }
        });
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
