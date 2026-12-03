package com.palimpsest.entity.ik;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Real-time 6-Leg Analytical Two-Bone Inverse Kinematics (IK) Solver for Biomechanical Arachnid Safeguards.
 *  - Evaluates surrounding floors, ledges, and adjacent vertical megastructure columns to plant each claw
 *    onto real world geometry!
 *  - Uses alternating tripod gait ({0,2,4} vs {1,3,5}) with smooth parabolic swing-step arcs.
 *  - Solves exact Law-of-Cosines joint angles (coxaYaw, femurPitch, tibiaPitch) in radians for GeckoLib bones.
 */
public final class ArachnidIkSolver {

    public static final int LEG_COUNT = 6;
    private static final double FEMUR_LEN = 1.65;
    private static final double TIBIA_LEN = 2.05;

    // Rest offsets in entity-local space (x = left/right, z = front/back)
    private static final double[][] REST_OFFSETS = {
            {-2.3,  1.8}, // 0: right front  (leg_r1)
            {-2.6,  0.0}, // 1: right mid    (leg_r2)
            {-2.3, -1.8}, // 2: right rear   (leg_r3)
            { 2.3,  1.8}, // 3: left front   (leg_l1)
            { 2.6,  0.0}, // 4: left mid     (leg_l2)
            { 2.3, -1.8}, // 5: left rear    (leg_l3)
    };

    private final Vec3[] currentFoot = new Vec3[LEG_COUNT];
    private final Vec3[] startFoot = new Vec3[LEG_COUNT];
    private final Vec3[] targetFoot = new Vec3[LEG_COUNT];
    private final float[] stepProgress = new float[LEG_COUNT];
    private boolean initialized = false;

    // Solved per-leg joint rotations in radians
    public final float[] coxaYaw = new float[LEG_COUNT];
    public final float[] femurPitch = new float[LEG_COUNT];
    public final float[] tibiaPitch = new float[LEG_COUNT];

    public void tick(LivingEntity entity) {
        Level level = entity.level();
        float bodyYawRad = entity.yBodyRot * Mth.DEG_TO_RAD;
        double cosY = Math.cos(bodyYawRad);
        double sinY = Math.sin(bodyYawRad);
        Vec3 rootPos = entity.position().add(0, 1.85, 0);

        if (!initialized) {
            for (int i = 0; i < LEG_COUNT; i++) {
                Vec3 p = findFoothold(level, entity, rootPos, REST_OFFSETS[i][0], REST_OFFSETS[i][1], cosY, sinY);
                currentFoot[i] = p;
                startFoot[i] = p;
                targetFoot[i] = p;
                stepProgress[i] = 1.0F;
            }
            initialized = true;
        }

        // Check tripod step groups so opposite legs always remain anchored
        boolean groupAStepping = stepProgress[0] < 1.0F || stepProgress[2] < 1.0F || stepProgress[4] < 1.0F;
        boolean groupBStepping = stepProgress[1] < 1.0F || stepProgress[3] < 1.0F || stepProgress[5] < 1.0F;

        for (int i = 0; i < LEG_COUNT; i++) {
            Vec3 ideal = findFoothold(level, entity, rootPos, REST_OFFSETS[i][0], REST_OFFSETS[i][1], cosY, sinY);
            if (stepProgress[i] < 1.0F) {
                stepProgress[i] = Math.min(1.0F, stepProgress[i] + 0.22F);
                float t = stepProgress[i];
                double arcY = Math.sin(t * Math.PI) * 0.72;
                currentFoot[i] = new Vec3(
                        Mth.lerp(t, startFoot[i].x, targetFoot[i].x),
                        Mth.lerp(t, startFoot[i].y, targetFoot[i].y) + arcY,
                        Mth.lerp(t, startFoot[i].z, targetFoot[i].z)
                );
            } else {
                double distSq = currentFoot[i].distanceToSqr(ideal);
                boolean inGroupA = (i == 0 || i == 2 || i == 4);
                boolean canStep = inGroupA ? !groupBStepping : !groupAStepping;
                if (distSq > 1.85 * 1.85 && (canStep || distSq > 4.2 * 4.2)) {
                    startFoot[i] = currentFoot[i];
                    targetFoot[i] = ideal;
                    stepProgress[i] = 0.0F;
                }
            }

            // Analytical 2-Bone IK Solution (Law of Cosines) in entity-local space
            Vec3 relWorld = currentFoot[i].subtract(rootPos);
            // Inverse rotate by body yaw into entity-local coordinates
            double lx = relWorld.x * cosY + relWorld.z * sinY;
            double lz = -relWorld.x * sinY + relWorld.z * cosY;
            double ly = relWorld.y;

            double sideSign = (i < 3) ? -1.0 : 1.0;
            double hipX = sideSign * 0.85;
            double hipZ = REST_OFFSETS[i][1] * 0.35;
            double dx = lx - hipX;
            double dz = lz - hipZ;

            double horizDist = Math.max(0.25, Math.sqrt(dx * dx + dz * dz));
            double totalDist = Mth.clamp(Math.sqrt(horizDist * horizDist + ly * ly), 0.45, FEMUR_LEN + TIBIA_LEN - 0.08);

            // Coxa yaw angle toward foothold
            double rawYaw = Math.atan2(dz, dx * sideSign);
            coxaYaw[i] = (float) Mth.clamp(rawYaw, -0.85, 0.85) * (float) sideSign;

            // Law of Cosines for Femur elevation & Tibia knee bend
            double cosFemurOffset = Mth.clamp(
                    (FEMUR_LEN * FEMUR_LEN + totalDist * totalDist - TIBIA_LEN * TIBIA_LEN) / (2.0 * FEMUR_LEN * totalDist),
                    -1.0, 1.0
            );
            double cosKnee = Mth.clamp(
                    (FEMUR_LEN * FEMUR_LEN + TIBIA_LEN * TIBIA_LEN - totalDist * totalDist) / (2.0 * FEMUR_LEN * TIBIA_LEN),
                    -1.0, 1.0
            );

            double elevAngle = Math.atan2(ly, horizDist);
            double femurAngle = elevAngle + Math.acos(cosFemurOffset);
            double tibiaAngle = -(Math.PI - Math.acos(cosKnee));

            femurPitch[i] = (float) Mth.clamp(femurAngle, -1.25, 1.35);
            tibiaPitch[i] = (float) Mth.clamp(tibiaAngle, -2.35, -0.25);
        }
    }

    /**
     * Probes vertical megastructure columns/walls FIRST when climbing or near walls,
     * otherwise scans downward/upward to anchor each claw cleanly onto real terrain blocks!
     */
    private static Vec3 findFoothold(Level level, LivingEntity entity, Vec3 root, double offX, double offZ, double cosY, double sinY) {
        double wx = root.x + offX * cosY - offZ * sinY;
        double wz = root.z + offX * sinY + offZ * cosY;
        int bx = Mth.floor(wx);
        int bz = Mth.floor(wz);
        int baseY = Mth.floor(entity.getY());
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();

        // Scan up to +3 blocks above (wall/ledge grip) down to -4 blocks below (abyssal edge reach)
        for (int dy = 3; dy >= -4; dy--) {
            mp.set(bx, baseY + dy, bz);
            if (level.getBlockState(mp).blocksMotion() && !level.getBlockState(mp.above()).blocksMotion()) {
                return new Vec3(wx, baseY + dy + 1.0, wz);
            }
        }
        return new Vec3(wx, entity.getY(), wz);
    }
}
