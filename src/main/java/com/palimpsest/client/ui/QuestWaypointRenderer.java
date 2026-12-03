package com.palimpsest.client.ui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.quest.PalimpsestQuests;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.SafeZoneRegistry;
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
 * Projects active Mission 3D coordinates AND all Player-Built Safe Zone Bases onto the HUD viewport,
 * AND renders glowing 3D Mission Beacons + 3D Holographic Safe Zone Perimeter Demarcation Rings in-world!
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

        PoseStack ps = event.getPoseStack();
        Matrix4f m = ps.last().pose();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.beaconBeam(BEAM_TEX, true));
        float vShift = -(mc.level.getGameTime() % 60) * 0.08F;
        boolean drewAny = false;

        // 1. Mission Beacon Pillar
        double epochOffset = ClientPalimpsestState.activeEpoch * (double) com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN;
        double tx = ClientPalimpsestState.questTargetX + 0.5 - lastCamPos.x;
        double ty = (ClientPalimpsestState.questTargetY - epochOffset) - lastCamPos.y;
        double tz = ClientPalimpsestState.questTargetZ + 0.5 - lastCamPos.z;
        double horizDistSq = tx * tx + tz * tz;
        if (horizDistSq <= 520.0 * 520.0 && horizDistSq >= 1.5) {
            float r = 0.28F + (float) Math.sqrt(horizDistSq) * 0.004F;
            drawVerticalCylinder(vc, m, tx, tz, (float) (ty - 24.0), (float) (ty + 140.0), r, 6,
                    92, 232, 255, 135, 200, 169, 110, 28, vShift);
            drewAny = true;
        }

        // 2. v1.3.0 Player-Built Safe Zone 3D Holographic Perimeter Demarcation Rings & 4 Cardinal Laser Pylons!
        for (SafeZoneRegistry.PlayerSafeZone zone : SafeZoneRegistry.getPlayerSafeZoneEntries()) {
            if (!zone.showPerimeter()) continue;
            double bx = zone.pos().getX() + 0.5 - lastCamPos.x;
            double by = zone.pos().getY() + 0.2 - lastCamPos.y;
            double bz = zone.pos().getZ() + 0.5 - lastCamPos.z;
            double dSq = bx * bx + by * by + bz * bz;
            if (dSq > 260.0 * 260.0) continue;

            // Central soft cyan sky beacon over the base dome
            drawVerticalCylinder(vc, m, bx, bz, (float) by, (float) (by + 48.0), 0.16F, 4,
                    80, 245, 255, 110, 80, 245, 255, 12, vShift);

            // Translucent circular 3D holographic perimeter band at exact Safe Zone radius (14m / 20m / 28m)!
            float rad = (float) zone.radius();
            int segs = 24;
            float ringBot = (float) by;
            float ringTop = (float) (by + 2.6F);
            for (int s = 0; s < segs; s++) {
                double a0 = (s / (double) segs) * Math.PI * 2.0;
                double a1 = ((s + 1) / (double) segs) * Math.PI * 2.0;
                float x0 = (float) (bx + Math.cos(a0) * rad);
                float z0 = (float) (bz + Math.sin(a0) * rad);
                float x1 = (float) (bx + Math.cos(a1) * rad);
                float z1 = (float) (bz + Math.sin(a1) * rad);

                // Outer face
                vc.addVertex(m, x0, ringBot, z0).setColor(72, 238, 255, 105).setUv(0, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x1, ringBot, z1).setColor(72, 238, 255, 105).setUv(1, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x1, ringTop, z1).setColor(72, 238, 255, 16).setUv(1, 1.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x0, ringTop, z0).setColor(72, 238, 255, 16).setUv(0, 1.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                // Inner face so perimeter is visible both from inside AND outside your base!
                vc.addVertex(m, x1, ringBot, z1).setColor(72, 238, 255, 90).setUv(1, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x0, ringBot, z0).setColor(72, 238, 255, 90).setUv(0, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x0, ringTop, z0).setColor(72, 238, 255, 14).setUv(0, 1.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(m, x1, ringTop, z1).setColor(72, 238, 255, 14).setUv(1, 1.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            }

            // 4 Cardinal Corner Holographic Demarcation Columns (N, S, E, W)
            for (int c = 0; c < 4; c++) {
                double ang = c * Math.PI * 0.5;
                double cx = bx + Math.cos(ang) * rad;
                double cz = bz + Math.sin(ang) * rad;
                drawVerticalCylinder(vc, m, cx, cz, (float) by, (float) (by + 11.0), 0.11F, 4,
                        92, 245, 255, 150, 92, 245, 255, 18, vShift);
            }
            drewAny = true;
        }

        if (drewAny) {
            buffers.endBatch(RenderType.beaconBeam(BEAM_TEX, true));
        }
    }

    private static void drawVerticalCylinder(VertexConsumer vc, Matrix4f m, double cx, double cz,
                                             float botY, float topY, float r, int sides,
                                             int br, int bg, int bb, int ba,
                                             int tr, int tg, int tb, int ta, float vShift) {
        for (int s = 0; s < sides; s++) {
            double a0 = (s / (double) sides) * Math.PI * 2.0;
            double a1 = ((s + 1) / (double) sides) * Math.PI * 2.0;
            float x0 = (float) (cx + Math.cos(a0) * r);
            float z0 = (float) (cz + Math.sin(a0) * r);
            float x1 = (float) (cx + Math.cos(a1) * r);
            float z1 = (float) (cz + Math.sin(a1) * r);

            vc.addVertex(m, x0, botY, z0).setColor(br, bg, bb, ba).setUv(0, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x1, botY, z1).setColor(br, bg, bb, ba).setUv(1, vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x1, topY, z1).setColor(tr, tg, tb, ta).setUv(1, 6.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x0, topY, z0).setColor(tr, tg, tb, ta).setUv(0, 6.0F + vShift).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    public static void renderScreenWaypoint(GuiGraphics g, Minecraft mc, int sw, int sh) {
        if (!hasMatrix || mc.player == null || mc.level == null) return;
        if (!PalimpsestBiomes.isInPalimpsest(mc.level)) return;

        // 1. Active Mission Waypoint (Gold)
        PalimpsestQuests.QuestDef q = PalimpsestQuests.byId(ClientPalimpsestState.activeQuestId);
        double epochOffset = ClientPalimpsestState.activeEpoch * (double) com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN;
        renderMarker(g, mc, sw, sh,
                ClientPalimpsestState.questTargetX + 0.5,
                (ClientPalimpsestState.questTargetY - epochOffset) + 2.4,
                ClientPalimpsestState.questTargetZ + 0.5,
                ClientPalimpsestState.questTargetY,
                q.code(), q.title(), 0xFF5CE6FF, 0xFFE8C872, true);

        // 2. v1.3.0 All Player-Built Safe Zone Bases (Cyan 3D HUD Beacons!)
        for (SafeZoneRegistry.PlayerSafeZone zone : SafeZoneRegistry.getPlayerSafeZoneEntries()) {
            double bx = zone.pos().getX() + 0.5;
            double by = zone.pos().getY() + 2.2;
            double bz = zone.pos().getZ() + 0.5;
            double dist = mc.player.position().distanceTo(new Vec3(bx, by, bz));
            if (dist < 10.0) continue; // Already standing right on top of your dome
            renderMarker(g, mc, sw, sh, bx, by, bz, zone.pos().getY(),
                    "◈ " + zone.name().toUpperCase(),
                    "ZONA SEGURA (R=" + zone.radius() + "m)",
                    0xFF56FF9A, 0xFF5CE6FF, false);
        }
    }

    private static void renderMarker(GuiGraphics g, Minecraft mc, int sw, int sh,
                                     double tx, double ty, double tz, int displayY,
                                     String code, String subtitle, int borderCol, int textCol, boolean clampToEdge) {
        double dist = mc.player.position().distanceTo(new Vec3(tx, ty, tz));
        int distInt = (int) Math.round(dist);
        double dy = ty - mc.player.getEyeY();
        String yLabel = displayY >= 0 ? ("Y=+" + displayY) : ("Y=" + displayY);
        String elev = dy > 10.0 ? (" ▲ " + yLabel) : (dy < -10.0 ? (" ▼ " + yLabel) : (" " + yLabel));

        Vector4f clip = new Vector4f((float) (tx - lastCamPos.x), (float) (ty - lastCamPos.y), (float) (tz - lastCamPos.z), 1.0F);
        LAST_MV.transform(clip);
        LAST_PROJ.transform(clip);

        boolean behind = clip.w <= 0.001F;
        if (behind && !clampToEdge) return;

        float invW = 1.0F / Math.max(0.001F, Math.abs(clip.w));
        float ndcX = clip.x * invW;
        float ndcY = clip.y * invW;
        if (behind) {
            ndcX = -ndcX;
            ndcY = -ndcY;
            float maxAbs = Math.max(Math.abs(ndcX), Math.abs(ndcY));
            if (maxAbs < 0.001F) { ndcX = 0; ndcY = -1.0F; } else { ndcX /= maxAbs; ndcY /= maxAbs; }
        }

        float rawX = (ndcX * 0.5F + 0.5F) * sw;
        float rawY = (0.5F - ndcY * 0.5F) * sh;

        boolean offScreen = behind || rawX < 36 || rawX > sw - 36 || rawY < 32 || rawY > sh - 46;
        if (offScreen && !clampToEdge) return;

        int sx = Mth.clamp(Math.round(rawX), 36, sw - 36);
        int sy = Mth.clamp(Math.round(rawY), 32, sh - 46);

        float pulse = 0.65F + 0.35F * (float) Math.sin((mc.level.getGameTime()) * 0.18);
        int rim = ((int) (pulse * 255) << 24) | (borderCol & 0x00FFFFFF);
        int bg = 0xAA060608;

        g.fill(sx - 5, sy - 5, sx + 5, sy + 5, bg);
        g.fill(sx - 5, sy - 5, sx + 5, sy - 4, rim);
        g.fill(sx - 5, sy + 4, sx + 5, sy + 5, rim);
        g.fill(sx - 5, sy - 5, sx - 4, sy + 5, rim);
        g.fill(sx + 4, sy - 5, sx + 5, sy + 5, rim);
        g.fill(sx - 2, sy - 2, sx + 2, sy + 2, textCol);

        String tag = (offScreen ? "» " : "") + code + " [" + distInt + "m" + elev + "]";
        int tw = mc.font.width(tag);
        g.fill(sx - tw / 2 - 4, sy + 8, sx + tw / 2 + 4, sy + 19, bg);
        g.drawCenteredString(mc.font, tag, sx, sy + 10, textCol);

        double centerDist = Math.hypot(sx - sw * 0.5, sy - sh * 0.5);
        if (!offScreen && centerDist < 120.0 && subtitle != null && !subtitle.isEmpty()) {
            int mw = mc.font.width(subtitle);
            g.fill(sx - mw / 2 - 4, sy - 18, sx + mw / 2 + 4, sy - 7, bg);
            g.drawCenteredString(mc.font, subtitle, sx, sy - 16, borderCol);
        }
    }
}
