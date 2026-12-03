package com.palimpsest.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Multiplayer-persistent World SavedData for Ending B [INTEGRAR]:
 * Stores players who voluntarily integrated into O PALIMPSEST so they manifest
 * as wandering Anomaly NPCs carrying their own username and exploration memories
 * for other players to encounter inside the Megastructure.
 */
public class PalimpsestWorldData extends SavedData {

    private static final String DATA_NAME = "palimpsest_integrated_anomalies";

    public record IntegratedMemory(String playerName, int sectorsExplored, int deepestLayer, String farewellLog) {}

    private final List<IntegratedMemory> integratedPlayers = new ArrayList<>();
    private final List<net.minecraft.core.BlockPos> playerSafeZones = new ArrayList<>();
    private boolean cycleSilenced = false;

    public static PalimpsestWorldData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(PalimpsestWorldData::new, PalimpsestWorldData::load),
                DATA_NAME
        );
    }

    public static PalimpsestWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        PalimpsestWorldData data = new PalimpsestWorldData();
        data.cycleSilenced = tag.getBoolean("cycle_silenced");
        ListTag list = tag.getList("integrated", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            data.integratedPlayers.add(new IntegratedMemory(
                    entry.getString("name"),
                    entry.getInt("sectors"),
                    entry.getInt("depth"),
                    entry.getString("log")
            ));
        }
        ListTag szList = tag.getList("player_safe_zones", Tag.TAG_COMPOUND);
        for (int i = 0; i < szList.size(); i++) {
            CompoundTag e = szList.getCompound(i);
            data.playerSafeZones.add(new net.minecraft.core.BlockPos(e.getInt("x"), e.getInt("y"), e.getInt("z")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("cycle_silenced", cycleSilenced);
        ListTag list = new ListTag();
        for (IntegratedMemory mem : integratedPlayers) {
            CompoundTag entry = new CompoundTag();
            entry.putString("name", mem.playerName());
            entry.putInt("sectors", mem.sectorsExplored());
            entry.putInt("depth", mem.deepestLayer());
            entry.putString("log", mem.farewellLog());
            list.add(entry);
        }
        tag.put("integrated", list);
        ListTag szList = new ListTag();
        for (net.minecraft.core.BlockPos bp : playerSafeZones) {
            CompoundTag e = new CompoundTag();
            e.putInt("x", bp.getX());
            e.putInt("y", bp.getY());
            e.putInt("z", bp.getZ());
            szList.add(e);
        }
        tag.put("player_safe_zones", szList);
        return tag;
    }

    public void addPlayerSafeZone(net.minecraft.core.BlockPos pos) {
        if (!playerSafeZones.contains(pos)) {
            playerSafeZones.add(pos.immutable());
            setDirty();
        }
    }

    public void removePlayerSafeZone(net.minecraft.core.BlockPos pos) {
        if (playerSafeZones.remove(pos)) {
            setDirty();
        }
    }

    public List<net.minecraft.core.BlockPos> getPlayerSafeZones() {
        return Collections.unmodifiableList(playerSafeZones);
    }

    public void addIntegratedPlayer(String playerName, int sectorsExplored, int deepestLayer, String farewellLog) {
        integratedPlayers.removeIf(m -> m.playerName().equalsIgnoreCase(playerName));
        integratedPlayers.add(new IntegratedMemory(playerName, sectorsExplored, deepestLayer, farewellLog));
        setDirty();
    }

    public List<IntegratedMemory> getIntegratedPlayers() {
        return Collections.unmodifiableList(integratedPlayers);
    }

    public boolean isCycleSilenced() {
        return cycleSilenced;
    }

    public void setCycleSilenced(boolean silenced) {
        this.cycleSilenced = silenced;
        setDirty();
    }
}
