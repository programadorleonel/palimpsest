package com.palimpsest.mixin;

import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Raises integrated/dedicated server ChunkMap view-distance clamp from 32 to 128 chunks!
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapViewDistanceMixin {

    @ModifyConstant(method = "setServerViewDistance", constant = @Constant(intValue = 32))
    private int palimpsest$maxViewDistance128(int original) {
        return 128;
    }
}
