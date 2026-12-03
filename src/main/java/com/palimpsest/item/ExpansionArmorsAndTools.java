package com.palimpsest.item;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.block.ModBlocks;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 12 Brand-New 3D Sculpted GeckoLib Armor Sets (48 Armor Pieces!) tied to Sector Progression
 * + 12 Exclusive Sector Progression Crafting Materials
 * + 5 Brand-New 3D Survival & Exploration Utility Tools (independent of GBE!).
 */
public final class ExpansionArmorsAndTools {

    public record ArmorSetDef(
            String key, int tier, String sectorOrigin, String bonusText,
            int helmDef, int chestDef, int legsDef, int bootsDef, float toughness, float kbRes, int durabilityMult,
            DeferredItem<Item> materialItem
    ) {}

    public static final Map<String, DeferredItem<Item>> ALL_MATERIALS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<PalimpsestGeoArmorItem>> ALL_ARMOR_PIECES = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<? extends Item>> ALL_TOOLS = new LinkedHashMap<>();
    public static final List<ArmorSetDef> ARMOR_SETS = new ArrayList<>();

    // =========================================================================
    // 12 EXCLUSIVE SECTOR PROGRESSION CRAFTING MATERIALS (dropped in POI crates & mobs!)
    // =========================================================================
    public static final DeferredItem<Item> MAT_BRUTALIST_ALLOY = regMat("mat_brutalist_alloy", "Liga de Aço Brutalista (Setor Brutalista — Tier 1)");
    public static final DeferredItem<Item> MAT_FISHER_MESH = regMat("mat_fisher_mesh", "Malha Condutora dos Pescadores Elétricos (Poços de Serviço — Tier 1)");
    public static final DeferredItem<Item> MAT_HYDRAULIC_PLATE = regMat("mat_hydraulic_plate", "Chapa Hidráulica Pressurizada (Aquedutos & Tubulações — Tier 2)");
    public static final DeferredItem<Item> MAT_PRESSURIZED_BRONZE = regMat("mat_pressurized_bronze", "Bronze a Vapor Reforçado (Gótico Vitoriano — Tier 2)");
    public static final DeferredItem<Item> MAT_QUANTUM_MARBLE = regMat("mat_quantum_marble", "Mármore Quântico Alabastro (Clássico & Cidadela de Alabastro — Tier 2)");
    public static final DeferredItem<Item> MAT_MEGACITY_FIBER = regMat("mat_megacity_fiber", "Fibra Óptica Blindada da Metrópole (Metrópole Subterrânea — Tier 3)");
    public static final DeferredItem<Item> MAT_HOLO_PRISM = regMat("mat_holo_prism", "Prisma de Fase Holográfica (Setor Holográfico — Tier 3)");
    public static final DeferredItem<Item> MAT_TOHA_CORE = regMat("mat_toha_core", "Núcleo Industrial Toha Heavy (Planície Megadeck — Tier 3)");
    public static final DeferredItem<Item> MAT_TECTONIC_SLATE = regMat("mat_tectonic_slate", "Placa Tectônica de Basalto (Fenda & Monólitos — Tier 4)");
    public static final DeferredItem<Item> MAT_SILICON_CHITIN = regMat("mat_silicon_chitin", "Carapaça de Silício Assimilado (Setor Infectado — Tier 4)");
    public static final DeferredItem<Item> MAT_SAFEGUARD_FRAME = regMat("mat_safeguard_frame", "Estrutura Salvaguarda Nível 9 (Elevadores & Labirinto — Tier 5)");
    public static final DeferredItem<Item> MAT_HORIZON_MATTER = regMat("mat_horizon_matter", "Matéria Condensada do Horizonte (Horizonte Negro / Vazio / Abissal — Tier 6)");

    // =========================================================================
    // 5 BRAND-NEW 3D EXPLORATION & SURVIVAL UTILITY TOOLS (independent of GBE!)
    // =========================================================================
    public static final DeferredItem<StructuralPlasmaSawItem> STRUCTURAL_PLASMA_SAW = regTool("structural_plasma_saw",
            () -> new StructuralPlasmaSawItem(new Item.Properties().stacksTo(1).durability(480).rarity(Rarity.RARE)));
    public static final DeferredItem<MagClimbingClawsItem> MAG_CLIMBING_CLAWS = regTool("mag_climbing_claws",
            () -> new MagClimbingClawsItem(new Item.Properties().stacksTo(1).durability(420).rarity(Rarity.RARE)));
    public static final DeferredItem<DeployableBridgeGunItem> DEPLOYABLE_BRIDGE_GUN = regTool("deployable_bridge_gun",
            () -> new DeployableBridgeGunItem(new Item.Properties().stacksTo(1).durability(240).rarity(Rarity.EPIC)));
    public static final DeferredItem<KineticBreachChargeItem> KINETIC_BREACH_CHARGE = regTool("kinetic_breach_charge",
            () -> new KineticBreachChargeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<StructuralSurveyScannerItem> STRUCTURAL_SURVEY_SCANNER = regTool("structural_survey_scanner",
            () -> new StructuralSurveyScannerItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    static {
        // Register ALL 12 Sculpted 3D GeckoLib Armor Sets (48 pieces!)
        regArmorSet("brutalist_shock", 1, "Setor Brutalista", "Força I + Resistência a Repulsão", 3, 7, 6, 3, 2.0F, 0.10F, 48, MAT_BRUTALIST_ALLOY);
        regArmorSet("electro_fisher", 1, "Poços de Serviço", "Velocidade II + Proteção Elétrica", 3, 7, 6, 3, 2.0F, 0.08F, 48, MAT_FISHER_MESH);
        regArmorSet("hydraulic_diver", 2, "Aquedutos & Tubulações", "Respiração Infinita + Nado Hidráulico Veloz", 4, 8, 6, 4, 2.5F, 0.12F, 56, MAT_HYDRAULIC_PLATE);
        regArmorSet("victorian_steam", 2, "Gótico Vitoriano", "Salto Pneumático II + Resistência ao Fogo", 4, 8, 7, 4, 2.5F, 0.14F, 58, MAT_PRESSURIZED_BRONZE);
        regArmorSet("alabaster_praetor", 2, "Clássico & Alabastro", "Regeneração I + Resistência I", 4, 8, 7, 4, 3.0F, 0.15F, 60, MAT_QUANTUM_MARBLE);
        regArmorSet("megacity_cyber", 3, "Metrópole Subterrânea", "Visão Noturna Tática + Velocidade II + Rapidez I", 4, 9, 7, 4, 3.2F, 0.15F, 68, MAT_MEGACITY_FIBER);
        regArmorSet("holo_phase", 3, "Setor Holográfico", "Detecta Pisos Falsos Passivamente + Queda Suave", 4, 9, 7, 4, 3.2F, 0.12F, 68, MAT_HOLO_PRISM);
        regArmorSet("toha_heavy", 3, "Planície Megadeck", "100% Imune a Raios + Recarga Automática GBE/Sniper", 5, 9, 8, 5, 3.6F, 0.20F, 74, MAT_TOHA_CORE);
        regArmorSet("tectonic_bastion", 4, "Fenda & Monólitos", "Resistência II + Força II + Blindagem Sísmica", 5, 10, 8, 5, 4.0F, 0.25F, 82, MAT_TECTONIC_SLATE);
        regArmorSet("silicon_carapace", 4, "Setor Infectado", "Imune a Wither/Veneno + Regeneração II", 5, 10, 8, 5, 4.0F, 0.20F, 82, MAT_SILICON_CHITIN);
        regArmorSet("safeguard_lv9", 5, "Elevadores & Labirinto", "Velocidade III + Salto III + Escudo de Absorção II", 6, 11, 9, 6, 4.5F, 0.25F, 92, MAT_SAFEGUARD_FRAME);
        regArmorSet("horizon_abyssal", 6, "Horizonte Negro / Vazio", "Proteção Máxima + Força II + Regen II + Recarga GBE", 7, 12, 10, 7, 5.5F, 0.30F, 110, MAT_HORIZON_MATTER);
    }

    private ExpansionArmorsAndTools() {}

    public static void init() {}

    private static DeferredItem<Item> regMat(String id, String tooltip) {
        DeferredItem<Item> it = ModItems.ITEMS.register(id, () -> new Item(new Item.Properties().rarity(Rarity.RARE)) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
                tip.add(Component.literal("Material de Progressão Setorial (3D)").withStyle(ChatFormatting.GOLD));
                tip.add(Component.literal(tooltip).withStyle(ChatFormatting.GRAY));
            }
        });
        ALL_MATERIALS.put(id, it);
        return it;
    }

    private static <T extends Item> DeferredItem<T> regTool(String id, java.util.function.Supplier<T> sup) {
        DeferredItem<T> it = ModItems.ITEMS.register(id, sup);
        ALL_TOOLS.put(id, it);
        return it;
    }

    private static void regArmorSet(
            String key, int tier, String sectorOrigin, String bonusText,
            int helmDef, int chestDef, int legsDef, int bootsDef, float toughness, float kbRes, int durMult,
            DeferredItem<Item> mat
    ) {
        ArmorSetDef def = new ArmorSetDef(key, tier, sectorOrigin, bonusText, helmDef, chestDef, legsDef, bootsDef, toughness, kbRes, durMult, mat);
        ARMOR_SETS.add(def);

        DeferredHolder<ArmorMaterial, ArmorMaterial> matHolder = ModArmorMaterials.ARMOR_MATERIALS.register(
                "armor_" + key,
                () -> new ArmorMaterial(
                        Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                            map.put(ArmorItem.Type.HELMET, helmDef);
                            map.put(ArmorItem.Type.CHESTPLATE, chestDef);
                            map.put(ArmorItem.Type.LEGGINGS, legsDef);
                            map.put(ArmorItem.Type.BOOTS, bootsDef);
                            map.put(ArmorItem.Type.BODY, chestDef + 2);
                        }),
                        15 + tier * 2,
                        SoundEvents.ARMOR_EQUIP_NETHERITE,
                        () -> Ingredient.of(mat.get()),
                        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "palimpsest_exosuit"))),
                        toughness,
                        kbRes
                )
        );

        Rarity rarity = tier >= 5 ? Rarity.EPIC : (tier >= 3 ? Rarity.RARE : Rarity.UNCOMMON);
        regPiece(key, "helmet", ArmorItem.Type.HELMET, 11 * durMult, rarity, tier, sectorOrigin, bonusText, matHolder);
        regPiece(key, "chestplate", ArmorItem.Type.CHESTPLATE, 16 * durMult, rarity, tier, sectorOrigin, bonusText, matHolder);
        regPiece(key, "leggings", ArmorItem.Type.LEGGINGS, 15 * durMult, rarity, tier, sectorOrigin, bonusText, matHolder);
        regPiece(key, "boots", ArmorItem.Type.BOOTS, 13 * durMult, rarity, tier, sectorOrigin, bonusText, matHolder);
    }

    private static void regPiece(
            String setKey, String suffix, ArmorItem.Type type, int dur, Rarity rarity,
            int tier, String sectorOrigin, String bonusText, DeferredHolder<ArmorMaterial, ArmorMaterial> matHolder
    ) {
        String id = setKey + "_" + suffix;
        DeferredItem<PalimpsestGeoArmorItem> piece = ModItems.ITEMS.register(id,
                () -> new PalimpsestGeoArmorItem(setKey, tier, sectorOrigin, bonusText, matHolder, type,
                        new Item.Properties().durability(dur).rarity(rarity)));
        ALL_ARMOR_PIECES.put(id, piece);
    }

    /** Returns the worn full-set key if all 4 armor slots belong to the same 3D PALIMPSEST Armor Set, else null. */
    public static String getFullWornSetKey(Player player) {
        ItemStack h = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack c = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack l = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack b = player.getItemBySlot(EquipmentSlot.FEET);
        if (h.getItem() instanceof PalimpsestGeoArmorItem ah
                && c.getItem() instanceof PalimpsestGeoArmorItem ac
                && l.getItem() instanceof PalimpsestGeoArmorItem al
                && b.getItem() instanceof PalimpsestGeoArmorItem ab) {
            String k = ah.getSetKey();
            if (k.equals(ac.getSetKey()) && k.equals(al.getSetKey()) && k.equals(ab.getSetKey())) {
                return k;
            }
        }
        return null;
    }

    /** Applies full 4/4 set bonuses every 20 ticks on the server! */
    public static void tickFullSetBonus(ServerPlayer player, ServerLevel sl) {
        String set = getFullWornSetKey(player);
        if (set == null) return;
        switch (set) {
            case "brutalist_shock" -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 0, true, false, false));
            case "electro_fisher" -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, true, false, false));
            case "hydraulic_diver" -> {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 45, 0, true, false, false));
                if (player.isInWater()) player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 45, 0, true, false, false));
            }
            case "victorian_steam" -> {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 45, 0, true, false, false));
            }
            case "alabaster_praetor" -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false, false));
            }
            case "megacity_cyber" -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 45, 0, true, false, false));
            }
            case "holo_phase" -> {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, true, false, false));
                // Passively mark nearby fake hologram floors with warning particles!
                BlockPos o = player.blockPosition();
                for (int dx = -6; dx <= 6; dx += 2) {
                    for (int dz = -6; dz <= 6; dz += 2) {
                        BlockPos bp = o.offset(dx, -1, dz);
                        if (!sl.isLoaded(bp)) continue;
                        BlockState bs = sl.getBlockState(bp);
                        if (bs.is(ExpansionBlocks.HOLO_FAKE_FLOOR.get()) || bs.is(ExpansionBlocks.HOLO_FAKE_BRIDGE.get()) || bs.is(ExpansionBlocks.GLITCH_VOID_TILE.get())) {
                            sl.sendParticles(ParticleTypes.FLAME, bp.getX() + 0.5, bp.getY() + 1.05, bp.getZ() + 0.5, 1, 0.15, 0.05, 0.15, 0.01);
                        }
                    }
                }
            }
            case "toha_heavy" -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false, false));
                rechargePlayerEnergyWeapons(player, 6);
            }
            case "tectonic_bastion" -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 1, true, false, false));
            }
            case "silicon_carapace" -> {
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.POISON);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 1, true, false, false));
            }
            case "safeguard_lv9" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 2, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 45, 2, true, false, false));
                if (!player.hasEffect(MobEffects.ABSORPTION)) {
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1, true, false, false));
                }
            }
            case "horizon_abyssal" -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, true, false, false));
                rechargePlayerEnergyWeapons(player, 10);
            }
        }
    }

    private static void rechargePlayerEnergyWeapons(ServerPlayer player, int amount) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.getItem() instanceof GravitationalBeamEmitterItem || st.getItem() instanceof GbeMk2Item || st.getItem() instanceof GravSniperItem) {
                int e = GravitationalBeamEmitterItem.getEnergy(st);
                if (e < GravitationalBeamEmitterItem.MAX_ENERGY) {
                    GravitationalBeamEmitterItem.setEnergy(st, Math.min(GravitationalBeamEmitterItem.MAX_ENERGY, e + amount));
                }
            }
        }
    }

    // =========================================================================
    // 5 UTILITY EXPLORATION TOOLS (3D MODELS, INDEPENDENT OF GBE!)
    // =========================================================================

    /** 1. Structural Plasma Saw — carves clean 3x3 passages through concrete/steel without GBE! */
    public static class StructuralPlasmaSawItem extends Item {
        public StructuralPlasmaSawItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 look = player.getLookAngle().normalize();
                BlockPos center = BlockPos.containing(player.getEyePosition().add(look.scale(3.0)));
                int broken = 0;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos bp = center.offset(dx, dy, dz);
                            BlockState bs = sl.getBlockState(bp);
                            if (bs.isAir() || bs.is(ModBlocks.MEGASTRUCTURE_BLOCK.get()) || bs.is(ExpansionBlocks.HOLO_SAFE_BARRIER.get()) || bs.is(Blocks.BEDROCK)) continue;
                            if (bs.getDestroySpeed(sl, bp) >= 0) {
                                sl.destroyBlock(bp, true, player);
                                broken++;
                            }
                        }
                    }
                }
                if (broken > 0) {
                    st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                    sl.playSound(null, center, ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 1.1F, 0.85F);
                    sl.sendParticles(ParticleTypes.FLAME, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 18, 0.7, 0.7, 0.7, 0.05);
                }
                player.getCooldowns().addCooldown(this, 8);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ferramenta de Exploração 3D — Escava túneis 3x3 em concreto/aço sem usar GBE!").withStyle(ChatFormatting.AQUA));
        }
    }

    /** 2. Magnetic Climbing Claws — lets you scale sheer Megastructure walls effortlessly! */
    public static class MagClimbingClawsItem extends Item {
        public MagClimbingClawsItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                boolean nearWall = false;
                BlockPos bp = player.blockPosition();
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (!sl.getBlockState(bp.relative(d)).isAir() || !sl.getBlockState(bp.above().relative(d)).isAir()) {
                        nearWall = true; break;
                    }
                }
                if (nearWall || player.onGround()) {
                    Vec3 look = player.getLookAngle();
                    player.setDeltaMovement(look.x * 0.45, 0.92, look.z * 0.45);
                    player.hurtMarked = true;
                    player.fallDistance = 0.0F;
                    st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                    sl.playSound(null, bp, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45F, 1.85F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.3, 0.4, 0.3, 0.06);
                    player.getCooldowns().addCooldown(this, 7);
                } else {
                    player.displayClientMessage(Component.literal("[GARRAS MAGNÉTICAS] Aproxime-se de uma parede para escalar!").withStyle(ChatFormatting.YELLOW), true);
                }
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ferramenta de Exploração 3D — Clique Direito perto de paredes para escalar verticalmente!").withStyle(ChatFormatting.AQUA));
        }
    }

    /** 3. Deployable Bridge Gun — projects a 16-block walkable holographic steel bridge forward across any abyss! */
    public static class DeployableBridgeGunItem extends Item {
        public DeployableBridgeGunItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Direction dir = player.getDirection();
                Direction side = dir.getClockWise();
                BlockPos base = player.blockPosition().below();
                int placed = 0;
                BlockState bridgeMat = ExpansionBlocks.HOLO_SOLID_BRIDGE.get().defaultBlockState();
                for (int step = 1; step <= 16; step++) {
                    for (int w = -1; w <= 1; w++) {
                        BlockPos target = base.relative(dir, step).relative(side, w);
                        if (sl.isLoaded(target) && sl.getBlockState(target).isAir()) {
                            sl.setBlock(target, bridgeMat, 3);
                            placed++;
                        }
                    }
                }
                if (placed > 0) {
                    st.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                    sl.playSound(null, base, ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.0F, 1.35F);
                    player.displayClientMessage(Component.literal("[LANÇADOR DE PONTE] Passarela de 16m projetada (" + placed + " blocos)!").withStyle(ChatFormatting.AQUA), true);
                    player.getCooldowns().addCooldown(this, 24);
                }
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ferramenta de Exploração 3D — Projeta pontes sólidas de 16m sobre abismos instantaneamente!").withStyle(ChatFormatting.AQUA));
        }
    }

    /** 4. Kinetic Breach Charge — opens a clean 5x5 doorway through thick sector bulkheads! */
    public static class KineticBreachChargeItem extends Item {
        public KineticBreachChargeItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 target = player.getEyePosition().add(player.getLookAngle().scale(4.5));
                BlockPos center = BlockPos.containing(target);
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            BlockPos bp = center.offset(dx, dy, dz);
                            BlockState bs = sl.getBlockState(bp);
                            if (bs.isAir() || bs.is(ModBlocks.MEGASTRUCTURE_BLOCK.get()) || bs.is(ExpansionBlocks.HOLO_SAFE_BARRIER.get()) || bs.is(Blocks.BEDROCK)) continue;
                            if (bs.getDestroySpeed(sl, bp) >= 0) sl.destroyBlock(bp, true, player);
                        }
                    }
                }
                sl.playSound(null, center, ModSounds.PILEBUNKER_BLAST.get(), SoundSource.PLAYERS, 1.5F, 0.72F);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 2, 0.6, 0.6, 0.6, 0.0);
                if (!player.getAbilities().instabuild) st.shrink(1);
                player.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ferramenta de Exploração 3D — Abre passagens precisas 5x5 em paredes fortificadas!").withStyle(ChatFormatting.GOLD));
        }
    }

    /** 5. Structural Survey Scanner — locates nearest POI Outpost, Safe Zone, and Colossal Landmark! */
    public static class StructuralSurveyScannerItem extends Item {
        public StructuralSurveyScannerItem(Properties props) { super(props); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                int px = player.getBlockX(), pz = player.getBlockZ();
                int cellX = Math.floorDiv(px, 256), cellZ = Math.floorDiv(pz, 256);
                PalimpsestNoise.SectorSample s = PalimpsestNoise.sampleSector(px, pz);
                BlockPos safePos = SafeZoneRegistry.safeZoneCenterForHub(s.centerX(), s.centerZ(), s.primary());
                int poiX = cellX * 256 + 164, poiZ = cellZ * 256 + 96;
                int colX = cellX * 256 + 96, colZ = cellZ * 256 + 160;

                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 0.9F, 1.45F);
                player.displayClientMessage(Component.literal("═══ [SCANNER TOPOGRÁFICO — " + s.primary().displayTitle.split("—")[0].trim() + "] ═══")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
                player.displayClientMessage(Component.literal("• Zona Segura do Setor: X=" + safePos.getX() + " Y=" + safePos.getY() + " Z=" + safePos.getZ())
                        .withStyle(ChatFormatting.AQUA), false);
                player.displayClientMessage(Component.literal("• Ponto de Interesse (POI / Baús): X=" + poiX + " Z=" + poiZ + " (Material: " + s.primary().materialLabel + ")")
                        .withStyle(ChatFormatting.GREEN), false);
                player.displayClientMessage(Component.literal("• Colosso / Ruína Macro na Célula: X=" + colX + " Z=" + colZ)
                        .withStyle(ChatFormatting.YELLOW), false);
                player.getCooldowns().addCooldown(this, 40);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack st, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("Ferramenta de Exploração 3D — Localiza POIs com Baús, Zonas Seguras e Colossos!").withStyle(ChatFormatting.AQUA));
        }
    }
}
