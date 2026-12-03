package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.quest.PalimpsestQuests;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Custom Brutalist Cybernetic 14-Mission Multi-Floor Terminal Screen (Hotkey: J).
 * Zero double-blur, responsive non-overlapping navigation, list, lore, reward card & action buttons!
 */
public class PalimpsestQuestScreen extends PalimpsestScreenBase {

    private int selectedQuest = Math.max(0, Math.min(PalimpsestQuests.ALL.length - 1, ClientPalimpsestState.activeQuestId));
    private int page = 0; // 0 = M-01..M-07, 1 = M-08..M-14

    public PalimpsestQuestScreen() {
        super(Component.literal("PALIMPSEST // TERMINAL DE MISSÕES (14 ANDARES)"));
        this.page = selectedQuest >= 7 ? 1 : 0;
    }

    private int panelW() { return Math.min(456, this.width - 12); }
    private int panelH() { return Math.min(264, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }
    private int listW() { return Math.min(176, Math.max(146, (int) (panelW() * 0.39))); }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        // Responsive top nav bar (never overlaps close button at any GUI scale)
        int[] nw = distributeWidths(panelW - 32, 3, 0.23, 0.21, 0.21, 0.19, 0.16);
        int nx = left + 6;
        this.addRenderableWidget(Button.builder(Component.literal("◆ MISSÕES"), b -> {})
                .bounds(nx, top + 6, nw[0], 17).build()).active = false;
        nx += nw[0] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("TELEPORTE 18"), b -> Minecraft.getInstance().setScreen(new SectorTeleportScreen()))
                .bounds(nx, top + 6, nw[1], 17).build());
        nx += nw[1] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("RADAR"), b -> Minecraft.getInstance().setScreen(new SectorCodexScreen()))
                .bounds(nx, top + 6, nw[2], 17).build());
        nx += nw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("SINTETIZ."), b -> Minecraft.getInstance().setScreen(new SynthesizerScreen()))
                .bounds(nx, top + 6, nw[3], 17).build());
        nx += nw[3] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE"), b -> Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(nx, top + 6, nw[4], 17).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 6, 16, 17).build());

        // Page toggle buttons for all 14 multi-floor missions
        int listW = listW();
        int halfList = (listW - 4) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("M-01..M-07"), b -> { page = 0; rebuildWidgets(); })
                .bounds(left + 8, top + 28, halfList, 15).build()).active = (page != 0);
        this.addRenderableWidget(Button.builder(Component.literal("M-08..M-14"), b -> { page = 1; rebuildWidgets(); })
                .bounds(left + 12 + halfList, top + 28, listW - halfList - 4, 15).build()).active = (page != 1);

        int start = page * 7;
        int end = Math.min(PalimpsestQuests.ALL.length, start + 7);
        int rowStep = Math.max(18, (panelH - 52) / 7);
        int btnH = Math.max(16, rowStep - 3);
        int maxTitleChars = Math.max(8, (listW - 76) / 6);
        for (int i = start; i < end; i++) {
            final int qid = i;
            int row = i - start;
            PalimpsestQuests.QuestDef q = PalimpsestQuests.ALL[i];
            boolean done = (ClientPalimpsestState.questCompletedMask & (1 << i)) != 0;
            boolean active = (ClientPalimpsestState.activeQuestId == i);
            String prefix = done ? "✓ " : (active ? "◆ " : (qid == selectedQuest ? "▶ " : "  "));
            String yTag = q.targetY() >= 0 ? ("+" + q.targetY()) : String.valueOf(q.targetY());
            String shortTitle = q.title().length() > maxTitleChars ? q.title().substring(0, maxTitleChars) + "…" : q.title();
            String label = prefix + q.code() + " [" + yTag + "] " + shortTitle;

            Button btn = Button.builder(Component.literal(label), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                this.selectedQuest = qid;
                rebuildWidgets();
            }).bounds(left + 8, top + 47 + row * rowStep, listW, btnH).build();
            btn.active = (qid != selectedQuest);
            this.addRenderableWidget(btn);
        }

        int rightX = left + 8 + listW + 10;
        int rightW = (left + panelW - 8) - rightX;
        int btn2Y = top + panelH - 25;
        int btn1Y = btn2Y - 21;

        this.addRenderableWidget(Button.builder(Component.literal("◆ MARCAR WAYPOINT 3D NA VISÃO"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
            ClientPalimpsestState.activeQuestId = selectedQuest;
            PacketDistributor.sendToServer(new QuestActionPayload(0, selectedQuest));
            onClose();
        }).bounds(rightX, btn1Y, rightW, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("⚡ TRANSLOCAR P/ ANDAR & CHEFE"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
            ClientPalimpsestState.activeQuestId = selectedQuest;
            PacketDistributor.sendToServer(new QuestActionPayload(0, selectedQuest));
            PacketDistributor.sendToServer(new QuestActionPayload(1, selectedQuest));
            onClose();
        }).bounds(rightX, btn2Y, rightW, 18).build());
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
        g.fill(divX, top + 28, divX + 1, top + panelH - 8, 0x44C8A96E);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        int rightX = left + 8 + listW() + 10;
        int rightW = (left + panelW - 8) - rightX;

        PalimpsestQuests.QuestDef q = PalimpsestQuests.byId(selectedQuest);
        boolean done = (ClientPalimpsestState.questCompletedMask & (1 << selectedQuest)) != 0;

        String elevBadge = q.targetY() > 80 ? ("▲ SUPERIOR Y=+" + q.targetY() + "m")
                : (q.targetY() < 0 ? ("▼ INFERIOR Y=" + q.targetY() + "m") : "● BASE Y=+" + q.targetY() + "m");
        String biomeShort = q.sector().displayTitle.split("—")[0].trim();

        drawClippedString(g, q.code() + " // " + (done ? "CONCLUÍDA" : "EM ANDAMENTO"), rightX, top + 29, rightW,
                done ? 0xFF56FF9A : 0xFF5CE6FF, true);
        drawClippedString(g, q.title(), rightX, top + 40, rightW, 0xFFE8C872, true);
        drawClippedString(g, elevBadge + "  |  " + biomeShort, rightX, top + 51, rightW,
                q.targetY() < 0 ? 0xFFFF6688 : 0xFF66EEFF, false);
        g.fill(rightX, top + 62, rightX + rightW, top + 63, 0x445CE6FF);

        int btn2Y = top + panelH - 25;
        int btn1Y = btn2Y - 21;
        int ry = btn1Y - 27;
        int maxTextY = ry - 4;

        int y = top + 67;
        drawClippedString(g, "OBJETIVO:", rightX, y, rightW, 0xFF5CE6FF, true);
        y += 10;
        y = drawWrappedClipped(g, q.objective(), rightX, y, rightW, maxTextY, 9, 0xFFEAE8E0);

        y += 4;
        if (y + 18 <= maxTextY) {
            drawClippedString(g, "REGISTRO 2089:", rightX, y, rightW, 0xFFC8A96E, true);
            y += 10;
            drawWrappedClipped(g, q.loreHint(), rightX, y, rightW, maxTextY, 9, 0xFFA2A6AE);
        }

        // Crisp Reward Card strictly above the 2 action buttons
        g.fill(rightX, ry, rightX + rightW, ry + 23, 0xCC12161E);
        g.fill(rightX, ry, rightX + 2, ry + 23, 0xFFC8A96E);
        ItemStack rewardStack = new ItemStack(q.rewardItem().get(), q.rewardCount());
        g.renderItem(rewardStack, rightX + 5, ry + 3);
        drawClippedString(g, "Recompensa: " + q.rewardCount() + "x " + rewardStack.getHoverName().getString(),
                rightX + 25, ry + 3, rightW - 28, 0xFFE8C872, false);
        drawClippedString(g, "+" + q.rewardXp() + " XP de Exploração",
                rightX + 25, ry + 13, rightW - 28, 0xFF56FF9A, false);
    }
}
