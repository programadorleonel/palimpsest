package com.palimpsest.client.ui;

import com.palimpsest.network.ServerPacketHandlers;
import com.palimpsest.network.SynthesizeItemPayload;
import com.palimpsest.quest.SynthesizerCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * v1.1.6 Graphical Brutalist Synthesizer Fabricator UI (Hotkey: K or Right-Click on SynthesizerBenchBlock).
 * Zero double-blur + responsive tabs, active selection highlight & clipped preview/ingredient cards!
 */
public class SynthesizerScreen extends PalimpsestScreenBase {

    private int category = 0;
    private int selectedIdx = 0;

    public SynthesizerScreen() {
        super(Component.literal("PALIMPSEST // SINTETIZADOR MOLECULAR"));
    }

    private int panelW() { return Math.min(448, this.width - 12); }
    private int panelH() { return Math.min(256, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }
    private int listW() { return Math.min(176, Math.max(144, (int) (panelW() * 0.40))); }

    private List<SynthesizerCatalog.Blueprint> filtered() {
        List<SynthesizerCatalog.Blueprint> out = new ArrayList<>();
        for (SynthesizerCatalog.Blueprint bp : SynthesizerCatalog.ALL) {
            if (bp.category() == category) out.add(bp);
        }
        return out;
    }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        // Top Navigation Tabs (proportional)
        int[] nw = distributeWidths(panelW - 32, 3, 0.19, 0.23, 0.19, 0.22, 0.17);
        int nx = left + 6;
        this.addRenderableWidget(Button.builder(Component.literal("MISSÕES"), b -> Minecraft.getInstance().setScreen(new PalimpsestQuestScreen()))
                .bounds(nx, top + 6, nw[0], 17).build());
        nx += nw[0] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("TELEPORTE 18"), b -> Minecraft.getInstance().setScreen(new SectorTeleportScreen()))
                .bounds(nx, top + 6, nw[1], 17).build());
        nx += nw[1] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("RADAR"), b -> Minecraft.getInstance().setScreen(new SectorCodexScreen()))
                .bounds(nx, top + 6, nw[2], 17).build());
        nx += nw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("◆ SINTETIZ."), b -> {})
                .bounds(nx, top + 6, nw[3], 17).build()).active = false;
        nx += nw[3] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE"), b -> Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(nx, top + 6, nw[4], 17).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 6, 16, 17).build());

        // Category Filter Tabs (proportional)
        int[] cw = distributeWidths(panelW - 16, 4, 0.28, 0.34, 0.38);
        int cx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("ARMAS 3D"), b -> { category = 0; selectedIdx = 0; rebuildWidgets(); })
                .bounds(cx, top + 27, cw[0], 17).build()).active = (category != 0);
        cx += cw[0] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("EXOTRAJE / TOOLS"), b -> { category = 1; selectedIdx = 8; rebuildWidgets(); })
                .bounds(cx, top + 27, cw[1], 17).build()).active = (category != 1);
        cx += cw[1] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("CAMPANHA & SOBREV."), b -> { category = 2; selectedIdx = 16; rebuildWidgets(); })
                .bounds(cx, top + 27, cw[2], 17).build()).active = (category != 2);

        List<SynthesizerCatalog.Blueprint> list = filtered();
        int lw = listW();
        int stepY = Math.min(22, Math.max(16, (panelH - 56) / Math.max(1, list.size())));
        int btnH = Math.max(14, stepY - 2);
        for (int i = 0; i < list.size(); i++) {
            var entry = list.get(i);
            final int bpIdx = entry.index();
            boolean locked = com.palimpsest.client.ClientPalimpsestState.currentAct < entry.requiredAct();
            String prefix = (bpIdx == selectedIdx) ? "▶ " : (locked ? "🔒 " : "");
            Button btn = Button.builder(Component.literal(prefix + entry.name()), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                selectedIdx = bpIdx;
                rebuildWidgets();
            }).bounds(left + 8, top + 49 + i * stepY, lw, btnH).build();
            btn.active = (bpIdx != selectedIdx);
            this.addRenderableWidget(btn);
        }

        int rx = left + 8 + lw + 10;
        int rw = (left + panelW - 8) - rx;
        int[] bw = distributeWidths(rw, 4, 0.62, 0.38);
        this.addRenderableWidget(Button.builder(Component.literal("⚙ SINTETIZAR"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
            PacketDistributor.sendToServer(new SynthesizeItemPayload(selectedIdx));
        }).bounds(rx, top + panelH - 27, bw[0], 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("▦ GRADE 3×3"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
            PacketDistributor.sendToServer(new com.palimpsest.network.QuestActionPayload(12, 0));
        }).bounds(rx + bw[0] + 4, top + panelH - 27, bw[1], 20).build());
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF0080A0E, 0xFFC8A96E, 0xFFC8A96E, 0xFF5CE6FF, 0xFF1A1C1F);
        g.fill(left + 6, top + 25, left + panelW - 6, top + 26, 0xFF28303B);
        int divX = left + 8 + listW() + 5;
        g.fill(divX, top + 48, divX + 1, top + panelH - 8, 0x44C8A96E);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        SynthesizerCatalog.Blueprint bp = SynthesizerCatalog.ALL[Math.max(0, Math.min(SynthesizerCatalog.ALL.length - 1, selectedIdx))];
        int rx = left + 8 + listW() + 10;
        int rw = (left + panelW - 8) - rx;

        // Live 3D ItemStack Preview Card
        int cardY = top + 50;
        g.fill(rx, cardY, rx + rw, cardY + 48, 0xCC12161E);
        g.fill(rx, cardY, rx + 2, cardY + 48, 0xFF5CE6FF);
        g.renderItem(bp.outputStack(), rx + 10, cardY + 15);
        int textX = rx + 32;
        int textMaxW = rw - 36;
        drawClippedString(g, bp.name(), textX, cardY + 6, textMaxW, 0xFFE8C872, true);
        drawClippedString(g, bp.subtitle(), textX, cardY + 18, textMaxW, 0xFFB8BCC6, false);

        boolean actUnlocked = com.palimpsest.client.ClientPalimpsestState.currentAct >= bp.requiredAct();
        String actReqTxt = bp.requiredAct() <= 1 ? "AUTORIZAÇÃO: ATO I (LIVRE)"
                : ("REQUER: " + com.palimpsest.narrative.BlameCampaignEngine.actDef(bp.requiredAct()).roman()
                + (actUnlocked ? " [LIBERADO]" : " [BLOQUEADO]"));
        drawClippedString(g, actReqTxt, textX, cardY + 31, textMaxW, actUnlocked ? 0xFF56FF9A : 0xFFFF5555, false);

        // Ingredients with live green/red inventory counts (strictly above Synthesize button!)
        Player player = Minecraft.getInstance().player;
        int ingHeaderY = cardY + 55;
        drawClippedString(g, "MATERIAIS NECESSÁRIOS:", rx, ingHeaderY, rw, 0xFF5CE6FF, true);

        if (player != null) {
            boolean creative = player.getAbilities().instabuild;
            int row1Y = ingHeaderY + 13;
            int row2Y = row1Y + 25;
            drawIngredientRow(g, rx, row1Y, rw, new ItemStack(bp.ing1().get(), bp.count1()),
                    ServerPacketHandlers.countItem(player, bp.ing1().get()), bp.count1(), creative);
            drawIngredientRow(g, rx, row2Y, rw, new ItemStack(bp.ing2().get(), bp.count2()),
                    ServerPacketHandlers.countItem(player, bp.ing2().get()), bp.count2(), creative);
            if (creative && row2Y + 28 < top + panelH - 30) {
                drawClippedString(g, "(Modo Criativo: síntese livre ativada)", rx, row2Y + 27, rw, 0xFF56FF9A, false);
            }
        }
    }

    private void drawIngredientRow(GuiGraphics g, int x, int y, int w, ItemStack stack, int have, int need, boolean creative) {
        boolean ok = creative || have >= need;
        g.fill(x, y, x + w, y + 21, 0xCC10141C);
        g.fill(x, y, x + 2, y + 21, ok ? 0xFF56FF9A : 0xFFFF4D4D);
        g.renderItem(stack, x + 5, y + 2);
        String countText = have + " / " + need;
        int countW = this.font.width(countText);
        drawClippedString(g, stack.getHoverName().getString(), x + 25, y + 6, w - countW - 36, 0xFFE2E0D8, false);
        g.drawString(this.font, countText, x + w - countW - 6, y + 6, ok ? 0xFF56FF9A : 0xFFFF5555, true);
    }
}
