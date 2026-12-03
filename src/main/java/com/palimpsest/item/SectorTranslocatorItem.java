package com.palimpsest.item;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.network.SectorBannerPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.VerticalStratumEngine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Quantum Multi-Floor Sector Translocator (14 Biomes + Upper & Lower Vertical Floors!).
 *  - Shift + Right-Click: cycles target Sector (all 14 BLAME! biomes)
 *  - Left Alt (when held): cycles Destination Vertical Floor (Default Sector Floor, -1024m, -704m, -448m, -192m, +64m, +320m, +704m, +1024m!)
 *  - Right-Click: warps directly to that Sector & Floor with immediate band loading + safe arrival deck!
 */
public class SectorTranslocatorItem extends Item {

    public static final int[] FLOOR_PRESETS = {Integer.MIN_VALUE, -1024, -704, -448, -192, 64, 320, 704, 1024};
    public static final String[] FLOOR_LABELS = {
            "Andar Padrão do Chefe", "Andar -1024m (Abismo)", "Andar -704m (Profundo)",
            "Andar -448m (Inferior)", "Andar -192m (Subsolo)", "Andar +64m (Nível Base)",
            "Andar +320m (Superior)", "Andar +704m (Alta Rede)", "Andar +1024m (Zênite)"
    };

    public SectorTranslocatorItem(Properties properties) {
        super(properties);
    }

    public static PalimpsestNoise.SectorType getTargetSector(ItemStack stack) {
        int id = stack.getOrDefault(ModDataComponents.TARGET_SECTOR.get(), 1);
        return PalimpsestNoise.SectorType.byId(id);
    }

    public static int getFloorPresetIndex(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.TARGET_FLOOR.get(), 0), 0, FLOOR_PRESETS.length - 1);
    }

    public static void cycleFloorPreset(ServerPlayer player, ItemStack stack) {
        int next = (getFloorPresetIndex(stack) + 1) % FLOOR_PRESETS.length;
        stack.set(ModDataComponents.TARGET_FLOOR.get(), next);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, 1.0F + next * 0.08F);
        player.displayClientMessage(Component.literal("[TRANSLOCALIZADOR] Altitude de Destino: " + FLOOR_LABELS[next])
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Right-Click (or Shift+Right-Click) opens the Visual 18-Biome Teleport GUI with artistic previews!
        if (level.isClientSide && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            com.palimpsest.client.ui.PalimpsestMenuKeys.openTeleportGuiClient();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static boolean teleportPlayerToSector(ServerPlayer player, PalimpsestNoise.SectorType target) {
        return teleportPlayerToSectorAtY(player, target, target.defaultArrivalY, false);
    }

    /** Warps player directly inside the destination Sector's protected Holographic Safe Zone Outpost! */
    public static boolean teleportPlayerToSectorSafeZone(ServerPlayer player, PalimpsestNoise.SectorType target, int targetY) {
        ServerLevel level = player.serverLevel();
        PalimpsestProgressData data = player.getData(ModAttachments.PROGRESS);
        if (data.teleportJamTicks() > 0 && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.literal("[ERRO QUÂNTICO] Teletransporte bloqueado por interferência de Chefe!").withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (target == PalimpsestNoise.SectorType.ABYSSAL_VOID && !data.isAbyssalUnlocked() && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.literal("[ACESSO NEGADO] Derrote os 3 Chefes Principais para acessar o Abissal.").withStyle(ChatFormatting.DARK_RED), false);
            return false;
        }
        BlockPos hub = PalimpsestNoise.findNearestSectorCenter(target, player.getBlockX(), player.getBlockZ(), false);
        BlockPos safeHub = com.palimpsest.worldgen.SafeZoneRegistry.safeZoneCenterForHub(hub.getX(), hub.getZ(), target);
        int clampedY = Mth.clamp(targetY, com.palimpsest.worldgen.PalimpsestChunkGenerator.MIN_Y + 32,
                com.palimpsest.worldgen.PalimpsestChunkGenerator.MAX_Y - 32);
        BlockPos dest = new BlockPos(safeHub.getX() + 2, clampedY, safeHub.getZ() + 2);

        VerticalStratumEngine.alignToEpochAndY(level, 0L, clampedY);
        VerticalStratumEngine.ensureImmediateArrivalBands(level, dest);
        ensureSafeArrivalPlatform(level, dest);

        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.9, 0.5, 0.12);
        player.teleportTo(level, dest.getX() + 0.5, dest.getY() + 0.35, dest.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));

        level.playSound(null, dest, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.3F, 1.1F);
        level.sendParticles(ParticleTypes.END_ROD, dest.getX() + 0.5, dest.getY() + 1.2, dest.getZ() + 0.5, 36, 0.6, 1.0, 0.6, 0.08);

        PalimpsestProgressData updated = data.withVisitedSector(target.id);
        player.setData(ModAttachments.PROGRESS, updated);
        PacketDistributor.sendToPlayer(player, ProgressSyncPayload.fromData(updated));
        PacketDistributor.sendToPlayer(player, new SectorBannerPayload("◈ ZONA SEGURA // " + target.displayTitle.split("—")[0].trim(),
                "ALTITUDE Y = " + clampedY + "m // PROTEÇÃO HOLOGRÁFICA ATIVA", target.id));
        return true;
    }

    /** v1.3.0 Warps player cleanly to one of their own Player-Built Portable Safe Zone Bases! */
    public static boolean teleportPlayerToCustomSafeZone(ServerPlayer player, BlockPos basePos, String baseName) {
        ServerLevel level = player.serverLevel();
        PalimpsestProgressData data = player.getData(ModAttachments.PROGRESS);
        if (data.teleportJamTicks() > 0 && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.literal("[ERRO QUÂNTICO] Teletransporte bloqueado por interferência de Chefe!").withStyle(ChatFormatting.RED), true);
            return false;
        }
        int clampedY = Mth.clamp(basePos.getY() + 1, com.palimpsest.worldgen.PalimpsestChunkGenerator.MIN_Y + 8,
                com.palimpsest.worldgen.PalimpsestChunkGenerator.MAX_Y - 8);
        BlockPos dest = new BlockPos(basePos.getX(), clampedY, basePos.getZ());

        VerticalStratumEngine.alignToEpochAndY(level, 0L, clampedY);
        VerticalStratumEngine.ensureImmediateArrivalBands(level, dest);

        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 28, 0.5, 0.9, 0.5, 0.12);
        player.teleportTo(level, dest.getX() + 0.5, dest.getY() + 0.25, dest.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));

        level.playSound(null, dest, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.2F, 1.2F);
        level.sendParticles(ParticleTypes.END_ROD, dest.getX() + 0.5, dest.getY() + 1.0, dest.getZ() + 0.5, 32, 0.6, 0.9, 0.6, 0.08);
        PacketDistributor.sendToPlayer(player, new SectorBannerPayload("◈ BASE PESSOAL // " + baseName.toUpperCase(),
                "X=" + basePos.getX() + " Y=" + basePos.getY() + " Z=" + basePos.getZ() + " // ZONA SEGURA ATIVA", 0));
        return true;
    }

    public static boolean teleportPlayerToSectorAtY(ServerPlayer player, PalimpsestNoise.SectorType target, int targetY, boolean skipOrigin) {
        ServerLevel level = player.serverLevel();
        PalimpsestProgressData data = player.getData(ModAttachments.PROGRESS);

        if (data.teleportJamTicks() > 0 && !player.getAbilities().instabuild) {
            player.displayClientMessage(
                    Component.literal("[ERRO QUÂNTICO] Teletransporte bloqueado por interferência de Chefe! (" + (data.teleportJamTicks() / 20) + "s)")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        if (target == PalimpsestNoise.SectorType.ABYSSAL_VOID && !data.isAbyssalUnlocked() && !player.getAbilities().instabuild) {
            player.displayClientMessage(
                    Component.literal("[ACESSO NEGADO] O Setor Abissal exige derrotar os 3 Chefes Principais ("
                            + data.defeatedMainBossCount() + "/3: Mnemosyne, A Máquina-Mãe, Leviathan). Em Criativo o acesso é livre.")
                            .withStyle(ChatFormatting.DARK_RED),
                    false
            );
            return false;
        }

        BlockPos center = PalimpsestNoise.findNearestSectorCenter(target, player.getBlockX(), player.getBlockZ(), skipOrigin);
        int clampedY = Mth.clamp(targetY, com.palimpsest.worldgen.PalimpsestChunkGenerator.MIN_Y + 32,
                com.palimpsest.worldgen.PalimpsestChunkGenerator.MAX_Y - 32);
        BlockPos dest = new BlockPos(center.getX(), clampedY, center.getZ());

        // Realign epoch & IMMEDIATELY stream the target vertical band so upper/lower Boss Arenas are 100% solid!
        VerticalStratumEngine.alignToEpochAndY(level, 0L, clampedY);
        VerticalStratumEngine.ensureImmediateArrivalBands(level, dest);
        ensureSafeArrivalPlatform(level, dest);

        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.9, 0.5, 0.12);
        player.teleportTo(level, dest.getX() + 0.5, dest.getY() + 0.35, dest.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));

        level.playSound(null, dest, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.3F, 1.0F);
        level.sendParticles(ParticleTypes.END_ROD, dest.getX() + 0.5, dest.getY() + 1.2, dest.getZ() + 0.5, 36, 0.6, 1.0, 0.6, 0.08);

        PalimpsestProgressData updated = data.withVisitedSector(target.id);
        player.setData(ModAttachments.PROGRESS, updated);
        PacketDistributor.sendToPlayer(player, ProgressSyncPayload.fromData(updated));
        PacketDistributor.sendToPlayer(player, new SectorBannerPayload(target.displayTitle,
                "ALTITUDE Y = " + clampedY + "m // " + target.subtitle, target.id));
        return true;
    }

    public static void ensureSafeArrivalPlatform(ServerLevel level, BlockPos dest) {
        final int flags = net.minecraft.world.level.block.Block.UPDATE_CLIENTS | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int bx = dest.getX(), by = dest.getY() - 1, bz = dest.getZ();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                cursor.set(bx + dx, by, bz + dz);
                if (level.getBlockState(cursor).isAir() || level.getBlockState(cursor).liquid()
                        || level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) {
                    level.setBlock(cursor, ModBlocks.DARK_STRUCTURAL_STEEL.get().defaultBlockState(), flags);
                }
                for (int dy = 1; dy <= 3; dy++) {
                    cursor.set(bx + dx, by + dy, bz + dz);
                    if (!level.getBlockState(cursor).isAir() && !level.getBlockState(cursor).is(ModBlocks.BOSS_ALTAR.get())
                            && !level.getBlockState(cursor).is(com.palimpsest.block.Architectural3DBlocks.HOLOGRAM_SHRINE_ALTAR.get())) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), flags);
                    }
                }
            }
        }
        cursor.set(dest.getX() + 2, dest.getY(), dest.getZ() + 2);
        if (level.getBlockState(cursor).isAir()) {
            level.setBlock(cursor, ModBlocks.SECTOR_BEACON.get().defaultBlockState(), flags);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Translocalizador Quântico Visual (18 Biomas + Multi-Andar)").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clique Direito ou [ALT]: Abrir Interface Visual com Prévia dos 18 Setores").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Teleporte direto para Zona Segura ou Arena do Chefe em qualquer altitude!").withStyle(ChatFormatting.GRAY));
    }
}
