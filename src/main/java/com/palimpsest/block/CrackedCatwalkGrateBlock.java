package com.palimpsest.block;

import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * v1.2.0 Reactive Environmental Hazard: Cracked Unstable Catwalk Grate!
 * Stepping on it triggers a metallic stress creak + spark shower and schedules a 14-tick (0.7s) collapse,
 * shattering into debris if the player lingers — creating genuine traversal tension across ruined chasms!
 */
public class CrackedCatwalkGrateBlock extends Block {

    public static final BooleanProperty STRESSED = BooleanProperty.create("stressed");

    public CrackedCatwalkGrateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STRESSED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRESSED);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide && entity instanceof Player p && !p.isCrouching() && !p.isCreative() && !p.isSpectator()) {
            if (!state.getValue(STRESSED)) {
                level.setBlock(pos, state.setValue(STRESSED, true), Block.UPDATE_CLIENTS);
                level.scheduleTick(pos, this, 14);
                level.playSound(null, pos, ModSounds.DISTANT_STRUCTURE_GROAN.get(), SoundSource.BLOCKS, 0.55F, 1.65F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 8, 0.35, 0.08, 0.35, 0.05);
                }
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STRESSED)) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.35, 0.2, 0.35, 0.12);
            level.playSound(null, pos, SoundEvents.METAL_BREAK, SoundSource.BLOCKS, 1.0F, 0.72F);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
}
