package com.palimpsest.block;

import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Survival Sector Respawn Anchor — sets the player's respawn coordinate inside PALIMPSEST,
 * restores health & hunger, and purges corruption/poison effects.
 */
public class SectorAnchorBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public SectorAnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    pos.getY() + 1.0,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.04, 0.0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.setRespawnPosition(level.dimension(), pos.above(), sp.getYRot(), true, true);
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().eat(12, 1.0F);
            sp.removeEffect(MobEffects.POISON);
            sp.removeEffect(MobEffects.WITHER);
            sp.removeEffect(MobEffects.DARKNESS);
            sp.removeEffect(MobEffects.WEAKNESS);
            sp.removeEffect(MobEffects.DIG_SLOWDOWN);

            level.playSound(null, pos, ModSounds.HEAL_INJECT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 28, 0.5, 0.7, 0.5, 0.06);
            }
            sp.displayClientMessage(Component.literal("[ÂNCORA DE SETOR] Ponto de renascimento sincronizado em "
                    + pos.getX() + ", " + (pos.getY() + 1) + ", " + pos.getZ() + " — Sinais vitais restaurados!")
                    .withStyle(ChatFormatting.GOLD), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
