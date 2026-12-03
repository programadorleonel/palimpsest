package com.palimpsest.item;

import com.palimpsest.block.ResourceVeinBlock;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * v1.3.0 Progressive 5-Tier Cyber-Brutalist Technological Jackhammer & Excavator Family!
 * Evolves from early-game craftable scrap pneumatic breaker up to endgame 5x5 graviton excavator:
 *  - Tier 1: Britadeira Pneumática Mk-I (Sucata)     -> 1x1 rapid concrete/steel breaker (early craft!)
 *  - Tier 2: Britadeira Hidráulica Mk-II (Latão)     -> 1x1 / 1x2 corridor tunnel mode
 *  - Tier 3: Perfuratriz de Arco de Plasma Mk-III    -> 1x1 / 3x3 excavation + forward pulse
 *  - Tier 4: Rompedor Sônico Tectônico Mk-IV         -> 1x1 / 3x3 + Resonance Vein Bonus (+1 drop) + Sonic Pulse
 *  - Tier 5: Escavadora Gravitacional Mk-V (Killy)   -> 1x1 / 3x3 / 5x5 + Magnetic Loot Pull + Vein Bonus (+2)
 */
public class PalimpsestJackhammerItem extends PickaxeItem {

    private static final ThreadLocal<Boolean> MINING_AOE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public enum DrillTier {
        SCRAP_MK1(1, Tiers.IRON, 7.5F, 420, 0, 0, false,
                "Britadeira Pneumática Mk-I", "1×1 (Impacto Pneumático)", ChatFormatting.GRAY),
        HYDRAULIC_MK2(2, Tiers.DIAMOND, 11.5F, 950, 1, 0, false,
                "Britadeira Hidráulica Mk-II", "1×1 / 1×2 (Túnel Vertical)", ChatFormatting.GOLD),
        PLASMA_MK3(3, Tiers.NETHERITE, 15.5F, 1850, 1, 0, false,
                "Perfuratriz de Plasma Mk-III", "1×1 / 3×3 (Escavação Arco)", ChatFormatting.AQUA),
        SONIC_MK4(4, Tiers.NETHERITE, 20.5F, 3200, 1, 1, false,
                "Rompedor Sônico Tectônico Mk-IV", "1×1 / 3×3 + Bônus em Veios (+1)", ChatFormatting.LIGHT_PURPLE),
        GRAVITON_MK5(5, Tiers.NETHERITE, 28.0F, 5800, 2, 2, true,
                "Escavadora Gravitacional Mk-V", "1×1 / 3×3 / 5×5 + Imã + Veios (+2)", ChatFormatting.YELLOW);

        public final int level;
        public final Tier harvestTier;
        public final float speed;
        public final int durability;
        public final int maxMode;
        public final int veinBonus;
        public final boolean magnetPickup;
        public final String displayName;
        public final String summary;
        public final ChatFormatting color;

        DrillTier(int level, Tier harvestTier, float speed, int durability, int maxMode,
                  int veinBonus, boolean magnetPickup, String displayName, String summary, ChatFormatting color) {
            this.level = level;
            this.harvestTier = harvestTier;
            this.speed = speed;
            this.durability = durability;
            this.maxMode = maxMode;
            this.veinBonus = veinBonus;
            this.magnetPickup = magnetPickup;
            this.displayName = displayName;
            this.summary = summary;
            this.color = color;
        }
    }

    private final DrillTier drillTier;

    public PalimpsestJackhammerItem(DrillTier drillTier, Properties props) {
        super(drillTier.harvestTier, props.durability(drillTier.durability)
                .attributes(PickaxeItem.createAttributes(drillTier.harvestTier, 2.0F + drillTier.level * 0.8F, -2.5F)));
        this.drillTier = drillTier;
    }

    public DrillTier getDrillTier() {
        return drillTier;
    }

    public int getMode(ItemStack stack) {
        Integer m = stack.get(ModDataComponents.GBE_POWER_LEVEL.get());
        int v = (m == null) ? (drillTier.maxMode > 0 ? 1 : 0) : m;
        return Math.max(0, Math.min(drillTier.maxMode, v));
    }

    public String getModeLabel(ItemStack stack) {
        int m = getMode(stack);
        if (m == 0) return "1×1 (Precisão)";
        if (drillTier == DrillTier.HYDRAULIC_MK2) return "1×2 (Túnel)";
        if (m == 1) return "3×3 (Industrial)";
        return "5×5 (Colossal)";
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.isAir()) return 1.0F;
        // Efficiently shatters megastructure concrete, reinforced steel, vents, veins, and rock!
        return Math.max(drillTier.speed, super.getDestroySpeed(stack, state));
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);

        // Shift + Right-Click cycles excavation pattern (1x1 / 1x2 / 3x3 / 5x5)
        if (player.isShiftKeyDown()) {
            if (drillTier.maxMode == 0) {
                player.displayClientMessage(Component.literal(
                        "[" + drillTier.displayName + "] Modo fixo: 1×1. Evolua para Mk-II (Latão) para liberar Túnel 1×2!")
                        .withStyle(ChatFormatting.GRAY), true);
                return InteractionResultHolder.success(stack);
            }
            int next = (getMode(stack) + 1) % (drillTier.maxMode + 1);
            stack.set(ModDataComponents.GBE_POWER_LEVEL.get(), next);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, 1.15F + next * 0.15F);
            player.displayClientMessage(Component.literal(
                    "[" + drillTier.displayName + "] Modo de Escavação: " + getModeLabel(stack))
                    .withStyle(drillTier.color, ChatFormatting.BOLD), true);
            return InteractionResultHolder.success(stack);
        }

        // Normal Right-Click on Tier 3+ unleashes a forward pneumatic/sonic/graviton fracture pulse!
        if (drillTier.level >= 3 && !player.getCooldowns().isOnCooldown(this) && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            Vec3 eye = sp.getEyePosition();
            Vec3 look = sp.getLookAngle();
            int range = drillTier.level >= 5 ? 6 : (drillTier.level == 4 ? 5 : 4);
            int rad = (drillTier.level >= 5 && getMode(stack) >= 2) ? 2 : 1;
            int broken = 0;
            float maxHardness = drillTier.level >= 5 ? 30.0F : (drillTier.level == 4 ? 16.0F : 10.0F);
            MINING_AOE.set(Boolean.TRUE);
            try {
                for (int d = 1; d <= range; d++) {
                    BlockPos center = BlockPos.containing(eye.add(look.scale(d)));
                    for (int ox = -rad; ox <= rad; ox++) {
                        for (int oy = -rad; oy <= rad; oy++) {
                            for (int oz = -rad; oz <= rad; oz++) {
                                if (ox * ox + oy * oy + oz * oz > rad * rad + 1) continue;
                                BlockPos t = center.offset(ox, oy, oz);
                                BlockState bs = sl.getBlockState(t);
                                float spd = bs.getDestroySpeed(sl, t);
                                if (!bs.isAir() && !bs.hasBlockEntity() && spd >= 0.0F && spd <= maxHardness) {
                                    if (sp.gameMode.destroyBlock(t)) {
                                        broken++;
                                    }
                                }
                            }
                        }
                    }
                    if (broken > 0) break;
                }
            } finally {
                MINING_AOE.set(Boolean.FALSE);
            }
            if (broken > 0) {
                stack.hurtAndBreak(Math.min(8, broken), sp, LivingEntity.getSlotForHand(hand));
                sl.playSound(null, sp.blockPosition(),
                        drillTier.level >= 5 ? ModSounds.GBE_FIRE.get() : ModSounds.PLASMA_SLASH.get(),
                        SoundSource.PLAYERS, 0.75F, 1.35F);
                sl.sendParticles(drillTier.level >= 5 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                        eye.x + look.x * 2.5, eye.y + look.y * 2.5, eye.z + look.z * 2.5,
                        20, 0.5, 0.5, 0.5, 0.1);
                if (drillTier.magnetPickup) {
                    pullNearbyDrops(sl, sp, sp.blockPosition());
                }
                sp.getCooldowns().addCooldown(this, drillTier.level >= 5 ? 16 : 22);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        boolean base = super.mineBlock(stack, level, state, pos, entity);
        if (level.isClientSide || !(level instanceof ServerLevel sl) || !(entity instanceof ServerPlayer sp)) {
            return base;
        }

        // Tactile cyber-brutalist percussion sparks & sound feedback
        sl.sendParticles(drillTier.level >= 3 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.08);
        if (drillTier.level <= 2) {
            sl.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.28F, 1.5F + drillTier.level * 0.2F);
        } else {
            sl.playSound(null, pos, ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 0.28F, 1.3F + drillTier.level * 0.1F);
        }

        // Resonance Vein Bonus drops on Tier 4 & Tier 5 when harvesting 3D mineral veins!
        if (drillTier.veinBonus > 0 && state.getBlock() instanceof ResourceVeinBlock) {
            dropExtraVeinLoot(sl, sp, pos, state, drillTier.veinBonus);
        }

        // Prevent recursive AOE calls
        if (Boolean.TRUE.equals(MINING_AOE.get())) {
            return base;
        }

        int mode = getMode(stack);
        if (mode > 0) {
            Direction hitFace = detectMiningFace(sp);
            float maxHardness = drillTier.level >= 5 ? 30.0F : (drillTier.level >= 4 ? 18.0F : 12.0F);
            MINING_AOE.set(Boolean.TRUE);
            try {
                if (drillTier == DrillTier.HYDRAULIC_MK2) {
                    // 1x2 clean vertical tunnel excavation!
                    BlockPos second = (hitFace == Direction.UP || hitFace == Direction.DOWN)
                            ? pos.relative(sp.getDirection())
                            : pos.below();
                    tryAoeBreak(sl, sp, stack, second, maxHardness);
                } else {
                    int radius = (mode >= 2 && drillTier == DrillTier.GRAVITON_MK5) ? 2 : 1; // 3x3 or 5x5
                    for (int a = -radius; a <= radius; a++) {
                        for (int b = -radius; b <= radius; b++) {
                            if (a == 0 && b == 0) continue;
                            BlockPos target = offsetOnFacePlane(pos, hitFace, a, b);
                            tryAoeBreak(sl, sp, stack, target, maxHardness);
                        }
                    }
                }
            } finally {
                MINING_AOE.set(Boolean.FALSE);
            }
        }

        if (drillTier.magnetPickup) {
            pullNearbyDrops(sl, sp, pos);
        }
        return base;
    }

    private void tryAoeBreak(ServerLevel sl, ServerPlayer sp, ItemStack stack, BlockPos target, float maxHardness) {
        if (stack.isEmpty() || (stack.getMaxDamage() - stack.getDamageValue()) <= 2) return;
        BlockState bs = sl.getBlockState(target);
        if (bs.isAir() || bs.hasBlockEntity()) return;
        float spd = bs.getDestroySpeed(sl, target);
        if (spd < 0.0F || spd > maxHardness) return;
        boolean wasVein = bs.getBlock() instanceof ResourceVeinBlock;
        if (sp.gameMode.destroyBlock(target)) {
            stack.hurtAndBreak(1, sp, EquipmentSlot.MAINHAND);
            if (wasVein && drillTier.veinBonus > 0) {
                dropExtraVeinLoot(sl, sp, target, bs, drillTier.veinBonus);
            }
        }
    }

    private static void dropExtraVeinLoot(ServerLevel sl, ServerPlayer sp, BlockPos pos, BlockState state, int bonus) {
        ItemStack extra;
        if (state.is(com.palimpsest.block.ModBlocks.QUANTUM_CRYSTAL_VEIN.get())) {
            extra = new ItemStack(ModItems.QUANTUM_CORE.get(), bonus);
        } else if (state.is(com.palimpsest.block.ModBlocks.ENERGIZED_CONDUIT_VEIN.get())) {
            extra = new ItemStack(ModItems.DATA_CONDUCTOR.get(), bonus);
        } else if (state.is(com.palimpsest.block.ModBlocks.PRESSURIZED_BRASS_VEIN.get())) {
            extra = new ItemStack(ModItems.BRASS_ALLOY.get(), bonus);
        } else {
            extra = new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), bonus + 1);
        }
        if (!sp.getInventory().add(extra)) {
            net.minecraft.world.level.block.Block.popResource(sl, pos, extra);
        }
    }

    private static void pullNearbyDrops(ServerLevel sl, ServerPlayer sp, BlockPos center) {
        AABB box = new AABB(center).inflate(6.5);
        for (ItemEntity ie : sl.getEntitiesOfClass(ItemEntity.class, box)) {
            if (!ie.isAlive()) continue;
            ItemStack st = ie.getItem();
            if (sp.getInventory().add(st.copy())) {
                ie.discard();
            }
        }
    }

    private static Direction detectMiningFace(ServerPlayer sp) {
        HitResult hit = sp.pick(6.0, 0.0F, false);
        if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            return bhr.getDirection();
        }
        Vec3 look = sp.getLookAngle();
        if (Math.abs(look.y) > 0.65) {
            return look.y > 0 ? Direction.DOWN : Direction.UP;
        }
        return sp.getDirection().getOpposite();
    }

    private static BlockPos offsetOnFacePlane(BlockPos origin, Direction face, int a, int b) {
        return switch (face.getAxis()) {
            case Y -> origin.offset(a, 0, b);
            case X -> origin.offset(0, a, b);
            case Z -> origin.offset(a, b, 0);
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Tier " + drillTier.level + "/5 — " + drillTier.summary).withStyle(drillTier.color));
        tip.add(Component.literal("Modo Atual: " + getModeLabel(stack)).withStyle(ChatFormatting.AQUA));
        if (drillTier.maxMode > 0) {
            tip.add(Component.literal("Shift + Clique Direito: alternar modo de escavação.").withStyle(ChatFormatting.GRAY));
        }
        if (drillTier.level >= 3) {
            tip.add(Component.literal("Clique Direito: Pulso de Fratura Frontal.").withStyle(ChatFormatting.GOLD));
        }
        if (drillTier.level < 5) {
            tip.add(Component.literal("Evoluível na Bancada 3×3 para o próximo Tier!").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
