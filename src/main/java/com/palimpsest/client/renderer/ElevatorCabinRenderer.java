package com.palimpsest.client.renderer;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.entity.ElevatorCabinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class ElevatorCabinRenderer extends GeoEntityRenderer<ElevatorCabinEntity> {

    public ElevatorCabinRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            private final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "geo/elevator_cabin.geo.json");
            private final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/entity/elevator_cabin.png");
            private final ResourceLocation ANIM = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "animations/elevator_cabin.animation.json");

            @Override
            public ResourceLocation getModelResource(ElevatorCabinEntity animatable) { return MODEL; }

            @Override
            public ResourceLocation getTextureResource(ElevatorCabinEntity animatable) { return TEX; }

            @Override
            public ResourceLocation getAnimationResource(ElevatorCabinEntity animatable) { return ANIM; }
        });
        this.shadowRadius = 1.2F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
