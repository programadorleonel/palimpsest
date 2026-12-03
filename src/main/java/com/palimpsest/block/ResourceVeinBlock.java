package com.palimpsest.block;

import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SectorEcologyRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * v1.2.0 Mineable 3D Structural Ore / Live Conduit Vein Block!
 * Embedded organically via PalimpsestNoise3D inside walls, pillars, and tectonic fractures.
 * Rewards genuine Minecraft mining exploration with XP orbs, sector-exclusive armor alloys,
 * live sparks, and salvage resources!
 */
public class ResourceVeinBlock extends Block {

    public enum VeinKind {
        SALVAGE_ALLOY(2, 5, false),
        ENERGIZED_CONDUIT(3, 6, true),
        PRESSURIZED_BRASS(3, 6, false),
        QUANTUM_CRYSTAL(6, 12, true);

        public final int minXp;
        public final int maxXp;
        public final boolean sparks;

        VeinKind(int minXp, int maxXp, boolean sparks) {
            this.minXp = minXp;
            this.maxXp = maxXp;
            this.sparks = sparks;
        }
    }

    private final VeinKind kind;

    public ResourceVeinBlock(VeinKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && level instanceof ServerLevel sl && !player.isCreative()) {
            int xp = kind.minXp + sl.random.nextInt(Math.max(1, kind.maxXp - kind.minXp + 1));
            this.popExperience(sl, pos, xp);
            // Bonus chance to extract the current Sector's exclusive armor crafting material directly from mined veins!
            if (sl.random.nextFloat() < (kind == VeinKind.QUANTUM_CRYSTAL ? 0.65F : 0.30F)) {
                PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, pos);
                popResource(sl, pos, new ItemStack(SectorEcologyRegistry.getSectorMaterial(sec), 1));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind.sparks && random.nextInt(14) == 0) {
            level.addParticle(kind == VeinKind.QUANTUM_CRYSTAL ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.05,
                    pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.05,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.05,
                    0.0, 0.02, 0.0);
        }
    }
}
