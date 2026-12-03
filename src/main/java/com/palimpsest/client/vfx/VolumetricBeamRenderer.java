package com.palimpsest.client.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.network.BeamVisualPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Volumetric 3D Cylindrical Laser & Plasma Beam Renderer (ZERO square vanilla particles!).
 * Renders true 8-sided 3D energy prisms using emissive translucent RenderType.beaconBeam + RenderType.eyes:
 *  1. Blinding white-hot inner plasma core cylinder
 *  2. Colored outer plasma aura cylinder with smooth radial fade
 *  3. Expanding 3D shockwave rings traveling along the beam trajectory
 *  4. Brilliant crossed 3D impact flare star at the strike point
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class VolumetricBeamRenderer {

    private static final ResourceLocation BEAM_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/vfx/energy_beam.png");

    private static final int POOL_SIZE = 64;
    private static final ActiveBeam[] POOL = new ActiveBeam[POOL_SIZE];
    private static int cursor = 0;

    static {
        for (int i = 0; i < POOL_SIZE; i++) POOL[i] = new ActiveBeam();
    }

    private VolumetricBeamRenderer() {}

    public static void spawnBeam(BeamVisualPayload p) {
        ActiveBeam b = POOL[cursor];
        cursor = (cursor + 1) % POOL_SIZE;

        b.active = true;
        b.sx = p.startX(); b.sy = p.startY(); b.sz = p.startZ();
        b.ex = p.endX(); b.ey = p.endY(); b.ez = p.endZ();
        b.power = Math.max(1, p.powerLevel());
        b.style = p.style();
        b.age = 0;
        b.maxAge = (p.style() == 0) ? (18 + b.power * 4) : 14;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused() || mc.level == null) return;
        for (int i = 0; i < POOL_SIZE; i++) {
            if (POOL[i].active && ++POOL[i].age >= POOL[i].maxAge) {
                POOL[i].active = false;
            }
        }
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        boolean drew = false;
        VertexConsumer auraVc = null;
        VertexConsumer coreVc = null;

        for (int i = 0; i < POOL_SIZE; i++) {
            ActiveBeam b = POOL[i];
            if (!b.active) continue;

            if (!drew) {
                auraVc = buffers.getBuffer(RenderType.beaconBeam(BEAM_TEX, true));
                coreVc = buffers.getBuffer(RenderType.eyes(BEAM_TEX));
                drew = true;
            }

            float life = Mth.clamp((b.age + pt) / (float) b.maxAge, 0.0F, 1.0F);
            float intensity = (float) Math.pow(1.0F - life, 1.35);

            Vec3 start = new Vec3(b.sx - cam.x, b.sy - cam.y, b.sz - cam.z);
            Vec3 end = new Vec3(b.ex - cam.x, b.ey - cam.y, b.ez - cam.z);
            Vec3 delta = end.subtract(start);
            double len = delta.length();
            if (len < 0.08) continue;

            Vec3 dir = delta.scale(1.0 / len);
            Vec3 ref = Math.abs(dir.y) < 0.92 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
            Vec3 right = dir.cross(ref).normalize();
            Vec3 up = right.cross(dir).normalize();

            // Color palette per beam style (0 = GBE crimson/orange plasma, 1 = Electro/Safeguard cyan, 2 = Resonance gold, 3 = Exarch crimson)
            int ar, ag, ab;
            if (b.style == 1) {
                ar = 64; ag = 228; ab = 255;
            } else if (b.style == 2) {
                ar = 246; ag = 208; ab = 104;
            } else if (b.style == 3) {
                ar = 255; ag = 38; ab = 72;
            } else {
                ar = 255; ag = (b.power >= 4 ? 72 : 118); ab = 48;
            }

            float baseR = (b.style == 0) ? (0.14F + b.power * 0.14F) : (b.style == 3 ? 0.34F : 0.10F);
            float coreR = baseR * 0.42F * intensity;
            float auraR = baseR * (1.25F + life * 0.85F);
            float vScroll = -life * 3.0F;

            Matrix4f mat = poseStack.last().pose();

            // 1. Blinding white-hot cylindrical inner core
            drawCylinder(coreVc, mat, start, end, right, up, coreR, 255, 255, 255, (int) (intensity * 255), vScroll);

            // 2. Outer translucent plasma aura cylinder (Fresnel-style layered falloff)
            drawCylinder(auraVc, mat, start, end, right, up, auraR, ar, ag, ab, (int) (intensity * 195), vScroll * 1.4F);
            drawCylinder(auraVc, mat, start, end, right, up, auraR * 1.65F, ar, ag, ab, (int) (intensity * 85), vScroll * 0.8F);

            // 3. Expanding 3D Shockwave Rings spaced along the trajectory!
            int rings = (b.style == 0 || b.style == 3) ? Math.min(12, Math.max(3, (int) (len / 14.0))) : (b.style == 2 ? 7 : 3);
            for (int r = 1; r <= rings; r++) {
                double frac = (r / (double) (rings + 1)) + life * 0.08;
                if (frac > 0.98) continue;
                Vec3 center = start.add(dir.scale(len * frac));
                float ringRad = baseR * (1.4F + life * (b.style == 2 ? 9.0F : 4.8F));
                float ringThick = Math.max(0.08F, baseR * 0.35F);
                drawShockRing(auraVc, mat, center, dir, right, up, ringRad, ringThick, ar, ag, ab, (int) (intensity * 175));
            }

            // 4. Brilliant multi-plane 3D impact flare at destination surface!
            float flareSize = baseR * (3.2F + life * 3.0F) * intensity;
            if (flareSize > 0.05F) {
                drawFlareQuad(coreVc, mat, end, right, up, flareSize * 0.65F, 255, 255, 255, (int) (intensity * 255));
                drawFlareQuad(auraVc, mat, end, right, up, flareSize * 1.4F, ar, ag, ab, (int) (intensity * 210));
                drawFlareQuad(auraVc, mat, end, dir, up, flareSize * 1.1F, ar, ag, ab, (int) (intensity * 165));
            }
        }

        if (drew) {
            buffers.endBatch(RenderType.eyes(BEAM_TEX));
            buffers.endBatch(RenderType.beaconBeam(BEAM_TEX, true));
        }
    }

    private static void drawCylinder(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 right, Vec3 up,
                                     float radius, int r, int g, int bl, int alpha, float vShift) {
        if (alpha <= 2 || radius <= 0.005F) return;
        int sides = 8;
        for (int s = 0; s < sides; s++) {
            double ang0 = (s / (double) sides) * Math.PI * 2.0;
            double ang1 = ((s + 1) / (double) sides) * Math.PI * 2.0;
            double c0 = Math.cos(ang0) * radius, s0 = Math.sin(ang0) * radius;
            double c1 = Math.cos(ang1) * radius, s1 = Math.sin(ang1) * radius;

            float ox0 = (float) (right.x * c0 + up.x * s0);
            float oy0 = (float) (right.y * c0 + up.y * s0);
            float oz0 = (float) (right.z * c0 + up.z * s0);

            float ox1 = (float) (right.x * c1 + up.x * s1);
            float oy1 = (float) (right.y * c1 + up.y * s1);
            float oz1 = (float) (right.z * c1 + up.z * s1);

            float u0 = s / (float) sides;
            float u1 = (s + 1) / (float) sides;

            vc.addVertex(m, (float) a.x + ox0, (float) a.y + oy0, (float) a.z + oz0)
                    .setColor(r, g, bl, alpha).setUv(u0, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) a.x + ox1, (float) a.y + oy1, (float) a.z + oz1)
                    .setColor(r, g, bl, alpha).setUv(u1, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox1, (float) b.y + oy1, (float) b.z + oz1)
                    .setColor(r, g, bl, alpha).setUv(u1, 4.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox0, (float) b.y + oy0, (float) b.z + oz0)
                    .setColor(r, g, bl, alpha).setUv(u0, 4.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    private static void drawShockRing(VertexConsumer vc, Matrix4f m, Vec3 center, Vec3 dir, Vec3 right, Vec3 up,
                                      float radius, float halfLen, int r, int g, int bl, int alpha) {
        if (alpha <= 2) return;
        Vec3 a = center.subtract(dir.scale(halfLen));
        Vec3 b = center.add(dir.scale(halfLen));
        int sides = 12;
        for (int s = 0; s < sides; s++) {
            double ang0 = (s / (double) sides) * Math.PI * 2.0;
            double ang1 = ((s + 1) / (double) sides) * Math.PI * 2.0;
            float ox0 = (float) (right.x * Math.cos(ang0) * radius + up.x * Math.sin(ang0) * radius);
            float oy0 = (float) (right.y * Math.cos(ang0) * radius + up.y * Math.sin(ang0) * radius);
            float oz0 = (float) (right.z * Math.cos(ang0) * radius + up.z * Math.sin(ang0) * radius);

            float ox1 = (float) (right.x * Math.cos(ang1) * radius + up.x * Math.sin(ang1) * radius);
            float oy1 = (float) (right.y * Math.cos(ang1) * radius + up.y * Math.sin(ang1) * radius);
            float oz1 = (float) (right.z * Math.cos(ang1) * radius + up.z * Math.sin(ang1) * radius);

            // Double-sided shockwave ring band
            vc.addVertex(m, (float) a.x + ox0, (float) a.y + oy0, (float) a.z + oz0).setColor(r, g, bl, alpha).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) a.x + ox1, (float) a.y + oy1, (float) a.z + oz1).setColor(r, g, bl, alpha).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox1, (float) b.y + oy1, (float) b.z + oz1).setColor(r, g, bl, alpha).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox0, (float) b.y + oy0, (float) b.z + oz0).setColor(r, g, bl, alpha).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);

            vc.addVertex(m, (float) a.x + ox1, (float) a.y + oy1, (float) a.z + oz1).setColor(r, g, bl, alpha).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) a.x + ox0, (float) a.y + oy0, (float) a.z + oz0).setColor(r, g, bl, alpha).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox0, (float) b.y + oy0, (float) b.z + oz0).setColor(r, g, bl, alpha).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, (float) b.x + ox1, (float) b.y + oy1, (float) b.z + oz1).setColor(r, g, bl, alpha).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    private static void drawFlareQuad(VertexConsumer vc, Matrix4f m, Vec3 c, Vec3 u, Vec3 v,
                                      float size, int r, int g, int b, int a) {
        Vec3 p0 = c.subtract(u.scale(size)).subtract(v.scale(size));
        Vec3 p1 = c.add(u.scale(size)).subtract(v.scale(size));
        Vec3 p2 = c.add(u.scale(size)).add(v.scale(size));
        Vec3 p3 = c.subtract(u.scale(size)).add(v.scale(size));
        vc.addVertex(m, (float) p0.x, (float) p0.y, (float) p0.z).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, (float) p1.x, (float) p1.y, (float) p1.z).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, (float) p2.x, (float) p2.y, (float) p2.z).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, (float) p3.x, (float) p3.y, (float) p3.z).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    private static final class ActiveBeam {
        boolean active;
        double sx, sy, sz, ex, ey, ez;
        int power, style, age, maxAge;
    }
}
