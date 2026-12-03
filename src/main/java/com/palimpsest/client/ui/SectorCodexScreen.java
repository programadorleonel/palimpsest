package com.palimpsest.client.ui;

import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.item.ModItems;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * v1.3.0 Interactive 3D Holographic Megastructure & Safe Zone Base Map + 18-Biome Voronoi Radar + Bestiary (Hotkey: M or Holo Map Table).
 *  - Sub-tab 0: MAPA 3D & BASES — Rotatable 3D wireframe strata projection displaying Player Position, Origin Safe Dome,
 *               nearby Boss Arenas, and ALL Player-Built Safe Zones with 3D cylinders, radius rings, altitude stems & 1-click warp!
 *  - Sub-tab 1: RADAR 18 BIOMAS — 2D Voronoi Sector Radar with live Safe Zone pins & Render Distance control.
 *  - Sub-tab 2: GUIA BLAME! & MOBS — Tactical Bestiary & Base/Drill Progression Guide.
 */
public class SectorCodexScreen extends PalimpsestScreenBase {

    private int subTab; // 0 = 3D Map & Bases, 1 = 18-Biome Voronoi Radar, 2 = Bestiary
    private int selectedSector = 0;
    private int selectedFloorIdx = 0;
    private int selectedMob = 0;
    private int selectedBaseIdx = 0;
    private float yawDeg = 35.0F;
    private float zoom = 1.0F;
    private boolean dragging3D = false;

    private static final String[][] BESTIARY = {
            {"ZONAS SEGURAS & MAPA 3D", "Crie, Expanda e Demarque Suas Próprias Bases!",
                    "Fabrique o Gerador de Domo Seguro Portátil e coloque-o em qualquer andar para criar uma Zona Segura demarcada com anel laser 3D. Use Núcleo Quântico para expandir o raio (14m→20m→28m), Shift+Dir para renomear e Postes Demarcadores para sinalizar limites. Todas aparecem neste Mapa 3D [M] e no HUD!"},
            {"5 BRITADEIRAS EVOLUTIVAS", "Do Início do Jogo (Sucata) até Escavadora 5×5!",
                    "Evolua sua perfuração na Bancada 3×3: Mk-I Pneumática (Sucata, 1×1) → Mk-II Hidráulica (Latão, 1×2 Túnel) → Mk-III Plasma (3×3) → Mk-IV Rompedor Sônico (3×3 + bônus em veios) → Mk-V Escavadora Gravitacional (5×5 + Imã de coleta). Shift+Dir alterna o modo!"},
            {"5 BAÚS TECNOLÓGICOS", "Tamanhos, Formatos e Capacidades Progressivas!",
                    "Organize sua base com 5 formatos exclusivos: Caixa de Sucata (18 slots), Cofre de Latão (27 slots), Armário Vertical de Aço (36 slots), Cofre Toha Heavy blindado (45 slots) e Câmara Quântica (54 slots em 1 bloco!). Todos compatíveis com Funis."},
            {"TRANSLOCALIZADOR & ATOS", "Farol de Zona Segura no Início → Essencial no Ato III",
                    "No início, viaje entre Zonas Seguras e suas Bases usando os Faróis das Zonas Seguras. Ao completar o Ato I→II (ou fabricá-lo na Bancada 3×3), você obtém o Translocalizador Setorial — essencial para saltar direto a Arenas e calibrar o Ato III no Domínio do Silício!"},
            {"SETOR HOLOGRÁFICO (+704m)", "Pisos Reais vs. Pisos Ilusórios Falsos!",
                    "Bioma suspenso na Alta Rede! Metade dos pisos holográficos são sólidos e metade são ilusões sem colisão — observe as faíscas ou use o SCANNER DE GENE DE REDE para detectar pisos falsos!"},
            {"SETOR INFECTADO (-704m)", "Anomalia Corrompida — Fusão de Todos os Biomas",
                    "Uma infecção de Silício fundiu fragmentos caóticos dos outros biomas com blocos bugados, cistos pulsantes, buracos de glitch e Cápsulas de Assimilação."},
            {"EXARCA SALVAGUARDA", "Chefe Biomecânico IK (6 pernas escaladoras)",
                    "Suas 6 pernas se fixam em paredes via Cinemática Inversa. Mire no NÚCLEO EXPOSTO durante a sobrecarga para 2.5x de dano crítico!"},
            {"ECOSSISTEMA (73 MOBS)", "Fauna, Hostis, Guerra de Facções & 4 Colossos 3D",
                    "Inclui 4 Robôs Colossais articulados, Salvaguarda vs. Silício em combate vivo, Construtores soldando brechas e ciclos elétricos de Surto e Apagão."}
    };

    public SectorCodexScreen() {
        this(0);
    }

    public SectorCodexScreen(int initialSubTab) {
        super(Component.literal("PALIMPSEST // MAPA 3D, BASES & RADAR"));
        this.subTab = Math.max(0, Math.min(2, initialSubTab));
    }

    private int panelW() { return Math.min(468, this.width - 10); }
    private int panelH() { return Math.min(274, this.height - 10); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }
    private int gridW() { return Math.min(200, Math.max(166, (int) (panelW() * 0.43))); }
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
        this.addRenderableWidget(Button.builder(Component.literal("◆ MAPA 3D"), b -> {})
                .bounds(nx, top + 6, nw[2], 17).build()).active = false;
        nx += nw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("SINTETIZ."), b -> Minecraft.getInstance().setScreen(new SynthesizerScreen()))
                .bounds(nx, top + 6, nw[3], 17).build());
        nx += nw[3] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE"), b -> Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(nx, top + 6, nw[4], 17).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + panelW - 22, top + 6, 16, 17).build());

        // Sub-tab row (4 controls)
        int curRD = Minecraft.getInstance().options.renderDistance().get();
        int[] sw = distributeWidths(panelW - 16, 3, 0.27, 0.27, 0.23, 0.23);
        int sx = left + 8;
        this.addRenderableWidget(Button.builder(Component.literal("MAPA 3D & BASES"), b -> { subTab = 0; rebuildWidgets(); })
                .bounds(sx, top + 27, sw[0], 16).build()).active = (subTab != 0);
        sx += sw[0] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("RADAR 18 BIOMAS"), b -> { subTab = 1; rebuildWidgets(); })
                .bounds(sx, top + 27, sw[1], 16).build()).active = (subTab != 1);
        sx += sw[1] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("GUIA & DICAS"), b -> { subTab = 2; rebuildWidgets(); })
                .bounds(sx, top + 27, sw[2], 16).build()).active = (subTab != 2);
        sx += sw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("Chunks:" + curRD), b -> {
            int cur = Minecraft.getInstance().options.renderDistance().get();
            int next = (cur >= 128) ? 16 : Math.min(128, cur + 16);
            Minecraft.getInstance().options.renderDistance().set(next);
            Minecraft.getInstance().options.save();
            rebuildWidgets();
        }).bounds(sx, top + 27, sw[3], 16).build());

        if (subTab == 0) {
            // Left Sidebar: Player-Created Safe Zones List + Warp to Selected Base + 3D Camera Controls
            int lw = Math.min(168, Math.max(138, (int) (panelW * 0.36)));
            List<SafeZoneRegistry.PlayerSafeZone> zones = SafeZoneRegistry.getPlayerSafeZoneEntries();
            if (selectedBaseIdx >= zones.size()) selectedBaseIdx = Math.max(0, zones.size() - 1);

            int maxVisible = Math.min(zones.size(), 6);
            for (int i = 0; i < maxVisible; i++) {
                final int zi = i;
                var z = zones.get(i);
                String prefix = (zi == selectedBaseIdx) ? "▶ " : "◈ ";
                Button btn = Button.builder(Component.literal(prefix + z.name() + " (R" + z.radius() + ")"), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                    selectedBaseIdx = zi;
                    rebuildWidgets();
                }).bounds(left + 8, top + 60 + i * 20, lw, 18).build();
                btn.active = (zi != selectedBaseIdx);
                this.addRenderableWidget(btn);
            }

            // Bottom-left action: Teleport to selected Base (or Origin Spawn Safe Dome!)
            int actY = top + panelH - 25;
            if (!zones.isEmpty()) {
                this.addRenderableWidget(Button.builder(Component.literal("⚡ TELEPORTAR P/ BASE"), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                    PacketDistributor.sendToServer(new QuestActionPayload(13, selectedBaseIdx));
                    onClose();
                }).bounds(left + 8, actY, lw, 18).build());
            } else {
                this.addRenderableWidget(Button.builder(Component.literal("◈ IR P/ DOMO INICIAL"), b -> {
                    com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                    PacketDistributor.sendToServer(new QuestActionPayload(1, 0));
                    onClose();
                }).bounds(left + 8, actY, lw, 18).build());
            }

            // Bottom-right 3D Hologram Camera Controls (Rotate Left / Right / Zoom)
            int rx = left + 8 + lw + 8;
            int rw = (left + panelW - 8) - rx;
            int[] cw = distributeWidths(rw, 4, 0.30, 0.30, 0.40);
            this.addRenderableWidget(Button.builder(Component.literal("⟲ GIRAR"), b -> yawDeg = (yawDeg - 25.0F) % 360.0F)
                    .bounds(rx, actY, cw[0], 18).build());
            this.addRenderableWidget(Button.builder(Component.literal("⟳ GIRAR"), b -> yawDeg = (yawDeg + 25.0F) % 360.0F)
                    .bounds(rx + cw[0] + 4, actY, cw[1], 18).build());
            this.addRenderableWidget(Button.builder(Component.literal("ZOOM: " + (zoom < 0.8F ? "AMPLO" : (zoom > 1.3F ? "PERTO" : "MÉDIO"))), b -> {
                zoom = (zoom < 0.8F) ? 1.0F : (zoom < 1.3F ? 1.6F : 0.55F);
                rebuildWidgets();
            }).bounds(rx + cw[0] + cw[1] + 8, actY, cw[2], 18).build());
        } else if (subTab == 1) {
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

            boolean hasTrans = clientHasTranslocator();
            String warpLbl = hasTrans ? "⚡ TRANSLOCAR P/ BIOMA" : "◈ IR P/ SAFE DO BIOMA";
            this.addRenderableWidget(Button.builder(Component.literal(warpLbl), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
                int packed = (selectedFloorIdx << 8) | (selectedSector & 0xFF);
                PacketDistributor.sendToServer(new QuestActionPayload(hasTrans ? 2 : 7, packed));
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

    private static boolean clientHasTranslocator() {
        var p = Minecraft.getInstance().player;
        if (p == null) return false;
        if (p.getAbilities().instabuild) return true;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (p.getInventory().getItem(i).is(ModItems.SECTOR_TRANSLOCATOR.get())) return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (subTab == 0 && button == 0) {
            int lw = Math.min(168, Math.max(138, (int) (panelW() * 0.36)));
            int rx = panelLeft() + 8 + lw + 8;
            if (mouseX >= rx && mouseX <= panelLeft() + panelW() - 8 && mouseY >= panelTop() + 47 && mouseY <= panelTop() + panelH() - 30) {
                dragging3D = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging3D = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging3D && subTab == 0) {
            yawDeg = (yawDeg + (float) dragX * 0.9F) % 360.0F;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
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
        Minecraft mc = Minecraft.getInstance();

        if (subTab == 0 && mc.player != null) {
            render3DMapAndBases(g, mc, left, top, panelW, panelH);
        } else if (subTab == 1 && mc.player != null) {
            render2DVoronoiRadar(g, mc, left, top, panelW, panelH);
        } else if (subTab == 2) {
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

    /** True interactive 3D Isometric Wireframe Strata & Player Safe Zone Map! */
    private void render3DMapAndBases(GuiGraphics g, Minecraft mc, int left, int top, int panelW, int panelH) {
        int lw = Math.min(168, Math.max(138, (int) (panelW * 0.36)));
        List<SafeZoneRegistry.PlayerSafeZone> zones = SafeZoneRegistry.getPlayerSafeZoneEntries();

        drawClippedString(g, "SUAS ZONAS SEGURAS (" + zones.size() + ")", left + 8, top + 48, lw, 0xFF5CE6FF, true);
        if (zones.isEmpty()) {
            drawWrappedClipped(g,
                    "Nenhuma base demarcada ainda! Fabrique o Gerador de Domo Seguro Portátil na Bancada 3×3 e coloque-o para demarcar sua Zona Segura em 3D aqui.",
                    left + 8, top + 64, lw, top + panelH - 34, 10, 0xFFB0B6C2);
        } else if (selectedBaseIdx < zones.size()) {
            var sel = zones.get(selectedBaseIdx);
            int infoY = top + 64 + Math.min(zones.size(), 6) * 20;
            if (infoY + 26 < top + panelH - 28) {
                drawClippedString(g, "Pos: " + sel.pos().getX() + ", " + sel.pos().getY() + ", " + sel.pos().getZ(), left + 8, infoY, lw, 0xFFE8C872, false);
                drawClippedString(g, "Raio: " + sel.radius() + "m | Laser 3D: " + (sel.showPerimeter() ? "ON" : "OFF"), left + 8, infoY + 11, lw, 0xFF56FF9A, false);
            }
        }

        // Right side: 3D Holographic Viewport
        int vx = left + 8 + lw + 8;
        int vy = top + 47;
        int vw = (left + panelW - 8) - vx;
        int vh = (top + panelH - 30) - vy;

        g.fill(vx, vy, vx + vw, vy + vh, 0xEE050A12);
        g.fill(vx, vy, vx + vw, vy + 1, 0xFF285870);
        g.fill(vx, vy + vh - 1, vx + vw, vy + vh, 0xFF285870);
        g.fill(vx, vy, vx + 1, vy + vh, 0xFF285870);
        g.fill(vx + vw - 1, vy, vx + vw, vy + vh, 0xFF285870);

        // Clip inside 3D holographic viewport
        g.enableScissor(vx + 1, vy + 1, vx + vw - 1, vy + vh - 1);

        double cx = vx + vw * 0.5;
        double cy = vy + vh * 0.54;
        double radYaw = Math.toRadians(yawDeg + (dragging3D ? 0.0 : (mc.level.getGameTime() * 0.12)));
        double cosY = Math.cos(radYaw);
        double sinY = Math.sin(radYaw);
        double scaleXZ = (Math.min(vw, vh) * 0.0024) * zoom;
        double scaleY = (vh * 0.0018) * zoom;

        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();

        // Draw 3 stacked 3D Megastructure architectural strata wireframe grids (Lower, Current, Upper)
        int[] strataOffsets = {-80, 0, 80};
        int[] strataCols = {0x33204860, 0x6640A8CC, 0x33706040};
        int gridHalf = 160;
        int gridStep = 40;
        for (int s = 0; s < strataOffsets.length; s++) {
            double sy = strataOffsets[s];
            int col = strataCols[s];
            for (int k = -gridHalf; k <= gridHalf; k += gridStep) {
                draw3DLine(g, cx, cy, cosY, sinY, scaleXZ, scaleY, -gridHalf, sy, k, gridHalf, sy, k, col);
                draw3DLine(g, cx, cy, cosY, sinY, scaleXZ, scaleY, k, sy, -gridHalf, k, sy, gridHalf, col);
            }
        }
        // Vertical Megastructure corner pillars connecting the 3 strata
        for (int sx : new int[]{-gridHalf, gridHalf}) {
            for (int sz : new int[]{-gridHalf, gridHalf}) {
                draw3DLine(g, cx, cy, cosY, sinY, scaleXZ, scaleY, sx, -80, sz, sx, 80, sz, 0x44365264);
            }
        }

        // Plot Origin Spawn Safe Dome (0, 64, 0) in Gold
        plot3DMarker(g, mc, cx, cy, cosY, sinY, scaleXZ, scaleY,
                0.5 - px, 64.0 - py, 0.5 - pz, 24.0, "SPAWN", 0xFFE8C872, false);

        // Plot Active Mission Target in Red-Gold
        plot3DMarker(g, mc, cx, cy, cosY, sinY, scaleXZ, scaleY,
                ClientPalimpsestState.questTargetX - px,
                ClientPalimpsestState.questTargetY - py,
                ClientPalimpsestState.questTargetZ - pz,
                10.0, "MISSÃO", 0xFFFF5555, false);

        // Plot EVERY Player-Built Safe Zone Base as a glowing 3D Cyan Dome Cylinder + Altitude Stem!
        for (int i = 0; i < zones.size(); i++) {
            var z = zones.get(i);
            BlockPos bp = z.pos();
            boolean isSel = (i == selectedBaseIdx);
            plot3DMarker(g, mc, cx, cy, cosY, sinY, scaleXZ, scaleY,
                    bp.getX() + 0.5 - px, bp.getY() - py, bp.getZ() + 0.5 - pz,
                    z.radius(), z.name().toUpperCase(),
                    isSel ? 0xFF56FF9A : 0xFF5CE6FF, isSel);
        }

        // Plot Player Live Position at Center (White + Cyan cross)
        int pcx = (int) Math.round(cx);
        int pcy = (int) Math.round(cy);
        g.fill(pcx - 4, pcy, pcx + 5, pcy + 1, 0xFFFFFFFF);
        g.fill(pcx, pcy - 4, pcx + 1, pcy + 5, 0xFFFFFFFF);
        g.fill(pcx - 2, pcy - 2, pcx + 2, pcy + 2, 0xFF5CE6FF);

        g.disableScissor();

        // Viewport HUD corner legend
        drawClippedString(g, "PROJEÇÃO 3D (arraste p/ girar)", vx + 5, vy + 4, vw - 10, 0xFF5CE6FF, false);
        long trueY = ClientPalimpsestState.activeEpoch * PalimpsestChunkGenerator.EPOCH_SPAN + mc.player.getBlockY();
        drawClippedString(g, "X:" + mc.player.getBlockX() + " Y:" + trueY + " Z:" + mc.player.getBlockZ(),
                vx + 5, vy + vh - 12, vw - 10, 0xFFC8A96E, false);
    }

    private void plot3DMarker(GuiGraphics g, Minecraft mc, double cx, double cy, double cosY, double sinY,
                              double scaleXZ, double scaleY, double dx, double dy, double dz,
                              double radiusBlocks, String label, int col, boolean highlight) {
        // Clamp far markers smoothly to the 3D hologram edge so they stay visible!
        double horiz = Math.hypot(dx, dz);
        double maxR = 175.0 / zoom;
        boolean clamped = false;
        if (horiz > maxR) {
            double k = maxR / horiz;
            dx *= k;
            dz *= k;
            clamped = true;
        }
        double cdy = Math.max(-95.0, Math.min(95.0, dy));

        // Vertical altitude stem from player's plane (y=0) to marker's altitude (cdy)
        draw3DLine(g, cx, cy, cosY, sinY, scaleXZ, scaleY, dx, 0, dz, dx, cdy, dz, (col & 0x00FFFFFF) | 0x88000000);

        // 3D circular Safe Zone boundary ring projected in isometric space!
        double visR = Math.max(6.0, clamped ? 8.0 : radiusBlocks);
        int segs = 12;
        for (int s = 0; s < segs; s++) {
            double a0 = (s / (double) segs) * Math.PI * 2.0;
            double a1 = ((s + 1) / (double) segs) * Math.PI * 2.0;
            draw3DLine(g, cx, cy, cosY, sinY, scaleXZ, scaleY,
                    dx + Math.cos(a0) * visR, cdy, dz + Math.sin(a0) * visR,
                    dx + Math.cos(a1) * visR, cdy, dz + Math.sin(a1) * visR, col);
        }

        int sx = projX(cx, cosY, sinY, scaleXZ, dx, dz);
        int sy = projY(cy, cosY, sinY, scaleXZ, scaleY, dx, cdy, dz);
        int sz = highlight ? 4 : 3;
        g.fill(sx - sz, sy - sz, sx + sz, sy + sz, col);
        g.fill(sx - 1, sy - 1, sx + 1, sy + 1, 0xFFFFFFFF);
        String txt = (clamped ? "» " : "") + label;
        g.drawCenteredString(mc.font, txt, sx, sy - 12, col);
    }

    private static int projX(double cx, double cosY, double sinY, double scaleXZ, double x, double z) {
        double rx = x * cosY - z * sinY;
        return (int) Math.round(cx + rx * scaleXZ);
    }

    private static int projY(double cy, double cosY, double sinY, double scaleXZ, double scaleY, double x, double y, double z) {
        double rz = x * sinY + z * cosY;
        return (int) Math.round(cy + rz * scaleXZ * 0.48 - y * scaleY);
    }

    private static void draw3DLine(GuiGraphics g, double cx, double cy, double cosY, double sinY,
                                   double scaleXZ, double scaleY,
                                   double x0, double y0, double z0, double x1, double y1, double z1, int col) {
        int px0 = projX(cx, cosY, sinY, scaleXZ, x0, z0);
        int py0 = projY(cy, cosY, sinY, scaleXZ, scaleY, x0, y0, z0);
        int px1 = projX(cx, cosY, sinY, scaleXZ, x1, z1);
        int py1 = projY(cy, cosY, sinY, scaleXZ, scaleY, x1, y1, z1);

        int dx = px1 - px0;
        int dy = py1 - py0;
        int steps = Math.max(1, Math.min(80, Math.max(Math.abs(dx), Math.abs(dy)) / 2));
        for (int i = 0; i <= steps; i++) {
            int ix = px0 + (dx * i) / steps;
            int iy = py0 + (dy * i) / steps;
            g.fill(ix, iy, ix + 1, iy + 1, col);
        }
    }

    private void render2DVoronoiRadar(GuiGraphics g, Minecraft mc, int left, int top, int panelW, int panelH) {
        int gw = gridW();
        int mapX = left + 8 + gw + 10;
        int mapW = (left + panelW - 8) - mapX;
        int btn1Y = top + panelH - 46;
        int textY2 = btn1Y - 12;
        int textY1 = textY2 - 11;
        int mapY = top + 49;
        int mapH = Math.max(54, (textY1 - 6) - mapY);

        g.fill(mapX - 2, mapY - 2, mapX + mapW + 2, mapY + mapH + 2, 0xFF1A1E26);

        int px = mc.player.getBlockX();
        int pz = mc.player.getBlockZ();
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

        // Plot Player-Built Safe Zones directly onto the 2D Voronoi Radar!
        for (SafeZoneRegistry.PlayerSafeZone z : SafeZoneRegistry.getPlayerSafeZoneEntries()) {
            int bx = mapX + mapW / 2 + (z.pos().getX() - px) / scaleBlocksPerPx;
            int bz = mapY + mapH / 2 + (z.pos().getZ() - pz) / scaleBlocksPerPx;
            if (bx >= mapX + 3 && bx <= mapX + mapW - 3 && bz >= mapY + 3 && bz <= mapY + mapH - 3) {
                g.fill(bx - 3, bz - 3, bx + 3, bz + 3, 0xFF56FF9A);
                g.fill(bx - 1, bz - 1, bx + 1, bz + 1, 0xFF060608);
            }
        }

        int cx = mapX + mapW / 2;
        int cy = mapY + mapH / 2;
        g.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFF5CE6FF);
        g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);

        PalimpsestNoise.SectorType sel = PalimpsestNoise.SectorType.byId(selectedSector);
        long trueY = ClientPalimpsestState.activeEpoch * PalimpsestChunkGenerator.EPOCH_SPAN + mc.player.getBlockY();
        drawClippedString(g, sel.displayTitle.split("—")[0].trim() + " (Y=" + sel.defaultArrivalY + "m)", mapX, textY1, mapW, 0xFFE8C872, true);
        drawClippedString(g, "Sua pos: X=" + px + " Y=" + trueY + " Z=" + pz, mapX, textY2, mapW, 0xFFB0B4BE, false);
    }
}
