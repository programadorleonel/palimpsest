package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * High-speed BLAME! Industrial Cage Ladder lining tight vertical maintenance shafts (Image 9).
 * Grants faster vertical climbing velocity than vanilla ladders for effortless megastructure traversal!
 */
public class IndustrialLadderBlock extends LadderBlock {

    public IndustrialLadderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (entity instanceof LivingEntity living && !living.isShiftKeyDown()) {
            Vec3 vel = living.getDeltaMovement();
            if (vel.y > 0.05 && vel.y < 0.28) {
                living.setDeltaMovement(vel.x, 0.28, vel.z);
            } else if (vel.y < -0.15 && living.getXRot() > 45.0F) {
                living.setDeltaMovement(vel.x, Math.max(-0.34, vel.y), vel.z);
            }
            living.fallDistance = 0.0F;
        }
    }
}
