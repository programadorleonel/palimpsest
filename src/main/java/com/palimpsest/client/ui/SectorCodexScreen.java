package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Custom Brutalist 18-Biome Multi-Floor Voronoi Radar, Bestiary & Render Distance Controller (Hotkey: M).
 * Zero double-blur + fully responsive Voronoi map & Bestiary layout that never collides with buttons!
 */
public class SectorCodexScreen extends PalimpsestScreenBase {

    private int subTab = 0; // 0 = 18-Biome Multi-Floor Radar, 1 = Bestiary & BLAME! Guide
    private int selectedSector = 0;
    private int selectedFloorIdx = 0;
    private int selectedMob = 0;

    private static final String[][] BESTIARY = {
            {"SETOR HOLOGRÁFICO (+704m)", "Pisos Reais vs. Pisos Ilusórios Falsos!",
                    "Bioma suspenso na Alta Rede! Metade dos pisos holográficos são sólidos e metade são ilusões sem colisão — observe as faíscas ou use o SCANNER DE GENE DE REDE para detectar pisos falsos!"},
            {"SETOR INFECTADO (-704m)", "Anomalia Corrompida — Fusão de Todos os Biomas",
                    "Uma infecção de Silício fundiu fragmentos caóticos dos outros biomas com blocos bugados, cistos pulsantes, buracos de glitch e Cápsulas de Assimilação."},
            {"SNIPER GRAVITACIONAL", "Super-Arma BLAME! (Alcance > 1km + Zoom 6x!)",
                    "Dispara um feixe gravitacional ultra-penetrante a mais de 1 quilômetro atravessando paredes e hordas inteiras. Pressione [V] para Mira Telescópica 6x e [ALT] para alternar modos!"},
            {"CINTO GRAVITACIONAL", "Locomoção Multi-Andar + 100% Anti-Queda",
                    "Fica sempre fixo no seu inventário (não cai ao morrer!). Cancela 100% do dano de queda passivamente. Clique Direito sobe andares, Shift+Clique desce andares, [ALT] altera o alcance!"},
            {"TECNOLOGIAS BLAME!", "Fornalha Toha, Download Salvaguarda, Zero-G & EMP",
                    "Inclui Fornalha Gravitacional da Toha Heavy Industries (recarrega armas a 100%), Cristal de Download da Salvaguarda, Corredores Zero-G, Implante de Killy, Projetor de Cibo e Granada EMP!"},
            {"EXARCA SALVAGUARDA", "Chefe Biomecânico IK (6 pernas escaladoras)",
                    "Suas 6 pernas se fixam em paredes via Cinemática Inversa. Mire no NÚCLEO EXPOSTO durante a sobrecarga para 2.5x de dano crítico!"},
            {"CONSTRUTOR DE CAMINHOS", "Autômato Construtor de Pontes & Escadas",
                    "Constrói pontes, escadas ascendentes/descendentes e pilares reais sobre o abismo. Use o Farol Esquemático para invocar um sob demanda!"},
            {"ECOSSISTEMA (73 MOBS)", "Fauna, Hostis, NPCs e 4 Robôs Colossais 3D",
                    "Inclui 4 Robôs Colossais articulados, criaturas exclusivas de cada bioma, esquadrões da Salvaguarda e Seres de Silício nos 18 setores."}
    };

    public SectorCodexScreen() {
        super(Component.literal("PALIMPSEST // RADAR 18 BIOMAS & MULTI-ANDAR"));
    }

    private int panelW() { return Math.min(462, this.width - 12); }
    private int panelH() { return Math.min(272, this.height - 12); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }
    private int gridW() { return Math.min(202, Math.max(170, (int) (panelW() * 0.44))); }
    private int bestiaryListW() { return Math.min(180, Math.max(142, (int) (panelW() * 0.40))); }

    @Override
    protected void init() {
        super.init();
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        // Top nav row (proportional)
        int[] nw = distributeWidths(panelW - 32, 3, 0.19, 0.23, 0.20, 0.21, 0.17);
        int nx = left + 6;
        this.addRenderableWidget(Button.builder(Component.literal("MISSÕES"), b -> Minecraft.getInstance().setScreen(new PalimpsestQuestScreen()))
                .bounds(nx, top + 6, nw[0], 17).build());
        nx += nw[0] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("TELEPORTE 18"), b -> Minecraft.getInstance().setScreen(new SectorTeleportScreen()))
                .bounds(nx, top + 6, nw[1], 17).build());
        nx += nw[1] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("◆ RADAR"), b -> {})
                .bounds(nx, top + 6, nw[2], 17).build()).active = false;
        nx += nw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("SINTETIZ."), b -> Minecraft.getInstance().setScreen(new SynthesizerScreen()))
                .bounds(nx, top + 6, nw[3], 17).build());
        nx += nw[3] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE"), b -> Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(nx, top + 6, nw[4], 17).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 6, 16, 17).build());

        // Sub-tab row (proportional)
        int curRD = Minecraft.getInstance().options.renderDistance().get();
        int[] sw = distributeWidths(panelW - 16, 4, 0.34, 0.34, 0.32);
        int sx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("RADAR 18 BIOMAS"), b -> { subTab = 0; rebuildWidgets(); })
                .bounds(sx, top + 27, sw[0], 16).build()).active = (subTab != 0);
        sx += sw[0] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("GUIA BLAME! & MOBS"), b -> { subTab = 1; rebuildWidgets(); })
                .bounds(sx, top + 27, sw[1], 16).build()).active = (subTab != 1);
        sx += sw[1] + 4;
        this.addRenderableWidget(Button.builder(Component.literal("Chunks: " + curRD + " (+16)"), b -> {
            int cur = Minecraft.getInstance().options.renderDistance().get();
            int next = (cur >= 128) ? 16 : Math.min(128, cur + 16);
            Minecraft.getInstance().options.renderDistance().set(next);
            Minecraft.getInstance().options.save();
            rebuildWidgets();
        }).bounds(sx, top + 27, sw[2], 16).build());

        if (subTab == 0) {
            PalimpsestNoise.SectorType[] all = PalimpsestNoise.SectorType.values();
            int gw = gridW();
            int colW = (gw - 4) / 2;
            int rowStep = Math.max(14, (panelH - 53) / 9);
            int btnH = Math.max(13, rowStep - 2);
            int maxChars = Math.max(8, (colW - 16) / 6);
            for (int i = 0; i < all.length; i++) {
                final int sid = i;
                int col = i / 9;
                int row = i % 9;
                PalimpsestNoise.SectorType st = all[i];
                boolean visited = (ClientPalimpsestState.visitedSectorsMask & (1 << Math.min(30, i))) != 0;
                String base = st.displayTitle.split("—")[0].replace("SETOR ", "").trim();
                if (base.length() > maxChars) base = base.substring(0, maxChars);
                String label = (sid == selectedSector ? "▶ " : (visited ? "● " : "○ ")) + base;
                Button btn = Button.builder(Component.literal(label), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                    selectedSector = sid;
                    rebuildWidgets();
                }).bounds(left + 8 + col * (colW + 4), top + 47 + row * rowStep, colW, btnH).build();
                btn.active = (sid != selectedSector);
                this.addRenderableWidget(btn);
            }

            int rx = left + 8 + gw + 10;
            int rw = (left + panelW - 8) - rx;
            int btn2Y = top + panelH - 25;
            int btn1Y = btn2Y - 21;

            String floorName = SectorTranslocatorItem.FLOOR_LABELS[selectedFloorIdx];
            this.addRenderableWidget(Button.builder(Component.literal("↕ " + floorName), b -> {
                selectedFloorIdx = (selectedFloorIdx + 1) % SectorTranslocatorItem.FLOOR_PRESETS.length;
                rebuildWidgets();
            }).bounds(rx, btn1Y, rw, 18).build());

            this.addRenderableWidget(Button.builder(Component.literal("⚡ TRANSLOCAR P/ BIOMA & ANDAR"), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                int packed = (selectedFloorIdx << 8) | (selectedSector & 0xFF);
                PacketDistributor.sendToServer(new QuestActionPayload(2, packed));
                onClose();
            }).bounds(rx, btn2Y, rw, 18).build());
        } else {
            int lw = bestiaryListW();
            int rowStep = Math.max(18, (panelH - 54) / BESTIARY.length);
            int btnH = Math.max(15, rowStep - 3);
            for (int i = 0; i < BESTIARY.length; i++) {
                final int mid = i;
                Button btn = Button.builder(Component.literal(BESTIARY[i][0]), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                    selectedMob = mid;
                    rebuildWidgets();
                }).bounds(left + 8, top + 48 + i * rowStep, lw, btnH).build();
                btn.active = (mid != selectedMob);
                this.addRenderableWidget(btn);
            }
        }
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, panelW, panelH, 0xF0080A0E, 0xFFC8A96E, 0xFFC8A96E, 0xFF5CE6FF, 0xFF1A1C1F);
        g.fill(left + 6, top + 25, left + panelW - 6, top + 26, 0xFF28303B);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelW = panelW();
        int panelH = panelH();
        int left = panelLeft();
        int top = panelTop();

        if (subTab == 0 && Minecraft.getInstance().player != null) {
            int gw = gridW();
            int mapX = left + 8 + gw + 10;
            int mapW = (left + panelW - 8) - mapX;
            int btn1Y = top + panelH - 46;
            int textY2 = btn1Y - 12;
            int textY1 = textY2 - 11;
            int mapY = top + 49;
            int mapH = Math.max(54, (textY1 - 6) - mapY);

            g.fill(mapX - 2, mapY - 2, mapX + mapW + 2, mapY + mapH + 2, 0xFF1A1E26);

            int px = Minecraft.getInstance().player.getBlockX();
            int pz = Minecraft.getInstance().player.getBlockZ();
            int step = 6;
            int scaleBlocksPerPx = 22;

            for (int gy = 0; gy < mapH; gy += step) {
                for (int gx = 0; gx < mapW; gx += step) {
                    int wx = px + (gx - mapW / 2) * scaleBlocksPerPx;
                    int wz = pz + (gy - mapH / 2) * scaleBlocksPerPx;
                    PalimpsestNoise.SectorType st = PalimpsestNoise.sampleSector(wx, wz).primary();
                    int col = switch (st) {
                        case CLASSICAL_RUINS -> 0xFF9C9074;
                        case GOTHIC_VICTORIAN -> 0xFF7D5A36;
                        case AQUATIC_AQUEDUCTS -> 0xFF28727D;
                        case VERTICAL_ELEVATORS -> 0xFF3A5268;
                        case LABYRINTH_STAIRS -> 0xFF5E3F78;
                        case ABYSSAL_VOID -> 0xFF201018;
                        case MEGADECK_EXPANSE -> 0xFF2E6B8A;
                        case MONOLITH_FIELD -> 0xFF8C929C;
                        case CONDUIT_JUNGLE -> 0xFF7A4834;
                        case TECTONIC_FISSURE -> 0xFF5A564E;
                        case SERVICE_SHAFTS -> 0xFF344842;
                        case HOLOGRAPHIC_SECTOR -> 0xFF26B8D4;
                        case CORRUPTED_INFECTION -> 0xFF9E2068;
                        case CYBER_MEGACITY -> 0xFF1F2D42;
                        case IVORY_CITADEL -> 0xFFE2DDD2;
                        case BLACK_HORIZON -> 0xFF0A0A0E;
                        case OBSIDIAN_EXPANSE -> 0xFF14161C;
                        default -> 0xFF4C525C;
                    };
                    if (st.id == selectedSector) col = (col & 0x00FFFFFF) | 0xFF000000;
                    g.fill(mapX + gx, mapY + gy, Math.min(mapX + mapW, mapX + gx + step), Math.min(mapY + mapH, mapY + gy + step), col);
                }
            }
            int cx = mapX + mapW / 2;
            int cy = mapY + mapH / 2;
            g.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFF5CE6FF);
            g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);

            PalimpsestNoise.SectorType sel = PalimpsestNoise.SectorType.byId(selectedSector);
            long trueY = ClientPalimpsestState.activeEpoch * PalimpsestChunkGenerator.EPOCH_SPAN + Minecraft.getInstance().player.getBlockY();
            drawClippedString(g, sel.displayTitle.split("—")[0].trim() + " (Y=" + sel.defaultArrivalY + "m)", mapX, textY1, mapW, 0xFFE8C872, true);
            drawClippedString(g, "Sua pos: X=" + px + " Y=" + trueY + " Z=" + pz, mapX, textY2, mapW, 0xFFB0B4BE, false);
        } else if (subTab == 1) {
            int lw = bestiaryListW();
            int divX = left + 8 + lw + 5;
            g.fill(divX, top + 47, divX + 1, top + panelH - 8, 0x44C8A96E);
            int rx = divX + 6;
            int rw = (left + panelW - 8) - rx;
            String[] entry = BESTIARY[selectedMob];
            drawClippedString(g, entry[0], rx, top + 50, rw, 0xFFE8C872, true);
            drawClippedString(g, entry[1], rx, top + 62, rw, 0xFF5CE6FF, false);
            g.fill(rx, top + 74, rx + rw, top + 75, 0xFF2A323E);
            drawWrappedClipped(g, entry[2], rx, top + 81, rw, top + panelH - 10, 10, 0xFFE2E0D8);
        }
    }
}
