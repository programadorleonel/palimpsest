package com.palimpsest.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Industrial Elevator Call Panel mounted beside every shaft entrance.
 *  - Right-Click: Launches the adjacent elevator UP to the next landing.
 *  - Shift + Right-Click: Launches the adjacent elevator DOWN to the landing below.
 */
public class ElevatorCallButtonBlock extends HorizontalDirectionalBlock {

    public static final com.mojang.serialization.MapCodec<ElevatorCallButtonBlock> CODEC =
            simpleCodec(ElevatorCallButtonBlock::new);

    private static final VoxelShape SHAPE = Block.box(2, 2, 2, 14, 14, 14);

    public ElevatorCallButtonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            BlockPos nearestPlatform = findNearbyPlatform(sl, pos);
            if (nearestPlatform == null) {
                player.displayClientMessage(Component.literal("[PAINEL DE ELEVADOR] Nenhuma plataforma de elevador adjacente (raio 5m).")
                        .withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.SUCCESS;
            }
            int dir = player.isShiftKeyDown() ? -1 : 1;
            if (!ElevatorPlatformBlock.launchElevator(sl, nearestPlatform, player, dir)) {
                if (!ElevatorPlatformBlock.launchElevator(sl, nearestPlatform, player, -dir)) {
                    player.displayClientMessage(Component.literal("[PAINEL DE ELEVADOR] Sem andar conectado acima ou abaixo.")
                            .withStyle(ChatFormatting.YELLOW), true);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static BlockPos findNearbyPlatform(Level level, BlockPos origin) {
        for (int dy = -2; dy <= 1; dy++) {
            for (int r = 1; r <= 5; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos c = origin.offset(dx, dy, dz);
                        if (level.getBlockState(c).is(ModBlocks.ELEVATOR_PLATFORM.get())) return c;
                    }
                }
            }
        }
        return null;
    }
}
