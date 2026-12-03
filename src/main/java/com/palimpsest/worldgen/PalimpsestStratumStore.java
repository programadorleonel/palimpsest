package com.palimpsest.worldgen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Persistent infinite-verticality SavedData for 3,840m Super-Epochs + Strict Vertical Band Unloading:
 *  - activeEpoch: unbounded long (-∞..+∞, ±billions/trillions of blocks!)
 *  - chunkBandMasks: 32-bit bitmask of currently resident vertical bands per chunk
 *  - chunkEpochs: which epoch each chunk currently holds on disk
 *  - editedBandMasks: which bands contain player edits (so vertical unloading NEVER discards your builds!)
 *  - blockDeltas: sparse persistent player block edits keyed by (cx, globalWorldBandY, cz) across ALL epochs!
 */
public class PalimpsestStratumStore extends SavedData {

    private static final String DATA_NAME = "palimpsest_infinite_bands";

    public record GlobalBandKey(int chunkX, long globalBandY, int chunkZ) {}

    private long activeEpoch = 0L;
    private final Map<Long, Integer> chunkBandMasks = new ConcurrentHashMap<>();
    private final Map<Long, Long> chunkEpochs = new ConcurrentHashMap<>();
    private final Map<Long, Integer> editedBandMasks = new ConcurrentHashMap<>();
    private final Map<GlobalBandKey, Map<Integer, BlockState>> blockDeltas = new ConcurrentHashMap<>();

    public static PalimpsestStratumStore get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(PalimpsestStratumStore::new, PalimpsestStratumStore::load),
                DATA_NAME
        );
    }

    public static int packBandLocal(int lx, int bandY, int lz) {
        return ((bandY & 0x7F) << 8) | ((lx & 0xF) << 4) | (lz & 0xF);
    }

    public static int unpackLx(int packed) { return (packed >> 4) & 0xF; }
    public static int unpackBandY(int packed) { return (packed >> 8) & 0x7F; }
    public static int unpackLz(int packed) { return packed & 0xF; }

    public long getActiveEpoch() { return activeEpoch; }

    public void setActiveEpoch(long epoch) {
        if (this.activeEpoch != epoch) {
            this.activeEpoch = epoch;
            setDirty();
        }
    }

    public int getMask(long chunkPosLong) {
        return chunkBandMasks.getOrDefault(chunkPosLong, 0);
    }

    public boolean hasBand(long chunkPosLong, int bandId) {
        return (getMask(chunkPosLong) & PalimpsestChunkGenerator.bandBit(bandId)) != 0;
    }

    public void setMask(long chunkPosLong, int mask) {
        chunkBandMasks.put(chunkPosLong, mask);
        setDirty();
    }

    public void markMask(long chunkPosLong, int bits) {
        chunkBandMasks.merge(chunkPosLong, bits, (oldV, addV) -> oldV | addV);
        setDirty();
    }

    public void clearBandBit(long chunkPosLong, int bandId) {
        int bit = PalimpsestChunkGenerator.bandBit(bandId);
        chunkBandMasks.computeIfPresent(chunkPosLong, (k, v) -> v & ~bit);
        setDirty();
    }

    public long getChunkEpoch(long chunkPosLong, long fallback) {
        return chunkEpochs.getOrDefault(chunkPosLong, fallback);
    }

    public void setChunkEpoch(long chunkPosLong, long epoch) {
        Long prev = chunkEpochs.put(chunkPosLong, epoch);
        if (prev == null || prev != epoch) setDirty();
    }

    public boolean isBandEdited(long chunkPosLong, int bandId) {
        return (editedBandMasks.getOrDefault(chunkPosLong, 0) & PalimpsestChunkGenerator.bandBit(bandId)) != 0;
    }

    public void resetEditedMasksForEpochChange() {
        editedBandMasks.clear();
        setDirty();
    }

    public void recordBlockDelta(int worldX, int localY, int worldZ, long epoch, BlockState newState) {
        long trueY = epoch * PalimpsestChunkGenerator.EPOCH_SPAN + localY;
        int cx = worldX >> 4;
        int cz = worldZ >> 4;
        long globalBandY = Math.floorDiv(trueY, (long) PalimpsestChunkGenerator.BAND_HEIGHT);
        int bandY = Math.floorMod(trueY, PalimpsestChunkGenerator.BAND_HEIGHT);
        int lx = worldX & 15;
        int lz = worldZ & 15;

        long posLong = net.minecraft.world.level.ChunkPos.asLong(cx, cz);
        int localBandId = PalimpsestChunkGenerator.bandForY(localY);
        editedBandMasks.merge(posLong, PalimpsestChunkGenerator.bandBit(localBandId), (a, b) -> a | b);

        GlobalBandKey key = new GlobalBandKey(cx, globalBandY, cz);
        blockDeltas.computeIfAbsent(key, k -> new ConcurrentHashMap<>())
                .put(packBandLocal(lx, bandY, lz), newState);
        setDirty();
    }

    public Map<Integer, BlockState> getBandDeltas(int chunkX, long globalBandY, int chunkZ) {
        Map<Integer, BlockState> m = blockDeltas.get(new GlobalBandKey(chunkX, globalBandY, chunkZ));
        return m == null ? Collections.emptyMap() : m;
    }

    public static PalimpsestStratumStore load(CompoundTag tag, HolderLookup.Provider registries) {
        PalimpsestStratumStore store = new PalimpsestStratumStore();
        store.activeEpoch = tag.getLong("active_epoch");

        long[] keys = tag.getLongArray("k");
        int[] masks = tag.getIntArray("m");
        long[] epochs = tag.getLongArray("ep");
        int len = Math.min(keys.length, masks.length);
        for (int i = 0; i < len; i++) {
            store.chunkBandMasks.put(keys[i], masks[i]);
            store.chunkEpochs.put(keys[i], i < epochs.length ? epochs[i] : store.activeEpoch);
        }

        ListTag bandList = tag.getList("deltas", Tag.TAG_COMPOUND);
        for (int i = 0; i < bandList.size(); i++) {
            CompoundTag bTag = bandList.getCompound(i);
            GlobalBandKey key = new GlobalBandKey(bTag.getInt("cx"), bTag.getLong("gb"), bTag.getInt("cz"));
            ListTag edits = bTag.getList("e", Tag.TAG_COMPOUND);
            Map<Integer, BlockState> map = new ConcurrentHashMap<>();
            for (int j = 0; j < edits.size(); j++) {
                CompoundTag ed = edits.getCompound(j);
                BlockState st = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), ed.getCompound("s"));
                map.put(ed.getInt("p"), st);
            }
            if (!map.isEmpty()) store.blockDeltas.put(key, map);
        }
        return store;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("active_epoch", activeEpoch);

        Map<Long, Integer> snap = new HashMap<>(chunkBandMasks);
        long[] keys = new long[snap.size()];
        int[] masks = new int[snap.size()];
        long[] epochs = new long[snap.size()];
        int idx = 0;
        for (Map.Entry<Long, Integer> e : snap.entrySet()) {
            keys[idx] = e.getKey();
            masks[idx] = e.getValue();
            epochs[idx] = chunkEpochs.getOrDefault(e.getKey(), activeEpoch);
            idx++;
        }
        tag.putLongArray("k", keys);
        tag.putIntArray("m", masks);
        tag.putLongArray("ep", epochs);

        ListTag bandList = new ListTag();
        for (Map.Entry<GlobalBandKey, Map<Integer, BlockState>> entry : new HashMap<>(blockDeltas).entrySet()) {
            if (entry.getValue().isEmpty()) continue;
            CompoundTag bTag = new CompoundTag();
            bTag.putInt("cx", entry.getKey().chunkX());
            bTag.putLong("gb", entry.getKey().globalBandY());
            bTag.putInt("cz", entry.getKey().chunkZ());
            ListTag edits = new ListTag();
            for (Map.Entry<Integer, BlockState> ed : entry.getValue().entrySet()) {
                CompoundTag et = new CompoundTag();
                et.putInt("p", ed.getKey());
                et.put("s", NbtUtils.writeBlockState(ed.getValue()));
                edits.add(et);
            }
            bTag.put("e", edits);
            bandList.add(bTag);
        }
        tag.put("deltas", bandList);
        return tag;
    }
}
