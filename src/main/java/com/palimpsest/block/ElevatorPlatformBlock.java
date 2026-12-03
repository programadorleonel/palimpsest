package com.palimpsest.block;

import com.palimpsest.entity.ElevatorCabinEntity;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * Functional Megastructure Elevator Landing Platform!
 *  - Right-Click (or press Jump while standing on it): Launches a physical gliding ElevatorCabinEntity UP
 *    to the next elevator_platform landing in the shaft (up to 256m away).
 *  - Shift + Right-Click (or press Sneak while standing on it): Rides smoothly DOWN to the landing below!
 */
public class ElevatorPlatformBlock extends Block {

    public static final int MAX_SHAFT_SCAN = 256;

    public ElevatorPlatformBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            boolean goDown = player.isShiftKeyDown();
            if (launchElevator(sl, pos, player, goDown ? -1 : 1)) {
                return InteractionResult.SUCCESS;
            }
            // If no landing in chosen direction, try the opposite direction automatically!
            if (launchElevator(sl, pos, player, goDown ? 1 : -1)) {
                return InteractionResult.SUCCESS;
            }
            player.displayClientMessage(
                    Component.literal("[ELEVADOR] Nenhum outro andar detectado neste poço (alcance 256m).")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Scans vertically along the shaft (searching a 3x3 column around origin for maximum reliability)
     * and launches a smooth physical rideable ElevatorCabinEntity!
     */
    public static boolean launchElevator(ServerLevel level, BlockPos origin, Player rider, int direction) {
        BlockPos dest = findNextLanding(level, origin, direction);
        if (dest == null) return false;

        // Avoid duplicate cabin spawning right at the same position
        List<ElevatorCabinEntity> existing = level.getEntitiesOfClass(
                ElevatorCabinEntity.class, new AABB(origin).inflate(2.5)
        );
        for (ElevatorCabinEntity c : existing) {
            if (c.isAlive()) {
                c.setTargetY(dest.getY() + 1.0);
                if (!rider.isPassenger()) rider.startRiding(c, true);
                return true;
            }
        }

        ElevatorCabinEntity cabin = ModEntities.ELEVATOR_CABIN.get().create(level);
        if (cabin == null) return false;

        double startY = origin.getY() + 1.05;
        double targetY = dest.getY() + 1.05;
        cabin.moveTo(dest.getX() + 0.5, startY, dest.getZ() + 0.5, rider.getYRot(), 0.0F);
        cabin.configureTrip(targetY, direction);
        level.addFreshEntity(cabin);

        rider.fallDistance = 0.0F;
        rider.startRiding(cabin, true);

        level.playSound(null, origin, ModSounds.SHIELD_BLOCK.get(), SoundSource.BLOCKS, 1.1F, direction > 0 ? 1.15F : 0.78F);
        int deltaM = Math.abs(dest.getY() - origin.getY());
        rider.displayClientMessage(
                Component.literal("[ELEVADOR] " + (direction > 0 ? "▲ SUBINDO " : "▼ DESCENDO ")
                        + deltaM + "m → Y=" + dest.getY() + " (Shift para sair)")
                        .withStyle(ChatFormatting.AQUA),
                true
        );
        return true;
    }

    public static BlockPos findNextLanding(Level level, BlockPos origin, int direction) {
        int minY = level.getMinBuildHeight() + 2;
        int maxY = level.getMaxBuildHeight() - 3;

        for (int dist = 4; dist <= MAX_SHAFT_SCAN; dist++) {
            int y = origin.getY() + dist * direction;
            if (y < minY || y > maxY) break;

            // Check center first, then immediate 3x3 shaft neighborhood so misaligned decks still connect!
            BlockPos direct = new BlockPos(origin.getX(), y, origin.getZ());
            if (level.getBlockState(direct).is(ModBlocks.ELEVATOR_PLATFORM.get())) {
                return direct;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    BlockPos alt = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    if (level.getBlockState(alt).is(ModBlocks.ELEVATOR_PLATFORM.get())) {
                        return alt;
                    }
                }
            }
        }
        return null;
    }
}
