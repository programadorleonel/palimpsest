package com.palimpsest.client.audio;

import com.palimpsest.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;

/**
 * v1.1.4 Clean Diegetic Cyber-Brutalist UI & Filtered Radio Audio Log Playback Helpers.
 */
public final class PalimpsestUiAudio {

    private PalimpsestUiAudio() {}

    public static void playClick() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.UI_TERMINAL_CLICK.get(), 1.0F, 0.62F));
    }

    public static void playConfirm() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.UI_DATA_CONFIRM.get(), 1.0F, 0.72F));
    }

    public static void playHologramStatic() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.UI_HOLOGRAM_STATIC.get(), 1.0F, 0.58F));
    }

    public static void playAudioLog() {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.AUDIO_LOG_TRANSMISSION.get(), 1.0F, 0.65F));
    }
}
