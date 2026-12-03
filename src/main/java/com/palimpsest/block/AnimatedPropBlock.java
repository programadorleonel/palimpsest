package com.palimpsest.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Animated 3D World Machinery Prop (Rotating Brass Cogwheel / Rotating Hydraulic Valve).
 * Rendered smoothly in-world at 60+ FPS via AnimatedPropRenderer.
 */
public class AnimatedPropBlock extends BaseEntityBlock {

    public enum PropKind implements StringRepresentable {
        GEAR("gear"),
        VALVE("valve");

        public static final Codec<PropKind> CODEC = StringRepresentable.fromEnum(PropKind::values);
        private final String name;

        PropKind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<AnimatedPropBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    PropKind.CODEC.fieldOf("kind").forGetter(AnimatedPropBlock::getPropKind),
                    propertiesCodec()
            ).apply(instance, AnimatedPropBlock::new)
    );

    private static final VoxelShape SHAPE = Block.box(2, 2, 2, 14, 14, 14);
    private final PropKind propKind;

    public AnimatedPropBlock(PropKind propKind, Properties properties) {
        super(properties);
        this.propKind = propKind;
    }

    public PropKind getPropKind() {
        return propKind;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (propKind == PropKind.VALVE && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.CLOUD,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
                    pos.getY() + 0.85,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
                    0.0, 0.05, 0.0);
        } else if (propKind == PropKind.GEAR && random.nextInt(9) == 0) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.02, 0.0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnimatedPropBlockEntity(pos, state);
    }
}
