package com.palimpsest.item;

import com.palimpsest.block.ExpansionBlocks;
import com.palimpsest.network.BeamVisualPayload;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 20 Brand-New Weapons (including the BLAME! Gravitational Sniper Rifle)
 * + 4 Brand-New Interactive BLAME! Manga Gadgets (Killy Regen Implant, Cibo Holo Decoy,
 *   Electro-Fisher EMP Grenade, Net-Gene Scanner that reveals fake hologram floors!).
 */
public final class ExpansionWeapons {

    public static final Map<String, DeferredItem<? extends Item>> ALL_WEAPONS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<? extends Item>> ALL_GADGETS = new LinkedHashMap<>();

    // =========================================================================
    // 20 BRAND-NEW 3D ANIMATED GECKOLIB WEAPONS!
    // =========================================================================
    public static final DeferredItem<GravSniperItem> GRAV_SNIPER = regWeapon("grav_sniper",
            () -> new GravSniperItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final DeferredItem<TacticalWeaponItem> SAFEGUARD_PULSE_CARBINE = regWeapon("safeguard_pulse_carbine",
            () -> new TacticalWeaponItem("safeguard_pulse_carbine", WeaponArchetype.BEAM_BURST, 24.0F, 96.0, 8, 1, "Carabina de Pulso Salvaguarda", "Dispara rajadas rápidas de plasma ciano a 96m."));
    public static final DeferredItem<TacticalWeaponItem> SILICON_DISINTEGRATOR = regWeapon("silicon_disintegrator",
            () -> new TacticalWeaponItem("silicon_disintegrator", WeaponArchetype.CORROSIVE_BEAM, 36.0F, 88.0, 14, 2, "Desintegrador de Silício", "Feixe biomecânico carmesim que aplica Decomposição III."));
    public static final DeferredItem<TacticalWeaponItem> NETSPHERE_RAIL_LANCE = regWeapon("netsphere_rail_lance",
            () -> new TacticalWeaponItem("netsphere_rail_lance", WeaponArchetype.RAILGUN, 95.0F, 260.0, 26, 0, "Lança Ferroviária da Rede", "Projétil magnético perfurante de 260m atravessando múltiplos alvos."));
    public static final DeferredItem<TacticalWeaponItem> SAFEGUARD_ARC_BLADE = regWeapon("safeguard_arc_blade",
            () -> new TacticalWeaponItem("safeguard_arc_blade", WeaponArchetype.ARC_MELEE, 28.0F, 18.0, 10, 1, "Lâmina de Arco Salvaguarda", "Espada de alta frequência que projeta arcos elétricos frontais."));
    public static final DeferredItem<TacticalWeaponItem> TOHA_PLASMA_CANNON = regWeapon("toha_plasma_cannon",
            () -> new TacticalWeaponItem("toha_plasma_cannon", WeaponArchetype.EXPLOSIVE_BEAM, 72.0F, 140.0, 30, 0, "Canhão de Plasma Toha Heavy", "Morteiro de plasma industrial com explosão de alto impacto."));
    public static final DeferredItem<TacticalWeaponItem> ELECTRO_FISHER_SPEAR = regWeapon("electro_fisher_spear",
            () -> new TacticalWeaponItem("electro_fisher_spear", WeaponArchetype.CHAIN_LIGHTNING, 32.0F, 42.0, 16, 1, "Lança dos Pescadores Elétricos", "Descarga em cadeia eletrocutando até 6 inimigos próximos."));
    public static final DeferredItem<TacticalWeaponItem> MOLECULAR_SAW = regWeapon("molecular_saw",
            () -> new TacticalWeaponItem("molecular_saw", WeaponArchetype.CHAINSAW, 22.0F, 6.5, 4, 2, "Serra Mono-Molecular", "Tritura inimigos e perfura concreto/aço instantaneamente."));
    public static final DeferredItem<TacticalWeaponItem> GRAVITY_HAMMER = regWeapon("gravity_hammer",
            () -> new TacticalWeaponItem("gravity_hammer", WeaponArchetype.GRAV_SLAM, 48.0F, 9.0, 24, 0, "Martelo Gravitacional", "Impacto sísmico em área 9m lançando inimigos pelos ares."));
    public static final DeferredItem<TacticalWeaponItem> THERMAL_LANCE = regWeapon("thermal_lance",
            () -> new TacticalWeaponItem("thermal_lance", WeaponArchetype.THERMAL_BEAM, 40.0F, 64.0, 12, 0, "Lança Térmica Industrial", "Feixe superaquecido que incendeia alvos e funde blindagens."));
    public static final DeferredItem<TacticalWeaponItem> SONIC_SCATTERGUN = regWeapon("sonic_scattergun",
            () -> new TacticalWeaponItem("sonic_scattergun", WeaponArchetype.SCATTER_CONE, 42.0F, 26.0, 18, 1, "Escopeta Sônica de Choque", "Cone acústico de 8 ondas repelindo hordas inteiras."));
    public static final DeferredItem<TacticalWeaponItem> NANO_NEEDLE_SMG = regWeapon("nano_needle_smg",
            () -> new TacticalWeaponItem("nano_needle_smg", WeaponArchetype.RAPID_SMG, 12.0F, 62.0, 3, 1, "Submetralhadora Nano-Agulha", "Cadência extrema (3 ticks) disparando micro-flechas."));
    public static final DeferredItem<TacticalWeaponItem> VOID_CLEAVER = regWeapon("void_cleaver",
            () -> new TacticalWeaponItem("void_cleaver", WeaponArchetype.VOID_DASH_BLADE, 38.0F, 14.0, 16, 2, "Cutelo do Vazio", "Avanço dimensional cortante rasgando inimigos no trajeto."));
    public static final DeferredItem<TacticalWeaponItem> HYDRAULIC_FLAK_CANNON = regWeapon("hydraulic_flak_cannon",
            () -> new TacticalWeaponItem("hydraulic_flak_cannon", WeaponArchetype.SCATTER_CONE, 52.0F, 34.0, 22, 0, "Canhão Flak Hidráulico", "Dispara rajada pressurizada de estilhaços metálicos."));
    public static final DeferredItem<TacticalWeaponItem> BIO_ACID_LAUNCHER = regWeapon("bio_acid_launcher",
            () -> new TacticalWeaponItem("bio_acid_launcher", WeaponArchetype.ACID_CLOUD, 28.0F, 52.0, 18, 2, "Lançador Bio-Ácido", "Projeta nuvens ácidas corrompidas (Veneno III + Fraqueza)."));
    public static final DeferredItem<TacticalWeaponItem> KINETIC_REVOLVER = regWeapon("kinetic_revolver",
            () -> new TacticalWeaponItem("kinetic_revolver", WeaponArchetype.RAILGUN, 58.0F, 130.0, 12, 0, "Revólver Cinético Pesado", "Magnum eletromagnética de alta precisão e dano crítico."));
    public static final DeferredItem<TacticalWeaponItem> PHOTON_GLAIVE = regWeapon("photon_glaive",
            () -> new TacticalWeaponItem("photon_glaive", WeaponArchetype.ARC_MELEE, 34.0F, 22.0, 12, 1, "Glaive Fotônica Holográfica", "Alabarda de luz sólida disparando ondas crescentes ciano."));
    public static final DeferredItem<TacticalWeaponItem> DISRUPTOR_BATON = regWeapon("disruptor_baton",
            () -> new TacticalWeaponItem("disruptor_baton", WeaponArchetype.STUN_BATON, 26.0F, 9.0, 12, 1, "Bastão Disruptor Salvaguarda", "Paralisa Salvaguardas e Silício com choques incapacitantes."));
    public static final DeferredItem<TacticalWeaponItem> CRYO_COOLANT_SPRAYER = regWeapon("cryo_coolant_sprayer",
            () -> new TacticalWeaponItem("cryo_coolant_sprayer", WeaponArchetype.CRYO_CONE, 22.0F, 24.0, 10, 1, "Projetor Criogênico de Fluido", "Congela inimigos em cone pressurizado (Lentidão IV)."));
    public static final DeferredItem<TacticalWeaponItem> TACHYON_CROSSBOW = regWeapon("tachyon_crossbow",
            () -> new TacticalWeaponItem("tachyon_crossbow", WeaponArchetype.RAILGUN, 76.0F, 220.0, 18, 1, "Besta de Táquions", "Disparo silencioso instantâneo perfurando alvos a 220m."));

    // =========================================================================
    // 4 BLAME! MANGA GADGETS (Completing the 10 Iconic BLAME! Innovations!)
    // =========================================================================
    public static final DeferredItem<KillyRegenImplantItem> KILLY_REGEN_IMPLANT = regGadget("killy_regen_implant",
            () -> new KillyRegenImplantItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<CiboHoloDecoyItem> CIBO_HOLO_DECOY = regGadget("cibo_holo_decoy",
            () -> new CiboHoloDecoyItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<EmpGrenadeItem> EMP_GRENADE = regGadget("emp_grenade",
            () -> new EmpGrenadeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<NetGeneScannerItem> NET_GENE_SCANNER = regGadget("net_gene_scanner",
            () -> new NetGeneScannerItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    private ExpansionWeapons() {}

    public static void init() {}

    private static <T extends Item> DeferredItem<T> regWeapon(String id, java.util.function.Supplier<T> sup) {
        DeferredItem<T> item = ModItems.ITEMS.register(id, sup);
        ALL_WEAPONS.put(id, item);
        return item;
    }

    private static <T extends Item> DeferredItem<T> regGadget(String id, java.util.function.Supplier<T> sup) {
        DeferredItem<T> item = ModItems.ITEMS.register(id, sup);
        ALL_GADGETS.put(id, item);
        return item;
    }

    public enum WeaponArchetype {
        BEAM_BURST, CORROSIVE_BEAM, RAILGUN, ARC_MELEE, EXPLOSIVE_BEAM,
        CHAIN_LIGHTNING, CHAINSAW, GRAV_SLAM, THERMAL_BEAM, SCATTER_CONE,
        RAPID_SMG, VOID_DASH_BLADE, ACID_CLOUD, STUN_BATON, CRYO_CONE
    }

    /** Multi-archetype 3D Animated GeckoLib weapon class powering 19 distinct PALIMPSEST / BLAME! firearms & melee weapons! */
    public static class TacticalWeaponItem extends PalimpsestGeoWeaponItem {
        private final WeaponArchetype archetype;
        private final float damage;
        private final double range;
        private final int cooldown;
        private final int beamColor; // 0 = red/gold, 1 = cyan, 2 = violet/crimson
        private final String displayTitle;
        private final String desc;

        public TacticalWeaponItem(String key, WeaponArchetype archetype, float damage, double range, int cooldown, int beamColor, String displayTitle, String desc) {
            super(key, new Item.Properties().stacksTo(1).rarity(damage >= 50 ? Rarity.EPIC : Rarity.RARE));
            this.archetype = archetype;
            this.damage = damage;
            this.range = range;
            this.cooldown = cooldown;
            this.beamColor = beamColor;
            this.displayTitle = displayTitle;
            this.desc = desc;
        }

        public static int getFireMode(ItemStack stack) {
            return net.minecraft.util.Mth.clamp(stack.getOrDefault(ModDataComponents.GBE_POWER_LEVEL.get(), 1), 1, 2);
        }

        public static void setModeDirect(ServerPlayer player, ItemStack stack, int mode) {
            int clamped = net.minecraft.util.Mth.clamp(mode, 1, 2);
            stack.set(ModDataComponents.GBE_POWER_LEVEL.get(), clamped);
            if (stack.getItem() instanceof TacticalWeaponItem tw) {
                tw.triggerModeSwitchAnim(player.serverLevel(), player, stack);
            }
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, clamped == 2 ? 1.35F : 0.95F);
            player.displayClientMessage(Component.literal("[" + stack.getHoverName().getString() + "] Modo: "
                    + (clamped == 2 ? "SOBRECARGA (+45% DANO)" : "PADRÃO TÁTICO"))
                    .withStyle(clamped == 2 ? ChatFormatting.RED : ChatFormatting.AQUA, ChatFormatting.BOLD), true);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.hurt(attacker.damageSources().mobAttack(attacker), Math.max(10.0F, damage * 0.65F));
            if (attacker instanceof Player p && attacker.level() instanceof ServerLevel sl) {
                triggerFireAnim(sl, p, stack);
            }
            if (archetype == WeaponArchetype.STUN_BATON) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 4));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 2));
            }
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide) {
                com.palimpsest.client.weapon.FirstPersonWeaponState.triggerRecoil(0.16F, 5.5F);
            } else if (level instanceof ServerLevel sl) {
                boolean overcharge = getFireMode(stack) == 2;
                triggerFireAnim(sl, player, stack);
                executeFire(sl, player, overcharge ? 1.45F : 1.0F);
                player.getCooldowns().addCooldown(this, overcharge ? (int) (cooldown * 1.45F) : cooldown);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        private void executeFire(ServerLevel sl, Player player, float dmgMult) {
            float dmg = damage * dmgMult;
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();

            switch (archetype) {
                case GRAV_SLAM -> {
                    sl.playSound(null, player.blockPosition(), ModSounds.GBE_FIRE.get(), SoundSource.PLAYERS, 1.5F, 0.55F);
                    sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 0.5, player.getZ(), 2, 1.5, 0.3, 1.5, 0);
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
                        if (e == player) continue;
                        e.hurt(sl.damageSources().playerAttack(player), dmg);
                        Vec3 push = e.position().subtract(player.position()).normalize().scale(1.6).add(0, 0.95, 0);
                        e.setDeltaMovement(push);
                        e.hurtMarked = true;
                    }
                }
                case VOID_DASH_BLADE -> {
                    player.setDeltaMovement(look.scale(2.1).add(0, 0.25, 0));
                    player.hurtMarked = true;
                    player.fallDistance = 0.0F;
                    sl.playSound(null, player.blockPosition(), ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.0F, 1.4F);
                    firePiercingRay(sl, player, eye, look, range, 2.2, dmg, false);
                }
                case CHAIN_LIGHTNING -> {
                    sl.playSound(null, player.blockPosition(), ModSounds.RAILGUN_FIRE.get(), SoundSource.PLAYERS, 1.3F, 1.2F);
                    LivingEntity first = findFirstTarget(sl, player, eye, look, range);
                    if (first != null) {
                        Vec3 prev = eye;
                        Set<Integer> hit = new HashSet<>();
                        LivingEntity cur = first;
                        for (int jump = 0; jump < 6 && cur != null; jump++) {
                            hit.add(cur.getId());
                            cur.hurt(sl.damageSources().indirectMagic(player, player), dmg * (1.0F - jump * 0.1F));
                            cur.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                            Vec3 cp = cur.getEyePosition();
                            sendBeam(sl, prev, cp, 1, 1);
                            prev = cp;
                            LivingEntity next = null;
                            double best = 144.0;
                            for (LivingEntity cand : sl.getEntitiesOfClass(LivingEntity.class, cur.getBoundingBox().inflate(12.0))) {
                                if (cand == player || hit.contains(cand.getId())) continue;
                                double d2 = cand.distanceToSqr(cur);
                                if (d2 < best) { best = d2; next = cand; }
                            }
                            cur = next;
                        }
                    } else {
                        sendBeam(sl, eye, eye.add(look.scale(range * 0.6)), 1, 1);
                    }
                }
                case SCATTER_CONE, CRYO_CONE -> {
                    sl.playSound(null, player.blockPosition(),
                            archetype == WeaponArchetype.CRYO_CONE ? SoundEvents.GLASS_BREAK : ModSounds.RAILGUN_FIRE.get(),
                            SoundSource.PLAYERS, 1.2F, archetype == WeaponArchetype.CRYO_CONE ? 1.5F : 0.75F);
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
                        if (e == player) continue;
                        Vec3 toE = e.getEyePosition().subtract(eye);
                        double dist = toE.length();
                        if (dist > range || dist < 0.2) continue;
                        if (toE.normalize().dot(look) > 0.72) {
                            e.hurt(sl.damageSources().indirectMagic(player, player), dmg);
                            if (archetype == WeaponArchetype.CRYO_CONE) {
                                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 4));
                                e.setTicksFrozen(180);
                            } else {
                                e.setDeltaMovement(e.getDeltaMovement().add(look.scale(1.3).add(0, 0.35, 0)));
                                e.hurtMarked = true;
                            }
                        }
                    }
                    sl.sendParticles(archetype == WeaponArchetype.CRYO_CONE ? ParticleTypes.SNOWFLAKE : ParticleTypes.SONIC_BOOM,
                            eye.x + look.x * 3, eye.y + look.y * 3, eye.z + look.z * 3, 18, 1.4, 1.0, 1.4, 0.08);
                }
                case EXPLOSIVE_BEAM -> {
                    sl.playSound(null, player.blockPosition(), ModSounds.GBE_FIRE.get(), SoundSource.PLAYERS, 1.6F, 0.85F);
                    Vec3 hitPos = firePiercingRay(sl, player, eye, look, range, 1.6, dmg, false);
                    sl.explode(player, hitPos.x, hitPos.y, hitPos.z, 3.2F, Level.ExplosionInteraction.MOB);
                }
                case CHAINSAW -> {
                    sl.playSound(null, player.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 1.0F, 0.7F);
                    Vec3 tip = eye.add(look.scale(3.6));
                    BlockPos bp = BlockPos.containing(tip);
                    BlockState bs = sl.getBlockState(bp);
                    if (!bs.isAir() && bs.getDestroySpeed(sl, bp) >= 0 && bs.getDestroySpeed(sl, bp) < 20.0F) {
                        sl.destroyBlock(bp, true, player);
                    }
                    firePiercingRay(sl, player, eye, look, range, 1.4, dmg, false);
                }
                default -> {
                    sl.playSound(null, player.blockPosition(),
                            beamColor == 0 ? ModSounds.GBE_FIRE.get() : ModSounds.RAILGUN_FIRE.get(),
                            SoundSource.PLAYERS, 1.15F, 1.15F);
                    Vec3 end = firePiercingRay(sl, player, eye, look, range, archetype == WeaponArchetype.RAILGUN ? 1.4 : 1.0, dmg, archetype == WeaponArchetype.RAILGUN);
                    sendBeam(sl, eye.add(look.scale(0.8)), end, archetype == WeaponArchetype.RAILGUN ? 2 : 1, beamColor);
                }
            }
        }

        private Vec3 firePiercingRay(ServerLevel sl, Player player, Vec3 start, Vec3 dir, double maxDist, double hitR, float dmg, boolean pierceBlocks) {
            Set<Integer> hit = new HashSet<>();
            Vec3 lastPos = start.add(dir.scale(maxDist));
            for (double d = 1.2; d <= maxDist; d += 1.2) {
                Vec3 p = start.add(dir.scale(d));
                BlockPos bp = BlockPos.containing(p);
                if (!sl.isLoaded(bp)) { lastPos = p; break; }
                if (!pierceBlocks && !sl.getBlockState(bp).isAir() && !sl.getBlockState(bp).getCollisionShape(sl, bp).isEmpty()) {
                    lastPos = p;
                    break;
                }
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(hitR))) {
                    if (e == player || !hit.add(e.getId())) continue;
                    e.hurt(sl.damageSources().indirectMagic(player, player), dmg);
                    if (archetype == WeaponArchetype.CORROSIVE_BEAM) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 2));
                    if (archetype == WeaponArchetype.THERMAL_BEAM) e.igniteForSeconds(6.0F);
                    if (archetype == WeaponArchetype.ACID_CLOUD) {
                        e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2));
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
                    }
                    if (archetype == WeaponArchetype.STUN_BATON) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 4));
                    }
                }
            }
            return lastPos;
        }

        private LivingEntity findFirstTarget(ServerLevel sl, Player player, Vec3 start, Vec3 dir, double maxDist) {
            for (double d = 1.5; d <= maxDist; d += 1.5) {
                Vec3 p = start.add(dir.scale(d));
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.6))) {
                    if (e != player) return e;
                }
            }
            return null;
        }

        private void sendBeam(ServerLevel sl, Vec3 s, Vec3 e, int tier, int colorMode) {
            BeamVisualPayload pkt = new BeamVisualPayload(s.x, s.y, s.z, e.x, e.y, e.z, tier, colorMode);
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(s) < 300.0 * 300.0) PacketDistributor.sendToPlayer(sp, pkt);
            }
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal(displayTitle + " | Dano: " + (int) damage + " | Alcance: " + (int) range + "m").withStyle(ChatFormatting.GOLD));
            tip.add(Component.literal(desc).withStyle(ChatFormatting.GRAY));
        }
    }

    /** BLAME! Innovation #4: Killy's Cybernetic Regenerative Implant (active heal + passive death-defy survival!). */
    public static class KillyRegenImplantItem extends Item {
        public KillyRegenImplantItem(Properties properties) { super(properties); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                player.heal(16.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 2));
                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.4F);
                sl.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 14, 0.5, 0.5, 0.5, 0.05);
                player.displayClientMessage(Component.literal("[IMPLANTE DE KILLY] Regeneração cibernética ativada!").withStyle(ChatFormatting.GREEN), true);
                player.getCooldowns().addCooldown(this, 200);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("BLAME! // Implante Cibernético Regenerativo de Killy").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
            tip.add(Component.literal("Passivo: Impede golpes fatais automaticamente (60s recarga) | Clique Direito: Cura rápida.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** BLAME! Innovation #5: Cibo's Holographic Decoy Projector (taunts & distracts all nearby hostiles!). */
    public static class CiboHoloDecoyItem extends Item {
        public CiboHoloDecoyItem(Properties properties) { super(properties); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 decoyPos = player.position().add(player.getLookAngle().scale(6.0));
                sl.sendParticles(ParticleTypes.END_ROD, decoyPos.x, decoyPos.y + 1.0, decoyPos.z, 45, 0.5, 1.2, 0.5, 0.05);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, decoyPos.x, decoyPos.y + 1.0, decoyPos.z, 35, 0.6, 1.0, 0.6, 0.08);
                sl.playSound(null, player.blockPosition(), ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.0F, 1.6F);
                int distracted = 0;
                for (Mob mob : sl.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(26.0))) {
                    if (mob.getTarget() == player) {
                        mob.setTarget(null);
                        mob.getNavigation().moveTo(decoyPos.x, decoyPos.y, decoyPos.z, 1.35);
                        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                        distracted++;
                    }
                }
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0));
                player.displayClientMessage(Component.literal("[ISCA HOLOGRÁFICA DE CIBO] " + distracted + " inimigo(s) distraído(s) pelo holograma!")
                        .withStyle(ChatFormatting.AQUA), true);
                player.getCooldowns().addCooldown(this, 140);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("BLAME! // Projetor de Isca Holográfica de Cibo").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
            tip.add(Component.literal("Projeta um holograma tático que atrai Salvaguardas e concede camuflagem temporária.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** BLAME! Innovation #6: Electro-Fishers EMP Grenade (massive 14m EMP stun & electrical burst!). */
    public static class EmpGrenadeItem extends Item {
        public EmpGrenadeItem(Properties properties) { super(properties); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 center = player.getEyePosition().add(player.getLookAngle().scale(8.0));
                sl.playSound(null, BlockPos.containing(center), ModSounds.RAILGUN_FIRE.get(), SoundSource.PLAYERS, 2.0F, 0.65F);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 80, 4.0, 2.5, 4.0, 0.25);
                sl.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 4, 1.0, 1.0, 1.0, 0.0);
                int stunned = 0;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(14.0))) {
                    if (e == player) continue;
                    e.hurt(sl.damageSources().indirectMagic(player, player), 34.0F);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 5));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 3));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                    stunned++;
                }
                if (!player.getAbilities().instabuild) st.shrink(1);
                player.displayClientMessage(Component.literal("[GRANADA EMP — PESCADORES ELÉTRICOS] " + stunned + " alvo(s) paralisado(s)!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
                player.getCooldowns().addCooldown(this, 30);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("BLAME! // Granada EMP dos Pescadores Elétricos").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            tip.add(Component.literal("Pulso eletromagnético de 14m que paralisa Salvaguardas e máquinas hostis.").withStyle(ChatFormatting.GRAY));
        }
    }

    /** BLAME! Innovation #7: Net-Terminal Gene Scanner — REVEALS hidden fake hologram trap floors & nearby bosses! */
    public static class NetGeneScannerItem extends Item {
        public NetGeneScannerItem(Properties properties) { super(properties); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack st = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                BlockPos origin = player.blockPosition();
                int trapsFound = 0;
                List<BlockPos> traps = new ArrayList<>();
                for (int dx = -16; dx <= 16; dx++) {
                    for (int dy = -6; dy <= 6; dy++) {
                        for (int dz = -16; dz <= 16; dz++) {
                            BlockPos bp = origin.offset(dx, dy, dz);
                            if (!sl.isLoaded(bp)) continue;
                            BlockState bs = sl.getBlockState(bp);
                            if (bs.is(ExpansionBlocks.HOLO_FAKE_FLOOR.get())
                                    || bs.is(ExpansionBlocks.HOLO_FAKE_BRIDGE.get())
                                    || bs.is(ExpansionBlocks.GLITCH_VOID_TILE.get())) {
                                trapsFound++;
                                if (traps.size() < 90) traps.add(bp);
                            }
                        }
                    }
                }
                for (BlockPos tp : traps) {
                    sl.sendParticles(ParticleTypes.FLAME, tp.getX() + 0.5, tp.getY() + 1.05, tp.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
                }
                int mobsScanned = 0;
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(48.0))) {
                    if (e == player) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0));
                    mobsScanned++;
                }
                sl.playSound(null, origin, ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.65F);
                player.displayClientMessage(Component.literal("[SCANNER DE GENE DE REDE] " + trapsFound
                        + " piso(s) holográfico(s) FALSO(S) revelado(s) em vermelho | " + mobsScanned + " entidade(s) marcadas!")
                        .withStyle(trapsFound > 0 ? ChatFormatting.RED : ChatFormatting.AQUA, ChatFormatting.BOLD), false);
                player.getCooldowns().addCooldown(this, 40);
            }
            return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.literal("BLAME! // Scanner de Gene Terminal de Rede").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
            tip.add(Component.literal("Revela pisos holográficos/glitch FALSOS com chamas de alerta e marca chefes/inimigos a 48m!").withStyle(ChatFormatting.GRAY));
        }
    }
}
