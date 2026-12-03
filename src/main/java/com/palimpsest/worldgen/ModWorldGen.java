package com.palimpsest.worldgen;

import com.mojang.serialization.MapCodec;
import com.palimpsest.PalimpsestMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModWorldGen {

    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, PalimpsestMod.MOD_ID);

    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, PalimpsestMod.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends ChunkGenerator>, MapCodec<PalimpsestChunkGenerator>> MEGASTRUCTURE =
            CHUNK_GENERATORS.register("megastructure", () -> PalimpsestChunkGenerator.CODEC);

    public static final DeferredHolder<MapCodec<? extends BiomeSource>, MapCodec<PalimpsestBiomeSource>> SECTOR_BIOMES =
            BIOME_SOURCES.register("sector_biomes", () -> PalimpsestBiomeSource.CODEC);

    private ModWorldGen() {}
}
