package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 3D Architectural Lighting Fixtures tailored to each PALIMPSEST era:
 * - SLIT: recessed brutalist megastructure neon light slit
 * - FLOODLIGHT: industrial caged spotlight fixture
 * - VICTORIAN_LAMP: ornate brass steam-era street lantern
 * - BRAZIER: carved classical marble fire brazier with rising embers
 */
public class ArchitecturalLightBlock extends Block {

    public enum FixtureKind {
        SLIT, FLOODLIGHT, VICTORIAN_LAMP, BRAZIER
    }

    private static final VoxelShape SHAPE_SLIT = Block.box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape SHAPE_FLOODLIGHT = Block.box(2, 0, 2, 14, 14, 14);
    private static final VoxelShape SHAPE_VICTORIAN = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape SHAPE_BRAZIER = Block.box(2, 0, 2, 14, 13, 14);

    private final FixtureKind kind;

    public ArchitecturalLightBlock(FixtureKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (kind) {
            case SLIT -> SHAPE_SLIT;
            case FLOODLIGHT -> SHAPE_FLOODLIGHT;
            case VICTORIAN_LAMP -> SHAPE_VICTORIAN;
            case BRAZIER -> SHAPE_BRAZIER;
        };
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind == FixtureKind.BRAZIER && random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.FLAME,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                    pos.getY() + 0.92,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                    0.0, 0.03, 0.0);
        } else if (kind == FixtureKind.VICTORIAN_LAMP && random.nextInt(8) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5,
                    pos.getY() + 0.8,
                    pos.getZ() + 0.5,
                    0.0, 0.015, 0.0);
        }
    }
}
