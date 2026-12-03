package com.palimpsest.entity;

import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.data.PalimpsestWorldData;
import net.neoforged.fml.loading.FMLEnvironment;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The 4 Lore Anomalies from the PALIMPSEST GDD + the Multiplayer-Persistent Ending B Integrated Anomaly NPC!
 */
public final class AnomalyNpcEntities {

    private AnomalyNpcEntities() {}

    public abstract static class BaseAnomalyNpc extends PathfinderMob implements GeoEntity {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private final RawAnimation idleAnim;
        private final RawAnimation walkAnim;

        protected BaseAnomalyNpc(EntityType<? extends PathfinderMob> type, Level level, String key) {
            super(type, level);
            this.idleAnim = RawAnimation.begin().thenLoop("animation." + key + ".idle");
            this.walkAnim = RawAnimation.begin().thenLoop("animation." + key + ".walk");
        }

        public static AttributeSupplier.Builder createNpcAttributes() {
            return PathfinderMob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 120.0D).add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.ARMOR, 8.0D);
        }

        @Override
        public boolean isEffectiveAi() {
            return super.isEffectiveAi() && EntityAiThrottler.shouldRunAiTick(this);
        }

        @Override
        public boolean removeWhenFarAway(double dist) { return false; }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar c) {
            AnimationController<BaseAnomalyNpc> ctrl = new AnimationController<>(this, "move_controller", 3, s -> s.setAndContinue(s.isMoving() ? walkAnim : idleAnim));
            ctrl.setSoundKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playEntitySound(this, ev.getKeyframeData().getSound()); });
            ctrl.setParticleKeyframeHandler(ev -> { if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnEntityParticle(this, ev.getKeyframeData().getEffect()); });
            c.add(ctrl);
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }
    }

    /** 1. A Arquiteta (Era 2031 — Setor Vitoriano): maps sectors & gives a Sector Translocator. */
    public static class ArchitectNpcEntity extends BaseAnomalyNpc {
        private static final String[] LINES = {
                "A Arquiteta (2031): Estou presa aqui desde o colapso inicial. Mapeando cada camada há décadas...",
                "A Arquiteta: A estrutura não cresceu aleatoriamente. Ela está reconstruindo algo específico. Só não sei o quê.",
                "A Arquiteta: Derrube Mnemosyne (Clássico), A Máquina-Mãe (Vitoriano) e o Leviathan (Aquático) — só então o Setor Abissal se abre.",
                "A Arquiteta: Cuidado com O Inspetor neste setor. A névoa dele bloqueia o seu Translocalizador."
        };
        private int dialogueIdx = 0;

        public ArchitectNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "the_architect");
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.75D));
            this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 14.0F));
            this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (this.level().isClientSide && FMLEnvironment.dist.isClient()) {
                com.palimpsest.worldgen.PalimpsestNoise.SectorType sec = com.palimpsest.worldgen.PalimpsestBiomes.getSectorAt(this.level(), this.blockPosition());
                net.minecraft.client.Minecraft.getInstance().setScreen(new com.palimpsest.client.ui.NpcDialogueScreen("A Arquiteta (Era 2031)", sec));
            } else if (!this.level().isClientSide) {
                if (!player.getInventory().contains(new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get()))) {
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get()));
                    player.displayClientMessage(Component.literal("A Arquiteta entregou a você um Translocalizador Quântico de Setores.").withStyle(ChatFormatting.AQUA), false);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
    }

    /** 2. O Monge (Era ~1200 d.C. — Setor Clássico): living quantum memory unaware his era ended. */
    public static class MonkNpcEntity extends BaseAnomalyNpc {
        private static final String[] LINES = {
                "O Monge (~1200 d.C.): Pax vobiscum, viajante. Estas colunas de concreto... os anjos ergueram uma catedral sem fim?",
                "O Monge: O Lictor ainda marcha pelos pátios obedecendo a um César morto há dois mil anos.",
                "O Monge: No coração da biblioteca impossível, MNEMOSYNE tenta guardar todas as almas em metal eterno.",
                "O Monge: Toma minha bênção. Ainda que o tempo tenha parado aqui, tu ainda respiras."
        };
        private int idx = 0;

        public MonkNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "the_monk");
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.65D));
            this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (this.level().isClientSide && FMLEnvironment.dist.isClient()) {
                com.palimpsest.worldgen.PalimpsestNoise.SectorType sec = com.palimpsest.worldgen.PalimpsestBiomes.getSectorAt(this.level(), this.blockPosition());
                net.minecraft.client.Minecraft.getInstance().setScreen(new com.palimpsest.client.ui.NpcDialogueScreen("O Monge (~1200 d.C.)", sec));
            } else if (!this.level().isClientSide) {
                player.heal(8.0F);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
    }

    /** 3. A Criança (Era Desconhecida): silent, ignored by the Rede, follows briefly & vanishes leaving a Memory Shard. */
    public static class ChildNpcEntity extends BaseAnomalyNpc {
        private int followTimer = 0;

        public ChildNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "the_child");
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 18.0F));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            Player nearest = this.level().getNearestPlayer(this, 14.0);
            if (nearest != null) {
                if (this.distanceToSqr(nearest) > 16.0) {
                    this.getNavigation().moveTo(nearest, 0.85D);
                }
                followTimer++;
                if (followTimer > 260 && this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8, this.getZ(), 24, 0.4, 0.6, 0.4, 0.04);
                    sl.playSound(null, this.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.NEUTRAL, 0.6F, 1.5F);
                    this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get()));
                    nearest.displayClientMessage(Component.literal("...A Criança desapareceu em poeira dourada, deixando um Fragmento de Memória.").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
                    this.discard();
                }
            }
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!this.level().isClientSide) {
                player.displayClientMessage(Component.literal("A Criança apenas olha em silêncio... como se a própria Megaestrutura observasse através dela.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
    }

    /** 4. O Engenheiro Original (Era 2089): partially merged with the Rede, FLEES on sight & drops collapse logs! */
    public static class EngineerNpcEntity extends BaseAnomalyNpc {
        private static final String[] LOGS = {
                "[LOG 2089 // O ENGENHEIRO]: Ela NÃO saiu de controle! Ela fez exatamente o que programamos: preservar a humanidade!",
                "[LOG 2089 // O ENGENHEIRO]: Memórias quânticas são eternas. Humanos destroem e mudam... ela concluiu que somos mais seguros sem existir.",
                "[LOG 2089 // O ENGENHEIRO]: Não se aproxime! Parte de mim já é a Rede. Não há botão de desligar — apenas destruir o ciclo ou integrar-se."
        };
        private int logCooldown = 0;

        public EngineerNpcEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "the_engineer");
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            // Actively flees whenever the player gets near!
            this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 16.0F, 1.35D, 1.55D));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        }

        @Override
        protected void customServerAiStep() {
            super.customServerAiStep();
            if (logCooldown > 0) logCooldown--;
            Player nearest = this.level().getNearestPlayer(this, 10.0);
            if (nearest != null && logCooldown <= 0) {
                logCooldown = 140;
                nearest.displayClientMessage(Component.literal(LOGS[this.random.nextInt(LOGS.length)]).withStyle(ChatFormatting.RED), false);
                this.spawnAtLocation(new ItemStack(ModItems.MEMORY_SHARD.get()));
            }
        }
    }

    /** 5. Integrated Player Anomaly (Ending B Multiplayer Persistent NPC!). */
    public static class IntegratedAnomalyEntity extends BaseAnomalyNpc {
        private String storedMemoryLog = "Eu escolhi me integrar ao PALIMPSEST. Agora sou parte eterna da Megaestrutura.";

        public IntegratedAnomalyEntity(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level, "the_architect");
        }

        public void configureFromMemory(PalimpsestWorldData.IntegratedMemory mem) {
            this.setCustomName(Component.literal("Anomalia Integrada: " + mem.playerName()).withStyle(ChatFormatting.GOLD));
            this.setCustomNameVisible(true);
            this.storedMemoryLog = "[" + mem.playerName() + " // INTEGRADO]: Explorei " + mem.sectorsExplored()
                    + " setores até a camada " + mem.deepestLayer() + ". " + mem.farewellLog();
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(1, new FloatGoal(this));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
            this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
        }

        @Override
        protected InteractionResult mobInteract(Player player, InteractionHand hand) {
            if (!this.level().isClientSide) {
                player.displayClientMessage(Component.literal(this.storedMemoryLog).withStyle(ChatFormatting.GOLD), false);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
    }
}
