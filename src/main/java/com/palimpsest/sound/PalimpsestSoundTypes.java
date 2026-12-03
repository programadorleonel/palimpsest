package com.palimpsest.sound;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.util.DeferredSoundType;

/**
 * v1.1.3 Physically-Modeled Acoustic SoundTypes (Optimized for Sound Physics Remastered)!
 * Differentiates reverberant hollow steel corridors, dense massive concrete, armored glass,
 * biomechanical Silicon Life flesh/chitin, and tensioned data cables so Sound Physics Remastered
 * automatically computes accurate room reflections, corridor echoes, and thick-wall occlusion!
 */
public final class PalimpsestSoundTypes {

    /** Dense monolithic brutalist concrete — high acoustic damping, dry low-end footsteps. */
    public static final SoundType SOLID_CONCRETE = new DeferredSoundType(
            0.90F, 0.88F,
            () -> SoundEvents.DEEPSLATE_BREAK,
            ModSounds.PLAYER_DRY_STEP,
            () -> SoundEvents.DEEPSLATE_PLACE,
            () -> SoundEvents.DEEPSLATE_HIT,
            ModSounds.PLAYER_DRY_STEP
    );

    /** Resonant hollow industrial metal & catwalks — crisp metallic ring for long corridor echoes! */
    public static final SoundType HOLLOW_METAL = new DeferredSoundType(
            0.95F, 1.05F,
            () -> SoundEvents.COPPER_GRATE_BREAK,
            () -> SoundEvents.COPPER_GRATE_STEP,
            () -> SoundEvents.NETHERITE_BLOCK_PLACE,
            () -> SoundEvents.COPPER_GRATE_HIT,
            () -> SoundEvents.COPPER_GRATE_FALL
    );

    /** Armored reinforced glass & holographic barrier fields — high-Q resonant crystalline ping. */
    public static final SoundType ARMORED_GLASS = new DeferredSoundType(
            0.85F, 1.15F,
            () -> SoundEvents.GLASS_BREAK,
            () -> SoundEvents.AMETHYST_BLOCK_STEP,
            () -> SoundEvents.GLASS_PLACE,
            () -> SoundEvents.AMETHYST_BLOCK_HIT,
            () -> SoundEvents.GLASS_FALL
    );

    /** Biomechanical Silicon Life biomass & infected structures — wet muffled organic-synthetic absorption. */
    public static final SoundType SILICON_BIOMECH = new DeferredSoundType(
            0.88F, 0.78F,
            () -> SoundEvents.SCULK_BLOCK_BREAK,
            () -> SoundEvents.SCULK_BLOCK_STEP,
            () -> SoundEvents.SCULK_BLOCK_PLACE,
            () -> SoundEvents.SCULK_BLOCK_HIT,
            () -> SoundEvents.SCULK_BLOCK_FALL
    );

    /** Tensioned high-voltage cables, chain conduits & fiber-optic lines — metallic twang! */
    public static final SoundType TENSIONED_CABLE = new DeferredSoundType(
            0.80F, 1.28F,
            () -> SoundEvents.CHAIN_BREAK,
            () -> SoundEvents.CHAIN_STEP,
            () -> SoundEvents.CHAIN_PLACE,
            () -> SoundEvents.CHAIN_HIT,
            () -> SoundEvents.CHAIN_FALL
    );

    private PalimpsestSoundTypes() {}
}
