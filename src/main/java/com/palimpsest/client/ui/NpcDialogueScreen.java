package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Somber Enclave Survivor Dialogue, Local Sector Maps & Side-Missions GUI!
 * Zero double-blur + responsive tabs, wrapped dialogue & non-overlapping contract rows.
 */
public class NpcDialogueScreen extends PalimpsestScreenBase {

    private final String npcName;
    private final PalimpsestNoise.SectorType sector;
    private int tab = 0; // 0 = Transmissão Local, 1 = Missões do Enclave & Mapas, 2 = Contratos de Sucata
    private int lorePage = 0;

    public NpcDialogueScreen(String npcName, PalimpsestNoise.SectorType sector) {
        super(Component.literal("ENCLAVE // " + npcName));
        this.npcName = npcName;
        this.sector = sector;
    }

    private int panelW() { return Math.min(436, this.width - 12); }
    private int panelH() { return Math.min(244, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        int[] tw = distributeWidths(panelW - 16, 4, 0.30, 0.35, 0.35);
        int tx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("TRANSMISSÃO"), b -> { tab = 0; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[0], 17).build()).active = (tab != 0);
        tx += tw[0] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("ENCLAVE & MAPAS"), b -> { tab = 1; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[1], 17).build()).active = (tab != 1);
        tx += tw[1] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("SUCATA & TROCAS"), b -> { tab = 2; rebuildWidgets(); })
                .bounds(tx, top + 24, tw[2], 17).build()).active = (tab != 2);

        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 5, 16, 15).build());

        if (tab == 0) {
            int[] bw = distributeWidths(panelW - 24, 6, 0.28, 0.28, 0.44);
            int bx = left + 12;
            int by = top + panelH - 26;
            this.addRenderableWidget(Button.builder(Component.literal("◀ Anterior"), b -> lorePage = (lorePage + 2) % 3)
                    .bounds(bx, by, bw[0], 18).build());
            bx += bw[0] + 6;
            this.addRenderableWidget(Button.builder(Component.literal("Próximo ▶"), b -> lorePage = (lorePage + 1) % 3)
                    .bounds(bx, by, bw[1], 18).build());
            bx += bw[1] + 6;
            this.addRenderableWidget(Button.builder(Component.literal("Missões do Enclave →"), b -> { tab = 1; rebuildWidgets(); })
                    .bounds(bx, by, bw[2], 18).build());
        } else {
            int rowStep = Math.max(38, (panelH - 60) / 3);
            int btnH = Math.min(24, Math.max(18, rowStep - 16));
            int actionCode = (tab == 1) ? 11 : 6;
            String[] labels = (tab == 1)
                    ? new String[]{
                            "[MAPA] 4x Sucata → Coordenadas do Ato Atual + Decodificador",
                            "[RESGATE ENERGIA] 2x Célula → 4x " + sector.materialLabel + " + Assinatura",
                            "[LIMPEZA SILÍCIO] 1x Núcleo Silício → 3x EMP + 2x Quântico + Placa"
                    }
                    : new String[]{
                            "4x " + sector.materialLabel + " → Ferramenta 3D + 2 Núcleos Quânticos",
                            "8x Sucata Estrutural → 4x " + sector.materialLabel + " + 2 Medkits",
                            "1x Fragmento Memória → 3x EMP + 3x Célula + 300 XP"
                    };
            for (int i = 0; i < 3; i++) {
                final int sub = i;
                int by = top + 61 + i * rowStep;
                this.addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                    PacketDistributor.sendToServer(new QuestActionPayload(actionCode, sub));
                    onClose();
                }).bounds(left + 12, by, panelW - 24, btnH).build());
            }
        }
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF0070A0F, 0xFFC8A96E, 0xFF5CE6FF, 0xFF5CE6FF, 0xFF1A1C1F);
        g.fill(left + 6, top + 44, left + panelW - 6, top + 45, 0x445CE6FF);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        drawClippedString(g, "◈ " + npcName + "  //  " + sector.displayTitle.split("—")[0].trim(),
                left + 10, top + 8, panelW - 38, 0xFFE8C872, true);

        if (tab == 0) {
            String actQuote = switch (ClientPalimpsestState.currentAct) {
                case 1 -> "\"Mais um errante carregando um emissor antigo... Fique sob o domo holográfico enquanto precisar. Se quiser que o Arquivista do Altar acorde, procure um Decodificador nos restos do último viajante além do portão.\"";
                case 2 -> "\"O zumbido da Salvaguarda aumentou desde que você mexeu no Altar. Não dispare essa arma à toa perto das paredes — quanto maior a descarga, mais rápido eles se materializam por conversão quântica.\"";
                case 3 -> "\"Você sobreviveu a um Classe-A... Poucos chegam tão longe. Nos setores corrompidos abaixo, os Seres de Silício desmontam qualquer humano que encontram. Se trouxer uma amostra de núcleo deles, eu troco por suprimentos.\"";
                case 4 -> "\"Os sensores dos andares extremos estão em colapso. Ninguém voltou da Cúpula Nível 9. Se ainda existe um Gene Terminal de Rede nesta Cidade interminável, você está mais perto dele do que qualquer geração nossa.\"";
                default -> "\"Os alarmes da Salvaguarda recuaram pela primeira vez desde que meu avô nasceu... Você conseguiu estabilizar a assinatura. Talvez este enclave finalmente sobreviva ao próximo ciclo.\"";
            };
            String[] pages = {
                    actQuote,
                    "\"Setor atual: " + sector.displayTitle + " (Ameaça Tier " + sector.dangerTier + "/6). Os Construtores não nos atacam, mas erguem concreto sobre nossas casas sem aviso. Só o domo e " + sector.materialLabel + " nos mantêm vivos.\"",
                    "\"Tenho mapas de coordenadas da camada, contratos de energia para manter o gerador funcionando e recompensas para quem limpar ninhos de Silício. Pressione [L] para consultar seu Códice de Memória.\""
            };
            int footerY = top + panelH - 42;
            drawClippedString(g, "REGISTRO LOCAL (" + (lorePage + 1) + "/3):", left + 14, top + 50, panelW - 28, 0xFF5CE6FF, true);
            drawWrappedClipped(g, pages[lorePage], left + 14, top + 64, panelW - 28, footerY - 4, 10, 0xFFE2E4EC);
            drawClippedString(g, "Alerta da Salvaguarda: " + ClientPalimpsestState.safeguardAlert + "% (dissipa dentro da Zona Segura)",
                    left + 14, footerY, panelW - 28, 0xFFC8A96E, false);
        } else {
            int rowStep = Math.max(38, (panelH - 60) / 3);
            String[] headers = (tab == 1)
                    ? new String[]{
                            "1. CARTOGRAFIA DE SETOR & DECODIFICADOR DE TERMINAL:",
                            "2. SUPORTE AO GERADOR DO ENCLAVE (FRAGMENTO DE ASSINATURA):",
                            "3. EXPURGO DE NINHO DE SILÍCIO (EMP + PLACA DA ADMINISTRAÇÃO):"
                    }
                    : new String[]{
                            "1. TROCA DE MATERIAL SETORIAL POR FERRAMENTA 3D:",
                            "2. RECICLAGEM DE SUCATA EM MATERIAL DE ARMADURA 3D:",
                            "3. PERMUTA DE FRAGMENTO DE MEMÓRIA:"
                    };
            int[] cols = (tab == 1)
                    ? new int[]{0xFFE8C872, 0xFF5CE6FF, 0xFFFF66AA}
                    : new int[]{0xFFE8C872, 0xFF5CE6FF, 0xFF66FF99};
            for (int i = 0; i < 3; i++) {
                drawClippedString(g, headers[i], left + 14, top + 50 + i * rowStep, panelW - 28, cols[i], true);
            }
        }
    }
}
