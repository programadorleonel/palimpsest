package com.palimpsest.data;

import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.core.BlockPos;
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
 * Multiplayer-persistent World SavedData for:
 *  - Ending B [INTEGRAR] wandering player memories
 *  - v1.3.0 Named & Upgradeable Player-Built Safe Zone Bases (with 3D perimeter demarcation & map beacons!)
 */
public class PalimpsestWorldData extends SavedData {

    private static final String DATA_NAME = "palimpsest_integrated_anomalies";

    private static final String[] CALLSIGNS = {
            "Base Alfa", "Posto Beta", "Refúgio Gama", "Cidadela Delta",
            "Estação Ômega", "Baluarte Zero", "Abrigo Killy", "Enclave Norte"
    };

    public record IntegratedMemory(String playerName, int sectorsExplored, int deepestLayer, String farewellLog) {}

    private final List<IntegratedMemory> integratedPlayers = new ArrayList<>();
    private final List<SafeZoneRegistry.PlayerSafeZone> playerSafeZones = new ArrayList<>();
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
            BlockPos bp = new BlockPos(e.getInt("x"), e.getInt("y"), e.getInt("z"));
            String name = e.contains("name") ? e.getString("name") : CALLSIGNS[i % CALLSIGNS.length];
            int radius = e.contains("radius") ? Math.max(10, Math.min(32, e.getInt("radius"))) : SafeZoneRegistry.PORTABLE_SAFE_RADIUS;
            boolean perim = !e.contains("perimeter") || e.getBoolean("perimeter");
            data.playerSafeZones.add(new SafeZoneRegistry.PlayerSafeZone(bp, name, radius, perim));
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
        for (SafeZoneRegistry.PlayerSafeZone z : playerSafeZones) {
            CompoundTag e = new CompoundTag();
            e.putInt("x", z.pos().getX());
            e.putInt("y", z.pos().getY());
            e.putInt("z", z.pos().getZ());
            e.putString("name", z.name());
            e.putInt("radius", z.radius());
            e.putBoolean("perimeter", z.showPerimeter());
            szList.add(e);
        }
        tag.put("player_safe_zones", szList);
        return tag;
    }

    public SafeZoneRegistry.PlayerSafeZone getPlayerSafeZone(BlockPos pos) {
        for (SafeZoneRegistry.PlayerSafeZone z : playerSafeZones) {
            if (z.pos().equals(pos)) return z;
        }
        return null;
    }

    public SafeZoneRegistry.PlayerSafeZone addPlayerSafeZone(BlockPos pos) {
        SafeZoneRegistry.PlayerSafeZone existing = getPlayerSafeZone(pos);
        if (existing != null) return existing;
        String name = CALLSIGNS[playerSafeZones.size() % CALLSIGNS.length];
        SafeZoneRegistry.PlayerSafeZone created = new SafeZoneRegistry.PlayerSafeZone(
                pos.immutable(), name, SafeZoneRegistry.PORTABLE_SAFE_RADIUS, true);
        playerSafeZones.add(created);
        setDirty();
        return created;
    }

    public SafeZoneRegistry.PlayerSafeZone upgradeSafeZoneRadius(BlockPos pos) {
        for (int i = 0; i < playerSafeZones.size(); i++) {
            SafeZoneRegistry.PlayerSafeZone z = playerSafeZones.get(i);
            if (z.pos().equals(pos)) {
                int nextR = (z.radius() < 20) ? 20 : (z.radius() < 28 ? 28 : 28);
                if (nextR == z.radius()) return z;
                SafeZoneRegistry.PlayerSafeZone updated = new SafeZoneRegistry.PlayerSafeZone(z.pos(), z.name(), nextR, z.showPerimeter());
                playerSafeZones.set(i, updated);
                setDirty();
                return updated;
            }
        }
        return addPlayerSafeZone(pos);
    }

    public SafeZoneRegistry.PlayerSafeZone cycleSafeZoneCallsign(BlockPos pos) {
        for (int i = 0; i < playerSafeZones.size(); i++) {
            SafeZoneRegistry.PlayerSafeZone z = playerSafeZones.get(i);
            if (z.pos().equals(pos)) {
                int curIdx = 0;
                for (int c = 0; c < CALLSIGNS.length; c++) {
                    if (CALLSIGNS[c].equals(z.name())) { curIdx = c; break; }
                }
                String nextName = CALLSIGNS[(curIdx + 1) % CALLSIGNS.length];
                SafeZoneRegistry.PlayerSafeZone updated = new SafeZoneRegistry.PlayerSafeZone(z.pos(), nextName, z.radius(), true);
                playerSafeZones.set(i, updated);
                setDirty();
                return updated;
            }
        }
        return addPlayerSafeZone(pos);
    }

    public SafeZoneRegistry.PlayerSafeZone toggleSafeZonePerimeter(BlockPos pos) {
        for (int i = 0; i < playerSafeZones.size(); i++) {
            SafeZoneRegistry.PlayerSafeZone z = playerSafeZones.get(i);
            if (z.pos().equals(pos)) {
                SafeZoneRegistry.PlayerSafeZone updated = new SafeZoneRegistry.PlayerSafeZone(z.pos(), z.name(), z.radius(), !z.showPerimeter());
                playerSafeZones.set(i, updated);
                setDirty();
                return updated;
            }
        }
        return addPlayerSafeZone(pos);
    }

    public void removePlayerSafeZone(BlockPos pos) {
        if (playerSafeZones.removeIf(z -> z.pos().equals(pos))) {
            setDirty();
        }
    }

    public List<SafeZoneRegistry.PlayerSafeZone> getPlayerSafeZones() {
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
