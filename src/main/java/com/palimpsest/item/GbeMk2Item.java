package com.palimpsest.item;

import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 3D Animated Heavy Twin-Core Gravitational Beam Emitter Mk-II (Canhão Pesado GBE Mk-II).
 * Rapid-cycling heavy variant firing sustained Level 3/4 twin gravitational discharges with recoil vents.
 */
public class GbeMk2Item extends PalimpsestGeoWeaponItem {

    public GbeMk2Item(Properties properties) {
        super("gbe_mk2", properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && level.getGameTime() % 16 == 0) {
            int e = GravitationalBeamEmitterItem.getEnergy(stack);
            if (e < GravitationalBeamEmitterItem.MAX_ENERGY) {
                GravitationalBeamEmitterItem.setEnergy(stack, Math.min(GravitationalBeamEmitterItem.MAX_ENERGY, e + 4));
            }
        }
    }

    public static void cycleMode(net.minecraft.server.level.ServerPlayer player, ItemStack stack) {
        int current = GravitationalBeamEmitterItem.getPowerLevel(stack);
        setModeDirect(player, stack, (current >= 4) ? 2 : 4);
    }

    public static void setModeDirect(net.minecraft.server.level.ServerPlayer player, ItemStack stack, int tier) {
        int next = (tier >= 4) ? 4 : 2;
        GravitationalBeamEmitterItem.setPowerLevel(stack, next);
        if (stack.getItem() instanceof GbeMk2Item mk2) {
            mk2.triggerModeSwitchAnim(player.serverLevel(), player, stack);
        }
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, next == 4 ? 1.4F : 0.9F);
        player.displayClientMessage(Component.literal("[GBE Mk-II] Modo: "
                + (next == 4 ? "SOBRECARGA DUPLA (Nível 4)" : "FEIXE PESADO (Nível 2)"))
                .withStyle(next == 4 ? ChatFormatting.DARK_RED : ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        int power = Math.max(2, GravitationalBeamEmitterItem.getPowerLevel(stack));
        int cost = power >= 4 ? 50 : 20;
        if (!player.getAbilities().instabuild && GravitationalBeamEmitterItem.getEnergy(stack) < cost) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("[GBE Mk-II] Capacitor descarregado ("
                        + GravitationalBeamEmitterItem.getEnergy(stack) + "/" + cost + "%).").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel sl) {
            if (!player.getAbilities().instabuild) {
                GravitationalBeamEmitterItem.setEnergy(stack, GravitationalBeamEmitterItem.getEnergy(stack) - cost);
            }
            triggerFireAnim(sl, player, stack);
            sl.playSound(null, player.blockPosition(), ModSounds.GBE_CHARGE.get(), SoundSource.PLAYERS, 0.8F, 1.35F);
            GravitationalBeamEmitterItem.fireGravitationalBeam(sl, player, power);
            player.getCooldowns().addCooldown(this, power >= 4 ? 42 : 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(GravitationalBeamEmitterItem.getEnergy(stack) * 13.0F / GravitationalBeamEmitterItem.MAX_ENERGY); }

    @Override
    public int getBarColor(ItemStack stack) { return GravitationalBeamEmitterItem.getPowerLevel(stack) >= 4 ? 0xFF3344 : 0x5CE6FF; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Canhão Gravitacional Pesado GBE Mk-II (3D)").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Disparo rápido de núcleo duplo | Tecla [ALT] alterna Sobrecarga Nível 4.").withStyle(ChatFormatting.GRAY));
    }
}
