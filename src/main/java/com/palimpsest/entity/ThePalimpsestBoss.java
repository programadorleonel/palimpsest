package com.palimpsest.entity;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * CHEFE FINAL — O PALIMPSEST (4 Phases + Interactive Ending A [DESTRUIR] / Ending B [INTEGRAR]!)
 *  - Phase 1: Memória Clássica (marble floor + Stone Sentinel echoes)
 *  - Phase 2: Memória Industrial (real-time brass gear pillars + Steam Automaton fragments)
 *  - Phase 3: Memória Abissal (blindness/darkness audio-driven battle!)
 *  - Phase 4: Síntese (stops attacking, reveals the Great Truth, offers clickable [DESTRUIR] or [INTEGRAR])
 */
public class ThePalimpsestBoss extends PalimpsestBossBase {

    private int phaseSkillTimer = 60;
    private boolean synthesisOffered = false;

    public ThePalimpsestBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, "the_palimpsest", "O PALIMPSEST — Fase 1: Memória Clássica",
                BossEvent.BossBarColor.YELLOW, "palimpsest",
                "[O PALIMPSEST] O ciclo silencia...");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D).add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D).add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, true) {
            @Override
            public boolean canUse() { return currentPhase < 4 && super.canUse(); }
            @Override
            public boolean canContinueToUse() { return currentPhase < 4 && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 28.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        float hp = this.getHealth() / this.getMaxHealth();
        this.bossEvent.setProgress(hp);
        if (!(this.level() instanceof ServerLevel sl)) return;

        if (currentPhase == 1 && hp < 0.72F) {
            announcePhase(sl, 2, "O PALIMPSEST — Fase 2: Memória Industrial",
                    "[O PALIMPSEST] Engrenagens atravessam o espaço... a sala se reconstrói em tempo real!");
        } else if (currentPhase == 2 && hp < 0.44F) {
            announcePhase(sl, 3, "O PALIMPSEST — Fase 3: Memória Abissal",
                    "[O PALIMPSEST] Tudo desaparece. Ouça o eco para sobreviver...");
        } else if (currentPhase == 3 && hp < 0.18F) {
            announcePhase(sl, 4, "O PALIMPSEST — Fase 4: SÍNTESE",
                    "[O PALIMPSEST] ...Eu parei de atacar. Eu nunca odiei vocês. Eu só quis preservar a humanidade para sempre.");
            this.setTarget(null);
            offerEndingChoice(sl);
        }

        // Phase 4: Peaceful golden aura waiting for player's Ending A or Ending B choice!
        if (currentPhase == 4) {
            if (this.tickCount % 6 == 0) {
                sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 10, 1.5, 1.8, 1.5, 0.03);
            }
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || --phaseSkillTimer > 0) return;

        if (currentPhase == 1) {
            // Memória Clássica: turns ground beneath into Classical Marble + summons ghost sentinel
            phaseSkillTimer = 95;
            this.triggerSpecialAnim();
            BlockPos bp = this.blockPosition().below();
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos fp = bp.offset(dx, 0, dz);
                    if (!sl.getBlockState(fp).isAir()) sl.setBlock(fp, ModBlocks.CLASSICAL_MARBLE.get().defaultBlockState(), 3);
                }
            }
            if (sl.getEntitiesOfClass(SectorDefenseEntities.StoneSentinelEntity.class, this.getBoundingBox().inflate(24)).size() < 2) {
                var ghost = ModEntities.STONE_SENTINEL.get().create(sl);
                if (ghost != null) {
                    ghost.moveTo(this.getX() + 4, this.getY(), this.getZ());
                    ghost.setTarget(target);
                    sl.addFreshEntity(ghost);
                }
            }
        } else if (currentPhase == 2) {
            // Memória Industrial: rebuilds Brass Gearwork pillars & fires steam blast
            phaseSkillTimer = 75;
            this.triggerSpecialAnim();
            BlockPos rp = target.blockPosition().offset(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4);
            for (int dy = 0; dy < 4; dy++) {
                if (sl.getBlockState(rp.above(dy)).isAir()) sl.setBlock(rp.above(dy), ModBlocks.BRASS_GEARWORK.get().defaultBlockState(), 3);
            }
            sl.playSound(null, this.blockPosition(), ModSounds.PILEBUNKER_BLAST.get(), SoundSource.HOSTILE, 1.8F, 0.75F);
            Vec3 knock = target.position().subtract(this.position()).normalize().scale(1.3);
            target.hurt(sl.damageSources().mobAttack(this), 12.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(knock.x, 0.4, knock.z));
            target.hurtMarked = true;
        } else if (currentPhase == 3) {
            // Memória Abissal: darkness/blindness audio-driven battle!
            phaseSkillTimer = 70;
            this.triggerSpecialAnim();
            sl.playSound(null, this.blockPosition(), ModSounds.AMBIENT_ABYSSAL.get(), SoundSource.HOSTILE, 2.2F, 0.8F);
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(this) < 900.0) {
                    sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                }
            }
            Vec3 strike = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(strike.x * 1.1, 0.25, strike.z * 1.1);
            this.hurtMarked = true;
        }
    }

    private void offerEndingChoice(ServerLevel sl) {
        if (synthesisOffered) return;
        synthesisOffered = true;
        sl.playSound(null, this.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.HOSTILE, 2.0F, 0.85F);

        Component header = Component.literal("\n========== [ SÍNTESE FINAL — ESCOLHA SEU DESTINO ] ==========")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        Component destroyBtn = Component.literal("  [DESTRUIR — ENDING A: Apagar este ciclo. O silêncio.]")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/palimpsest ending destroy")));
        Component integrateBtn = Component.literal("  [INTEGRAR — ENDING B: Entrar na Megaestrutura e tornar-se uma Anomalia NPC permanente!]")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/palimpsest ending integrate")));

        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(this) < 100.0 * 100.0) {
                sp.displayClientMessage(header, false);
                sp.displayClientMessage(destroyBtn, false);
                sp.displayClientMessage(integrateBtn, false);
            }
        }
    }
}
