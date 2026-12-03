package com.palimpsest.data;

import com.palimpsest.PalimpsestMod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PalimpsestMod.MOD_ID);

    public static final Supplier<AttachmentType<PalimpsestProgressData>> PROGRESS =
            ATTACHMENT_TYPES.register("progress", () ->
                    AttachmentType.builder(() -> PalimpsestProgressData.DEFAULT)
                            .serialize(PalimpsestProgressData.CODEC)
                            .copyOnDeath()
                            .build());

    public static final Supplier<AttachmentType<PalimpsestQuestData>> QUESTS =
            ATTACHMENT_TYPES.register("quests", () ->
                    AttachmentType.builder(() -> PalimpsestQuestData.DEFAULT)
                            .serialize(PalimpsestQuestData.CODEC)
                            .copyOnDeath()
                            .build());

    public static final Supplier<AttachmentType<PalimpsestNarrativeData>> NARRATIVE =
            ATTACHMENT_TYPES.register("narrative", () ->
                    AttachmentType.builder(() -> PalimpsestNarrativeData.DEFAULT)
                            .serialize(PalimpsestNarrativeData.CODEC)
                            .copyOnDeath()
                            .build());

    private ModAttachments() {}
}
