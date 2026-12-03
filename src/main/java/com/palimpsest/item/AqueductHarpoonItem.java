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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * 3D Animated Aqueduct Hydraulic Harpoon:
 * Fires a high-pressure tethered lance that deals massive underwater bonus damage and reels targets in!
 */
public class AqueductHarpoonItem extends PalimpsestGeoWeaponItem {

    public AqueductHarpoonItem(Properties properties) {
        super("aqueduct_harpoon", properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            triggerFireAnim(sl, player, stack);
            Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.7));
            Vec3 dir = player.getLookAngle().normalize();
            double range = 38.0;
            Vec3 end = start.add(dir.scale(range));

            for (double d = 1.0; d <= range; d += 0.75) {
                Vec3 p = start.add(dir.scale(d));
                if (!sl.getBlockState(BlockPos.containing(p)).isAir() && sl.getBlockState(BlockPos.containing(p)).blocksMotion()) {
                    end = p;
                    break;
                }
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.2));
                boolean hitAny = false;
                for (LivingEntity victim : targets) {
                    if (victim == player) continue;
                    float dmg = (victim.isInWater() || player.isInWater()) ? 34.0F : 22.0F;
                    victim.hurt(sl.damageSources().trident(player, player), dmg);
                    // Reel enemy cleanly toward the hunter!
                    Vec3 pull = player.position().subtract(victim.position()).normalize().scale(1.65).add(0, 0.35, 0);
                    victim.setDeltaMovement(pull);
                    victim.hurtMarked = true;
                    sl.sendParticles(ParticleTypes.BUBBLE, victim.getX(), victim.getY() + 1.0, victim.getZ(), 16, 0.4, 0.5, 0.4, 0.08);
                    sl.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0, victim.getZ(), 10, 0.3, 0.3, 0.3, 0.12);
                    end = victim.getEyePosition();
                    hitAny = true;
                    break;
                }
                if (hitAny) break;
            }

            sl.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.HARPOON_FIRE.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
            BeamVisualPayload payload = new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, 1, 1);
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(start) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, payload);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Arpão Hidráulico dos Aquedutos 3D").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Perfura e puxa inimigos (dano massivo submerso contra o Leviathan!).").withStyle(ChatFormatting.GRAY));
    }
}
