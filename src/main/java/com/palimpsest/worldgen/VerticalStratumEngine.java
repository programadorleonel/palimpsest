package com.palimpsest.worldgen;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.entity.PalimpsestBossBase;
import com.palimpsest.mixin.ChunkMapAccessor;
import com.palimpsest.network.BandClearPayload;
import com.palimpsest.network.EpochSyncPayload;
import com.palimpsest.network.StratumBandSyncPayload;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PALIMPSEST Infinite Vertical Chunk-Band Streaming Engine (3,840m Super-Epochs + Strict Vertical Unloading)!
 *
 * Combines the best of both worlds:
 *  1. Inside each 4,064-block continuous span (-2032..+2031), you fall/fly ~3,840 blocks STRAIGHT
 *     with ZERO transitions, loading ONLY the 3 vertical bands around your Y (+1 velocity lookahead band).
 *  2. STRICT VERTICAL LOADING LIMIT: Unmodified bands more than 4 bands (> 512m) away vertically from all
 *     players are automatically unloaded back to empty air on both Server and Client/Sodium (BandClearPayload),
 *     keeping RAM & GPU VRAM flat forever!
 *  3. INFINITE VERTICAL CONTINUATION (±billions/trillions of blocks, ZERO void damage!):
 *     Crossing Y <= -1920 or Y >= +1920 (well before void damage at -2096!) advances activeEpoch by ±1
 *     (±3,840 true blocks), preserving the exact 14 overlapping sections (224 vertical blocks) right around
 *     the player in O(1), clearing distant bands, and summing trueY seamlessly into the millions/billions!
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID)
public final class VerticalStratumEngine {

    private static final double EPOCH_UP_TRIGGER = 1920.0;
    private static final double EPOCH_DOWN_TRIGGER = -1920.0;
    private static final int OVERLAP_SECTIONS = 14; // 254 - 240 = 14 sections (224 blocks) exact overlap!
    private static final int EPOCH_SHIFT_SECTIONS = 240; // 240 * 16 = 3840 blocks!
    private static final int UNLOAD_BAND_DISTANCE = 4; // Unload untouched bands > 512m away vertically!

    // v1.2.1 Smooth Frame-Time Streaming Budgets (eliminates CPU worker starvation & Sodium rebuild spikes!)
    private static final int DISPATCH_PER_TICK = 6;
    private static final int APPLY_PER_TICK = 4;
    private static final int UNLOAD_PER_TICK = 6;

    private record InitGenRecord(int mask, long epoch) {}
    private record BandJob(int chunkX, int chunkZ, int bandId, long epoch, int seq, int priority) {}
    private record CompletedBand(int chunkX, int chunkZ, int bandId, long epoch, int seq, int startSecIdx,
                                 LevelChunkSection[] sections, byte[] serializedBytes) {}

    private static final Map<Long, InitGenRecord> INITIAL_GEN_RECORDS = new ConcurrentHashMap<>();
    private static final Map<Long, Integer> QUEUED_BAND_MASKS = new ConcurrentHashMap<>();
    private static final PriorityBlockingQueue<BandJob> PENDING_JOBS =
            new PriorityBlockingQueue<>(512, Comparator.comparingInt(BandJob::priority));
    private static final ConcurrentLinkedQueue<CompletedBand> COMPLETED_BANDS = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger EPOCH_SEQ = new AtomicInteger(0);
    private static int epochCooldown = 0;

    private VerticalStratumEngine() {}

    public static void recordInitialBandMask(long chunkPosLong, int mask, long epoch) {
        INITIAL_GEN_RECORDS.put(chunkPosLong, new InitGenRecord(mask, epoch));
    }

    public static void syncPlayerOnJoin(ServerPlayer sp) {
        ServerLevel sl = sp.serverLevel();
        if (!PalimpsestBiomes.isInPalimpsest(sl)) return;
        long ep = PalimpsestStratumStore.get(sl).getActiveEpoch();
        PalimpsestChunkGenerator.ACTIVE_EPOCH = ep;
        PacketDistributor.sendToPlayer(sp, new EpochSyncPayload(ep, 0));
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
            PalimpsestChunkGenerator.ACTIVE_EPOCH = store.getActiveEpoch();
            PalimpsestChunkGenerator.ACTIVE_CENTER_BAND = 0;
            INITIAL_GEN_RECORDS.clear();
            QUEUED_BAND_MASKS.clear();
            PENDING_JOBS.clear();
            COMPLETED_BANDS.clear();
            EPOCH_SEQ.incrementAndGet();
            epochCooldown = 10;
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        INITIAL_GEN_RECORDS.clear();
        QUEUED_BAND_MASKS.clear();
        PENDING_JOBS.clear();
        COMPLETED_BANDS.clear();
        PalimpsestChunkGenerator.ACTIVE_EPOCH = 0L;
        PalimpsestChunkGenerator.ACTIVE_CENTER_BAND = 0;
        epochCooldown = 0;
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
            BlockPos p = event.getPos();
            store.recordBlockDelta(p.getX(), p.getY(), p.getZ(), store.getActiveEpoch(), event.getPlacedBlock());
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
            BlockPos p = event.getPos();
            store.recordBlockDelta(p.getX(), p.getY(), p.getZ(), store.getActiveEpoch(), Blocks.AIR.defaultBlockState());
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !PalimpsestBiomes.isInPalimpsest(sl)) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        if (!sl.getServer().isSameThread()) return; // Ignore Distant Horizons background thread chunk loads

        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        long activeEpoch = store.getActiveEpoch();
        long posLong = chunk.getPos().toLong();

        InitGenRecord rec = INITIAL_GEN_RECORDS.remove(posLong);
        if (rec != null) {
            if (rec.epoch() == activeEpoch) {
                store.markMask(posLong, rec.mask());
                store.setChunkEpoch(posLong, activeEpoch);
                return;
            }
        }

        // Reconcile horizontal chunks loaded from disk from a DIFFERENT vertical Super-Epoch!
        long chunkEpoch = store.getChunkEpoch(posLong, activeEpoch);
        if (chunkEpoch != activeEpoch) {
            clearAllChunkSections(chunk);
            store.setMask(posLong, 0);
            store.setChunkEpoch(posLong, activeEpoch);
            QUEUED_BAND_MASKS.remove(posLong);
            chunk.setUnsaved(true);
        } else {
            store.setChunkEpoch(posLong, activeEpoch);
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            QUEUED_BAND_MASKS.remove(event.getChunk().getPos().toLong());
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel sl : event.getServer().getAllLevels()) {
            if (!PalimpsestBiomes.isInPalimpsest(sl)) continue;
            if (epochCooldown > 0) epochCooldown--;

            List<ServerPlayer> players = sl.players();
            if (players.isEmpty()) continue;

            ServerPlayer lead = players.get(0);
            PalimpsestChunkGenerator.ACTIVE_CENTER_BAND = PalimpsestChunkGenerator.bandForY(lead.getBlockY());

            // 1. Check infinite Super-Epoch continuation BEFORE void damage (-1920 / +1920 -> ±3,840 seamless!)
            if (epochCooldown == 0) {
                double py = lead.getY();
                if (py <= EPOCH_DOWN_TRIGGER) {
                    advanceSuperEpoch(sl, -1);
                } else if (py >= EPOCH_UP_TRIGGER) {
                    advanceSuperEpoch(sl, +1);
                }
            }

            long tick = sl.getGameTime();
            // 2. Scan and stream missing vertical bands every 12 ticks (0.6s) — eliminates per-tick full ChunkMap scans!
            if (tick % 12L == 0L) {
                scanAndQueueMissingBands(sl, players);
            }

            // 3. Enforce strict vertical loading ceiling: unload far untouched bands (> 512m away) every 30 ticks!
            if (tick % 30L == 0L) {
                unloadDistantVerticalBands(sl, players);
            }

            pumpBandStreaming(sl);
        }
    }

    /**
     * Realigns the world back to Epoch 0 (e.g. when using SectorTranslocatorItem to warp to a Sector Boss Arena).
     */
    public static void alignToEpochZero(ServerLevel sl) {
        alignToEpochAndY(sl, 0L, PalimpsestChunkGenerator.SPAWN_Y);
    }

    /**
     * Realigns the world to target Epoch & vertical band (used for multi-floor vertical teleports!).
     */
    public static void alignToEpochAndY(ServerLevel sl, long targetEpoch, int targetLocalY) {
        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        PalimpsestChunkGenerator.ACTIVE_CENTER_BAND = PalimpsestChunkGenerator.bandForY(targetLocalY);
        if (store.getActiveEpoch() == targetEpoch) return;

        store.setActiveEpoch(targetEpoch);
        store.resetEditedMasksForEpochChange();
        PalimpsestChunkGenerator.ACTIVE_EPOCH = targetEpoch;
        EPOCH_SEQ.incrementAndGet();
        PENDING_JOBS.clear();
        COMPLETED_BANDS.clear();
        QUEUED_BAND_MASKS.clear();
        epochCooldown = 10;

        for (ChunkHolder holder : ((ChunkMapAccessor) sl.getChunkSource().chunkMap).palimpsest$getChunks()) {
            LevelChunk chunk = holder.getChunkToSend();
            if (chunk == null) chunk = holder.getTickingChunk();
            if (chunk == null) continue;
            clearAllChunkSections(chunk);
            long posLong = chunk.getPos().toLong();
            store.setMask(posLong, 0);
            store.setChunkEpoch(posLong, targetEpoch);
            chunk.setUnsaved(true);
        }
        for (ServerPlayer sp : sl.players()) {
            PacketDistributor.sendToPlayer(sp, new EpochSyncPayload(targetEpoch, 0));
        }
    }

    /**
     * Immediately populates the destination vertical band (±1) for the 3x3 chunk neighborhood
     * around a multi-floor teleport target so upper/lower Boss Arenas are 100% solid on arrival!
     */
    public static void ensureImmediateArrivalBands(ServerLevel sl, BlockPos dest) {
        if (!(sl.getChunkSource().getGenerator() instanceof PalimpsestChunkGenerator gen)) return;
        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        long epoch = store.getActiveEpoch();
        int centerBand = PalimpsestChunkGenerator.bandForY(dest.getY());
        PalimpsestChunkGenerator.ACTIVE_CENTER_BAND = centerBand;
        int minB = Math.max(PalimpsestChunkGenerator.MIN_BAND, centerBand - 1);
        int maxB = Math.min(PalimpsestChunkGenerator.MAX_BAND, centerBand + 1);
        int ccx = dest.getX() >> 4;
        int ccz = dest.getZ() >> 4;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = ccx + dx;
                int cz = ccz + dz;
                LevelChunk chunk = sl.getChunk(cx, cz);
                long posLong = chunk.getPos().toLong();
                LevelChunkSection[] secs = chunk.getSections();
                if (secs.length == 0) continue;
                PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();

                for (int b = minB; b <= maxB; b++) {
                    if (store.hasBand(posLong, b)) continue;
                    int startY = PalimpsestChunkGenerator.bandMinY(b);
                    int endY = PalimpsestChunkGenerator.bandMaxY(b);
                    int startSecIdx = (startY >> 4) - chunk.getMinSection();
                    int secCount = (endY - startY) >> 4;
                    if (startSecIdx < 0 || startSecIdx + secCount > secs.length) continue;

                    LevelChunkSection[] newSecs = new LevelChunkSection[secCount];
                    for (int i = 0; i < secCount; i++) newSecs[i] = createEmptySection(templateBiomes);
                    gen.generateVerticalBand(cx, cz, b, epoch, newSecs);
                    for (int i = 0; i < secCount; i++) {
                        newSecs[i].recalcBlockCounts();
                        secs[startSecIdx + i] = newSecs[i];
                    }
                    hydrateSectionBlockEntities(chunk, startSecIdx, secCount);
                    store.markMask(posLong, PalimpsestChunkGenerator.bandBit(b));
                    chunk.setUnsaved(true);
                }
            }
        }
    }

    /**
     * Seamless Super-Epoch Continuation (+1 UP / -1 DOWN, ±3,840 true blocks).
     * Preserves the exact 14 overlapping sections (224 vertical blocks right around the player!) in O(1),
     * clears far sections, keeps player velocity & camera 100% intact via RelativeMovement.ALL, and streams ahead!
     */
    private static void advanceSuperEpoch(ServerLevel sl, int deltaEpoch) {
        epochCooldown = 16;
        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        long newEpoch = store.getActiveEpoch() + deltaEpoch;
        store.setActiveEpoch(newEpoch);
        store.resetEditedMasksForEpochChange();
        PalimpsestChunkGenerator.ACTIVE_EPOCH = newEpoch;

        EPOCH_SEQ.incrementAndGet();
        PENDING_JOBS.clear();
        COMPLETED_BANDS.clear();
        QUEUED_BAND_MASKS.clear();

        int yShift = (int) (-deltaEpoch * PalimpsestChunkGenerator.EPOCH_SPAN); // +3840 when falling, -3840 when rising
        // Overlap bitmask: Band +15 (7 secs 247..253) when falling, Band -16 (7 secs 0..6) when rising
        int preservedBandMask = (deltaEpoch < 0)
                ? PalimpsestChunkGenerator.bandBit(PalimpsestChunkGenerator.MAX_BAND)
                : PalimpsestChunkGenerator.bandBit(PalimpsestChunkGenerator.MIN_BAND);

        // 1. O(1) Overlap Section Shift on all resident server chunks (preserves 224m around the player!)
        for (ChunkHolder holder : ((ChunkMapAccessor) sl.getChunkSource().chunkMap).palimpsest$getChunks()) {
            LevelChunk chunk = holder.getChunkToSend();
            if (chunk == null) chunk = holder.getTickingChunk();
            if (chunk == null) continue;

            LevelChunkSection[] secs = chunk.getSections();
            if (secs.length == 254) {
                PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();
                if (deltaEpoch < 0) {
                    // Falling past -1920: old 0..13 -> new 240..253 (exact same trueY!), clear 0..239
                    for (int k = 0; k < OVERLAP_SECTIONS; k++) {
                        secs[EPOCH_SHIFT_SECTIONS + k] = secs[k];
                    }
                    for (int i = 0; i < EPOCH_SHIFT_SECTIONS; i++) {
                        secs[i] = createEmptySection(templateBiomes);
                    }
                } else {
                    // Rising past +1920: old 240..253 -> new 0..13 (exact same trueY!), clear 14..253
                    for (int k = 0; k < OVERLAP_SECTIONS; k++) {
                        secs[k] = secs[EPOCH_SHIFT_SECTIONS + k];
                    }
                    for (int i = OVERLAP_SECTIONS; i < 254; i++) {
                        secs[i] = createEmptySection(templateBiomes);
                    }
                }
            }

            shiftChunkBlockEntities(sl, chunk, yShift);
            chunk.setUnsaved(true);

            long posLong = chunk.getPos().toLong();
            store.setMask(posLong, preservedBandMask);
            store.setChunkEpoch(posLong, newEpoch);
        }

        // 2. Shift non-player entities cleanly
        List<Entity> toShift = new ArrayList<>();
        for (Entity e : sl.getAllEntities()) {
            if (!(e instanceof ServerPlayer)) toShift.add(e);
        }
        for (Entity e : toShift) {
            if (!e.isAlive()) continue;
            double ny = e.getY() + yShift;
            if (ny >= PalimpsestChunkGenerator.MIN_Y + 4 && ny <= PalimpsestChunkGenerator.MAX_Y - 4) {
                e.yo += yShift;
                e.yOld += yShift;
                e.setPos(e.getX(), ny, e.getZ());
            } else if (e instanceof PalimpsestBossBase) {
                double clamped = Math.max(PalimpsestChunkGenerator.MIN_Y + 16, Math.min(PalimpsestChunkGenerator.MAX_Y - 16, ny));
                e.setPos(e.getX(), clamped, e.getZ());
            } else {
                e.discard();
            }
        }

        // 3. Notify all players (Client overlap copy + Sodium clear FIRST, RelativeMovement.ALL SECOND!)
        for (ServerPlayer sp : sl.players()) {
            PacketDistributor.sendToPlayer(sp, new EpochSyncPayload(newEpoch, deltaEpoch));
            sp.connection.teleport(
                    sp.getX(),
                    sp.getY() + yShift,
                    sp.getZ(),
                    sp.getYRot(),
                    sp.getXRot(),
                    RelativeMovement.ALL
            );
            sp.fallDistance = 0.0F;
        }

        // Immediately queue bands right ahead of the player so there is ZERO wait!
        scanAndQueueMissingBands(sl, sl.players());
    }

    private static void scanAndQueueMissingBands(ServerLevel sl, List<ServerPlayer> players) {
        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        long activeEpoch = store.getActiveEpoch();
        int seq = EPOCH_SEQ.get();

        for (ServerPlayer player : players) {
            int pBand = PalimpsestChunkGenerator.bandForY(player.getBlockY());
            double vy = player.getDeltaMovement().y;

            // Core 3-level vertical window: [1 below, current, 1 above] + 1 extra lookahead band during fast fall/ascent!
            int minTargetBand = Math.max(PalimpsestChunkGenerator.MIN_BAND, pBand - (vy < -0.22 ? 2 : 1));
            int maxTargetBand = Math.min(PalimpsestChunkGenerator.MAX_BAND, pBand + (vy > 0.22 ? 2 : 1));

            int reqMask = 0;
            for (int b = minTargetBand; b <= maxTargetBand; b++) {
                reqMask |= PalimpsestChunkGenerator.bandBit(b);
            }

            int pCx = player.chunkPosition().x;
            int pCz = player.chunkPosition().z;

            for (ChunkHolder holder : ((ChunkMapAccessor) sl.getChunkSource().chunkMap).palimpsest$getChunks()) {
                LevelChunk chunk = holder.getChunkToSend();
                if (chunk == null) chunk = holder.getTickingChunk();
                if (chunk == null) continue;

                long posLong = chunk.getPos().toLong();
                int existing = store.getMask(posLong) | QUEUED_BAND_MASKS.getOrDefault(posLong, 0);
                int missing = reqMask & ~existing;
                if (missing == 0) continue;

                int dx = chunk.getPos().x - pCx;
                int dz = chunk.getPos().z - pCz;
                int distSq = dx * dx + dz * dz;

                for (int b = minTargetBand; b <= maxTargetBand; b++) {
                    int bit = PalimpsestChunkGenerator.bandBit(b);
                    if ((missing & bit) == 0) continue;

                    int bandDist = Math.abs(b - pBand);
                    int dirBonus = ((vy < -0.22 && b < pBand) || (vy > 0.22 && b > pBand)) ? 0 : 12;
                    int priority = distSq * 4 + bandDist * 18 + dirBonus;

                    QUEUED_BAND_MASKS.merge(posLong, bit, (oldV, addV) -> oldV | addV);
                    PENDING_JOBS.add(new BandJob(chunk.getPos().x, chunk.getPos().z, b, activeEpoch, seq, priority));
                }
            }
        }
    }

    /**
     * Enforces a STRICT VERTICAL LOADING LIMIT: unloads untouched vertical bands > 512m away
     * vertically from every player on both Server & Client/Sodium, keeping RAM & GPU flat forever!
     */
    private static void unloadDistantVerticalBands(ServerLevel sl, List<ServerPlayer> players) {
        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        int unloaded = 0;
        int viewDist = sl.getServer().getPlayerList().getViewDistance() + 3;

        for (ChunkHolder holder : ((ChunkMapAccessor) sl.getChunkSource().chunkMap).palimpsest$getChunks()) {
            if (unloaded >= UNLOAD_PER_TICK) break;
            LevelChunk chunk = holder.getChunkToSend();
            if (chunk == null) chunk = holder.getTickingChunk();
            if (chunk == null) continue;

            long posLong = chunk.getPos().toLong();
            int mask = store.getMask(posLong);
            if (mask == 0) continue;

            LevelChunkSection[] secs = chunk.getSections();
            PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();

            for (int b = PalimpsestChunkGenerator.MIN_BAND; b <= PalimpsestChunkGenerator.MAX_BAND; b++) {
                if (unloaded >= UNLOAD_PER_TICK) break;
                int bit = PalimpsestChunkGenerator.bandBit(b);
                if ((mask & bit) == 0) continue;
                if (store.isBandEdited(posLong, b)) continue; // Never unload bands containing player builds!

                boolean nearAnyPlayer = false;
                for (ServerPlayer sp : players) {
                    int pb = PalimpsestChunkGenerator.bandForY(sp.getBlockY());
                    if (Math.abs(b - pb) < UNLOAD_BAND_DISTANCE) {
                        nearAnyPlayer = true;
                        break;
                    }
                }
                if (nearAnyPlayer) continue;

                int startY = PalimpsestChunkGenerator.bandMinY(b);
                int endY = PalimpsestChunkGenerator.bandMaxY(b);
                if (hasBlockEntityInYRange(chunk, startY, endY)) continue;

                int startSecIdx = (startY >> 4) - chunk.getMinSection();
                int secCount = (endY - startY) >> 4;
                if (startSecIdx < 0 || startSecIdx + secCount > secs.length) continue;

                for (int i = 0; i < secCount; i++) {
                    secs[startSecIdx + i] = createEmptySection(templateBiomes);
                }
                store.clearBandBit(posLong, b);
                QUEUED_BAND_MASKS.computeIfPresent(posLong, (k, v) -> v & ~bit);
                chunk.setUnsaved(true);
                unloaded++;

                BandClearPayload clearPkt = new BandClearPayload(chunk.getPos().x, chunk.getPos().z, startSecIdx, secCount);
                for (ServerPlayer sp : players) {
                    if (Math.abs(sp.chunkPosition().x - chunk.getPos().x) <= viewDist
                            && Math.abs(sp.chunkPosition().z - chunk.getPos().z) <= viewDist) {
                        PacketDistributor.sendToPlayer(sp, clearPkt);
                    }
                }
            }
        }
    }

    private static void pumpBandStreaming(ServerLevel sl) {
        if (PENDING_JOBS.isEmpty() && COMPLETED_BANDS.isEmpty()) return;
        if (!(sl.getChunkSource().getGenerator() instanceof PalimpsestChunkGenerator gen)) return;

        PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
        int curSeq = EPOCH_SEQ.get();

        // 1. Dispatch up to DISPATCH_PER_TICK closest vertical bands to background threads
        int dispatched = 0;
        while (dispatched < DISPATCH_PER_TICK) {
            BandJob job = PENDING_JOBS.poll();
            if (job == null) break;
            if (job.seq() != curSeq) continue;

            long posLong = ChunkPos.asLong(job.chunkX(), job.chunkZ());
            if (store.hasBand(posLong, job.bandId())) continue;

            LevelChunk chunk = sl.getChunkSource().getChunkNow(job.chunkX(), job.chunkZ());
            if (chunk == null) {
                QUEUED_BAND_MASKS.remove(posLong);
                continue;
            }

            int startY = PalimpsestChunkGenerator.bandMinY(job.bandId());
            int endY = PalimpsestChunkGenerator.bandMaxY(job.bandId());
            int startSecIdx = (startY >> 4) - chunk.getMinSection();
            int secCount = (endY - startY) >> 4;
            if (startSecIdx < 0 || startSecIdx + secCount > chunk.getSections().length) {
                int bit = PalimpsestChunkGenerator.bandBit(job.bandId());
                QUEUED_BAND_MASKS.computeIfPresent(posLong, (k, v) -> v & ~bit);
                continue;
            }

            PalettedContainerRO<Holder<Biome>> templateBiomes = chunk.getSection(0).getBiomes();
            dispatched++;

            Util.backgroundExecutor().execute(() -> {
                if (EPOCH_SEQ.get() != job.seq()) return;

                LevelChunkSection[] newSecs = new LevelChunkSection[secCount];
                for (int i = 0; i < secCount; i++) {
                    newSecs[i] = createEmptySection(templateBiomes);
                }

                // Pure deterministic generation at the exact true world Y range for this Super-Epoch!
                gen.generateVerticalBand(job.chunkX(), job.chunkZ(), job.bandId(), job.epoch(), newSecs);

                // Re-apply any persistent player-modified blocks saved for this exact global band!
                long globalBandY = Math.floorDiv(job.epoch() * PalimpsestChunkGenerator.EPOCH_SPAN + startY,
                        (long) PalimpsestChunkGenerator.BAND_HEIGHT);
                Map<Integer, BlockState> deltas = store.getBandDeltas(job.chunkX(), globalBandY, job.chunkZ());
                if (!deltas.isEmpty()) {
                    for (Map.Entry<Integer, BlockState> e : deltas.entrySet()) {
                        int p = e.getKey();
                        int lx = PalimpsestStratumStore.unpackLx(p);
                        int by = PalimpsestStratumStore.unpackBandY(p);
                        int lz = PalimpsestStratumStore.unpackLz(p);
                        int localY = (int) (globalBandY * PalimpsestChunkGenerator.BAND_HEIGHT + by - job.epoch() * PalimpsestChunkGenerator.EPOCH_SPAN);
                        if (localY >= startY && localY < endY) {
                            int sIdx = (localY - startY) >> 4;
                            newSecs[sIdx].setBlockState(lx, localY & 15, lz, e.getValue(), false);
                        }
                    }
                }

                ByteBuf raw = Unpooled.buffer(4096);
                try {
                    FriendlyByteBuf fbuf = new FriendlyByteBuf(raw);
                    for (LevelChunkSection sec : newSecs) {
                        sec.recalcBlockCounts();
                        sec.write(fbuf);
                    }
                    byte[] bytes = new byte[raw.readableBytes()];
                    raw.readBytes(bytes);
                    COMPLETED_BANDS.add(new CompletedBand(
                            job.chunkX(), job.chunkZ(), job.bandId(), job.epoch(), job.seq(), startSecIdx, newSecs, bytes
                    ));
                } finally {
                    raw.release();
                }
            });
        }

        // 2. Apply up to APPLY_PER_TICK completed vertical bands & stream compact updates to clients
        int applied = 0;
        while (applied < APPLY_PER_TICK) {
            CompletedBand done = COMPLETED_BANDS.poll();
            if (done == null) break;
            if (done.seq() != curSeq) continue;

            LevelChunk chunk = sl.getChunkSource().getChunkNow(done.chunkX(), done.chunkZ());
            if (chunk == null) continue;

            long posLong = chunk.getPos().toLong();
            int bit = PalimpsestChunkGenerator.bandBit(done.bandId());
            if ((store.getMask(posLong) & bit) != 0) continue;

            LevelChunkSection[] secs = chunk.getSections();
            int startIdx = done.startSecIdx();
            int count = done.sections().length;
            if (startIdx < 0 || startIdx + count > secs.length) continue;

            for (int i = 0; i < count; i++) {
                secs[startIdx + i] = done.sections()[i];
            }
            hydrateSectionBlockEntities(chunk, startIdx, count);
            store.markMask(posLong, bit);
            chunk.setUnsaved(true);
            applied++;

            StratumBandSyncPayload payload = new StratumBandSyncPayload(
                    done.chunkX(), done.chunkZ(), startIdx, count, done.serializedBytes()
            );
            int viewDist = sl.getServer().getPlayerList().getViewDistance() + 3;
            for (ServerPlayer sp : sl.players()) {
                if (Math.abs(sp.chunkPosition().x - done.chunkX()) <= viewDist
                        && Math.abs(sp.chunkPosition().z - done.chunkZ()) <= viewDist) {
                    PacketDistributor.sendToPlayer(sp, payload);
                }
            }
        }
    }

    private static boolean hasBlockEntityInYRange(LevelChunk chunk, int minY, int maxY) {
        if (chunk.getBlockEntities().isEmpty()) return false;
        for (BlockPos bp : chunk.getBlockEntities().keySet()) {
            int y = bp.getY();
            if (y >= minY && y < maxY) return true;
        }
        return false;
    }

    /** Ensures BlastDoor, HologramWall, LoreProjector & AnimatedProp blocks placed via LevelChunkSection immediately get live BlockEntities! */
    public static void hydrateSectionBlockEntities(LevelChunk chunk, int startSecIdx, int secCount) {
        LevelChunkSection[] secs = chunk.getSections();
        int baseX = chunk.getPos().getMinBlockX();
        int baseZ = chunk.getPos().getMinBlockZ();
        int minSec = chunk.getMinSection();
        for (int i = 0; i < secCount; i++) {
            int sIdx = startSecIdx + i;
            if (sIdx < 0 || sIdx >= secs.length) continue;
            LevelChunkSection sec = secs[sIdx];
            // v1.2.1 O(1) Palette Fast-Skip: ~98% of sections have zero BlockEntities -> skip all 4,096 reads instantly!
            if (sec == null || sec.hasOnlyAir() || !sec.maybeHas(BlockState::hasBlockEntity)) continue;
            int baseY = (minSec + sIdx) << 4;
            for (int ly = 0; ly < 16; ly++) {
                for (int lz = 0; lz < 16; lz++) {
                    for (int lx = 0; lx < 16; lx++) {
                        BlockState st = sec.getBlockState(lx, ly, lz);
                        if (st.hasBlockEntity() && st.getBlock() instanceof net.minecraft.world.level.block.EntityBlock eb) {
                            BlockPos bp = new BlockPos(baseX + lx, baseY + ly, baseZ + lz);
                            if (chunk.getBlockEntity(bp) == null) {
                                BlockEntity be = eb.newBlockEntity(bp, st);
                                if (be != null) chunk.setBlockEntity(be);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void clearAllChunkSections(LevelChunk chunk) {
        LevelChunkSection[] secs = chunk.getSections();
        if (secs.length == 0) return;
        PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();
        for (int i = 0; i < secs.length; i++) {
            if (!secs[i].hasOnlyAir()) {
                secs[i] = createEmptySection(templateBiomes);
            }
        }
        for (BlockPos bp : new ArrayList<>(chunk.getBlockEntities().keySet())) {
            chunk.removeBlockEntity(bp);
        }
    }

    private static LevelChunkSection createEmptySection(PalettedContainerRO<Holder<Biome>> templateBiomes) {
        return new LevelChunkSection(
                new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES),
                templateBiomes.recreate()
        );
    }

    private static void shiftChunkBlockEntities(ServerLevel sl, LevelChunk chunk, int yOffset) {
        if (chunk.getBlockEntities().isEmpty()) return;
        List<BlockPos> oldPositions = new ArrayList<>(chunk.getBlockEntities().keySet());
        List<CompoundTag> savedTags = new ArrayList<>(oldPositions.size());
        List<BlockPos> newPositions = new ArrayList<>(oldPositions.size());

        for (BlockPos oldPos : oldPositions) {
            BlockEntity be = chunk.getBlockEntity(oldPos);
            if (be != null) {
                savedTags.add(be.saveWithFullMetadata(sl.registryAccess()));
                newPositions.add(oldPos.offset(0, yOffset, 0));
            } else {
                savedTags.add(null);
                newPositions.add(null);
            }
            chunk.removeBlockEntity(oldPos);
        }

        for (int i = 0; i < savedTags.size(); i++) {
            CompoundTag tag = savedTags.get(i);
            BlockPos np = newPositions.get(i);
            if (tag == null || np == null) continue;
            if (np.getY() < PalimpsestChunkGenerator.MIN_Y || np.getY() >= PalimpsestChunkGenerator.MAX_Y) continue;

            BlockState stateAtNew = chunk.getBlockState(np);
            if (!stateAtNew.hasBlockEntity()) continue;
            tag.putInt("x", np.getX());
            tag.putInt("y", np.getY());
            tag.putInt("z", np.getZ());
            BlockEntity loaded = BlockEntity.loadStatic(np, stateAtNew, tag, sl.registryAccess());
            if (loaded != null) chunk.setBlockEntity(loaded);
        }
    }
}
