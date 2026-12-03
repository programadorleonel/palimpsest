package com.palimpsest.block;

import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ReactorCoreBlock extends Block {

    public ReactorCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.1,
                    pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.1,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.1,
                    0.0, 0.04, 0.0
            );
        }
        if (random.nextInt(110) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    ModSounds.AMBIENT_BRUTALIST.get(),
                    SoundSource.BLOCKS, 0.3F, 0.9F, false
            );
        }
    }
}
