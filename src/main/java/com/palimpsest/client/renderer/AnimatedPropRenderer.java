package com.palimpsest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.AnimatedPropBlock;
import com.palimpsest.block.AnimatedPropBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Smoothly animated 3D world machinery renderer for Rotating Brass Gears and Hydraulic Valves.
 */
public class AnimatedPropRenderer implements BlockEntityRenderer<AnimatedPropBlockEntity> {

    private static final ResourceLocation GEAR_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/dark_structural_steel.png");
    private static final ResourceLocation VALVE_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/corroded_metal.png");

    public AnimatedPropRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(AnimatedPropBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;

        float t = (be.getLevel().getGameTime() + partialTick);
        AnimatedPropBlock.PropKind kind = be.getKind();
        boolean flipAxis = ((be.getBlockPos().getX() + be.getBlockPos().getZ()) & 1) == 0;
        float dir = ((be.getBlockPos().getY() & 1) == 0) ? 1.0F : -1.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        if (flipAxis) {
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        }

        if (kind == AnimatedPropBlock.PropKind.GEAR) {
            float angle = t * 2.2F * dir;
            poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
            VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(GEAR_TEX));

            // Central axle + brass hub
            drawBox(poseStack, vc, 0.14F, 0.14F, 0.34F, 210, 175, 105, packedLight, packedOverlay);
            // 4 thick interlocking spokes
            drawBox(poseStack, vc, 0.44F, 0.08F, 0.10F, 185, 148, 86, packedLight, packedOverlay);
            drawBox(poseStack, vc, 0.08F, 0.44F, 0.10F, 185, 148, 86, packedLight, packedOverlay);
            // 8 outer cogwheel teeth around the circumference
            for (int i = 0; i < 8; i++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.ZP.rotationDegrees(i * 45.0F));
                poseStack.translate(0.0D, 0.46D, 0.0D);
                drawBox(poseStack, vc, 0.09F, 0.11F, 0.12F, 215, 180, 110, packedLight, packedOverlay);
                poseStack.popPose();
            }
        } else {
            // Hydraulic pressurized valve wheel: oscillating turn cycle
            float angle = (float) Math.sin(t * 0.045F) * 180.0F * dir;
            poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
            VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(VALVE_TEX));

            // Valve stem & bolt hub
            drawBox(poseStack, vc, 0.12F, 0.12F, 0.36F, 175, 110, 82, packedLight, packedOverlay);
            // Cross wheel spokes
            drawBox(poseStack, vc, 0.42F, 0.055F, 0.055F, 195, 85, 70, packedLight, packedOverlay);
            drawBox(poseStack, vc, 0.055F, 0.42F, 0.055F, 195, 85, 70, packedLight, packedOverlay);
            // 8 rim blocks forming circular handwheel
            for (int i = 0; i < 8; i++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.ZP.rotationDegrees(i * 45.0F + 22.5F));
                poseStack.translate(0.0D, 0.41D, 0.0D);
                drawBox(poseStack, vc, 0.18F, 0.055F, 0.065F, 210, 75, 65, packedLight, packedOverlay);
                poseStack.popPose();
            }
        }

        poseStack.popPose();
    }

    private static void drawBox(PoseStack poseStack, VertexConsumer vc, float hx, float hy, float hz,
                                int r, int g, int b, int light, int overlay) {
        Matrix4f m = poseStack.last().pose();
        quad(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, r, g, b, light, overlay, 0, 0, 1);
        quad(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, r, g, b, light, overlay, 0, 0, -1);
        quad(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, r, g, b, light, overlay, -1, 0, 0);
        quad(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, r, g, b, light, overlay, 1, 0, 0);
        quad(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, light, overlay, 0, 1, 0);
        quad(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, r, g, b, light, overlay, 0, -1, 0);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             int r, int g, int b, int light, int overlay,
                             float nx, float ny, float nz) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, 255).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, 255).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, 255).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, 255).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }

    @Override
    public boolean shouldRender(AnimatedPropBlockEntity be, net.minecraft.world.phys.Vec3 camPos) {
        return be.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) <= 64.0 * 64.0;
    }
}
