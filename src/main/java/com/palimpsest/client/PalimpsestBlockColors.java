package com.palimpsest.client;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.Architectural3DBlocks;
import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.block.ModBlocks;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * v1.1.2 Dynamic Biome-Block Atmospheric Tinting (BlockColor & ItemColor)!
 * Shared brutalist structural concrete, steel, stairs, slabs & walls subtly absorb each biome's
 * atmospheric temperature, dust, oxidation patina, or Silicon corruption (8-16% cohesive tint),
 * unifying every structure organically into its surrounding Megastructure sector!
 * Inventory icons remain neutral crisp white (0xFFFFFF).
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PalimpsestBlockColors {

    private PalimpsestBlockColors() {}

    private static Block[] tintedArchitecturalBlocks() {
        return new Block[]{
                ModBlocks.INDUSTRIAL_CONCRETE.get(),
                ModBlocks.AGED_CONCRETE.get(),
                ModBlocks.DARK_STRUCTURAL_STEEL.get(),
                ModBlocks.CORRODED_METAL.get(),
                ModBlocks.RUSTED_GRATE.get(),
                ExpansionBlocks.REINFORCED_CONCRETE_SLAB_BLOCK.get(),
                ExpansionBlocks.RIBBED_CONCRETE.get(),
                ExpansionBlocks.STAINED_CONCRETE.get(),
                ExpansionBlocks.FRACTURED_CONCRETE.get(),
                ExpansionBlocks.BOLTED_STEEL_PLATE.get(),
                ExpansionBlocks.RIVETED_HULL.get(),
                ExpansionBlocks.GALVANIZED_DECK.get(),
                ExpansionBlocks.CATWALK_MESH.get(),
                ExpansionBlocks.MEGADECK_PANEL.get(),
                ExpansionBlocks.MONOLITH_CORE_STONE.get(),
                Architectural3DBlocks.BRUTALIST_CONCRETE_STAIRS.get(),
                Architectural3DBlocks.BRUTALIST_CONCRETE_SLAB.get(),
                Architectural3DBlocks.BRUTALIST_CONCRETE_WALL.get(),
                Architectural3DBlocks.DARK_STEEL_STAIRS.get(),
                Architectural3DBlocks.DARK_STEEL_SLAB.get(),
                Architectural3DBlocks.DARK_STEEL_WALL.get(),
                Architectural3DBlocks.MONOLITH_SLATE_STAIRS.get(),
                Architectural3DBlocks.MONOLITH_SLATE_SLAB.get()
        };
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex != 0 || pos == null) return 0xFFFFFF;
            PalimpsestNoise.SectorType sec = PalimpsestNoise.classifySector(pos.getX(), pos.getY(), pos.getZ());
            int baseRgb = switch (sec) {
                case BRUTALIST_INDUSTRIAL, SERVICE_SHAFTS -> 0xE6EBEF;
                case CLASSICAL_RUINS, IVORY_CITADEL -> 0xF5EFE2;
                case GOTHIC_VICTORIAN -> 0xDFD4C6;
                case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> 0xD6E9EC;
                case CORRUPTED_INFECTION -> 0xECD4E1;
                case HOLOGRAPHIC_SECTOR, CYBER_MEGACITY -> 0xDCF0FA;
                case MEGADECK_EXPANSE -> 0xEAE9E4;
                case TECTONIC_FISSURE -> 0xE5DDD5;
                case VERTICAL_ELEVATORS, LABYRINTH_STAIRS -> 0xE2E0EC;
                case MONOLITH_FIELD -> 0xDCDFE4;
                case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> 0xCED4E0;
            };
            // Subtle macro-weathering variation across 8x8 panels to break flat monotony even further
            int cellHash = ((pos.getX() >> 3) * 31 ^ (pos.getY() >> 3) * 17 ^ (pos.getZ() >> 3) * 13) & 7;
            int delta = (cellHash - 3) * 2; // -6..+8 brightness variance
            int r = Math.max(0, Math.min(255, ((baseRgb >> 16) & 0xFF) + delta));
            int g = Math.max(0, Math.min(255, ((baseRgb >> 8) & 0xFF) + delta));
            int b = Math.max(0, Math.min(255, (baseRgb & 0xFF) + delta));
            return (r << 16) | (g << 8) | b;
        }, tintedArchitecturalBlocks());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> 0xFFFFFF, tintedArchitecturalBlocks());
    }
}
