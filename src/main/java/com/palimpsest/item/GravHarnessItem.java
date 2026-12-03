package com.palimpsest.item;

import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.VerticalStratumEngine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Soulbound Permanent Vertical Traversal & Anti-Fall Device (Cinto Gravitacional de Travessia).
 *  - Stays permanently bound to the player's inventory (cannot be dropped, preserved on death/respawn!).
 *  - Passively cancels 100% of ALL fall damage while in inventory!
 *  - Right-Click: Ascend to upper floor (+64m / +128m / +256m / +512m) or Free Grav-Boost!
 *  - Shift + Right-Click: Descend to lower floor (-64m / -128m / -256m / -512m) onto a safe pad!
 *  - Left Alt (when held): Cycles jump distance / Free Grav-Boost mode!
 */
public class GravHarnessItem extends Item {

    public static final int[] STEP_DISTANCES = {64, 128, 256, 512, 0}; // 0 = Free Grav-Boost Dash!
    public static final String[] MODE_LABELS = {
            "SALTO DE ANDAR (±64m)",
            "SALTO DE FAIXA (±128m)",
            "SALTO DE ESTRATO (±256m)",
            "SALTO PROFUNDO (±512m)",
            "IMPULSO GRAVITACIONAL LIVRE"
    };

    public GravHarnessItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.HARNESS_MODE.get(), 0), 0, STEP_DISTANCES.length - 1);
    }

    public static void cycleMode(ServerPlayer player, ItemStack stack) {
        setModeDirect(player, stack, (getMode(stack) + 1) % STEP_DISTANCES.length);
    }

    public static void setModeDirect(ServerPlayer player, ItemStack stack, int mode) {
        int clamped = Mth.clamp(mode, 0, STEP_DISTANCES.length - 1);
        stack.set(ModDataComponents.HARNESS_MODE.get(), clamped);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, 1.15F + clamped * 0.1F);
        player.displayClientMessage(Component.literal("[CINTO GRAVITACIONAL] Modo: " + MODE_LABELS[clamped])
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
    }

    public static boolean hasHarnessInInventory(Player player) {
        if (player == null) return false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.GRAV_HARNESS.get())) {
                return true;
            }
        }
        return false;
    }

    public static void ensureInInventory(ServerPlayer player) {
        if (!hasHarnessInInventory(player)) {
            ItemStack harness = new ItemStack(ModItems.GRAV_HARNESS.get());
            if (!player.getInventory().add(harness)) {
                player.getInventory().setItem(8, harness);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int mode = getMode(stack);
        int step = STEP_DISTANCES[mode];

        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            ServerLevel sl = sp.serverLevel();
            if (step == 0) {
                // Free Grav-Boost Dash in look direction (+ slight lift!)
                Vec3 look = sp.getLookAngle().normalize();
                double speed = sp.isShiftKeyDown() ? 1.45 : 2.35;
                sp.setDeltaMovement(look.scale(speed).add(0, sp.isShiftKeyDown() ? 0.1 : 0.65, 0));
                sp.hurtMarked = true;
                sp.fallDistance = 0.0F;
                sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
                sl.playSound(null, sp.blockPosition(), ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 0.9F, 1.5F);
                sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 0.5, sp.getZ(), 20, 0.35, 0.25, 0.35, 0.08);
                sp.getCooldowns().addCooldown(this, 12);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }

            // Vertical Floor Jump (+step UP, Shift = -step DOWN)!
            int dir = sp.isShiftKeyDown() ? -1 : 1;
            int destY = Mth.clamp(sp.getBlockY() + dir * step, PalimpsestChunkGenerator.MIN_Y + 32, PalimpsestChunkGenerator.MAX_Y - 32);
            BlockPos dest = new BlockPos(sp.getBlockX(), destY, sp.getBlockZ());

            VerticalStratumEngine.ensureImmediateArrivalBands(sl, dest);
            SectorTranslocatorItem.ensureSafeArrivalPlatform(sl, dest);

            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 24, 0.4, 0.7, 0.4, 0.1);
            sp.teleportTo(sl, dest.getX() + 0.5, dest.getY() + 0.35, dest.getZ() + 0.5, sp.getYRot(), sp.getXRot());
            sp.fallDistance = 0.0F;
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));

            long trueY = PalimpsestChunkGenerator.ACTIVE_EPOCH * PalimpsestChunkGenerator.EPOCH_SPAN + destY;
            sl.playSound(null, dest, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.1F, dir > 0 ? 1.3F : 0.75F);
            sl.sendParticles(ParticleTypes.END_ROD, dest.getX() + 0.5, dest.getY() + 1.1, dest.getZ() + 0.5, 28, 0.5, 0.7, 0.5, 0.08);
            sp.displayClientMessage(Component.literal("[CINTO GRAVITACIONAL] " + (dir > 0 ? "▲ SUBIU " : "▼ DESCEU ") + step + "m → Y = " + trueY)
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            sp.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) { return true; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Dispositivo Permanente de Locomoção & Anti-Queda").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        tip.add(Component.literal("Modo Atual: " + MODE_LABELS[getMode(stack)]).withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("• Passivo: 100% IMUNE a dano de queda no inventário").withStyle(ChatFormatting.GREEN));
        tip.add(Component.literal("• Fixo: Não pode ser dropado e permanece após a morte").withStyle(ChatFormatting.GREEN));
        tip.add(Component.literal("• Clique Direito: Subir Andar | Shift+Clique: Descer Andar | Tecla [ALT]: Mudar Modo").withStyle(ChatFormatting.GRAY));
    }
}
