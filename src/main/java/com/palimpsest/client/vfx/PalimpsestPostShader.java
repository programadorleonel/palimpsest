package com.palimpsest.client.vfx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.palimpsest.PalimpsestMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Native Minecraft 1.21.1 GLSL Post-Processing Pipeline (PostChain):
 *  - Bright-pass Bloom around incandescent GBE beams, Safeguard visors, and molten edges
 *  - Screen-space gravitational heat ripple & subtle chromatic shockwave triggered dynamically on impacts!
 *  - Safely self-disables if unsupported by external shader mods (e.g., Iris) so it NEVER crashes!
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PalimpsestPostShader {

    private static final ResourceLocation POST_SHADER_ID =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "shaders/post/palimpsest_fx.json");

    private static PostChain postChain = null;
    private static boolean initAttempted = false;
    private static boolean disabled = false;
    private static int lastW = -1, lastH = -1;

    private static float shockStrength = 0.0F;
    private static float bloomBoost = 0.0F;
    private static float pulseTime = 0.0F;

    private PalimpsestPostShader() {}

    public static void triggerDistortionShock(float strength) {
        shockStrength = Math.min(1.0F, Math.max(shockStrength, strength));
        bloomBoost = Math.min(1.0F, Math.max(bloomBoost, strength * 0.9F));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (shockStrength > 0.002F) {
            shockStrength *= 0.84F;
        } else {
            shockStrength = 0.0F;
        }
        if (bloomBoost > 0.002F) {
            bloomBoost *= 0.88F;
        } else {
            bloomBoost = 0.0F;
        }
        pulseTime += 0.14F;
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        if (disabled || (shockStrength <= 0.004F && bloomBoost <= 0.004F)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.getMainRenderTarget() == null) return;

        try {
            if (!initAttempted) {
                initAttempted = true;
                postChain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(), POST_SHADER_ID);
                lastW = mc.getWindow().getWidth();
                lastH = mc.getWindow().getHeight();
                postChain.resize(lastW, lastH);
            }
            if (postChain == null) return;

            int w = mc.getWindow().getWidth();
            int h = mc.getWindow().getHeight();
            if (w != lastW || h != lastH) {
                lastW = w;
                lastH = h;
                postChain.resize(w, h);
            }

            postChain.setUniform("ShockStrength", shockStrength);
            postChain.setUniform("BloomStrength", 0.28F + bloomBoost * 0.55F);
            postChain.setUniform("PulseTime", pulseTime);

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            postChain.process(event.getPartialTick().getGameTimeDeltaPartialTick(true));
            mc.getMainRenderTarget().bindWrite(false);
        } catch (Throwable t) {
            PalimpsestMod.LOGGER.warn("PALIMPSEST PostChain shader disabled safely (driver or external shader mod conflict): {}", t.getMessage());
            disabled = true;
            if (postChain != null) {
                try { postChain.close(); } catch (Throwable ignored) {}
                postChain = null;
            }
        }
    }
}
