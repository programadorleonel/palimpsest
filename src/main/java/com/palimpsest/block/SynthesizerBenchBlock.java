package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Interactive Survival Fabrication Bench (Bancada Sintetizadora).
 * Right-Click opens the graphical SynthesizerScreen (also accessible via [K]).
 */
public class SynthesizerBenchBlock extends Block {

    public static final IntegerProperty BLUEPRINT = IntegerProperty.create("blueprint", 0, 11);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public SynthesizerBenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BLUEPRINT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BLUEPRINT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            // Shift+Right-Click opens native 3x3 Crafting Grid with ALL 140 PALIMPSEST recipes auto-unlocked & auto-fillable!
            if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer sp) {
                IndustrialFabricatorBlock.openForPlayer(sp, level, pos, false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                com.palimpsest.client.ui.PalimpsestMenuKeys.openSynthesizerClient();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
}
