package com.palimpsest.narrative;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestNarrativeData;
import com.palimpsest.entity.ColossalRobotEntities;
import com.palimpsest.entity.ExpansionEntities;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v1.1.1 Systemic BLAME! Safeguard Alert Director (Nível de Ameaça da Salvaguarda).
 *
 * Destroying Megastructure blocks, firing GBE / Gravitational weapons, hacking Lore Terminals,
 * or fighting Safeguards raises the player's Safeguard Alert (0..100).
 * At elevated alert tiers outside Safe Zones, quantum conversion columns materialize
 * hunter-killer Safeguard squads with digital particle beams and warped metallic chimes!
 * Inside Holographic Safe Zones, interference rapidly scrubs the player's biological signature.
 */
public final class SafeguardAlertDirector {

    private static final Map<UUID, Long> LAST_WAVE_TICK = new ConcurrentHashMap<>();

    private SafeguardAlertDirector() {}

    public static void addAlert(ServerPlayer player, int amount, String sourceReason) {
        if (player.isCreative() || player.isSpectator() || amount <= 0) return;
        ServerLevel sl = player.serverLevel();
        if (SafeZoneRegistry.isInsideAnySafeZone(sl, player.getX(), player.getY(), player.getZ())) {
            return; // Holographic Safe Dome masks player's signature completely!
        }

        PalimpsestNarrativeData cur = player.getData(ModAttachments.NARRATIVE);
        int scaled = cur.recognizedBearer() ? Math.max(1, amount / 3) : amount;
        int prevTier = cur.alertTier();
        PalimpsestNarrativeData next = cur.withSafeguardAlert(cur.safeguardAlert() + scaled);
        player.setData(ModAttachments.NARRATIVE, next);
        BlameCampaignEngine.syncNarrative(player);

        int newTier = next.alertTier();
        if (newTier > prevTier) {
            String tierMsg = switch (newTier) {
                case 1 -> "[SALVAGUARDA // VARREDURA] Anomalia estrutural detectada (" + sourceReason + ").";
                case 2 -> "[SALVAGUARDA // RESIDENTE ILEGAL] Assinatura biológica localizada — unidades de interceptação em rota.";
                case 3 -> "[SALVAGUARDA // EXPURGO CLASSE-A] Nível de ameaça crítico! Procure uma Zona Segura Holográfica.";
                default -> "[SALVAGUARDA // CONVERGÊNCIA NÍVEL 9] Autoridade Máxima acionada — materialização pesada iminente!";
            };
            ChatFormatting color = (newTier >= 3) ? ChatFormatting.DARK_RED : (newTier == 2 ? ChatFormatting.RED : ChatFormatting.GOLD);
            player.displayClientMessage(Component.literal(tierMsg).withStyle(color, ChatFormatting.BOLD), true);
            sl.playSound(null, player.blockPosition(),
                    newTier >= 3 ? ModSounds.SAFEGUARD_VOCAL.get() : ModSounds.SAFEGUARD_SCANNER.get(),
                    SoundSource.HOSTILE, 0.82F, newTier >= 3 ? 0.92F : 1.15F);
            if (newTier >= 2) {
                BlameCampaignEngine.unlockCodexLog(player, 2, false);
            }
        }
    }

    public static void clearAlert(ServerPlayer player) {
        PalimpsestNarrativeData cur = player.getData(ModAttachments.NARRATIVE);
        if (cur.safeguardAlert() == 0) return;
        player.setData(ModAttachments.NARRATIVE, cur.withSafeguardAlert(0));
        BlameCampaignEngine.syncNarrative(player);
    }

    /** Called every 40 ticks (2 seconds) from PalimpsestGameplayEvents.onPlayerTick. */
    public static void tickAlert(ServerPlayer player, ServerLevel sl, boolean inSafeZone, long gameTime) {
        PalimpsestNarrativeData cur = player.getData(ModAttachments.NARRATIVE);
        int alert = cur.safeguardAlert();

        if (inSafeZone) {
            if (alert > 0) {
                player.setData(ModAttachments.NARRATIVE, cur.withSafeguardAlert(alert - 5));
                BlameCampaignEngine.syncNarrative(player);
            }
            return;
        }

        // Trigger Quantum Materialization Safeguard Hunt Wave if Alert >= 45% (Tier 2+)!
        int tier = cur.alertTier();
        if (tier >= 2 && sl.getDifficulty() != Difficulty.PEACEFUL && !player.isCreative() && !player.isSpectator()) {
            long lastWave = LAST_WAVE_TICK.getOrDefault(player.getUUID(), 0L);
            long cooldown = (tier >= 4) ? 460L : (tier == 3 ? 600L : 820L);
            if (gameTime - lastWave >= cooldown) {
                LAST_WAVE_TICK.put(player.getUUID(), gameTime);
                spawnMaterializationWave(player, sl, tier);
                // Drain part of alert after deploying a hunter squad so combat stays tactical
                int drain = (tier >= 4) ? 28 : 22;
                player.setData(ModAttachments.NARRATIVE, cur.withSafeguardAlert(alert - drain));
                BlameCampaignEngine.syncNarrative(player);
                return;
            }
        }

        // Gradual passive decay when player stays stealthy
        if (alert > 0 && gameTime % 120 == 0) {
            int decay = cur.recognizedBearer() ? 4 : 2;
            player.setData(ModAttachments.NARRATIVE, cur.withSafeguardAlert(alert - decay));
            BlameCampaignEngine.syncNarrative(player);
        }
    }

    private static void spawnMaterializationWave(ServerPlayer player, ServerLevel sl, int tier) {
        RandomSource rand = sl.getRandom();
        int squadSize = switch (tier) {
            case 2 -> 2;
            case 3 -> 3;
            default -> 4;
        };
        int spawned = 0;

        for (int i = 0; i < squadSize; i++) {
            BlockPos spot = findMaterializationSpot(sl, player.blockPosition(), rand);
            if (spot == null) continue;
            if (SafeZoneRegistry.isInsideHostileExclusionZone(sl, spot.getX(), spot.getY(), spot.getZ())) continue;

            EntityType<? extends Mob> type;
            if (tier >= 4 && i == 0) {
                type = ColossalRobotEntities.SAFEGUARD_GOLIATH.get();
            } else {
                type = switch (rand.nextInt(4)) {
                    case 0 -> ModEntities.SAFEGUARD_EXTERMINATOR.get();
                    case 1 -> ExpansionEntities.SAFEGUARD_HOUND.get();
                    case 2 -> ExpansionEntities.SAFEGUARD_SNIPER.get();
                    default -> ExpansionEntities.SAFEGUARD_ENFORCER.get();
                };
            }

            Mob unit = type.create(sl);
            if (unit != null) {
                unit.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                unit.finalizeSpawn(sl, sl.getCurrentDifficultyAt(spot), MobSpawnType.REINFORCEMENT, null);
                if (unit instanceof Monster m) {
                    m.setTarget(player);
                }
                sl.addFreshEntity(unit);
                spawned++;

                // Digital Quantum Conversion Teleportation Beam VFX!
                for (int yOff = 0; yOff <= 6; yOff++) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, spot.getX() + 0.5, spot.getY() + yOff * 0.65, spot.getZ() + 0.5,
                            8, 0.35, 0.25, 0.35, 0.06);
                }
                sl.sendParticles(ParticleTypes.END_ROD, spot.getX() + 0.5, spot.getY() + 1.2, spot.getZ() + 0.5,
                        18, 0.45, 0.9, 0.45, 0.08);
                sl.sendParticles(ParticleTypes.PORTAL, spot.getX() + 0.5, spot.getY() + 1.0, spot.getZ() + 0.5,
                        24, 0.5, 0.8, 0.5, 0.12);
            }
        }

        if (spawned > 0) {
            sl.playSound(null, player.blockPosition(), ModSounds.SAFEGUARD_TELEPORT.get(), SoundSource.HOSTILE, 1.45F, 0.95F);
            sl.playSound(null, player.blockPosition(), ModSounds.SAFEGUARD_VOCAL.get(), SoundSource.HOSTILE, 0.95F, 0.88F);
            player.displayClientMessage(
                    Component.literal("[SALVAGUARDA // CONVERSÃO QUÂNTICA] " + spawned
                            + " unidades exterminadoras materializadas no setor! (Tier " + tier + ")")
                            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                    false);
        }
    }

    private static BlockPos findMaterializationSpot(ServerLevel sl, BlockPos origin, RandomSource rand) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 16; attempt++) {
            double ang = rand.nextDouble() * Math.PI * 2.0;
            double dist = 10.0 + rand.nextDouble() * 14.0;
            int sx = origin.getX() + (int) Math.round(Math.cos(ang) * dist);
            int sz = origin.getZ() + (int) Math.round(Math.sin(ang) * dist);
            cursor.set(sx, origin.getY(), sz);
            if (!sl.isLoaded(cursor)) continue;

            for (int dy = 0; dy <= 10; dy += 2) {
                for (int sign : new int[]{1, -1}) {
                    int y = origin.getY() + dy * sign;
                    if (y < PalimpsestChunkGenerator.MIN_Y + 4 || y > PalimpsestChunkGenerator.MAX_Y - 4) continue;
                    cursor.set(sx, y - 1, sz);
                    if (sl.getBlockState(cursor).isAir()) continue;
                    cursor.set(sx, y, sz);
                    if (!sl.getBlockState(cursor).isAir()) continue;
                    cursor.set(sx, y + 1, sz);
                    if (!sl.getBlockState(cursor).isAir()) continue;
                    return new BlockPos(sx, y, sz);
                }
            }
        }
        return null;
    }

    public static String alertLabel(int alert) {
        if (alert >= 90) return "CONVERGÊNCIA NÍVEL 9";
        if (alert >= 70) return "EXPURGO CLASSE-A";
        if (alert >= 45) return "DETECÇÃO ILEGAL";
        if (alert >= 20) return "VARREDURA ATIVA";
        return "SILÊNCIO";
    }
}
