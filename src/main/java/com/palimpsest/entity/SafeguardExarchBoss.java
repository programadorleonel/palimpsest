package com.palimpsest.entity;

import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.entity.ik.ArachnidIkSolver;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * SAFEGUARD EXARCH — Level 10 Biomechanical Arachnid Boss (Tsutomu Nihei Aesthetic):
 *  - Non-blocky 36+ bone biomechanical spider-seraph skeleton with curved segmented spine,
 *    flexible hanging cables, splitting thoracic armor plates, and 6 articulated arachnid legs!
 *  - Real-time 6-leg analytical Inverse Kinematics (ArachnidIkSolver) + WallClimberNavigation!
 *  - Composite Multi-Part Hitboxes (PartEntity): Head (1.5x crit), Exposed Core (2.5x weakpoint crit
 *    when thoracic plates split open during laser charge telegraph!), and Armored Abdomen (0.7x).
 *  - Dual-Layer Simultaneous GeckoLib Animation Controllers + Sweeping Volumetric Laser Beam!
 */
public class SafeguardExarchBoss extends PalimpsestBossBase {

    public static final int STATE_STALKING = 0;
    public static final int STATE_CORE_CHARGE = 1;
    public static final int STATE_BEAM_SWEEP = 2;
    public static final int STATE_RECOVERY = 3;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(SafeguardExarchBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
            SynchedEntityData.defineId(SafeguardExarchBoss.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation EXARCH_IDLE = RawAnimation.begin().thenLoop("animation.safeguard_exarch.idle");
    private static final RawAnimation EXARCH_WALK = RawAnimation.begin().thenLoop("animation.safeguard_exarch.walk");
    private static final RawAnimation EXARCH_CHARGE = RawAnimation.begin().thenLoop("animation.safeguard_exarch.charge");
    private static final RawAnimation EXARCH_ATTACK = RawAnimation.begin().thenPlay("animation.safeguard_exarch.attack");

    public final ArachnidIkSolver ikSolver = new ArachnidIkSolver();

    private final BossHitboxPart headPart;
    private final BossHitboxPart corePart;
    private final BossHitboxPart abdomenPart;
    private final BossHitboxPart[] allParts;

    private int stateTicks = 0;
    private int attackCooldown = 80;
    private float sweepYaw = 0.0F;
    private float clientCoreOpen = 0.0F;

    public SafeguardExarchBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, "safeguard_exarch",
                "EXARCA SALVAGUARDA — NÍVEL 10 BIOMECÂNICO",
                BossEvent.BossBarColor.RED,
                null,
                "Exarca Salvaguarda: \"[ERRO CRÍTICO NO NÚCLEO] ... Falha na contenção de anomalia...\"");
        this.headPart = new BossHitboxPart(this, "head", 1.15F, 1.15F);
        this.corePart = new BossHitboxPart(this, "exposed_core", 1.35F, 1.35F);
        this.abdomenPart = new BossHitboxPart(this, "abdomen", 1.75F, 1.45F);
        this.allParts = new BossHitboxPart[]{headPart, corePart, abdomenPart};
        this.setId(ENTITY_COUNTER.getAndAdd(this.allParts.length + 1) + 1);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.allParts.length; i++) {
            this.allParts[i].setId(id + i + 1);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 680.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90D)
                .add(Attributes.FOLLOW_RANGE, 72.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, STATE_STALKING);
        builder.define(DATA_CLIMBING, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 40.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getBossState() { return this.entityData.get(DATA_STATE); }
    public float getClientCoreOpen() { return this.clientCoreOpen; }

    @Override
    public boolean onClimbable() { return this.entityData.get(DATA_CLIMBING); }

    @Override
    public boolean isMultipartEntity() { return true; }

    @Override
    public PartEntity<?>[] getParts() { return this.allParts; }

    /** Composite Hitbox Damage Routing with Critical Weakpoint Multipliers & Spark Feedback! */
    public boolean hurtPart(BossHitboxPart part, DamageSource source, float amount) {
        float multiplier = 1.0F;
        boolean critWeakpoint = false;
        boolean exposed = (getBossState() == STATE_CORE_CHARGE || getBossState() == STATE_BEAM_SWEEP || getBossState() == STATE_RECOVERY);

        if ("exposed_core".equals(part.partName)) {
            if (exposed) {
                multiplier = 2.5F;
                critWeakpoint = true;
            } else {
                multiplier = 0.6F;
            }
        } else if ("head".equals(part.partName)) {
            multiplier = 1.5F;
            critWeakpoint = true;
        } else if ("abdomen".equals(part.partName)) {
            multiplier = 0.72F;
        }

        boolean ok = super.hurt(source, amount * multiplier);
        if (ok && this.level() instanceof ServerLevel sl) {
            if (critWeakpoint) {
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, part.getX(), part.getY() + 0.5, part.getZ(), 26, 0.35, 0.35, 0.35, 0.18);
                sl.sendParticles(ParticleTypes.CRIT, part.getX(), part.getY() + 0.5, part.getZ(), 14, 0.3, 0.3, 0.3, 0.15);
                sl.playSound(null, part.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 1.85F);
                if (source.getEntity() instanceof ServerPlayer sp) {
                    String tag = "exposed_core".equals(part.partName)
                            ? "[PONTO FRACO — NÚCLEO EXPOSTO! DANO 2.5x!]"
                            : "[ACERTO CRÍTICO — SENSOR CRANIANO! DANO 1.5x!]";
                    sp.displayClientMessage(Component.literal(tag).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
                }
            } else {
                sl.sendParticles(ParticleTypes.SMOKE, part.getX(), part.getY() + 0.4, part.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            }
        }
        return ok;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Run real-time analytical 6-leg IK on BOTH client & server!
        this.ikSolver.tick(this);

        // Smooth client-side chest plate opening interpolation for thoracic weakpoint exposure
        boolean open = (getBossState() == STATE_CORE_CHARGE || getBossState() == STATE_BEAM_SWEEP || getBossState() == STATE_RECOVERY);
        this.clientCoreOpen = Mth.lerp(0.16F, this.clientCoreOpen, open ? 1.0F : 0.0F);

        // Sync composite PartEntity hitboxes precisely to animated bone world positions!
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);

        movePart(headPart, this.getX() + fwdX * 1.45, this.getY() + 3.05, this.getZ() + fwdZ * 1.45);
        movePart(corePart, this.getX() + fwdX * 0.45, this.getY() + 2.15, this.getZ() + fwdZ * 0.45);
        movePart(abdomenPart, this.getX() - fwdX * 1.35, this.getY() + 1.75, this.getZ() - fwdZ * 1.35);
    }

    private static void movePart(BossHitboxPart part, double x, double y, double z) {
        part.xo = part.getX();
        part.yo = part.getY();
        part.zo = part.getZ();
        part.setPos(x, y, z);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.entityData.set(DATA_CLIMBING, this.horizontalCollision);
        if (!(this.level() instanceof ServerLevel sl)) return;

        if (this.currentPhase == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
            announcePhase(sl, 2, "EXARCA SALVAGUARDA — PROTOCOLO DE VARREDURA LETAL",
                    "[EXARCA NÍVEL 10] As placas torácicas travaram abertas — Acerte o NÚCLEO EXPOSTO para dano crítico!");
        }

        LivingEntity target = this.getTarget();
        int state = getBossState();
        stateTicks++;

        switch (state) {
            case STATE_STALKING -> {
                if (target != null && --attackCooldown <= 0) {
                    this.entityData.set(DATA_STATE, STATE_CORE_CHARGE);
                    stateTicks = 0;
                    sl.playSound(null, this.blockPosition(), ModSounds.GBE_CHARGE.get(), SoundSource.HOSTILE, 2.2F, 0.72F);
                    for (ServerPlayer sp : sl.players()) {
                        if (sp.distanceToSqr(this) < 64.0 * 64.0) {
                            sp.displayClientMessage(Component.literal("[AVISO] O Exarca abriu as placas do peito! Atire no Núcleo Exposto!")
                                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
                        }
                    }
                }
            }
            case STATE_CORE_CHARGE -> {
                // Visual & acoustic telegraph: glowing core spins up inside open thoracic ribs!
                this.getNavigation().stop();
                if (target != null) {
                    this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    sweepYaw = (float) Math.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) - 0.55F;
                }
                if (stateTicks % 4 == 0) {
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, corePart.getX(), corePart.getY() + 0.6, corePart.getZ(), 10, 0.4, 0.4, 0.4, 0.05);
                }
                if (stateTicks >= 42) {
                    this.entityData.set(DATA_STATE, STATE_BEAM_SWEEP);
                    stateTicks = 0;
                    sl.playSound(null, this.blockPosition(), ModSounds.GBE_FIRE.get(), SoundSource.HOSTILE, 2.5F, 0.85F);
                }
            }
            case STATE_BEAM_SWEEP -> {
                // Sweeps scorching crimson volumetric laser across the chamber!
                this.getNavigation().stop();
                if (stateTicks % 5 == 0) {
                    sweepYaw += 0.16F;
                    Vec3 start = corePart.position().add(0, 0.55, 0);
                    double ty = (target != null) ? target.getEyeY() - start.y : -1.5;
                    Vec3 dir = new Vec3(Math.cos(sweepYaw), Mth.clamp(ty * 0.04, -0.45, 0.45), Math.sin(sweepYaw)).normalize();
                    Vec3 end = start.add(dir.scale(48.0));

                    for (double d = 2.0; d <= 48.0; d += 1.0) {
                        Vec3 p = start.add(dir.scale(d));
                        if (sl.getBlockState(net.minecraft.core.BlockPos.containing(p)).blocksMotion()) {
                            end = p;
                            break;
                        }
                        for (LivingEntity victim : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.45))) {
                            if (victim == this) continue;
                            victim.hurt(sl.damageSources().indirectMagic(this, this), this.currentPhase >= 2 ? 15.0F : 11.0F);
                            victim.igniteForSeconds(3);
                        }
                    }
                    BeamVisualPayload payload = new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 3, 3);
                    for (ServerPlayer sp : sl.players()) {
                        if (sp.distanceToSqr(start) < 180.0 * 180.0) PacketDistributor.sendToPlayer(sp, payload);
                    }
                }
                if (stateTicks >= 38) {
                    this.entityData.set(DATA_STATE, STATE_RECOVERY);
                    stateTicks = 0;
                }
            }
            case STATE_RECOVERY -> {
                if (stateTicks % 5 == 0) {
                    sl.sendParticles(ParticleTypes.CLOUD, corePart.getX(), corePart.getY() + 0.6, corePart.getZ(), 8, 0.5, 0.4, 0.5, 0.06);
                }
                if (stateTicks >= 30) {
                    this.entityData.set(DATA_STATE, STATE_STALKING);
                    stateTicks = 0;
                    attackCooldown = (this.currentPhase >= 2) ? 65 : 105;
                }
            }
        }
    }

    /** Multi-layer simultaneous GeckoLib controllers: body/legs locomotion + combat telegraph overlay! */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<SafeguardExarchBoss> bodyCtrl = new AnimationController<>(this, "body_controller", 3, state ->
                state.setAndContinue(state.isMoving() ? EXARCH_WALK : EXARCH_IDLE));
        AnimationController<SafeguardExarchBoss> combatCtrl = new AnimationController<>(this, "combat_controller", 2, state -> {
            if (getBossState() == STATE_CORE_CHARGE || getBossState() == STATE_BEAM_SWEEP) {
                return state.setAndContinue(EXARCH_CHARGE);
            }
            return PlayState.STOP;
        }).triggerableAnim("attack", EXARCH_ATTACK);

        bodyCtrl.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        bodyCtrl.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });
        combatCtrl.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
        combatCtrl.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });

        controllers.add(bodyCtrl);
        controllers.add(combatCtrl);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 3));
        this.spawnAtLocation(new ItemStack(ModItems.SILICON_SHARD_RIFLE.get(), 1));
        this.spawnAtLocation(new ItemStack(ModItems.GBE_MK2.get(), 1));
    }
}
