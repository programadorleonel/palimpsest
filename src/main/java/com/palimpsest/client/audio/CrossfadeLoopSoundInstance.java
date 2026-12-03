package com.palimpsest.client.audio;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * v1.1.4 Seamless Crossfade Looping SoundInstance (OpenAL Tickable)!
 * Smoothly interpolates volume & pitch toward target values every client tick for click-free
 * transitions across Megastructure sectors, Safe Zone acoustic isolation, and Safeguard Threat Layers.
 */
public class CrossfadeLoopSoundInstance extends AbstractTickableSoundInstance {

    private float targetVolume = 0.0F;
    private float targetPitch = 1.0F;
    private float fadeSpeed = 0.035F;
    private boolean forceStopped = false;

    public CrossfadeLoopSoundInstance(SoundEvent event, SoundSource source, float initialPitch) {
        super(event, source, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.relative = true; // Stereo non-positional ambient/music layer
        this.attenuation = Attenuation.NONE;
        this.volume = 0.005F;
        this.pitch = initialPitch;
        this.targetPitch = initialPitch;
    }

    public void setTarget(float volume, float pitch, float speed) {
        this.targetVolume = Mth.clamp(volume, 0.0F, 1.0F);
        this.targetPitch = Mth.clamp(pitch, 0.5F, 2.0F);
        this.fadeSpeed = Mth.clamp(speed, 0.005F, 0.25F);
    }

    public void stopImmediately() {
        this.forceStopped = true;
        this.volume = 0.0F;
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (forceStopped) {
            this.stop();
            return;
        }
        this.volume = Mth.lerp(fadeSpeed, this.volume, targetVolume);
        this.pitch = Mth.lerp(0.08F, this.pitch, targetPitch);

        if (targetVolume <= 0.001F && this.volume <= 0.004F) {
            this.volume = 0.0F;
            this.stop();
        }
    }
}
