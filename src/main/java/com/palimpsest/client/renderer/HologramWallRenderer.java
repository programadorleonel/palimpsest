package com.palimpsest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.HologramWallBlock;
import com.palimpsest.block.HologramWallBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Fullbright translucent diegetic holographic projection renderer for HologramWallBlock.
 * Draws animated scanlines, subtle glitch flicker, glowing border trim, and crisp sector lore text.
 */
public class HologramWallRenderer implements BlockEntityRenderer<HologramWallBlockEntity> {

    private static final ResourceLocation HOLO_FIELD_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/block/hologram_field.png");

    private final Font font;

    public HologramWallRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.getFont();
    }

    @Override
    public void render(HologramWallBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (be.getLevel() == null) return;

        Direction facing = be.getBlockState().getValue(HologramWallBlock.FACING);
        HologramWallBlockEntity.LoreEntry entry = be.getLoreEntry();
        float time = (be.getLevel().getGameTime() + partialTick) * 0.05F;

        // Subtle periodic horizontal glitch jitter
        float glitchPhase = (float) Math.sin(time * 3.7F + be.getBlockPos().getX() * 1.3F);
        float glitchX = (glitchPhase > 0.94F) ? ((float) Math.sin(time * 47.0F) * 0.03F) : 0.0F;
        float alphaPulse = 0.62F + 0.14F * (float) Math.sin(time * 2.1F);

        int rgb = entry.rgbColor();
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int alpha = (int) (alphaPulse * 255.0F);

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        float yRot = switch (facing) {
            case SOUTH -> 0.0F;
            case WEST -> -90.0F;
            case EAST -> 90.0F;
            default -> 180.0F; // NORTH
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        // Place hologram screen slightly proud of the recessed metallic backplate
        poseStack.translate(glitchX, 0.0D, -0.22D);

        // 1. Translucent emissive scanline hologram quad
        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(HOLO_FIELD_TEX));
        Matrix4f mat = poseStack.last().pose();
        float vShift = (time * 0.18F) % 1.0F;
        float w = 0.44F;
        float h = 0.44F;

        vc.addVertex(mat, -w, -h, 0.0F).setColor(r, g, b, alpha).setUv(0.0F, 1.0F + vShift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vc.addVertex(mat, w, -h, 0.0F).setColor(r, g, b, alpha).setUv(1.0F, 1.0F + vShift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vc.addVertex(mat, w, h, 0.0F).setColor(r, g, b, alpha).setUv(1.0F, vShift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vc.addVertex(mat, -w, h, 0.0F).setColor(r, g, b, alpha).setUv(0.0F, vShift)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);

        // 2. Crisp fullbright diegetic lore text floating 0.015 blocks in front of the hologram field
        double distSq = Minecraft.getInstance().player != null
                ? Minecraft.getInstance().player.distanceToSqr(be.getBlockPos().getCenter())
                : 0.0;
        if (distSq < 42.0 * 42.0) {
            poseStack.pushPose();
            poseStack.translate(0.0D, 0.24D, 0.015D);
            float scale = 0.0052F;
            poseStack.scale(scale, -scale, scale);

            int textColor = 0xFF000000 | rgb;
            int bodyColor = 0xFFE8F4FF;

            drawCentered(entry.header(), 0, textColor, poseStack, bufferSource);
            drawCentered("──────────────", 13, textColor, poseStack, bufferSource);
            drawCentered(entry.line1(), 30, bodyColor, poseStack, bufferSource);
            drawCentered(entry.line2(), 46, bodyColor, poseStack, bufferSource);
            drawCentered("[CLIQUE PARA LER]", 68, textColor, poseStack, bufferSource);

            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void drawCentered(String text, float y, int color, PoseStack poseStack, MultiBufferSource bufferSource) {
        float x = -this.font.width(text) / 2.0F;
        this.font.drawInBatch(text, x, y, color, false, poseStack.last().pose(), bufferSource,
                Font.DisplayMode.NORMAL, 0x33000000, LightTexture.FULL_BRIGHT);
    }

    @Override
    public int getViewDistance() {
        return 72;
    }

    @Override
    public boolean shouldRender(HologramWallBlockEntity be, net.minecraft.world.phys.Vec3 camPos) {
        return be.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) <= 72.0 * 72.0;
    }
}
