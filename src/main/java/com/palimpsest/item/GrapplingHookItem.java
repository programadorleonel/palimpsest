package com.palimpsest.item;

import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * 3D Animated Gravitational Grappling Hook:
 * Launches a quantum anchor cable up to 54 blocks onto any megastructure wall, bridge, or elevator shaft
 * and propels the player smoothly across colossal abysses with fall protection!
 */
public class GrapplingHookItem extends PalimpsestGeoWeaponItem {

    public GrapplingHookItem(Properties properties) {
        super("grappling_hook", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            Vec3 eye = player.getEyePosition();
            Vec3 dir = player.getLookAngle().normalize();
            Vec3 anchor = null;

            for (double d = 2.0; d <= 54.0; d += 0.65) {
                Vec3 p = eye.add(dir.scale(d));
                BlockPos bp = BlockPos.containing(p);
                if (!sl.getBlockState(bp).isAir() && sl.getBlockState(bp).blocksMotion()) {
                    anchor = p;
                    break;
                }
            }

            if (anchor == null) {
                player.displayClientMessage(Component.literal("[GANCHO] Nenhuma estrutura dentro de 54m.").withStyle(ChatFormatting.DARK_GRAY), true);
                return InteractionResultHolder.fail(stack);
            }

            triggerFireAnim(sl, player, stack);
            Vec3 delta = anchor.subtract(player.position());
            double dist = Math.min(54.0, delta.length());
            double speed = Math.min(2.85, 1.15 + dist * 0.042);
            Vec3 launch = delta.normalize().scale(speed).add(0.0, 0.42, 0.0);

            player.setDeltaMovement(launch);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 85, 0, false, false, false));

            sl.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.GRAPPLE_FIRE.get(), SoundSource.PLAYERS, 1.1F, 1.15F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, anchor.x, anchor.y, anchor.z, 14, 0.25, 0.25, 0.25, 0.08);
            BeamVisualPayload payload = new BeamVisualPayload(eye.x, eye.y - 0.15, eye.z, anchor.x, anchor.y, anchor.z, 1, 2);
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(eye) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, payload);
            }
            player.getCooldowns().addCooldown(this, 18);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Gancho Gravitacional de Travessia 3D").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Mira em qualquer parede/ponte (até 54m) e impulsiona com amortecimento de queda.").withStyle(ChatFormatting.GRAY));
    }
}
