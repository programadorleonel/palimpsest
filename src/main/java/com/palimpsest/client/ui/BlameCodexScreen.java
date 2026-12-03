package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.data.PalimpsestNarrativeData;
import com.palimpsest.narrative.BlameCampaignEngine;
import com.palimpsest.narrative.SafeguardAlertDirector;
import com.palimpsest.network.QuestActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Dedicated BLAME! Campaign & Permanent Memory Codex GUI (Hotkey: [L] or Netsphere Codex Device).
 * Uses PalimpsestScreenBase for zero double-blur + responsive non-overlapping layouts at every GUI scale.
 */
public class BlameCodexScreen extends PalimpsestScreenBase {

    private int tab; // 0 = Campanha, 1 = Códice (16 Logs), 2 = Alerta Salvaguarda
    private int selectedAct;
    private int selectedLog;

    public BlameCodexScreen(int initialTab, int initialLog) {
        super(Component.literal("CÓDICE DA NETSPHERE // ARQUIVO DE CAMPANHA"));
        this.tab = Math.max(0, Math.min(2, initialTab));
        this.selectedAct = Math.max(1, Math.min(5, ClientPalimpsestState.currentAct));
        this.selectedLog = Math.max(0, Math.min(BlameCampaignEngine.CODEX.length - 1, initialLog));
    }

    private int panelW() { return Math.min(460, this.width - 12); }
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

        int unlocked = Integer.bitCount(ClientPalimpsestState.unlockedLogsMask & ((1 << BlameCampaignEngine.CODEX.length) - 1));
        int[] tw = distributeWidths(panelW - 16, 4, 0.30, 0.28, 0.24, 0.18);
        int tx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("CAMPANHA (ATOS)"), b -> { tab = 0; rebuildWidgets(); })
                .bounds(tx, top + 23, tw[0], 17).build()).active = (tab != 0);
        tx += tw[0] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE (" + unlocked + "/16)"), b -> { tab = 1; rebuildWidgets(); })
                .bounds(tx, top + 23, tw[1], 17).build()).active = (tab != 1);
        tx += tw[1] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("SALVAGUARDA"), b -> { tab = 2; rebuildWidgets(); })
                .bounds(tx, top + 23, tw[2], 17).build()).active = (tab != 2);
        tx += tw[2] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("MISSÕES"), b -> Minecraft.getInstance().setScreen(new PalimpsestQuestScreen()))
                .bounds(tx, top + 23, tw[3], 17).build());

        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 5, 16, 15).build());

        if (tab == 0) {
            int leftColW = Math.min(118, Math.max(90, panelW / 4));
            int stepY = Math.min(32, Math.max(22, (panelH - 56) / BlameCampaignEngine.ACTS.length));
            int btnH = Math.max(18, stepY - 4);
            for (int i = 0; i < BlameCampaignEngine.ACTS.length; i++) {
                final int actNum = i + 1;
                BlameCampaignEngine.ActDef a = BlameCampaignEngine.ACTS[i];
                boolean done = ClientPalimpsestState.currentAct > actNum || (actNum == 5 && ClientPalimpsestState.recognizedBearer);
                boolean active = ClientPalimpsestState.currentAct == actNum;
                String prefix = done ? "✓ " : (active ? "◆ " : "○ ");
                Button btn = Button.builder(Component.literal(prefix + a.roman()), b -> {
                    selectedAct = actNum;
                    rebuildWidgets();
                }).bounds(left + 10, top + 48 + i * stepY, leftColW, btnH).build();
                btn.active = (selectedAct != actNum);
                this.addRenderableWidget(btn);
            }

            int rx = left + 10 + leftColW + 12;
            int rw = (left + panelW - 10) - rx;
            BlameCampaignEngine.ActDef sel = BlameCampaignEngine.actDef(selectedAct);
            boolean canWarp = (selectedAct <= ClientPalimpsestState.currentAct);
            Button warpBtn = Button.builder(
                    Component.literal(canWarp ? "⚡ TRANSLOCAR P/ " + sel.roman() : "BLOQUEADO — AVANCE A CAMPANHA"),
                    b -> {
                        int packed = sel.primarySector().id & 0xFF;
                        PacketDistributor.sendToServer(new QuestActionPayload(7, packed));
                        onClose();
                    }).bounds(rx, top + panelH - 26, rw, 19).build();
            warpBtn.active = canWarp;
            this.addRenderableWidget(warpBtn);
        } else if (tab == 1) {
            int leftAreaW = Math.min(136, Math.max(114, (int) (panelW * 0.31)));
            int btnW = (leftAreaW - 4) / 2;
            int rowStep = Math.max(16, (panelH - 54) / 8);
            int btnH = Math.max(14, rowStep - 2);
            for (int i = 0; i < BlameCampaignEngine.CODEX.length; i++) {
                final int idx = i;
                int col = i % 2;
                int row = i / 2;
                boolean ok = (ClientPalimpsestState.unlockedLogsMask & (1 << i)) != 0;
                BlameCampaignEngine.CodexEntry e = BlameCampaignEngine.CODEX[i];
                String lbl = (ok ? "● " : "✕ ") + e.code();
                Button b = Button.builder(Component.literal(lbl), btn -> {
                    selectedLog = idx;
                    if (ok) com.palimpsest.client.audio.PalimpsestUiAudio.playAudioLog();
                    else com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                    rebuildWidgets();
                }).bounds(left + 10 + col * (btnW + 4), top + 47 + row * rowStep, btnW, btnH).build();
                b.active = (selectedLog != idx);
                this.addRenderableWidget(b);
            }
            int rx = left + 10 + leftAreaW + 10;
            this.addRenderableWidget(Button.builder(Component.literal("◀ Anterior"), b -> {
                selectedLog = (selectedLog + BlameCampaignEngine.CODEX.length - 1) % BlameCampaignEngine.CODEX.length;
                rebuildWidgets();
            }).bounds(rx, top + panelH - 25, 80, 18).build());
            this.addRenderableWidget(Button.builder(Component.literal("Próximo ▶"), b -> {
                selectedLog = (selectedLog + 1) % BlameCampaignEngine.CODEX.length;
                rebuildWidgets();
            }).bounds(rx + 86, top + panelH - 25, 80, 18).build());
        } else {
            int[] bw = distributeWidths(panelW - 24, 8, 0.52, 0.48);
            this.addRenderableWidget(Button.builder(Component.literal("ABRIR TELEPORTE (18 SETORES)"), b ->
                    Minecraft.getInstance().setScreen(new SectorTeleportScreen()))
                    .bounds(left + 12, top + panelH - 27, bw[0], 19).build());
            this.addRenderableWidget(Button.builder(Component.literal("ABRIR SINTETIZADOR"), b ->
                    Minecraft.getInstance().setScreen(new SynthesizerScreen()))
                    .bounds(left + 12 + bw[0] + 8, top + panelH - 27, bw[1], 19).build());
        }
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF206080D, 0xFFC8A96E, 0xFF5CE6FF, 0xFF5CE6FF, 0xFF1E242D);
        g.fill(left + 6, top + 43, left + panelW - 6, top + 44, 0x445CE6FF);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        String bearerTag = ClientPalimpsestState.recognizedBearer ? "PORTADOR RECONHECIDO" : "RESIDENTE ILEGAL";
        int bearerCol = ClientPalimpsestState.recognizedBearer ? 0xFF56FF9A : 0xFFE8C872;
        drawClippedString(g, "◈ CÓDICE DA NETSPHERE  //  " + bearerTag, left + 10, top + 8, panelW - 38, bearerCol, true);

        if (tab == 0) {
            int leftColW = Math.min(118, Math.max(90, panelW / 4));
            int divX = left + 10 + leftColW + 6;
            g.fill(divX, top + 46, divX + 1, top + panelH - 8, 0x55C8A96E);

            BlameCampaignEngine.ActDef sel = BlameCampaignEngine.actDef(selectedAct);
            int rx = divX + 6;
            int rw = (left + panelW - 10) - rx;
            boolean unlocked = (selectedAct <= ClientPalimpsestState.currentAct);

            drawClippedString(g, sel.roman() + " // " + sel.title(), rx, top + 49, rw, unlocked ? 0xFFE8C872 : 0xFF6E7480, true);
            drawClippedString(g, sel.subtitle(), rx, top + 60, rw, 0xFF5CE6FF, false);
            g.fill(rx, top + 71, rx + rw, top + 72, 0x44C8A96E);

            int stepCount = (selectedAct == 1) ? 3 : (selectedAct == 5 ? 1 : 2);
            int checklistTop = top + panelH - 30 - (stepCount * 11 + 2);
            int sectorsTop = checklistTop - 13;

            String desc = unlocked
                    ? sel.objectiveSummary()
                    : "[ACESSO RESTRITO] Conclua os protocolos do Ato anterior junto ao Altar Holográfico para descriptografar esta etapa da campanha.";
            drawWrappedClipped(g, desc, rx, top + 76, rw, sectorsTop - 3, 10, unlocked ? 0xFFE4E6EC : 0xFF7B808A);
            drawClippedString(g, "SETORES CHAVE: " + sel.recommendedSectors(), rx, sectorsTop, rw, 0xFFC8A96E, false);

            int mask = ClientPalimpsestState.storyStepsMask;
            if (selectedAct == 1) {
                drawStep(g, rx, checklistTop, rw, (mask & PalimpsestNarrativeData.STEP_FOUND_ENCLAVE) != 0, "Localizar Zona Segura / Enclave");
                drawStep(g, rx, checklistTop + 11, rw, (mask & PalimpsestNarrativeData.STEP_FOUND_DECODER) != 0, "Recuperar Decodificador Danificado");
                drawStep(g, rx, checklistTop + 22, rw, (mask & PalimpsestNarrativeData.STEP_ACTIVATED_ALTAR) != 0, "Ativar Altar Holográfico (Ato I → II)");
            } else if (selectedAct == 2) {
                drawStep(g, rx, checklistTop, rw, ClientPalimpsestState.signaturesDelivered >= 3,
                        "Fragmentos de Assinatura entregues: " + ClientPalimpsestState.signaturesDelivered + "/3");
                drawStep(g, rx, checklistTop + 11, rw, (mask & PalimpsestNarrativeData.STEP_DEFEATED_CLASS_A) != 0,
                        "Abater Exterminador Classe-A (Exarca / Arconte)");
            } else if (selectedAct == 3) {
                drawStep(g, rx, checklistTop, rw, ClientPalimpsestState.siliconDecrypted >= 3,
                        "Logs Criptografados de Silício: " + ClientPalimpsestState.siliconDecrypted + "/3");
                drawStep(g, rx, checklistTop + 11, rw, (mask & PalimpsestNarrativeData.STEP_DEFEATED_SILICON) != 0,
                        "Derrotar Lorde de Silício na Arena Colossal");
            } else if (selectedAct == 4) {
                drawStep(g, rx, checklistTop, rw, (mask & PalimpsestNarrativeData.STEP_REACHED_SUMMIT) != 0,
                        "Alcançar camada extrema (±700m / Abismo / Horizonte)");
                drawStep(g, rx, checklistTop + 11, rw, ClientPalimpsestState.recognizedBearer,
                        "Vencer Guardião Supremo Nível 9 (O PALIMPSEST)");
            } else {
                drawStep(g, rx, checklistTop, rw, ClientPalimpsestState.recognizedBearer,
                        "Portador Reconhecido ativo + Selo Gene Terminal");
            }
        } else if (tab == 1) {
            int leftAreaW = Math.min(136, Math.max(114, (int) (panelW * 0.31)));
            int divX = left + 10 + leftAreaW + 5;
            g.fill(divX, top + 46, divX + 1, top + panelH - 8, 0x555CE6FF);

            BlameCampaignEngine.CodexEntry e = BlameCampaignEngine.CODEX[selectedLog];
            boolean ok = (ClientPalimpsestState.unlockedLogsMask & (1 << selectedLog)) != 0;
            int rx = divX + 5;
            int rw = (left + panelW - 10) - rx;

            drawClippedString(g, e.code() + " // " + (ok ? e.title() : "REGISTRO CRIPTOGRAFADO"), rx, top + 49, rw,
                    ok ? 0xFFE8C872 : 0xFF8B2020, true);
            drawClippedString(g, "CATEGORIA: " + e.category() + " | " + e.sourceTag(), rx, top + 60, rw, 0xFF5CE6FF, false);
            g.fill(rx, top + 71, rx + rw, top + 72, 0x445CE6FF);

            String text = ok
                    ? e.body()
                    : "Dados indisponíveis na memória local.\n\nExplore Terminais de Dados, Caixas Industriais, Restos de Viajantes, Construtores Congelados e Chefes para recuperar Chips de Memória, Placas de Pesquisadores e Relatórios da Salvaguarda.";
            drawWrappedClipped(g, text, rx, top + 77, rw, top + panelH - 29, 10, ok ? 0xFFE4E6EC : 0xFF888E99);
        } else {
            int alert = ClientPalimpsestState.safeguardAlert;
            int col = alert >= 70 ? 0xFFFF3848 : (alert >= 45 ? 0xFFFF9A38 : (alert >= 20 ? 0xFFE8C872 : 0xFF5CE6FF));
            int bx = left + 14;
            int bw = panelW - 28;
            drawClippedString(g, "NÍVEL DE AMEAÇA DA SALVAGUARDA: " + alert + "% — " + SafeguardAlertDirector.alertLabel(alert),
                    bx, top + 50, bw, col, true);
            g.fill(bx, top + 63, bx + bw, top + 73, 0xFF151922);
            g.fill(bx, top + 63, bx + Math.round(bw * (alert / 100.0F)), top + 73, col);

            String[] info = {
                    "• GATILHOS DE ALERTA: Destruir blocos da Mega-Estrutura, disparar GBE / Sniper Gravitacional, hackear Terminais ou enfrentar a Salvaguarda.",
                    "• CONVERSÃO QUÂNTICA (>=45%): Fora das Zonas Seguras, esquadrões da Salvaguarda se materializam com feixes digitais para caçar sua assinatura.",
                    "• ZONAS SEGURAS HOLOGRÁFICAS: Entrar em qualquer domo holográfico oculta sua assinatura instantaneamente e dissipa o alerta.",
                    "• PORTADOR RECONHECIDO (ATO IV): Reduz drasticamente o alerta, libera receitas supremas no Sintetizador e ativa o Selo do Gene Terminal."
            };
            int y = top + 81;
            int maxY = top + panelH - 32;
            for (String para : info) {
                y = drawWrappedClipped(g, para, bx, y, bw, maxY, 10, 0xFFD8DCE4);
                y += 4;
                if (y >= maxY) break;
            }
        }
    }

    private void drawStep(GuiGraphics g, int x, int y, int maxW, boolean done, String label) {
        drawClippedString(g, (done ? "✓ " : "□ ") + label, x, y, maxW, done ? 0xFF56FF9A : 0xFFB0B6C2, false);
    }
}
