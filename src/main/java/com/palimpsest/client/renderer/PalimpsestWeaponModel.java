package com.palimpsest.client.renderer;

import com.palimpsest.PalimpsestMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

public class PalimpsestWeaponModel<T extends Item & GeoItem> extends GeoModel<T> {

    private final ResourceLocation modelLoc;
    private final ResourceLocation textureLoc;
    private final ResourceLocation animLoc;

    public PalimpsestWeaponModel(String key) {
        this.modelLoc = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "geo/" + key + ".geo.json");
        this.textureLoc = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "textures/item/" + key + ".png");
        this.animLoc = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "animations/" + key + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return modelLoc;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return textureLoc;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animLoc;
    }
}
