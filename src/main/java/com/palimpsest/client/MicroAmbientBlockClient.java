package com.palimpsest.client;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.Architectural3DBlocks;
import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.block.ModBlocks;
import com.palimpsest.worldgen.PalimpsestBiomes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * v1.1.2 Lightweight Micro-Ambient Block Particle System!
 * Samples 8 random nearby blocks per tick on the client (zero GC allocations via MutableBlockPos,
 * zero server TPS impact) to breathe subtle cyber-brutalist life into industrial environments:
 *  - Metallic dust motes near vents, turbines & brutalist decks
 *  - Occasional electrical sparks on active servers, cables, capacitors & coils
 *  - Steam wisps escaping boilers, pressurized ducts & pipe elbows
 *  - Humid condensation droplets around sewage grates & corroded aqueduct structures
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class MicroAmbientBlockClient {

    private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();

    private MicroAmbientBlockClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || mc.level == null || mc.player == null) return;
        Level level = mc.level;
        if (!PalimpsestBiomes.isInPalimpsest(level)) return;
        // v1.2.1: Run every 3 ticks with 4 probes (6x lower client CPU & particle overhead!)
        if ((level.getGameTime() % 3L) != 0L) return;

        RandomSource rand = level.random;
        int px = mc.player.getBlockX();
        int py = mc.player.getBlockY();
        int pz = mc.player.getBlockZ();

        for (int i = 0; i < 4; i++) {
            int bx = px + rand.nextInt(25) - 12;
            int by = py + rand.nextInt(15) - 7;
            int bz = pz + rand.nextInt(25) - 12;
            CURSOR.set(bx, by, bz);
            Block blk = level.getBlockState(CURSOR).getBlock();

            // 1. Electrical sparks from active data cables, servers, capacitors & high-voltage tiles
            if (blk == ModBlocks.DATA_CABLE.get()
                    || blk == ExpansionBlocks.SERVER_RACK_ACTIVE.get()
                    || blk == ExpansionBlocks.CAPACITOR_BANK.get()
                    || blk == ExpansionBlocks.TRANSFORMER_COIL.get()
                    || blk == ExpansionBlocks.FIBER_OPTIC_CONDUIT.get()
                    || blk == ExpansionBlocks.MEGADECK_CAPACITOR_TILE.get()) {
                if (rand.nextInt(6) == 0) {
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                            bx + 0.5 + (rand.nextDouble() - 0.5) * 0.7,
                            by + 0.5 + (rand.nextDouble() - 0.5) * 0.7,
                            bz + 0.5 + (rand.nextDouble() - 0.5) * 0.7,
                            (rand.nextDouble() - 0.5) * 0.04, 0.02, (rand.nextDouble() - 0.5) * 0.04);
                }
                continue;
            }

            // 2. Steam wisps escaping pipes, boilers, ducts & hydraulic casings
            if (blk == ExpansionBlocks.COPPER_BOILER_PLATE.get()
                    || blk == ExpansionBlocks.COPPER_PIPE_BUNDLE.get()
                    || blk == ExpansionBlocks.BRASS_PIPE_CASING.get()
                    || blk == ExpansionBlocks.HYDRAULIC_PISTON_CASING.get()
                    || blk == ExpansionBlocks.INSULATED_DUCT.get()
                    || blk == Architectural3DBlocks.MODULAR_PIPE_ELBOW.get()) {
                if (rand.nextInt(7) == 0) {
                    level.addParticle(ParticleTypes.CLOUD,
                            bx + 0.5 + (rand.nextDouble() - 0.5) * 0.5,
                            by + 0.9,
                            bz + 0.5 + (rand.nextDouble() - 0.5) * 0.5,
                            (rand.nextDouble() - 0.5) * 0.015, 0.035, (rand.nextDouble() - 0.5) * 0.015);
                }
                continue;
            }

            // 3. Suspended metallic dust around heavy vents, turbines & grates
            if (blk == ExpansionBlocks.HEAVY_VENT_GRILLE.get()
                    || blk == ExpansionBlocks.INTAKE_TURBINE_BLOCK.get()
                    || blk == ExpansionBlocks.COOLING_FIN_BLOCK.get()
                    || blk == Architectural3DBlocks.BRUTALIST_GRATE_PANEL.get()) {
                if (rand.nextInt(4) == 0) {
                    level.addParticle(ParticleTypes.WHITE_ASH,
                            bx + rand.nextDouble(), by + 0.5 + rand.nextDouble() * 0.5, bz + rand.nextDouble(),
                            (rand.nextDouble() - 0.5) * 0.02, 0.015, (rand.nextDouble() - 0.5) * 0.02);
                }
                continue;
            }

            // 4. Humid condensation droplets around sewage grates & corroded aqueduct structures
            if (blk == ExpansionBlocks.SEWAGE_GRATE.get()
                    || blk == ModBlocks.CORRODED_METAL.get()
                    || blk == ModBlocks.CONDENSED_WATER.get()) {
                if (rand.nextInt(8) == 0) {
                    level.addParticle(ParticleTypes.FALLING_DRIPSTONE_WATER,
                            bx + 0.2 + rand.nextDouble() * 0.6, by - 0.05, bz + 0.2 + rand.nextDouble() * 0.6,
                            0.0, -0.02, 0.0);
                }
            }
        }
    }
}
