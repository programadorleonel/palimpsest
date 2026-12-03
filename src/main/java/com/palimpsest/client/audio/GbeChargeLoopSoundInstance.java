package com.palimpsest.client.audio;

import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.sound.ModSounds;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * v1.1.4 Dynamic High-Tech Weapon Charge Loop (TickableSoundInstance)!
 * Tracks the local player while charging the Gravitational Beam Emitter (GBE),
 * dynamically ramping pitch & volume with accumulated charge energy and selected GBE Power Level (1..4).
 */
public class GbeChargeLoopSoundInstance extends AbstractTickableSoundInstance {

    private final LocalPlayer player;
    private int chargeTicks = 0;

    public GbeChargeLoopSoundInstance(LocalPlayer player) {
        super(ModSounds.GBE_CHARGE_LOOP.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.relative = false;
        this.attenuation = Attenuation.LINEAR;
        this.volume = 0.22F;
        this.pitch = 0.76F;
        this.x = player.getX();
        this.y = player.getEyeY();
        this.z = player.getZ();
    }

    @Override
    public void tick() {
        if (player == null || !player.isAlive() || player.isRemoved() || !player.isUsingItem()) {
            this.stop();
            return;
        }
        ItemStack active = player.getUseItem();
        if (!(active.getItem() instanceof GravitationalBeamEmitterItem)) {
            this.stop();
            return;
        }

        chargeTicks++;
        int tier = GravitationalBeamEmitterItem.getPowerLevel(active);
        float progress = Mth.clamp(chargeTicks / 24.0F, 0.0F, 1.0F);
        float tierPitchBoost = (tier - 1) * 0.16F;

        this.x = player.getX();
        this.y = player.getEyeY();
        this.z = player.getZ();
        this.pitch = Mth.clamp(0.76F + progress * 0.68F + tierPitchBoost, 0.65F, 1.95F);
        this.volume = Mth.clamp(0.24F + progress * 0.56F + tier * 0.04F, 0.2F, 0.92F);
    }
}
