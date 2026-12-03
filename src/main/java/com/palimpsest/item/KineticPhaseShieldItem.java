package com.palimpsest.item;

import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 3D Animated Kinetic Phase Shield:
 * Projects a golden holographic kinetic barrier granting intense damage mitigation, deflecting projectiles,
 * and unleashing a radial kinetic shockwave against surrounding hostiles.
 */
public class KineticPhaseShieldItem extends PalimpsestGeoWeaponItem {

    public KineticPhaseShieldItem(Properties properties) {
        super("kinetic_phase_shield", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            triggerFireAnim(sl, player, stack);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1));

            // Radial golden shockwave + projectile deflection!
            AABB area = player.getBoundingBox().inflate(7.0);
            for (LivingEntity hostile : sl.getEntitiesOfClass(LivingEntity.class, area)) {
                if (hostile == player) continue;
                Vec3 away = hostile.position().subtract(player.position());
                if (away.lengthSqr() < 0.01) away = new Vec3(1, 0, 0);
                Vec3 push = away.normalize().scale(1.9).add(0, 0.45, 0);
                hostile.hurt(sl.damageSources().magic(), 10.0F);
                hostile.setDeltaMovement(push);
                hostile.hurtMarked = true;
            }
            for (Projectile proj : sl.getEntitiesOfClass(Projectile.class, area)) {
                proj.setDeltaMovement(proj.getDeltaMovement().scale(-1.5));
                proj.hurtMarked = true;
            }

            for (int i = 0; i < 24; i++) {
                double a = (i / 24.0) * Math.PI * 2.0;
                sl.sendParticles(ParticleTypes.END_ROD,
                        player.getX() + Math.cos(a) * 2.2,
                        player.getY() + 1.1,
                        player.getZ() + Math.sin(a) * 2.2,
                        2, 0.1, 0.25, 0.1, 0.04);
            }

            sl.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SHIELD_BLOCK.get(), SoundSource.PLAYERS, 1.3F, 1.0F);
            player.displayClientMessage(Component.literal("[ESCUDO CINÉTICO] Barreira de fase ativada (Resistência IV + Reflexão)!").withStyle(ChatFormatting.GOLD), true);
            player.getCooldowns().addCooldown(this, 90);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Escudo Cinético de Fase 3D").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clique Direito projeta barreira holográfica: Resistência IV, Absorção e onda repulsora.").withStyle(ChatFormatting.GRAY));
    }
}
