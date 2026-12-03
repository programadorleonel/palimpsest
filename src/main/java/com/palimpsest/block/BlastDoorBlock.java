package com.palimpsest.block;

import com.mojang.serialization.MapCodec;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Heavy Industrial Mega-Structural Containment Blast Door:
 *  - ALWAYS visible immediately upon chunk generation/loading via native baked MODEL geometry
 *    (NEVER invisible waiting for a BlockEntity tick!), plus smooth sliding animation via BlastDoorRenderer!
 *  - Multi-Block Synchronized: clicking ANY module opens the entire contiguous monumental portal together.
 *  - Sequential Corridor Wave: opening a portal cascades sequentially down subsequent blast doors along
 *    the corridor/tunnel axis (up to 96 blocks!) with staggered hydraulic audio & electric sparks!
 */
public class BlastDoorBlock extends BaseEntityBlock {

    public static final MapCodec<BlastDoorBlock> CODEC = simpleCodec(BlastDoorBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    private static final VoxelShape CLOSED_NS = Block.box(0, 0, 5, 16, 16, 11);
    private static final VoxelShape CLOSED_EW = Block.box(5, 0, 0, 11, 16, 16);
    private static final VoxelShape OPEN_FRAME_NS = Shapes.or(
            Block.box(0, 0, 5, 2, 16, 11),
            Block.box(14, 0, 5, 16, 16, 11),
            Block.box(0, 14, 5, 16, 16, 11)
    );
    private static final VoxelShape OPEN_FRAME_EW = Shapes.or(
            Block.box(5, 0, 0, 11, 16, 2),
            Block.box(5, 0, 14, 11, 16, 16),
            Block.box(5, 14, 0, 11, 16, 16)
    );

    public BlastDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /**
     * Returns RenderShape.MODEL so doors ALWAYS render immediately with full armored geometry
     * on worldgen/chunk load (compatible with Sodium/Iris/Distant Horizons even before BlockEntity sync!).
     * BlastDoorRenderer overlays the sliding hydraulic leaves smoothly during open/close motion!
     */
    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        boolean ew = (f == Direction.EAST || f == Direction.WEST);
        if (state.getValue(OPEN)) {
            return ew ? SharedVoxelShapes.DOOR_OPEN_FRAME_EW : SharedVoxelShapes.DOOR_OPEN_FRAME_NS;
        }
        return ew ? SharedVoxelShapes.SLAB_6_EW : SharedVoxelShapes.SLAB_6_NS;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(OPEN)) return SharedVoxelShapes.EMPTY;
        Direction f = state.getValue(FACING);
        return (f == Direction.EAST || f == Direction.WEST) ? SharedVoxelShapes.SLAB_6_EW : SharedVoxelShapes.SLAB_6_NS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            boolean nextOpen = !state.getValue(OPEN);
            togglePortalAndCascade(sl, pos, state.getValue(FACING), nextOpen, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel sl, BlockPos pos, RandomSource random) {
        // Sequential corridor cascade trigger with 3-phase hydraulic/slide/seal acoustics!
        boolean wantOpen = !state.getValue(OPEN);
        toggleContiguousPortal(sl, pos, wantOpen);
        sl.playSound(null, pos, ModSounds.DOOR_HYDRAULIC_UNLOCK.get(), SoundSource.BLOCKS, 0.80F, wantOpen ? 1.12F : 0.88F);
        sl.playSound(null, pos, wantOpen ? ModSounds.DOOR_HEAVY_SLIDE.get() : ModSounds.DOOR_IMPACT_SEAL.get(),
                SoundSource.BLOCKS, 0.90F, wantOpen ? 1.0F : 0.92F);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 10, 0.4, 0.4, 0.4, 0.06);
    }

    /** Opens/closes the entire contiguous multi-block doorway AND triggers sequential doors down the corridor! */
    private void togglePortalAndCascade(ServerLevel sl, BlockPos origin, Direction facing, boolean nextOpen, boolean cascadeCorridor) {
        int toggled = toggleContiguousPortal(sl, origin, nextOpen);
        if (toggled == 0) return;

        // Multi-Phase Mega-Structural Door Acoustics: Hydraulic Unlock -> Heavy Rail Slide -> Seismic Impact Seal!
        sl.playSound(null, origin, ModSounds.DOOR_HYDRAULIC_UNLOCK.get(), SoundSource.BLOCKS, 0.92F, nextOpen ? 1.08F : 0.90F);
        sl.playSound(null, origin, ModSounds.DOOR_HEAVY_SLIDE.get(), SoundSource.BLOCKS, 0.88F, nextOpen ? 1.02F : 0.84F);
        if (!nextOpen) {
            sl.playSound(null, origin, ModSounds.DOOR_IMPACT_SEAL.get(), SoundSource.BLOCKS, 1.05F, 0.94F);
        }
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 0.5, 16, 0.6, 0.8, 0.6, 0.08);

        if (!cascadeCorridor) return;

        // Scan forward & backward along the corridor axis (up to 96 blocks) and schedule sequential wave openings!
        Direction[] axes = {facing, facing.getOpposite(), facing.getClockWise(), facing.getCounterClockWise()};
        Set<Long> scheduledGates = new HashSet<>();
        for (Direction dir : axes) {
            int wave = 1;
            for (int dist = 4; dist <= 96; dist += 2) {
                BlockPos probe = origin.relative(dir, dist);
                if (!sl.isLoaded(probe)) break;
                // Check slight vertical offset (-2..+2) in case corridor steps up/down
                BlockPos found = null;
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos pUp = probe.above(dy);
                    if (sl.getBlockState(pUp).is(this) && sl.getBlockState(pUp).getValue(OPEN) != nextOpen) {
                        found = pUp; break;
                    }
                    if (dy > 0) {
                        BlockPos pDn = probe.below(dy);
                        if (sl.getBlockState(pDn).is(this) && sl.getBlockState(pDn).getValue(OPEN) != nextOpen) {
                            found = pDn; break;
                        }
                    }
                }
                if (found != null) {
                    long gateBucket = BlockPos.asLong(found.getX() >> 2, found.getY() >> 2, found.getZ() >> 2);
                    if (scheduledGates.add(gateBucket)) {
                        sl.scheduleTick(found, this, wave * 7);
                        wave++;
                        dist += 4; // Jump past current gate thickness
                    }
                }
            }
        }
    }

    private int toggleContiguousPortal(ServerLevel sl, BlockPos start, boolean nextOpen) {
        Queue<BlockPos> q = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        q.add(start);
        visited.add(start);
        int count = 0;

        while (!q.isEmpty() && count < 64) {
            BlockPos cur = q.poll();
            BlockState st = sl.getBlockState(cur);
            if (!st.is(this)) continue;
            if (st.getValue(OPEN) != nextOpen) {
                // UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE (18): zero cascading neighbor block-updates!
                sl.setBlock(cur, st.setValue(OPEN, nextOpen), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                count++;
            }
            for (Direction d : Direction.values()) {
                BlockPos nb = cur.relative(d);
                if (!visited.contains(nb) && sl.getBlockState(nb).is(this)) {
                    visited.add(nb);
                    q.add(nb);
                }
            }
        }
        return count;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlastDoorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, ModBlockEntities.BLAST_DOOR.get(), BlastDoorBlockEntity::clientTick) : null;
    }
}
