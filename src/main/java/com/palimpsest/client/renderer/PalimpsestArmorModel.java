package com.palimpsest.client.renderer;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.item.PalimpsestGeoArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 3D GeckoLib Armor GeoModel for all 12 Sector-Progression Armor Sets!
 */
public class PalimpsestArmorModel extends GeoModel<PalimpsestGeoArmorItem> {

    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animation;

    public PalimpsestArmorModel(String setKey) {
        this.model = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "geo/armor_" + setKey + ".geo.json");
        this.texture = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/armor/" + setKey + ".png");
        this.animation = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "animations/armor_" + setKey + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(PalimpsestGeoArmorItem animatable) { return model; }

    @Override
    public ResourceLocation getTextureResource(PalimpsestGeoArmorItem animatable) { return texture; }

    @Override
    public ResourceLocation getAnimationResource(PalimpsestGeoArmorItem animatable) { return animation; }
}
