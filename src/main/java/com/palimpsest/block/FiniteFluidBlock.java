package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Finite-Volume Industrial Fluid Simulation (Cellular Automaton with Strict Mass Conservation, Levels 1..8).
 * Water Physics Overhaul style:
 *  - Gravity-first flow drops mass downward into air or partially filled fluid cells below.
 *  - Lateral hydrostatic pressure equalization spreads mass sideways without EVER creating infinite sources!
 *  - Variable height visual VoxelShape (2px to 16px) reflecting real fluid volume.
 */
public class FiniteFluidBlock extends Block {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 8);
    private static final VoxelShape[] LEVEL_SHAPES = new VoxelShape[9];
    private static final Direction[] HORIZONTALS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    static {
        for (int lvl = 1; lvl <= 8; lvl++) {
            LEVEL_SHAPES[lvl] = Block.box(0, 0, 0, 16, lvl * 2.0, 16);
        }
    }

    private final int flowTickDelay;
    private final boolean viscousOil;

    public FiniteFluidBlock(int flowTickDelay, boolean viscousOil, Properties properties) {
        super(properties);
        this.flowTickDelay = flowTickDelay;
        this.viscousOil = viscousOil;
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 8));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LEVEL_SHAPES[state.getValue(LEVEL)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, flowTickDelay);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, flowTickDelay);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (viscousOil) {
            entity.makeStuckInBlock(state, new Vec3(0.55D, 0.75D, 0.55D));
        } else {
            entity.clearFire();
            entity.fallDistance = 0.0F;
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int myLevel = state.getValue(LEVEL);

        // 1. GRAVITY PASS (strict mass conservation: drop straight down first!)
        BlockPos belowPos = pos.below();
        if (belowPos.getY() >= level.getMinBuildHeight()) {
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.isAir()) {
                level.setBlock(belowPos, state, 3);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                level.scheduleTick(belowPos, this, flowTickDelay);
                return;
            } else if (belowState.is(this)) {
                int belowLvl = belowState.getValue(LEVEL);
                if (belowLvl < 8) {
                    int transfer = Math.min(myLevel, 8 - belowLvl);
                    int rem = myLevel - transfer;
                    level.setBlock(belowPos, this.defaultBlockState().setValue(LEVEL, belowLvl + transfer), 3);
                    level.setBlock(pos, rem > 0 ? this.defaultBlockState().setValue(LEVEL, rem) : Blocks.AIR.defaultBlockState(), 3);
                    level.scheduleTick(belowPos, this, flowTickDelay);
                    if (rem > 0) level.scheduleTick(pos, this, flowTickDelay);
                    return;
                }
            }
        }

        // 2. LATERAL PRESSURE EQUALIZATION PASS (no infinite generation!)
        if (myLevel <= 1) {
            // Single unit only spills sideways if there's an immediate ledge drop-off
            int start = (int) ((level.getGameTime() + pos.getX() + pos.getZ()) & 3);
            for (int i = 0; i < 4; i++) {
                Direction d = HORIZONTALS[(start + i) & 3];
                BlockPos adj = pos.relative(d);
                if (level.getBlockState(adj).isAir() && level.getBlockState(adj.below()).isAir()) {
                    level.setBlock(adj, state, 3);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    level.scheduleTick(adj, this, flowTickDelay);
                    return;
                }
            }
            return;
        }

        // Find lowest horizontal neighbor (air = 0, same fluid = neighborLevel)
        int start = (int) ((level.getGameTime() + pos.getX() * 3L + pos.getZ() * 7L) & 3);
        BlockPos bestPos = null;
        int bestLvl = myLevel;

        for (int i = 0; i < 4; i++) {
            Direction d = HORIZONTALS[(start + i) & 3];
            BlockPos adj = pos.relative(d);
            BlockState adjState = level.getBlockState(adj);
            if (adjState.isAir()) {
                bestPos = adj;
                bestLvl = 0;
                break;
            } else if (adjState.is(this)) {
                int al = adjState.getValue(LEVEL);
                if (al < bestLvl - 1) {
                    bestLvl = al;
                    bestPos = adj;
                }
            }
        }

        if (bestPos != null && bestLvl < myLevel - 1) {
            int transfer = Math.max(1, (myLevel - bestLvl) / 2);
            int newMy = myLevel - transfer;
            int newAdj = bestLvl + transfer;

            level.setBlock(bestPos, this.defaultBlockState().setValue(LEVEL, newAdj), 3);
            level.setBlock(pos, newMy > 0 ? this.defaultBlockState().setValue(LEVEL, newMy) : Blocks.AIR.defaultBlockState(), 3);
            level.scheduleTick(bestPos, this, flowTickDelay);
            if (newMy > 0) level.scheduleTick(pos, this, flowTickDelay);
        }
    }
}
