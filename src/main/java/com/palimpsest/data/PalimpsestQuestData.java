package com.palimpsest.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Persistent per-player PALIMPSEST Mission Campaign tracker.
 */
public record PalimpsestQuestData(
        int completedMask,
        int activeQuestId
) {
    public static final PalimpsestQuestData DEFAULT = new PalimpsestQuestData(0, 0);

    public static final Codec<PalimpsestQuestData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("completed_mask").forGetter(PalimpsestQuestData::completedMask),
            Codec.INT.fieldOf("active_quest").forGetter(PalimpsestQuestData::activeQuestId)
    ).apply(instance, PalimpsestQuestData::new));

    public boolean isCompleted(int questId) {
        return (completedMask & (1 << questId)) != 0;
    }

    public int completedCount() {
        return Integer.bitCount(completedMask);
    }

    public PalimpsestQuestData withCompleted(int questId, int totalQuests) {
        int nextMask = completedMask | (1 << questId);
        int nextActive = activeQuestId;
        if (nextActive == questId) {
            // Auto-advance to the next uncompleted mission in order!
            for (int i = 0; i < totalQuests; i++) {
                if ((nextMask & (1 << i)) == 0) {
                    nextActive = i;
                    break;
                }
            }
        }
        return new PalimpsestQuestData(nextMask, nextActive);
    }

    public PalimpsestQuestData withActiveQuest(int questId) {
        return new PalimpsestQuestData(completedMask, questId);
    }
}
