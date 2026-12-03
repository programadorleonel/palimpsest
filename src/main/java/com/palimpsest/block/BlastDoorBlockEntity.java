package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tracks smooth interpolated open/close slide motion for synchronized multi-block Blast Doors.
 */
public class BlastDoorBlockEntity extends BlockEntity {

    private float openProgress = 0.0F;
    private float prevOpenProgress = 0.0F;

    public BlastDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLAST_DOOR.get(), pos, state);
        if (state.hasProperty(BlastDoorBlock.OPEN) && state.getValue(BlastDoorBlock.OPEN)) {
            this.openProgress = 1.0F;
            this.prevOpenProgress = 1.0F;
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BlastDoorBlockEntity be) {
        be.prevOpenProgress = be.openProgress;
        boolean wantOpen = state.hasProperty(BlastDoorBlock.OPEN) && state.getValue(BlastDoorBlock.OPEN);
        float speed = 0.085F;
        if (wantOpen && be.openProgress < 1.0F) {
            be.openProgress = Math.min(1.0F, be.openProgress + speed);
        } else if (!wantOpen && be.openProgress > 0.0F) {
            be.openProgress = Math.max(0.0F, be.openProgress - speed);
        }
    }

    public boolean isAnimating() {
        return (openProgress > 0.01F && openProgress < 0.99F)
                || (prevOpenProgress > 0.01F && prevOpenProgress < 0.99F);
    }

    public float getEasedOpen(float partialTick) {
        float t = prevOpenProgress + (openProgress - prevOpenProgress) * partialTick;
        return t < 0.5F
                ? 4.0F * t * t * t
                : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
    }
}
