package com.palimpsest.client.renderer;

import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Unified 3D GeckoLib weapon/tool renderer with full AutoGlowingGeoLayer support
 * (loads textures/item/<key>_glowmask.png automatically for glowing coils, cores, and blades).
 */
public class PalimpsestWeaponRenderer<T extends Item & GeoItem> extends GeoItemRenderer<T> {

    public PalimpsestWeaponRenderer(String key) {
        super(new PalimpsestWeaponModel<>(key));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
