package com.palimpsest.client;

import com.palimpsest.client.weapon.FirstPersonWeaponState;
import com.palimpsest.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side GeckoLib 4.7.6 Sound & Particle Keyframe Executor.
 * Maps symbolic keyframe identifiers authored in .animation.json files to real PALIMPSEST audio and particle bursts.
 */
public final class ClientKeyframeHandler {

    private ClientKeyframeHandler() {}

    public static void playEntitySound(Entity entity, String soundKey) {
        if (entity == null || soundKey == null || soundKey.isEmpty()) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        SoundEvent event = resolveSound(soundKey);
        float pitch = 0.88F + level.random.nextFloat() * 0.24F;
        float volume = soundKey.contains("boss") || soundKey.contains("slam") || soundKey.contains("gbe") ? 1.35F : 0.78F;
        level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), event, SoundSource.HOSTILE, volume, pitch, false);
    }

    public static void spawnEntityParticle(Entity entity, String effectKey) {
        if (entity == null || effectKey == null || effectKey.isEmpty()) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        ParticleOptions particle = resolveParticle(effectKey);
        double w = Math.max(0.5, entity.getBbWidth());
        double h = Math.max(0.8, entity.getBbHeight());
        int count = effectKey.contains("burst") || effectKey.contains("slam") || effectKey.contains("phase") ? 10 : 4;
        for (int i = 0; i < count; i++) {
            double ox = (level.random.nextDouble() - 0.5) * w * 1.2;
            double oy = level.random.nextDouble() * h * 0.85;
            double oz = (level.random.nextDouble() - 0.5) * w * 1.2;
            level.addParticle(particle, entity.getX() + ox, entity.getY() + oy, entity.getZ() + oz,
                    ox * 0.08, 0.04 + level.random.nextDouble() * 0.06, oz * 0.08);
        }
    }

    public static void playWeaponSound(String soundKey) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || soundKey == null || soundKey.isEmpty()) return;
        SoundEvent event = resolveSound(soundKey);
        mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                event, SoundSource.PLAYERS, 0.65F, 1.0F + (mc.level.random.nextFloat() - 0.5F) * 0.14F, false);
        String k = soundKey.toLowerCase();
        if (k.contains("gbe_fire")) {
            FirstPersonWeaponState.triggerRecoil(0.32F, 16.0F);
        } else if (k.contains("steam") || k.contains("rail") || k.contains("resonance")) {
            FirstPersonWeaponState.triggerRecoil(0.18F, 9.0F);
        } else if (!k.contains("charge")) {
            FirstPersonWeaponState.triggerRecoil(0.11F, 5.5F);
        }
    }

    public static void spawnWeaponParticle(String effectKey) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || effectKey == null || effectKey.isEmpty()) return;
        ParticleOptions particle = resolveParticle(effectKey);
        Vec3 muzzle = mc.player.getEyePosition().add(mc.player.getLookAngle().scale(0.95)).add(0, -0.15, 0);
        for (int i = 0; i < 4; i++) {
            double ox = (mc.level.random.nextDouble() - 0.5) * 0.25;
            double oy = (mc.level.random.nextDouble() - 0.5) * 0.25;
            double oz = (mc.level.random.nextDouble() - 0.5) * 0.25;
            mc.level.addParticle(particle, muzzle.x + ox, muzzle.y + oy, muzzle.z + oz, ox * 0.2, oy * 0.2, oz * 0.2);
        }
    }

    private static SoundEvent resolveSound(String key) {
        String k = key.toLowerCase();
        if (k.contains("step") || k.contains("stomp")) return ModSounds.ENEMY_DISTANT_STEP.get();
        if (k.contains("gbe_charge")) return ModSounds.GBE_CHARGE.get();
        if (k.contains("gbe")) return ModSounds.GBE_FIRE.get();
        if (k.contains("rail") || k.contains("zap")) return ModSounds.RAILGUN_FIRE.get();
        if (k.contains("plasma") || k.contains("slash")) return ModSounds.PLASMA_SLASH.get();
        if (k.contains("steam") || k.contains("piston") || k.contains("slam")) return ModSounds.PILEBUNKER_BLAST.get();
        if (k.contains("resonance") || k.contains("pulse")) return ModSounds.RESONANCE_WAVE.get();
        if (k.contains("phase") || k.contains("dash")) return ModSounds.PHASE_DASH.get();
        if (k.contains("weld") || k.contains("mech")) return ModSounds.BUILDER_WELD.get();
        if (k.contains("boss") || k.contains("roar")) return ModSounds.BOSS_PHASE.get();
        if (k.contains("alert") || k.contains("scan")) return ModSounds.NETWORK_ALERT.get();
        if (k.contains("shield")) return ModSounds.SHIELD_BLOCK.get();
        if (k.contains("grapple")) return ModSounds.GRAPPLE_FIRE.get();
        if (k.contains("harpoon")) return ModSounds.HARPOON_FIRE.get();
        if (k.contains("shard")) return ModSounds.SHARD_RIFLE_FIRE.get();
        if (k.contains("holo") || k.contains("hum")) return ModSounds.HOLOGRAM_HUM.get();
        return SoundEvents.IRON_GOLEM_STEP;
    }

    private static ParticleOptions resolveParticle(String key) {
        String k = key.toLowerCase();
        if (k.contains("spark") || k.contains("electric") || k.contains("arc")) return ParticleTypes.ELECTRIC_SPARK;
        if (k.contains("steam") || k.contains("cloud") || k.contains("vent")) return ParticleTypes.CLOUD;
        if (k.contains("flame") || k.contains("fire") || k.contains("heat")) return ParticleTypes.FLAME;
        if (k.contains("soul") || k.contains("abyss") || k.contains("crimson")) return ParticleTypes.SOUL_FIRE_FLAME;
        if (k.contains("bubble") || k.contains("water") || k.contains("aqua")) return ParticleTypes.BUBBLE;
        if (k.contains("crit") || k.contains("impact") || k.contains("slam")) return ParticleTypes.CRIT;
        if (k.contains("enchant") || k.contains("rune") || k.contains("memory")) return ParticleTypes.ENCHANT;
        return ParticleTypes.END_ROD;
    }
}
