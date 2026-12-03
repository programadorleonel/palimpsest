package com.palimpsest.client.renderer;

import com.palimpsest.entity.SafeguardExarchBoss;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

/**
 * Real-Time IK & Procedural Telegraph GeoModel for SafeguardExarchBoss!
 * Drives all 6 multi-jointed arachnid legs (coxa, femur, tibia) directly from ArachnidIkSolver
 * and splits open chest_plate_l / chest_plate_r to reveal exposed_core during its laser telegraph!
 */
public class SafeguardExarchModel extends PalimpsestEntityModel<SafeguardExarchBoss> {

    private static final String[] LEG_PREFIXES = {
            "leg_r1", "leg_r2", "leg_r3",
            "leg_l1", "leg_l2", "leg_l3"
    };

    public SafeguardExarchModel() {
        super("safeguard_exarch", "safeguard_exarch");
    }

    @Override
    public void setCustomAnimations(SafeguardExarchBoss entity, long instanceId, AnimationState<SafeguardExarchBoss> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);

        // 1. Apply Real-Time Analytical 2-Bone IK onto all 6 biomechanical legs!
        for (int i = 0; i < LEG_PREFIXES.length; i++) {
            String pref = LEG_PREFIXES[i];
            float sideSign = (i < 3) ? 1.0F : -1.0F;
            GeoBone coxa = getAnimationProcessor().getBone(pref + "_coxa");
            GeoBone femur = getAnimationProcessor().getBone(pref + "_femur");
            GeoBone tibia = getAnimationProcessor().getBone(pref + "_tibia");

            if (coxa != null) {
                coxa.setRotY(entity.ikSolver.coxaYaw[i]);
            }
            if (femur != null) {
                femur.setRotZ(entity.ikSolver.femurPitch[i] * sideSign * 0.65F);
            }
            if (tibia != null) {
                tibia.setRotZ(entity.ikSolver.tibiaPitch[i] * sideSign * 0.55F);
            }
        }

        // 2. Procedural Thoracic Armor Split exposing glowing weakpoint core during charge/sweep!
        float open = entity.getClientCoreOpen();
        GeoBone plateL = getAnimationProcessor().getBone("chest_plate_l");
        GeoBone plateR = getAnimationProcessor().getBone("chest_plate_r");
        GeoBone core = getAnimationProcessor().getBone("exposed_core");
        if (plateL != null) {
            plateL.setRotY(-open * 1.15F);
            plateL.setPosX(open * 3.2F);
        }
        if (plateR != null) {
            plateR.setRotY(open * 1.15F);
            plateR.setPosX(-open * 3.2F);
        }
        if (core != null) {
            float pulse = 1.0F + open * (0.35F + 0.15F * (float) Math.sin(entity.tickCount * 0.55));
            core.setScaleX(pulse);
            core.setScaleY(pulse);
            core.setScaleZ(pulse);
        }
    }
}
