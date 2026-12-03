package com.palimpsest.block;

import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pressurized Victorian / Brutalist industrial steam outlet emitting rising plumes of vapor.
 */
public class SteamVentBlock extends Block {

    public SteamVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            level.addParticle(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
                    pos.getY() + 1.05,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
                    (random.nextDouble() - 0.5) * 0.02,
                    0.12 + random.nextDouble() * 0.06,
                    (random.nextDouble() - 0.5) * 0.02
            );
        }
        if (random.nextInt(120) == 0) {
            level.playLocalSound(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    ModSounds.AMBIENT_VICTORIAN.get(),
                    SoundSource.BLOCKS, 0.25F, 1.15F, false
            );
        }
    }
}
