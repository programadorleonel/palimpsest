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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 3D Animated Heavy Industrial Thermal Plasma Cutter.
 */
public class PlasmaCutterItem extends PalimpsestGeoWeaponItem {

    public PlasmaCutterItem(Properties properties) {
        super("plasma_cutter", properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return 14.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFireAnim(serverLevel, player, stack);
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();

            for (double angle = -1.0; angle <= 1.0; angle += 0.12) {
                Vec3 rotated = look.yRot((float) angle);
                for (double r = 1.5; r <= 6.5; r += 0.8) {
                    Vec3 p = eye.add(rotated.scale(r)).add(0, -0.25, 0);
                    serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.02);
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.05);
                }
            }

            AABB cone = player.getBoundingBox().inflate(6.8);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, cone)) {
                if (victim == player) continue;
                Vec3 toVictim = victim.position().subtract(player.position()).normalize();
                if (toVictim.dot(look) > 0.35) {
                    victim.hurt(serverLevel.damageSources().onFire(), 18.0F);
                    victim.igniteForSeconds(5);
                    victim.setDeltaMovement(victim.getDeltaMovement().add(toVictim.scale(0.85).add(0, 0.25, 0)));
                    victim.hurtMarked = true;
                }
            }

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PLASMA_SLASH.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
            player.getCooldowns().addCooldown(this, 22);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Cortador de Plasma Térmico Industrial 3D").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Minera concreto/aço rapidamente | Clique Direito libera arco térmico de 120°.").withStyle(ChatFormatting.GRAY));
    }
}
