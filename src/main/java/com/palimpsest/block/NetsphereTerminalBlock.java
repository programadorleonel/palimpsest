package com.palimpsest.block;

import com.mojang.serialization.MapCodec;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.ModItems;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

public class NetsphereTerminalBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<NetsphereTerminalBlock> CODEC = simpleCodec(NetsphereTerminalBlock::new);

    public NetsphereTerminalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.ENCHANT,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 0.9,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.06, 0.0);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModItems.MEMORY_SHARD.get())) {
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                PalimpsestProgressData data = sp.getData(ModAttachments.PROGRESS);
                if (!sp.getAbilities().instabuild) stack.shrink(1);

                int next = Math.min(100, data.memorySyncPercent() + 25);
                boolean complete = next >= 100;
                PalimpsestProgressData updated = data.withGeneProgress(complete || data.hasGeneAuthorization(), next);
                sp.setData(ModAttachments.PROGRESS, updated);
                PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));

                com.palimpsest.quest.PalimpsestQuests.completeQuest(sp, 0);
                level.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 0.9F, complete ? 1.25F : 1.0F);
                ((ServerLevel) level).sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 22, 0.4, 0.5, 0.4, 0.05);

                if (complete) {
                    sp.displayClientMessage(Component.literal("[ARQUIVO 2089] PADRÃO QUÂNTICO ESTABILIZADO — A Rede reduziu perseguição direta. Chefes de Setor derrotados: "
                            + updated.defeatedMainBossCount() + "/3.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
                } else {
                    sp.displayClientMessage(Component.literal("[ARQUIVO 2089] Fragmento de Memória decodificado (" + next + "%).").withStyle(ChatFormatting.GOLD), false);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.is(ModItems.GRAVITATIONAL_BEAM_EMITTER.get())) {
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                GravitationalBeamEmitterItem.setEnergy(stack, GravitationalBeamEmitterItem.MAX_ENERGY);
                level.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 0.7F, 1.4F);
                sp.displayClientMessage(Component.literal("[TERMINAL] Capacitor do GBE recarregado para 100%.").withStyle(ChatFormatting.GOLD), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            PalimpsestProgressData data = sp.getData(ModAttachments.PROGRESS);
            level.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 0.6F, 1.0F);
            sp.heal(6.0F);
            sp.displayClientMessage(Component.literal(
                    "[PALIMPSEST // REGISTRO 2089] Sincronia: " + data.memorySyncPercent() + "% | "
                            + "Chefes caídos: " + data.defeatedMainBossCount() + "/3 "
                            + (data.isAbyssalUnlocked() ? "(SETOR ABISSAL DESBLOQUEADO!)" : "(Derrote Mnemosyne, A Máquina-Mãe e Leviathan para abrir o Setor Abissal)")
            ).withStyle(ChatFormatting.GOLD), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
