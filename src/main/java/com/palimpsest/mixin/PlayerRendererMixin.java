package com.palimpsest.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Procedural lateral banking & momentum lean on player body (Epic Fight / Punchy Moves feel).
 */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @Inject(
            method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("TAIL")
    )
    private void palimpsest$applyMomentumLean(
            AbstractClientPlayer player, PoseStack poseStack, float bob, float yBodyRot,
            float partialTick, float scale, CallbackInfo ci
    ) {
        if (player.isFallFlying() || player.isSwimming()) return;
        Vec3 vel = player.getDeltaMovement();
        double hSpeed = vel.horizontalDistance();
        if (hSpeed < 0.02) return;

        float bodyRad = yBodyRot * Mth.DEG_TO_RAD;
        double forwardX = -Math.sin(bodyRad);
        double forwardZ = Math.cos(bodyRad);
        double rightX = Math.cos(bodyRad);
        double rightZ = Math.sin(bodyRad);

        double fwd = vel.x * forwardX + vel.z * forwardZ;
        double side = vel.x * rightX + vel.z * rightZ;

        float leanFwd = Mth.clamp((float) fwd * 22.0F, -8.0F, 11.0F);
        float leanBank = Mth.clamp((float) side * 26.0F, -9.0F, 9.0F);

        poseStack.mulPose(Axis.XP.rotationDegrees(leanFwd));
        poseStack.mulPose(Axis.ZP.rotationDegrees(leanBank));
    }
}
