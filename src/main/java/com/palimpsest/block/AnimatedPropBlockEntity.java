package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AnimatedPropBlockEntity extends BlockEntity {

    public AnimatedPropBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.ANIMATED_PROP.get(), pos, blockState);
    }

    public AnimatedPropBlock.PropKind getKind() {
        if (getBlockState().getBlock() instanceof AnimatedPropBlock prop) {
            return prop.getPropKind();
        }
        return AnimatedPropBlock.PropKind.GEAR;
    }
}
