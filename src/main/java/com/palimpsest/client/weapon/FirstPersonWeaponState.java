package com.palimpsest.client.weapon;

import com.mojang.blaze3d.platform.InputConstants;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.PalimpsestGeoWeaponItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Real-time spring-damper first-person & third-person weapon kinematics controller:
 *  - Smooth exponential ADS (Aim Down Sights) interpolation
 *  - Mouse-delta inertia sway (spring-damper physics)
 *  - Lateral movement banking tilt & speed-coupled weapon/camera bob
 *  - Heavy physical recoil kickback (Z kick + Pitch rise + spring recovery)
 */
public final class FirstPersonWeaponState {

    public static final KeyMapping ADS_KEY = new KeyMapping(
            "key.palimpsest.ads",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.palimpsest"
    );

    private static float adsProgress = 0.0F;
    private static float prevAdsProgress = 0.0F;
    private static boolean adsToggle = false;
    private static boolean prevKeyDown = false;

    // Spring-damper sway driven by mouse delta
    private static float swayX = 0.0F, swayY = 0.0F;
    private static float swayVelX = 0.0F, swayVelY = 0.0F;

    // Heavy spring-damper recoil (Z translation + Pitch degrees + slight Roll)
    private static float recoilZ = 0.0F, recoilVelZ = 0.0F;
    private static float recoilPitch = 0.0F, recoilVelPitch = 0.0F;
    private static float recoilRoll = 0.0F;

    // Strafe banking, equip draw curve & velocity bob
    private static float strafeTilt = 0.0F;
    private static float bobPhase = 0.0F;
    private static float bobAmp = 0.0F;
    private static int lastHotbarSlot = -1;
    private static float drawEquipOffset = 0.0F;

    // Synced aiming state per player UUID for 3rd-person HumanoidModelMixin
    private static final Map<UUID, Float> PLAYER_AIM_PROGRESS = new ConcurrentHashMap<>();

    private FirstPersonWeaponState() {}

    public static boolean isPalimpsestWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.getItem() instanceof PalimpsestGeoWeaponItem
                || stack.getItem() instanceof GravitationalBeamEmitterItem
                || stack.getItem() instanceof com.palimpsest.item.GravSniperItem
                || stack.getItem() instanceof com.palimpsest.item.ExpansionWeapons.TacticalWeaponItem;
    }

    public static boolean isGravSniperAiming(net.minecraft.world.entity.player.Player player) {
        return player != null && player.getMainHandItem().getItem() instanceof com.palimpsest.item.GravSniperItem && adsProgress > 0.35F;
    }

    public static void onMouseDelta(double dx, double dy) {
        float scale = 0.0022F * (1.0F - 0.65F * adsProgress);
        swayVelX = Mth.clamp(swayVelX - (float) dx * scale, -0.35F, 0.35F);
        swayVelY = Mth.clamp(swayVelY + (float) dy * scale, -0.35F, 0.35F);
    }

    public static void triggerRecoil(float kickZ, float kickPitch) {
        recoilVelZ += kickZ;
        recoilVelPitch += kickPitch;
        recoilRoll = (Math.random() > 0.5 ? 1.0F : -1.0F) * (kickPitch * 0.25F);
    }

    public static void tickClient() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) return;

        prevAdsProgress = adsProgress;

        boolean holdingWeapon = isPalimpsestWeapon(player.getMainHandItem());
        int slot = player.getInventory().selected;
        if (slot != lastHotbarSlot) {
            lastHotbarSlot = slot;
            if (holdingWeapon) {
                drawEquipOffset = 1.0F;
                if (mc.level != null) {
                    mc.level.playLocalSound(player.getX(), player.getEyeY(), player.getZ(),
                            com.palimpsest.sound.ModSounds.WEAPON_EQUIP_CLICK.get(),
                            net.minecraft.sounds.SoundSource.PLAYERS, 0.58F, 0.96F + mc.level.random.nextFloat() * 0.12F, false);
                }
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.palimpsest.network.QuestActionPayload(5, 0)); // Triggers synced 3D GeckoLib draw animation!
            }
        }
        drawEquipOffset *= 0.72F;
        if (drawEquipOffset < 0.005F) drawEquipOffset = 0.0F;
        boolean keyDown = ADS_KEY.isDown();
        if (keyDown && !prevKeyDown && holdingWeapon) {
            adsToggle = !adsToggle;
        }
        prevKeyDown = keyDown;
        if (!holdingWeapon) adsToggle = false;

        boolean chargingGbe = player.isUsingItem() && player.getUseItem().getItem() instanceof GravitationalBeamEmitterItem;
        boolean crouchAim = holdingWeapon && player.isCrouching() && !player.isSprinting();
        boolean wantAds = holdingWeapon && (adsToggle || chargingGbe || crouchAim);

        // Smooth exponential ADS transition
        float targetAds = wantAds ? 1.0F : 0.0F;
        adsProgress += (targetAds - adsProgress) * 0.28F;
        if (Math.abs(targetAds - adsProgress) < 0.002F) adsProgress = targetAds;

        // v1.1.3 Heavy Armor Weight Factor: wearing full/heavy 3D cybernetic armor adds tactile weight to stride & sway!
        int wornArmor = 0;
        for (net.minecraft.world.item.ItemStack arm : player.getArmorSlots()) {
            if (!arm.isEmpty()) wornArmor++;
        }
        float weightMult = 1.0F + wornArmor * 0.14F; // Up to 1.56x heavy exosuit stride weight!

        // Spring-damper integration (dt = 1/20s normalized)
        float kSway = 0.32F / Math.max(1.0F, 1.0F + wornArmor * 0.05F);
        float dSway = 0.68F;
        swayVelX = (swayVelX - swayX * kSway) * dSway;
        swayVelY = (swayVelY - swayY * kSway) * dSway;
        swayX = Mth.clamp(swayX + swayVelX, -0.15F, 0.15F);
        swayY = Mth.clamp(swayY + swayVelY, -0.11F, 0.11F);

        // Heavy recoil spring-damper recovery
        float kRec = 0.38F;
        float dRec = 0.58F;
        recoilVelZ = (recoilVelZ - recoilZ * kRec) * dRec;
        recoilVelPitch = (recoilVelPitch - recoilPitch * kRec) * dRec;
        recoilZ = Mth.clamp(recoilZ + recoilVelZ, -0.05F, 0.42F);
        recoilPitch = Mth.clamp(recoilPitch + recoilVelPitch, -2.0F, 26.0F);
        recoilRoll *= 0.72F;

        // Lateral strafe tilt & heavy-armor speed-coupled weapon bob
        float strafe = player.xxa; // -1 right, +1 left
        float targetTilt = Mth.clamp(strafe * (wantAds ? 2.2F : 5.5F * weightMult), -8.0F, 8.0F);
        strafeTilt = Mth.lerp(0.22F, strafeTilt, targetTilt);

        double horizSpeed = player.getDeltaMovement().horizontalDistance();
        float targetBobAmp = (player.onGround() && horizSpeed > 0.015)
                ? (float) Math.min(1.25, horizSpeed * 5.2 * weightMult) * (1.0F - 0.72F * adsProgress)
                : 0.0F;
        bobAmp = Mth.lerp(0.2F, bobAmp, targetBobAmp);
        bobPhase += (0.30F + (float) horizSpeed * 1.72F) / (1.0F + wornArmor * 0.04F);

        PLAYER_AIM_PROGRESS.put(player.getUUID(), adsProgress);
    }

    public static void triggerModeSwitchPulse() {
        drawEquipOffset = Math.max(drawEquipOffset, 0.55F);
        recoilRoll += (Math.random() > 0.5 ? 1.0F : -1.0F) * 2.2F;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ(),
                    com.palimpsest.sound.ModSounds.WEAPON_EQUIP_CLICK.get(),
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.65F, 1.24F, false);
        }
    }

    public static void setRemotePlayerAim(UUID uuid, boolean aiming) {
        PLAYER_AIM_PROGRESS.put(uuid, aiming ? 1.0F : 0.0F);
    }

    public static float getPlayerAimProgress(UUID uuid) {
        return PLAYER_AIM_PROGRESS.getOrDefault(uuid, 0.0F);
    }

    public static float getAdsProgress(float partialTick) {
        return Mth.lerp(partialTick, prevAdsProgress, adsProgress);
    }

    public static float getAdsProgressRaw() { return adsProgress; }
    public static float getSwayX() { return swayX; }
    public static float getSwayY() { return swayY; }
    public static float getRecoilZ() { return recoilZ; }
    public static float getRecoilPitch() { return recoilPitch; }
    public static float getRecoilRoll() { return recoilRoll; }
    public static float getStrafeTilt() { return strafeTilt; }
    public static float getBobX() { return Mth.cos(bobPhase) * 0.024F * bobAmp; }
    public static float getBobY() { return Math.abs(Mth.sin(bobPhase)) * -0.022F * bobAmp; }
    public static float getBobAmp() { return bobAmp; }
    public static float getBobPhase() { return bobPhase; }
    public static float getDrawEquipOffset() { return drawEquipOffset; }
    public static float getSensitivityMultiplier() { return Mth.lerp(adsProgress, 1.0F, 0.45F); }
}
