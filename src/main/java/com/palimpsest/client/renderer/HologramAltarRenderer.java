package com.palimpsest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.HologramAltarBlockEntity;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * v1.1.0 Holographic NPC Shrine Renderer!
 * Renders a floating translucent emissive 3D humanoid Hologram NPC entity hovering above
 * HologramAltarBlock pedestals inside every Safe Zone Enclave (with PoseStack levitation bob,
 * glowing visor slit, cloaked torso, raised arms, vertical projection cone & orbital scan rings!).
 * Zero AI tick overhead — 100% GPU-friendly with Sodium/Iris!
 */
public class HologramAltarRenderer implements BlockEntityRenderer<HologramAltarBlockEntity> {

    private static final ResourceLocation HOLO_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/hologram_field.png");

    public HologramAltarRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(HologramAltarBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;

        float t = (be.getLevel().getGameTime() + partialTick) * 0.05F;
        float bob = (float) Math.sin(t * 1.6F) * 0.085F;
        float pulse = 0.85F + 0.15F * (float) Math.sin(t * 4.5F);

        PalimpsestNoise.SectorType sector = be.getSector();
        int rgb = switch (sector) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> 0xF5D98E;
            case GOTHIC_VICTORIAN -> 0xFFB05C;
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> 0x4CE8D8;
            case CORRUPTED_INFECTION -> 0xFF66B3;
            case ABYSSAL_VOID, BLACK_HORIZON, OBSIDIAN_EXPANSE -> 0x8AA8FF;
            default -> 0x5CE6FF;
        };
        int r = Math.min(255, (int) (((rgb >> 16) & 0xFF) * pulse));
        int g = Math.min(255, (int) (((rgb >> 8) & 0xFF) * pulse));
        int b = Math.min(255, (int) ((rgb & 0xFF) * pulse));

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(HOLO_TEX));

        // 1. Base projection light column from pedestal top (Y=0.82 -> 1.15)
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.98D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 22.0F));
        drawRing(poseStack, vc, 0.38F, 0.16F, r, g, b, 90);
        poseStack.popPose();

        // 2. Floating 3D Humanoid Hologram NPC Figure (Y=1.18..2.65 + smooth vertical levitation!)
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.18D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees((float) Math.sin(t * 0.45F) * 28.0F + (t * 8.0F)));

        // Lower energy cloak skirt (tapering translucent robe)
        drawBoxAt(poseStack, vc, 0.0F, 0.24F, 0.0F, 0.18F, 0.24F, 0.13F, r, g, b, 135);
        // Core armored torso
        drawBoxAt(poseStack, vc, 0.0F, 0.72F, 0.0F, 0.22F, 0.26F, 0.14F, r, g, b, 185);
        // Glowing central chest Netsphere Core emblem
        drawBoxAt(poseStack, vc, 0.0F, 0.74F, 0.145F, 0.08F, 0.08F, 0.02F, 255, 250, 210, 235);
        // Sculpted brutalist shoulder pauldrons
        drawBoxAt(poseStack, vc, -0.30F, 0.90F, 0.0F, 0.10F, 0.09F, 0.14F, r, g, b, 195);
        drawBoxAt(poseStack, vc,  0.30F, 0.90F, 0.0F, 0.10F, 0.09F, 0.14F, r, g, b, 195);

        // Gently swaying outstretched cybernetic arms
        float armWave = (float) Math.sin(t * 1.4F) * 6.0F;
        poseStack.pushPose();
        poseStack.translate(-0.31F, 0.84F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-14.0F + armWave));
        poseStack.mulPose(Axis.XP.rotationDegrees(-18.0F));
        drawBoxAt(poseStack, vc, 0.0F, -0.22F, 0.0F, 0.065F, 0.24F, 0.07F, r, g, b, 175);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.31F, 0.84F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(14.0F - armWave));
        poseStack.mulPose(Axis.XP.rotationDegrees(-18.0F));
        drawBoxAt(poseStack, vc, 0.0F, -0.22F, 0.0F, 0.065F, 0.24F, 0.07F, r, g, b, 175);
        poseStack.popPose();

        // Hooded cyber-monk head + bright horizontal emissive visor slit
        drawBoxAt(poseStack, vc, 0.0F, 1.15F, 0.0F, 0.16F, 0.17F, 0.16F, r, g, b, 200);
        drawBoxAt(poseStack, vc, 0.0F, 1.16F, 0.165F, 0.12F, 0.032F, 0.015F, 255, 255, 235, 245);

        // Floating halo crown above head
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.42F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-t * 44.0F));
        drawRing(poseStack, vc, 0.25F, 0.022F, 245, 215, 130, 195);
        poseStack.popPose();

        poseStack.popPose();

        // 3. Sweeping horizontal scanline ring orbiting the hologram figure
        float scanY = 1.05F + ((t * 0.28F) % 1.55F);
        poseStack.pushPose();
        poseStack.translate(0.5D, scanY, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 50.0F));
        drawRing(poseStack, vc, 0.48F, 0.018F, r, g, b, 155);
        poseStack.popPose();
    }

    private static void drawBoxAt(PoseStack poseStack, VertexConsumer vc,
                                  float cx, float cy, float cz,
                                  float hx, float hy, float hz,
                                  int r, int g, int b, int a) {
        poseStack.pushPose();
        poseStack.translate(cx, cy, cz);
        Matrix4f m = poseStack.last().pose();
        quad(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, r, g, b, a);
        quad(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, r, g, b, a);
        quad(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, r, g, b, a);
        quad(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, r, g, b, a);
        quad(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, a);
        quad(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, r, g, b, a);
        poseStack.popPose();
    }

    private static void drawRing(PoseStack poseStack, VertexConsumer vc, float radius, float halfH,
                                 int r, int g, int b, int a) {
        int segs = 16;
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0;
            float x0 = (float) Math.cos(a0) * radius;
            float z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius;
            float z1 = (float) Math.sin(a1) * radius;
            quad(vc, mat, x0, -halfH, z0, x1, -halfH, z1, x1, halfH, z1, x0, halfH, z0, r, g, b, a);
            quad(vc, mat, x1, -halfH, z1, x0, -halfH, z0, x0, halfH, z0, x1, halfH, z1, r, g, b, a);
        }
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             int r, int g, int b, int a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    @Override
    public int getViewDistance() {
        return 80;
    }

    @Override
    public boolean shouldRender(HologramAltarBlockEntity be, net.minecraft.world.phys.Vec3 camPos) {
        return be.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) <= 80.0 * 80.0;
    }
}
