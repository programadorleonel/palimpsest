package com.palimpsest.item;

import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.client.renderer.PalimpsestWeaponRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

/**
 * Unified GBE-Grade Animated 3D GeckoLib Base Class for ALL 31 PALIMPSEST Weapons!
 * Supports 5 fluid 1st & 3rd-person mechanical animations with Sound & Particle Keyframes:
 *  - idle: continuous glowing core & micro-mechanical hum
 *  - draw: smooth equip/unfold animation on slot switch
 *  - fire: barrel kickback, rail flash & heat-vent discharge
 *  - reload: capacitor cell cycle / energy recharge sequence
 *  - mode_switch: mechanical transformation of moving barrel/rails when switching fire modes!
 */
public abstract class PalimpsestGeoWeaponItem extends Item implements GeoItem {

    protected static final String CONTROLLER = "weapon_controller";

    private final String weaponKey;
    private final RawAnimation idleAnim;
    private final RawAnimation drawAnim;
    private final RawAnimation fireAnim;
    private final RawAnimation reloadAnim;
    private final RawAnimation modeSwitchAnim;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected PalimpsestGeoWeaponItem(String weaponKey, Properties properties) {
        super(properties);
        this.weaponKey = weaponKey;
        this.idleAnim = RawAnimation.begin().thenLoop("animation." + weaponKey + ".idle");
        this.drawAnim = RawAnimation.begin().thenPlay("animation." + weaponKey + ".draw");
        this.fireAnim = RawAnimation.begin().thenPlay("animation." + weaponKey + ".fire");
        this.reloadAnim = RawAnimation.begin().thenPlay("animation." + weaponKey + ".reload");
        this.modeSwitchAnim = RawAnimation.begin().thenPlay("animation." + weaponKey + ".mode_switch");
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public String getWeaponKey() { return weaponKey; }

    public void triggerFireAnim(ServerLevel level, Player player, ItemStack stack) {
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), CONTROLLER, "fire");
    }

    public void triggerDrawAnim(ServerLevel level, Player player, ItemStack stack) {
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), CONTROLLER, "draw");
    }

    public void triggerReloadAnim(ServerLevel level, Player player, ItemStack stack) {
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), CONTROLLER, "reload");
    }

    public void triggerModeSwitchAnim(ServerLevel level, Player player, ItemStack stack) {
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), CONTROLLER, "mode_switch");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<PalimpsestGeoWeaponItem> ctrl = new AnimationController<>(this, CONTROLLER, 2, state -> {
            state.setAndContinue(idleAnim);
            return PlayState.CONTINUE;
        })
                .triggerableAnim("idle", idleAnim)
                .triggerableAnim("draw", drawAnim)
                .triggerableAnim("fire", fireAnim)
                .triggerableAnim("reload", reloadAnim)
                .triggerableAnim("mode_switch", modeSwitchAnim);

        ctrl.setSoundKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientKeyframeHandler.playWeaponSound(event.getKeyframeData().getSound());
            }
        });
        ctrl.setParticleKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientKeyframeHandler.spawnWeaponParticle(event.getKeyframeData().getEffect());
            }
        });
        controllers.add(ctrl);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        final String key = this.weaponKey;
        consumer.accept(new GeoRenderProvider() {
            private PalimpsestWeaponRenderer<PalimpsestGeoWeaponItem> renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new PalimpsestWeaponRenderer<>(key);
                }
                return this.renderer;
            }
        });
    }
}
