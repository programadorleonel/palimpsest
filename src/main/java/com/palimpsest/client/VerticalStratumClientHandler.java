package com.palimpsest.client;

import com.palimpsest.network.BandClearPayload;
import com.palimpsest.network.EpochSyncPayload;
import com.palimpsest.network.StratumBandSyncPayload;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;

import java.util.ArrayList;

/**
 * Sodium 0.8+ / Iris / Vanilla native client vertical band & infinite Super-Epoch receiver!
 *  - handleBandSync: writes ONLY the 7–8 newly generated sections directly into the chunk.
 *  - handleBandClear: unloads distant (>512m) vertical bands back to air so Sodium immediately frees GPU VBOs!
 *  - handleEpochSync: preserves the exact 14 overlapping sections (224m around the player) on ±3,840m continuation!
 */
public final class VerticalStratumClientHandler {

    private static final int OVERLAP_SECTIONS = 14;
    private static final int EPOCH_SHIFT_SECTIONS = 240;

    private VerticalStratumClientHandler() {}

    public static void handleBandSync(StratumBandSyncPayload p) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        LevelChunk chunk = level.getChunkSource().getChunkNow(p.chunkX(), p.chunkZ());
        if (chunk == null) return;

        LevelChunkSection[] secs = chunk.getSections();
        int startIdx = p.startSectionIdx();
        int count = p.sectionCount();
        if (startIdx < 0 || count <= 0 || startIdx + count > secs.length) return;

        ByteBuf raw = Unpooled.wrappedBuffer(p.sectionBytes());
        try {
            FriendlyByteBuf fbuf = new FriendlyByteBuf(raw);
            int minSecY = chunk.getMinSection();
            var lightEngine = level.getChunkSource().getLightEngine();

            for (int i = 0; i < count; i++) {
                LevelChunkSection sec = secs[startIdx + i];
                boolean wasAir = sec.hasOnlyAir();
                sec.read(fbuf);
                sec.recalcBlockCounts();
                boolean nowAir = sec.hasOnlyAir();
                if (wasAir && nowAir) continue; // v1.2.1: skip zero-work empty air sections!

                int secY = minSecY + startIdx + i;
                lightEngine.updateSectionStatus(SectionPos.of(p.chunkX(), secY, p.chunkZ()), nowAir);
                // Only rebuild neighbor sections on top/bottom band boundaries -> cuts Sodium meshing work ~70%!
                if (i == 0 || i == count - 1) {
                    mc.levelRenderer.setSectionDirtyWithNeighbors(p.chunkX(), secY, p.chunkZ());
                } else {
                    mc.levelRenderer.setSectionDirty(p.chunkX(), secY, p.chunkZ());
                }
            }
        } finally {
            raw.release();
        }
    }

    public static void handleBandClear(BandClearPayload p) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        LevelChunk chunk = level.getChunkSource().getChunkNow(p.chunkX(), p.chunkZ());
        if (chunk == null) return;

        LevelChunkSection[] secs = chunk.getSections();
        int startIdx = p.startSectionIdx();
        int count = p.sectionCount();
        if (startIdx < 0 || count <= 0 || startIdx + count > secs.length) return;

        PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();
        int minSecY = chunk.getMinSection();
        var lightEngine = level.getChunkSource().getLightEngine();

        for (int i = 0; i < count; i++) {
            if (secs[startIdx + i].hasOnlyAir()) continue;
            secs[startIdx + i] = createEmptySection(templateBiomes);
            int secY = minSecY + startIdx + i;
            lightEngine.updateSectionStatus(SectionPos.of(p.chunkX(), secY, p.chunkZ()), true);
            mc.levelRenderer.setSectionDirty(p.chunkX(), secY, p.chunkZ());
        }
    }

    public static void handleEpochSync(EpochSyncPayload p) {
        ClientPalimpsestState.activeEpoch = p.activeEpoch();
        int delta = p.deltaEpoch();
        if (delta == 0) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;

        int yShift = (int) (-delta * PalimpsestChunkGenerator.EPOCH_SPAN);

        // Shift non-player client entities smoothly (localPlayer shifts via RelativeMovement.ALL on next packet!)
        for (Entity e : level.entitiesForRendering()) {
            if (e == mc.player) continue;
            e.yo += yShift;
            e.yOld += yShift;
            e.setPosRaw(e.getX(), e.getY() + yShift, e.getZ());
            e.setBoundingBox(e.getBoundingBox().move(0.0, yShift, 0.0));
        }

        int radius = Math.min(40, mc.options.getEffectiveRenderDistance() + 4);
        int centerCx = mc.player.chunkPosition().x;
        int centerCz = mc.player.chunkPosition().z;
        var lightEngine = level.getChunkSource().getLightEngine();

        for (int cx = centerCx - radius; cx <= centerCx + radius; cx++) {
            for (int cz = centerCz - radius; cz <= centerCz + radius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                LevelChunkSection[] secs = chunk.getSections();
                if (secs.length != 254) continue;

                PalettedContainerRO<Holder<Biome>> templateBiomes = secs[0].getBiomes();
                int minSecY = chunk.getMinSection();

                if (delta < 0) {
                    // Falling past -1920 -> old 0..13 become new 240..253!
                    for (int k = 0; k < OVERLAP_SECTIONS; k++) {
                        secs[EPOCH_SHIFT_SECTIONS + k] = secs[k];
                        int secY = minSecY + EPOCH_SHIFT_SECTIONS + k;
                        lightEngine.updateSectionStatus(SectionPos.of(cx, secY, cz), secs[EPOCH_SHIFT_SECTIONS + k].hasOnlyAir());
                        mc.levelRenderer.setSectionDirty(cx, secY, cz);
                    }
                    for (int i = 0; i < EPOCH_SHIFT_SECTIONS; i++) {
                        if (!secs[i].hasOnlyAir()) {
                            secs[i] = createEmptySection(templateBiomes);
                            int secY = minSecY + i;
                            lightEngine.updateSectionStatus(SectionPos.of(cx, secY, cz), true);
                            mc.levelRenderer.setSectionDirty(cx, secY, cz);
                        }
                    }
                } else {
                    // Rising past +1920 -> old 240..253 become new 0..13!
                    for (int k = 0; k < OVERLAP_SECTIONS; k++) {
                        secs[k] = secs[EPOCH_SHIFT_SECTIONS + k];
                        int secY = minSecY + k;
                        lightEngine.updateSectionStatus(SectionPos.of(cx, secY, cz), secs[k].hasOnlyAir());
                        mc.levelRenderer.setSectionDirty(cx, secY, cz);
                    }
                    for (int i = OVERLAP_SECTIONS; i < 254; i++) {
                        if (!secs[i].hasOnlyAir()) {
                            secs[i] = createEmptySection(templateBiomes);
                            int secY = minSecY + i;
                            lightEngine.updateSectionStatus(SectionPos.of(cx, secY, cz), true);
                            mc.levelRenderer.setSectionDirty(cx, secY, cz);
                        }
                    }
                }

                for (BlockPos bp : new ArrayList<>(chunk.getBlockEntities().keySet())) {
                    chunk.removeBlockEntity(bp);
                }
            }
        }
        mc.levelRenderer.needsUpdate();
    }

    private static LevelChunkSection createEmptySection(PalettedContainerRO<Holder<Biome>> templateBiomes) {
        return new LevelChunkSection(
                new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES),
                templateBiomes.recreate()
        );
    }
}
