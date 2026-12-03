package com.palimpsest.client.renderer;

import com.palimpsest.item.PalimpsestGeoArmorItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * 3D Sculpted GeckoLib Armor Renderer with AutoGlowingGeoLayer (emissive visors, chest cores & conduits)!
 */
public class PalimpsestArmorRenderer extends GeoArmorRenderer<PalimpsestGeoArmorItem> {

    public PalimpsestArmorRenderer(String setKey) {
        super(new PalimpsestArmorModel(setKey));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
