package com.palimpsest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.LoreProjectorBlockEntity;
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
 * Renders a floating rotating 3D translucent holographic monument crystal and orbital rings
 * above LoreProjectorBlock pedestals.
 */
public class LoreProjectorRenderer implements BlockEntityRenderer<LoreProjectorBlockEntity> {

    private static final ResourceLocation HOLO_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/hologram_field.png");

    public LoreProjectorRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(LoreProjectorBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;

        float t = (be.getLevel().getGameTime() + partialTick) * 0.04F;
        float bob = (float) Math.sin(t * 1.4F) * 0.08F;

        PalimpsestNoise.SectorType sector = be.getSector();
        int rgb = switch (sector) {
            case CLASSICAL_RUINS -> 0xE8C872;
            case GOTHIC_VICTORIAN -> 0xFFA64D;
            case AQUATIC_AQUEDUCTS -> 0x4CE8D8;
            case LABYRINTH_STAIRS -> 0xD699FF;
            case ABYSSAL_VOID -> 0xFF4D5E;
            default -> 0x5CE6FF;
        };
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(HOLO_TEX));

        // 1. Floating rotating holographic double-cube core
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.32D + bob, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 36.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(22.0F + (float) Math.sin(t) * 10.0F));
        drawGlowingBox(poseStack, vc, 0.22F, 0.34F, 0.22F, r, g, b, 195);
        poseStack.popPose();

        // 2. Counter-rotating outer orbital ring frame
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.32D + bob * 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-t * 52.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(18.0F));
        drawRing(poseStack, vc, 0.46F, 0.035F, r, g, b, 165);
        poseStack.popPose();

        // 3. Secondary tilted orbital ring
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.32D + bob * 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(t * 28.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(52.0F));
        drawRing(poseStack, vc, 0.36F, 0.025F, 232, 200, 114, 150);
        poseStack.popPose();
    }

    private static void drawRing(PoseStack poseStack, VertexConsumer vc, float radius, float halfH,
                                 int r, int g, int b, int a) {
        int segs = 12;
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segs; i++) {
            double a0 = (i / (double) segs) * Math.PI * 2.0;
            double a1 = ((i + 1) / (double) segs) * Math.PI * 2.0;
            float x0 = (float) Math.cos(a0) * radius;
            float z0 = (float) Math.sin(a0) * radius;
            float x1 = (float) Math.cos(a1) * radius;
            float z1 = (float) Math.sin(a1) * radius;
            // Double-sided ring segment
            quad(vc, mat, x0, -halfH, z0, x1, -halfH, z1, x1, halfH, z1, x0, halfH, z0, r, g, b, a);
            quad(vc, mat, x1, -halfH, z1, x0, -halfH, z0, x0, halfH, z0, x1, halfH, z1, r, g, b, a);
        }
    }

    private static void drawGlowingBox(PoseStack poseStack, VertexConsumer vc, float hx, float hy, float hz,
                                       int r, int g, int b, int a) {
        Matrix4f m = poseStack.last().pose();
        quad(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, r, g, b, a);
        quad(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, r, g, b, a);
        quad(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, r, g, b, a);
        quad(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, r, g, b, a);
        quad(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, a);
        quad(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, r, g, b, a);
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
        return 72;
    }

    @Override
    public boolean shouldRender(LoreProjectorBlockEntity be, net.minecraft.world.phys.Vec3 camPos) {
        return be.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) <= 72.0 * 72.0;
    }
}
