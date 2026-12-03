package com.palimpsest.entity;

import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 3 Brand-New Sector Bosses giving ALL 7 PALIMPSEST Biomes their own monumental guardian:
 * 1. NetworkArchonBoss (Brutalist Industrial — Safeguard Level 9 Colossus)
 * 2. CounterweightBoss (Vertical Elevators — Cable-Suspended Gravity Slam Guardian)
 * 3. ImpossibleCartographerBoss (Labyrinth Stairs — Non-Euclidean Teleporting Architect)
 */
public final class NewSectorBosses {

    private NewSectorBosses() {}

    private static void broadcastBeam(ServerLevel sl, Vec3 a, Vec3 b, int power, int style) {
        BeamVisualPayload payload = new BeamVisualPayload(a.x, a.y, a.z, b.x, b.y, b.z, power, style);
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(a) < 180.0 * 180.0) {
                PacketDistributor.sendToPlayer(sp, payload);
            }
        }
    }

    // -------------------------------------------------------------------------
    // 1. O ARCONTE DA REDE (Brutalist Industrial Sector Boss — Safeguard Level 9)
    // -------------------------------------------------------------------------
    public static class NetworkArchonBoss extends PalimpsestBossBase {
        private int beamTimer = 70;
        private int droneTimer = 190;

        public NetworkArchonBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "network_archon",
                    "O ARCONTE DA REDE — Salvaguarda Nível 9",
                    BossEvent.BossBarColor.RED,
                    null,
                    "Arconte da Rede: \"Anomalia... fora... de especificação... Reiniciando protocolo 2089...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 520.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.30D)
                    .add(Attributes.ATTACK_DAMAGE, 18.0D)
                    .add(Attributes.ARMOR, 14.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                    .add(Attributes.FOLLOW_RANGE, 64.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (this.currentPhase == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
                announcePhase(sl, 2, "O ARCONTE DA REDE — PROTOCOLO NÍVEL 9 ATIVO",
                        "[ALERTA DA REDE] O Arconte ativou o Sobrecarga Gravitacional Dupla!");
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
            }

            LivingEntity target = this.getTarget();
            if (target == null) return;

            if (--beamTimer <= 0) {
                beamTimer = (this.currentPhase == 2) ? 45 : 75;
                this.triggerSpecialAnim();
                Vec3 from = this.getEyePosition();
                Vec3 to = target.getEyePosition();
                sl.playSound(null, this.blockPosition(), ModSounds.RAILGUN_FIRE.get(), SoundSource.HOSTILE, 1.9F, 0.72F);
                broadcastBeam(sl, from, to, this.currentPhase >= 2 ? 3 : 2, 0);
                target.hurt(sl.damageSources().indirectMagic(this, this), this.currentPhase >= 2 ? 16.0F : 11.0F);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 22, 0.5, 0.5, 0.5, 0.12);
            }

            if (--droneTimer <= 0) {
                droneTimer = (this.currentPhase == 2) ? 180 : 260;
                for (int i = 0; i < 2; i++) {
                    var ex = ModEntities.SAFEGUARD_EXTERMINATOR.get().create(sl);
                    if (ex != null) {
                        ex.moveTo(this.getX() + (this.random.nextDouble() - 0.5) * 6.0, this.getY() + 1.0, this.getZ() + (this.random.nextDouble() - 0.5) * 6.0);
                        sl.addFreshEntity(ex);
                    }
                }
                sl.playSound(null, this.blockPosition(), ModSounds.NETWORK_ALERT.get(), SoundSource.HOSTILE, 1.5F, 1.0F);
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
            this.spawnAtLocation(new ItemStack(ModItems.DATA_CONDUCTOR.get(), 4));
            this.spawnAtLocation(new ItemStack(ModItems.GBE_MK2.get(), 1));
        }
    }

    // -------------------------------------------------------------------------
    // 2. O CONTRAPESO (Vertical Elevators Sector Boss — Gravity Slam Guardian)
    // -------------------------------------------------------------------------
    public static class CounterweightBoss extends PalimpsestBossBase {
        private int gravityTimer = 85;
        private int slamTimer = 130;

        public CounterweightBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "the_counterweight",
                    "O CONTRAPESO — Guardião do Poço Infinito",
                    BossEvent.BossBarColor.BLUE,
                    null,
                    "O Contrapeso: \"Sem o peso... o elevador nunca mais saberá onde parar...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 540.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.27D)
                    .add(Attributes.ATTACK_DAMAGE, 20.0D)
                    .add(Attributes.ARMOR, 16.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D)
                    .add(Attributes.FOLLOW_RANGE, 64.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, false));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (this.currentPhase == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
                announcePhase(sl, 2, "O CONTRAPESO — QUEDA LIVRE CINÉTICA",
                        "[POÇO INFINITO] Os cabos se romperam — O Contrapeso está distorcendo a gravidade do setor!");
            }

            LivingEntity target = this.getTarget();
            if (target == null) return;

            // Phase gravity pull: levitates the player into the air, then slams them down!
            if (--gravityTimer <= 0) {
                gravityTimer = (this.currentPhase == 2) ? 65 : 95;
                this.triggerSpecialAnim();
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 36, 2));
                sl.playSound(null, this.blockPosition(), ModSounds.RESONANCE_WAVE.get(), SoundSource.HOSTILE, 1.6F, 0.65F);
                broadcastBeam(sl, this.getEyePosition(), target.getEyePosition(), 2, 1);
            }

            if (--slamTimer <= 0) {
                slamTimer = (this.currentPhase == 2) ? 75 : 115;
                this.triggerSpecialAnim();
                sl.playSound(null, this.blockPosition(), ModSounds.PILEBUNKER_BLAST.get(), SoundSource.HOSTILE, 2.0F, 0.6F);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 0.5, this.getZ(), 2, 1.2, 0.3, 1.2, 0.0);
                sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), 32, 3.5, 0.4, 3.5, 0.18);
                AABB shock = this.getBoundingBox().inflate(9.5);
                for (LivingEntity victim : sl.getEntitiesOfClass(LivingEntity.class, shock)) {
                    if (victim == this) continue;
                    Vec3 push = victim.position().subtract(this.position()).normalize().scale(1.6).add(0, -0.8, 0);
                    victim.hurt(sl.damageSources().mobAttack(this), this.currentPhase >= 2 ? 18.0F : 13.0F);
                    victim.setDeltaMovement(push);
                    victim.hurtMarked = true;
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
            this.spawnAtLocation(new ItemStack(ModItems.BRASS_ALLOY.get(), 6));
            this.spawnAtLocation(new ItemStack(ModItems.GRAPPLING_HOOK.get(), 1));
        }
    }

    // -------------------------------------------------------------------------
    // 3. O CARTÓGRAFO IMPOSSÍVEL (Labyrinth Stairs Boss — Non-Euclidean Architect)
    // -------------------------------------------------------------------------
    public static class ImpossibleCartographerBoss extends PalimpsestBossBase {
        private int warpTimer = 70;
        private int illusionTimer = 170;

        public ImpossibleCartographerBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "impossible_cartographer",
                    "O CARTÓGRAFO IMPOSSÍVEL — Arquiteto Piranesi",
                    BossEvent.BossBarColor.PURPLE,
                    null,
                    "O Cartógrafo: \"Eu desenhei a escada que levava para fora... mas o mapa dobrou sobre mim...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 500.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.32D)
                    .add(Attributes.ATTACK_DAMAGE, 16.0D)
                    .add(Attributes.ARMOR, 12.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                    .add(Attributes.FOLLOW_RANGE, 64.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (this.currentPhase == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
                announcePhase(sl, 2, "O CARTÓGRAFO IMPOSSÍVEL — PARADOXO EUCLIDIANO",
                        "[ESCADAS INFINITAS] As coordenadas se inverteram! O Cartógrafo está dobrando o espaço da arena!");
            }

            LivingEntity target = this.getTarget();
            if (target == null) return;

            // Non-Euclidean blink teleport + spatial orientation disorientation beam!
            if (--warpTimer <= 0) {
                warpTimer = (this.currentPhase == 2) ? 45 : 75;
                this.triggerSpecialAnim();
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double dist = 7.0 + this.random.nextDouble() * 5.0;
                double tx = target.getX() + Math.cos(angle) * dist;
                double tz = target.getZ() + Math.sin(angle) * dist;
                double ty = target.getY();

                sl.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.5, this.getZ(), 28, 0.6, 1.2, 0.6, 0.15);
                this.teleportTo(tx, ty, tz);
                sl.sendParticles(ParticleTypes.END_ROD, tx, ty + 1.5, tz, 24, 0.5, 1.2, 0.5, 0.08);
                sl.playSound(null, this.blockPosition(), ModSounds.PHASE_DASH.get(), SoundSource.HOSTILE, 1.4F, 0.8F);

                broadcastBeam(sl, this.getEyePosition(), target.getEyePosition(), 2, 2);
                target.hurt(sl.damageSources().magic(), this.currentPhase >= 2 ? 14.0F : 10.0F);
                target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0));
                if (this.currentPhase >= 2) {
                    // Gently rotate player's look yaw 180 degrees to evoke Piranesi labyrinth disorientation!
                    target.setYRot(target.getYRot() + 180.0F);
                }
            }

            if (--illusionTimer <= 0) {
                illusionTimer = 220;
                var wraith = ModEntities.ENERGY_WRAITH.get().create(sl);
                if (wraith != null) {
                    wraith.moveTo(this.getX() + 3.0, this.getY() + 1.0, this.getZ() + 3.0);
                    sl.addFreshEntity(wraith);
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
            this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get(), 3));
            this.spawnAtLocation(new ItemStack(ModItems.KINETIC_PHASE_SHIELD.get(), 1));
        }
    }
}
