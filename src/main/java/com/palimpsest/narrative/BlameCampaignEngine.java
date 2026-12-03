package com.palimpsest.narrative;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestNarrativeData;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.LoreArchiveItems;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.NarrativeSyncPayload;
import com.palimpsest.network.SectorBannerPayload;
import com.palimpsest.network.ServerPacketHandlers;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SectorEcologyRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.1 Authoritative BLAME! Systemic Narrative Campaign & Permanent Memory Codex Engine.
 *
 * Manages the 4-Act Story Arc (Ato I -> Ato IV -> Portador Reconhecido), 16 permanent Codex
 * Memory Logs (including Boss Tactical Weaknesses), Act-gated progression milestones,
 * Hologram Archivist deliveries, and Client-Server synchronization.
 */
public final class BlameCampaignEngine {

    public record ActDef(
            int actNumber,
            String roman,
            String title,
            String subtitle,
            String objectiveSummary,
            String recommendedSectors,
            PalimpsestNoise.SectorType primarySector,
            int primaryY
    ) {}

    public record CodexEntry(
            int id,
            String code,
            String category,
            String title,
            String sourceTag,
            String body
    ) {}

    public static final ActDef[] ACTS = {
            new ActDef(
                    1, "ATO I", "O DESPERTAR NOS NÍVEIS INFERIORES", "Sobrevivência, Isolamento e Escala",
                    "Localize a Zona Segura inicial, recupere um Decodificador de Terminal Danificado em caixas, terminais ou restos de viajantes e ative o Altar Holográfico para mapear a Camada Estrutural.",
                    "Setor Brutalista (Y=+64m) / Poços de Serviço",
                    PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, 64
            ),
            new ActDef(
                    2, "ATO II", "A CICATRIZ DA SALVAGUARDA", "Ameaça Sistêmica e Autorização",
                    "Recupere e entregue 3 Fragmentos de Assinatura da Netsphere no Altar Holográfico e derrote uma Unidade Exterminadora Classe-A (Exarca Salvaguarda ou Arconte da Rede) para extrair o Núcleo de Autorização Provisório.",
                    "Setor Brutalista / Planície Megadeck (+192m) / Metrópole Cyber",
                    PalimpsestNoise.SectorType.MEGADECK_EXPANSE, 192
            ),
            new ActDef(
                    3, "ATO III", "O DOMÍNIO DO SILÍCIO", "Infiltração Biomecânica & Translocação Quântica",
                    "Portando o Translocalizador Setorial (essencial para romper o bloqueio de camada!), infiltre setores corrompidos, decifre 3 registros da Agência/Silício nos Altares Holográficos e abata um Lorde de Silício em sua arena colossal.",
                    "Zona Infectada (-704m) / Emaranhado de Tubulações (-320m) / Labirinto",
                    PalimpsestNoise.SectorType.CORRUPTED_INFECTION, -704
            ),
            new ActDef(
                    4, "ATO IV", "A ASCENSÃO À CÚPULA DA NETSPHERE", "Convergência Nível 9 — O Clímax",
                    "Alcance as camadas extremas instáveis (Y >= +700m ou Y <= -700m / Abismo / Horizonte Negro) e enfrente o Guardião Supremo Nível 9 (O PALIMPSEST ou Exarca de Autoridade Máxima) na Arena Final para estabilizar a Netsphere.",
                    "Abismo Profundo (-960m) / Horizonte Negro / Escadas Labirínticas (+832m)",
                    PalimpsestNoise.SectorType.ABYSSAL_VOID, -960
            ),
            new ActDef(
                    5, "FIM DE CICLO", "PORTADOR RECONHECIDO", "Assinatura do Gene Terminal Estabilizada",
                    "Conexão com a Netsphere estabilizada. Alerta da Salvaguarda mitigado, receitas supremas de endgame desbloqueadas no Sintetizador e Selo do Gene Terminal ativo em toda a Mega-Estrutura.",
                    "Todos os 18 Setores & Super-Épocas Infinitas",
                    PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, 64
            )
    };

    /**
     * 16 Permanent Memory Codex Entries — melancholic, minimalist, technical BLAME! tone.
     * Includes lore pillars, researcher logs, traveler audio journals, and concrete boss weaknesses!
     */
    public static final CodexEntry[] CODEX = {
            new CodexEntry(0, "LOG-01", "ADMINISTRAÇÃO", "COLAPSO DA ASSINATURA GENÉTICA",
                    "Memória Inicial // Camada +00",
                    "Registro automatizado: há ciclos incontáveis, uma mutação viral corrompeu a sequência do Gene Terminal de Rede na população humana. Sem um emissor autorizado para validar instruções, a Netsphere selou o protocolo de acesso. A Cidade continuou funcionando — mas ninguém mais pode dizer a ela quando parar."),
            new CodexEntry(1, "LOG-02", "CONSTRUTORES", "EXPANSÃO AUTÔNOMA SEM DIRETIVA",
                    "Altar Holográfico // Mapeamento Ato I",
                    "Os Construtores não possuem hostilidade nem memória histórica. Privados de ordens da Administração, replicam galerias, vigas, escadarias e setores inteiros em todas as direções. Cidades antigas são soterradas sob concreto fresco enquanto novas camadas se fecham acima do horizonte, apagando qualquer noção de céu."),
            new CodexEntry(2, "LOG-03", "SALVAGUARDA", "CLASSIFICAÇÃO: RESIDENTE ILEGAL",
                    "Relatório Tático // Protocolo de Defesa",
                    "A Salvaguarda interpreta qualquer forma biológica sem Gene Terminal de Rede como anomalia invasora. Quanto maior a assinatura energética — destruição estrutural, disparos de feixe gravitacional ou invasão de terminais — mais rapidamente os conversores quânticos materializam unidades exterminadoras no setor."),
            new CodexEntry(3, "LOG-04", "ENCLAVES", "OS PESCADORES DE CABOS",
                    "Transmissão Local // Zona Segura",
                    "Sobreviventes humanos recuaram para bolsões isolados cercados por domos holográficos de interferência. Alguns grupos, como os Pescadores Elétricos dos dutos, dependem de sucata recuperada e geradores antigos para ocultar sua assinatura térmica dos sensores da Salvaguarda. Nenhuma vila dura para sempre."),
            new CodexEntry(4, "LOG-05", "ARMAMENTO", "EMISSOR DE FEIXE GRAVITACIONAL (GBE)",
                    "Arquivo Proibido // Especificação K-01",
                    "Arma de calibre impossível anterior ao colapso. Concentra massa gravitacional em um feixe coerente capaz de perfurar quilômetros de blindagem da Mega-Estrutura. A cada disparo em potência elevada, o recuo deforma ligas sólidas e dispara alertas imediatos na rede da Salvaguarda."),
            new CodexEntry(5, "LOG-06", "FRAQUEZA TÁTICA", "EXTERMINADOR CLASSE-A & EXARCA",
                    "Caixa-Preta // Análise de Combate",
                    "DADO TÁTICO: Unidades de Extermínio Classe-A e o Exarca Salvaguarda acumulam carga térmica antes da descarga de feixe. Quando a placa torácica se abre durante a sobrecarga, o núcleo interno sofre dano crítico amplificado (2.5x). Granadas EMP interrompem sua telemetria e atrasam novas materializações."),
            new CodexEntry(6, "LOG-07", "PESQUISADOR", "IDENTIFICAÇÃO: DRA. C. // DIVISÃO 04",
                    "Placa de Pesquisador // Agência Governamental",
                    "\"Tentamos sintetizar um Gene Terminal artificial antes que o setor selasse. Os terminais aceitaram o sinal por 14 segundos — depois a Salvaguarda converteu todo o laboratório em aço vitrificado. Se alguém encontrar esta placa: procure uma linhagem humana isolada que jamais tenha sido exposta ao contágio.\""),
            new CodexEntry(7, "LOG-08", "SILÍCIO", "ANOMALIA DE SILÍCIO",
                    "Amostra Orgânico-Sintética // Ato III",
                    "Os Seres de Silício surgiram de uma facção clandestina que roubou interfaces da Salvaguarda. Seus corpos fundem polímero mecânico e tecido sintético. Eles não desejam consertar a Cidade: se a Netsphere voltar ao controle humano, toda a espécie de Silício será purgada. Caçar portadores de GBE é sobrevivência."),
            new CodexEntry(8, "LOG-09", "FRAQUEZA TÁTICA", "LORDES DE SILÍCIO & LEVIATHAN",
                    "Relatório de Quarentena // Combate",
                    "DADO TÁTICO: Lordes de Silício (O Primeiro Erro, Leviathan do Duto e o Cartógrafo Impossível) alternam fase espacial e regeneração de biomassa. Use o Desintegrador de Silício ou armas de plasma em rajadas contínuas para quebrar a armadura quitinosa; evite combates prolongados em pisos holográficos instáveis."),
            new CodexEntry(9, "LOG-10", "VIAJANTE", "DIÁRIO DE ÁUDIO #409 — CAMADA -192",
                    "Gravador Recuperado // Restos de Viajante",
                    "\"Dia 1.140 de descida. A escada não termina. Passei por uma galeria onde um único tiro antigo atravessou quarenta paredes em linha reta — bordas ainda vitrificadas. Outro errante passou por aqui séculos atrás, carregando o mesmo silêncio. Minha bateria está em 3%. Deixo o decodificador junto à parede.\""),
            new CodexEntry(10, "LOG-11", "VIAJANTE", "DIÁRIO DE ÁUDIO #882 — OBRA PARALISADA",
                    "Gravador Recuperado // Construtor Congelado",
                    "\"O Construtor parou com a viga no ar há tanto tempo que líquens metálicos cresceram sobre suas juntas. Ninguém veio reiniciá-lo. Às vezes a Cidade esquece uma esquina inteira por mil anos e, no dia seguinte, despeja dez mil toneladas de concreto por cima dela.\""),
            new CodexEntry(11, "LOG-12", "TOHA HEAVY", "INDÚSTRIAS PESADAS TOHA // CAVERNA 8",
                    "Drive Selado // Enclave Autônomo",
                    "Durante eras, a corporação Toha manteve autonomia sob um antigo acordo de não-interferência com a Salvaguarda. Suas Fornalhas Gravitacionais e blindagens pesadas resistem até às tempestades elétricas do Mega-Deck — mas o acordo foi revogado no dia em que os Seres de Silício violaram o casco central."),
            new CodexEntry(12, "LOG-13", "SETORES", "CÚPULAS HOLOGRÁFICAS & INFECÇÃO",
                    "Log Criptografado // Camadas Instáveis",
                    "Onde os projetores da Netsphere degradaram pela metade, matéria real e projeção ilusória coexistem. Pontes falsas desabam sem aviso. Nos setores infectados, a biomassa de Silício reescreve a geometria dos Construtores, mesclando mármore clássico, dutos e aço corrompido em anomalias contínuas."),
            new CodexEntry(13, "LOG-14", "ADMINISTRAÇÃO", "LOCALIZAÇÃO DO GENE TERMINAL",
                    "Decodificação Completa // Ato III -> IV",
                    "Análise convergente dos logs da Administração: vestígios de uma assinatura genética limpa foram redirecionados para as camadas de Autoridade Máxima — nas fronteiras extremas do Abismo Profundo (-960m) e das Cúpulas Superiores (+832m). A Salvaguarda já posicionou uma unidade Nível 9 no ponto de convergência."),
            new CodexEntry(14, "LOG-15", "FRAQUEZA TÁTICA", "SALVAGUARDA NÍVEL 9 // O PALIMPSEST",
                    "Relatório Supremo // Alerta Máximo",
                    "DADO TÁTICO: A Autoridade Máxima Nível 9 concentra múltiplas camadas de escudo quântico e colapso gravitacional. Utilize os pilares da Arena Colossal como cobertura durante a varredura de feixe, mantenha o Cinto Gravitacional para anular quedas e concentre tiros de Sniper Gravitacional ou GBE Mk-II após cada pulso de descarga."),
            new CodexEntry(15, "LOG-16", "NETSPHERE", "ESTADO: PORTADOR RECONHECIDO",
                    "Protocolo Final // Reconexão",
                    "Assinatura validada. Pela primeira vez em milênios, a Administração reconhece um portador legítimo. A expansão autônoma nos arredores desacelera, o índice de hostilidade da Salvaguarda recua e as tecnologias restritas da Netsphere passam a responder ao seu comando. A Mega-Estrutura permanece infinita — mas você não caminha mais como um erro.")
    };

    private BlameCampaignEngine() {}

    public static ActDef actDef(int actNum) {
        int idx = Math.max(0, Math.min(ACTS.length - 1, actNum - 1));
        return ACTS[idx];
    }

    public static void syncNarrative(ServerPlayer player) {
        PalimpsestNarrativeData d = player.getData(ModAttachments.NARRATIVE);
        PacketDistributor.sendToPlayer(player, NarrativeSyncPayload.fromData(d));
    }

    public static void ensureCodexOnJoin(ServerPlayer player) {
        boolean hasCodex = player.getInventory().contains(new ItemStack(LoreArchiveItems.NETSPHERE_CODEX_DEVICE.get()));
        if (!hasCodex) {
            ItemStack codex = new ItemStack(LoreArchiveItems.NETSPHERE_CODEX_DEVICE.get(), 1);
            if (!player.getInventory().add(codex)) {
                player.drop(codex, false);
            }
        }
        syncNarrative(player);
    }

    public static boolean unlockCodexLog(ServerPlayer player, int logId, boolean announce) {
        if (logId < 0 || logId >= CODEX.length) return false;
        PalimpsestNarrativeData cur = player.getData(ModAttachments.NARRATIVE);
        if (cur.isLogUnlocked(logId)) return false;

        PalimpsestNarrativeData next = cur.withUnlockedLog(logId);
        player.setData(ModAttachments.NARRATIVE, next);
        syncNarrative(player);

        if (announce) {
            CodexEntry e = CODEX[logId];
            player.displayClientMessage(
                    Component.literal("[CÓDICE // NOVO REGISTRO SALVO] " + e.code() + " — " + e.title() + " (Tecla [L] para ler)")
                            .withStyle(ChatFormatting.AQUA),
                    false);
            player.serverLevel().playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 0.7F, 1.45F);
        }
        return true;
    }

    public static void markStep(ServerPlayer player, int stepBit, String message) {
        PalimpsestNarrativeData cur = player.getData(ModAttachments.NARRATIVE);
        if (cur.hasStep(stepBit)) return;
        PalimpsestNarrativeData next = cur.withStep(stepBit);
        player.setData(ModAttachments.NARRATIVE, next);
        syncNarrative(player);
        if (message != null && !message.isEmpty()) {
            player.displayClientMessage(Component.literal("[CAMPANHA] " + message).withStyle(ChatFormatting.GOLD), false);
        }
    }

    /** Called when player enters a Safe Zone Enclave or reaches unstable Act IV summit/abyssal layers. */
    public static void checkLocationMilestones(ServerPlayer player, PalimpsestNoise.SectorType sector, boolean inSafeZone, long trueY) {
        PalimpsestNarrativeData d = player.getData(ModAttachments.NARRATIVE);
        if (inSafeZone && !d.hasStep(PalimpsestNarrativeData.STEP_FOUND_ENCLAVE)) {
            markStep(player, PalimpsestNarrativeData.STEP_FOUND_ENCLAVE,
                    "Ato I: Zona Segura localizada. Recupere um Decodificador Danificado e ative o Altar Holográfico.");
            unlockCodexLog(player, 3, true);
        }
        if (d.currentAct() >= 4 && !d.hasStep(PalimpsestNarrativeData.STEP_REACHED_SUMMIT)) {
            boolean highOrDeep = (trueY >= 700L || trueY <= -700L
                    || sector == PalimpsestNoise.SectorType.ABYSSAL_VOID
                    || sector == PalimpsestNoise.SectorType.BLACK_HORIZON
                    || sector == PalimpsestNoise.SectorType.OBSIDIAN_EXPANSE
                    || sector == PalimpsestNoise.SectorType.LABYRINTH_STAIRS);
            if (highOrDeep) {
                markStep(player, PalimpsestNarrativeData.STEP_REACHED_SUMMIT,
                        "Ato IV: Camada instável alcançada. Assinatura Nível 9 detectada na Arena do Setor.");
                unlockCodexLog(player, 14, true);
                SafeguardAlertDirector.addAlert(player, 18, "Aproximação à Cúpula da Netsphere");
            }
        }
    }

    /** Called when player picks up / obtains key story relics or reads collectible logs! */
    public static void onLoreItemActivated(ServerPlayer player, Item item) {
        if (item == LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get()) {
            markStep(player, PalimpsestNarrativeData.STEP_FOUND_DECODER,
                    "Decodificador de Terminal Danificado recuperado! Leve-o a um Altar Holográfico para completar o Ato I.");
            unlockCodexLog(player, 1, true);
        } else if (item == LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get()) {
            unlockCodexLog(player, 2, true);
        } else if (item == LoreArchiveItems.RESEARCHER_ID_TAG.get()) {
            unlockCodexLog(player, 6, true);
            unlockCodexLog(player, 12, false);
        } else if (item == LoreArchiveItems.SAFEGUARD_REPORT_DISK.get()) {
            unlockCodexLog(player, 5, true);
            unlockCodexLog(player, 8, false);
            unlockCodexLog(player, 14, false);
        } else if (item == LoreArchiveItems.TRAVELER_AUDIO_LOG.get()) {
            if (!unlockCodexLog(player, 9, true)) {
                unlockCodexLog(player, 10, true);
            }
        } else if (item == LoreArchiveItems.NETSPHERE_LOG_CHIP.get()) {
            unlockCodexLog(player, 0, true);
            unlockCodexLog(player, 4, false);
        } else if (item == LoreArchiveItems.SAFEGUARD_BLACKBOX.get()) {
            unlockCodexLog(player, 2, true);
            unlockCodexLog(player, 5, true);
        } else if (item == LoreArchiveItems.SILICON_CORE_SAMPLE.get()) {
            unlockCodexLog(player, 7, true);
            unlockCodexLog(player, 8, false);
        } else if (item == LoreArchiveItems.BUILDER_DIRECTIVE_TAPE.get()) {
            unlockCodexLog(player, 1, true);
            unlockCodexLog(player, 10, false);
        } else if (item == LoreArchiveItems.TOHA_ARCHIVE_DRIVE.get()) {
            unlockCodexLog(player, 11, true);
        } else if (item == LoreArchiveItems.NET_TERMINAL_KEYCARD.get()) {
            unlockCodexLog(player, 13, true);
        }
    }

    /**
     * Handles Main Story Act Deliveries & Decryption at any Hologram Archivist Altar!
     * Triggered via QuestActionPayload(10, actionSubId):
     *   0 = Act I: Activate Altar with Damaged Terminal Decoder -> Advances to Act II!
     *   1 = Act II: Deliver 1 Netsphere Signature Fragment (up to 3) -> Unlocks Boss Hunt!
     *   2 = Act III: Decrypt 1 Encrypted Administration/Silicon Artifact (up to 3) -> Reveals Silicon Lord!
     *   3 = Decrypt ANY Lore Collectible in inventory into permanent Codex Logs + XP!
     *   4 = Claim/Stabilize Act IV Recognized Bearer if eligible or re-issue Codex Device!
     */
    public static void handleArchivistStoryAction(ServerPlayer player, int subId) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNarrativeData d = player.getData(ModAttachments.NARRATIVE);
        boolean creative = player.getAbilities().instabuild;

        switch (subId) {
            case 0 -> {
                // ACT I -> ACT II: Activate Altar with Damaged Terminal Decoder
                if (d.currentAct() >= 2) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] O Ato I já foi concluído. Camada mapeada.").withStyle(ChatFormatting.GRAY), true);
                    return;
                }
                Item req = LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get();
                if (!creative && ServerPacketHandlers.countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Necessário: 1x Decodificador de Terminal Danificado (encontrado em caixas, terminais e restos de viajantes).")
                            .withStyle(ChatFormatting.RED), false);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);

                PalimpsestNarrativeData next = d
                        .withStep(PalimpsestNarrativeData.STEP_FOUND_ENCLAVE)
                        .withStep(PalimpsestNarrativeData.STEP_FOUND_DECODER)
                        .withStep(PalimpsestNarrativeData.STEP_ACTIVATED_ALTAR)
                        .withUnlockedLog(1).withUnlockedLog(2).withUnlockedLog(4)
                        .withAct(2);
                player.setData(ModAttachments.NARRATIVE, next);
                giveOrDrop(player, new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get(), 1));
                giveOrDrop(player, new ItemStack(ModItems.ENERGY_CELL.get(), 3));
                player.giveExperiencePoints(350);
                announceActTransition(player, sl, 2,
                        "Altar Holográfico estabilizado! Você recebeu o TRANSLOCALIZADOR SETORIAL — essencial para saltar além das Zonas Seguras, alcançar Arenas de Chefes e invadir o Domínio do Silício (ATO II/III).");
                SafeguardAlertDirector.addAlert(player, 15, "Ativação de Altar Holográfico");
            }
            case 1 -> {
                // ACT II: Deliver Netsphere Signature Fragment (need 3)
                if (d.currentAct() < 2) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Complete o Ato I antes de processar Fragmentos de Assinatura.").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (d.signaturesDelivered() >= 3) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] 3/3 Fragmentos validados. Derrote o Exterminador Classe-A (Exarca / Arconte) na Arena do Setor!").withStyle(ChatFormatting.GOLD), false);
                    return;
                }
                Item req = LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get();
                if (!creative && ServerPacketHandlers.countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Necessário: 1x Fragmento de Assinatura da Netsphere (terminais, caixas de postos e Salvaguardas).")
                            .withStyle(ChatFormatting.RED), false);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);

                int newCount = d.signaturesDelivered() + 1;
                PalimpsestNarrativeData next = d.withSignaturesDelivered(newCount)
                        .withUnlockedLog(2).withUnlockedLog(5);
                player.setData(ModAttachments.NARRATIVE, next);
                player.giveExperiencePoints(220);
                syncNarrative(player);
                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 0.9F, 1.25F);
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 20, 0.5, 0.6, 0.5, 0.05);

                if (newCount >= 3) {
                    player.displayClientMessage(Component.literal("[ATO II // 3/3 ASSINATURAS DECODIFICADAS] Coordenadas do Exterminador Classe-A travadas! Derrote o Exarca Salvaguarda ou Arconte da Rede para obter o Núcleo de Autorização Provisório!")
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
                    SafeguardAlertDirector.addAlert(player, 22, "Triangulação de Assinatura da Netsphere");
                } else {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Fragmento de Assinatura validado (" + newCount + "/3). +220 XP.")
                            .withStyle(ChatFormatting.AQUA), false);
                }
            }
            case 2 -> {
                // ACT III: Decrypt Silicon / Administration encrypted artifact (need 3) — REQUIRES Sector Translocator calibrated in inventory!
                if (d.currentAct() < 3) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Autorização insuficiente. Obtenha o Núcleo Provisório no Ato II.").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative && ServerPacketHandlers.countItem(player, ModItems.SECTOR_TRANSLOCATOR.get()) < 1) {
                    player.displayClientMessage(Component.literal(
                            "[ARQUIVISTA // ATO III] TRANSLOCALIZADOR SETORIAL ESSENCIAL! Mantenha o Translocalizador no inventário (obtido no Ato I→II ou craftável na Bancada 3×3 / Sintetizador [K]) para calibrar a triangulação das camadas de Silício!")
                            .withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
                    return;
                }
                if (d.siliconDecrypted() >= 3) {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] 3/3 Logs decifrados. Confronte o Lorde de Silício (Primeiro Erro / Leviathan / Cartógrafo) em sua arena!").withStyle(ChatFormatting.GOLD), false);
                    return;
                }
                Item[] accepted = {
                        LoreArchiveItems.RESEARCHER_ID_TAG.get(),
                        LoreArchiveItems.SILICON_CORE_SAMPLE.get(),
                        LoreArchiveItems.SAFEGUARD_REPORT_DISK.get(),
                        LoreArchiveItems.NETSPHERE_LOG_CHIP.get()
                };
                Item chosen = null;
                if (!creative) {
                    for (Item it : accepted) {
                        if (ServerPacketHandlers.countItem(player, it) > 0) {
                            chosen = it;
                            break;
                        }
                    }
                    if (chosen == null) {
                        player.displayClientMessage(Component.literal("[ARQUIVISTA] Necessário 1x Placa de Pesquisador, Núcleo de Silício, Relatório Salvaguarda ou Chip da Netsphere.")
                                .withStyle(ChatFormatting.RED), false);
                        return;
                    }
                    consumeItem(player, chosen, 1);
                }

                int newCount = d.siliconDecrypted() + 1;
                PalimpsestNarrativeData next = d.withSiliconDecrypted(newCount)
                        .withUnlockedLog(6).withUnlockedLog(7).withUnlockedLog(8);
                if (newCount >= 3) next = next.withUnlockedLog(13);
                player.setData(ModAttachments.NARRATIVE, next);
                player.giveExperiencePoints(300);
                syncNarrative(player);
                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.35F);

                if (newCount >= 3) {
                    player.displayClientMessage(Component.literal("[ATO III // 3/3 LOGS DECIFRADOS] Localização do portador triangulada através do ninho de Silício! Derrote o Lorde de Silício na Arena do Setor Infectado/Tubulações/Labirinto!")
                            .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);
                } else {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Registro criptografado da Administração decifrado (" + newCount + "/3). +300 XP.")
                            .withStyle(ChatFormatting.AQUA), false);
                }
            }
            case 3 -> {
                // Universal Decryption: scan player's inventory for ANY lore artifact and unlock its Codex entries!
                int unlockedNow = 0;
                for (var entry : LoreArchiveItems.ALL.values()) {
                    Item it = entry.get();
                    if (ServerPacketHandlers.countItem(player, it) > 0) {
                        int before = player.getData(ModAttachments.NARRATIVE).unlockedLogsMask();
                        onLoreItemActivated(player, it);
                        if (player.getData(ModAttachments.NARRATIVE).unlockedLogsMask() != before) {
                            unlockedNow++;
                        }
                    }
                }
                if (unlockedNow > 0) {
                    player.giveExperiencePoints(unlockedNow * 100);
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] " + unlockedNow + " registros gravados permanentemente no seu Códice [L]!")
                            .withStyle(ChatFormatting.GREEN), false);
                } else {
                    player.displayClientMessage(Component.literal("[ARQUIVISTA] Todos os artefatos no inventário já constam no Códice [L].")
                            .withStyle(ChatFormatting.GRAY), true);
                }
            }
            case 4 -> {
                // Re-issue Netsphere Codex Device if lost, or inspect Act IV guidance
                ensureCodexOnJoin(player);
                ActDef cur = actDef(d.currentAct());
                player.displayClientMessage(Component.literal("[" + cur.roman() + " // " + cur.title() + "] " + cur.objectiveSummary())
                        .withStyle(ChatFormatting.GOLD), false);
            }
            default -> {}
        }
    }

    /**
     * Called when ANY PALIMPSEST Boss dies near the player — advances Act II, Act III, and Act IV seamlessly!
     */
    public static void onBossDefeated(ServerPlayer player, String bossId, PalimpsestNoise.SectorType sector) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNarrativeData d = player.getData(ModAttachments.NARRATIVE);

        // ACT II CLIMAX: Defeat Safeguard Class-A Boss (Exarch / Archon / Counterweight)
        boolean isClassABoss = bossId.equals("safeguard_exarch") || bossId.equals("network_archon")
                || bossId.equals("the_counterweight") || bossId.equals("mother_machine") || bossId.equals("the_inspector");
        if (d.currentAct() == 2 && isClassABoss) {
            PalimpsestNarrativeData next = d
                    .withStep(PalimpsestNarrativeData.STEP_DEFEATED_CLASS_A)
                    .withUnlockedLog(5).withUnlockedLog(7).withUnlockedLog(11)
                    .withAct(3);
            player.setData(ModAttachments.NARRATIVE, next);
            giveOrDrop(player, new ItemStack(LoreArchiveItems.PROVISIONAL_AUTH_CORE.get(), 1));
            giveOrDrop(player, new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
            player.giveExperiencePoints(650);
            announceActTransition(player, sl, 3,
                    "Exterminador Classe-A neutralizado. Núcleo de Autorização Provisório extraído — acesso aos setores de Silício liberado (ATO III).");
            return;
        }

        // ACT III CLIMAX: Defeat Silicon Lord Boss (First Error / Duct Leviathan / Impossible Cartographer / Mnemosyne)
        boolean isSiliconLord = bossId.equals("the_first_error") || bossId.equals("duct_leviathan")
                || bossId.equals("impossible_cartographer") || bossId.equals("mnemosyne") || bossId.equals("the_lictor")
                || sector == PalimpsestNoise.SectorType.CORRUPTED_INFECTION;
        if (d.currentAct() == 3 && isSiliconLord) {
            PalimpsestNarrativeData next = d
                    .withStep(PalimpsestNarrativeData.STEP_DEFEATED_SILICON)
                    .withUnlockedLog(8).withUnlockedLog(12).withUnlockedLog(13).withUnlockedLog(14)
                    .withAct(4);
            player.setData(ModAttachments.NARRATIVE, next);
            giveOrDrop(player, new ItemStack(LoreArchiveItems.NET_TERMINAL_KEYCARD.get(), 1));
            giveOrDrop(player, new ItemStack(ExpansionWeapons.SILICON_DISINTEGRATOR.get(), 1));
            player.giveExperiencePoints(950);
            announceActTransition(player, sl, 4,
                    "Lorde de Silício erradicado. Sinal do Gene Terminal detectado nas camadas extremas — prossiga à Cúpula da Netsphere (ATO IV).");
            return;
        }

        // ACT IV CLIMAX: Defeat Supreme Safeguard Level 9 Guardian (The Palimpsest or Level-9 Exarch in Act IV)
        boolean isLevel9Guardian = bossId.equals("the_palimpsest")
                || (d.currentAct() == 4 && (bossId.equals("safeguard_exarch") || bossId.equals("the_first_error") || bossId.equals("impossible_cartographer")));
        if (d.currentAct() == 4 && isLevel9Guardian) {
            PalimpsestNarrativeData next = d
                    .withStep(PalimpsestNarrativeData.STEP_REACHED_SUMMIT)
                    .withUnlockedLog(14).withUnlockedLog(15)
                    .withRecognizedBearer();
            player.setData(ModAttachments.NARRATIVE, next);
            giveOrDrop(player, new ItemStack(LoreArchiveItems.NET_TERMINAL_GENE_SEAL.get(), 1));
            giveOrDrop(player, new ItemStack(ExpansionWeapons.GRAV_SNIPER.get(), 1));
            player.giveExperiencePoints(2000);
            announceActTransition(player, sl, 5,
                    "Guardião Nível 9 vencido. Assinatura do Gene Terminal validada — ESTADO DE PORTADOR RECONHECIDO DESBLOQUEADO!");
        }
    }

    /**
     * Handles Enclave Survivor Secondary Side-Missions & Sector Map Sales (QuestActionPayload action == 11)!
     *   0 = Buy Sector Coordinates Map / Teleport Calibration (3x Structural Scrap -> unveils random unvisited sector + Lore Log!)
     *   1 = Rescue Energy Relay Mission (2x Energy Cell -> 4x Sector Armor Material + 1x Signature Fragment + 280 XP!)
     *   2 = Purge Silicon Nest Contract (1x Silicon Core Sample -> 3x EMP + 2x Quantum Core + 400 XP!)
     */
    public static void handleEnclaveSideMission(ServerPlayer player, int subId) {
        ServerLevel sl = player.serverLevel();
        PalimpsestNoise.SectorType sec = com.palimpsest.worldgen.PalimpsestBiomes.getSectorAt(sl, player.blockPosition());
        Item sectorMat = SectorEcologyRegistry.getSectorMaterial(sec);
        boolean creative = player.getAbilities().instabuild;

        switch (subId) {
            case 0 -> {
                Item req = ModItems.STRUCTURAL_SCRAP.get();
                if (!creative && ServerPacketHandlers.countItem(player, req) < 4) {
                    player.displayClientMessage(Component.literal("[ENCLAVE] Precisa de 4x Sucata Estrutural pelo Mapa de Coordenadas.").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 4);
                PalimpsestNarrativeData d = player.getData(ModAttachments.NARRATIVE);
                ActDef act = actDef(d.currentAct());
                var target = PalimpsestNoise.findNearestSectorCenter(act.primarySector(), player.getBlockX(), player.getBlockZ(),
                        act.primarySector() == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL);
                unlockCodexLog(player, 3, false);
                giveOrDrop(player, new ItemStack(LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get(), 1));
                player.displayClientMessage(Component.literal("[MAPA DE SETOR ADQUIRIDO] Alvo do " + act.roman() + ": "
                        + act.primarySector().displayTitle + " em X=" + target.getX() + " Y=" + act.primaryY() + " Z=" + target.getZ()
                        + " (+1 Decodificador de Terminal).")
                        .withStyle(ChatFormatting.GOLD), false);
                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 0.85F, 1.2F);
            }
            case 1 -> {
                Item req = ModItems.ENERGY_CELL.get();
                if (!creative && ServerPacketHandlers.countItem(player, req) < 2) {
                    player.displayClientMessage(Component.literal("[ENCLAVE] Precisa de 2x Célula de Energia para o gerador da Zona Segura.").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 2);
                giveOrDrop(player, new ItemStack(sectorMat, 4));
                giveOrDrop(player, new ItemStack(LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get(), 1));
                player.giveExperiencePoints(280);
                sl.playSound(null, player.blockPosition(), ModSounds.BUILDER_WELD.get(), SoundSource.PLAYERS, 0.9F, 1.15F);
                player.displayClientMessage(Component.literal("[ENCLAVE] Gerador estabilizado! Recebeu 4x "
                        + new ItemStack(sectorMat).getHoverName().getString() + " + 1x Fragmento de Assinatura da Netsphere + 280 XP.")
                        .withStyle(ChatFormatting.GREEN), false);
            }
            case 2 -> {
                Item req = LoreArchiveItems.SILICON_CORE_SAMPLE.get();
                if (!creative && ServerPacketHandlers.countItem(player, req) < 1) {
                    player.displayClientMessage(Component.literal("[ENCLAVE] Precisa de 1x Amostra de Núcleo de Silício como prova da limpeza do ninho.").withStyle(ChatFormatting.RED), true);
                    return;
                }
                if (!creative) consumeItem(player, req, 1);
                giveOrDrop(player, new ItemStack(ExpansionWeapons.EMP_GRENADE.get(), 3));
                giveOrDrop(player, new ItemStack(ModItems.QUANTUM_CORE.get(), 2));
                giveOrDrop(player, new ItemStack(LoreArchiveItems.RESEARCHER_ID_TAG.get(), 1));
                player.giveExperiencePoints(400);
                sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.25F);
                player.displayClientMessage(Component.literal("[ENCLAVE] Ninho de Silício contido! Recebeu 3x EMP + 2x Núcleo Quântico + Placa de Pesquisador + 400 XP.")
                        .withStyle(ChatFormatting.GREEN), false);
            }
            default -> {}
        }
    }

    private static void announceActTransition(ServerPlayer player, ServerLevel sl, int newAct, String summary) {
        syncNarrative(player);
        ActDef def = actDef(newAct);
        PacketDistributor.sendToPlayer(player, new SectorBannerPayload(def.roman() + " // " + def.title(), def.subtitle(), newAct));
        sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.35F, 0.95F);
        sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.4, player.getZ(), 45, 0.9, 1.0, 0.9, 0.08);
        player.displayClientMessage(Component.literal("════════════════════════════════════════").withStyle(ChatFormatting.GOLD), false);
        player.displayClientMessage(Component.literal("[" + def.roman() + " — " + def.title() + "]").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        player.displayClientMessage(Component.literal(summary).withStyle(ChatFormatting.AQUA), false);
        player.displayClientMessage(Component.literal("════════════════════════════════════════").withStyle(ChatFormatting.GOLD), false);
    }

    private static void giveOrDrop(ServerPlayer p, ItemStack st) {
        if (!p.getInventory().add(st)) p.drop(st, false);
    }

    private static void consumeItem(ServerPlayer player, Item item, int amount) {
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
