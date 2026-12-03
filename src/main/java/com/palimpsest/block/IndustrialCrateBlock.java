package com.palimpsest.block;

import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class IndustrialCrateBlock extends Block {

    public static final BooleanProperty LOOTED = BooleanProperty.create("looted");

    public IndustrialCrateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LOOTED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOTED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(LOOTED)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("[SALVAGE] Container vazio.").withStyle(ChatFormatting.DARK_GRAY), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            level.setBlock(pos, state.setValue(LOOTED, true), 3);
            RandomSource rand = serverLevel.getRandom();

            // Core survival rations & salvage materials
            dropLoot(serverLevel, pos, new ItemStack(ModItems.RATION_BAR.get(), 1 + rand.nextInt(3)));
            dropLoot(serverLevel, pos, new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), 3 + rand.nextInt(4)));
            if (rand.nextFloat() < 0.72F) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.BRASS_ALLOY.get(), 1 + rand.nextInt(3)));
            }
            if (rand.nextFloat() < 0.55F) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.DATA_CONDUCTOR.get(), 1 + rand.nextInt(2)));
            }
            if (rand.nextFloat() < 0.24F) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.QUANTUM_CORE.get(), 1));
            }

            // Survival food & medical supply rolls
            if (rand.nextFloat() < 0.60F) {
                ItemStack food = switch (rand.nextInt(5)) {
                    case 0 -> new ItemStack(ModItems.EDIBLE_BIOLUM_MUSHROOM.get(), 2);
                    case 1 -> new ItemStack(ModItems.PURIFIED_ALGAE.get(), 2);
                    case 2 -> new ItemStack(ModItems.RUIN_SPROUT_SALAD.get(), 1);
                    case 3 -> new ItemStack(ModItems.SYNTHETIC_STEW.get(), 1);
                    default -> new ItemStack(ModItems.MED_INJECTOR.get(), 1);
                };
                dropLoot(serverLevel, pos, food);
            }

            // Guarantee Sector Translocator if player doesn't own one yet
            boolean hasTranslocator = player.getInventory().contains(new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get()));
            if (!hasTranslocator) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get(), 1));
                player.displayClientMessage(
                        Component.literal("[SALVAGE] Recuperado: Translocalizador Quântico de Setores! (Shift+Clique Direito muda bioma, Clique Direito teleporta)")
                                .withStyle(ChatFormatting.GOLD),
                        false
                );
            }

            if (rand.nextFloat() < 0.65F) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.ENERGY_CELL.get(), 1 + rand.nextInt(2)));
            }
            if (rand.nextFloat() < 0.45F) {
                dropLoot(serverLevel, pos, new ItemStack(ModItems.MEMORY_SHARD.get(), 1));
            }

            // Sector-Exclusive Armor Progression Material (2..4 units per POI/Sector Supply Crate!)
            com.palimpsest.worldgen.PalimpsestNoise.SectorType sec =
                    com.palimpsest.worldgen.PalimpsestNoise.classifySector(pos.getX(), pos.getY(), pos.getZ());
            ItemStack secMat = new ItemStack(com.palimpsest.worldgen.SectorEcologyRegistry.getSectorMaterial(sec), 2 + rand.nextInt(3));
            dropLoot(serverLevel, pos, secMat);

            // v1.1.1: Story-aware BLAME! Narrative Artifact drop (ensures Act I Decoder & Act II Signature progression!)
            boolean droppedStory = false;
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                var nd = sp.getData(com.palimpsest.data.ModAttachments.NARRATIVE);
                if (nd.currentAct() == 1 && !nd.hasStep(com.palimpsest.data.PalimpsestNarrativeData.STEP_FOUND_DECODER)
                        && !player.getInventory().contains(new ItemStack(com.palimpsest.item.LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get()))) {
                    ItemStack dec = new ItemStack(com.palimpsest.item.LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get());
                    dropLoot(serverLevel, pos, dec);
                    com.palimpsest.narrative.BlameCampaignEngine.onLoreItemActivated(sp, dec.getItem());
                    droppedStory = true;
                } else if (nd.currentAct() == 2 && nd.signaturesDelivered() < 3 && rand.nextFloat() < 0.55F) {
                    ItemStack sig = new ItemStack(com.palimpsest.item.LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get());
                    dropLoot(serverLevel, pos, sig);
                    com.palimpsest.narrative.BlameCampaignEngine.onLoreItemActivated(sp, sig.getItem());
                    droppedStory = true;
                }
            }
            if (!droppedStory && rand.nextFloat() < 0.45F) {
                ItemStack loreDrop = com.palimpsest.item.LoreArchiveItems.pickLoreDrop(rand, sec);
                dropLoot(serverLevel, pos, loreDrop);
                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    com.palimpsest.narrative.BlameCampaignEngine.onLoreItemActivated(sp, loreDrop.getItem());
                }
                player.displayClientMessage(
                        Component.literal("[ARQUIVO BLAME!] Artefato de Lore encontrado: " + loreDrop.getHoverName().getString() + "!")
                                .withStyle(ChatFormatting.AQUA),
                        false
                );
            }

            // 35% chance to discover a 3D Exploration Utility Tool (independent of GBE!)
            if (rand.nextFloat() < 0.35F) {
                ItemStack utilTool = switch (rand.nextInt(5)) {
                    case 0 -> new ItemStack(com.palimpsest.item.ExpansionArmorsAndTools.STRUCTURAL_PLASMA_SAW.get());
                    case 1 -> new ItemStack(com.palimpsest.item.ExpansionArmorsAndTools.MAG_CLIMBING_CLAWS.get());
                    case 2 -> new ItemStack(com.palimpsest.item.ExpansionArmorsAndTools.DEPLOYABLE_BRIDGE_GUN.get());
                    case 3 -> new ItemStack(com.palimpsest.item.ExpansionArmorsAndTools.KINETIC_BREACH_CHARGE.get(), 3);
                    default -> new ItemStack(com.palimpsest.item.ExpansionArmorsAndTools.STRUCTURAL_SURVEY_SCANNER.get());
                };
                dropLoot(serverLevel, pos, utilTool);
                player.displayClientMessage(
                        Component.literal("[POI LOOT] Ferramenta de Exploração encontrada: " + utilTool.getHoverName().getString() + "!")
                                .withStyle(ChatFormatting.AQUA),
                        false
                );
            }

            // 28% chance to recover one of the PALIMPSEST 3D weapons/tools!
            if (rand.nextFloat() < 0.28F) {
                ItemStack weapon = switch (rand.nextInt(11)) {
                    case 0 -> new ItemStack(ModItems.ELECTRO_RIFLE.get());
                    case 1 -> new ItemStack(ModItems.PLASMA_CUTTER.get());
                    case 2 -> new ItemStack(ModItems.STEAM_PILEBUNKER.get());
                    case 3 -> new ItemStack(ModItems.RESONANCE_CANNON.get());
                    case 4 -> new ItemStack(ModItems.PHASE_BLADE.get());
                    case 5 -> new ItemStack(ModItems.AQUEDUCT_HARPOON.get());
                    case 6 -> new ItemStack(ModItems.KINETIC_PHASE_SHIELD.get());
                    case 7 -> new ItemStack(ModItems.GRAPPLING_HOOK.get());
                    case 8 -> new ItemStack(ModItems.SILICON_SHARD_RIFLE.get());
                    case 9 -> new ItemStack(ModItems.GBE_MK2.get());
                    default -> new ItemStack(ModItems.GRAVITATIONAL_BEAM_EMITTER.get());
                };
                dropLoot(serverLevel, pos, weapon);
                player.displayClientMessage(
                        Component.literal("[SALVAGE] Armamento 3D recuperado: " + weapon.getHoverName().getString() + "!")
                                .withStyle(ChatFormatting.GOLD),
                        false
                );
            }

            serverLevel.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.9F, 0.7F);
            serverLevel.playSound(null, pos, ModSounds.PLAYER_DRY_STEP.get(), SoundSource.BLOCKS, 0.6F, 0.85F);
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.palimpsest.quest.PalimpsestQuests.completeQuest(sp, 0);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void dropLoot(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }
}
