package com.palimpsest.client.ui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.quest.PalimpsestQuests;
import com.palimpsest.worldgen.PalimpsestBiomes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Projects the active Mission's exact 3D world coordinates onto the player's HUD vision (with off-screen
 * edge clamping + distance + elevation arrows + objective label) AND renders a vertical translucent 3D
 * Mission Beacon Pillar in-world at the objective coordinates!
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class QuestWaypointRenderer {

    private static final ResourceLocation BEAM_TEX =
            ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/vfx/energy_beam.png");

    private static final Matrix4f LAST_MV = new Matrix4f();
    private static final Matrix4f LAST_PROJ = new Matrix4f();
    private static Vec3 lastCamPos = Vec3.ZERO;
    private static boolean hasMatrix = false;

    private QuestWaypointRenderer() {}

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        LAST_MV.set(event.getModelViewMatrix());
        LAST_PROJ.set(event.getProjectionMatrix());
        lastCamPos = event.getCamera().getPosition();
        hasMatrix = true;

        if (!PalimpsestBiomes.isInPalimpsest(mc.level)) return;

        // Render subtle vertical 3D glowing mission beacon pillar at the active quest destination (epoch-adjusted!)
        double epochOffset = ClientPalimpsestState.activeEpoch * (double) com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN;
        double tx = ClientPalimpsestState.questTargetX + 0.5 - lastCamPos.x;
        double ty = (ClientPalimpsestState.questTargetY - epochOffset) - lastCamPos.y;
        double tz = ClientPalimpsestState.questTargetZ + 0.5 - lastCamPos.z;
        double horizDistSq = tx * tx + tz * tz;
        if (horizDistSq > 520.0 * 520.0 || horizDistSq < 1.5) return;

        PoseStack ps = event.getPoseStack();
        Matrix4f m = ps.last().pose();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.beaconBeam(BEAM_TEX, true));

        float r = 0.28F + (float) Math.sqrt(horizDistSq) * 0.004F;
        float topY = (float) (ty + 140.0);
        float botY = (float) (ty - 24.0);
        float vShift = -(mc.level.getGameTime() % 60) * 0.08F;

        int sides = 6;
        for (int s = 0; s < sides; s++) {
            double a0 = (s / (double) sides) * Math.PI * 2.0;
            double a1 = ((s + 1) / (double) sides) * Math.PI * 2.0;
            float x0 = (float) (tx + Math.cos(a0) * r);
            float z0 = (float) (tz + Math.sin(a0) * r);
            float x1 = (float) (tx + Math.cos(a1) * r);
            float z1 = (float) (tz + Math.sin(a1) * r);

            vc.addVertex(m, x0, botY, z0).setColor(92, 232, 255, 135).setUv(0, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x1, botY, z1).setColor(92, 232, 255, 135).setUv(1, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x1, topY, z1).setColor(200, 169, 110, 28).setUv(1, 6.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x0, topY, z0).setColor(200, 169, 110, 28).setUv(0, 6.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
        buffers.endBatch(RenderType.beaconBeam(BEAM_TEX, true));
    }

    public static void renderScreenWaypoint(GuiGraphics g, Minecraft mc, int sw, int sh) {
        if (!hasMatrix || mc.player == null || mc.level == null) return;
        if (!PalimpsestBiomes.isInPalimpsest(mc.level)) return;

        PalimpsestQuests.QuestDef q = PalimpsestQuests.byId(ClientPalimpsestState.activeQuestId);
        double epochOffset = ClientPalimpsestState.activeEpoch * (double) com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN;
        double tx = ClientPalimpsestState.questTargetX + 0.5;
        double ty = (ClientPalimpsestState.questTargetY - epochOffset) + 2.4;
        double tz = ClientPalimpsestState.questTargetZ + 0.5;

        double dist = mc.player.position().distanceTo(new Vec3(tx, ty, tz));
        int distInt = (int) Math.round(dist);
        double dy = ty - mc.player.getEyeY();
        String yLabel = ClientPalimpsestState.questTargetY >= 0
                ? ("Y=+" + ClientPalimpsestState.questTargetY)
                : ("Y=" + ClientPalimpsestState.questTargetY);
        String elev = dy > 10.0 ? (" ▲ " + yLabel) : (dy < -10.0 ? (" ▼ " + yLabel) : (" " + yLabel));

        // Project 3D target -> Clip Space -> Screen Space
        Vector4f clip = new Vector4f((float) (tx - lastCamPos.x), (float) (ty - lastCamPos.y), (float) (tz - lastCamPos.z), 1.0F);
        LAST_MV.transform(clip);
        LAST_PROJ.transform(clip);

        boolean behind = clip.w <= 0.001F;
        float invW = 1.0F / Math.max(0.001F, Math.abs(clip.w));
        float ndcX = clip.x * invW;
        float ndcY = clip.y * invW;
        if (behind) {
            ndcX = -ndcX;
            ndcY = -ndcY;
            // Push cleanly to screen perimeter when behind the player
            float maxAbs = Math.max(Math.abs(ndcX), Math.abs(ndcY));
            if (maxAbs < 0.001F) { ndcX = 0; ndcY = -1.0F; } else { ndcX /= maxAbs; ndcY /= maxAbs; }
        }

        float rawX = (ndcX * 0.5F + 0.5F) * sw;
        float rawY = (0.5F - ndcY * 0.5F) * sh;

        boolean offScreen = behind || rawX < 36 || rawX > sw - 36 || rawY < 32 || rawY > sh - 46;
        int sx = Mth.clamp(Math.round(rawX), 36, sw - 36);
        int sy = Mth.clamp(Math.round(rawY), 32, sh - 46);

        // Pulsing cybernetic reticle brackets + diamond icon
        float pulse = 0.65F + 0.35F * (float) Math.sin((mc.level.getGameTime()) * 0.18);
        int cyan = ((int) (pulse * 255) << 24) | 0x005CE6FF;
        int gold = 0xFFE8C872;
        int bg = 0xAA060608;

        // Diamond marker box
        g.fill(sx - 6, sy - 6, sx + 6, sy + 6, bg);
        g.fill(sx - 6, sy - 6, sx + 6, sy - 5, cyan);
        g.fill(sx - 6, sy + 5, sx + 6, sy + 6, cyan);
        g.fill(sx - 6, sy - 6, sx - 5, sy + 6, cyan);
        g.fill(sx + 5, sy - 6, sx + 6, sy + 6, cyan);
        g.fill(sx - 2, sy - 2, sx + 2, sy + 2, gold);

        String tag = (offScreen ? "» " : "") + q.code() + " [" + distInt + "m" + elev + "]";
        int tw = mc.font.width(tag);
        g.fill(sx - tw / 2 - 4, sy + 9, sx + tw / 2 + 4, sy + 20, bg);
        g.drawCenteredString(mc.font, tag, sx, sy + 11, gold);

        // Show objective subtitle right below marker when looking toward the waypoint!
        double centerDist = Math.hypot(sx - sw * 0.5, sy - sh * 0.5);
        if (!offScreen && centerDist < 120.0) {
            String title = q.title();
            int mw = mc.font.width(title);
            g.fill(sx - mw / 2 - 4, sy - 19, sx + mw / 2 + 4, sy - 8, bg);
            g.drawCenteredString(mc.font, title, sx, sy - 17, 0xFF5CE6FF);
        }
    }
}
