package com.palimpsest.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.palimpsest.client.weapon.FirstPersonWeaponState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * First-person ergonomic weapon transform Mixin:
 *  - Compact realistic scale (never obscures screen center)
 *  - Smooth ADS slide from hip to dead-center sight alignment
 *  - Spring-damper mouse sway, strafe tilt banking, speed-coupled bob, and heavy Z + Pitch recoil kick!
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void palimpsest$applyWeaponKinematics(
            AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand,
            float swingProgress, ItemStack stack, float equippedProgress,
            PoseStack poseStack, MultiBufferSource buffer, int combinedLight, CallbackInfo ci
    ) {
        if (!FirstPersonWeaponState.isPalimpsestWeapon(stack)) return;

        boolean rightHand = (hand == InteractionHand.MAIN_HAND);
        float sideSign = rightHand ? 1.0F : -1.0F;
        float ads = rightHand ? FirstPersonWeaponState.getAdsProgress(partialTicks) : 0.0F;

        // Ergonomic hip position vs centered ADS sight alignment
        float hipX = 0.06F * sideSign;
        float hipY = -0.14F;
        float hipZ = -0.06F;

        float adsX = -0.49F * sideSign; // Slides smoothly toward center crosshair!
        float adsY = -0.015F;
        float adsZ = 0.14F;

        float tx = Mth.lerp(ads, hipX, adsX)
                + FirstPersonWeaponState.getSwayX()
                + FirstPersonWeaponState.getBobX();
        float draw = FirstPersonWeaponState.getDrawEquipOffset();
        float ty = Mth.lerp(ads, hipY, adsY)
                + FirstPersonWeaponState.getSwayY()
                + FirstPersonWeaponState.getBobY()
                - draw * 0.28F;
        float tz = Mth.lerp(ads, hipZ, adsZ)
                + FirstPersonWeaponState.getRecoilZ();

        poseStack.translate(tx, ty, tz);

        // Recoil pitch kick + smooth equip raise pitch + strafe banking roll + slight sway rotation
        float recPitch = FirstPersonWeaponState.getRecoilPitch() - draw * 22.0F;
        float recRoll = FirstPersonWeaponState.getRecoilRoll();
        float tilt = FirstPersonWeaponState.getStrafeTilt();

        poseStack.mulPose(Axis.XP.rotationDegrees(recPitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tilt + recRoll + FirstPersonWeaponState.getSwayX() * 24.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-FirstPersonWeaponState.getSwayX() * 18.0F * (1.0F - 0.6F * ads)));

        // Compact ergonomic scale (eliminates oversized first-person clutter!)
        float scale = Mth.lerp(ads, 0.58F, 0.54F);
        poseStack.scale(scale, scale, scale);
    }
}
