package com.palimpsest.client.audio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * v1.1.4 Lightweight Client Geometry Acoustics Probe!
 * Runs 6 short cardinal raycasts (max 14 blocks each, single reusable MutableBlockPos)
 * once per second to determine whether the player is inside a tight metallic corridor vs.
 * a vast open Megastructure abyss — smoothly modulating pitch & spatial acoustic character
 * even when external reverb mods (Sound Physics Remastered) are not installed!
 */
public final class AcousticsProbe {

    private static final Direction[] DIRS = {
            Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN
    };
    private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();

    private static float smoothEnclosure = 0.35F;
    private static float smoothMetalRatio = 0.50F;

    private AcousticsProbe() {}

    public static void sample(Level level, Player player) {
        int px = player.getBlockX();
        int py = (int) Math.floor(player.getEyeY());
        int pz = player.getBlockZ();

        int hits = 0;
        int metalHits = 0;
        float distAccum = 0.0F;

        for (Direction d : DIRS) {
            int dx = d.getStepX(), dy = d.getStepY(), dz = d.getStepZ();
            boolean hit = false;
            for (int step = 1; step <= 14; step++) {
                CURSOR.set(px + dx * step, py + dy * step, pz + dz * step);
                BlockState st = level.getBlockState(CURSOR);
                if (!st.isAir() && st.isSolid()) {
                    hits++;
                    distAccum += (15 - step) / 14.0F;
                    SoundType soundType = st.getSoundType(level, CURSOR, player);
                    if (soundType == SoundType.METAL
                            || soundType == com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL
                            || soundType == com.palimpsest.sound.PalimpsestSoundTypes.TENSIONED_CABLE) {
                        metalHits++;
                    }
                    hit = true;
                    break;
                }
            }
            if (!hit) {
                distAccum += 0.0F;
            }
        }

        float targetEnclosure = Mth.clamp(distAccum / 6.0F, 0.0F, 1.0F);
        float targetMetal = (hits > 0) ? ((float) metalHits / hits) : 0.4F;
        smoothEnclosure = Mth.lerp(0.25F, smoothEnclosure, targetEnclosure);
        smoothMetalRatio = Mth.lerp(0.25F, smoothMetalRatio, targetMetal);
    }

    /** 0.0 = wide open abyss / megadeck, 1.0 = tight enclosed corridor/room. */
    public static float getEnclosure() { return smoothEnclosure; }

    /** 0.0 = pure stone/concrete, 1.0 = resonant steel/metallic chamber. */
    public static float getMetalRatio() { return smoothMetalRatio; }

    /** Returns subtle acoustic pitch modulation for enclosed concrete/metal chambers vs. open vistas. */
    public static float pitchMod() {
        return 0.94F + (smoothMetalRatio * 0.09F) - (smoothEnclosure * 0.05F);
    }
}
