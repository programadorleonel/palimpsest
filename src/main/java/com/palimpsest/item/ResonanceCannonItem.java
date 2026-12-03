package com.palimpsest.item;

import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 3D Animated Acoustic Resonance Cannon.
 */
public class ResonanceCannonItem extends PalimpsestGeoWeaponItem {

    public ResonanceCannonItem(Properties properties) {
        super("resonance_cannon", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFireAnim(serverLevel, player, stack);
            Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.8));
            Vec3 dir = player.getLookAngle().normalize();
            Vec3 end = start.add(dir.scale(28.0));
            Set<Integer> hit = new HashSet<>();

            for (double d = 1.5; d <= 28.0; d += 1.2) {
                Vec3 p = start.add(dir.scale(d));
                double radius = 1.6 + d * 0.1;
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(radius))) {
                    if (victim == player || !hit.add(victim.getId())) continue;
                    victim.hurt(serverLevel.damageSources().sonicBoom(player), 15.0F);
                    victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                    victim.setDeltaMovement(victim.getDeltaMovement().add(dir.scale(1.8).add(0, 0.35, 0)));
                    victim.hurtMarked = true;
                }
            }

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.RESONANCE_WAVE.get(), SoundSource.PLAYERS, 1.5F, 0.85F);
            BeamVisualPayload payload = new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 2, 2);
            for (ServerPlayer sp : serverLevel.players()) {
                if (sp.distanceToSqr(start) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, payload);
            }
            player.getCooldowns().addCooldown(this, 30);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Canhão de Ressonância Acústica 3D").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Dispara ondas sônicas que empurram enxames e revelam inimigos no escuro.").withStyle(ChatFormatting.GRAY));
    }
}
