package com.palimpsest.client.weapon;

import com.palimpsest.PalimpsestMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Drives smooth ADS FOV tactical zoom, velocity-coupled camera bobbing, lateral strafe camera banking,
 * and physical pitch recoil kick on the camera!
 */
@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class WeaponCameraEvents {

    private WeaponCameraEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        FirstPersonWeaponState.tickClient();
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        float ads = FirstPersonWeaponState.getAdsProgressRaw();
        if (ads > 0.005F) {
            boolean isSniper = FirstPersonWeaponState.isGravSniperAiming(event.getPlayer());
            float targetFov = isSniper ? 0.17F : 0.64F; // 6x Extreme Gravitational Sniper Telescope Zoom!
            float zoom = Mth.lerp(ads, 1.0F, targetFov);
            event.setNewFovModifier(event.getNewFovModifier() * zoom);
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.getCameraType().isMirrored()) return;

        // Full compatibility with Better Third Person / Leawind's Third Person:
        // Apply procedural sway/bob camera roll strictly in First Person; keep third-person recoil subtle!
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        float recoilPitch = FirstPersonWeaponState.getRecoilPitch();
        if (Math.abs(recoilPitch) > 0.01F) {
            event.setPitch(event.getPitch() - recoilPitch * (firstPerson ? 0.42F : 0.18F));
        }
        if (firstPerson) {
            float recoilRoll = FirstPersonWeaponState.getRecoilRoll();
            float strafeRoll = -FirstPersonWeaponState.getStrafeTilt() * 0.22F;
            float speedBobRoll = Mth.cos(FirstPersonWeaponState.getBobPhase()) * 0.55F * FirstPersonWeaponState.getBobAmp();
            float totalRoll = strafeRoll + recoilRoll * 0.5F + speedBobRoll;
            if (Math.abs(totalRoll) > 0.005F) {
                event.setRoll(event.getRoll() + totalRoll);
            }
        }
    }
}
