package com.palimpsest.block;

import com.mojang.serialization.MapCodec;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Diegetic Holographic Lore Wall Panel.
 * Projects translucent fullbright scanlines, subtle horizontal glitch jitter, and PALIMPSEST lore text
 * onto its front face via HologramWallRenderer. Right-clicking decodes the full log & boosts Memory Sync.
 */
public class HologramWallBlock extends BaseEntityBlock {

    public static final MapCodec<HologramWallBlock> CODEC = simpleCodec(HologramWallBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 12, 16, 16, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 0, 16, 16, 4);
    private static final VoxelShape SHAPE_WEST = Block.box(12, 0, 0, 16, 16, 16);
    private static final VoxelShape SHAPE_EAST = Block.box(0, 0, 0, 4, 16, 16);

    public HologramWallBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HologramWallBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof HologramWallBlockEntity holo) {
            HologramWallBlockEntity.LoreEntry entry = holo.getLoreEntry();
            sp.displayClientMessage(Component.literal("═══ " + entry.header() + " ═══").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
            sp.displayClientMessage(Component.literal(entry.fullMessage()).withStyle(ChatFormatting.GOLD), false);

            PalimpsestProgressData data = sp.getData(ModAttachments.PROGRESS);
            if (data.memorySyncPercent() < 100) {
                int next = Math.min(100, data.memorySyncPercent() + 5);
                PalimpsestProgressData updated = data.withGeneProgress(next >= 100 || data.hasGeneAuthorization(), next);
                sp.setData(ModAttachments.PROGRESS, updated);
                PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
                sp.displayClientMessage(Component.literal("[SINCRONIA DE MEMÓRIA +5% → " + next + "%]").withStyle(ChatFormatting.DARK_AQUA), true);
            }
            com.palimpsest.quest.PalimpsestQuests.completeQuest(sp, 0);

            level.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 0.85F, 1.05F);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.35, 0.35, 0.35, 0.02);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
