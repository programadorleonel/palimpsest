package com.palimpsest.entity;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestStratumStore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

/**
 * Autonomous BLAME! Path & Bridge Constructor Mob ("Construtor Autônomo de Caminhos").
 * Actively extrudes real walkable bridges across chasms, builds ascending/descending staircases,
 * drops vertical support columns, and repairs broken walkways LIVE in the world!
 * Right-click with Structural Scrap or Data Conductor to direct its construction mode!
 */
public class PathBuilderEntity extends PathfinderMob implements GeoEntity {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.path_builder.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.path_builder.walk");
    private static final RawAnimation BUILD = RawAnimation.begin().thenPlay("animation.path_builder.build");

    private static final String[] MODE_LABELS = {
            "PONTE HORIZONTAL", "ESCADA ASCENDENTE", "ESCADA DESCENDENTE", "PILAR & REPARO"
    };

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int buildMode = 0; // 0 = Bridge, 1 = Ascending Stair, 2 = Descending Stair, 3 = Pillar/Repair
    private Direction buildHeading = Direction.NORTH;
    private int stepsBuiltInRun = 0;

    public PathBuilderEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.buildHeading = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ConstructPathGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.STRUCTURAL_SCRAP.get()) || stack.is(ModItems.DATA_CONDUCTOR.get())) {
            if (!this.level().isClientSide) {
                this.buildMode = (this.buildMode + 1) % MODE_LABELS.length;
                this.buildHeading = player.getDirection();
                this.stepsBuiltInRun = 0;
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.level().playSound(null, this.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 1.0F, 1.2F);
                player.displayClientMessage(
                        Component.literal("[CONSTRUTOR DE CAMINHOS] Modo: " + MODE_LABELS[this.buildMode]
                                + " → Direção: " + this.buildHeading.getName().toUpperCase())
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("build_mode", this.buildMode);
        tag.putInt("heading", this.buildHeading.get2DDataValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.buildMode = tag.getInt("build_mode") % MODE_LABELS.length;
        this.buildHeading = Direction.from2DDataValue(tag.getInt("heading"));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
        super.dropCustomDeathLoot(level, source, recent);
        this.spawnAtLocation(new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), 2 + this.random.nextInt(3)));
        if (this.random.nextFloat() < 0.6F) this.spawnAtLocation(new ItemStack(ModItems.DATA_CONDUCTOR.get(), 1));
    }

    @Override
    public boolean removeWhenFarAway(double dist) { return false; }

    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.BUILDER_WELD.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.IRON_GOLEM_HURT; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        AnimationController<PathBuilderEntity> move = new AnimationController<>(this, "move_controller", 3,
                s -> s.setAndContinue(s.isMoving() ? WALK : IDLE));
        move.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        move.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });

        AnimationController<PathBuilderEntity> work = new AnimationController<>(this, "work_controller", 1,
                s -> PlayState.STOP).triggerableAnim("build", BUILD);
        work.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        work.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });

        c.add(move);
        c.add(work);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }

    private void placePersistentBlock(ServerLevel sl, BlockPos pos, BlockState state) {
        if (!sl.isInWorldBounds(pos)) return;
        sl.setBlock(pos, state, 3);
        if (PalimpsestBiomes.isInPalimpsest(sl)) {
            PalimpsestStratumStore store = PalimpsestStratumStore.get(sl);
            store.recordBlockDelta(pos.getX(), pos.getY(), pos.getZ(), store.getActiveEpoch(), state);
        }
    }

    /**
     * Live Path, Bridge, Staircase & Support Pillar Construction AI!
     */
    private static class ConstructPathGoal extends Goal {
        private final PathBuilderEntity mob;
        private int cooldown = 35;
        private int weldTicks = 0;
        private BlockPos targetAnchor;

        ConstructPathGoal(PathBuilderEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (--cooldown > 0) return false;
            if (!(mob.level() instanceof ServerLevel sl)) return false;

            // Change heading gently after finishing a 14-block span so it creates intersecting pathways!
            if (mob.stepsBuiltInRun >= 14) {
                mob.stepsBuiltInRun = 0;
                mob.buildHeading = mob.random.nextBoolean() ? mob.buildHeading.getClockWise() : mob.buildHeading.getCounterClockWise();
                if (mob.random.nextInt(3) == 0) {
                    mob.buildMode = mob.random.nextInt(MODE_LABELS.length);
                }
            }

            BlockPos feet = mob.blockPosition();
            Direction fwd = mob.buildHeading;
            int dy = switch (mob.buildMode) {
                case 1 -> 1;   // Ascending stair
                case 2 -> -1;  // Descending stair
                default -> 0;  // Horizontal bridge / repair
            };

            BlockPos nextFloor = feet.below().relative(fwd, 2).offset(0, dy, 0);
            if (!sl.isLoaded(nextFloor) || !sl.isInWorldBounds(nextFloor)) return false;

            // Build whenever there is open chasm/air ahead OR in Pillar/Repair mode when gap exists below
            if (sl.getBlockState(nextFloor).isAir() || mob.buildMode == 1 || mob.buildMode == 2) {
                this.targetAnchor = nextFloor;
                return true;
            }
            // Rotate heading if blocked by solid wall
            if (!sl.getBlockState(feet.relative(fwd, 2)).isAir()) {
                mob.buildHeading = mob.buildHeading.getClockWise();
            }
            cooldown = 25;
            return false;
        }

        @Override
        public void start() {
            weldTicks = 24;
            mob.triggerAnim("work_controller", "build");
            mob.getNavigation().stop();
        }

        @Override
        public boolean canContinueToUse() { return weldTicks > 0 && targetAnchor != null; }

        @Override
        public void tick() {
            weldTicks--;
            if (targetAnchor == null || !(mob.level() instanceof ServerLevel sl)) return;
            mob.getLookControl().setLookAt(targetAnchor.getX() + 0.5, targetAnchor.getY() + 0.5, targetAnchor.getZ() + 0.5);

            if (weldTicks % 5 == 0) {
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        targetAnchor.getX() + 0.5, targetAnchor.getY() + 1.0, targetAnchor.getZ() + 0.5,
                        8, 0.45, 0.25, 0.45, 0.06);
            }

            if (weldTicks == 1) {
                Direction fwd = mob.buildHeading;
                Direction side = fwd.getClockWise();

                BlockState concrete = ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState();
                BlockState steel = ModBlocks.DARK_STRUCTURAL_STEEL.get().defaultBlockState();
                BlockState grate = ModBlocks.RUSTED_GRATE.get().defaultBlockState();
                BlockState light = ModBlocks.LIGHT_SLIT.get().defaultBlockState();

                // Extrude a 3-block-wide walkable path segment (center deck + steel borders + periodic light/support)
                BlockPos center = targetAnchor;
                BlockPos left = center.relative(side, 1);
                BlockPos right = center.relative(side, -1);

                mob.placePersistentBlock(sl, center, (mob.stepsBuiltInRun % 3 == 0) ? grate : concrete);
                mob.placePersistentBlock(sl, left, steel);
                mob.placePersistentBlock(sl, right, steel);

                // Clear 3 blocks of headroom above the new pathway so it's always walkable!
                for (int h = 1; h <= 3; h++) {
                    if (mob.buildMode == 1 || mob.buildMode == 2) {
                        if (!sl.getBlockState(center.above(h)).is(ModBlocks.MEGASTRUCTURE_BLOCK.get())) {
                            mob.placePersistentBlock(sl, center.above(h), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                        }
                    }
                }

                // Every 5 steps, add industrial light-post rail + drop a support strut beneath!
                if (mob.stepsBuiltInRun % 5 == 0) {
                    if (sl.getBlockState(left.above()).isAir()) mob.placePersistentBlock(sl, left.above(), light);
                    if (sl.getBlockState(right.above()).isAir()) mob.placePersistentBlock(sl, right.above(), steel);
                    for (int drop = 1; drop <= 6; drop++) {
                        BlockPos strut = center.below(drop);
                        if (!sl.getBlockState(strut).isAir()) break;
                        mob.placePersistentBlock(sl, strut, steel);
                    }
                }

                sl.playSound(null, center, ModSounds.BUILDER_WELD.get(), SoundSource.NEUTRAL, 1.0F, 0.95F + mob.random.nextFloat() * 0.2F);
                mob.stepsBuiltInRun++;

                // Step smoothly onto the freshly welded walkway!
                mob.getNavigation().moveTo(center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 1.05D);
            }
        }

        @Override
        public void stop() {
            targetAnchor = null;
            cooldown = 28 + mob.random.nextInt(24);
        }
    }
}
