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
 * 3D Animated Biomechanical Silicon Shard Rifle:
 * Fires a 3-beam crimson spread burst of accelerated silicon-life shards inflicting Wither II & armor-piercing damage.
 */
public class SiliconShardRifleItem extends PalimpsestGeoWeaponItem {

    public SiliconShardRifleItem(Properties properties) {
        super("silicon_shard_rifle", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            triggerFireAnim(sl, player, stack);
            Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.65));
            Vec3 baseDir = player.getLookAngle().normalize();
            float[] spreadYaw = {-0.075F, 0.0F, 0.075F};

            for (float yaw : spreadYaw) {
                Vec3 dir = baseDir.yRot(yaw);
                double range = 44.0;
                Vec3 end = start.add(dir.scale(range));
                Set<Integer> hit = new HashSet<>();

                for (double d = 1.0; d <= range; d += 0.8) {
                    Vec3 p = start.add(dir.scale(d));
                    if (!sl.getBlockState(BlockPos.containing(p)).isAir() && sl.getBlockState(BlockPos.containing(p)).blocksMotion()) {
                        end = p;
                        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 6, 0.15, 0.15, 0.15, 0.04);
                        break;
                    }
                    for (LivingEntity victim : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.0))) {
                        if (victim == player || !hit.add(victim.getId())) continue;
                        victim.hurt(sl.damageSources().wither(), 14.0F);
                        victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, victim.getX(), victim.getY() + 1.0, victim.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
                    }
                }
                BeamVisualPayload payload = new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 1, 0);
                for (ServerPlayer sp : sl.players()) {
                    if (sp.distanceToSqr(start) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, payload);
                }
            }

            sl.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SHARD_RIFLE_FIRE.get(), SoundSource.PLAYERS, 1.25F, 1.1F);
            player.getCooldowns().addCooldown(this, 16);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Rifle Biomecânico de Estilhaços de Silício 3D").withStyle(ChatFormatting.DARK_RED));
        tip.add(Component.literal("Dispara rajada tripla perfurante de cristais carmesins com Decomposição II.").withStyle(ChatFormatting.GRAY));
    }
}
