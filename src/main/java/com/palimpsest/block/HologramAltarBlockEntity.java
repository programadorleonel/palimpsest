package com.palimpsest.block;

import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HologramAltarBlockEntity extends BlockEntity {

    public HologramAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOLOGRAM_ALTAR.get(), pos, state);
    }

    public PalimpsestNoise.SectorType getSector() {
        return PalimpsestNoise.classifySector(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
    }
}
