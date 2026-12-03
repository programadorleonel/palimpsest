package com.palimpsest.item;

import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 3D Animated Victorian Pneumatic Steam Pilebunker.
 */
public class SteamPilebunkerItem extends PalimpsestGeoWeaponItem {

    public SteamPilebunkerItem(Properties properties) {
        super("steam_pilebunker", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFireAnim(serverLevel, player, stack);
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();

            for (double d = 1.0; d <= 5.5; d += 0.6) {
                Vec3 p = eye.add(look.scale(d));
                serverLevel.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 7, 0.35, 0.35, 0.35, 0.08);
                serverLevel.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 4, 0.25, 0.25, 0.25, 0.12);
            }

            Vec3 impactCenter = eye.add(look.scale(3.2));
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(impactCenter, impactCenter).inflate(3.0))) {
                if (victim == player) continue;
                victim.hurt(serverLevel.damageSources().playerAttack(player), 24.0F);
                victim.setDeltaMovement(victim.getDeltaMovement().add(look.scale(2.1).add(0, 0.45, 0)));
                victim.hurtMarked = true;
            }

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PILEBUNKER_BLAST.get(), SoundSource.PLAYERS, 1.4F, 0.9F);
            player.getCooldowns().addCooldown(this, 26);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Bate-Estacas Pneumático a Vapor 3D (Setor Vitoriano)").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clique Direito dispara pistão de vapor esmagador de blindagem com alto recuo.").withStyle(ChatFormatting.GRAY));
    }
}
