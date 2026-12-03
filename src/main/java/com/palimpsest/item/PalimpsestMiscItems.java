package com.palimpsest.item;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public final class PalimpsestMiscItems {

    private PalimpsestMiscItems() {}

    // -------------------------------------------------------------------------
    // FOODS & SURVIVAL CONSUMABLES
    // -------------------------------------------------------------------------

    public static class RationBarItem extends Item {
        private static final FoodProperties FOOD = new FoodProperties.Builder()
                .nutrition(8).saturationModifier(1.2F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 0), 0.4F)
                .build();

        public RationBarItem(Properties props) { super(props.food(FOOD)); }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ração Sintética da Megaestrutura.").withStyle(ChatFormatting.GRAY));
        }
    }

    public static class SurvivalFoodItem extends Item {
        private final String description;

        public SurvivalFoodItem(Properties props, FoodProperties food, String description) {
            super(props.food(food));
            this.description = description;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal(description).withStyle(ChatFormatting.GRAY));
        }
    }

    public static FoodProperties biolumMushroomFood() {
        return new FoodProperties.Builder()
                .nutrition(5).saturationModifier(0.85F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0), 1.0F)
                .build();
    }

    public static FoodProperties purifiedAlgaeFood() {
        return new FoodProperties.Builder()
                .nutrition(6).saturationModifier(0.95F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 700, 0), 1.0F)
                .build();
    }

    public static FoodProperties ruinSproutSaladFood() {
        return new FoodProperties.Builder()
                .nutrition(9).saturationModifier(1.15F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 120, 0), 1.0F)
                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 0.75F)
                .build();
    }

    public static FoodProperties syntheticStewFood() {
        return new FoodProperties.Builder()
                .nutrition(12).saturationModifier(1.45F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 400, 0), 1.0F)
                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0), 0.8F)
                .build();
    }

    public static FoodProperties bioSynthMeatFood() {
        return new FoodProperties.Builder()
                .nutrition(10).saturationModifier(1.3F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0), 0.65F)
                .build();
    }

    /** Reusable condensed water canteen with drink animation, purge effects & subtle stamina boost. */
    public static class CondensedCanteenItem extends Item {
        public CondensedCanteenItem(Properties props) { super(props); }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) { return 20; }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (!level.isClientSide && entity instanceof Player player) {
                player.getFoodData().eat(4, 0.8F);
                player.heal(4.0F);
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.DARKNESS);
                player.removeEffect(MobEffects.WEAKNESS);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 0, false, false, true));
                player.getCooldowns().addCooldown(this, 100);
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.9F, 1.15F);
                player.displayClientMessage(Component.literal("[CANTIL] Hidratação condensada restaurada e toxinas purgadas.").withStyle(ChatFormatting.AQUA), true);
            }
            return stack;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Cantil reutilizável de água condensada da Megaestrutura.").withStyle(ChatFormatting.AQUA));
            tip.add(Component.literal("Cura +4 HP, restaura fome e purga Veneno/Decomposição/Escuridão.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Instant tactical combat Med-Injector. */
    public static class MedInjectorItem extends Item {
        public MedInjectorItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
            if (!level.isClientSide) {
                player.heal(10.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 0));
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.getCooldowns().addCooldown(this, 60);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, player.blockPosition(), ModSounds.HEAL_INJECT.get(), SoundSource.PLAYERS, 1.0F, 1.05F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.35, 0.5, 0.35, 0.04);
                }
                player.displayClientMessage(Component.literal("[INJETOR MÉDICO] +10 HP e regeneração celular ativada.").withStyle(ChatFormatting.GREEN), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Estimulador bio-sintético de emergência (+10 HP + Regeneração II).").withStyle(ChatFormatting.GREEN));
        }
    }

    // -------------------------------------------------------------------------
    // SALVAGE MATERIALS & SURVIVAL TOOLS
    // -------------------------------------------------------------------------

    public static class SalvageMaterialItem extends Item {
        private final String lore;

        public SalvageMaterialItem(Properties props, String lore) {
            super(props);
            this.lore = lore;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal(lore).withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal("Usado na Bancada Sintetizadora ou Mesa de Trabalho.").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** High-speed industrial Plasma Drill capable of cutting megastructure concrete, steel, and rock smoothly. */
    public static class PlasmaDrillItem extends PickaxeItem {
        public PlasmaDrillItem(Properties props) {
            super(Tiers.NETHERITE, props.durability(1800));
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            return Math.max(14.5F, super.getDestroySpeed(stack, state));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 eye = player.getEyePosition();
                Vec3 look = player.getLookAngle();
                int broken = 0;
                for (int d = 1; d <= 5; d++) {
                    BlockPos center = BlockPos.containing(eye.add(look.scale(d)));
                    for (int ox = -1; ox <= 1; ox++) {
                        for (int oy = -1; oy <= 1; oy++) {
                            for (int oz = -1; oz <= 1; oz++) {
                                if (ox * ox + oy * oy + oz * oz > 2) continue;
                                BlockPos target = center.offset(ox, oy, oz);
                                BlockState bs = sl.getBlockState(target);
                                if (!bs.isAir() && bs.getDestroySpeed(sl, target) >= 0.0F && bs.getDestroySpeed(sl, target) <= 8.0F) {
                                    sl.destroyBlock(target, true, player);
                                    broken++;
                                }
                            }
                        }
                    }
                    if (broken > 0) break;
                }
                if (broken > 0) {
                    stack.hurtAndBreak(Math.min(6, broken), player, LivingEntity.getSlotForHand(hand));
                    sl.playSound(null, player.blockPosition(), ModSounds.PLASMA_SLASH.get(), SoundSource.PLAYERS, 0.9F, 1.3F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, eye.x + look.x * 2, eye.y + look.y * 2, eye.z + look.z * 2, 16, 0.4, 0.4, 0.4, 0.1);
                    player.getCooldowns().addCooldown(this, 24);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Broca industrial de alta rotação (velocidade extrema em concreto e aço).").withStyle(ChatFormatting.AQUA));
            tip.add(Component.literal("Clique Direito: Pulso perfurador de túnel 3x3.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Tactical Megastructure Flashlight — grants crisp long-range Night Vision & shoots illuminating signal flares. */
    public static class TacticalFlashlightItem extends Item {
        public TacticalFlashlightItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                if (player.hasEffect(MobEffects.NIGHT_VISION) && player.isShiftKeyDown()) {
                    player.removeEffect(MobEffects.NIGHT_VISION);
                    player.displayClientMessage(Component.literal("[LANTERNA TÁTICA] Visor óptico desligado.").withStyle(ChatFormatting.GRAY), true);
                } else {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1800, 0, false, false, true));
                    Vec3 eye = player.getEyePosition();
                    Vec3 look = player.getLookAngle();
                    for (int i = 2; i <= 24; i += 2) {
                        Vec3 p = eye.add(look.scale(i));
                        sl.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
                    }
                    player.displayClientMessage(Component.literal("[LANTERNA TÁTICA] Iluminação óptica de longo alcance ativada (90s).").withStyle(ChatFormatting.GOLD), true);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.7F, 1.5F);
                player.getCooldowns().addCooldown(this, 12);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Clique Direito: Iluminação óptica de longo alcance + feixe sinalizador.").withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal("Shift + Clique Direito: Desliga o visor.").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    // -------------------------------------------------------------------------
    // EXISTING ENERGY, MEMORY & PROGRESSION RELICS
    // -------------------------------------------------------------------------

    public static class EnergyCellItem extends Item {
        public EnergyCellItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack cell = player.getItemInHand(hand);
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack s = player.getInventory().getItem(i);
                if ((s.is(ModItems.GRAVITATIONAL_BEAM_EMITTER.get()) || s.is(ModItems.GBE_MK2.get()))
                        && GravitationalBeamEmitterItem.getEnergy(s) < GravitationalBeamEmitterItem.MAX_ENERGY) {
                    if (!level.isClientSide) {
                        GravitationalBeamEmitterItem.setEnergy(s, GravitationalBeamEmitterItem.MAX_ENERGY);
                        if (!player.getAbilities().instabuild) cell.shrink(1);
                        level.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 0.8F, 1.5F);
                        player.displayClientMessage(Component.literal("[GBE] Capacitor recarregado para 100%.").withStyle(ChatFormatting.GOLD), true);
                    }
                    return InteractionResultHolder.sidedSuccess(cell, level.isClientSide);
                }
            }
            return InteractionResultHolder.fail(cell);
        }
    }

    public static class MemoryShardItem extends Item {
        public MemoryShardItem(Properties props) { super(props); }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Resíduo energético de civilizações absorvidas (2089).").withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal("Use em um Terminal da Rede para sincronizar seu padrão quântico.").withStyle(ChatFormatting.GRAY));
        }
    }

    public static class GeneInjectorItem extends Item {
        public GeneInjectorItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                PalimpsestProgressData data = sp.getData(ModAttachments.PROGRESS);
                PalimpsestProgressData updated = data.withGeneProgress(true, 100);
                sp.setData(ModAttachments.PROGRESS, updated);
                PacketDistributor.sendToPlayer(sp, ProgressSyncPayload.fromData(updated));
                if (!sp.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, sp.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.2F, 1.3F);
                ((ServerLevel) level).sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 36, 0.5, 0.9, 0.5, 0.08);
                sp.displayClientMessage(Component.literal("[REDE] Padrão Quântico Autorizado! Defesas básicas não o caçam mais.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    public static class BossRelicItem extends Item {
        private final String loreLine;

        public BossRelicItem(Properties props, String loreLine) {
            super(props);
            this.loreLine = loreLine;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal(loreLine).withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal("Relíquia de Era — Derrote os Chefes de Setor para abrir o Setor Abissal.").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
