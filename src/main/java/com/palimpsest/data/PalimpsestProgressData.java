package com.palimpsest.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Persistent per-player PALIMPSEST progression state:
 * tracks anomaly threat level, infinite vertical stratum depth, intro playback,
 * sector bosses defeated (to unlock Abyssal Void & O PALIMPSEST), teleport jamming,
 * visited sectors bitmask, and Ending A / B choice.
 */
public record PalimpsestProgressData(
        boolean hasGeneAuthorization,
        int memorySyncPercent,
        int networkThreatLevel,
        int spawnCooldownTicks,
        boolean introPlayed,
        int verticalLayerDepth,
        boolean classicalBossDefeated,
        boolean victorianBossDefeated,
        boolean aquaticBossDefeated,
        boolean palimpsestDefeated,
        int endingChoice, // 0 = none, 1 = DESTROY (Ending A), 2 = INTEGRATE (Ending B)
        int teleportJamTicks,
        int visitedSectorsMask
) {
    public static final PalimpsestProgressData DEFAULT = new PalimpsestProgressData(
            false, 0, 1, 1600, false, 0,
            false, false, false, false, 0, 0, 0
    );

    public static final Codec<PalimpsestProgressData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("has_gene_auth").forGetter(PalimpsestProgressData::hasGeneAuthorization),
            Codec.INT.fieldOf("memory_sync").forGetter(PalimpsestProgressData::memorySyncPercent),
            Codec.INT.fieldOf("threat_level").forGetter(PalimpsestProgressData::networkThreatLevel),
            Codec.INT.fieldOf("spawn_cooldown").forGetter(PalimpsestProgressData::spawnCooldownTicks),
            Codec.BOOL.fieldOf("intro_played").forGetter(PalimpsestProgressData::introPlayed),
            Codec.INT.fieldOf("vertical_depth").forGetter(PalimpsestProgressData::verticalLayerDepth),
            Codec.BOOL.fieldOf("classical_boss").forGetter(PalimpsestProgressData::classicalBossDefeated),
            Codec.BOOL.fieldOf("victorian_boss").forGetter(PalimpsestProgressData::victorianBossDefeated),
            Codec.BOOL.fieldOf("aquatic_boss").forGetter(PalimpsestProgressData::aquaticBossDefeated),
            Codec.BOOL.fieldOf("palimpsest_boss").forGetter(PalimpsestProgressData::palimpsestDefeated),
            Codec.INT.fieldOf("ending_choice").forGetter(PalimpsestProgressData::endingChoice),
            Codec.INT.fieldOf("teleport_jam").forGetter(PalimpsestProgressData::teleportJamTicks),
            Codec.INT.fieldOf("visited_mask").forGetter(PalimpsestProgressData::visitedSectorsMask)
    ).apply(instance, PalimpsestProgressData::new));

    public boolean isAbyssalUnlocked() {
        return classicalBossDefeated && victorianBossDefeated && aquaticBossDefeated;
    }

    public int defeatedMainBossCount() {
        return (classicalBossDefeated ? 1 : 0) + (victorianBossDefeated ? 1 : 0) + (aquaticBossDefeated ? 1 : 0);
    }

    public PalimpsestProgressData withIntroPlayed() {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                spawnCooldownTicks, true, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, teleportJamTicks, visitedSectorsMask);
    }

    public PalimpsestProgressData withVerticalDepth(int newDepth) {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                spawnCooldownTicks, introPlayed, newDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, teleportJamTicks, visitedSectorsMask);
    }

    public PalimpsestProgressData withCooldownAndJam(int newCooldown, int newJam) {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                newCooldown, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, Math.max(0, newJam), visitedSectorsMask);
    }

    public PalimpsestProgressData withThreatAndCooldown(int newThreat, int newCooldown) {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, Math.min(9, Math.max(0, newThreat)),
                newCooldown, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, teleportJamTicks, visitedSectorsMask);
    }

    public PalimpsestProgressData withVisitedSector(int sectorBit) {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                spawnCooldownTicks, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, teleportJamTicks, visitedSectorsMask | (1 << sectorBit));
    }

    public PalimpsestProgressData withGeneProgress(boolean auth, int progress) {
        return new PalimpsestProgressData(auth, Math.min(100, progress), auth ? 0 : networkThreatLevel,
                spawnCooldownTicks, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, teleportJamTicks, visitedSectorsMask);
    }

    public PalimpsestProgressData withBossDefeated(String bossKey) {
        boolean cl = classicalBossDefeated || "classical".equals(bossKey);
        boolean vi = victorianBossDefeated || "victorian".equals(bossKey);
        boolean aq = aquaticBossDefeated || "aquatic".equals(bossKey);
        boolean pa = palimpsestDefeated || "palimpsest".equals(bossKey);
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                spawnCooldownTicks, introPlayed, verticalLayerDepth, cl, vi, aq, pa,
                endingChoice, teleportJamTicks, visitedSectorsMask);
    }

    public PalimpsestProgressData withEnding(int choice) {
        return new PalimpsestProgressData(choice == 2 || hasGeneAuthorization, 100, 0,
                spawnCooldownTicks, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, true, choice, 0, visitedSectorsMask);
    }

    public PalimpsestProgressData withTeleportJam(int ticks) {
        return new PalimpsestProgressData(hasGeneAuthorization, memorySyncPercent, networkThreatLevel,
                spawnCooldownTicks, introPlayed, verticalLayerDepth, classicalBossDefeated, victorianBossDefeated,
                aquaticBossDefeated, palimpsestDefeated, endingChoice, Math.max(teleportJamTicks, ticks), visitedSectorsMask);
    }
}
