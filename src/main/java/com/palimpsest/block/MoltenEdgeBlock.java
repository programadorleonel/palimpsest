package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Superheated melted rim left along the cylindrical walls of a GBE 256m beam excavation.
 * Emits residual orange-white plasma glow and cools back into aged megastructure steel over time.
 */
public class MoltenEdgeBlock extends Block {

    public MoltenEdgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity && !entity.fireImmune()) {
            entity.hurt(level.damageSources().hotFloor(), 1.5F);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.setBlock(pos, ModBlocks.AGED_CONCRETE.get().defaultBlockState(), 3);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + 1.02,
                    pos.getZ() + random.nextDouble(),
                    0.0, 0.04, 0.0);
        }
        if (random.nextInt(7) == 0) {
            level.addParticle(ParticleTypes.FLAME,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + 0.5,
                    pos.getZ() + random.nextDouble(),
                    0.0, 0.02, 0.0);
        }
    }
}
