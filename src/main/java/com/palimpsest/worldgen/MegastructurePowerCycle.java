package com.palimpsest.worldgen;

import com.palimpsest.data.PalimpsestWorldData;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.network.WorldStateSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.2.0 Living Megastructure Power Grid Cycle Engine (The "Day/Night & Weather" Heartbeat of BLAME!)
 * Organically transitions the entire dimension between:
 *  - PHASE 0: OPERAÇÃO NOMINAL (~3.5 min) — Standard atmospheric lighting & aerial perspective
 *  - PHASE 1: SURTO DE ALTA TENSÃO (~70s) — Electric surge flicker, periodic live arcs, passive GBE recharge
 *  - PHASE 2: APAGÃO DE SETOR / BLACKOUT (~85s) — Deep power outage, thick oppressive darkness & mist,
 *             flashlights & Safe Zones become vital while Safeguard hunts outside safe domes!
 */
public final class MegastructurePowerCycle {

    public static final int PHASE_NOMINAL = 0;
    public static final int PHASE_POWER_SURGE = 1;
    public static final int PHASE_BLACKOUT = 2;

    private static final int NOMINAL_DURATION = 4200; // 3m 30s
    private static final int SURGE_DURATION = 1400;   // 1m 10s
    private static final int BLACKOUT_DURATION = 1700;// 1m 25s

    private static int currentPhase = PHASE_NOMINAL;
    private static int nextEventPhase = PHASE_POWER_SURGE;
    private static int ticksRemaining = NOMINAL_DURATION;
    private static int flickerTicks = 0;
    private static boolean initializedZones = false;

    private MegastructurePowerCycle() {}

    public static int getCurrentPhase() { return currentPhase; }
    public static int getTicksRemaining() { return ticksRemaining; }

    public static String phaseLabel(int phase) {
        return switch (phase) {
            case PHASE_POWER_SURGE -> "SURTO DE ALTA TENSÃO";
            case PHASE_BLACKOUT -> "APAGÃO DE SETOR (BLECKOUT)";
            default -> "REDE ELÉTRICA NOMINAL";
        };
    }

    public static void tickServer(ServerLevel level) {
        if (!PalimpsestBiomes.isInPalimpsest(level)) return;

        if (!initializedZones) {
            initializedZones = true;
            SafeZoneRegistry.setPlayerSafeZoneEntries(PalimpsestWorldData.get(level).getPlayerSafeZones());
        }

        if (flickerTicks > 0) flickerTicks--;

        ticksRemaining--;
        if (ticksRemaining <= 0) {
            advancePhase(level);
        }

        // Sync periodically every 2 seconds (40 ticks) so newly joined or dimension-switching players stay aligned
        long gt = level.getGameTime();
        if (gt % 40 == 0) {
            broadcastWorldState(level);
        }

        // Active Phase World Effects!
        if (currentPhase == PHASE_POWER_SURGE && gt % 25 == 0) {
            for (ServerPlayer sp : level.players()) {
                // Passive ambient induction recharge on energy weapons during High-Voltage Surges!
                ItemStack main = sp.getMainHandItem();
                if (main.getItem() instanceof GravitationalBeamEmitterItem
                        || main.getItem() instanceof com.palimpsest.item.GbeMk2Item
                        || main.getItem() instanceof com.palimpsest.item.GravSniperItem) {
                    int cur = GravitationalBeamEmitterItem.getEnergy(main);
                    if (cur < 100) {
                        GravitationalBeamEmitterItem.setEnergy(main, Math.min(100, cur + 3));
                    }
                }
                // Live high-voltage electric arc discharges & distant lightning bolts across open decks!
                if (!SafeZoneRegistry.isInsideAnySafeZone(level, sp.getX(), sp.getY(), sp.getZ())
                        && level.random.nextFloat() < 0.28F) {
                    double ang = level.random.nextDouble() * Math.PI * 2.0;
                    double dist = 16.0 + level.random.nextDouble() * 26.0;
                    int lx = (int) Math.round(sp.getX() + Math.cos(ang) * dist);
                    int lz = (int) Math.round(sp.getZ() + Math.sin(ang) * dist);
                    BlockPos strikePos = findNearbySurface(level, lx, sp.getBlockY(), lz);
                    if (strikePos != null) {
                        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                        if (bolt != null) {
                            bolt.moveTo(strikePos.getX() + 0.5, strikePos.getY(), strikePos.getZ() + 0.5);
                            bolt.setVisualOnly(true);
                            level.addFreshEntity(bolt);
                        }
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                strikePos.getX() + 0.5, strikePos.getY() + 1.0, strikePos.getZ() + 0.5,
                                24, 1.2, 1.5, 1.2, 0.14);
                    }
                }
            }
        } else if (currentPhase == PHASE_BLACKOUT && gt % 80 == 0) {
            for (ServerPlayer sp : level.players()) {
                if (!SafeZoneRegistry.isInsideAnySafeZone(level, sp.getX(), sp.getY(), sp.getZ())
                        && level.random.nextFloat() < 0.35F) {
                    level.playSound(null, sp.blockPosition(), ModSounds.DISTANT_STRUCTURE_GROAN.get(),
                            SoundSource.AMBIENT, 0.65F, 0.68F + level.random.nextFloat() * 0.15F);
                }
            }
        }
    }

    private static void advancePhase(ServerLevel level) {
        if (currentPhase == PHASE_NOMINAL) {
            currentPhase = nextEventPhase;
            nextEventPhase = (nextEventPhase == PHASE_POWER_SURGE) ? PHASE_BLACKOUT : PHASE_POWER_SURGE;
            ticksRemaining = (currentPhase == PHASE_POWER_SURGE) ? SURGE_DURATION : BLACKOUT_DURATION;
            flickerTicks = 70; // 3.5 seconds of dramatic light flickering during grid switch!
        } else {
            currentPhase = PHASE_NOMINAL;
            ticksRemaining = NOMINAL_DURATION;
            flickerTicks = 40;
        }

        for (ServerPlayer sp : level.players()) {
            if (currentPhase == PHASE_BLACKOUT) {
                sp.displayClientMessage(Component.literal(
                        "⚠ [REDE ELÉTRICA] QUEDA DE TENSÃO DETECTADA — APAGÃO DE SETOR EM ANDAMENTO! Use Lanterna ou abrigue-se em uma Zona Segura.")
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
                level.playSound(null, sp.blockPosition(), ModSounds.DISTANT_STRUCTURE_GROAN.get(), SoundSource.AMBIENT, 1.0F, 0.6F);
            } else if (currentPhase == PHASE_POWER_SURGE) {
                sp.displayClientMessage(Component.literal(
                        "⚡ [REDE ELÉTRICA] SURTO DE ALTA TENSÃO — Arcos elétricos ativos e recarga indutiva de armas!")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), false);
                level.playSound(null, sp.blockPosition(), ModSounds.DISTANT_THUNDER_METAL.get(), SoundSource.AMBIENT, 1.0F, 1.05F);
            } else {
                sp.displayClientMessage(Component.literal(
                        "◈ [REDE ELÉTRICA] Energia estabilizada — Iluminação do setor restaurada.")
                        .withStyle(ChatFormatting.GOLD), false);
                level.playSound(null, sp.blockPosition(), ModSounds.HOLOGRAM_HUM.get(), SoundSource.AMBIENT, 0.7F, 1.0F);
            }
        }
        broadcastWorldState(level);
    }

    public static void syncToPlayer(ServerPlayer sp, ServerLevel level) {
        PalimpsestWorldData data = PalimpsestWorldData.get(level);
        SafeZoneRegistry.setPlayerSafeZoneEntries(data.getPlayerSafeZones());
        PacketDistributor.sendToPlayer(sp, new WorldStateSyncPayload(
                currentPhase, ticksRemaining, flickerTicks, data.getPlayerSafeZones()));
    }

    public static void broadcastWorldState(ServerLevel level) {
        if (level.players().isEmpty()) return;
        PalimpsestWorldData data = PalimpsestWorldData.get(level);
        WorldStateSyncPayload payload = new WorldStateSyncPayload(
                currentPhase, ticksRemaining, flickerTicks, data.getPlayerSafeZones());
        for (ServerPlayer sp : level.players()) {
            PacketDistributor.sendToPlayer(sp, payload);
        }
    }

    private static BlockPos findNearbySurface(ServerLevel level, int x, int refY, int z) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dy = 12; dy >= -14; dy--) {
            m.set(x, refY + dy, z);
            if (level.getBlockState(m).isAir() && !level.getBlockState(m.below()).isAir()) {
                return m.immutable();
            }
        }
        return null;
    }

    public static void resetOnWorldUnload() {
        currentPhase = PHASE_NOMINAL;
        ticksRemaining = NOMINAL_DURATION;
        flickerTicks = 0;
        initializedZones = false;
        SafeZoneRegistry.setPlayerSafeZoneEntries(java.util.List.of());
    }
}
