package com.palimpsest.block;

import com.mojang.serialization.MapCodec;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

/**
 * Interactive Holographic NPC Shrine Altar (v1.1.0)!
 * Placed inside every Unique Safe Zone Enclave & Spawn Sanctuary.
 * Renders a floating translucent emissive 3D humanoid Hologram NPC (HologramAltarRenderer)
 * with zero heavy AI overhead. Right-clicking opens the BLAME! Deep Lore Archive & Advanced Hologram Missions!
 */
public class HologramAltarBlock extends BaseEntityBlock {

    public static final MapCodec<HologramAltarBlock> CODEC = simpleCodec(HologramAltarBlock::new);
    private static final VoxelShape PEDESTAL_SHAPE = Block.box(1, 0, 1, 15, 13, 15);

    public HologramAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return PEDESTAL_SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 0.7,
                    pos.getY() + 0.9 + rand.nextDouble() * 1.4,
                    pos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 0.7,
                    0.0, 0.03, 0.0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide && FMLEnvironment.dist.isClient()) {
            PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(level, pos);
            com.palimpsest.client.ui.PalimpsestMenuKeys.openLoreArchiveClient(sec, -1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HologramAltarBlockEntity(pos, state);
    }
}
