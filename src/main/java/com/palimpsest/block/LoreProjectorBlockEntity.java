package com.palimpsest.block;

import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LoreProjectorBlockEntity extends BlockEntity {

    public LoreProjectorBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.LORE_PROJECTOR.get(), pos, blockState);
    }

    public PalimpsestNoise.SectorType getSector() {
        return PalimpsestNoise.classifySector(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
    }
}
