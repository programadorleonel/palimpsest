package com.palimpsest.block;

import com.palimpsest.entity.ModEntities;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Monumental Boss Summoning Altar located at the heart of every Sector's Boss Arena Sanctuary.
 * - Right-Click: Summons that Sector's Boss (or Sub-Boss on first strike if applicable).
 * - Shift + Right-Click: Directly summons the Sector's Main Boss!
 */
public class BossAltarBlock extends Block {

    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public BossAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CHARGED) && random.nextInt(2) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + 0.5 + Math.cos(angle) * 0.45,
                    pos.getY() + 1.05,
                    pos.getZ() + 0.5 + Math.sin(angle) * 0.45,
                    0.0, 0.06, 0.0);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            if (!state.getValue(CHARGED)) {
                // Re-arm altar on click if player wants a rematch
                level.setBlock(pos, state.setValue(CHARGED, true), 3);
                player.displayClientMessage(Component.literal("[ALTAR DE SETOR] Selo quântico recarregado. Clique novamente para invocar o Guardião!")
                        .withStyle(ChatFormatting.GOLD), true);
                level.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 0.85F, 0.9F);
                return InteractionResult.SUCCESS;
            }

            PalimpsestNoise.SectorType sector = PalimpsestNoise.classifySector(pos.getX(), pos.getY(), pos.getZ());
            boolean mainBoss = player.isShiftKeyDown();

            EntityType<? extends Mob> type = switch (sector) {
                case BRUTALIST_INDUSTRIAL -> mainBoss ? ModEntities.SAFEGUARD_EXARCH.get() : ModEntities.NETWORK_ARCHON.get();
                case CLASSICAL_RUINS -> mainBoss ? ModEntities.MNEMOSYNE.get() : ModEntities.THE_LICTOR.get();
                case GOTHIC_VICTORIAN -> mainBoss ? ModEntities.MOTHER_MACHINE.get() : ModEntities.THE_INSPECTOR.get();
                case AQUATIC_AQUEDUCTS -> mainBoss ? ModEntities.DUCT_LEVIATHAN.get() : ModEntities.THE_DIVER.get();
                case VERTICAL_ELEVATORS -> ModEntities.THE_COUNTERWEIGHT.get();
                case LABYRINTH_STAIRS -> ModEntities.IMPOSSIBLE_CARTOGRAPHER.get();
                case ABYSSAL_VOID -> mainBoss ? ModEntities.THE_PALIMPSEST.get() : ModEntities.THE_FIRST_ERROR.get();
                case MEGADECK_EXPANSE -> mainBoss ? ModEntities.SAFEGUARD_EXARCH.get() : ModEntities.NETWORK_ARCHON.get();
                case MONOLITH_FIELD -> ModEntities.THE_COUNTERWEIGHT.get();
                case CONDUIT_JUNGLE -> mainBoss ? ModEntities.DUCT_LEVIATHAN.get() : ModEntities.THE_DIVER.get();
                case TECTONIC_FISSURE -> mainBoss ? ModEntities.MOTHER_MACHINE.get() : ModEntities.THE_LICTOR.get();
                case SERVICE_SHAFTS -> mainBoss ? ModEntities.NETWORK_ARCHON.get() : ModEntities.THE_INSPECTOR.get();
                case HOLOGRAPHIC_SECTOR -> mainBoss ? ModEntities.IMPOSSIBLE_CARTOGRAPHER.get() : ModEntities.NETWORK_ARCHON.get();
                case CORRUPTED_INFECTION -> mainBoss ? ModEntities.SAFEGUARD_EXARCH.get() : ModEntities.THE_FIRST_ERROR.get();
                case CYBER_MEGACITY -> mainBoss ? ModEntities.SAFEGUARD_EXARCH.get() : ModEntities.NETWORK_ARCHON.get();
                case IVORY_CITADEL -> mainBoss ? ModEntities.MNEMOSYNE.get() : ModEntities.THE_LICTOR.get();
                case BLACK_HORIZON -> mainBoss ? ModEntities.THE_PALIMPSEST.get() : ModEntities.THE_FIRST_ERROR.get();
                case OBSIDIAN_EXPANSE -> mainBoss ? ModEntities.THE_COUNTERWEIGHT.get() : ModEntities.SAFEGUARD_EXARCH.get();
            };

            Mob boss = type.create(sl);
            if (boss != null) {
                boss.moveTo(pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5, player.getYRot() + 180.0F, 0.0F);
                boss.setPersistenceRequired();
                sl.addFreshEntity(boss);

                level.setBlock(pos, state.setValue(CHARGED, false), 3);
                sl.playSound(null, pos, ModSounds.BOSS_PHASE.get(), SoundSource.HOSTILE, 1.8F, 0.78F);
                sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5, 45, 1.2, 2.2, 1.2, 0.14);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 35, 1.5, 1.0, 1.5, 0.08);

                String bossName = boss.getDisplayName().getString();
                player.displayClientMessage(Component.literal("[ALTAR DESPERTADO] " + bossName + " emergiu da memória do setor!")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
                if (!mainBoss && (sector == PalimpsestNoise.SectorType.CLASSICAL_RUINS
                        || sector == PalimpsestNoise.SectorType.GOTHIC_VICTORIAN
                        || sector == PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS
                        || sector == PalimpsestNoise.SectorType.ABYSSAL_VOID)) {
                    player.displayClientMessage(Component.literal("(Dica: Use Shift + Clique Direito no Altar para invocar o Chefe Principal diretamente)")
                            .withStyle(ChatFormatting.GRAY), false);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
