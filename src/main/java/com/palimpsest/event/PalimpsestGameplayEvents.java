package com.palimpsest.event;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestProgressData;
import com.palimpsest.data.PalimpsestWorldData;
import com.palimpsest.entity.ExpansionEntities;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.entity.PalimpsestBossBase;
import com.palimpsest.entity.SectorSurvivorNpc;
import com.palimpsest.entity.ThePalimpsestBoss;
import com.palimpsest.item.ExpansionArmorsAndTools;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.GravHarnessItem;
import com.palimpsest.item.ModItems;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.network.DebrisBurstPayload;
import com.palimpsest.network.IntroTriggerPayload;
import com.palimpsest.network.ProgressSyncPayload;
import com.palimpsest.network.RagdollDeathPayload;
import com.palimpsest.network.SectorBannerPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import com.palimpsest.worldgen.SectorAtmosphereManager;
import com.palimpsest.worldgen.SectorEcologyRegistry;
import com.palimpsest.worldgen.VerticalStratumEngine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * High-performance server-side orchestrator for PALIMPSEST:
 *  - ZERO per-tick Attachment write spam (only writes when state genuinely changes!)
 *  - Strict level.isLoaded(pos) check in findNearbyFloor() — never forces synchronous chunk loading!
 *  - Seamless Infinite Vertical Loop on the optimized 768m mega-void (Y=-238 <-> Y=+490)
 *  - Exosuit survival set bonuses (fall damage reduction, aqueduct oxygen, swift mobility)
 *  - Living Sector Fauna + Era-Specific Rede Patrols + 4 Lore Anomalies + Ending A/B
 */
public final class PalimpsestGameplayEvents {

    private static final Map<UUID, Integer> LAST_SECTOR = new HashMap<>();

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            // Eliminate vanilla spawn scatter so players ALWAYS spawn strictly inside the Primary Safe Zone!
            sl.getGameRules().getRule(GameRules.RULE_SPAWN_RADIUS).set(0, sl.getServer());
            sl.setDefaultSpawnPos(new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0), -90.0F);
            SafeZoneRegistry.setPlayerSafeZoneEntries(PalimpsestWorldData.get(sl).getPlayerSafeZones());
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            com.palimpsest.worldgen.MegastructurePowerCycle.resetOnWorldUnload();
            LivingEcosystemDirector.clearCache();
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            com.palimpsest.worldgen.MegastructurePowerCycle.tickServer(sl);
        }
    }

    @SubscribeEvent
    public static void onCreateSpawnPosition(LevelEvent.CreateSpawnPosition event) {
        if (event.getLevel() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            event.getSettings().setSpawn(new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0), -90.0F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PalimpsestProgressData data = player.getData(ModAttachments.PROGRESS);

        if (player.level() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
            BlockPos spawnCenter = new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0);
            boolean firstJoin = !data.introPlayed();
            boolean spawnedOutsideOriginDome = PalimpsestChunkGenerator.ACTIVE_EPOCH == 0L
                    && (player.getX() * player.getX() + player.getZ() * player.getZ() < 36.0 * 36.0)
                    && (player.getY() > PalimpsestChunkGenerator.SPAWN_Y + 10.0 || player.getY() < PalimpsestChunkGenerator.SPAWN_Y - 4.0);

            if (firstJoin) {
                data = data.withIntroPlayed();
                player.setData(ModAttachments.PROGRESS, data);
                PacketDistributor.sendToPlayer(player, new IntroTriggerPayload(0));
                if (!player.getInventory().contains(new ItemStack(ModItems.SIGNAL_LOCATOR.get()))) {
                    // v1.3.0 No starter Sector Translocator! Players use the Safe Zone Beacon early-game and unlock/craft the Translocator in Act II/III.
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SIGNAL_LOCATOR.get()));
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.STRUCTURAL_SCRAP.get(), 6));
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.RATION_BAR.get(), 4));
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.CONDENSED_CANTEEN.get(), 1));
                    player.getInventory().placeItemBackInInventory(new ItemStack(ExpansionWeapons.NET_GENE_SCANNER.get(), 1));
                    player.getInventory().placeItemBackInInventory(new ItemStack(ExpansionArmorsAndTools.STRUCTURAL_SURVEY_SCANNER.get(), 1));
                }
            }
            if (firstJoin || spawnedOutsideOriginDome) {
                // Guarantee the Spawn Safe Dome bands & BlockEntities (Blast Doors!) are 100% hydrated on frame 0!
                VerticalStratumEngine.ensureImmediateArrivalBands(sl, spawnCenter);
                player.teleportTo(sl, 0.5, PalimpsestChunkGenerator.SPAWN_Y + 0.25, 0.5, -90.0F, 0.0F);
                player.fallDistance = 0.0F;
                ensureSafeZoneSurvivor(sl, spawnCenter);
            }
            // Guarantee permanent Soulbound Traversal & Anti-Fall Harness is ALWAYS fixed in inventory!
            GravHarnessItem.ensureInInventory(player);
            PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, player.blockPosition());
            LAST_SECTOR.put(player.getUUID(), sec.id);
            com.palimpsest.worldgen.MegastructurePowerCycle.syncToPlayer(player, sl);
        }
        syncProgress(player);
        com.palimpsest.quest.PalimpsestQuests.syncQuest(player);
        VerticalStratumEngine.syncPlayerOnJoin(player);
        // v1.2.3 Auto-unlock all 148 PALIMPSEST crafting recipes in the Recipe Book (including 2x2 & 3x3 auto-fill!)
        com.palimpsest.block.IndustrialFabricatorBlock.unlockAllPalimpsestRecipes(player, false);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (sp.level() instanceof ServerLevel sl && PalimpsestBiomes.isInPalimpsest(sl)) {
                GravHarnessItem.ensureInInventory(sp);
                if (sp.getRespawnPosition() == null && PalimpsestChunkGenerator.ACTIVE_EPOCH == 0L) {
                    BlockPos spawnCenter = new BlockPos(0, PalimpsestChunkGenerator.SPAWN_Y, 0);
                    VerticalStratumEngine.ensureImmediateArrivalBands(sl, spawnCenter);
                    sp.teleportTo(sl, 0.5, PalimpsestChunkGenerator.SPAWN_Y + 0.25, 0.5, -90.0F, 0.0F);
                    sp.fallDistance = 0.0F;
                }
            }
            syncProgress(sp);
            com.palimpsest.quest.PalimpsestQuests.syncQuest(sp);
            com.palimpsest.narrative.BlameCampaignEngine.ensureCodexOnJoin(sp);
            VerticalStratumEngine.syncPlayerOnJoin(sp);
            com.palimpsest.block.IndustrialFabricatorBlock.unlockAllPalimpsestRecipes(sp, false);
        }
    }

    /** v1.1.1 Systemic Safeguard Alert Trigger: Destroying Megastructure blocks alerts the Safeguard! */
    @SubscribeEvent
    public static void onBlockBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp)) return;
        if (!(sp.level() instanceof ServerLevel sl) || !PalimpsestBiomes.isInPalimpsest(sl)) return;
        ResourceLocation bKey = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock());
        if (bKey == null || !"palimpsest".equals(bKey.getNamespace())) return;
        String path = bKey.getPath();
        // Ignore flora harvesting; punish structural demolition!
        if (path.contains("flower") || path.contains("moss") || path.contains("mushroom") || path.contains("grass")
                || path.contains("vine") || path.contains("fern") || path.contains("kelp") || path.contains("spore")) {
            return;
        }
        int alertGain = (path.contains("steel") || path.contains("terminal") || path.contains("server") || path.contains("door") || path.contains("holo")) ? 4 : 2;
        com.palimpsest.narrative.SafeguardAlertDirector.addAlert(sp, alertGain, "Destruição Estrutural");
    }

    /** Strict 100% Hostile Mob Spawn Block inside EVERY Safe Zone (Primary Spawn + all 18 Sector Outposts)! */
    @SubscribeEvent
    public static void onMobSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity() instanceof Monster
                && event.getLevel() instanceof ServerLevel sl
                && SafeZoneRegistry.isInsideHostileExclusionZone(sl, event.getX(), event.getY(), event.getZ())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    /** Scales hostile mob HP & Attack Damage progressively by Sector Difficulty Tier (Tier 1..6)! */
    @SubscribeEvent
    public static void onEntityJoinScaleDifficulty(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel sl)) return;
        if (!PalimpsestBiomes.isInPalimpsest(sl)) return;
        if (!(event.getEntity() instanceof Monster monster) || monster instanceof PalimpsestBossBase) return;
        if (monster.getPersistentData().getBoolean("palimpsest_tier_scaled")) return;

        PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, monster.blockPosition());
        int tier = Math.max(1, sec.dangerTier);
        monster.getPersistentData().putBoolean("palimpsest_tier_scaled", true);
        if (tier <= 1) return;

        double mult = 1.0 + (tier - 1) * 0.22; // Tier 2=1.22x .. Tier 6=2.10x!
        var hpAttr = monster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(hpAttr.getBaseValue() * mult);
            monster.setHealth((float) hpAttr.getValue());
        }
        var atkAttr = monster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.setBaseValue(atkAttr.getBaseValue() * (1.0 + (tier - 1) * 0.16));
        }
    }

    private static void ensureSafeZoneSurvivor(ServerLevel level, BlockPos center) {
        AABB box = new AABB(center).inflate(24.0);
        if (level.getEntitiesOfClass(SectorSurvivorNpc.class, box).isEmpty()) {
            SectorSurvivorNpc npc = ModEntities.SECTOR_SURVIVOR.get().create(level);
            if (npc != null) {
                npc.moveTo(center.getX() + 4.5, center.getY() + 0.1, center.getZ() + 4.5, 135.0F, 0.0F);
                level.addFreshEntity(npc);
            }
        }
        // v1.1.0: Every Safe Zone Enclave also houses a live interactive Merchant NPC!
        if (level.getEntitiesOfClass(com.palimpsest.entity.SectorMerchantNpc.class, box).isEmpty()) {
            var merchant = ModEntities.SECTOR_MERCHANT.get().create(level);
            if (merchant != null) {
                merchant.moveTo(center.getX() - 4.5, center.getY() + 0.1, center.getZ() + 4.5, -135.0F, 0.0F);
                level.addFreshEntity(merchant);
            }
        }
    }

    /** Prevents accidentally dropping the permanent Soulbound Grav-Harness! */
    @SubscribeEvent
    public static void onItemToss(net.neoforged.neoforge.event.entity.item.ItemTossEvent event) {
        if (event.getEntity().getItem().is(ModItems.GRAV_HARNESS.get())) {
            event.setCanceled(true);
            ItemStack kept = event.getEntity().getItem().copy();
            if (!event.getPlayer().getInventory().add(kept)) {
                event.getPlayer().getInventory().setItem(8, kept);
            }
            if (event.getPlayer() instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.literal("[CINTO GRAVITACIONAL] Dispositivo fixo no inventário — impossível dropar!")
                        .withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    public static boolean isInSpawnSafeZone(ServerLevel level, double x, double y, double z) {
        return SafeZoneRegistry.isInsideAnySafeZone(level, x, y, z);
    }

    @SubscribeEvent
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = sp.serverLevel();

        // 1. ZERO VOID DAMAGE in the infinite PALIMPSEST Megastructure!
        if (PalimpsestBiomes.isInPalimpsest(sl)
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) {
            event.setCanceled(true);
            return;
        }

        // 2. 100% FALL DAMAGE IMMUNITY whenever the permanent Grav-Harness is in inventory!
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)
                && GravHarnessItem.hasHarnessInInventory(sp)) {
            event.setCanceled(true);
            sp.fallDistance = 0.0F;
            return;
        }

        // 2.5. TOHA HEAVY ARMOR (4/4): 100% High-Voltage Lightning Bolt Immunity!
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT)
                && "toha_heavy".equals(ExpansionArmorsAndTools.getFullWornSetKey(sp))) {
            event.setCanceled(true);
            return;
        }

        // 3. HOLOGRAPHIC SAFE ZONES (PRIMARY SPAWN + ALL 18 SECTOR OUTPOSTS): Player is 100% protected!
        if (SafeZoneRegistry.isInsideAnySafeZone(sl, sp.getX(), sp.getY(), sp.getZ())) {
            event.setCanceled(true);
            return;
        }

        // 4. BLAME! Killy Cybernetic Regen Implant passive lethal-hit revival (60s cooldown)!
        if (event.getAmount() >= sp.getHealth()
                && !sp.getCooldowns().isOnCooldown(ExpansionWeapons.KILLY_REGEN_IMPLANT.get())
                && sp.getInventory().contains(new ItemStack(ExpansionWeapons.KILLY_REGEN_IMPLANT.get()))) {
            event.setCanceled(true);
            sp.setHealth(Math.max(12.0F, sp.getMaxHealth() * 0.6F));
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 2));
            sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 2));
            sp.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 2));
            sp.getCooldowns().addCooldown(ExpansionWeapons.KILLY_REGEN_IMPLANT.get(), 1200);
            sl.playSound(null, sp.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.4F, 1.3F);
            sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.1, sp.getZ(), 40, 0.7, 0.9, 0.7, 0.08);
            sp.displayClientMessage(Component.literal("[IMPLANTE CIBERNÉTICO DE KILLY] Dano fatal anulado e regenerado!")
                    .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (GravHarnessItem.hasHarnessInInventory(sp)) {
                event.setDistance(0.0F);
                event.setDamageMultiplier(0.0F);
                event.setCanceled(true);
                return;
            }
            boolean hasBoots = sp.getItemBySlot(EquipmentSlot.FEET).is(ModItems.EXOSUIT_BOOTS.get());
            boolean hasLegs = sp.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.EXOSUIT_LEGGINGS.get());
            if (hasBoots && hasLegs) {
                event.setDamageMultiplier(event.getDamageMultiplier() * 0.25F);
            } else if (hasBoots) {
                event.setDamageMultiplier(event.getDamageMultiplier() * 0.50F);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (PalimpsestBiomes.isInPalimpsest(sp.level())) {
                GravHarnessItem.ensureInInventory(sp);
            }
            syncProgress(sp);
            com.palimpsest.worldgen.VerticalStratumEngine.syncPlayerOnJoin(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level) || !PalimpsestBiomes.isInPalimpsest(level)) return;

        // 1. TRUE INFINITE VERTICAL BAND TRACKING (3,840m Super-Epochs -> ±billions of blocks, ZERO void damage!)
        long trueY = PalimpsestChunkGenerator.ACTIVE_EPOCH * PalimpsestChunkGenerator.EPOCH_SPAN + player.getBlockY();
        int realBand = (int) Math.floorDiv(trueY, (long) PalimpsestChunkGenerator.BAND_HEIGHT);
        PalimpsestProgressData curProg = player.getData(ModAttachments.PROGRESS);
        if (realBand != curProg.verticalLayerDepth()) {
            PalimpsestProgressData updatedDepth = curProg.withVerticalDepth(realBand);
            player.setData(ModAttachments.PROGRESS, updatedDepth);
            syncProgress(player);
            String stratumLabel = realBand <= -5
                    ? "CAMADA PROFUNDA PRÉ-HISTÓRICA"
                    : (realBand >= 4 ? "CAMADA ATIVA SUPERIOR" : "CAMADA HISTÓRICA INTERMEDIÁRIA");
            player.displayClientMessage(
                    Component.literal("[FAIXA " + (realBand > 0 ? "+" : "") + realBand
                            + " [" + (realBand - 1) + "|" + realBand + "|" + (realBand + 1) + "] // "
                            + stratumLabel + " — Y=" + trueY + "]")
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        }

        long gameTime = level.getGameTime();
        // Throttle periodic checks cleanly — ZERO per-tick attachment write allocations!
        if (gameTime % 20 != 0) return;

        // 2. Holographic Safe Zone Dome enforcement (Primary Spawn + ALL 18 Sector Outposts) + Auto-complete M-01!
        SafeZoneRegistry.SafeZoneInfo safeZone = SafeZoneRegistry.findContainingSafeZone(level, player.getX(), player.getY(), player.getZ(), 0);
        if (safeZone != null) {
            if (player.getHealth() < player.getMaxHealth()) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false, false));
            }
            // Strict 100% Hostile Exclusion: Repel & eject ANY Monster approaching or inside ANY Safe Zone!
            BlockPos sc = safeZone.center();
            int sr = safeZone.radius();
            for (Monster m : level.getEntitiesOfClass(Monster.class, new AABB(sc).inflate(sr + 5))) {
                double dx = m.getX() - sc.getX();
                double dz = m.getZ() - sc.getZ();
                double distSq = dx * dx + dz * dz;
                if (distSq <= (double) (sr + 3) * (sr + 3)) {
                    Vec3 out = new Vec3(dx, 0, dz);
                    if (out.lengthSqr() < 0.01) out = new Vec3(1, 0, 0);
                    Vec3 dir = out.normalize();
                    if (distSq < (double) (sr - 2) * (sr - 2)) {
                        // Force-eject if a mob ever clipped inside!
                        m.teleportTo(sc.getX() + dir.x * (sr + 6), sc.getY() + 1.0, sc.getZ() + dir.z * (sr + 6));
                    }
                    m.setDeltaMovement(dir.scale(1.8).add(0, 0.35, 0));
                    m.hurtMarked = true;
                    m.setTarget(null);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.getX(), m.getY() + 1.0, m.getZ(), 10, 0.4, 0.5, 0.4, 0.08);
                }
            }
            // Guarantee a live interactive Sector Survivor NPC inhabits every Safe Zone Outpost!
            if (gameTime % 100 == 0) {
                ensureSafeZoneSurvivor(level, sc);
            }
        } else if (!player.getData(ModAttachments.QUESTS).isCompleted(0)
                && (player.getX() * player.getX() + player.getZ() * player.getZ() > 25.0 * 25.0 || Math.abs(trueY - 64L) > 25L)) {
            // Auto-complete M-01 immediately upon leaving Spawn so Waypoint advances to Bosses!
            com.palimpsest.quest.PalimpsestQuests.completeQuest(player, 0);
        }

        // Ensure permanent Soulbound Grav-Harness is always bound to inventory
        if (gameTime % 100 == 0) {
            GravHarnessItem.ensureInInventory(player);
        }

        PalimpsestProgressData data = player.getData(ModAttachments.PROGRESS);
        boolean dirty = false;

        // Decrement teleport jam in 20-tick chunks only when active
        if (data.teleportJamTicks() > 0) {
            data = data.withCooldownAndJam(data.spawnCooldownTicks(), Math.max(0, data.teleportJamTicks() - 20));
            dirty = true;
        }

        // Exosuit Survival Passive Buffs (aqueduct breathing & mobility) + ALL 12 3D Armor Set 4/4 Bonuses!
        boolean helmet = player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.EXOSUIT_HELMET.get());
        boolean chest = player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.EXOSUIT_CHESTPLATE.get());
        boolean legs = player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.EXOSUIT_LEGGINGS.get());
        if (helmet && player.isUnderWater()) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 45, 0, true, false, false));
        }
        if (chest && legs) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false, false));
        }
        ExpansionArmorsAndTools.tickFullSetBonus(player, level);

        PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(level, player.blockPosition());
        Integer prevId = LAST_SECTOR.put(player.getUUID(), sector.id);
        if (prevId == null || prevId != sector.id) {
            data = data.withVisitedSector(sector.id);
            dirty = true;
            PacketDistributor.sendToPlayer(player, new SectorBannerPayload(sector.displayTitle, sector.subtitle, sector.id));
        }

        if (dirty) {
            player.setData(ModAttachments.PROGRESS, data);
            syncProgress(player);
        }

        // Labyrinth Inconsistent Gravity Anomalies (every 3 seconds)
        if (sector == PalimpsestNoise.SectorType.LABYRINTH_STAIRS && gameTime % 60 == 0) {
            if (((player.getBlockX() >> 4) + (player.getBlockZ() >> 4) & 1) == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 70, 2, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 70, 0, true, false, false));
            }
        }

        // Per-Sector Environmental & Climate Phenomena (REAL Lightning on Megadeck, Canyon Mist on Ivory Citadel, etc.!)
        SectorAtmosphereManager.tickSectorClimate(level, player, sector, gameTime);

        // v1.1.1 Systemic BLAME! Campaign Milestones & Safeguard Alert Director (every 40 ticks = 2s)
        if (gameTime % 40 == 0) {
            boolean inSafe = (safeZone != null);
            com.palimpsest.narrative.BlameCampaignEngine.checkLocationMilestones(player, sector, inSafe, trueY);
            com.palimpsest.narrative.SafeguardAlertDirector.tickAlert(player, level, inSafe, gameTime);
        }

        // v1.2.0 Living Megastructure Ecosystem Director (Faction Skirmishes, Active Builders, Distress Flares & Steam Geysers!)
        LivingEcosystemDirector.tickAroundPlayer(level, player, sector, gameTime);

        // v1.2.1 Balanced BLAME! Population Director (every 7 seconds, capped cleanly at 14 local mobs for 60+ FPS / 20 TPS!)
        if (gameTime % 140 == 0 && level.getDifficulty() != Difficulty.PEACEFUL) {
            populateSectorAroundPlayer(level, player, sector);
        }
    }

    private static void populateSectorAroundPlayer(ServerLevel level, ServerPlayer player, PalimpsestNoise.SectorType sector) {
        PalimpsestWorldData worldData = PalimpsestWorldData.get(level);
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(56.0));
        if (nearby.size() >= 14) return;

        RandomSource rand = level.getRandom();

        // 1. Atmospheric Biome-Exclusive Hostile Squads (1..2 active hostiles per wave — ZERO inside ANY Safe Zone!)
        if (!worldData.isCycleSilenced()) {
            int count = (rand.nextFloat() < 0.45F) ? 2 : 1;
            for (int i = 0; i < count; i++) {
                BlockPos pos = findNearbyFloor(level, player.blockPosition(), 18, 44, rand);
                if (pos == null) continue;
                if (SafeZoneRegistry.isInsideHostileExclusionZone(level, pos.getX(), pos.getY(), pos.getZ())) {
                    continue;
                }
                Mob mob = SectorEcologyRegistry.pickExclusiveHostile(sector, rand).create(level);
                if (mob != null) {
                    mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
                    level.addFreshEntity(mob);
                }
            }
        }

        // 2. Active Biome-Exclusive Passive Fauna (max 3 nearby!)
        long passiveNearby = nearby.stream().filter(m -> !(m instanceof Monster)).count();
        if (passiveNearby < 3 && rand.nextFloat() < 0.55F) {
            BlockPos fp = findNearbyFloor(level, player.blockPosition(), 16, 42, rand);
            if (fp != null) {
                EntityType<? extends Mob> faunaType = SectorEcologyRegistry.pickExclusivePassive(sector, rand);
                Mob fauna = faunaType.create(level);
                if (fauna != null) {
                    fauna.moveTo(fp.getX() + 0.5, fp.getY() + 0.5, fp.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(fauna);
                }
            }
        }

        // 3. Varied Colossal Robots Patrols (max 1 patrolling giant nearby outside Safe Zones!)
        long robotCount = nearby.stream()
                .filter(m -> m instanceof com.palimpsest.entity.ColossalRobotEntities.ColossalRobotEntity).count();
        if (!worldData.isCycleSilenced() && robotCount < 1 && rand.nextFloat() < 0.25F) {
            BlockPos rp = findNearbyFloor(level, player.blockPosition(), 28, 52, rand);
            if (rp != null && !SafeZoneRegistry.isInsideHostileExclusionZone(level, rp.getX(), rp.getY(), rp.getZ())) {
                var robot = com.palimpsest.entity.ColossalRobotEntities.pickRobotForSector(sector, rand).create(level);
                if (robot != null) {
                    robot.moveTo(rp.getX() + 0.5, rp.getY(), rp.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                    robot.finalizeSpawn(level, level.getCurrentDifficultyAt(rp), MobSpawnType.EVENT, null);
                    level.addFreshEntity(robot);
                }
            }
        }

        // 4. ONLY GLOBAL MOBS: Colossal Wandering Builders & Live Autonomous PathBuilder Robots (max 1 each nearby!)
        if (rand.nextFloat() < 0.28F && nearby.stream().filter(m -> m.getType() == ModEntities.PATH_BUILDER.get()).count() < 1) {
            BlockPos bp = findNearbyFloor(level, player.blockPosition(), 18, 42, rand);
            if (bp != null && !SafeZoneRegistry.isInsideHostileExclusionZone(level, bp.getX(), bp.getY(), bp.getZ())) {
                var pathBuilder = ModEntities.PATH_BUILDER.get().create(level);
                if (pathBuilder != null) {
                    pathBuilder.moveTo(bp.getX() + 0.5, bp.getY(), bp.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(pathBuilder);
                }
            }
        }
        if (rand.nextFloat() < 0.22F && nearby.stream().filter(m -> m.getType() == ModEntities.BUILDER.get()).count() < 1) {
            BlockPos bp = findNearbyFloor(level, player.blockPosition(), 24, 46, rand);
            if (bp != null && !SafeZoneRegistry.isInsideHostileExclusionZone(level, bp.getX(), bp.getY(), bp.getZ())) {
                var builder = ModEntities.BUILDER.get().create(level);
                if (builder != null) {
                    builder.moveTo(bp.getX() + 0.5, bp.getY(), bp.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                    level.addFreshEntity(builder);
                }
            }
        }

        // 5. Rare Lore Anomaly NPCs & Multiplayer Persistent Ending B Integrated Players
        if (rand.nextFloat() < 0.25F) {
            BlockPos np = findNearbyFloor(level, player.blockPosition(), 14, 34, rand);
            if (np != null) {
                List<PalimpsestWorldData.IntegratedMemory> integrated = worldData.getIntegratedPlayers();
                if (!integrated.isEmpty() && rand.nextFloat() < 0.35F) {
                    var ghostNpc = ModEntities.INTEGRATED_ANOMALY.get().create(level);
                    if (ghostNpc != null) {
                        ghostNpc.configureFromMemory(integrated.get(rand.nextInt(integrated.size())));
                        ghostNpc.moveTo(np.getX() + 0.5, np.getY(), np.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                        level.addFreshEntity(ghostNpc);
                    }
                } else {
                    EntityType<? extends Mob> npcType = switch (sector) {
                        case GOTHIC_VICTORIAN -> ModEntities.THE_ARCHITECT.get();
                        case CLASSICAL_RUINS, IVORY_CITADEL -> ModEntities.THE_MONK.get();
                        case AQUATIC_AQUEDUCTS, ABYSSAL_VOID -> ModEntities.THE_ENGINEER.get();
                        default -> rand.nextBoolean() ? ModEntities.SECTOR_SURVIVOR.get() : ModEntities.THE_CHILD.get();
                    };
                    if (nearby.stream().noneMatch(m -> m.getType() == npcType)) {
                        Mob npc = npcType.create(level);
                        if (npc != null) {
                            npc.moveTo(np.getX() + 0.5, np.getY(), np.getZ() + 0.5, rand.nextFloat() * 360.0F, 0.0F);
                            level.addFreshEntity(npc);
                        }
                    }
                }
            }
        }
    }

    /**
     * Strictly checks level.isLoaded(pos) BEFORE any getBlockState() call so it NEVER triggers
     * synchronous chunk loading / freeze spikes on the server thread!
     * Uses MutableBlockPos for zero GC allocation inside multi-story urban interior scanning!
     */
    private static BlockPos findNearbyFloor(ServerLevel level, BlockPos origin, int minR, int maxR, RandomSource rand) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 18; attempt++) {
            double ang = rand.nextDouble() * Math.PI * 2.0;
            double dist = minR + rand.nextDouble() * (maxR - minR);
            int sx = origin.getX() + (int) Math.round(Math.cos(ang) * dist);
            int sz = origin.getZ() + (int) Math.round(Math.sin(ang) * dist);
            cursor.set(sx, origin.getY(), sz);
            if (!level.isLoaded(cursor)) continue; // Zero sync chunk loads!

            for (int dy = 0; dy <= 18; dy += 2) {
                for (int sign : new int[]{1, -1}) {
                    int y = origin.getY() + dy * sign;
                    if (y < PalimpsestChunkGenerator.MIN_Y + 4 || y > PalimpsestChunkGenerator.MAX_Y - 4) continue;
                    cursor.set(sx, y - 1, sz);
                    if (level.getBlockState(cursor).isAir()) continue;
                    cursor.set(sx, y, sz);
                    if (!level.getBlockState(cursor).isAir()) continue;
                    cursor.set(sx, y + 1, sz);
                    if (!level.getBlockState(cursor).isAir()) continue;
                    return new BlockPos(sx, y, sz);
                }
            }
        }
        return null;
    }

    public static void syncProgress(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, ProgressSyncPayload.fromData(player.getData(ModAttachments.PROGRESS)));
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("palimpsest")
                        .then(Commands.literal("tp")
                                .then(Commands.argument("sector", StringArgumentType.word())
                                        .suggests((ctx, b) -> {
                                            for (PalimpsestNoise.SectorType s : PalimpsestNoise.SectorType.values()) b.suggest(s.key);
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            PalimpsestNoise.SectorType target = PalimpsestNoise.SectorType.byKey(StringArgumentType.getString(ctx, "sector"));
                                            if (target == null) {
                                                ctx.getSource().sendFailure(Component.literal("Setor desconhecido."));
                                                return 0;
                                            }
                                            SectorTranslocatorItem.teleportPlayerToSector(sp, target);
                                            return 1;
                                        })))
                        .then(Commands.literal("boss")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests((ctx, b) -> {
                                            for (String s : List.of("lictor", "mnemosyne", "inspector", "mother_machine", "diver", "leviathan",
                                                    "archon", "exarch", "counterweight", "cartographer", "first_error", "palimpsest")) b.suggest(s);
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            ServerLevel sl = sp.serverLevel();
                                            String name = StringArgumentType.getString(ctx, "name").toLowerCase();
                                            EntityType<? extends Mob> bossType = switch (name) {
                                                case "lictor" -> ModEntities.THE_LICTOR.get();
                                                case "mnemosyne" -> ModEntities.MNEMOSYNE.get();
                                                case "inspector" -> ModEntities.THE_INSPECTOR.get();
                                                case "mother_machine" -> ModEntities.MOTHER_MACHINE.get();
                                                case "diver" -> ModEntities.THE_DIVER.get();
                                                case "leviathan" -> ModEntities.DUCT_LEVIATHAN.get();
                                                case "archon" -> ModEntities.NETWORK_ARCHON.get();
                                                case "exarch" -> ModEntities.SAFEGUARD_EXARCH.get();
                                                case "counterweight" -> ModEntities.THE_COUNTERWEIGHT.get();
                                                case "cartographer" -> ModEntities.IMPOSSIBLE_CARTOGRAPHER.get();
                                                case "first_error" -> ModEntities.THE_FIRST_ERROR.get();
                                                case "palimpsest" -> ModEntities.THE_PALIMPSEST.get();
                                                default -> null;
                                            };
                                            if (bossType == null) {
                                                ctx.getSource().sendFailure(Component.literal("Chefe desconhecido."));
                                                return 0;
                                            }
                                            Mob boss = bossType.create(sl);
                                            if (boss != null) {
                                                Vec3 ahead = sp.position().add(sp.getLookAngle().scale(10.0));
                                                boss.moveTo(ahead.x, sp.getY() + 1.0, ahead.z, sp.getYRot() + 180.0F, 0.0F);
                                                sl.addFreshEntity(boss);
                                                sl.playSound(null, boss.blockPosition(), ModSounds.BOSS_PHASE.get(), SoundSource.HOSTILE, 2.0F, 0.85F);
                                                ctx.getSource().sendSuccess(() -> Component.literal("[PALIMPSEST] Chefe manifestado: " + name).withStyle(ChatFormatting.GOLD), false);
                                            }
                                            return 1;
                                        })))
                        .then(Commands.literal("intro")
                                .executes(ctx -> {
                                    PacketDistributor.sendToPlayer(ctx.getSource().getPlayerOrException(), new IntroTriggerPayload(0));
                                    return 1;
                                }))
                        .then(Commands.literal("ending")
                                .then(Commands.argument("choice", StringArgumentType.word())
                                        .suggests((ctx, b) -> { b.suggest("destroy"); b.suggest("integrate"); return b.buildFuture(); })
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            ServerLevel sl = sp.serverLevel();
                                            String choice = StringArgumentType.getString(ctx, "choice").toLowerCase();
                                            PalimpsestProgressData cur = sp.getData(ModAttachments.PROGRESS);
                                            PalimpsestWorldData wd = PalimpsestWorldData.get(sl);

                                            for (ThePalimpsestBoss b : sl.getEntitiesOfClass(ThePalimpsestBoss.class, sp.getBoundingBox().inflate(96))) b.discard();

                                            if ("destroy".equals(choice)) {
                                                PalimpsestProgressData updated = cur.withEnding(1);
                                                sp.setData(ModAttachments.PROGRESS, updated);
                                                wd.setCycleSilenced(true);
                                                syncProgress(sp);
                                                PacketDistributor.sendToPlayer(sp, new IntroTriggerPayload(1));
                                                sl.playSound(null, sp.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 2.0F, 0.65F);
                                                return 1;
                                            } else if ("integrate".equals(choice)) {
                                                PalimpsestProgressData updated = cur.withEnding(2);
                                                sp.setData(ModAttachments.PROGRESS, updated);
                                                int sectorsCount = Math.max(1, Integer.bitCount(updated.visitedSectorsMask()));
                                                wd.addIntegratedPlayer(sp.getGameProfile().getName(), sectorsCount, updated.verticalLayerDepth(),
                                                        "A Megaestrutura não estava quebrada... ela apenas lembrava de nós.");
                                                var echo = ModEntities.INTEGRATED_ANOMALY.get().create(sl);
                                                if (echo != null) {
                                                    echo.configureFromMemory(new PalimpsestWorldData.IntegratedMemory(
                                                            sp.getGameProfile().getName(), sectorsCount, updated.verticalLayerDepth(),
                                                            "A Megaestrutura não estava quebrada... ela apenas lembrava de nós."));
                                                    echo.moveTo(sp.getX() + 3, sp.getY(), sp.getZ() + 3);
                                                    sl.addFreshEntity(echo);
                                                }
                                                syncProgress(sp);
                                                PacketDistributor.sendToPlayer(sp, new IntroTriggerPayload(2));
                                                sl.playSound(null, sp.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 2.0F, 1.35F);
                                                sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 60, 1.2, 1.5, 1.2, 0.08);
                                                return 1;
                                            }
                                            return 0;
                                        })))
                        .then(Commands.literal("unlock_abyssal")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    PalimpsestProgressData d = sp.getData(ModAttachments.PROGRESS)
                                            .withBossDefeated("classical").withBossDefeated("victorian").withBossDefeated("aquatic");
                                    sp.setData(ModAttachments.PROGRESS, d);
                                    syncProgress(sp);
                                    ctx.getSource().sendSuccess(() -> Component.literal("[PALIMPSEST] Setor Abissal desbloqueado!").withStyle(ChatFormatting.GOLD), false);
                                    return 1;
                                }))
                        .then(Commands.literal("act")
                                .requires(src -> src.hasPermission(2))
                                .then(Commands.argument("num", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 5))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "num");
                                            var cur = sp.getData(ModAttachments.NARRATIVE);
                                            var next = new com.palimpsest.data.PalimpsestNarrativeData(
                                                    n, cur.storyStepsMask(), cur.unlockedLogsMask(), cur.safeguardAlert(),
                                                    cur.signaturesDelivered(), cur.siliconDecrypted(), n >= 5);
                                            sp.setData(ModAttachments.NARRATIVE, next);
                                            com.palimpsest.narrative.BlameCampaignEngine.syncNarrative(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("[CAMPANHA] Ato definido para: "
                                                    + com.palimpsest.narrative.BlameCampaignEngine.actDef(n).roman()).withStyle(ChatFormatting.GOLD), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("alert")
                                .requires(src -> src.hasPermission(2))
                                .then(Commands.argument("level", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int lv = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "level");
                                            var cur = sp.getData(ModAttachments.NARRATIVE);
                                            sp.setData(ModAttachments.NARRATIVE, cur.withSafeguardAlert(lv));
                                            com.palimpsest.narrative.BlameCampaignEngine.syncNarrative(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("[SALVAGUARDA] Alerta ajustado para " + lv + "%").withStyle(ChatFormatting.RED), false);
                                            return 1;
                                        })))
        );
    }

    /**
     * Ragdoll Dismemberment Intercept: when any PALIMPSEST mob/boss dies, broadcast its exact last-hit
     * impulse vector to clients so individual rigid-body limbs scatter & bounce across the Megastructure!
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (key == null || !"palimpsest".equals(key.getNamespace())) return;

        Vec3 impulse = event.getEntity().getDeltaMovement();
        if (event.getSource().getEntity() != null) {
            Vec3 away = event.getEntity().position().subtract(event.getSource().getEntity().position());
            if (away.lengthSqr() > 0.01) {
                impulse = impulse.add(away.normalize().scale(0.65)).add(0, 0.25, 0);
            }
        }
        float scale = Math.max(0.75F, event.getEntity().getBbHeight() / 2.0F);
        RagdollDeathPayload payload = new RagdollDeathPayload(
                key.getPath(),
                event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                scale, impulse.x, impulse.y, impulse.z
        );
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(event.getEntity()) < 110.0 * 110.0) {
                PacketDistributor.sendToPlayer(sp, payload);
            }
        }

        // Complete Varied Multi-Floor Story Campaign Missions when Sector Bosses fall!
        PalimpsestNoise.SectorType deathSec = PalimpsestNoise.classifySector(
                event.getEntity().getBlockX(), event.getEntity().getBlockY(), event.getEntity().getBlockZ());

        // Drop Exclusive Sector Armor Progression Material from defeated hostiles & bosses!
        if (event.getEntity() instanceof PalimpsestBossBase) {
            int qty = 2 + sl.getRandom().nextInt(3);
            ItemStack matDrop = new ItemStack(SectorEcologyRegistry.getSectorMaterial(deathSec), qty);
            sl.addFreshEntity(new ItemEntity(sl, event.getEntity().getX(), event.getEntity().getY() + 0.5, event.getEntity().getZ(), matDrop));
        } else if (event.getEntity() instanceof Monster && sl.getRandom().nextFloat() < 0.35F) {
            ItemStack matDrop = new ItemStack(SectorEcologyRegistry.getSectorMaterial(deathSec), 1);
            sl.addFreshEntity(new ItemEntity(sl, event.getEntity().getX(), event.getEntity().getY() + 0.5, event.getEntity().getZ(), matDrop));
        }

        int bossQuestId = switch (key.getPath()) {
            case "network_archon", "safeguard_exarch" -> switch (deathSec) {
                case HOLOGRAPHIC_SECTOR -> 6;
                case CORRUPTED_INFECTION -> 7;
                case MEGADECK_EXPANSE -> 8;
                default -> 1;
            };
            case "mnemosyne", "the_lictor" -> (deathSec == PalimpsestNoise.SectorType.TECTONIC_FISSURE) ? 11 : 2;
            case "mother_machine", "the_inspector" -> (deathSec == PalimpsestNoise.SectorType.TECTONIC_FISSURE) ? 11 : 3;
            case "duct_leviathan", "the_diver" -> (deathSec == PalimpsestNoise.SectorType.CONDUIT_JUNGLE) ? 10 : 4;
            case "the_counterweight" -> (deathSec == PalimpsestNoise.SectorType.MONOLITH_FIELD) ? 9 : 5;
            case "impossible_cartographer" -> (deathSec == PalimpsestNoise.SectorType.HOLOGRAPHIC_SECTOR) ? 6 : 12;
            case "the_first_error" -> (deathSec == PalimpsestNoise.SectorType.CORRUPTED_INFECTION) ? 7 : 13;
            case "the_palimpsest" -> 13;
            default -> -1;
        };
        if (bossQuestId >= 0) {
            for (ServerPlayer sp : sl.players()) {
                if (sp.distanceToSqr(event.getEntity()) < 130.0 * 130.0) {
                    com.palimpsest.quest.PalimpsestQuests.completeQuest(sp, bossQuestId);
                    com.palimpsest.narrative.BlameCampaignEngine.onBossDefeated(sp, key.getPath(), deathSec);
                }
            }
        }

        // v1.1.1 Systemic Safeguard & Silicon Life Narrative Drops + Safeguard Alert Escalation!
        String ePath = key.getPath();
        if (ePath.contains("safeguard") || ePath.equals("grav_turret")) {
            if (event.getSource().getEntity() instanceof ServerPlayer killer) {
                com.palimpsest.narrative.SafeguardAlertDirector.addAlert(killer, 5, "Abate de Unidade Salvaguarda");
            }
            if (sl.getRandom().nextFloat() < 0.24F) {
                Item drop = sl.getRandom().nextBoolean()
                        ? com.palimpsest.item.LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get()
                        : com.palimpsest.item.LoreArchiveItems.SAFEGUARD_REPORT_DISK.get();
                sl.addFreshEntity(new ItemEntity(sl, event.getEntity().getX(), event.getEntity().getY() + 0.5, event.getEntity().getZ(), new ItemStack(drop, 1)));
            }
        } else if (ePath.contains("silicon")) {
            if (sl.getRandom().nextFloat() < 0.26F) {
                sl.addFreshEntity(new ItemEntity(sl, event.getEntity().getX(), event.getEntity().getY() + 0.5, event.getEntity().getZ(),
                        new ItemStack(com.palimpsest.item.LoreArchiveItems.SILICON_CORE_SAMPLE.get(), 1)));
            }
        }
    }

    /**
     * 3D Block Mesh Fragmentation Intercept: blasts concrete/steel/marble into tumbling textured 3D chunks!
     */
    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        List<BlockPos> blocks = event.getAffectedBlocks();
        if (blocks.isEmpty()) return;

        int max = Math.min(40, blocks.size());
        int[] coords = new int[max * 3];
        int[] states = new int[max];
        int actual = 0;
        int stride = Math.max(1, blocks.size() / max);
        for (int i = 0; i < blocks.size() && actual < max; i += stride) {
            BlockPos bp = blocks.get(i);
            BlockState st = sl.getBlockState(bp);
            if (st.isAir()) continue;
            coords[actual * 3] = bp.getX();
            coords[actual * 3 + 1] = bp.getY();
            coords[actual * 3 + 2] = bp.getZ();
            states[actual] = Block.getId(st);
            actual++;
        }
        if (actual == 0) return;

        int[] trimCoords = new int[actual * 3];
        int[] trimStates = new int[actual];
        System.arraycopy(coords, 0, trimCoords, 0, actual * 3);
        System.arraycopy(states, 0, trimStates, 0, actual);
        Vec3 center = event.getExplosion().center();
        DebrisBurstPayload payload = new DebrisBurstPayload(trimCoords, trimStates, center.x, center.y, center.z, 0.75F);
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(center) < 128.0 * 128.0) {
                PacketDistributor.sendToPlayer(sp, payload);
            }
        }
    }
}
