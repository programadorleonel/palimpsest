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
 * 3D Animated Electro-Fisher Rail Rifle (inspired by the BLAME! film):
 * Rapid-fire piercing electromagnetic lance that chains lightning across nearby enemies and stuns machines.
 */
public class ElectroRifleItem extends PalimpsestGeoWeaponItem {

    public ElectroRifleItem(Properties properties) {
        super("electro_rifle", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerFireAnim(serverLevel, player, stack);
            Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.6));
            Vec3 dir = player.getLookAngle().normalize();
            double range = 52.0;
            Vec3 end = start.add(dir.scale(range));
            Set<Integer> hit = new HashSet<>();

            for (double d = 1.0; d <= range; d += 0.7) {
                Vec3 p = start.add(dir.scale(d));
                if (!serverLevel.getBlockState(net.minecraft.core.BlockPos.containing(p)).isAir()) {
                    end = p;
                    break;
                }
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.1))) {
                    if (target == player || !hit.add(target.getId())) continue;
                    target.hurt(serverLevel.damageSources().lightningBolt(), 16.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                    int chained = 0;
                    for (LivingEntity arc : serverLevel.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(7.5))) {
                        if (arc == player || !hit.add(arc.getId())) continue;
                        arc.hurt(serverLevel.damageSources().lightningBolt(), 10.0F);
                        arc.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                        broadcastBeam(serverLevel, target.getEyePosition(), arc.getEyePosition(), 1, 1);
                        if (++chained >= 3) break;
                    }
                }
            }

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.RAILGUN_FIRE.get(), SoundSource.PLAYERS, 1.3F, 1.05F);
            broadcastBeam(serverLevel, start, end, 1, 1);
            player.getCooldowns().addCooldown(this, 14);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void broadcastBeam(ServerLevel level, Vec3 a, Vec3 b, int power, int style) {
        BeamVisualPayload payload = new BeamVisualPayload(a.x, a.y, a.z, b.x, b.y, b.z, power, style);
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(a) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, payload);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Rifle Eletromagnético 3D dos Pescadores (Estilo BLAME!)").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Dispara feixe perfurante com arcos elétricos em cadeia e atordoamento.").withStyle(ChatFormatting.GRAY));
    }
}
