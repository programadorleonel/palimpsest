package com.palimpsest.client.physics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.network.RagdollDeathPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Object-Pooled Rigid-Body Ragdoll & Mob Dismemberment Engine.
 * Replaces dying PALIMPSEST enemies with individually simulated 3D limbs, torso, head, and armor plates
 * inheriting the exact last-hit impulse vector with AABB voxel terrain bounce & spin damping.
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class RagdollManager {

    private static final int POOL_SIZE = 256;
    private static final RigidPart[] POOL = new RigidPart[POOL_SIZE];
    private static int cursor = 0;
    private static final Random RAND = new Random(2089L);

    static {
        for (int i = 0; i < POOL_SIZE; i++) POOL[i] = new RigidPart();
    }

    private RagdollManager() {}

    public static void spawnDismemberment(RagdollDeathPayload p) {
        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/entity/" + p.entityTexKey() + ".png");
        float s = Math.max(0.65F, Math.min(2.2F, p.scale()));

        // Spawn 8 anatomically distinct rigid parts: head, upper torso, pelvis, 2 arms, 2 legs, armor shard
        float[][] parts = {
                {0.0F, 1.55F, 0.0F, 0.22F, 0.22F, 0.22F},  // head
                {0.0F, 1.05F, 0.0F, 0.28F, 0.34F, 0.18F},  // chest/torso
                {0.0F, 0.62F, 0.0F, 0.24F, 0.16F, 0.17F},  // pelvis
                {-0.38F, 1.10F, 0.0F, 0.13F, 0.34F, 0.13F}, // right arm
                {0.38F, 1.10F, 0.0F, 0.13F, 0.34F, 0.13F},  // left arm
                {-0.18F, 0.34F, 0.0F, 0.14F, 0.36F, 0.14F}, // right leg
                {0.18F, 0.34F, 0.0F, 0.14F, 0.36F, 0.14F},  // left leg
                {0.0F, 1.25F, 0.24F, 0.22F, 0.24F, 0.08F},  // dorsal armor plate
        };

        for (float[] spec : parts) {
            RigidPart part = POOL[cursor];
            cursor = (cursor + 1) % POOL_SIZE;

            part.active = true;
            part.texture = tex;
            part.x = part.prevX = p.x() + spec[0] * s;
            part.y = part.prevY = p.y() + spec[1] * s;
            part.z = part.prevZ = p.z() + spec[2] * s;

            double spread = 0.28 + RAND.nextDouble() * 0.22;
            part.vx = p.impX() * (0.75 + RAND.nextDouble() * 0.5) + (RAND.nextDouble() - 0.5) * spread;
            part.vy = Math.max(0.18, p.impY() * 0.7 + 0.20 + RAND.nextDouble() * 0.26);
            part.vz = p.impZ() * (0.75 + RAND.nextDouble() * 0.5) + (RAND.nextDouble() - 0.5) * spread;

            part.rx = part.prevRx = RAND.nextFloat() * 360.0F;
            part.ry = part.prevRy = RAND.nextFloat() * 360.0F;
            part.rz = part.prevRz = RAND.nextFloat() * 360.0F;
            part.vrx = (RAND.nextFloat() - 0.5F) * 28.0F;
            part.vry = (RAND.nextFloat() - 0.5F) * 24.0F;
            part.vrz = (RAND.nextFloat() - 0.5F) * 28.0F;

            part.hx = spec[3] * s;
            part.hy = spec[4] * s;
            part.hz = spec[5] * s;
            part.age = 0;
            part.maxAge = 90 + RAND.nextInt(50);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) return;

        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < POOL_SIZE; i++) {
            RigidPart p = POOL[i];
            if (!p.active) continue;

            if (++p.age >= p.maxAge) {
                p.active = false;
                continue;
            }

            p.prevX = p.x; p.prevY = p.y; p.prevZ = p.z;
            p.prevRx = p.rx; p.prevRy = p.ry; p.prevRz = p.rz;

            p.vy -= 0.052; // gravity
            p.vx *= 0.985;
            p.vz *= 0.985;

            // Voxel AABB collision & elastic bounce on each axis
            double nx = p.x + p.vx;
            mpos.set(Mth.floor(nx), Mth.floor(p.y), Mth.floor(p.z));
            if (level.getBlockState(mpos).blocksMotion()) {
                p.vx = -p.vx * 0.42;
                p.vrx *= 0.65F;
            } else {
                p.x = nx;
            }

            double nz = p.z + p.vz;
            mpos.set(Mth.floor(p.x), Mth.floor(p.y), Mth.floor(nz));
            if (level.getBlockState(mpos).blocksMotion()) {
                p.vz = -p.vz * 0.42;
                p.vrz *= 0.65F;
            } else {
                p.z = nz;
            }

            double ny = p.y + p.vy;
            mpos.set(Mth.floor(p.x), Mth.floor(ny - p.hy * 0.5), Mth.floor(p.z));
            if (level.getBlockState(mpos).blocksMotion()) {
                if (p.vy < -0.09) {
                    p.vy = -p.vy * 0.38;
                } else {
                    p.vy = 0.0;
                }
                p.vx *= 0.72;
                p.vz *= 0.72;
                p.vrx *= 0.70F;
                p.vry *= 0.70F;
                p.vrz *= 0.70F;
            } else {
                p.y = ny;
            }

            p.rx += p.vrx;
            p.ry += p.vry;
            p.rz += p.vrz;
        }
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < POOL_SIZE; i++) {
            RigidPart p = POOL[i];
            if (!p.active || p.texture == null) continue;

            double rx = Mth.lerp(pt, p.prevX, p.x) - cam.x;
            double ry = Mth.lerp(pt, p.prevY, p.y) - cam.y;
            double rz = Mth.lerp(pt, p.prevZ, p.z) - cam.z;
            if (rx * rx + ry * ry + rz * rz > 96.0 * 96.0) continue;

            float fade = (p.age > p.maxAge - 20) ? Math.max(0.0F, (p.maxAge - p.age) / 20.0F) : 1.0F;
            int alpha = (int) (fade * 255.0F);
            int light = LevelRenderer.getLightColor(level, mpos.set(Mth.floor(p.x), Mth.floor(p.y), Mth.floor(p.z)));

            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, p.prevRx, p.rx)));
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, p.prevRy, p.ry)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, p.prevRz, p.rz)));
            poseStack.scale(fade, fade, fade);

            VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(p.texture));
            drawTexturedBox(poseStack.last().pose(), vc, p.hx, p.hy, p.hz, alpha, light);
            poseStack.popPose();
        }
        buffers.endBatch();
    }

    private static void drawTexturedBox(Matrix4f m, VertexConsumer vc, float hx, float hy, float hz, int a, int light) {
        quad(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, 0, 0, 0.5F, 0.5F, a, light, 0, 0, 1);
        quad(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, 0, 0, 0.5F, 0.5F, a, light, 0, 0, -1);
        quad(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, 0, 0.25F, 0.5F, 0.75F, a, light, -1, 0, 0);
        quad(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, 0, 0.25F, 0.5F, 0.75F, a, light, 1, 0, 0);
        quad(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, 0.45F, 0, 0.9F, 0.3F, a, light, 0, 1, 0);
        quad(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, 0, 0.5F, 0.5F, 1.0F, a, light, 0, -1, 0);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             int a, int light, float nx, float ny, float nz) {
        vc.addVertex(m, x0, y0, z0).setColor(255, 255, 255, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(255, 255, 255, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(255, 255, 255, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(255, 255, 255, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }

    private static final class RigidPart {
        boolean active;
        ResourceLocation texture;
        double x, y, z, prevX, prevY, prevZ;
        double vx, vy, vz;
        float rx, ry, rz, prevRx, prevRy, prevRz;
        float vrx, vry, vrz;
        float hx, hy, hz;
        int age, maxAge;
    }
}
