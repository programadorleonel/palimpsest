package com.palimpsest.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * v1.1.6 Shared Cyber-Brutalist Screen Base for Minecraft 1.21.1!
 *
 * Enforces the exact Minecraft 1.21.1 Screen rendering lifecycle:
 *  1. super.renderBackground() runs ONCE (blurs ONLY the 3D world behind the menu)
 *  2. renderPanelBackground() draws crisp obsidian panel & borders BEHIND buttons (never blurred!)
 *  3. Screen.render() draws all Button widgets crisply ON TOP of the panel
 *  4. renderForeground() draws all titles, wrapped text, cards, icons & thumbnails crisply ON TOP!
 *
 * Also provides strict horizontal/vertical text clipping & proportional nav-bar helpers
 * so NO text or button can ever overflow or overlap at any resolution or GUI scale.
 */
public abstract class PalimpsestScreenBase extends Screen {

    protected PalimpsestScreenBase(Component title) {
        super(title);
    }

    protected abstract void renderPanelBackground(GuiGraphics g);

    protected abstract void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick);

    @Override
    public final void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        this.renderPanelBackground(g);
    }

    @Override
    public final void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.renderForeground(g, mouseX, mouseY, partialTick);
    }

    protected void drawPanelFrame(GuiGraphics g, int left, int top, int w, int h,
                                  int bgColor, int topBorder, int bottomBorder, int leftBorder, int rightBorder) {
        g.fill(left, top, left + w, top + h, bgColor);
        g.fill(left, top, left + w, top + 2, topBorder);
        g.fill(left, top + h - 2, left + w, top + h, bottomBorder);
        g.fill(left, top, left + 2, top + h, leftBorder);
        g.fill(left + w - 2, top, left + w, top + h, rightBorder);
    }

    protected void drawClippedString(GuiGraphics g, String text, int x, int y, int maxW, int color, boolean shadow) {
        if (text == null || text.isEmpty() || maxW <= 8) return;
        String out = text;
        if (this.font.width(out) > maxW) {
            int ellipsisW = this.font.width("…");
            out = this.font.plainSubstrByWidth(out, Math.max(4, maxW - ellipsisW)) + "…";
        }
        g.drawString(this.font, out, x, y, color, shadow);
    }

    protected int drawWrappedClipped(GuiGraphics g, String text, int x, int y, int maxW, int maxY, int lineH, int color) {
        if (text == null || text.isEmpty() || maxW <= 16 || y + 8 > maxY) return y;
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), maxW);
        for (int i = 0; i < lines.size(); i++) {
            if (y + 8 > maxY) break;
            g.drawString(this.font, lines.get(i), x, y, color, false);
            y += lineH;
        }
        return y;
    }

    protected static int[] distributeWidths(int totalW, int gap, double... weights) {
        int n = weights.length;
        int[] out = new int[n];
        int avail = Math.max(n * 24, totalW - gap * (n - 1));
        double sum = 0.0;
        for (double w : weights) sum += w;
        int used = 0;
        for (int i = 0; i < n; i++) {
            if (i == n - 1) {
                out[i] = Math.max(20, avail - used);
            } else {
                out[i] = Math.max(20, (int) Math.floor(avail * (weights[i] / sum)));
                used += out[i];
            }
        }
        return out;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
