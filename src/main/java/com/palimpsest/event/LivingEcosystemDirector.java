package com.palimpsest.event;

import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.block.ModBlocks;
import com.palimpsest.entity.ColossalRobotEntities;
import com.palimpsest.entity.ExpansionEntities;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.MegastructurePowerCycle;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * v1.2.0 Living Megastructure Ecosystem & Emergent World Director!
 * Brings the city to life WITHOUT waiting for the player to trigger everything:
 *  1. Live Faction Skirmishes (Safeguard vs. Silicon Life exchanging volumetric beams across canyons!)
 *  2. Active Construction Crews (Builders + Maintenance Drones visibly welding the Megastructure!)
 *  3. Enclave Distress Signals (Cornered Survivor shooting cyan flare beams — rescue for rewards!)
 *  4. Dynamic Environmental Hazards (Pressurized Steam Vent Geysers & High-Voltage Conduit Arcs!)
 */
public final class LivingEcosystemDirector {

    private static final Map<UUID, Long> LAST_ENCOUNTER_TICK = new HashMap<>();

    private LivingEcosystemDirector() {}

    public static void tickAroundPlayer(ServerLevel level, ServerPlayer player, PalimpsestNoise.SectorType sector, long gameTime) {
        // 1. Dynamic Environmental Hazards every 3 seconds (8 lightweight probes — zero TPS spike!)
        if (gameTime % 60 == 0) {
            tickReactiveEnvironment(level, player);
        }

        // 2. Emergent World Encounters every ~65 seconds outside Safe Zones (strictly capped at 14 local mobs!)
        if (level.getDifficulty() == Difficulty.PEACEFUL || gameTime % 120 != 0) return;
        if (SafeZoneRegistry.isInsideAnySafeZone(level, player.getX(), player.getY(), player.getZ())) return;

        long last = LAST_ENCOUNTER_TICK.getOrDefault(player.getUUID(), 0L);
        if (gameTime - last < 1300L) return; // >= 65s cooldown per player

        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(56.0));
        if (nearby.size() >= 14) return;

        RandomSource rand = level.getRandom();
        if (rand.nextFloat() > 0.45F) return;

        BlockPos spot = findOpenFloorAhead(level, player, 26, 48, rand);
        if (spot == null || SafeZoneRegistry.isInsideHostileExclusionZone(level, spot.getX(), spot.getY(), spot.getZ())) return;

        LAST_ENCOUNTER_TICK.put(player.getUUID(), gameTime);
        float roll = rand.nextFloat();

        if (roll < 0.48F) {
            stageFactionSkirmish(level, player, spot, rand);
        } else if (roll < 0.78F) {
            stageBuilderCrew(level, spot, rand);
        } else {
            stageDistressSignal(level, player, spot, rand);
        }
    }

    /** Stages a live 2v2 Safeguard vs. Silicon Life battle with opening beam exchange! */
    private static void stageFactionSkirmish(ServerLevel level, ServerPlayer player, BlockPos spot, RandomSource rand) {
        Monster sg1 = ModEntities.SAFEGUARD_EXTERMINATOR.get().create(level);
        Monster sg2 = ExpansionEntities.ALL_TYPES.get("safeguard_hound") != null
                ? (Monster) ExpansionEntities.ALL_TYPES.get("safeguard_hound").get().create(level)
                : ModEntities.SAFEGUARD_EXTERMINATOR.get().create(level);
        Monster si1 = ModEntities.SILICON_LIFE.get().create(level);
        Monster si2 = ModEntities.SILICON_HARVESTER.get().create(level);

        if (sg1 != null) {
            sg1.moveTo(spot.getX() - 4.0, spot.getY(), spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
            sg1.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            level.addFreshEntity(sg1);
        }
        if (sg2 != null) {
            sg2.moveTo(spot.getX() - 2.5, spot.getY(), spot.getZ() + 2.5, rand.nextFloat() * 360.0F, 0.0F);
            sg2.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            level.addFreshEntity(sg2);
        }
        if (si1 != null) {
            si1.moveTo(spot.getX() + 4.5, spot.getY(), spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
            si1.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            level.addFreshEntity(si1);
        }
        if (si2 != null) {
            si2.moveTo(spot.getX() + 3.0, spot.getY(), spot.getZ() - 2.5, rand.nextFloat() * 360.0F, 0.0F);
            si2.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
            level.addFreshEntity(si2);
        }

        if (sg1 != null && si1 != null) {
            sg1.setTarget(si1);
            si1.setTarget(sg1);
            // Opening volumetric beam clash visible across the megacavern!
            BeamVisualPayload clash = new BeamVisualPayload(
                    sg1.getX(), sg1.getEyeY(), sg1.getZ(),
                    si1.getX(), si1.getEyeY(), si1.getZ(), 2, 0);
            PacketDistributor.sendToPlayer(player, clash);
            level.playSound(null, spot, ModSounds.GBE_FIRE.get(), SoundSource.HOSTILE, 0.85F, 1.35F);
        }
        if (sg2 != null && si2 != null) {
            sg2.setTarget(si2);
            si2.setTarget(sg2);
        }
    }

    /** Spawns an active Megastructure Construction Crew (1 Colossal Builder + 2 Maintenance Drones welding!). */
    private static void stageBuilderCrew(ServerLevel level, BlockPos spot, RandomSource rand) {
        var builder = ModEntities.BUILDER.get().create(level);
        if (builder != null) {
            builder.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(builder);
        }
        for (int i = 0; i < 2; i++) {
            var drone = ModEntities.MAINTENANCE_DRONE.get().create(level);
            if (drone != null) {
                drone.moveTo(spot.getX() + (i == 0 ? 3.5 : -3.5), spot.getY() + 2.2, spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(drone);
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, spot.getX() + 0.5, spot.getY() + 2.0, spot.getZ() + 0.5, 22, 2.0, 1.5, 2.0, 0.08);
        level.playSound(null, spot, ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 1.0F, 0.9F);
    }

    /** Stages a live Enclave Distress Flare (Survivor cornered by Safeguard scouts with vertical flare beam!). */
    private static void stageDistressSignal(ServerLevel level, ServerPlayer player, BlockPos spot, RandomSource rand) {
        var survivor = ModEntities.SECTOR_SURVIVOR.get().create(level);
        if (survivor != null) {
            survivor.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(survivor);
        }
        for (int i = 0; i < 2; i++) {
            var sg = ModEntities.SAFEGUARD_EXTERMINATOR.get().create(level);
            if (sg != null) {
                sg.moveTo(spot.getX() + (i == 0 ? 6.0 : -6.0), spot.getY(), spot.getZ() + 3.0, rand.nextFloat() * 360.0F, 0.0F);
                sg.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
                level.addFreshEntity(sg);
            }
        }
        // Launch dramatic vertical cyan distress flare column!
        for (int y = 0; y < 18; y++) {
            level.sendParticles(ParticleTypes.END_ROD, spot.getX() + 0.5, spot.getY() + 1.5 + y * 1.1, spot.getZ() + 0.5, 2, 0.12, 0.1, 0.12, 0.01);
        }
        level.playSound(null, spot, ModSounds.COLOSSUS_SONAR_PING.get(), SoundSource.NEUTRAL, 1.1F, 1.75F);
        player.displayClientMessage(Component.literal(
                "[SINAL DE SOCORRO DETECTADO] Um sobrevivente de Enclave disparou um sinalizador próximo!")
                .withStyle(ChatFormatting.AQUA), true);
    }

    /** Pressurized Steam Vent Geysers & Live High-Voltage Conduit Arcs around the player! */
    private static void tickReactiveEnvironment(ServerLevel level, ServerPlayer player) {
        BlockPos pPos = player.blockPosition();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        RandomSource rand = level.getRandom();
        boolean isSurge = (MegastructurePowerCycle.getCurrentPhase() == MegastructurePowerCycle.PHASE_POWER_SURGE);

        Block steamVent = ModBlocks.STEAM_VENT.get();
        Block liveVein = ModBlocks.ENERGIZED_CONDUIT_VEIN.get();
        Block capBank = ExpansionBlocks.CAPACITOR_BANK.get();

        // Lightweight randomized local probe (8 samples around player — negligible CPU cost!)
        for (int i = 0; i < 8; i++) {
            int dx = rand.nextInt(17) - 8;
            int dy = rand.nextInt(9) - 4;
            int dz = rand.nextInt(17) - 8;
            m.set(pPos.getX() + dx, pPos.getY() + dy, pPos.getZ() + dz);
            BlockState st = level.getBlockState(m);

            if (st.is(steamVent)) {
                // Pressurized steam jet eruption!
                level.sendParticles(ParticleTypes.CLOUD, m.getX() + 0.5, m.getY() + 1.1, m.getZ() + 0.5, 10, 0.25, 1.2, 0.25, 0.08);
                level.playSound(null, m, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.45F, 0.65F + rand.nextFloat() * 0.2F);
                // Updraft push on any entity standing directly above the jet!
                AABB jetBox = new AABB(m.getX(), m.getY() + 1, m.getZ(), m.getX() + 1, m.getY() + 5, m.getZ() + 1);
                for (LivingEntity le : level.getEntitiesOfClass(LivingEntity.class, jetBox)) {
                    Vec3 mv = le.getDeltaMovement();
                    le.setDeltaMovement(mv.x, Math.max(mv.y, 0.68), mv.z);
                    le.hurtMarked = true;
                }
            } else if ((st.is(liveVein) || st.is(capBank)) && (isSurge || rand.nextInt(3) == 0)) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        m.getX() + 0.5, m.getY() + 0.6, m.getZ() + 0.5, isSurge ? 12 : 4, 0.45, 0.45, 0.45, 0.08);
                if (isSurge) {
                    level.playSound(null, m, ModSounds.BUILDER_WELD.get(), SoundSource.BLOCKS, 0.35F, 1.55F + rand.nextFloat() * 0.35F);
                }
            }
        }
    }

    /** Utility check: true if entity belongs to Safeguard faction. */
    public static boolean isSafeguardFaction(LivingEntity e) {
        if (e == null) return false;
        String key = e.getType().toShortString().toLowerCase();
        return key.contains("safeguard") || key.contains("grav_turret") || key.contains("network_archon");
    }

    /** Utility check: true if entity belongs to Silicon Life / Corrupted faction. */
    public static boolean isSiliconFaction(LivingEntity e) {
        if (e == null) return false;
        String key = e.getType().toShortString().toLowerCase();
        return key.contains("silicon") || key.contains("corrupt") || key.contains("glitch") || key.contains("infected");
    }

    private static BlockPos findOpenFloorAhead(ServerLevel level, ServerPlayer player, int minDist, int maxDist, RandomSource rand) {
        Vec3 look = player.getLookAngle();
        double baseAng = Math.atan2(look.z, look.x);
        BlockPos origin = player.blockPosition();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int tries = 0; tries < 14; tries++) {
            double ang = baseAng + (rand.nextDouble() - 0.5) * Math.PI * 0.9;
            int dist = minDist + rand.nextInt(Math.max(1, maxDist - minDist));
            int tx = origin.getX() + (int) Math.round(Math.cos(ang) * dist);
            int tz = origin.getZ() + (int) Math.round(Math.sin(ang) * dist);
            for (int dy = 10; dy >= -14; dy--) {
                m.set(tx, origin.getY() + dy, tz);
                if (!level.getBlockState(m.below()).isAir()
                        && level.getBlockState(m).isAir()
                        && level.getBlockState(m.above()).isAir()
                        && level.getBlockState(m.above(2)).isAir()) {
                    return m.immutable();
                }
            }
        }
        return null;
    }

    public static void clearCache() {
        LAST_ENCOUNTER_TICK.clear();
    }
}
