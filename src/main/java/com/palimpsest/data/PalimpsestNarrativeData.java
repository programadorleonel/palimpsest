package com.palimpsest.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * v1.1.1 Persistent Per-Player BLAME! Narrative Campaign, Permanent Codex & Safeguard Alert Attachment!
 * Stored natively via NeoForge AttachmentType with copyOnDeath() and synchronized to clients.
 *
 * Acts:
 *   1 = Ato I  — O Despertar nos Niveis Inferiores
 *   2 = Ato II — A Cicatriz da Salvaguarda
 *   3 = Ato III — O Dominio do Silicio
 *   4 = Ato IV — A Ascensao a Cupula da Netsphere
 *   5 = Portador Reconhecido (Endgame desbloqueado)
 */
public record PalimpsestNarrativeData(
        int currentAct,
        int storyStepsMask,
        int unlockedLogsMask,
        int safeguardAlert,
        int signaturesDelivered,
        int siliconDecrypted,
        boolean recognizedBearer
) {
    // Story Step Bits (storyStepsMask)
    public static final int STEP_FOUND_ENCLAVE       = 1 << 0; // Act I: Reached Safe Zone / Survivor / Terminal
    public static final int STEP_FOUND_DECODER       = 1 << 1; // Act I: Recovered Damaged Terminal Decoder
    public static final int STEP_ACTIVATED_ALTAR     = 1 << 2; // Act I -> II: Activated Hologram Archivist Altar
    public static final int STEP_SIGNATURES_COMPLETE = 1 << 3; // Act II: Delivered 3 Netsphere Signature Fragments
    public static final int STEP_DEFEATED_CLASS_A    = 1 << 4; // Act II -> III: Defeated Safeguard Class-A Boss
    public static final int STEP_SILICON_DECRYPTED   = 1 << 5; // Act III: Decrypted 3 Administration/Silicon Logs
    public static final int STEP_DEFEATED_SILICON    = 1 << 6; // Act III -> IV: Defeated Silicon Lord Boss
    public static final int STEP_REACHED_SUMMIT      = 1 << 7; // Act IV: Reached unstable Upper/Abyssal Dome Layer
    public static final int STEP_DEFEATED_LEVEL_9    = 1 << 8; // Act IV -> V: Stabilized Netsphere & Recognized Bearer!

    public static final PalimpsestNarrativeData DEFAULT = new PalimpsestNarrativeData(
            1, 0, 1, 0, 0, 0, false
    );

    public static final Codec<PalimpsestNarrativeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("current_act").forGetter(PalimpsestNarrativeData::currentAct),
            Codec.INT.fieldOf("story_steps_mask").forGetter(PalimpsestNarrativeData::storyStepsMask),
            Codec.INT.fieldOf("unlocked_logs_mask").forGetter(PalimpsestNarrativeData::unlockedLogsMask),
            Codec.INT.fieldOf("safeguard_alert").forGetter(PalimpsestNarrativeData::safeguardAlert),
            Codec.INT.fieldOf("signatures_delivered").forGetter(PalimpsestNarrativeData::signaturesDelivered),
            Codec.INT.fieldOf("silicon_decrypted").forGetter(PalimpsestNarrativeData::siliconDecrypted),
            Codec.BOOL.fieldOf("recognized_bearer").forGetter(PalimpsestNarrativeData::recognizedBearer)
    ).apply(instance, PalimpsestNarrativeData::new));

    public boolean hasStep(int stepBit) {
        return (storyStepsMask & stepBit) != 0;
    }

    public boolean isLogUnlocked(int logId) {
        return logId >= 0 && logId < 31 && (unlockedLogsMask & (1 << logId)) != 0;
    }

    public int unlockedLogCount(int totalLogs) {
        int mask = (totalLogs >= 31) ? unlockedLogsMask : (unlockedLogsMask & ((1 << totalLogs) - 1));
        return Integer.bitCount(mask);
    }

    public int alertTier() {
        if (safeguardAlert >= 90) return 4;
        if (safeguardAlert >= 70) return 3;
        if (safeguardAlert >= 45) return 2;
        if (safeguardAlert >= 20) return 1;
        return 0;
    }

    public PalimpsestNarrativeData withStep(int stepBit) {
        return new PalimpsestNarrativeData(currentAct, storyStepsMask | stepBit, unlockedLogsMask,
                safeguardAlert, signaturesDelivered, siliconDecrypted, recognizedBearer);
    }

    public PalimpsestNarrativeData withAct(int nextAct) {
        return new PalimpsestNarrativeData(Math.max(currentAct, Math.min(5, nextAct)), storyStepsMask, unlockedLogsMask,
                safeguardAlert, signaturesDelivered, siliconDecrypted, recognizedBearer || nextAct >= 5);
    }

    public PalimpsestNarrativeData withUnlockedLog(int logId) {
        if (logId < 0 || logId >= 31) return this;
        return new PalimpsestNarrativeData(currentAct, storyStepsMask, unlockedLogsMask | (1 << logId),
                safeguardAlert, signaturesDelivered, siliconDecrypted, recognizedBearer);
    }

    public PalimpsestNarrativeData withSafeguardAlert(int alert) {
        int clamped = Math.max(0, Math.min(100, alert));
        return new PalimpsestNarrativeData(currentAct, storyStepsMask, unlockedLogsMask,
                clamped, signaturesDelivered, siliconDecrypted, recognizedBearer);
    }

    public PalimpsestNarrativeData withSignaturesDelivered(int count) {
        int c = Math.max(0, Math.min(3, count));
        int mask = (c >= 3) ? (storyStepsMask | STEP_SIGNATURES_COMPLETE) : storyStepsMask;
        return new PalimpsestNarrativeData(currentAct, mask, unlockedLogsMask,
                safeguardAlert, c, siliconDecrypted, recognizedBearer);
    }

    public PalimpsestNarrativeData withSiliconDecrypted(int count) {
        int c = Math.max(0, Math.min(3, count));
        int mask = (c >= 3) ? (storyStepsMask | STEP_SILICON_DECRYPTED) : storyStepsMask;
        return new PalimpsestNarrativeData(currentAct, mask, unlockedLogsMask,
                safeguardAlert, signaturesDelivered, c, recognizedBearer);
    }

    public PalimpsestNarrativeData withRecognizedBearer() {
        return new PalimpsestNarrativeData(5, storyStepsMask | STEP_DEFEATED_LEVEL_9, unlockedLogsMask,
                0, signaturesDelivered, siliconDecrypted, true);
    }
}
