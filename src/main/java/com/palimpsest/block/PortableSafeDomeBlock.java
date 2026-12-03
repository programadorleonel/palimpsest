package com.palimpsest.block;

import com.palimpsest.data.PalimpsestWorldData;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.MegastructurePowerCycle;
import com.palimpsest.worldgen.SafeZoneRegistry;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * v1.2.0 Portable Holographic Safe Zone Dome Generator (Gerador de Domo Seguro Portátil)!
 * Allows players to establish their OWN real Safe Zone Base (Radius 14m) anywhere in the Megastructure:
 *  - Registered persistently in PalimpsestWorldData & synced to clients via WorldStateSyncPayload
 *  - Blocks hostile spawns, repels monsters, dissipates Safeguard Alert, stays lit during Blackouts
 *  - Right-click sets player respawn point & heals; breaking it cleanly packs up the Safe Zone!
 */
public class PortableSafeDomeBlock extends Block {

    public static final int PORTABLE_RADIUS = 14;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public PortableSafeDomeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            PalimpsestWorldData data = PalimpsestWorldData.get(sl);
            data.addPlayerSafeZone(pos);
            SafeZoneRegistry.setPlayerSafeZones(data.getPlayerSafeZones());
            MegastructurePowerCycle.broadcastWorldState(sl);
            sl.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 1.0F, 1.15F);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 42, 2.5, 1.8, 2.5, 0.05);
            if (placer instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.literal(
                        "[DOMO PORTÁTIL ATIVO] Zona Segura pessoal estabelecida (Raio " + PORTABLE_RADIUS
                                + "m) em " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()
                                + " — Hostis repelidos e Alerta dissipado!")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level instanceof ServerLevel sl) {
            PalimpsestWorldData data = PalimpsestWorldData.get(sl);
            data.removePlayerSafeZone(pos);
            SafeZoneRegistry.setPlayerSafeZones(data.getPlayerSafeZones());
            MegastructurePowerCycle.broadcastWorldState(sl);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            PalimpsestWorldData data = PalimpsestWorldData.get(sl);
            if (!data.getPlayerSafeZones().contains(pos)) {
                data.addPlayerSafeZone(pos);
                SafeZoneRegistry.setPlayerSafeZones(data.getPlayerSafeZones());
                MegastructurePowerCycle.broadcastWorldState(sl);
            }
            sp.setRespawnPosition(level.dimension(), pos.above(), sp.getYRot(), true, true);
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().eat(8, 0.8F);
            sp.removeEffect(MobEffects.DARKNESS);
            sp.removeEffect(MobEffects.POISON);
            sl.playSound(null, pos, ModSounds.HEAL_INJECT.get(), SoundSource.BLOCKS, 0.9F, 1.1F);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 24, 0.7, 0.8, 0.7, 0.04);
            sp.displayClientMessage(Component.literal(
                    "[BASE PORTÁTIL] Ponto de renascimento sincronizado e proteção holográfica ativa (Raio " + PORTABLE_RADIUS + "m).")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Project a subtle glowing holographic perimeter ring + central vertical emitter beam!
        level.addParticle(ParticleTypes.END_ROD,
                pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                pos.getY() + 1.05 + random.nextDouble() * 1.4,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                0.0, 0.04, 0.0);
        if (random.nextInt(2) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double rx = pos.getX() + 0.5 + Math.cos(angle) * PORTABLE_RADIUS;
            double rz = pos.getZ() + 0.5 + Math.sin(angle) * PORTABLE_RADIUS;
            double ry = pos.getY() + 0.6 + random.nextDouble() * 3.5;
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, rx, ry, rz, 0.0, 0.03, 0.0);
        }
    }
}
