package com.palimpsest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.BlastDoorBlock;
import com.palimpsest.block.BlastDoorBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/**
 * Multi-block coordinated hydraulic Blast Door transition renderer:
 *  - Stationary closed/open doors render via native baked block models (100% visible immediately on load!).
 *  - During open/close transitions, smoothly slides each panel outward in unison with the full multi-block portal!
 */
public class BlastDoorRenderer implements BlockEntityRenderer<BlastDoorBlockEntity> {

    private static final ResourceLocation DOOR_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/dark_structural_steel.png");

    public BlastDoorRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BlastDoorBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null || !be.isAnimating()) return;

        Direction facing = be.getBlockState().getValue(BlastDoorBlock.FACING);
        boolean ew = (facing == Direction.EAST || facing == Direction.WEST);
        float eased = be.getEasedOpen(partialTick);

        // Determine if this module is on the left/right/center of a multi-block portal so leaves retract outward cleanly!
        BlockPos pos = be.getBlockPos();
        Direction lateral = ew ? Direction.SOUTH : Direction.EAST;
        boolean hasNeg = level.getBlockState(pos.relative(lateral.getOpposite())).getBlock() instanceof BlastDoorBlock;
        boolean hasPos = level.getBlockState(pos.relative(lateral)).getBlock() instanceof BlastDoorBlock;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        if (ew) poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(DOOR_TEX));
        int sr = eased > 0.5F ? 82 : 235;
        int sg = eased > 0.5F ? 236 : 82;
        int sb = eased > 0.5F ? 255 : 68;

        if (hasPos && !hasNeg) {
            // Leftmost wing slides cleanly left
            float slide = eased * 0.92F;
            poseStack.pushPose();
            poseStack.translate(-slide, 0.0D, 0.0D);
            drawBox(poseStack.last().pose(), vc, 0.50F, 0.50F, 0.17F, 180, 186, 196, packedLight, packedOverlay);
            drawBox(poseStack.last().pose(), vc, 0.04F, 0.44F, 0.185F, sr, sg, sb, LightTexture.FULL_BRIGHT, packedOverlay);
            poseStack.popPose();
        } else if (hasNeg && !hasPos) {
            // Rightmost wing slides cleanly right
            float slide = eased * 0.92F;
            poseStack.pushPose();
            poseStack.translate(slide, 0.0D, 0.0D);
            drawBox(poseStack.last().pose(), vc, 0.50F, 0.50F, 0.17F, 180, 186, 196, packedLight, packedOverlay);
            drawBox(poseStack.last().pose(), vc, 0.04F, 0.44F, 0.185F, sr, sg, sb, LightTexture.FULL_BRIGHT, packedOverlay);
            poseStack.popPose();
        } else {
            // Center or standalone block splits dual-leaf symmetrically!
            float slide = eased * 0.46F;
            poseStack.pushPose();
            poseStack.translate(-0.25D - slide, 0.0D, 0.0D);
            drawBox(poseStack.last().pose(), vc, 0.25F, 0.50F, 0.17F, 180, 186, 196, packedLight, packedOverlay);
            drawBox(poseStack.last().pose(), vc, 0.03F, 0.42F, 0.185F, sr, sg, sb, LightTexture.FULL_BRIGHT, packedOverlay);
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.25D + slide, 0.0D, 0.0D);
            drawBox(poseStack.last().pose(), vc, 0.25F, 0.50F, 0.17F, 180, 186, 196, packedLight, packedOverlay);
            drawBox(poseStack.last().pose(), vc, 0.03F, 0.42F, 0.185F, sr, sg, sb, LightTexture.FULL_BRIGHT, packedOverlay);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void drawBox(Matrix4f m, VertexConsumer vc, float hx, float hy, float hz,
                                int r, int g, int b, int light, int overlay) {
        quad(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, r, g, b, light, overlay, 0, 0, 1);
        quad(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, r, g, b, light, overlay, 0, 0, -1);
        quad(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, r, g, b, light, overlay, -1, 0, 0);
        quad(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, r, g, b, light, overlay, 1, 0, 0);
        quad(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, light, overlay, 0, 1, 0);
        quad(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, r, g, b, light, overlay, 0, -1, 0);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             int r, int g, int b, int light, int overlay,
                             float nx, float ny, float nz) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, 255).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, 255).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, 255).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, 255).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
    }

    @Override
    public int getViewDistance() { return 64; }

    @Override
    public boolean shouldRender(BlastDoorBlockEntity be, net.minecraft.world.phys.Vec3 camPos) {
        return be.isAnimating() && be.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) <= 64.0 * 64.0;
    }
}
