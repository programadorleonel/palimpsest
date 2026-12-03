package com.palimpsest.client.renderer;

import com.palimpsest.item.GravitationalBeamEmitterItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GbeItemRenderer extends GeoItemRenderer<GravitationalBeamEmitterItem> {
    public GbeItemRenderer() {
        super(new GbeItemModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
