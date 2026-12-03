package com.palimpsest.block;

import com.mojang.serialization.MapCodec;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Diegetic 3D Floating Hologram Pedestal projecting orbital wireframe rings and era lore above itself.
 */
public class LoreProjectorBlock extends BaseEntityBlock {

    public static final MapCodec<LoreProjectorBlock> CODEC = simpleCodec(LoreProjectorBlock::new);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

    public LoreProjectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LoreProjectorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            PalimpsestNoise.SectorType sector = PalimpsestNoise.classifySector(pos.getX(), pos.getY(), pos.getZ());
            String dossier = switch (sector) {
                case CLASSICAL_RUINS -> "Fóssil de Roma e da Grécia. O Lictor patrulha os aquedutos secos; Mnemosyne guarda as inscrições proibidas no Altar Central.";
                case GOTHIC_VICTORIAN -> "Catedral Industrial de latão e vapor. O Inspetor fiscaliza as engrenagens; A Máquina-Mãe forja autômatos sem pausa no núcleo.";
                case AQUATIC_AQUEDUCTS -> "Rede hidráulica submersa iluminada por algas cristalizadas. Colete algas para purificar comida e enfrente Leviathan na câmara central.";
                case VERTICAL_ELEVATORS -> "Poços verticais que rasgam 768 metros em loop infinito. O Contrapeso governa a gravidade dos cabos — use o Gancho Gravitacional!";
                case LABYRINTH_STAIRS -> "Escadarias impossíveis inspiradas em Piranesi. O Cartógrafo Impossível distorce espaço e direção no santuário.";
                case ABYSSAL_VOID -> "Camada ativa fora da Rede. A Megaestrutura sonha sozinha — O Primeiro Erro e O Palimpsest aguardam a decisão final.";
                default -> "Camada Brutalista moderna (Projeto 2089). Use a Bancada Sintetizadora para criar Exotraje, Broca de Plasma e armas 3D, ou desafie O Arconte da Rede.";
            };

            sp.displayClientMessage(Component.literal("[PROJETOR DE ERA // " + sector.displayTitle + "]").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
            sp.displayClientMessage(Component.literal(dossier).withStyle(ChatFormatting.GRAY), false);
            sp.heal(2.0F);

            PalimpsestProgressData data = sp.getData(ModAttachments.PROGRESS);
            if (data.memorySyncPercent() < 100) {
                int next = Math.min(100, data.memorySyncPercent() + 5);
                PalimpsestProgressData updated = data.withGeneProgress(next >= 100 || data.hasGeneAuthorization(), next);
                sp.setData(ModAttachments.PROGRESS, updated);
                PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
            }

            level.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 0.9F, 1.2F);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, 18, 0.35, 0.45, 0.35, 0.08);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
