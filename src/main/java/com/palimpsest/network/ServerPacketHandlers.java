package com.palimpsest.network;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestQuestData;
import com.palimpsest.item.ExpansionArmorsAndTools;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.GbeMk2Item;
import com.palimpsest.item.GravHarnessItem;
import com.palimpsest.item.GravSniperItem;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.ModItems;
import com.palimpsest.item.PalimpsestGeoWeaponItem;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.quest.PalimpsestQuests;
import com.palimpsest.quest.SynthesizerCatalog;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import com.palimpsest.worldgen.SectorEcologyRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;

public final class ServerPacketHandlers {

    private ServerPacketHandlers() {}

    public static void handleQuestAction(ServerPlayer player, QuestActionPayload p) {
        int action = p.action();
        if (action == 0) {
            int qid = Math.max(0, Math.min(PalimpsestQuests.ALL.length - 1, p.param()));
            PalimpsestQuestData cur = player.getData(ModAttachments.QUESTS);
            player.setData(ModAttachments.QUESTS, cur.withActiveQuest(qid));
            PalimpsestQuests.syncQuest(player);
            PalimpsestQuests.QuestDef def = PalimpsestQuests.byId(qid);
            player.displayClientMessage(Component.literal("[WAYPOINT CALIBRADO] " + def.code() + " — " + def.title() + " (Y=" + def.targetY() + "m)")
                    .withStyle(ChatFormatting.AQUA), true);
        } else if (action == 1) {
            PalimpsestQuests.QuestDef def = PalimpsestQuests.byId(p.param());
            if (def.isSpawnStarter()) {
                if (!canSafeZoneWarp(player)) {
                    player.displayClientMessage(Component.literal("[TELEPORTE RESTRITO] Entre em uma Zona Segura (Farol) ou porte o Translocalizador Setorial!").withStyle(ChatFormatting.RED), true);
                    return;
                }
                player.teleportTo(player.serverLevel(), 0.5, 64.2, 0.5, 180.0F, 0.0F);
                player.fallDistance = 0.0F;
                player.serverLevel().playSound(null, player.blockPosition(), ModSounds.TRANSLOCATOR_WARP.get(), SoundSource.PLAYERS, 1.0F, 1.1F);
            } else {
                if (!hasTranslocator(player)) {
                    player.displayClientMessage(Component.literal("[TRANSLOCALIZADOR NECESSÁRIO] Use o Farol de uma Zona Segura para viajar entre Zonas Seguras, ou obtenha o Translocalizador Setorial (Ato I→II / Bancada 3×3) para saltar direto a objetivos!").withStyle(ChatFormatting.RED), false);
                    return;
                }
                boolean skipOrigin = (def.sector() == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL);
                SectorTranslocatorItem.teleportPlayerToSectorAtY(player, def.sector(), def.targetY(), skipOrigin);
            }
            PalimpsestQuests.syncQuest(player);
        } else if (action == 2) {
            // Boss Arena / Deep Floor Warp — REQUIRES Sector Translocator (earned in Act I->II or crafted)!
            if (!hasTranslocator(player)) {
                player.displayClientMessage(Component.literal(
                        "[TRANSLOCALIZADOR NECESSÁRIO] Sem o Translocalizador Setorial você só pode viajar entre Zonas Seguras via Farol! Complete o Ato I ou fabrique o Translocalizador para saltar direto a Arenas e Andares Profundos.")
                        .withStyle(ChatFormatting.RED), false);
                return;
            }
            int sectorId = p.param() & 0xFF;
            int floorIdx = (p.param() >> 8) & 0xFF;
            PalimpsestNoise.SectorType sec = PalimpsestNoise.SectorType.byId(sectorId);
            int targetY = (floorIdx > 0 && floorIdx < SectorTranslocatorItem.FLOOR_PRESETS.length)
                    ? SectorTranslocatorItem.FLOOR_PRESETS[floorIdx]
                    : sec.defaultArrivalY;
            SectorTranslocatorItem.teleportPlayerToSectorAtY(player, sec, targetY, sec == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL);
            PalimpsestQuests.syncQuest(player);
        } else if (action == 3) {
            // Legacy cycle fallback
            ItemStack main = player.getMainHandItem();
            if (main.getItem() instanceof GravitationalBeamEmitterItem) GravitationalBeamEmitterItem.cycleMode(player, main);
            else if (main.getItem() instanceof GbeMk2Item) GbeMk2Item.cycleMode(player, main);
            else if (main.getItem() instanceof GravSniperItem) GravSniperItem.cycleMode(player, main);
            else if (main.getItem() instanceof GravHarnessItem) GravHarnessItem.cycleMode(player, main);
            else if (main.getItem() instanceof SectorTranslocatorItem) SectorTranslocatorItem.cycleFloorPreset(player, main);
        } else if (action == 4) {
            // Direct Mode Selection from WeaponModeRadialScreen + Live 3D mode_switch Animation!
            ItemStack main = player.getMainHandItem();
            int val = p.param();
            if (main.getItem() instanceof GravitationalBeamEmitterItem) {
                GravitationalBeamEmitterItem.setModeDirect(player, main, val);
            } else if (main.getItem() instanceof GbeMk2Item) {
                GbeMk2Item.setModeDirect(player, main, val);
            } else if (main.getItem() instanceof GravSniperItem) {
                GravSniperItem.setModeDirect(player, main, val);
            } else if (main.getItem() instanceof ExpansionWeapons.TacticalWeaponItem) {
                ExpansionWeapons.TacticalWeaponItem.setModeDirect(player, main, val);
            } else if (main.getItem() instanceof PalimpsestGeoWeaponItem gw) {
                int clamped = (val >= 2) ? 2 : 1;
                main.set(com.palimpsest.item.ModDataComponents.GBE_POWER_LEVEL.get(), clamped);
                gw.triggerModeSwitchAnim(player.serverLevel(), player, main);
                player.serverLevel().playSound(null, player.blockPosition(), ModSounds.GBE_CHARGE.get(), SoundSource.PLAYERS, 0.75F, clamped == 2 ? 1.45F : 1.0F);
                player.displayClientMessage(Component.literal("[" + main.getHoverName().getString().toUpperCase() + "] "
                        + (clamped == 2 ? "MODO SOBRECARGA ATIVO" : "MODO PADRÃO TÁTICO"))
                        .withStyle(clamped == 2 ? ChatFormatting.RED : ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            } else if (main.getItem() instanceof GravHarnessItem) {
                GravHarnessItem.setModeDirect(player, main, val);
            } else if (main.getItem() instanceof SectorTranslocatorItem) {
                main.set(com.palimpsest.item.ModDataComponents.TARGET_FLOOR.get(),
                        Math.max(0, Math.min(SectorTranslocatorItem.FLOOR_PRESETS.length - 1, val)));
                player.displayClientMessage(Component.literal("[TRANSLOCALIZADOR] Altitude selecionada: "
                        + SectorTranslocatorItem.FLOOR_LABELS[SectorTranslocatorItem.getFloorPresetIndex(main)])
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            }
        } else if (action == 5) {
            // Trigger 3D Weapon Draw/Equip Animation when player swaps hotbar slot!
            ItemStack main = player.getMainHandItem();
            ServerLevel sl = player.serverLevel();
            if (main.getItem() instanceof PalimpsestGeoWeaponItem gw) {
                gw.triggerDrawAnim(sl, player, main);
            } else if (main.getItem() instanceof GravitationalBeamEmitterItem gbe) {
                gbe.triggerAnim(player, GeoItem.getOrAssignId(main, sl), "gbe_controller", "draw");
            }
        } else if (action == 6) {
            // NPC Dialogue Contract / Quest Turn-In!
            handleNpcContract(player, p.param());
        } else if (action == 7) {
            // Direct Warp to Per-Sector Thematic Safe Zone Outpost (allowed from ANY Safe Zone Beacon OR with Translocator!)
            if (!canSafeZoneWarp(player)) {
                player.displayClientMessage(Component.literal(
                        "[TELEPORTE DE ZONA SEGURA] Vá até o Farol de uma Zona Segura (ou sua Base Portátil) para teleportar, ou obtenha o Translocalizador Setorial no Ato II!")
                        .withStyle(ChatFormatting.GOLD), false);
                return;
            }
            int sectorId = p.param() & 0xFF;
            int floorIdx = (p.param() >> 8) & 0xFF;
            PalimpsestNoise.SectorType sec = PalimpsestNoise.SectorType.byId(sectorId);
            // Without Translocator, Safe Zone Beacon locks to default Safe Zone altitude; with Translocator, custom floors are unlocked!
            int targetY = (hasTranslocator(player) && floorIdx > 0 && floorIdx < SectorTranslocatorItem.FLOOR_PRESETS.length)
                    ? SectorTranslocatorItem.FLOOR_PRESETS[floorIdx]
                    : sec.defaultArrivalY;
            SectorTranslocatorItem.teleportPlayerToSectorSafeZone(player, sec, targetY);
            PalimpsestQuests.syncQuest(player);
        } else if (action == 8) {
            // v1.1.0 Hologram NPC Advanced Lore Missions!
            handleHologramMission(player, p.param());
        } else if (action == 9) {
            // v1.1.0 Enclave Merchant NPC Exclusive Trades!
            handleMerchantTrade(player, p.param());
        } else if (action == 10) {
            // v1.1.1 Hologram Archivist Main Story Act Deliveries & Codex Decryption!
            com.palimpsest.narrative.BlameCampaignEngine.handleArchivistStoryAction(player, p.param());
        } else if (action == 11) {
            // v1.1.1 Enclave Survivor Side-Missions & Sector Coordinate Maps!
            com.palimpsest.narrative.BlameCampaignEngine.handleEnclaveSideMission(player, p.param());
        } else if (action == 12) {
            // v1.2.3 Open native 3x3 Industrial Crafting Menu with all PALIMPSEST recipes auto-unlocked in Recipe Book!
            com.palimpsest.block.IndustrialFabricatorBlock.openForPlayer(
                    player, player.serverLevel(), player.blockPosition(), true);
        } else if (action == 13) {
            // v1.3.0 Teleport to Player's Custom Safe Zone Base (allowed from any Safe Zone OR with Translocator!)
            if (!canSafeZoneWarp(player)) {
                player.displayClientMessage(Component.literal(
                        "[BASE SEGURA] Entre em uma Zona Segura (Farol) ou use o Translocalizador Setorial para retornar à sua Base!")
                        .withStyle(ChatFormatting.GOLD), true);
                return;
            }
            var zones = SafeZoneRegistry.getPlayerSafeZoneEntries();
            int idx = p.param();
            if (idx >= 0 && idx < zones.size()) {
                var z = zones.get(idx);
                SectorTranslocatorItem.teleportPlayerToCustomSafeZone(player, z.pos(), z.name());
            }
        }
    }

    public static boolean hasTranslocator(ServerPlayer player) {
        return player.getAbilities().instabuild || countItem(player, ModItems.SECTOR_TRANSLOCATOR.get()) > 0;
    }

    public static boolean canSafeZoneWarp(ServerPlayer player) {
        return hasTranslocator(player)
                || SafeZoneRegistry.isInsideAnySafeZone(player.serverLevel(), player.getX(), player.getY(), player.getZ());
    }

    private static void handleHologramMission(ServerPlayer player, int missionId) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, player.blockPosition());
        Item sectorMat = SectorEcologyRegistry.getSectorMaterial(sec);
        boolean creative = player.getAbilities().instabuild;

        switch (missionId) {
            case 0 -> {
                Item req = com.palimpsest.item.LoreArchiveItems.NETSPHERE_LOG_CHIP.get();
                if (!creative && countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[HOLOGRAMA] Precisa de 1x Chip de Log da Netsphere!").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);
                giveOrDrop(player, new ItemStack(sectorMat, 6));
                player.giveExperiencePoints(500);
                notifyContractDone(player, sl, "Missão M-H1 concluída! Recebeu 6x " + new ItemStack(sectorMat).getHoverName().getString() + " + 500 XP!");
            }
            case 1 -> {
                Item req = com.palimpsest.item.LoreArchiveItems.SAFEGUARD_BLACKBOX.get();
                if (!creative && countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[HOLOGRAMA] Precisa de 1x Caixa-Preta Salvaguarda!").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);
                giveOrDrop(player, new ItemStack(ExpansionWeapons.EMP_GRENADE.get(), 4));
                giveOrDrop(player, new ItemStack(ModItems.QUANTUM_CORE.get(), 3));
                player.giveExperiencePoints(700);
                notifyContractDone(player, sl, "Missão M-H2 concluída! Recebeu 4x Granada EMP + 3x Núcleo Quântico + 700 XP!");
            }
            case 2 -> {
                Item req = com.palimpsest.item.LoreArchiveItems.SILICON_CORE_SAMPLE.get();
                if (!creative && countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[HOLOGRAMA] Precisa de 1x Núcleo de Silício!").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);
                Item tool = switch (sl.random.nextInt(4)) {
                    case 0 -> ExpansionArmorsAndTools.STRUCTURAL_PLASMA_SAW.get();
                    case 1 -> ExpansionArmorsAndTools.MAG_CLIMBING_CLAWS.get();
                    case 2 -> ExpansionArmorsAndTools.DEPLOYABLE_BRIDGE_GUN.get();
                    default -> ExpansionArmorsAndTools.STRUCTURAL_SURVEY_SCANNER.get();
                };
                giveOrDrop(player, new ItemStack(tool, 1));
                giveOrDrop(player, new ItemStack(ModItems.ENERGY_CELL.get(), 6));
                player.giveExperiencePoints(800);
                notifyContractDone(player, sl, "Missão M-H3 concluída! Recebeu Ferramenta 3D + 6x Célula de Energia + 800 XP!");
            }
            case 3 -> {
                Item req1 = com.palimpsest.item.LoreArchiveItems.NET_TERMINAL_KEYCARD.get();
                Item req2 = com.palimpsest.item.LoreArchiveItems.TOHA_ARCHIVE_DRIVE.get();
                if (!creative && (countItem(player, req1) < 1 || countItem(player, req2) < 1)) {
                    player.displayClientMessage(Component.literal("[HOLOGRAMA] Precisa de 1x Cartão Gene Terminal + 1x Drive Toha!").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) {
                    consumeItem(player, req1, 1);
                    consumeItem(player, req2, 1);
                }
                giveOrDrop(player, new ItemStack(ExpansionWeapons.GRAV_SNIPER.get(), 1));
                player.giveExperiencePoints(1200);
                notifyContractDone(player, sl, "Missão M-H4 concluída! Recebeu Rifle Sniper Gravitacional + 1200 XP!");
            }
            default -> {}
        }
    }

    private static void handleMerchantTrade(ServerPlayer player, int tradeId) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, player.blockPosition());
        Item sectorMat = SectorEcologyRegistry.getSectorMaterial(sec);
        boolean creative = player.getAbilities().instabuild;

        Item costItem;
        int costQty;
        ItemStack reward;
        switch (tradeId) {
            case 0 -> { costItem = ModItems.STRUCTURAL_SCRAP.get(); costQty = 6; reward = new ItemStack(sectorMat, 3); }
            case 1 -> { costItem = ModItems.BRASS_ALLOY.get(); costQty = 4; reward = new ItemStack(ModItems.ENERGY_CELL.get(), 2); }
            case 2 -> { costItem = ModItems.STRUCTURAL_SCRAP.get(); costQty = 4; reward = new ItemStack(ModItems.RATION_BAR.get(), 4); }
            case 3 -> { costItem = ModItems.DATA_CONDUCTOR.get(); costQty = 3; reward = new ItemStack(ModItems.MED_INJECTOR.get(), 2); }
            case 4 -> { costItem = ModItems.QUANTUM_CORE.get(); costQty = 1; reward = new ItemStack(ExpansionWeapons.EMP_GRENADE.get(), 4); }
            case 5 -> { costItem = ModItems.STRUCTURAL_SCRAP.get(); costQty = 8; reward = new ItemStack(ModItems.QUANTUM_CORE.get(), 1); }
            case 6 -> {
                costItem = ModItems.QUANTUM_CORE.get();
                costQty = 2;
                Item tool = switch (sl.random.nextInt(4)) {
                    case 0 -> ExpansionArmorsAndTools.STRUCTURAL_PLASMA_SAW.get();
                    case 1 -> ExpansionArmorsAndTools.MAG_CLIMBING_CLAWS.get();
                    case 2 -> ExpansionArmorsAndTools.DEPLOYABLE_BRIDGE_GUN.get();
                    default -> ExpansionArmorsAndTools.STRUCTURAL_SURVEY_SCANNER.get();
                };
                reward = new ItemStack(tool, 1);
            }
            case 7 -> { costItem = ModItems.DATA_CONDUCTOR.get(); costQty = 3; reward = new ItemStack(com.palimpsest.item.LoreArchiveItems.NET_TERMINAL_KEYCARD.get(), 1); }
            default -> { return; }
        }

        if (!creative && countItem(player, costItem) < costQty) {
            player.displayClientMessage(Component.literal("[MERCADOR] Faltam " + costQty + "x " + new ItemStack(costItem).getHoverName().getString() + "!")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!creative) consumeItem(player, costItem, costQty);
        giveOrDrop(player, reward);
        sl.playSound(null, player.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 0.85F, 1.25F);
        player.displayClientMessage(Component.literal("[MERCADOR] Troca realizada: +" + reward.getCount() + "x " + reward.getHoverName().getString())
                .withStyle(ChatFormatting.GOLD), true);
    }

    private static void handleNpcContract(ServerPlayer player, int contractId) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(sl, player.blockPosition());
        Item sectorMat = SectorEcologyRegistry.getSectorMaterial(sec);
        boolean creative = player.getAbilities().instabuild;

        if (contractId == 0) {
            if (!creative && countItem(player, sectorMat) < 4) {
                player.displayClientMessage(Component.literal("[CONTRATO] Você precisa de 4x " + new ItemStack(sectorMat).getHoverName().getString() + "!")
                        .withStyle(ChatFormatting.RED), true);
                return;
            }
            if (!creative) consumeItem(player, sectorMat, 4);
            Item tool = switch (sl.random.nextInt(4)) {
                case 0 -> ExpansionArmorsAndTools.STRUCTURAL_PLASMA_SAW.get();
                case 1 -> ExpansionArmorsAndTools.MAG_CLIMBING_CLAWS.get();
                case 2 -> ExpansionArmorsAndTools.DEPLOYABLE_BRIDGE_GUN.get();
                default -> ExpansionArmorsAndTools.STRUCTURAL_SURVEY_SCANNER.get();
            };
            giveOrDrop(player, new ItemStack(tool, 1));
            giveOrDrop(player, new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
            player.giveExperiencePoints(250);
            notifyContractDone(player, sl, "Contrato de Exploração concluído! Recebeu Ferramenta 3D + 2 Núcleos Quânticos + 250 XP!");
        } else if (contractId == 1) {
            if (!creative && countItem(player, ModItems.STRUCTURAL_SCRAP.get()) < 8) {
                player.displayClientMessage(Component.literal("[CONTRATO] Você precisa de 8x Sucata Estrutural!").withStyle(ChatFormatting.RED), true);
                return;
            }
            if (!creative) consumeItem(player, ModItems.STRUCTURAL_SCRAP.get(), 8);
            giveOrDrop(player, new ItemStack(sectorMat, 4));
            giveOrDrop(player, new ItemStack(ModItems.MED_INJECTOR.get(), 2));
            player.giveExperiencePoints(200);
            notifyContractDone(player, sl, "Contrato de Suprimentos concluído! Recebeu 4x " + new ItemStack(sectorMat).getHoverName().getString() + " + 2 Medkits!");
        } else if (contractId == 2) {
            if (!creative && countItem(player, ModItems.MEMORY_SHARD.get()) < 1) {
                player.displayClientMessage(Component.literal("[CONTRATO] Você precisa de 1x Fragmento de Memória!").withStyle(ChatFormatting.RED), true);
                return;
            }
            if (!creative) consumeItem(player, ModItems.MEMORY_SHARD.get(), 1);
            giveOrDrop(player, new ItemStack(ExpansionWeapons.EMP_GRENADE.get(), 3));
            giveOrDrop(player, new ItemStack(ModItems.ENERGY_CELL.get(), 3));
            giveOrDrop(player, new ItemStack(sectorMat, 3));
            player.giveExperiencePoints(300);
            notifyContractDone(player, sl, "Contrato de Arquivo 2089 concluído! Recebeu 3x Granada EMP + 3x Célula + 3x Material Setorial!");
        }
    }

    private static void giveOrDrop(ServerPlayer p, ItemStack st) {
        if (!p.getInventory().add(st)) p.drop(st, false);
    }

    private static void notifyContractDone(ServerPlayer p, ServerLevel sl, String msg) {
        sl.playSound(null, p.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.3F);
        sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), 22, 0.5, 0.6, 0.5, 0.06);
        p.displayClientMessage(Component.literal("[CONTRATO CONCLUÍDO] " + msg).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
    }

    public static void handleSynthesize(ServerPlayer player, SynthesizeItemPayload p) {
        int idx = p.recipeIndex();
        if (idx < 0 || idx >= SynthesizerCatalog.ALL.length) return;
        SynthesizerCatalog.Blueprint bp = SynthesizerCatalog.ALL[idx];

        boolean creative = player.getAbilities().instabuild;
        int playerAct = player.getData(ModAttachments.NARRATIVE).currentAct();
        if (!creative && playerAct < bp.requiredAct()) {
            String actReq = com.palimpsest.narrative.BlameCampaignEngine.actDef(bp.requiredAct()).roman();
            player.displayClientMessage(Component.literal("[SINTETIZADOR] Projeto restrito — requer progressão de Campanha: " + actReq + "!")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!creative && (countItem(player, bp.ing1().get()) < bp.count1() || countItem(player, bp.ing2().get()) < bp.count2())) {
            player.displayClientMessage(Component.literal("[SINTETIZADOR] Materiais insuficientes para " + bp.name() + "!")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!creative) {
            consumeItem(player, bp.ing1().get(), bp.count1());
            consumeItem(player, bp.ing2().get(), bp.count2());
        }
        giveOrDrop(player, bp.outputStack());
        ServerLevel sl = player.serverLevel();
        sl.playSound(null, player.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 0.9F, 1.15F);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1, player.getZ(), 18, 0.35, 0.3, 0.35, 0.08);
        player.displayClientMessage(Component.literal("[SINTETIZADOR] Fabricado: " + bp.name() + "!").withStyle(ChatFormatting.GREEN), true);
    }

    public static int countItem(Player player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(item)) total += st.getCount();
        }
        return total;
    }

    private static void consumeItem(Player player, Item item, int amount) {
        int left = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(item)) {
                int take = Math.min(left, st.getCount());
                st.shrink(take);
                left -= take;
            }
        }
    }
}
