package com.palimpsest.block;

import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Diegetic Megastructure Biome Teleporter Pillar placed across all 7 Sectors and at Spawn.
 * Shift + Right-Click cycles the destination Sector (0..6); Right-Click warps directly there!
 */
public class SectorBeaconBlock extends Block {

    public static final IntegerProperty TARGET_SECTOR = IntegerProperty.create("target_sector", 0, 17);

    public SectorBeaconBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TARGET_SECTOR, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TARGET_SECTOR);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    pos.getY() + 1.1 + random.nextDouble() * 0.8,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.08, 0.0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            com.palimpsest.client.ui.PalimpsestMenuKeys.openTeleportGuiClient();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
