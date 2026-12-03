package com.palimpsest.entity;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Melancholic multi-phase Boss base for PALIMPSEST ("You are erasing an era that does not want to be forgotten").
 */
public abstract class PalimpsestBossBase extends PalimpsestMobBase {

    protected final ServerBossEvent bossEvent;
    protected int currentPhase = 1;
    private final String progressBossKey; // null for sub-bosses, "classical"/"victorian"/"aquatic"/"palimpsest" for main bosses
    private final String deathWhisper;

    protected PalimpsestBossBase(
            EntityType<? extends Monster> type,
            Level level,
            String animKey,
            String bossTitle,
            BossEvent.BossBarColor color,
            String progressBossKey,
            String deathWhisper
    ) {
        super(type, level, animKey);
        this.bossEvent = new ServerBossEvent(Component.literal(bossTitle), color, BossEvent.BossBarOverlay.NOTCHED_10);
        this.progressBossKey = progressBossKey;
        this.deathWhisper = deathWhisper;
        this.xpReward = (progressBossKey != null) ? 250 : 120;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double dist) { return false; }

    protected void announcePhase(ServerLevel level, int phase, String title, String message) {
        this.currentPhase = phase;
        this.triggerSpecialAnim();
        this.bossEvent.setName(Component.literal(title));
        level.playSound(null, this.blockPosition(), ModSounds.BOSS_PHASE.get(), SoundSource.HOSTILE, 2.2F, 0.9F);
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(this) < 80.0 * 80.0) {
                sp.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), false);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel sl) {
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(this) < 96.0 * 96.0) {
                    sp.displayClientMessage(Component.literal(this.deathWhisper).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), false);
                    if (this.progressBossKey != null) {
                        PalimpsestProgressData cur = sp.getData(ModAttachments.PROGRESS);
                        PalimpsestProgressData updated = cur.withBossDefeated(this.progressBossKey);
                        sp.setData(ModAttachments.PROGRESS, updated);
                        PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
                        if (updated.isAbyssalUnlocked() && !cur.isAbyssalUnlocked()) {
                            sp.displayClientMessage(
                                    Component.literal("[PALIMPSEST] TODAS AS ERAS FORAM SILENCIADAS — O SETOR ABISSAL ESTÁ DESBLOQUEADO NO TRANSLOCALIZADOR!")
                                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                                    false
                            );
                        }
                    }
                }
            }
        }
    }
}
