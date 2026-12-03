package com.palimpsest.mixin;

import com.palimpsest.client.weapon.FirstPersonWeaponState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Procedural Killy / Player Kinematics & Third-Person Weapon Aiming Mixin:
 *  - Independent torso yaw twist toward look vector
 *  - Velocity-coupled arm/body inertia
 *  - True 3rd-person two-handed tactical aiming pose + recoil lift when wielding PALIMPSEST weapons!
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {

    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void palimpsest$applyProceduralPose(
            T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci
    ) {
        if (!(entity instanceof Player player)) return;

        // Subtle procedural torso twist following head yaw + velocity forward lean
        float headYawRad = netHeadYaw * Mth.DEG_TO_RAD;
        float headPitchRad = headPitch * Mth.DEG_TO_RAD;
        double speed = player.getDeltaMovement().horizontalDistance();

        this.body.yRot += headYawRad * 0.22F;
        if (speed > 0.04) {
            this.body.xRot += (float) Math.min(0.18, speed * 0.65);
        }

        if (!FirstPersonWeaponState.isPalimpsestWeapon(player.getMainHandItem())) return;

        float aim = Math.max(FirstPersonWeaponState.getPlayerAimProgress(player.getUUID()), player.isUsingItem() ? 1.0F : 0.35F);
        float recoilRad = FirstPersonWeaponState.getRecoilPitch() * Mth.DEG_TO_RAD * 0.85F;

        // Two-handed rifle/GBE tactical aiming stance in third person!
        float targetRightX = -1.48F + headPitchRad - recoilRad;
        float targetRightY = -0.14F + headYawRad * 0.85F;
        float targetLeftX = -1.25F + headPitchRad * 0.9F - recoilRad * 0.7F;
        float targetLeftY = 0.52F + headYawRad * 0.75F;

        this.rightArm.xRot = Mth.lerp(aim, this.rightArm.xRot, targetRightX);
        this.rightArm.yRot = Mth.lerp(aim, this.rightArm.yRot, targetRightY);
        this.leftArm.xRot = Mth.lerp(aim, this.leftArm.xRot, targetLeftX);
        this.leftArm.yRot = Mth.lerp(aim, this.leftArm.yRot, targetLeftY);
        this.body.yRot = Mth.lerp(aim, this.body.yRot, -0.22F + headYawRad * 0.35F);
    }
}
