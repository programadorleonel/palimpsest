package com.palimpsest.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * v1.3.0 Tiered Cyber-Brutalist Storage Containers — 5 distinct physical formats, sizes & tech tiers!
 *  - Tier 1: Caixa de Suprimentos de Sucata (18 slots / 9x2, compact bolted crate)
 *  - Tier 2: Cofre Hidráulico de Latão      (27 slots / 9x3, wide reinforced strongbox)
 *  - Tier 3: Armário Vertical de Aço        (36 slots / 9x4, tall sleek wall locker)
 *  - Tier 4: Cofre de Carga Toha Heavy      (45 slots / 9x5, blast-proof bulkhead container)
 *  - Tier 5: Câmara Quântica                (54 slots / 9x6, single-block double-chest stasis vault!)
 */
public class PalimpsestStorageBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public enum StorageTier {
        SCRAP_CRATE("scrap_crate", 2, "Caixa de Suprimentos (18 slots)",
                Block.box(1, 0, 1, 15, 11, 15), Block.box(1, 0, 1, 15, 11, 15)),
        BRASS_LOCKBOX("brass_lockbox", 3, "Cofre Hidráulico de Latão (27 slots)",
                Block.box(0.5, 0, 2, 15.5, 12, 14), Block.box(2, 0, 0.5, 14, 12, 15.5)),
        STEEL_LOCKER("steel_locker", 4, "Armário Vertical de Aço (36 slots)",
                Block.box(1, 0, 2, 15, 16, 14), Block.box(2, 0, 1, 14, 16, 15)),
        TOHA_VAULT("toha_vault", 5, "Cofre de Carga Toha Heavy (45 slots)",
                Block.box(0, 0, 0, 16, 15, 16), Block.box(0, 0, 0, 16, 15, 16)),
        QUANTUM_ARCHIVE("quantum_archive", 6, "Câmara Quântica (54 slots)",
                Block.box(1, 0, 1, 15, 15, 15), Block.box(1, 0, 1, 15, 15, 15));

        public final String key;
        public final int rows;
        public final int size;
        public final String defaultTitle;
        public final VoxelShape shapeNS;
        public final VoxelShape shapeEW;

        StorageTier(String key, int rows, String defaultTitle, VoxelShape shapeNS, VoxelShape shapeEW) {
            this.key = key;
            this.rows = rows;
            this.size = rows * 9;
            this.defaultTitle = defaultTitle;
            this.shapeNS = shapeNS;
            this.shapeEW = shapeEW;
        }

        public MenuType<ChestMenu> menuType() {
            return switch (rows) {
                case 2 -> MenuType.GENERIC_9x2;
                case 3 -> MenuType.GENERIC_9x3;
                case 4 -> MenuType.GENERIC_9x4;
                case 5 -> MenuType.GENERIC_9x5;
                default -> MenuType.GENERIC_9x6;
            };
        }

        public static StorageTier byKey(String k) {
            for (StorageTier t : values()) {
                if (t.key.equals(k)) return t;
            }
            return BRASS_LOCKBOX;
        }
    }

    public static final MapCodec<PalimpsestStorageBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.fieldOf("tier").forGetter(b -> b.tier.key),
            propertiesCodec()
    ).apply(inst, (tierKey, props) -> new PalimpsestStorageBlock(StorageTier.byKey(tierKey), props)));

    private final StorageTier tier;

    public PalimpsestStorageBlock(StorageTier tier, Properties props) {
        super(props);
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public StorageTier getTier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Direction dir = state.getValue(FACING);
        return (dir == Direction.EAST || dir == Direction.WEST) ? tier.shapeEW : tier.shapeNS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PalimpsestStorageBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof PalimpsestStorageBlockEntity storage && player instanceof ServerPlayer sp) {
            sp.openMenu(storage);
            if (tier == StorageTier.QUANTUM_ARCHIVE) {
                level.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 0.7F, 1.35F);
            } else if (tier.rows >= 4) {
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.75F, 0.85F);
            } else {
                level.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.8F, 0.95F);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof PalimpsestStorageBlockEntity storage) {
                Containers.dropContents(level, pos, storage);
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
}
