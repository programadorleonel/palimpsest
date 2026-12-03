package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inverted-gravity quantum anomaly plate found in the Abyssal Void and Labyrinth Stairs.
 * Stepping onto it momentarily inverts gravity, launching entities upward in silent suspension.
 */
public class AnomalyPadBlock extends Block {

    public AnomalyPadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide && entity instanceof LivingEntity living && !living.hasEffect(MobEffects.LEVITATION)) {
            living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 70, 2, false, true));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(
                    ParticleTypes.REVERSE_PORTAL,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                    pos.getY() + 1.1,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                    0.0, 0.14, 0.0
            );
        }
    }
}
