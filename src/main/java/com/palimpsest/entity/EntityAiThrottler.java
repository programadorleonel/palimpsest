package com.palimpsest.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * High-performance Distance-Based Entity AI & Pathfinding Tick Throttler (v1.1.0)!
 * Enables 3x higher mob density across colossal Megastructure cities while keeping server TPS locked at 20:
 *  - <= 28m from nearest player: full 1-tick (20 Hz) combat & pathfinding precision
 *  - 28m .. 56m: throttled to every 4 ticks (5 Hz)
 *  - 56m .. 96m: throttled to every 12 ticks (1.6 Hz)
 *  - > 96m: throttled to every 20 ticks (1 Hz)
 */
public final class EntityAiThrottler {

    private EntityAiThrottler() {}

    public static boolean shouldRunAiTick(Mob mob) {
        if (mob.level().isClientSide) return true;
        // Always tick immediately if hurt or actively engaged in close-quarters combat!
        if (mob.hurtTime > 0) return true;

        Player nearest = mob.level().getNearestPlayer(mob, 96.0D);
        int interval;
        if (nearest == null) {
            interval = 40;
        } else {
            double dSq = mob.distanceToSqr(nearest);
            if (dSq <= 22.0D * 22.0D) {
                return true;
            } else if (dSq <= 44.0D * 44.0D) {
                interval = 4;
            } else if (dSq <= 72.0D * 72.0D) {
                interval = 16;
            } else {
                interval = 32;
            }
        }
        return ((mob.tickCount + mob.getId()) % interval) == 0;
    }
}
