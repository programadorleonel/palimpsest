package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.item.LoreArchiveItems;
import com.palimpsest.narrative.BlameCampaignEngine;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Holographic Administration Archivist Terminal (Altar Holográfico & Terminais de Dados)!
 * Zero double-blur + responsive non-overlapping tabs, text clipping & dossier grid.
 */
public class LoreArchiveScreen extends PalimpsestScreenBase {

    private final PalimpsestNoise.SectorType sector;
    private int tab; // 0 = Arquivista (Campanha Atos I-IV), 1 = Dossiês (12), 2 = Contratos Avançados
    private int selectedDossier;

    public LoreArchiveScreen(PalimpsestNoise.SectorType sector, int initialDossier) {
        super(Component.literal("ARQUIVISTA HOLOGRÁFICO // ADMINISTRAÇÃO"));
        this.sector = sector;
        if (initialDossier >= 0 && initialDossier < LoreArchiveItems.DOSSIERS.length) {
            this.selectedDossier = initialDossier;
            this.tab = 1;
            com.palimpsest.client.audio.PalimpsestUiAudio.playAudioLog();
        } else {
            this.selectedDossier = 0;
            this.tab = 0;
            com.palimpsest.client.audio.PalimpsestUiAudio.playHologramStatic();
        }
    }

    private int panelW() { return Math.min(454, this.width - 12); }
    private int panelH() { return Math.min(256, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        int[] tw = distributeWidths(panelW - 16, 4, 0.30, 0.23, 0.26, 0.21);
        int tx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("ARQUIVISTA (ATOS)"), b -> { tab = 0; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[0], 17).build()).active = (tab != 0);
        tx += tw[0] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("DOSSIÊS (12)"), b -> { tab = 1; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[1], 17).build()).active = (tab != 1);
        tx += tw[1] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("CONTRATOS (4)"), b -> { tab = 2; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[2], 17).build()).active = (tab != 2);
        tx += tw[2] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE [L]"), b ->
                Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(tx, top + 24, tw[3], 17).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 5, 16, 15).build());

        if (tab == 0) {
            int act = ClientPalimpsestState.currentAct;
            String mainBtnLabel = switch (act) {
                case 1 -> "[ATO I] ENTREGAR DECODIFICADOR → MAPEAR CAMADA (ATO II)";
                case 2 -> "[ATO II] VALIDAR FRAGMENTO ASSINATURA (" + ClientPalimpsestState.signaturesDelivered + "/3)";
                case 3 -> "[ATO III] DECIFRAR LOG DE SILÍCIO (" + ClientPalimpsestState.siliconDecrypted + "/3)";
                case 4 -> "[ATO IV] RECALIBRAR COORDENADAS CÚPULA NÍVEL 9";
                default -> "[PORTADOR RECONHECIDO] REEMITIR CÓDICE / STATUS REDE";
            };
            int subAction = switch (act) {
                case 1 -> 0;
                case 2 -> 1;
                case 3 -> 2;
                default -> 4;
            };
            this.addRenderableWidget(Button.builder(Component.literal(mainBtnLabel), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                PacketDistributor.sendToServer(new QuestActionPayload(10, subAction));
                onClose();
            }).bounds(left + 12, top + panelH - 54, panelW - 24, 21).build());

            this.addRenderableWidget(Button.builder(Component.literal("◈ DECIFRAR CHIPS & PLACAS DO INVENTÁRIO NO CÓDICE [L]"), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                PacketDistributor.sendToServer(new QuestActionPayload(10, 3));
                onClose();
            }).bounds(left + 12, top + panelH - 29, panelW - 24, 20).build());
        } else if (tab == 1) {
            int leftAreaW = Math.min(134, Math.max(112, (int) (panelW * 0.30)));
            int btnW = (leftAreaW - 4) / 2;
            int rowStep = Math.max(18, (panelH - 54) / 6);
            int btnH = Math.max(15, rowStep - 3);
            for (int i = 0; i < LoreArchiveItems.DOSSIERS.length; i++) {
                final int idx = i;
                int col = i % 2;
                int row = i / 2;
                int bx = left + 10 + col * (btnW + 4);
                int by = top + 48 + row * rowStep;
                LoreArchiveItems.Dossier d = LoreArchiveItems.DOSSIERS[i];
                Button b = Button.builder(Component.literal(d.code()), btn -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playAudioLog();
                    selectedDossier = idx;
                    rebuildWidgets();
                }).bounds(bx, by, btnW, btnH).build();
                b.active = (idx != selectedDossier);
                this.addRenderableWidget(b);
            }
            int rx = left + 10 + leftAreaW + 10;
            this.addRenderableWidget(Button.builder(Component.literal("◀ Ant."), b -> {
                selectedDossier = (selectedDossier + LoreArchiveItems.DOSSIERS.length - 1) % LoreArchiveItems.DOSSIERS.length;
                rebuildWidgets();
            }).bounds(rx, top + panelH - 25, 72, 18).build());
            this.addRenderableWidget(Button.builder(Component.literal("Próx. ▶"), b -> {
                selectedDossier = (selectedDossier + 1) % LoreArchiveItems.DOSSIERS.length;
                rebuildWidgets();
            }).bounds(rx + 78, top + panelH - 25, 72, 18).build());
        } else {
            String[] labels = {
                    "[M-H1] 1x Chip Netsphere → 6x " + sector.materialLabel + " + 500 XP",
                    "[M-H2] 1x Caixa-Preta → 4x EMP + 3x Núcleo Quântico + 700 XP",
                    "[M-H3] 1x Núcleo Silício → Ferramenta 3D + 6x Célula + 800 XP",
                    "[M-H4] 1x Cartão Gene + Drive Toha → Sniper Gravitacional + 1200 XP"
            };
            int stepY = Math.max(24, (panelH - 76) / labels.length);
            int btnH = Math.min(24, Math.max(18, stepY - 5));
            for (int i = 0; i < labels.length; i++) {
                final int mId = i;
                this.addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                    PacketDistributor.sendToServer(new QuestActionPayload(8, mId));
                    onClose();
                }).bounds(left + 12, top + 68 + i * stepY, panelW - 24, btnH).build());
            }
        }
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF2050911, 0xFF5CE6FF, 0xFFC8A96E, 0xFF5CE6FF, 0xFF5CE6FF);
        g.fill(left + 6, top + 44, left + panelW - 6, top + 45, 0x445CE6FF);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        BlameCampaignEngine.ActDef act = BlameCampaignEngine.actDef(ClientPalimpsestState.currentAct);
        drawClippedString(g, "◈ ARQUIVISTA DA ADMINISTRAÇÃO  //  " + act.roman() + " — " + sector.displayTitle.split("—")[0].trim(),
                left + 10, top + 8, panelW - 38, 0xFF5CE6FF, true);

        if (tab == 0) {
            String speech = switch (ClientPalimpsestState.currentAct) {
                case 1 -> "\"...sinal fragmentado detectado. Você não possui o Gene Terminal de Rede, viajante silencioso — portanto a Salvaguarda o considera um erro a ser apagado. Os Construtores perderam a diretiva há milênios. Traga-me um Decodificador de Terminal Danificado das ruínas ou dos restos de errantes próximos para que eu restaure o mapa desta Camada Estrutural.\"";
                case 2 -> "\"A camada foi registrada, mas sua interferência alertou a Salvaguarda. Se busca uma assinatura genética válida, precisará primeiro de um Núcleo de Autorização Provisório. Reúna 3 Fragmentos de Assinatura da Netsphere nos terminais e postos de controle, depois confronte uma Unidade Exterminadora Classe-A (Exarca Salvaguarda ou Arconte) na Arena do setor.\"";
                case 3 -> "\"O Núcleo Provisório abriu passagem às camadas corrompidas. Anomalias de Silício agora bloqueiam as artérias da rede — elas preferem o caos infinito à restauração humana. Traga-me 3 registros criptografados da antiga Administração (Placas de Pesquisadores, Núcleos de Silício ou Relatórios) e erradique o Lorde de Silício que guarda o sinal.\"";
                case 4 -> "\"Os dados convergem. Uma última assinatura limpa ecoa nas camadas mais extremas e instáveis da Mega-Estrutura — onde a gravidade e a arquitetura desmoronam. A Autoridade Máxima Nível 9 (O PALIMPSEST) já foi mobilizada. Vença o Guardião na Arena Final e encerre o ciclo da ilegalidade.\"";
                default -> "\"Assinatura estabilizada. Pela primeira vez em eras incontáveis, a Administração reconhece um Portador legítimo. A Cidade é vasta demais para parar em um dia, mas seus terminais, receitas supremas e selos agora obedecem ao seu sinal.\"";
            };
            int objY = top + panelH - 68;
            drawClippedString(g, "TRANSMISSÃO FRAGMENTADA // " + act.title(), left + 14, top + 49, panelW - 28, 0xFFE8C872, true);
            g.fill(left + 14, top + 60, left + panelW - 14, top + 61, 0x445CE6FF);
            drawWrappedClipped(g, speech, left + 14, top + 66, panelW - 28, objY - 4, 10, 0xFFE4E8F0);
            drawClippedString(g, "OBJETIVO: " + act.recommendedSectors(), left + 14, objY, panelW - 28, 0xFF5CE6FF, false);
        } else if (tab == 1) {
            int leftAreaW = Math.min(134, Math.max(112, (int) (panelW * 0.30)));
            int divX = left + 10 + leftAreaW + 5;
            g.fill(divX, top + 46, divX + 1, top + panelH - 8, 0x665CE6FF);

            LoreArchiveItems.Dossier d = LoreArchiveItems.DOSSIERS[selectedDossier];
            int rx = divX + 5;
            int rw = (left + panelW - 10) - rx;

            drawClippedString(g, d.code() + " // " + d.title(), rx, top + 49, rw, 0xFFE8C872, true);
            drawClippedString(g, "ORIGEM: " + d.origin(), rx, top + 60, rw, 0xFF5CE6FF, false);
            g.fill(rx, top + 71, rx + rw, top + 72, 0x55E8C872);

            drawWrappedClipped(g, d.body(), rx, top + 77, rw, top + panelH - 29, 10, 0xFFE8ECF2);
        } else {
            drawWrappedClipped(g,
                    "CONTRATOS AVANÇADOS DA NETSPHERE — COLETE ARTEFATOS EM TERMINAIS, BAÚS E ROBÔS COLOSSAIS:",
                    left + 12, top + 47, panelW - 24, top + 66, 9, 0xFFE8C872);
        }
    }
}
