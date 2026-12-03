package com.palimpsest.mixin;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dynamic Sector & Depth Ambient Lighting Mixin:
 * Modulates PALIMPSEST's minimum lightmap floor smoothly based on the current Sector's danger/atmosphere
 * and true vertical depth — dark & moody in deep/dangerous sectors (making 3D weapon/armor emissives glow!)
 * while ALWAYS maintaining playable visibility without pitch-black blindness!
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    private static long palimpsest$cachedTick = Long.MIN_VALUE;
    private static float palimpsest$cachedAmbient = 0.22F;

    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void palimpsest$dynamicSectorAmbient(DimensionType dimType, int lightLevel, CallbackInfoReturnable<Float> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.player == null) return;
        if (!PalimpsestBiomes.isInPalimpsest(mc.level)) return;

        float f = (float) lightLevel / 15.0F;
        float curve = f / (4.0F - 3.0F * f);

        long gt = mc.level.getGameTime();
        float ambient;
        if (gt == palimpsest$cachedTick) {
            ambient = palimpsest$cachedAmbient;
        } else {
            if (SafeZoneRegistry.isInsideAnySafeZone(mc.level, mc.player.getX(), mc.player.getY(), mc.player.getZ())) {
                ambient = 0.36F; // Warm welcoming clarity inside Safe Zones (even during Blackouts!)
            } else {
                PalimpsestNoise.SectorType sec = PalimpsestNoise.classifySectorFast(mc.player.getBlockX(), mc.player.getBlockZ());
                long trueY = ClientPalimpsestState.activeEpoch * PalimpsestChunkGenerator.EPOCH_SPAN + mc.player.getBlockY();
                float depthShift = (trueY < 0L) ? Math.max(-0.05F, (float) (trueY / 20000.0)) : 0.0F;
                ambient = sec.ambientFloor + depthShift;

                int phase = ClientPalimpsestState.powerPhase;
                if (phase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_BLACKOUT) {
                    ambient *= 0.36F;
                } else if (phase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_POWER_SURGE) {
                    float pulse = 0.04F * (float) Math.sin(gt * 0.42);
                    ambient += 0.06F + pulse;
                }
                if (ClientPalimpsestState.powerFlickerTicks > 0) {
                    if (((gt * 17L) & 3L) == 0L) {
                        ambient *= 0.25F;
                    } else if (((gt * 13L) & 7L) == 1L) {
                        ambient += 0.14F;
                    }
                }
                ambient = Mth.clamp(ambient, 0.035F, 0.44F);
            }
            palimpsest$cachedAmbient = ambient;
            palimpsest$cachedTick = gt;
        }

        cir.setReturnValue(Mth.lerp(ambient, curve, 1.0F));
    }
}
