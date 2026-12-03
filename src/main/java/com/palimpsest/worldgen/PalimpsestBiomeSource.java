package com.palimpsest.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Unlimited-Arity BiomeSource for PALIMPSEST (supports all 18+ BLAME! Biomes via Codec.unboundedMap,
 * eliminating DFU's 16-field RecordCodecBuilder ceiling!).
 */
public class PalimpsestBiomeSource extends BiomeSource {

    public static final MapCodec<PalimpsestBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Biome.CODEC).fieldOf("biomes").forGetter(s -> s.rawBiomes)
    ).apply(instance, PalimpsestBiomeSource::new));

    private final Map<String, Holder<Biome>> rawBiomes;
    private final EnumMap<PalimpsestNoise.SectorType, Holder<Biome>> bySector = new EnumMap<>(PalimpsestNoise.SectorType.class);
    private final Holder<Biome> fallback;

    public PalimpsestBiomeSource(Map<String, Holder<Biome>> rawBiomes) {
        this.rawBiomes = Map.copyOf(rawBiomes);
        Holder<Biome> def = rawBiomes.get("brutalist_industrial");
        if (def == null && !rawBiomes.isEmpty()) {
            def = rawBiomes.values().iterator().next();
        }
        this.fallback = def;
        for (PalimpsestNoise.SectorType st : PalimpsestNoise.SectorType.values()) {
            Holder<Biome> h = rawBiomes.get(st.key);
            if (h != null) {
                bySector.put(st, h);
            } else if (def != null) {
                bySector.put(st, def);
            }
        }
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() { return CODEC; }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return rawBiomes.values().stream().distinct();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        PalimpsestNoise.SectorType st = PalimpsestNoise.classifySector(quartX << 2, quartY << 2, quartZ << 2);
        return bySector.getOrDefault(st, fallback);
    }
}
