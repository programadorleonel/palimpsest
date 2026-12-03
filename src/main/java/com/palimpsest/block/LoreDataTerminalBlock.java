package com.palimpsest.block;

import com.palimpsest.item.LoreArchiveItems;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Interactive Urban Netsphere Lore Data Terminal (v1.1.0)!
 * Found inside windowed city interiors, dungeons, towers & enclaves.
 * First download yields a collectible 3D BLAME! Lore Artifact (Chip, Blackbox, Keycard, Core Sample, etc.)
 * and opens the interactive Lore Archive directly to the decoded dossier!
 */
public class LoreDataTerminalBlock extends Block {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty DOWNLOADED = BooleanProperty.create("downloaded");
    private static final VoxelShape TERMINAL_SHAPE = Block.box(2, 0, 2, 14, 15, 14);

    public LoreDataTerminalBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DOWNLOADED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DOWNLOADED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(DOWNLOADED, false);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return TERMINAL_SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(level, pos);
        int dossierIdx = Math.floorMod(pos.getX() * 7 + pos.getZ() * 13 + sec.id, LoreArchiveItems.DOSSIERS.length);

        if (!level.isClientSide && level instanceof ServerLevel sl) {
            if (!state.getValue(DOWNLOADED)) {
                sl.setBlock(pos, state.setValue(DOWNLOADED, true), Block.UPDATE_CLIENTS);
                ItemStack drop;
                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    var nd = sp.getData(com.palimpsest.data.ModAttachments.NARRATIVE);
                    if (nd.currentAct() == 1 && !nd.hasStep(com.palimpsest.data.PalimpsestNarrativeData.STEP_FOUND_DECODER)) {
                        drop = new ItemStack(LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get());
                    } else if (nd.currentAct() == 2 && nd.signaturesDelivered() < 3) {
                        drop = new ItemStack(LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get());
                    } else {
                        drop = LoreArchiveItems.pickLoreDrop(sl.getRandom(), sec);
                    }
                    com.palimpsest.narrative.BlameCampaignEngine.onLoreItemActivated(sp, drop.getItem());
                    com.palimpsest.narrative.BlameCampaignEngine.unlockCodexLog(sp,
                            Math.floorMod(dossierIdx, com.palimpsest.narrative.BlameCampaignEngine.CODEX.length), true);
                    com.palimpsest.narrative.SafeguardAlertDirector.addAlert(sp, 10, "Invasão de Terminal da Netsphere");
                } else {
                    drop = LoreArchiveItems.pickLoreDrop(sl.getRandom(), sec);
                }
                ItemEntity ie = new ItemEntity(sl, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, drop);
                ie.setDefaultPickUpDelay();
                sl.addFreshEntity(ie);
                sl.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 0.9F, 1.35F);
                sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 18, 0.35, 0.4, 0.35, 0.04);
                player.displayClientMessage(Component.literal("[TERMINAL DA NETSPHERE] Arquivo baixado: " + drop.getHoverName().getString() + "!")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
            }
        } else if (FMLEnvironment.dist.isClient()) {
            com.palimpsest.client.ui.PalimpsestMenuKeys.openLoreArchiveClient(sec, dossierIdx);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
