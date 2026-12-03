package com.palimpsest.item;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.client.ClientKeyframeHandler;
import com.palimpsest.client.renderer.GbeItemRenderer;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.network.DebrisBurstPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class GravitationalBeamEmitterItem extends Item implements GeoItem {

    public static final int MAX_ENERGY = 100;
    public static final int MIN_CHARGE_TICKS = 10;

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.gbe.idle");
    private static final RawAnimation DRAW_ANIM = RawAnimation.begin().thenPlay("animation.gbe.draw");
    private static final RawAnimation CHARGE_ANIM = RawAnimation.begin().thenPlayAndHold("animation.gbe.charge");
    private static final RawAnimation FIRE_ANIM = RawAnimation.begin().thenPlay("animation.gbe.fire");
    private static final RawAnimation RELOAD_ANIM = RawAnimation.begin().thenPlay("animation.gbe.reload");
    private static final RawAnimation MODE_ANIM = RawAnimation.begin().thenPlay("animation.gbe.mode_switch");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GravitationalBeamEmitterItem(Properties properties) {
        super(properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public static int getPowerLevel(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.GBE_POWER_LEVEL.get(), 1), 1, 4);
    }

    public static void setPowerLevel(ItemStack stack, int level) {
        stack.set(ModDataComponents.GBE_POWER_LEVEL.get(), Mth.clamp(level, 1, 4));
    }

    public static int getEnergy(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.GBE_ENERGY.get(), MAX_ENERGY), 0, MAX_ENERGY);
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.set(ModDataComponents.GBE_ENERGY.get(), Mth.clamp(energy, 0, MAX_ENERGY));
    }

    public static int getEnergyCost(int level) {
        return switch (level) {
            case 1 -> 10;
            case 2 -> 22;
            case 3 -> 38;
            default -> 60;
        };
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<GravitationalBeamEmitterItem> ctrl = new AnimationController<>(this, "gbe_controller", 2, state -> {
            state.setAndContinue(IDLE_ANIM);
            return PlayState.CONTINUE;
        })
                .triggerableAnim("idle", IDLE_ANIM)
                .triggerableAnim("draw", DRAW_ANIM)
                .triggerableAnim("charge", CHARGE_ANIM)
                .triggerableAnim("fire", FIRE_ANIM)
                .triggerableAnim("reload", RELOAD_ANIM)
                .triggerableAnim("mode_switch", MODE_ANIM);
        ctrl.setSoundKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.playWeaponSound(event.getKeyframeData().getSound());
        });
        ctrl.setParticleKeyframeHandler(event -> {
            if (FMLEnvironment.dist.isClient()) ClientKeyframeHandler.spawnWeaponParticle(event.getKeyframeData().getEffect());
        });
        controllers.add(ctrl);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GbeItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) this.renderer = new GbeItemRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && level.getGameTime() % 20 == 0) {
            int e = getEnergy(stack);
            if (e < MAX_ENERGY) setEnergy(stack, Math.min(MAX_ENERGY, e + 3));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    public static void cycleMode(ServerPlayer player, ItemStack stack) {
        int next = (getPowerLevel(stack) % 4) + 1;
        setModeDirect(player, stack, next);
    }

    public static void setModeDirect(ServerPlayer player, ItemStack stack, int level) {
        int clamped = Mth.clamp(level, 1, 4);
        setPowerLevel(stack, clamped);
        if (stack.getItem() instanceof GravitationalBeamEmitterItem gbe) {
            gbe.triggerAnim(player, GeoItem.getOrAssignId(stack, player.serverLevel()), "gbe_controller", "mode_switch");
        }
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.85F, 0.8F + clamped * 0.25F);
        player.displayClientMessage(Component.literal("[GBE] Saída Gravitacional: Nível " + clamped + "/4 | Energia: " + getEnergy(stack) + "%")
                .withStyle(clamped == 4 ? ChatFormatting.RED : ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        int cost = getEnergyCost(getPowerLevel(stack));
        if (!player.getAbilities().instabuild && getEnergy(stack) < cost) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("[GBE] Energia insuficiente (" + getEnergy(stack) + "/" + cost + "%).").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "gbe_controller", "charge");
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.GBE_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 0.9F + getPowerLevel(stack) * 0.1F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide && (this.getUseDuration(stack, entity) - remainingUseDuration) > 2) {
            Vec3 muzzle = entity.getEyePosition().add(entity.getLookAngle().scale(1.1)).add(0, -0.1, 0);
            for (int i = 0; i <= getPowerLevel(stack); i++) {
                double ox = (level.random.nextDouble() - 0.5) * 0.9;
                double oy = (level.random.nextDouble() - 0.5) * 0.9;
                double oz = (level.random.nextDouble() - 0.5) * 0.9;
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, muzzle.x + ox, muzzle.y + oy, muzzle.z + oz, -ox * 0.35, -oy * 0.35, -oz * 0.35);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeCharged) {
        if (!(entity instanceof Player player)) return;
        if (this.getUseDuration(stack, entity) - timeCharged < MIN_CHARGE_TICKS) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "gbe_controller", "idle");
            }
            return;
        }

        int power = getPowerLevel(stack);
        int cost = getEnergyCost(power);
        if (!player.getAbilities().instabuild && getEnergy(stack) < cost) return;

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) setEnergy(stack, getEnergy(stack) - cost);
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), "gbe_controller", "fire");
            fireGravitationalBeam(serverLevel, player, power);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.GBE_COOLDOWN_VENT.get(), SoundSource.PLAYERS, 0.85F, 1.05F - power * 0.06F);
            player.getCooldowns().addCooldown(this, 18 + power * 10);
        }
    }

    public static void fireGravitationalBeam(ServerLevel level, LivingEntity shooter, int powerLevel) {
        if (shooter instanceof ServerPlayer sp) {
            com.palimpsest.narrative.SafeguardAlertDirector.addAlert(sp, 5 + powerLevel * 3, "Emissão Gravitacional GBE Nível " + powerLevel);
            com.palimpsest.event.PalimpsestDynamicLights.triggerMuzzleFlash(sp, 8 + powerLevel * 2);
        }
        Vec3 start = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.85));
        Vec3 dir = shooter.getLookAngle().normalize();

        // Up to 256-block cylindrical direct-chunk excavation!
        double maxRange = switch (powerLevel) {
            case 1 -> 84.0;
            case 2 -> 140.0;
            case 3 -> 196.0;
            default -> 256.0;
        };
        double radius = 0.65 + powerLevel * 0.72;
        double outerRimR = radius + 0.85;
        float damage = switch (powerLevel) {
            case 1 -> 32.0F;
            case 2 -> 64.0F;
            case 3 -> 118.0F;
            default -> 260.0F;
        };
        double recoil = 1.0 + powerLevel * 0.65;

        shooter.setDeltaMovement(shooter.getDeltaMovement().add(dir.scale(-recoil).add(0, 0.22 + powerLevel * 0.08, 0)));
        shooter.hurtMarked = true;
        shooter.fallDistance = 0.0F;

        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                ModSounds.GBE_FIRE.get(), SoundSource.PLAYERS, 2.5F + powerLevel * 0.4F, 1.05F - powerLevel * 0.08F);

        int megaHits = 0;
        int maxMegaPen = (powerLevel >= 4) ? 10 : 0;
        int intR = Mth.ceil(outerRimR);
        double boreR2 = radius * radius;
        double rimR2 = outerRimR * outerRimR;

        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockState moltenState = ModBlocks.MOLTEN_SLAG_EDGE.get().defaultBlockState();

        Set<Integer> hitIds = new HashSet<>();
        int[] debrisCoords = new int[42 * 3];
        int[] debrisStates = new int[42];
        int debrisCount = 0;
        int carvedCounter = 0;

        Vec3 end = start.add(dir.scale(maxRange));
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (double dist = 1.2; dist <= maxRange; dist += 0.95) {
            Vec3 p = start.add(dir.scale(dist));
            int cx0 = Mth.floor(p.x);
            int cy0 = Mth.floor(p.y);
            int cz0 = Mth.floor(p.z);
            if (cy0 < level.getMinBuildHeight() + 2 || cy0 > level.getMaxBuildHeight() - 2) {
                end = p;
                break;
            }
            if (!level.isLoaded(mpos.set(cx0, cy0, cz0))) {
                end = p;
                break;
            }

            BlockState cs = level.getBlockState(mpos);
            if (cs.is(ModBlocks.MEGASTRUCTURE_BLOCK.get()) || cs.is(Blocks.BEDROCK)) {
                if (cs.is(Blocks.BEDROCK) || megaHits >= maxMegaPen) {
                    end = p;
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.x, p.y, p.z, 2, 0.4, 0.4, 0.4, 0.0);
                    break;
                }
                megaHits++;
            }

            // Direct LevelChunkSection cylindrical excavation + molten glowing outer rim!
            for (int dx = -intR; dx <= intR; dx++) {
                for (int dy = -intR; dy <= intR; dy++) {
                    for (int dz = -intR; dz <= intR; dz++) {
                        double d2 = dx * dx + dy * dy + dz * dz;
                        if (d2 > rimR2) continue;

                        int bx = cx0 + dx;
                        int by = cy0 + dy;
                        int bz = cz0 + dz;
                        if (by <= level.getMinBuildHeight() || by >= level.getMaxBuildHeight()) continue;

                        LevelChunk chunk = level.getChunkSource().getChunkNow(bx >> 4, bz >> 4);
                        if (chunk == null) continue;
                        int secIdx = chunk.getSectionIndex(by);
                        if (secIdx < 0 || secIdx >= chunk.getSectionsCount()) continue;

                        LevelChunkSection section = chunk.getSection(secIdx);
                        if (section.hasOnlyAir()) continue;

                        BlockState ts = section.getBlockState(bx & 15, by & 15, bz & 15);
                        if (ts.isAir() || ts.is(Blocks.BEDROCK)) continue;
                        if (ts.is(ModBlocks.MEGASTRUCTURE_BLOCK.get()) && (powerLevel < 4 || d2 > 2.25)) continue;

                        if (d2 <= boreR2) {
                            // Carve tunnel interior directly via LevelChunkSection (no cascade lag!)
                            section.setBlockState(bx & 15, by & 15, bz & 15, airState, false);
                            chunk.setUnsaved(true);
                            mpos.set(bx, by, bz);
                            level.getChunkSource().blockChanged(mpos);
                            if (debrisCount < 42 && (carvedCounter++ % (4 + powerLevel * 2)) == 0 && !ts.is(ModBlocks.MOLTEN_SLAG_EDGE.get())) {
                                debrisCoords[debrisCount * 3] = bx;
                                debrisCoords[debrisCount * 3 + 1] = by;
                                debrisCoords[debrisCount * 3 + 2] = bz;
                                debrisStates[debrisCount] = Block.getId(ts);
                                debrisCount++;
                            }
                        } else if (!ts.is(ModBlocks.MOLTEN_SLAG_EDGE.get()) && !ts.is(ModBlocks.MEGASTRUCTURE_BLOCK.get())
                                && ((bx + by + bz) & 3) == 0) {
                            // Melt rim blocks into glowing Molten Slag emitting residual light!
                            section.setBlockState(bx & 15, by & 15, bz & 15, moltenState, false);
                            chunk.setUnsaved(true);
                            mpos.set(bx, by, bz);
                            level.getChunkSource().blockChanged(mpos);
                            level.getLightEngine().checkBlock(mpos);
                        }
                    }
                }
            }

            AABB box = new AABB(p, p).inflate(radius + 0.8);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (victim == shooter || !hitIds.add(victim.getId())) continue;
                victim.hurt(level.damageSources().indirectMagic(shooter, shooter), damage);
                victim.setDeltaMovement(victim.getDeltaMovement().add(dir.scale(1.8 + powerLevel * 0.45)));
                victim.hurtMarked = true;
            }
        }

        if (debrisCount > 0) {
            int[] trimCoords = new int[debrisCount * 3];
            int[] trimStates = new int[debrisCount];
            System.arraycopy(debrisCoords, 0, trimCoords, 0, debrisCount * 3);
            System.arraycopy(debrisStates, 0, trimStates, 0, debrisCount);
            DebrisBurstPayload debris = new DebrisBurstPayload(trimCoords, trimStates, start.x, start.y, start.z, 0.85F + powerLevel * 0.25F);
            for (ServerPlayer sp : level.players()) {
                if (sp.distanceToSqr(start) < 220.0 * 220.0) PacketDistributor.sendToPlayer(sp, debris);
            }
        }

        BeamVisualPayload payload = new BeamVisualPayload(start.x, start.y, start.z, end.x, end.y, end.z, powerLevel, 0);
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(start) < 280.0 * 280.0) PacketDistributor.sendToPlayer(sp, payload);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(getEnergy(stack) * 13.0F / MAX_ENERGY); }

    @Override
    public int getBarColor(ItemStack stack) { return getPowerLevel(stack) == 4 ? 0x8B2020 : 0xC8A96E; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Emissor Gravitacional | Nível " + getPowerLevel(stack) + "/4 | Energia: " + getEnergy(stack) + "%").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Segure Clique Direito p/ disparar | Tecla [ALT] troca o nível/modo").withStyle(ChatFormatting.GRAY));
    }
}
