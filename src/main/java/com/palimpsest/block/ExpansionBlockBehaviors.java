package com.palimpsest.block;

import com.palimpsest.entity.ExpansionEntities;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.entity.PathBuilderEntity;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Specialized interactive & architectural block behaviors for PALIMPSEST Expansion:
 *  - HoloIllusionBlock: Deceptive non-collidable holographic / glitch trap floor!
 *  - HoloBarrierBlock: Translucent holographic protective Safe Zone dome wall!
 *  - PalimpsestFloraBlock: Cross-rendered biomechanical plants across all 14 biomes!
 *  - TohaGravityFurnaceBlock: BLAME! Toha Heavy Industries Gravity Furnace (recharges all gear + buffs)!
 *  - ZeroGCorridorBlock: BLAME! Zero-G gravity inversion field for floating vertical traversal!
 *  - SafeguardDownloadCrystalBlock: BLAME! Safeguard sky-beam download spawner!
 *  - BuilderSchematicBeaconBlock: BLAME! Summons & commands autonomous PathBuilders on demand!
 *  - SiliconAssimilationPodBlock: BLAME! Corrupted Silicon Life pod (loot or ambush)!
 */
public final class ExpansionBlockBehaviors {

    private ExpansionBlockBehaviors() {}

    /**
     * Deceptive Holographic / Glitch Trap Floor: looks almost identical to a solid tile,
     * has ZERO collision so players fall right through if they don't watch their step!
     */
    public static class HoloIllusionBlock extends Block {
        private final boolean isGlitch;

        public HoloIllusionBlock(boolean isGlitch, Properties properties) {
            super(properties);
            this.isGlitch = isGlitch;
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
            return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
        }

        @Override
        public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (level.isClientSide && level.random.nextInt(3) == 0) {
                level.addParticle(isGlitch ? ParticleTypes.PORTAL : ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        (level.random.nextDouble() - 0.5) * 0.2, 0.08, (level.random.nextDouble() - 0.5) * 0.2);
            }
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            // Subtle tell so observant players can spot trap floors!
            if (random.nextInt(14) == 0) {
                level.addParticle(isGlitch ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(),
                        0.0, 0.02, 0.0);
            }
        }
    }

    /** Translucent glowing Holographic Safe Zone Barrier / Glass block. */
    public static class HoloBarrierBlock extends Block {
        public HoloBarrierBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
            return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
        }

        @Override
        protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
            return 1.0F;
        }

        @Override
        protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
            return true;
        }
    }

    /** Biomechanical Cross-Plant Flora Block (80 distinct varieties across all 14 biomes!). */
    public static class PalimpsestFloraBlock extends Block {
        private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);
        private final boolean glowing;

        public PalimpsestFloraBlock(boolean glowing, Properties properties) {
            super(properties);
            this.glowing = glowing;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (glowing && random.nextInt(16) == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + 0.2 + random.nextDouble() * 0.6,
                        pos.getY() + 0.4 + random.nextDouble() * 0.5,
                        pos.getZ() + 0.2 + random.nextDouble() * 0.6,
                        0.0, 0.02, 0.0);
            }
        }
    }

    /** BLAME! Innovation #3: Toha Heavy Industries Gravity Furnace — recharges GBE & repairs gear! */
    public static class TohaGravityFurnaceBlock extends Block {
        public TohaGravityFurnaceBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                int recharged = 0;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack st = player.getInventory().getItem(i);
                    if (st.isEmpty()) continue;
                    if (st.is(ModItems.GRAVITATIONAL_BEAM_EMITTER.get()) || st.is(ModItems.GBE_MK2.get())
                            || st.getItem() instanceof com.palimpsest.item.GravSniperItem) {
                        GravitationalBeamEmitterItem.setEnergy(st, GravitationalBeamEmitterItem.MAX_ENERGY);
                        recharged++;
                    }
                    if (st.isDamageableItem() && st.getDamageValue() > 0) {
                        st.setDamageValue(Math.max(0, st.getDamageValue() - 120));
                        recharged++;
                    }
                }
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 1, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 1, false, true));
                sl.playSound(null, pos, ModSounds.GBE_CHARGE.get(), SoundSource.BLOCKS, 1.2F, 0.7F);
                sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 32, 0.7, 0.8, 0.7, 0.08);
                player.displayClientMessage(Component.literal(
                        "[FORNALHA GRAVITACIONAL TOHA HEAVY] Energia de armas restaurada a 100% (" + recharged + " itens recarregados/reparados)!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                        pos.getY() + 1.05,
                        pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.8,
                        0.0, 0.05, 0.0);
            }
        }
    }

    /** BLAME! Innovation #9: Zero-G Gravity Corridor Field — grants gentle zero-G levitation & slow fall! */
    public static class ZeroGCorridorBlock extends Block {
        public ZeroGCorridorBlock(Properties properties) {
            super(properties);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (!level.isClientSide && entity instanceof LivingEntity living) {
                if (living.isShiftKeyDown()) {
                    living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
                } else {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 45, 2, true, false));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, true, false));
                }
                living.fallDistance = 0.0F;
            }
            super.stepOn(level, pos, state, entity);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(5) == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(),
                        0.0, 0.14, 0.0);
            }
        }
    }

    /** BLAME! Innovation #2: Safeguard Download Crystal — materializes Safeguards in a vertical cyan download beam! */
    public static class SafeguardDownloadCrystalBlock extends Block {
        public SafeguardDownloadCrystalBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                // Iconic BLAME! vertical sky-download column VFX
                for (int dy = 0; dy < 24; dy++) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1 + dy, pos.getZ() + 0.5, 4, 0.25, 0.15, 0.25, 0.02);
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1 + dy, pos.getZ() + 0.5, 2, 0.12, 0.1, 0.12, 0.01);
                }
                sl.playSound(null, pos, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.HOSTILE, 1.5F, 1.4F);
                Mob sg = (sl.random.nextBoolean() ? ModEntities.SAFEGUARD_EXTERMINATOR.get() : ExpansionEntities.SAFEGUARD_INTERCEPTOR.get()).create(sl);
                if (sg != null) {
                    sg.moveTo(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, sl.random.nextFloat() * 360.0F, 0.0F);
                    sl.addFreshEntity(sg);
                }
                player.displayClientMessage(Component.literal("[DOWNLOAD DA SALVAGUARDA] Entidade materializada diretamente da Rede!")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** BLAME! Innovation #10: Builder Schematic Beacon — summons an allied PathBuilder on demand! */
    public static class BuilderSchematicBeaconBlock extends Block {
        public BuilderSchematicBeaconBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                long existing = sl.getEntitiesOfClass(PathBuilderEntity.class, new AABB(pos).inflate(24.0)).size();
                if (existing >= 3) {
                    player.displayClientMessage(Component.literal("[FAROL DE CONSTRUTOR] Já existem 3 Construtores de Caminhos ativos nas proximidades!")
                            .withStyle(ChatFormatting.YELLOW), true);
                    return InteractionResult.SUCCESS;
                }
                PathBuilderEntity pb = ModEntities.PATH_BUILDER.get().create(sl);
                if (pb != null) {
                    pb.moveTo(pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, player.getYRot(), 0.0F);
                    sl.addFreshEntity(pb);
                    sl.playSound(null, pos, ModSounds.BUILDER_WELD.get(), SoundSource.BLOCKS, 1.2F, 1.0F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 25, 0.5, 0.6, 0.5, 0.08);
                    player.displayClientMessage(Component.literal("[FAROL ESQUEMÁTICO] Construtor de Caminhos invocado! Use Sucata nele p/ mudar o modo de ponte/escada.")
                            .withStyle(ChatFormatting.AQUA), false);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** BLAME! Innovation #8: Silicon Assimilation Pod — yields Silicon cores or unleashes a Silicon hunter! */
    public static class SiliconAssimilationPodBlock extends Block {
        public SiliconAssimilationPodBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                sl.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                sl.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.9F, 1.25F);
                sl.sendParticles(ParticleTypes.CRIMSON_SPORE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 36, 0.6, 0.6, 0.6, 0.1);
                if (sl.random.nextFloat() < 0.55F) {
                    ItemStack reward = new ItemStack(sl.random.nextBoolean() ? ModItems.QUANTUM_CORE.get() : ModItems.DATA_CONDUCTOR.get(), 1 + sl.random.nextInt(2));
                    if (!player.getInventory().add(reward)) player.drop(reward, false);
                    player.displayClientMessage(Component.literal("[CÁPSULA DE SILÍCIO] Núcleo assimilado recuperado: " + reward.getHoverName().getString())
                            .withStyle(ChatFormatting.LIGHT_PURPLE), true);
                } else {
                    Mob hunter = ExpansionEntities.SILICON_ASSASSIN.get().create(sl);
                    if (hunter != null) {
                        hunter.moveTo(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, sl.random.nextFloat() * 360.0F, 0.0F);
                        sl.addFreshEntity(hunter);
                    }
                    player.displayClientMessage(Component.literal("[ALERTA DE ASSIMILAÇÃO] Uma Criatura de Silício eclodiu da cápsula!")
                            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
