package com.palimpsest.entity;

import com.palimpsest.client.renderer.PalimpsestGeoRenderer;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 30 Brand-New Mobs for PALIMPSEST:
 *  - 10 Passive / Ecosystem Creatures (holo_wisp, data_jelly, micro_welder, vent_crawler, alloy_crab,
 *      shaft_owl, conduit_strider, spore_drifter, pipe_slug, memory_orb)
 *  - 20 Hostile Monsters across all 14 Biomes (safeguard_sniper, safeguard_hound, safeguard_interceptor,
 *      safeguard_enforcer, silicon_assassin, silicon_brute, silicon_weaver, silicon_stalker,
 *      infected_husk, glitch_phantom, corrupted_drone, holo_mimic, holo_sentinel, fissure_golem,
 *      monolith_warden, megadeck_strider, duct_leech, boiler_juggernaut, marble_archer, abyssal_leech)
 */
public final class ExpansionEntities {

    public record MobSpec(
            String id,
            boolean hostile,
            String rigKey,
            float width, float height, float scale, float shadow,
            double maxHp, double speed, double damage, double armor,
            boolean hoverer, boolean rangedLaser, boolean teleporter, boolean appliesWither, boolean appliesSlow,
            int eggPrimary, int eggSecondary
    ) {}

    public static final Map<String, MobSpec> SPECS = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<EntityType<?>, ? extends EntityType<? extends Mob>>> ALL_TYPES = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<DeferredSpawnEggItem>> ALL_EGGS = new LinkedHashMap<>();

    // --- 10 PASSIVE MOBS ---
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> HOLO_WISP = regPassive(
            new MobSpec("holo_wisp", false, "quantum_moth", 0.65F, 0.75F, 0.95F, 0.25F, 14, 0.30, 0, 0, true, false, false, false, false, 0x164E63, 0x5CE6FF));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> DATA_JELLY = regPassive(
            new MobSpec("data_jelly", false, "abyssal_medusa", 0.85F, 1.0F, 0.62F, 0.35F, 18, 0.24, 0, 0, true, false, false, false, false, 0x1E293B, 0x38BDF8));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> MICRO_WELDER = regPassive(
            new MobSpec("micro_welder", false, "maintenance_drone", 0.70F, 0.70F, 0.88F, 0.30F, 22, 0.28, 0, 4, true, false, false, false, false, 0x3F3F46, 0xF59E0B));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> VENT_CRAWLER = regPassive(
            new MobSpec("vent_crawler", false, "silicon_beetle", 0.75F, 0.55F, 0.92F, 0.32F, 16, 0.26, 0, 2, false, false, false, false, false, 0x44403C, 0xA8A29E));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> ALLOY_CRAB = regPassive(
            new MobSpec("alloy_crab", false, "silicon_beetle", 0.90F, 0.65F, 1.08F, 0.40F, 26, 0.25, 0, 8, false, false, false, false, false, 0x52525B, 0x38BDF8));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> SHAFT_OWL = regPassive(
            new MobSpec("shaft_owl", false, "quantum_moth", 0.80F, 0.90F, 1.15F, 0.35F, 20, 0.32, 0, 2, true, false, false, false, false, 0xE2E8F0, 0xFBBF24));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> CONDUIT_STRIDER = regPassive(
            new MobSpec("conduit_strider", false, "worker_automaton", 0.90F, 1.50F, 1.05F, 0.45F, 30, 0.27, 0, 4, false, false, false, false, false, 0x64748B, 0x67E8F9));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> SPORE_DRIFTER = regPassive(
            new MobSpec("spore_drifter", false, "biolum_ray", 0.90F, 0.65F, 0.95F, 0.35F, 16, 0.25, 0, 0, true, false, false, false, false, 0x581C87, 0xE879F9));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> PIPE_SLUG = regPassive(
            new MobSpec("pipe_slug", false, "cable_eel", 0.80F, 0.55F, 0.90F, 0.32F, 18, 0.22, 0, 2, false, false, false, false, false, 0x064E3B, 0x34D399));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> MEMORY_ORB = regPassive(
            new MobSpec("memory_orb", false, "chorus_obelisk", 0.75F, 0.95F, 0.48F, 0.30F, 24, 0.26, 0, 4, true, false, false, false, false, 0x78350F, 0xFDE047));

    // --- 20 HOSTILE MOBS ---
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SAFEGUARD_SNIPER = regHostile(
            new MobSpec("safeguard_sniper", true, "safeguard_exterminator", 0.75F, 2.05F, 1.05F, 0.45F, 48, 0.30, 12, 6, false, true, false, false, false, 0xD4D4D8, 0x06B6D4));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SAFEGUARD_HOUND = regHostile(
            new MobSpec("safeguard_hound", true, "pipe_crawler", 1.05F, 0.85F, 1.05F, 0.50F, 44, 0.40, 10, 4, false, false, false, false, false, 0xE4E4E7, 0xEF4444));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SAFEGUARD_INTERCEPTOR = regHostile(
            new MobSpec("safeguard_interceptor", true, "grav_turret", 1.05F, 1.45F, 1.05F, 0.50F, 54, 0.34, 11, 8, true, true, false, false, false, 0xCBD5E1, 0x38BDF8));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SAFEGUARD_ENFORCER = regHostile(
            new MobSpec("safeguard_enforcer", true, "steam_automaton", 1.15F, 2.55F, 1.18F, 0.65F, 86, 0.25, 14, 12, false, false, false, false, true, 0x27272A, 0xDC2626));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SILICON_ASSASSIN = regHostile(
            new MobSpec("silicon_assassin", true, "silicon_life", 0.80F, 2.40F, 1.02F, 0.45F, 52, 0.41, 13, 4, false, false, true, true, false, 0x1F1218, 0xF43F5E));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SILICON_BRUTE = regHostile(
            new MobSpec("silicon_brute", true, "stone_sentinel", 1.25F, 2.95F, 1.28F, 0.72F, 110, 0.24, 17, 10, false, false, false, true, false, 0x2A141A, 0xEA580C));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SILICON_WEAVER = regHostile(
            new MobSpec("silicon_weaver", true, "silicon_harvester", 1.15F, 2.35F, 0.96F, 0.60F, 56, 0.33, 10, 5, false, true, false, true, true, 0x311022, 0xD946EF));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> SILICON_STALKER = regHostile(
            new MobSpec("silicon_stalker", true, "silicon_life", 0.85F, 2.55F, 1.08F, 0.48F, 62, 0.37, 12, 6, false, false, false, true, false, 0x1C1917, 0xFB923C));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> INFECTED_HUSK = regHostile(
            new MobSpec("infected_husk", true, "safeguard_exterminator", 0.80F, 2.10F, 1.04F, 0.48F, 58, 0.29, 11, 5, false, false, false, true, false, 0x4C0519, 0xE11D48));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> GLITCH_PHANTOM = regHostile(
            new MobSpec("glitch_phantom", true, "energy_wraith", 0.85F, 2.25F, 1.08F, 0.45F, 50, 0.35, 12, 4, true, true, true, false, false, 0x3B0764, 0xEC4899));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> CORRUPTED_DRONE = regHostile(
            new MobSpec("corrupted_drone", true, "grav_turret", 1.00F, 1.35F, 0.95F, 0.45F, 46, 0.33, 10, 5, true, true, true, true, false, 0x581C87, 0xF43F5E));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> HOLO_MIMIC = regHostile(
            new MobSpec("holo_mimic", true, "energy_wraith", 0.85F, 2.10F, 1.00F, 0.45F, 48, 0.36, 11, 4, true, false, true, false, false, 0x0E7490, 0x22D3EE));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> HOLO_SENTINEL = regHostile(
            new MobSpec("holo_sentinel", true, "chorus_obelisk", 1.05F, 2.65F, 1.08F, 0.58F, 68, 0.28, 13, 8, true, true, false, false, true, 0x155E75, 0x67E8F9));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> FISSURE_GOLEM = regHostile(
            new MobSpec("fissure_golem", true, "stone_sentinel", 1.30F, 3.00F, 1.32F, 0.78F, 120, 0.22, 18, 14, false, false, false, false, true, 0x334155, 0xF59E0B));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> MONOLITH_WARDEN = regHostile(
            new MobSpec("monolith_warden", true, "chorus_obelisk", 1.15F, 2.85F, 1.18F, 0.62F, 82, 0.27, 14, 10, true, true, false, false, false, 0x475569, 0xE2E8F0));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> MEGADECK_STRIDER = regHostile(
            new MobSpec("megadeck_strider", true, "silicon_harvester", 1.25F, 2.85F, 1.15F, 0.65F, 76, 0.34, 14, 8, false, true, false, false, false, 0x1E3A5F, 0x38BDF8));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> DUCT_LEECH = regHostile(
            new MobSpec("duct_leech", true, "pipe_crawler", 0.95F, 0.65F, 0.88F, 0.42F, 34, 0.38, 8, 2, false, false, false, true, true, 0x1E293B, 0x10B981));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> BOILER_JUGGERNAUT = regHostile(
            new MobSpec("boiler_juggernaut", true, "steam_automaton", 1.25F, 2.80F, 1.25F, 0.72F, 108, 0.23, 16, 12, false, false, false, false, false, 0x7C2D12, 0xFBBF24));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> MARBLE_ARCHER = regHostile(
            new MobSpec("marble_archer", true, "stone_sentinel", 0.90F, 2.40F, 1.02F, 0.50F, 58, 0.28, 12, 7, false, true, false, false, false, 0xE7E5E4, 0xD97706));
    public static final DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> ABYSSAL_LEECH = regHostile(
            new MobSpec("abyssal_leech", true, "abyssal_medusa", 1.05F, 1.65F, 0.92F, 0.50F, 64, 0.32, 13, 6, true, true, true, true, false, 0x09090B, 0xA855F7));

    private ExpansionEntities() {}

    public static void init() {}

    private static DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> regPassive(MobSpec spec) {
        SPECS.put(spec.id(), spec);
        DeferredHolder<EntityType<?>, EntityType<ExpansionPassiveMob>> holder = ModEntities.ENTITY_TYPES.register(spec.id(),
                () -> EntityType.Builder.<ExpansionPassiveMob>of((t, lvl) -> new ExpansionPassiveMob(t, lvl, spec), MobCategory.CREATURE)
                        .sized(spec.width(), spec.height()).clientTrackingRange(18).build(spec.id()));
        ALL_TYPES.put(spec.id(), holder);
        ALL_EGGS.put(spec.id(), ModItems.ITEMS.register(spec.id() + "_spawn_egg",
                () -> new DeferredSpawnEggItem(holder, spec.eggPrimary(), spec.eggSecondary(), new Item.Properties())));
        return holder;
    }

    private static DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> regHostile(MobSpec spec) {
        SPECS.put(spec.id(), spec);
        DeferredHolder<EntityType<?>, EntityType<ExpansionHostileMob>> holder = ModEntities.ENTITY_TYPES.register(spec.id(),
                () -> EntityType.Builder.<ExpansionHostileMob>of((t, lvl) -> new ExpansionHostileMob(t, lvl, spec), MobCategory.MONSTER)
                        .sized(spec.width(), spec.height()).clientTrackingRange(20).build(spec.id()));
        ALL_TYPES.put(spec.id(), holder);
        ALL_EGGS.put(spec.id(), ModItems.ITEMS.register(spec.id() + "_spawn_egg",
                () -> new DeferredSpawnEggItem(holder, spec.eggPrimary(), spec.eggSecondary(), new Item.Properties())));
        return holder;
    }

    public static void registerAttributes(EntityAttributeCreationEvent e) {
        for (Map.Entry<String, MobSpec> entry : SPECS.entrySet()) {
            MobSpec s = entry.getValue();
            EntityType<? extends Mob> type = ALL_TYPES.get(entry.getKey()).get();
            AttributeSupplier.Builder b = s.hostile() ? Monster.createMonsterAttributes() : Mob.createMobAttributes();
            b.add(Attributes.MAX_HEALTH, s.maxHp())
                    .add(Attributes.MOVEMENT_SPEED, s.speed())
                    .add(Attributes.ARMOR, s.armor())
                    .add(Attributes.FOLLOW_RANGE, s.rangedLaser() ? 48.0 : 32.0);
            if (s.hostile()) b.add(Attributes.ATTACK_DAMAGE, s.damage());
            e.put(type, b.build());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent e) {
        for (Map.Entry<String, MobSpec> entry : SPECS.entrySet()) {
            EntityType type = ALL_TYPES.get(entry.getKey()).get();
            if (entry.getValue().hostile()) {
                e.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            } else {
                e.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        for (Map.Entry<String, MobSpec> entry : SPECS.entrySet()) {
            MobSpec s = entry.getValue();
            EntityType type = ALL_TYPES.get(entry.getKey()).get();
            e.registerEntityRenderer(type, c -> new PalimpsestGeoRenderer(c, s.rigKey(), s.id(), s.shadow(), s.scale()));
        }
    }

    // =========================================================================
    // PASSIVE ECOSYSTEM ENTITY CLASS (10 Passive Mobs)
    // =========================================================================
    public static class ExpansionPassiveMob extends LivingFaunaEntities.BaseLivingFauna {
        private final MobSpec spec;

        public ExpansionPassiveMob(EntityType<? extends PathfinderMob> type, Level level, MobSpec spec) {
            super(type, level, spec.rigKey(),
                    spec.id().contains("holo") || spec.id().contains("data") ? ModItems.DATA_CONDUCTOR : ModItems.BIOSYNTH_MEAT,
                    ModItems.STRUCTURAL_SCRAP,
                    spec.hoverer());
            this.spec = spec;
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) { return false; }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!this.level().isClientSide && "memory_orb".equals(spec.id())) {
                player.displayClientMessage(Component.literal("[ORBE DE MEMÓRIA 2089] \"As camadas acima e abaixo nunca terminam — siga o sinal da Rede.\"")
                        .withStyle(ChatFormatting.GOLD), false);
                this.level().playSound(null, this.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.NEUTRAL, 0.8F, 1.4F);
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
    }

    // =========================================================================
    // HOSTILE COMBAT ENTITY CLASS (20 Hostile Mobs)
    // =========================================================================
    public static class ExpansionHostileMob extends PalimpsestMobBase {
        private final MobSpec spec;
        private int rangedCooldown = 45;
        private int blinkCooldown = 70;

        public ExpansionHostileMob(EntityType<? extends Monster> type, Level level, MobSpec spec) {
            super(type, level, spec.rigKey());
            this.spec = spec;
            if (spec.hoverer()) this.setNoGravity(true);
            this.xpReward = (int) Math.max(8, spec.maxHp() / 4);
            // v1.2.0 Live Faction Warfare AI: Safeguard & Silicon Life fight each other on sight!
            if (level != null && !level.isClientSide) {
                if (spec.id().contains("safeguard")) {
                    this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 12, true, false,
                            com.palimpsest.event.LivingEcosystemDirector::isSiliconFaction));
                } else if (spec.id().contains("silicon") || spec.id().contains("corrupt") || spec.id().contains("glitch")) {
                    this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 12, true, false,
                            com.palimpsest.event.LivingEcosystemDirector::isSafeguardFaction));
                }
            }
        }

        @Override
        public boolean canDrownInFluidType(FluidType type) { return false; }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.18, false));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
            this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        @Override
        public boolean doHurtTarget(Entity target) {
            boolean hit = super.doHurtTarget(target);
            if (hit && target instanceof LivingEntity living) {
                if (spec.appliesWither()) living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                if (spec.appliesSlow()) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 2));
            }
            return hit;
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) return;

            LivingEntity target = this.getTarget();
            if (spec.hoverer()) {
                this.fallDistance = 0.0F;
                double desiredY = (target != null && target.isAlive()) ? target.getY() + 2.4 : this.getY() + Math.sin(this.tickCount * 0.1) * 0.35;
                double vy = Math.max(-0.18, Math.min(0.18, (desiredY - this.getY()) * 0.14));
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x * 0.92, vy, v.z * 0.92);
            }

            if (target != null && target.isAlive()) {
                double distSq = this.distanceToSqr(target);
                if (spec.rangedLaser() && --rangedCooldown <= 0 && distSq > 25.0 && distSq < 46.0 * 46.0 && this.hasLineOfSight(target)) {
                    rangedCooldown = "safeguard_sniper".equals(spec.id()) ? 52 : 68;
                    this.triggerSpecialAnim();
                    Vec3 s = this.getEyePosition();
                    Vec3 e = target.getEyePosition();
                    target.hurt(sl.damageSources().mobAttack(this), (float) (spec.damage() * 0.85));
                    if (spec.appliesWither()) target.addEffect(new MobEffectInstance(MobEffects.WITHER, 70, 0));
                    if (spec.appliesSlow()) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1));
                    int col = (spec.id().contains("corrupted") || spec.id().contains("glitch") || spec.id().contains("silicon") || spec.id().contains("abyssal")) ? 2 : 1;
                    BeamVisualPayload pkt = new BeamVisualPayload(s.x, s.y, s.z, e.x, e.y, e.z, 1, col);
                    for (ServerPlayer sp : sl.players()) {
                        if (sp.distanceToSqr(s) < 160.0 * 160.0) PacketDistributor.sendToPlayer(sp, pkt);
                    }
                    sl.playSound(null, this.blockPosition(), ModSounds.RAILGUN_FIRE.get(), SoundSource.HOSTILE, 1.1F, 1.25F);
                }

                if (spec.teleporter() && --blinkCooldown <= 0 && distSq > 36.0 && distSq < 32.0 * 32.0) {
                    blinkCooldown = 95;
                    double ang = this.random.nextDouble() * Math.PI * 2.0;
                    double nx = target.getX() + Math.cos(ang) * 4.2;
                    double nz = target.getZ() + Math.sin(ang) * 4.2;
                    double ny = target.getY() + (spec.hoverer() ? 1.5 : 0.2);
                    sl.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 18, 0.4, 0.7, 0.4, 0.1);
                    this.teleportTo(nx, ny, nz);
                    sl.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.8F, 1.3F);
                }
            }
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
            super.dropCustomDeathLoot(level, source, recentlyHit);
            if (this.random.nextFloat() < 0.22F) {
                this.spawnAtLocation(new ItemStack(ModItems.QUANTUM_CORE.get(), 1));
            } else if (this.random.nextFloat() < 0.35F) {
                this.spawnAtLocation(new ItemStack(ExpansionWeapons.EMP_GRENADE.get(), 1));
            }
        }
    }
}
