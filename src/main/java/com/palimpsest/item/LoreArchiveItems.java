package com.palimpsest.item;

import com.palimpsest.narrative.BlameCampaignEngine;
import com.palimpsest.narrative.SafeguardAlertDirector;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * v1.1.1 Deep BLAME! Narrative Campaign Relics, Permanent Codex Device & Collectible Memory Logs!
 * 14 total 3D narrative items:
 *  - 6 Core Archives (v1.1.0)
 *  - 8 Campaign & Codex Relics (v1.1.1):
 *      netsphere_codex_device, damaged_terminal_decoder, netsphere_signature_fragment,
 *      provisional_auth_core, researcher_id_tag, safeguard_report_disk,
 *      traveler_audio_log, net_terminal_gene_seal
 * Right-clicking ANY lore collectible permanently records its Memory Logs into the player's Codex
 * (BlameCampaignEngine) and opens the interactive Codex GUI!
 */
public final class LoreArchiveItems {

    public static final Map<String, DeferredItem<Item>> ALL = new LinkedHashMap<>();

    // --- 6 CORE LORE ARCHIVE ARTIFACTS ---
    public static final DeferredItem<Item> NETSPHERE_LOG_CHIP = registerLore(
            "netsphere_log_chip", 0, 0, "Registro fragmentado da Administração sobre a perda do Gene Terminal de Rede.");
    public static final DeferredItem<Item> SAFEGUARD_BLACKBOX = registerLore(
            "safeguard_blackbox", 2, 5, "Caixa-preta tática da Salvaguarda — revela protocolos de extermínio e fraquezas do Exarca.");
    public static final DeferredItem<Item> SILICON_CORE_SAMPLE = registerLore(
            "silicon_core_sample", 4, 7, "Núcleo cristalino dos Seres de Silício — reage a emissões gravitacionais.");
    public static final DeferredItem<Item> BUILDER_DIRECTIVE_TAPE = registerLore(
            "builder_directive_tape", 6, 1, "Fita magnética milenar dos Construtores — diretiva corrompida: EXPANDIR SEM FIM.");
    public static final DeferredItem<Item> NET_TERMINAL_KEYCARD = registerLore(
            "net_terminal_keycard", 8, 13, "Cartão de acesso pré-colapso com assinatura parcial do Gene Terminal de Rede.");
    public static final DeferredItem<Item> TOHA_ARCHIVE_DRIVE = registerLore(
            "toha_archive_drive", 10, 11, "Unidade selada das Indústrias Pesadas Toha — projeto Caverna 8.");

    // --- 8 v1.1.1 CAMPAIGN & PERMANENT CODEX ITEMS ---
    public static final DeferredItem<Item> NETSPHERE_CODEX_DEVICE = registerCodexDevice("netsphere_codex_device");
    public static final DeferredItem<Item> DAMAGED_TERMINAL_DECODER = registerLore(
            "damaged_terminal_decoder", 1, 1, "[ATO I] Decodificador danificado. Leve a um Altar Holográfico para mapear a Camada Estrutural.");
    public static final DeferredItem<Item> NETSPHERE_SIGNATURE_FRAGMENT = registerLore(
            "netsphere_signature_fragment", 3, 2, "[ATO II] Fragmento de Assinatura da Netsphere (entregue 3x no Altar Holográfico).");
    public static final DeferredItem<Item> PROVISIONAL_AUTH_CORE = registerLore(
            "provisional_auth_core", 5, 5, "[ATO II -> III] Núcleo de Autorização Provisório extraído de um Exterminador Classe-A.");
    public static final DeferredItem<Item> RESEARCHER_ID_TAG = registerLore(
            "researcher_id_tag", 7, 6, "[CÓDICE] Placa de identificação de pesquisador da Agência Governamental (Administração).");
    public static final DeferredItem<Item> SAFEGUARD_REPORT_DISK = registerLore(
            "safeguard_report_disk", 9, 5, "[CÓDICE] Relatório tático da Salvaguarda — decifra fraquezas de Chefes no Códice.");
    public static final DeferredItem<Item> TRAVELER_AUDIO_LOG = registerLore(
            "traveler_audio_log", 11, 9, "[CÓDICE] Diário de áudio recuperado junto aos restos de um viajante anterior.");
    public static final DeferredItem<Item> NET_TERMINAL_GENE_SEAL = registerGeneSeal("net_terminal_gene_seal");

    public record Dossier(String code, String title, String origin, String body) {}

    public static final Dossier[] DOSSIERS = {
            new Dossier("ARC-001", "A ORIGEM DA NETSPHERE", "Administração Central // Camada +00",
                    "Antes do Grande Contágio, humanos portadores do Gene Terminal de Rede controlavam a Cidade através da Netsphere. Quando a mutação viral corrompeu os genomas, a rede selou suas portas — mas a Cidade jamais interrompeu sua expansão autônoma."),
            new Dossier("ARC-002", "O GENE TERMINAL DE REDE", "Registro de Busca // K-01",
                    "Um único portador íntegro do Gene Terminal de Rede poderia restabelecer a comunicação com a Administração e conter os Construtores. A busca atravessa milhares de camadas verticais de aço e silêncio."),
            new Dossier("ARC-003", "PROTOCOLO SALVAGUARDA", "Caixa-Preta // Exterminadores",
                    "A Salvaguarda opera como um sistema imunológico cego: qualquer humano sem assinatura genética autorizada é classificado como Residente Ilegal e caçado por unidades materializadas via conversão quântica."),
            new Dossier("ARC-004", "SALVAGUARDA NÍVEL 9", "Alerta Crítico // Autoridade Máxima",
                    "Quando o nível de ameaça atinge convergência máxima, unidades de Nível 9 convertem massa estrutural inteira em feixes de aniquilação. Crateras circulares vitrificadas marcam os locais onde elas despertaram."),
            new Dossier("ARC-005", "SERES DE SILÍCIO", "Amostra Orgânico-Sintética",
                    "Facção clandestina que roubou interfaces da Salvaguarda durante o colapso. Prosperam na desordem da Cidade descontrolada e caçam emissários para impedir a restauração da Netsphere."),
            new Dossier("ARC-006", "EMISSOR DE FEIXE GRAVITACIONAL", "Especificação // GBE",
                    "Arma proibida capaz de perfurar dezenas de paredes da Mega-Estrutura em linha reta. Seu disparo gera assinatura energética intensa que eleva imediatamente o Nível de Alerta da Salvaguarda."),
            new Dossier("ARC-007", "CONSTRUTORES SEM DIRETIVA", "Fita de Diretiva // Expansão Autônoma",
                    "Máquinas autônomas privadas de comandos replicam blocos, corredores e passarelas há milênios, engolindo civilizações inteiras sob novas camadas de concreto e metal."),
            new Dossier("ARC-008", "ENCLAVES E PESCADORES ELÉTRICOS", "Cartografia // Zona Segura",
                    "Sobreviventes isolados mantêm domos holográficos de interferência que mascaram assinaturas biológicas dos sensores da Salvaguarda — refúgios temporários em meio ao abismo mecânico."),
            new Dossier("ARC-009", "O PROJETO PALIMPSESTO", "Cartão de Acesso // Arquivo 2089",
                    "Cada setor é uma escrita sobreposta sobre civilizações apagadas. Ecos digitais da antiga Administração sobrevivem apenas dentro dos Altares Holográficos."),
            new Dossier("ARC-010", "SETORES HOLOGRÁFICOS E INFECÇÃO", "Anomalia Física // Quarentena",
                    "Projetores corrompidos mesclam pisos sólidos a ilusões vazias, enquanto a biomassa dos Seres de Silício infecta e funde múltiplos biomas estruturais."),
            new Dossier("ARC-011", "INDÚSTRIAS PESADAS TOHA", "Drive Selado // Caverna 8",
                    "Enclave industrial autônomo cujas Fornalhas Gravitacionais e blindagens ainda resistem às descargas elétricas das planícies de alta energia."),
            new Dossier("ARC-012", "O ABISMO E AS SUPER-ÉPOCAS", "Horizonte Negro // Profundidade ∞",
                    "A espessura da Cidade já superou escalas planetárias. Acima ou abaixo de cada camada existem apenas novas Super-Épocas de concreto, silêncio e metal.")
    };

    private LoreArchiveItems() {}

    public static void init() {}

    private static DeferredItem<Item> registerLore(String id, int dossierIdx, int codexLogId, String summary) {
        DeferredItem<Item> item = ModItems.ITEMS.register(id,
                () -> new LoreArtifactItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), dossierIdx, codexLogId, summary));
        ALL.put(id, item);
        return item;
    }

    private static DeferredItem<Item> registerCodexDevice(String id) {
        DeferredItem<Item> item = ModItems.ITEMS.register(id,
                () -> new NetsphereCodexItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        ALL.put(id, item);
        return item;
    }

    private static DeferredItem<Item> registerGeneSeal(String id) {
        DeferredItem<Item> item = ModItems.ITEMS.register(id,
                () -> new NetTerminalGeneSealItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
        ALL.put(id, item);
        return item;
    }

    public static ItemStack pickLoreDrop(RandomSource rand, PalimpsestNoise.SectorType sector) {
        return switch (sector) {
            case BRUTALIST_INDUSTRIAL, SERVICE_SHAFTS -> switch (rand.nextInt(4)) {
                case 0 -> new ItemStack(DAMAGED_TERMINAL_DECODER.get());
                case 1 -> new ItemStack(NETSPHERE_SIGNATURE_FRAGMENT.get());
                case 2 -> new ItemStack(TRAVELER_AUDIO_LOG.get());
                default -> new ItemStack(BUILDER_DIRECTIVE_TAPE.get());
            };
            case MEGADECK_EXPANSE, CYBER_MEGACITY -> switch (rand.nextInt(4)) {
                case 0 -> new ItemStack(NETSPHERE_SIGNATURE_FRAGMENT.get());
                case 1 -> new ItemStack(SAFEGUARD_REPORT_DISK.get());
                case 2 -> new ItemStack(TOHA_ARCHIVE_DRIVE.get());
                default -> new ItemStack(SAFEGUARD_BLACKBOX.get());
            };
            case CORRUPTED_INFECTION, CONDUIT_JUNGLE, LABYRINTH_STAIRS -> switch (rand.nextInt(4)) {
                case 0 -> new ItemStack(RESEARCHER_ID_TAG.get());
                case 1 -> new ItemStack(SILICON_CORE_SAMPLE.get());
                case 2 -> new ItemStack(SAFEGUARD_REPORT_DISK.get());
                default -> new ItemStack(NET_TERMINAL_KEYCARD.get());
            };
            default -> {
                Item[] pool = {
                        DAMAGED_TERMINAL_DECODER.get(), NETSPHERE_SIGNATURE_FRAGMENT.get(),
                        RESEARCHER_ID_TAG.get(), SAFEGUARD_REPORT_DISK.get(), TRAVELER_AUDIO_LOG.get(),
                        NETSPHERE_LOG_CHIP.get(), SAFEGUARD_BLACKBOX.get(), SILICON_CORE_SAMPLE.get(),
                        BUILDER_DIRECTIVE_TAPE.get(), NET_TERMINAL_KEYCARD.get(), TOHA_ARCHIVE_DRIVE.get()
                };
                yield new ItemStack(pool[rand.nextInt(pool.length)]);
            }
        };
    }

    /** Collectible 3D BLAME! Lore & Campaign Artifact: right-click permanently logs into Codex & opens Codex! */
    public static final class LoreArtifactItem extends Item {
        private final int dossierIndex;
        private final int codexLogId;
        private final String summary;

        public LoreArtifactItem(Properties props, int dossierIndex, int codexLogId, String summary) {
            super(props);
            this.dossierIndex = dossierIndex;
            this.codexLogId = codexLogId;
            this.summary = summary;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                BlameCampaignEngine.onLoreItemActivated(sp, this);
                BlameCampaignEngine.unlockCodexLog(sp, codexLogId, true);
            } else if (level.isClientSide && FMLEnvironment.dist.isClient()) {
                com.palimpsest.client.ui.PalimpsestMenuKeys.openBlameCodexClient(1, codexLogId);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("[REGISTRO BLAME! // " + DOSSIERS[dossierIndex].code() + "]").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal(summary).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Clique Direito: Salvar no Códice [L] e ler registro").withStyle(ChatFormatting.GOLD));
        }
    }

    /** Dedicated Pocket Codex Device: opens BlameCodexScreen (Acts I-IV, 16 Permanent Logs, Safeguard Telemetry). */
    public static final class NetsphereCodexItem extends Item {
        public NetsphereCodexItem(Properties props) {
            super(props);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                BlameCampaignEngine.syncNarrative(sp);
            } else if (level.isClientSide && FMLEnvironment.dist.isClient()) {
                com.palimpsest.client.ui.PalimpsestMenuKeys.openBlameCodexClient(0, 0);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("[DISPOSITIVO DA ADMINISTRAÇÃO // CÓDICE]").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Acompanha a Campanha (Atos I–IV), Logs de Memória e Nível de Alerta.").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Clique Direito ou tecla [L] para acessar.").withStyle(ChatFormatting.AQUA));
        }
    }

    /** Endgame Act IV Relic (Portador Reconhecido): emits a Netsphere authorization pulse clearing Safeguard Alert! */
    public static final class NetTerminalGeneSealItem extends Item {
        public NetTerminalGeneSealItem(Properties props) {
            super(props);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && player instanceof ServerPlayer sp && level instanceof ServerLevel sl) {
                SafeguardAlertDirector.clearAlert(sp);
                BlameCampaignEngine.unlockCodexLog(sp, 15, false);
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 1));
                // Recharge any GBE / Grav Sniper in inventory!
                for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
                    ItemStack inv = sp.getInventory().getItem(i);
                    if (inv.getItem() instanceof GravitationalBeamEmitterItem
                            || inv.getItem() instanceof GbeMk2Item
                            || inv.getItem() instanceof GravSniperItem) {
                        GravitationalBeamEmitterItem.setEnergy(inv, GravitationalBeamEmitterItem.MAX_ENERGY);
                    }
                }
                sp.getCooldowns().addCooldown(this, 400);
                sl.playSound(null, sp.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.3F, 1.25F);
                sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.2, sp.getZ(), 42, 0.9, 1.0, 0.9, 0.08);
                sp.displayClientMessage(Component.literal("[SELO GENE TERMINAL] Autorização validada: Alerta da Salvaguarda zerado e emissores recarregados!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("[RELÍQUIA ENDGAME // PORTADOR RECONHECIDO]").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Clique Direito: Emite pulso de autorização que zera o Alerta da Salvaguarda e recarrega GBEs.").withStyle(ChatFormatting.AQUA));
        }
    }
}
