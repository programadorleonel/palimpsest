package com.palimpsest.client.renderer;

import com.palimpsest.PalimpsestMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.GeoModel;

public class PalimpsestEntityModel<T extends GeoEntity> extends GeoModel<T> {

    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animation;

    public PalimpsestEntityModel(String geoKey, String texKey) {
        this.model = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "geo/" + geoKey + ".geo.json");
        this.texture = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/entity/" + texKey + ".png");
        this.animation = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "animations/" + geoKey + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) { return this.model; }

    @Override
    public ResourceLocation getTextureResource(T animatable) { return this.texture; }

    @Override
    public ResourceLocation getAnimationResource(T animatable) { return this.animation; }
}
