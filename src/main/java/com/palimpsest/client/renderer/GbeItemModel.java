package com.palimpsest.client.renderer;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GbeItemModel extends GeoModel<GravitationalBeamEmitterItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "geo/gbe.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/item/gbe.png");
    private static final ResourceLocation ANIM = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "animations/gbe.animation.json");

    @Override
    public ResourceLocation getModelResource(GravitationalBeamEmitterItem a) { return MODEL; }

    @Override
    public ResourceLocation getTextureResource(GravitationalBeamEmitterItem a) { return TEXTURE; }

    @Override
    public ResourceLocation getAnimationResource(GravitationalBeamEmitterItem a) { return ANIM; }
}
