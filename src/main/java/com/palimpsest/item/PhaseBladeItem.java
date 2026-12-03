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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 3D Animated Quantum Phase Blade.
 */
public class PhaseBladeItem extends PalimpsestGeoWeaponItem {

    public PhaseBladeItem(Properties properties) {
        super("phase_blade", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFireAnim(serverLevel, player, stack);
            Vec3 start = player.position();
            Vec3 dir = player.getLookAngle().normalize();
            Set<Integer> sliced = new HashSet<>();

            Vec3 dashEnd = start;
            for (double d = 1.0; d <= 10.5; d += 0.75) {
                Vec3 p = start.add(dir.scale(d));
                net.minecraft.core.BlockPos bp = net.minecraft.core.BlockPos.containing(p.x, p.y + 0.5, p.z);
                if (!serverLevel.getBlockState(bp).isAir() && !serverLevel.getBlockState(bp.above()).isAir()) {
                    break;
                }
                dashEnd = p;
                serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 1.0, p.z, 3, 0.2, 0.4, 0.2, 0.02);
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.9))) {
                    if (victim == player || !sliced.add(victim.getId())) continue;
                    victim.hurt(serverLevel.damageSources().playerAttack(player), 20.0F);
                    serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY() + 1.0, victim.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
                }
            }

            player.teleportTo(dashEnd.x, dashEnd.y + 0.2, dashEnd.z);
            player.fallDistance = 0.0F;
            serverLevel.playSound(null, dashEnd.x, dashEnd.y, dashEnd.z,
                    ModSounds.PHASE_DASH.get(), SoundSource.PLAYERS, 1.1F, 1.25F);
            player.getCooldowns().addCooldown(this, 24);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Lâmina de Fase Quântica 3D").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Clique Direito executa um avanço quântico de 10m fatiando todos no caminho.").withStyle(ChatFormatting.GRAY));
    }
}
