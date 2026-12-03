package com.palimpsest.entity;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * All 4 Sector Sub-Bosses and 3 Sector Main Bosses from Section 6 of the PALIMPSEST GDD.
 */
public final class SectorBossEntities {

    private SectorBossEntities() {}

    // =========================================================================
    // 1. SETOR CLÁSSICO — Subchefe: O Lictor & Chefe: MNEMOSYNE, o Arquivo Vivo
    // =========================================================================
    public static class LictorSubBoss extends PalimpsestBossBase {
        private int wallTimer = 90;

        public LictorSubBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "the_lictor", "O Lictor — Guarda do Império Esquecido",
                    BossEvent.BossBarColor.WHITE, null,
                    "O Lictor fragmenta-se em pó de mármore... \"...Imperium... aeternum...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 220.0D).add(Attributes.MOVEMENT_SPEED, 0.23D)
                    .add(Attributes.ATTACK_DAMAGE, 14.0D).add(Attributes.ARMOR, 14.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).add(Attributes.FOLLOW_RANGE, 48.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl) || this.getTarget() == null) return;
            // Arena walls gradually close in with living marble pillars!
            if (--wallTimer <= 0) {
                wallTimer = 110;
                this.triggerSpecialAnim();
                BlockPos center = this.getTarget().blockPosition();
                int r = Math.max(4, (int) (10 * (this.getHealth() / this.getMaxHealth())));
                for (int a = 0; a < 4; a++) {
                    double ang = a * Math.PI * 0.5 + this.random.nextDouble() * 0.5;
                    BlockPos p = center.offset((int) (Math.cos(ang) * r), 0, (int) (Math.sin(ang) * r));
                    for (int dy = 0; dy < 4; dy++) {
                        if (sl.getBlockState(p.above(dy)).isAir()) {
                            sl.setBlock(p.above(dy), ModBlocks.CLASSICAL_MARBLE.get().defaultBlockState(), 3);
                        }
                    }
                }
                sl.playSound(null, center, ModSounds.BOSS_PHASE.get(), SoundSource.HOSTILE, 1.3F, 0.7F);
            }
        }
    }

    public static class MnemosyneBoss extends PalimpsestBossBase {
        private int skillTimer = 60;

        public MnemosyneBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "mnemosyne", "MNEMOSYNE — O Arquivo Vivo",
                    BossEvent.BossBarColor.YELLOW, "classical",
                    "As páginas metálicas de Alexandria cessam... \"...Eu só queria preservar você para sempre...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 360.0D).add(Attributes.MOVEMENT_SPEED, 0.27D)
                    .add(Attributes.ATTACK_DAMAGE, 12.0D).add(Attributes.ARMOR, 10.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D).add(Attributes.FOLLOW_RANGE, 56.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            float hp = this.getHealth() / this.getMaxHealth();
            this.bossEvent.setProgress(hp);
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (currentPhase == 1 && hp < 0.66F) {
                announcePhase(sl, 2, "MNEMOSYNE — Fase 2: Reescrita Geométrica",
                        "MNEMOSYNE começa a reescrever a própria sala em pilares de mármore e inscrições!");
            } else if (currentPhase == 2 && hp < 0.33F) {
                announcePhase(sl, 3, "MNEMOSYNE — Fase 3: Absorção de Registro",
                        "MNEMOSYNE tenta puxar você para o arquivo eterno...");
            }

            LivingEntity target = this.getTarget();
            if (target != null && --skillTimer <= 0) {
                skillTimer = (currentPhase == 3) ? 45 : 65;
                this.triggerSpecialAnim();
                Vec3 start = this.getEyePosition();
                Vec3 end = target.getEyePosition();
                // Phase 1+: lethal metallic script beam projectiles
                target.hurt(sl.damageSources().indirectMagic(this, this), 9.0F + currentPhase * 2.5F);
                sendBeam(sl, start, end, 2, 2);

                // Phase 2+: dynamically rewrites room with marble inscription pillars
                if (currentPhase >= 2) {
                    BlockPos rp = target.blockPosition().offset(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4);
                    for (int dy = 0; dy < 5; dy++) {
                        if (sl.getBlockState(rp.above(dy)).isAir()) {
                            sl.setBlock(rp.above(dy), ModBlocks.CARVED_INSCRIPTION.get().defaultBlockState(), 3);
                        }
                    }
                }
                // Phase 3: gravitational archival pull trying to absorb player
                if (currentPhase == 3) {
                    Vec3 pull = this.position().subtract(target.position()).normalize().scale(1.1);
                    target.setDeltaMovement(target.getDeltaMovement().add(pull));
                    target.hurtMarked = true;
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource s, boolean recent) {
            super.dropCustomDeathLoot(level, s, recent);
            this.spawnAtLocation(new ItemStack(ModItems.CLASSICAL_SEAL.get()));
            this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get(), 3));
        }
    }

    // =========================================================================
    // 2. SETOR VITORIANO — Subchefe: O Inspetor & Chefe: A Máquina-Mãe
    // =========================================================================
    public static class InspectorSubBoss extends PalimpsestBossBase {
        private int fogTimer = 70;

        public InspectorSubBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "the_inspector", "O Inspetor — Engenheiro da Névoa",
                    BossEvent.BossBarColor.PURPLE, null,
                    "O Inspetor solta a bengala... a névoa de vapor dissipa-se em silêncio.");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 240.0D).add(Attributes.MOVEMENT_SPEED, 0.28D)
                    .add(Attributes.ATTACK_DAMAGE, 12.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.FOLLOW_RANGE, 52.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl) || this.getTarget() == null) return;

            if (--fogTimer <= 0) {
                fogTimer = 120;
                this.triggerSpecialAnim();
                // Releases teleport-jamming steam fog + summons Steam Automaton drone
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 1.5, this.getZ(), 45, 4.0, 2.0, 4.0, 0.04);
                for (ServerPlayer sp : sl.players()) {
                    if (sp.distanceToSqr(this) < 625.0) {
                        var updated = sp.getData(ModAttachments.PROGRESS).withTeleportJam(200);
                        sp.setData(ModAttachments.PROGRESS, updated);
                        PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
                    }
                }
                if (sl.getEntitiesOfClass(SectorDefenseEntities.SteamAutomatonEntity.class, this.getBoundingBox().inflate(24)).size() < 3) {
                    var drone = ModEntities.STEAM_AUTOMATON.get().create(sl);
                    if (drone != null) {
                        drone.moveTo(this.getX() + 3, this.getY(), this.getZ() + 3);
                        drone.setTarget(this.getTarget());
                        sl.addFreshEntity(drone);
                    }
                }
            }
        }
    }

    public static class MotherMachineBoss extends PalimpsestBossBase {
        private int skillTimer = 65;

        public MotherMachineBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "mother_machine", "A Máquina-Mãe — Primeira Fornalha",
                    BossEvent.BossBarColor.RED, "victorian",
                    "Os pistões param após séculos de agonia... \"...Obrigada... finalmente silêncio...\"");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 420.0D).add(Attributes.MOVEMENT_SPEED, 0.21D)
                    .add(Attributes.ATTACK_DAMAGE, 16.0D).add(Attributes.ARMOR, 14.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 56.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            float hp = this.getHealth() / this.getMaxHealth();
            this.bossEvent.setProgress(hp);
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (currentPhase == 1 && hp < 0.66F) {
                announcePhase(sl, 2, "A Máquina-Mãe — Fase 2: Fragmentação Autônoma",
                        "A Máquina-Mãe destaca peças vivas de seu próprio chassi!");
                for (int i = 0; i < 2; i++) {
                    var part = ModEntities.STEAM_AUTOMATON.get().create(sl);
                    if (part != null) {
                        part.moveTo(this.getX() + (i == 0 ? 4 : -4), this.getY(), this.getZ());
                        part.setTarget(this.getTarget());
                        sl.addFreshEntity(part);
                    }
                }
            } else if (currentPhase == 2 && hp < 0.33F) {
                announcePhase(sl, 3, "A Máquina-Mãe — Fase 3: Estilhaços de Dor",
                        "Ela arremessa suas próprias engrenagens despedaçadas como projéteis!");
            }

            LivingEntity target = this.getTarget();
            if (target != null && --skillTimer <= 0) {
                skillTimer = (currentPhase == 3) ? 40 : 75;
                this.triggerSpecialAnim();
                sl.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.5, this.getZ(), 5, 2.0, 1.0, 2.0, 0.1);
                sl.playSound(null, this.blockPosition(), ModSounds.PILEBUNKER_BLAST.get(), SoundSource.HOSTILE, 1.8F, 0.7F);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(currentPhase == 3 ? 14.0 : 8.0))) {
                    if (e == this || e instanceof SectorDefenseEntities.SteamAutomatonEntity) continue;
                    e.hurt(sl.damageSources().mobAttack(this), 10.0F + currentPhase * 3.0F);
                    Vec3 kb = e.position().subtract(this.position()).normalize().scale(1.4);
                    e.setDeltaMovement(e.getDeltaMovement().add(kb.x, 0.45, kb.z));
                    e.hurtMarked = true;
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource s, boolean recent) {
            super.dropCustomDeathLoot(level, s, recent);
            this.spawnAtLocation(new ItemStack(ModItems.VICTORIAN_CORE.get()));
            this.spawnAtLocation(new ItemStack(ModItems.STEAM_PILEBUNKER.get()));
        }
    }

    // =========================================================================
    // 3. SETOR AQUÁTICO — Subchefe: O Mergulhador & Chefe: Leviathan do Duto
    // =========================================================================
    public static class DiverSubBoss extends PalimpsestBossBase {
        public DiverSubBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "the_diver", "O Mergulhador — Escafandria Fundida",
                    BossEvent.BossBarColor.BLUE, null,
                    "O visor de bronze racha e a pressão recua... o ar retorna à câmara.");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 240.0D).add(Attributes.MOVEMENT_SPEED, 0.25D)
                    .add(Attributes.ATTACK_DAMAGE, 13.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.FOLLOW_RANGE, 48.0D);
        }

        @Override
        public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) { return false; }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1D, true));
            this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.8D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            // Unique oxygen-drain mechanic inside his arena!
            if (this.level() instanceof ServerLevel sl && this.tickCount % 10 == 0) {
                for (ServerPlayer sp : sl.players()) {
                    if (!sp.isCreative() && sp.distanceToSqr(this) < 256.0) {
                        int air = Math.max(-20, sp.getAirSupply() - 28);
                        sp.setAirSupply(air);
                        if (air <= -15) sp.hurt(sl.damageSources().drown(), 2.5F);
                    }
                }
            }
        }
    }

    public static class DuctLeviathanBoss extends PalimpsestBossBase {
        private int floodTimer = 70;

        public DuctLeviathanBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "duct_leviathan", "Leviathan do Duto — Abismo Vivo",
                    BossEvent.BossBarColor.BLUE, "aquatic",
                    "As águas negras acalmam-se ao redor da carcaça colosal... o aqueduto silencia.");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 400.0D).add(Attributes.MOVEMENT_SPEED, 0.30D)
                    .add(Attributes.ATTACK_DAMAGE, 15.0D).add(Attributes.ARMOR, 12.0D)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D).add(Attributes.FOLLOW_RANGE, 56.0D);
        }

        @Override
        public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) { return false; }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
            this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.85D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            float hp = this.getHealth() / this.getMaxHealth();
            this.bossEvent.setProgress(hp);
            if (!(this.level() instanceof ServerLevel sl)) return;

            if (currentPhase == 1 && hp < 0.66F) {
                announcePhase(sl, 2, "Leviathan do Duto — Fase 2: Inundação do Canal",
                        "As válvulas rompem! Água negra começa a inundar a plataforma!");
            } else if (currentPhase == 2 && hp < 0.33F) {
                announcePhase(sl, 3, "Leviathan do Duto — Fase 3: Corpo Completo",
                        "O Leviathan revela sua verdadeira escala — você esteve dentro do território dele o tempo todo!");
            }

            LivingEntity target = this.getTarget();
            if (target != null && --floodTimer <= 0) {
                floodTimer = (currentPhase == 3) ? 50 : 80;
                this.triggerSpecialAnim();
                if (currentPhase >= 2) {
                    BlockPos base = target.blockPosition();
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            BlockPos wp = base.offset(dx, 0, dz);
                            if (sl.getBlockState(wp).isAir()) sl.setBlock(wp, Blocks.WATER.defaultBlockState(), 3);
                        }
                    }
                }
                Vec3 lunge = target.position().subtract(this.position()).normalize().scale(1.1);
                this.setDeltaMovement(lunge.x, 0.35, lunge.z);
                this.hurtMarked = true;
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource s, boolean recent) {
            super.dropCustomDeathLoot(level, s, recent);
            this.spawnAtLocation(new ItemStack(ModItems.AQUATIC_PEARL.get()));
            this.spawnAtLocation(new ItemStack(ModItems.RESONANCE_CANNON.get()));
        }
    }

    // =========================================================================
    // 4. SETOR ABISSAL — Subchefe: O Primeiro Erro (2089 Collapse Loop)
    // =========================================================================
    public static class FirstErrorSubBoss extends PalimpsestBossBase {
        private int warpTimer = 55;

        public FirstErrorSubBoss(EntityType<? extends Monster> type, Level level) {
            super(type, level, "the_first_error", "O Primeiro Erro — Gravação 2089",
                    BossEvent.BossBarColor.RED, null,
                    "A gravação do colapso de 2089 finalmente para de repetir...");
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.MOVEMENT_SPEED, 0.34D)
                    .add(Attributes.ATTACK_DAMAGE, 15.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.FOLLOW_RANGE, 60.0D);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (!(this.level() instanceof ServerLevel sl) || this.getTarget() == null) return;

            if (--warpTimer <= 0) {
                warpTimer = 75;
                this.triggerSpecialAnim();
                // Scrambles teleportation & folds gravity on players!
                for (ServerPlayer sp : sl.players()) {
                    if (sp.distanceToSqr(this) < 625.0) {
                        var updated = sp.getData(ModAttachments.PROGRESS).withTeleportJam(220);
                        sp.setData(ModAttachments.PROGRESS, updated);
                        PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
                        sp.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 1));
                    }
                }
                // Short spatial flicker around target
                Vec3 t = this.getTarget().position();
                double ang = this.random.nextDouble() * Math.PI * 2;
                this.teleportTo(t.x + Math.cos(ang) * 5.0, t.y + 0.5, t.z + Math.sin(ang) * 5.0);
                sl.playSound(null, this.blockPosition(), ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.HOSTILE, 1.2F, 0.65F);
            }
        }
    }

    private static void sendBeam(ServerLevel sl, Vec3 a, Vec3 b, int power, int style) {
        BeamVisualPayload payload = new BeamVisualPayload(a.x, a.y, a.z, b.x, b.y, b.z, power, style);
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(a) < 120.0 * 120.0) PacketDistributor.sendToPlayer(sp, payload);
        }
    }
}
