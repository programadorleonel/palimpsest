package com.palimpsest.mixin;

import com.palimpsest.client.weapon.FirstPersonWeaponState;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds raw mouse delta into the spring-damper first-person weapon sway engine
 * AND automatically scales mouse sensitivity smoothly while ADS-zoomed!
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void palimpsest$applySwayAndAdsSensitivity(double movementTime, CallbackInfo ci) {
        if (this.accumulatedDX != 0.0 || this.accumulatedDY != 0.0) {
            FirstPersonWeaponState.onMouseDelta(this.accumulatedDX, this.accumulatedDY);
            float sensMul = FirstPersonWeaponState.getSensitivityMultiplier();
            if (sensMul < 0.99F) {
                this.accumulatedDX *= sensMul;
                this.accumulatedDY *= sensMul;
            }
        }
    }
}
