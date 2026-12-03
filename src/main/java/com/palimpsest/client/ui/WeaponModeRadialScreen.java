package com.palimpsest.client.ui;

import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.GbeMk2Item;
import com.palimpsest.item.GravHarnessItem;
import com.palimpsest.item.GravSniperItem;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.network.QuestActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Cyber-Brutalist Radial Mode Selection Wheel (Hotkey: Left Alt)!
 * Replaces chat-only mode toggling with a dedicated visual radial selector that triggers
 * live 3D weapon transformation animations (mode_switch) on confirmation!
 */
public class WeaponModeRadialScreen extends Screen {

    private record Slice(int value, String title, String detail, int color) {}

    private final ItemStack heldStack;
    private final List<Slice> slices = new ArrayList<>();
    private final int currentValue;
    private int hoveredIdx = -1;

    public WeaponModeRadialScreen(ItemStack heldStack) {
        super(Component.literal("PALIMPSEST // SELETOR RADIAL DE MODO"));
        this.heldStack = heldStack;
        Item it = heldStack.getItem();

        if (it instanceof GravitationalBeamEmitterItem) {
            this.currentValue = GravitationalBeamEmitterItem.getPowerLevel(heldStack);
            slices.add(new Slice(1, "NÍVEL 1 — TÁTICO", "84m | 32 Dano | 10% Energia", 0xFF5CE6FF));
            slices.add(new Slice(2, "NÍVEL 2 — PERFURADOR", "140m | 64 Dano | 22% Energia", 0xFF66FF99));
            slices.add(new Slice(3, "NÍVEL 3 — DEMOLIÇÃO", "196m | 118 Dano | 38% Energia", 0xFFE8C872));
            slices.add(new Slice(4, "NÍVEL 4 — GRAVITACIONAL", "256m | 260 Dano | 60% Energia", 0xFFFF3344));
        } else if (it instanceof GbeMk2Item) {
            this.currentValue = GravitationalBeamEmitterItem.getPowerLevel(heldStack) >= 4 ? 4 : 2;
            slices.add(new Slice(2, "FEIXE PESADO (NV. 2)", "140m | Recarga Rápida | 20% Energia", 0xFF5CE6FF));
            slices.add(new Slice(4, "SOBRECARGA DUPLA (NV. 4)", "256m | 260 Dano | 50% Energia", 0xFFFF3344));
        } else if (it instanceof GravSniperItem) {
            this.currentValue = GravSniperItem.getMode(heldStack);
            slices.add(new Slice(1, "PRECISÃO 1 KM", "1.024m | 340 Dano | 15% Energia", 0xFF5CE6FF));
            slices.add(new Slice(2, "PERFURAÇÃO 2 KM", "2.048m | 540 Dano | 32% Energia", 0xFFE8C872));
            slices.add(new Slice(3, "ANIQUILAÇÃO 3 KM", "3.072m | 920 Dano | 55% Energia", 0xFFFF2244));
        } else if (it instanceof ExpansionWeapons.TacticalWeaponItem || it instanceof com.palimpsest.item.PalimpsestGeoWeaponItem) {
            this.currentValue = ExpansionWeapons.TacticalWeaponItem.getFireMode(heldStack);
            slices.add(new Slice(1, "MODO PADRÃO TÁTICO", "100% Dano | Cadência Normal", 0xFF5CE6FF));
            slices.add(new Slice(2, "MODO SOBRECARGA", "145% Dano | Pulso Amplificado", 0xFFFF4455));
        } else if (it instanceof GravHarnessItem) {
            this.currentValue = GravHarnessItem.getMode(heldStack);
            for (int i = 0; i < GravHarnessItem.MODE_LABELS.length; i++) {
                slices.add(new Slice(i, GravHarnessItem.MODE_LABELS[i],
                        i == 4 ? "Impulso livre na direção do olhar" : "Salto vertical com plataforma segura",
                        i == 4 ? 0xFFE8C872 : 0xFF5CE6FF));
            }
        } else if (it instanceof SectorTranslocatorItem) {
            this.currentValue = SectorTranslocatorItem.getFloorPresetIndex(heldStack);
            slices.add(new Slice(0, "ANDAR DO CHEFE", "Altitude padrão do bioma", 0xFFE8C872));
            slices.add(new Slice(1, "ABISMO -1024m", "Camada profunda extrema", 0xFFFF4466));
            slices.add(new Slice(3, "INFERIOR -448m", "Substrato hidráulico", 0xFF66B8FF));
            slices.add(new Slice(5, "NÍVEL BASE +64m", "Camada de origem", 0xFF56FF9A));
            slices.add(new Slice(7, "ALTA REDE +704m", "Andares superiores", 0xFF5CE6FF));
            slices.add(new Slice(8, "ZÊNITE +1024m", "Cume da Megaestrutura", 0xFFD888FF));
        } else {
            this.currentValue = 0;
        }
    }

    public static boolean supportsRadial(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Item it = stack.getItem();
        return it instanceof GravitationalBeamEmitterItem
                || it instanceof com.palimpsest.item.PalimpsestGeoWeaponItem
                || it instanceof GravHarnessItem
                || it instanceof SectorTranslocatorItem;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Intentional no-op: keep live 3D combat view razor-sharp behind the tactical radial wheel!
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int radius = Math.min(84, Math.max(58, (this.height - 96) / 2));
        int n = slices.size();
        if (n == 0) { onClose(); return; }

        // Subtle dark tactical backdrop
        g.fill(0, 0, this.width, this.height, 0x6604060A);

        // Compute hovered slice from mouse angle relative to center
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        double dist = Math.hypot(dx, dy);
        hoveredIdx = -1;
        if (dist > 20.0 && dist < radius + 90.0) {
            double ang = Math.atan2(dy, dx) + Math.PI * 0.5;
            if (ang < 0) ang += Math.PI * 2.0;
            hoveredIdx = ((int) Math.floor((ang / (Math.PI * 2.0)) * n)) % n;
        }

        // Draw outer cyber ring spokes & interactive radial option cards
        int cardW = Math.min(132, Math.max(108, (this.width - 36) / 3));
        int cardH = 30;
        for (int i = 0; i < n; i++) {
            Slice s = slices.get(i);
            double theta = (i / (double) n) * Math.PI * 2.0 - Math.PI * 0.5;
            int bx = cx + (int) Math.round(Math.cos(theta) * radius);
            int by = cy + (int) Math.round(Math.sin(theta) * radius);

            boolean active = (s.value() == currentValue);
            boolean hov = (i == hoveredIdx);
            int x0 = Math.max(4, Math.min(this.width - cardW - 4, bx - cardW / 2));
            int y0 = Math.max(4, Math.min(this.height - cardH - 18, by - cardH / 2));
            int centerX = x0 + cardW / 2;

            int bg = hov ? 0xEE182634 : (active ? 0xDD101A24 : 0xCC080A0F);
            int border = hov ? 0xFFFFFFFF : (active ? s.color() : 0xFF344050);

            g.fill(x0, y0, x0 + cardW, y0 + cardH, bg);
            g.fill(x0, y0, x0 + cardW, y0 + 2, border);
            g.fill(x0, y0 + cardH - 1, x0 + cardW, y0 + cardH, border);
            g.fill(x0, y0, x0 + 2, y0 + cardH, s.color());

            g.drawCenteredString(this.font, "[" + (i + 1) + "] " + s.title(), centerX, y0 + 5, hov || active ? s.color() : 0xFFE2E0D8);
            g.drawCenteredString(this.font, s.detail(), centerX, y0 + 17, 0xFFA2A8B4);
        }

        // Center Weapon Hub showing live 3D weapon stack + instructions
        g.fill(cx - 32, cy - 32, cx + 32, cy + 32, 0xEE080B12);
        g.fill(cx - 32, cy - 32, cx + 32, cy - 30, 0xFFC8A96E);
        g.fill(cx - 32, cy + 30, cx + 32, cy + 32, 0xFF5CE6FF);
        g.renderItem(heldStack, cx - 8, cy - 12);
        g.drawCenteredString(this.font, "MODOS", cx, cy + 10, 0xFFE8C872);

        g.drawCenteredString(this.font, heldStack.getHoverName().getString() + " — Clique ou pressione [1-" + n + "] | [ESC] Fechar",
                cx, cy + radius + 34, 0xFF5CE6FF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hoveredIdx >= 0 && hoveredIdx < slices.size()) {
            applySelection(slices.get(hoveredIdx));
            return true;
        }
        onClose();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= 49 && keyCode <= 57) { // Keys 1..9
            int idx = keyCode - 49;
            if (idx < slices.size()) {
                applySelection(slices.get(idx));
                return true;
            }
        }
        if (keyCode == 256 || keyCode == 342) { // ESC or Left Alt closes cleanly
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applySelection(Slice s) {
        com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
        com.palimpsest.client.weapon.FirstPersonWeaponState.triggerModeSwitchPulse();
        PacketDistributor.sendToServer(new QuestActionPayload(4, s.value()));
        onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
