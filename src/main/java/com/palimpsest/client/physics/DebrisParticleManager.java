package com.palimpsest.client.physics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.network.DebrisBurstPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Object-Pooled 3D Block Mesh Fragmentation Engine (Physics Mod / HBM Style).
 * Shatters GBE-excavated & explosion-blasted megastructure blocks into spinning 3D textured chunks
 * sampling the real original block's TextureAtlasSprite, with gravity, bounce, and single-pass batched rendering.
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class DebrisParticleManager {

    private static final int POOL_SIZE = 768;
    private static final DebrisChunk[] POOL = new DebrisChunk[POOL_SIZE];
    private static int cursor = 0;
    private static final Random RAND = new Random(902089L);

    static {
        for (int i = 0; i < POOL_SIZE; i++) POOL[i] = new DebrisChunk();
    }

    private DebrisParticleManager() {}

    public static void spawnDebrisBurst(DebrisBurstPayload p) {
        Minecraft mc = Minecraft.getInstance();
        int count = p.blockStateIds().length;
        int chunksPerBlock = count > 24 ? 2 : 3;

        for (int i = 0; i < count; i++) {
            int bx = p.packedCoords()[i * 3];
            int by = p.packedCoords()[i * 3 + 1];
            int bz = p.packedCoords()[i * 3 + 2];
            BlockState state = Block.stateById(p.blockStateIds()[i]);
            TextureAtlasSprite sprite = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(state);

            double dx = (bx + 0.5) - p.originX();
            double dy = (by + 0.5) - p.originY();
            double dz = (bz + 0.5) - p.originZ();
            double dist = Math.max(0.5, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double nx = dx / dist, ny = dy / dist, nz = dz / dist;

            for (int c = 0; c < chunksPerBlock; c++) {
                DebrisChunk chunk = POOL[cursor];
                cursor = (cursor + 1) % POOL_SIZE;

                chunk.active = true;
                chunk.x = chunk.prevX = bx + 0.2 + RAND.nextDouble() * 0.6;
                chunk.y = chunk.prevY = by + 0.2 + RAND.nextDouble() * 0.6;
                chunk.z = chunk.prevZ = bz + 0.2 + RAND.nextDouble() * 0.6;

                double force = p.blastForce() * (0.45 + RAND.nextDouble() * 0.75);
                chunk.vx = nx * force + (RAND.nextDouble() - 0.5) * 0.35;
                chunk.vy = ny * force * 0.6 + 0.16 + RAND.nextDouble() * 0.28;
                chunk.vz = nz * force + (RAND.nextDouble() - 0.5) * 0.35;

                chunk.rx = chunk.prevRx = RAND.nextFloat() * 360.0F;
                chunk.ry = chunk.prevRy = RAND.nextFloat() * 360.0F;
                chunk.rz = chunk.prevRz = RAND.nextFloat() * 360.0F;
                chunk.vrx = (RAND.nextFloat() - 0.5F) * 34.0F;
                chunk.vry = (RAND.nextFloat() - 0.5F) * 34.0F;
                chunk.vrz = (RAND.nextFloat() - 0.5F) * 34.0F;

                chunk.hx = 0.08F + RAND.nextFloat() * 0.11F;
                chunk.hy = 0.07F + RAND.nextFloat() * 0.10F;
                chunk.hz = 0.08F + RAND.nextFloat() * 0.11F;

                float uSpan = (sprite.getU1() - sprite.getU0()) * 0.45F;
                float vSpan = (sprite.getV1() - sprite.getV0()) * 0.45F;
                chunk.u0 = sprite.getU0() + RAND.nextFloat() * uSpan;
                chunk.v0 = sprite.getV0() + RAND.nextFloat() * vSpan;
                chunk.u1 = chunk.u0 + uSpan;
                chunk.v1 = chunk.v0 + vSpan;

                chunk.age = 0;
                chunk.maxAge = 55 + RAND.nextInt(45);
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) return;

        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < POOL_SIZE; i++) {
            DebrisChunk c = POOL[i];
            if (!c.active) continue;
            if (++c.age >= c.maxAge) {
                c.active = false;
                continue;
            }

            c.prevX = c.x; c.prevY = c.y; c.prevZ = c.z;
            c.prevRx = c.rx; c.prevRy = c.ry; c.prevRz = c.rz;

            c.vy -= 0.048;
            c.vx *= 0.98;
            c.vz *= 0.98;

            double nx = c.x + c.vx;
            if (level.getBlockState(mpos.set(Mth.floor(nx), Mth.floor(c.y), Mth.floor(c.z))).blocksMotion()) {
                c.vx = -c.vx * 0.45;
            } else {
                c.x = nx;
            }

            double nz = c.z + c.vz;
            if (level.getBlockState(mpos.set(Mth.floor(c.x), Mth.floor(c.y), Mth.floor(nz))).blocksMotion()) {
                c.vz = -c.vz * 0.45;
            } else {
                c.z = nz;
            }

            double ny = c.y + c.vy;
            if (level.getBlockState(mpos.set(Mth.floor(c.x), Mth.floor(ny - c.hy), Mth.floor(c.z))).blocksMotion()) {
                c.vy = (c.vy < -0.08) ? -c.vy * 0.42 : 0.0;
                c.vx *= 0.74;
                c.vz *= 0.74;
                c.vrx *= 0.68F;
                c.vry *= 0.68F;
                c.vrz *= 0.68F;
            } else {
                c.y = ny;
            }

            c.rx += c.vrx;
            c.ry += c.vry;
            c.rz += c.vrz;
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
        VertexConsumer vc = buffers.getBuffer(RenderType.cutoutMipped());
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        boolean drewAny = false;
        for (int i = 0; i < POOL_SIZE; i++) {
            DebrisChunk c = POOL[i];
            if (!c.active) continue;

            double rx = Mth.lerp(pt, c.prevX, c.x) - cam.x;
            double ry = Mth.lerp(pt, c.prevY, c.y) - cam.y;
            double rz = Mth.lerp(pt, c.prevZ, c.z) - cam.z;
            if (rx * rx + ry * ry + rz * rz > 110.0 * 110.0) continue;

            float scale = (c.age > c.maxAge - 14) ? Math.max(0.05F, (c.maxAge - c.age) / 14.0F) : 1.0F;
            int light = LevelRenderer.getLightColor(level, mpos.set(Mth.floor(c.x), Mth.floor(c.y), Mth.floor(c.z)));

            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, c.prevRx, c.rx)));
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, c.prevRy, c.ry)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, c.prevRz, c.rz)));
            poseStack.scale(scale, scale, scale);

            drawChunk(poseStack.last().pose(), vc, c.hx, c.hy, c.hz, c.u0, c.v0, c.u1, c.v1, light);
            poseStack.popPose();
            drewAny = true;
        }
        if (drewAny) {
            buffers.endBatch(RenderType.cutoutMipped());
        }
    }

    private static void drawChunk(Matrix4f m, VertexConsumer vc, float hx, float hy, float hz,
                                  float u0, float v0, float u1, float v1, int light) {
        q(vc, m, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz, u0, v0, u1, v1, light, 0, 0, 1);
        q(vc, m, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz, u0, v0, u1, v1, light, 0, 0, -1);
        q(vc, m, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, u0, v0, u1, v1, light, -1, 0, 0);
        q(vc, m, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, u0, v0, u1, v1, light, 1, 0, 0);
        q(vc, m, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz, u0, v0, u1, v1, light, 0, 1, 0);
        q(vc, m, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz, u0, v0, u1, v1, light, 0, -1, 0);
    }

    private static void q(VertexConsumer vc, Matrix4f m,
                          float x0, float y0, float z0, float x1, float y1, float z1,
                          float x2, float y2, float z2, float x3, float y3, float z3,
                          float u0, float v0, float u1, float v1, int light,
                          float nx, float ny, float nz) {
        vc.addVertex(m, x0, y0, z0).setColor(235, 235, 240, 255).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(235, 235, 240, 255).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(235, 235, 240, 255).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(235, 235, 240, 255).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }

    private static final class DebrisChunk {
        boolean active;
        double x, y, z, prevX, prevY, prevZ;
        double vx, vy, vz;
        float rx, ry, rz, prevRx, prevRy, prevRz;
        float vrx, vry, vrz;
        float hx, hy, hz;
        float u0, v0, u1, v1;
        int age, maxAge;
    }
}
