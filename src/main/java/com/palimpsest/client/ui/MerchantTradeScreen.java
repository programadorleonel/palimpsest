package com.palimpsest.client.ui;

import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Interactive Safe-Zone Enclave Merchant Trading GUI!
 * Zero double-blur + responsive trade grid & clipped header/footer.
 */
public class MerchantTradeScreen extends PalimpsestScreenBase {

    private final String merchantName;
    private final PalimpsestNoise.SectorType sector;

    public MerchantTradeScreen(String merchantName, PalimpsestNoise.SectorType sector) {
        super(Component.literal("MERCADO DE ENCLAVE // " + merchantName));
        this.merchantName = merchantName;
        this.sector = sector;
    }

    private int panelW() { return Math.min(444, this.width - 12); }
    private int panelH() { return Math.min(248, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 5, 16, 16).build());

        String mat = sector.materialLabel;
        String[] trades = {
                "6x Sucata → 3x " + mat,
                "4x Liga Latão → 2x Célula Energia",
                "4x Sucata → 4x Barra de Ração",
                "3x Condutor Dados → 2x Injetor Médico",
                "1x Núcleo Quântico → 4x Granada EMP",
                "8x Sucata → 1x Núcleo Quântico",
                "2x Núcleo Quântico → Ferramenta 3D",
                "3x Condutor Dados → Cartão Gene Terminal"
        };

        int colW = (panelW - 28) / 2;
        int rowStep = Math.max(26, (panelH - 76) / 4);
        int btnH = Math.min(28, Math.max(20, rowStep - 5));
        for (int i = 0; i < trades.length; i++) {
            final int id = i;
            int col = i % 2;
            int row = i / 2;
            int bx = left + 10 + col * (colW + 8);
            int by = top + 52 + row * rowStep;
            this.addRenderableWidget(Button.builder(Component.literal(trades[i]), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                PacketDistributor.sendToServer(new QuestActionPayload(9, id));
            }).bounds(bx, by, colW, btnH).build());
        }
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF0080B11, 0xFFE8C872, 0xFF5CE6FF, 0xFFE8C872, 0xFF5CE6FF);
        g.fill(left + 8, top + 24, left + panelW - 8, top + 25, 0x44E8C872);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        drawClippedString(g, "◈ " + merchantName + "  //  " + sector.displayTitle.split("—")[0].trim(),
                left + 10, top + 9, panelW - 38, 0xFFE8C872, true);
        drawWrappedClipped(g, "Trocas Exclusivas do Enclave — clique em qualquer oferta para negociar:",
                left + 10, top + 29, panelW - 20, top + 49, 9, 0xFF9FB4C8);
        drawClippedString(g, "Dica: Visite o Altar Holográfico na Zona Segura para Missões da Netsphere!",
                left + 10, top + panelH - 16, panelW - 20, 0xFF5CE6FF, false);
    }
}
