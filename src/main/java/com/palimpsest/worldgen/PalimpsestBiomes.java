package com.palimpsest.worldgen;

import com.palimpsest.PalimpsestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;

public final class PalimpsestBiomes {

    public static final ResourceKey<DimensionType> MEGASTRUCTURE_DIM_TYPE = ResourceKey.create(
            Registries.DIMENSION_TYPE,
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "megastructure")
    );

    public static final ResourceLocation MEGASTRUCTURE_EFFECTS =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "megastructure");

    public static final ResourceKey<Biome> BRUTALIST_INDUSTRIAL = key("brutalist_industrial");
    public static final ResourceKey<Biome> CLASSICAL_RUINS = key("classical_ruins");
    public static final ResourceKey<Biome> GOTHIC_VICTORIAN = key("gothic_victorian");
    public static final ResourceKey<Biome> AQUATIC_AQUEDUCTS = key("aquatic_aqueducts");
    public static final ResourceKey<Biome> VERTICAL_ELEVATORS = key("vertical_elevators");
    public static final ResourceKey<Biome> LABYRINTH_STAIRS = key("labyrinth_stairs");
    public static final ResourceKey<Biome> ABYSSAL_VOID = key("abyssal_void");
    public static final ResourceKey<Biome> MEGADECK_EXPANSE = key("megadeck_expanse");
    public static final ResourceKey<Biome> MONOLITH_FIELD = key("monolith_field");
    public static final ResourceKey<Biome> CONDUIT_JUNGLE = key("conduit_jungle");
    public static final ResourceKey<Biome> TECTONIC_FISSURE = key("tectonic_fissure");
    public static final ResourceKey<Biome> SERVICE_SHAFTS = key("service_shafts");
    public static final ResourceKey<Biome> HOLOGRAPHIC_SECTOR = key("holographic_sector");
    public static final ResourceKey<Biome> CORRUPTED_INFECTION = key("corrupted_infection");
    public static final ResourceKey<Biome> CYBER_MEGACITY = key("cyber_megacity");
    public static final ResourceKey<Biome> IVORY_CITADEL = key("ivory_citadel");
    public static final ResourceKey<Biome> BLACK_HORIZON = key("black_horizon");
    public static final ResourceKey<Biome> OBSIDIAN_EXPANSE = key("obsidian_expanse");

    private PalimpsestBiomes() {}

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, name));
    }

    public static boolean isInPalimpsest(Level level) {
        return level.dimensionTypeRegistration().is(MEGASTRUCTURE_DIM_TYPE)
                || level.dimensionType().effectsLocation().equals(MEGASTRUCTURE_EFFECTS);
    }

    public static PalimpsestNoise.SectorType getSectorAt(Level level, BlockPos pos) {
        if (level != null && isInPalimpsest(level)) {
            return PalimpsestNoise.classifySectorFast(pos.getX(), pos.getZ());
        }
        Holder<Biome> biome = level.getBiome(pos);
        if (biome.is(CLASSICAL_RUINS)) return PalimpsestNoise.SectorType.CLASSICAL_RUINS;
        if (biome.is(GOTHIC_VICTORIAN)) return PalimpsestNoise.SectorType.GOTHIC_VICTORIAN;
        if (biome.is(AQUATIC_AQUEDUCTS)) return PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS;
        if (biome.is(VERTICAL_ELEVATORS)) return PalimpsestNoise.SectorType.VERTICAL_ELEVATORS;
        if (biome.is(LABYRINTH_STAIRS)) return PalimpsestNoise.SectorType.LABYRINTH_STAIRS;
        if (biome.is(ABYSSAL_VOID)) return PalimpsestNoise.SectorType.ABYSSAL_VOID;
        if (biome.is(MEGADECK_EXPANSE)) return PalimpsestNoise.SectorType.MEGADECK_EXPANSE;
        if (biome.is(MONOLITH_FIELD)) return PalimpsestNoise.SectorType.MONOLITH_FIELD;
        if (biome.is(CONDUIT_JUNGLE)) return PalimpsestNoise.SectorType.CONDUIT_JUNGLE;
        if (biome.is(TECTONIC_FISSURE)) return PalimpsestNoise.SectorType.TECTONIC_FISSURE;
        if (biome.is(SERVICE_SHAFTS)) return PalimpsestNoise.SectorType.SERVICE_SHAFTS;
        if (biome.is(HOLOGRAPHIC_SECTOR)) return PalimpsestNoise.SectorType.HOLOGRAPHIC_SECTOR;
        if (biome.is(CORRUPTED_INFECTION)) return PalimpsestNoise.SectorType.CORRUPTED_INFECTION;
        if (biome.is(CYBER_MEGACITY)) return PalimpsestNoise.SectorType.CYBER_MEGACITY;
        if (biome.is(IVORY_CITADEL)) return PalimpsestNoise.SectorType.IVORY_CITADEL;
        if (biome.is(BLACK_HORIZON)) return PalimpsestNoise.SectorType.BLACK_HORIZON;
        if (biome.is(OBSIDIAN_EXPANSE)) return PalimpsestNoise.SectorType.OBSIDIAN_EXPANSE;
        return PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL;
    }
}
