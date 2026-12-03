package com.palimpsest.client.renderer;

import com.palimpsest.entity.SafeguardExarchBoss;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class SafeguardExarchRenderer extends GeoEntityRenderer<SafeguardExarchBoss> {

    public SafeguardExarchRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SafeguardExarchModel());
        this.shadowRadius = 1.65F;
        this.scaleWidth = 1.35F;
        this.scaleHeight = 1.35F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
