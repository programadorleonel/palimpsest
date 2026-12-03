package com.palimpsest.block;

import com.palimpsest.data.PalimpsestWorldData;
import com.palimpsest.item.ModItems;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
 * v1.3.0 Portable Holographic Safe Zone Dome Generator (Gerador de Domo Seguro Portátil)!
 *  - Establishes a named, persistent Player Safe Zone Base (14m -> upgradeable to 20m / 28m with Quantum Core!)
 *  - Projects a live 3D Holographic Cyan Perimeter Boundary in-world AND appears on the [M] 3D Map & HUD!
 *  - Right-Click: Sets Respawn, restores health/hunger & purges debuffs
 *  - Right-Click w/ Quantum Core: Expands Safe Zone radius (14m -> 20m -> 28m)!
 *  - Right-Click w/ Data Conductor: Toggles 3D Laser Perimeter visual boundary ON/OFF
 *  - Shift + Right-Click: Cycles base callsign (Base Alfa / Posto Beta / Refúgio Gama / Cidadela Delta...)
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
            SafeZoneRegistry.PlayerSafeZone created = data.addPlayerSafeZone(pos);
            SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
            MegastructurePowerCycle.broadcastWorldState(sl);
            sl.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 1.0F, 1.15F);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 48, 2.5, 1.8, 2.5, 0.05);
            if (placer instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.literal(
                        "[DOMO SEGURO // " + created.name().toUpperCase() + "] Zona Segura demarcada em 3D (Raio "
                                + created.radius() + "m) e registrada no Mapa 3D [M]! Use Núcleo Quântico para expandir até 28m.")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level instanceof ServerLevel sl) {
            PalimpsestWorldData data = PalimpsestWorldData.get(sl);
            data.removePlayerSafeZone(pos);
            SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
            MegastructurePowerCycle.broadcastWorldState(sl);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModItems.QUANTUM_CORE.get())) {
            if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                PalimpsestWorldData data = PalimpsestWorldData.get(sl);
                SafeZoneRegistry.PlayerSafeZone before = data.addPlayerSafeZone(pos);
                if (before.radius() >= 28) {
                    sp.displayClientMessage(Component.literal("[" + before.name().toUpperCase() + "] Raio máximo (28m) já atingido!")
                            .withStyle(ChatFormatting.GOLD), true);
                } else {
                    SafeZoneRegistry.PlayerSafeZone after = data.upgradeSafeZoneRadius(pos);
                    if (!sp.getAbilities().instabuild) stack.shrink(1);
                    SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
                    MegastructurePowerCycle.broadcastWorldState(sl);
                    sl.playSound(null, pos, ModSounds.ENDING_CHIME.get(), SoundSource.BLOCKS, 1.0F, 1.25F);
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 60, 4.0, 2.0, 4.0, 0.06);
                    sp.displayClientMessage(Component.literal(
                            "[" + after.name().toUpperCase() + "] PERÍMETRO EXPANDIDO! Novo Raio Seguro: " + after.radius() + "m (atualizado no Mapa 3D [M]!)")
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ModItems.DATA_CONDUCTOR.get())) {
            if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                PalimpsestWorldData data = PalimpsestWorldData.get(sl);
                SafeZoneRegistry.PlayerSafeZone updated = data.toggleSafeZonePerimeter(pos);
                SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
                MegastructurePowerCycle.broadcastWorldState(sl);
                sl.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.85F, 1.2F);
                sp.displayClientMessage(Component.literal(
                        "[" + updated.name().toUpperCase() + "] Demarcação Laser 3D: " + (updated.showPerimeter() ? "VISÍVEL" : "OCULTA"))
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            PalimpsestWorldData data = PalimpsestWorldData.get(sl);
            if (sp.isShiftKeyDown()) {
                SafeZoneRegistry.PlayerSafeZone renamed = data.cycleSafeZoneCallsign(pos);
                SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
                MegastructurePowerCycle.broadcastWorldState(sl);
                sl.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.85F, 1.35F);
                sp.displayClientMessage(Component.literal(
                        "[DOMO SEGURO] Identificação alterada para: " + renamed.name().toUpperCase() + " (Raio " + renamed.radius() + "m)")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
                return InteractionResult.SUCCESS;
            }

            SafeZoneRegistry.PlayerSafeZone zone = data.addPlayerSafeZone(pos);
            SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
            MegastructurePowerCycle.broadcastWorldState(sl);

            sp.setRespawnPosition(level.dimension(), pos.above(), sp.getYRot(), true, true);
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().eat(8, 0.8F);
            sp.removeEffect(MobEffects.DARKNESS);
            sp.removeEffect(MobEffects.POISON);
            sl.playSound(null, pos, ModSounds.HEAL_INJECT.get(), SoundSource.BLOCKS, 0.9F, 1.1F);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 24, 0.7, 0.8, 0.7, 0.04);
            sp.displayClientMessage(Component.literal(
                    "[" + zone.name().toUpperCase() + "] Respawn salvo (Raio " + zone.radius()
                            + "m) | Shift+Dir: Renomear | Núcleo Quântico: Expandir | [M]: Mapa 3D")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.END_ROD,
                pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                pos.getY() + 1.05 + random.nextDouble() * 1.4,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35,
                0.0, 0.04, 0.0);
        int r = PORTABLE_RADIUS;
        for (SafeZoneRegistry.PlayerSafeZone z : SafeZoneRegistry.getPlayerSafeZoneEntries()) {
            if (z.pos().equals(pos)) {
                if (!z.showPerimeter()) return;
                r = z.radius();
                break;
            }
        }
        if (random.nextInt(2) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double rx = pos.getX() + 0.5 + Math.cos(angle) * r;
            double rz = pos.getZ() + 0.5 + Math.sin(angle) * r;
            double ry = pos.getY() + 0.6 + random.nextDouble() * 3.8;
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, rx, ry, rz, 0.0, 0.03, 0.0);
        }
    }
}
