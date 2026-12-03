package com.palimpsest.client.renderer;

import com.palimpsest.entity.ColossalRobotEntities;
import com.palimpsest.entity.PalimpsestBossBase;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * v1.2.1 Distance-Culled GeckoLib Entity Renderer!
 * Eliminates unnecessary articulated multi-bone & glowing layer shader draws for distant minor mobs (> 76m),
 * while keeping Colossal Robots & Sector Bosses visible across colossal 160m megastructure chasms!
 */
public class PalimpsestGeoRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {

    public PalimpsestGeoRenderer(EntityRendererProvider.Context ctx, String geoKey, String texKey, float shadow, float scale) {
        super(ctx, new PalimpsestEntityModel<>(geoKey, texKey));
        this.shadowRadius = shadow;
        this.scaleWidth = scale;
        this.scaleHeight = scale;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public boolean shouldRender(T entity, Frustum camera, double camX, double camY, double camZ) {
        double maxDist = (entity instanceof PalimpsestBossBase || entity instanceof ColossalRobotEntities.ColossalRobotEntity)
                ? 160.0D : 76.0D;
        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            return false;
        }
        return super.shouldRender(entity, camera, camX, camY, camZ);
    }
}
