package com.palimpsest.client.ui;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.client.ClientPalimpsestState;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.network.QuestActionPayload;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * v1.1.6 Visual Sector Teleportation GUI showing ALL 18 BLAME! Biomes simultaneously in a responsive
 * 2-column x 9-row grid with razor-sharp previews (zero double-blur!), danger rating, atmosphere,
 * material info, vertical floor selector, and direct warp to Safe Zone or Boss Arena!
 */
public class SectorTeleportScreen extends PalimpsestScreenBase {

    private int selectedSector = 0;
    private int selectedFloorIdx = 0;

    public SectorTeleportScreen() {
        super(Component.literal("PALIMPSEST // INTERFACE VISUAL DE TELEPORTE (18 BIOMAS)"));
    }

    private int panelW() { return Math.min(472, this.width - 8); }
    private int panelH() { return Math.min(258, this.height - 8); }
    private int panelLeft() { return (this.width - panelW()) / 2; }
    private int panelTop() { return (this.height - panelH()) / 2; }

    @Override
    protected void init() {
        super.init();
        int pw = panelW();
        int ph = panelH();
        int left = panelLeft();
        int top = panelTop();

        // Compact Proportional Top Navigation Header
        int navY = top + 5;
        int[] nw = distributeWidths(pw - 30, 3, 0.17, 0.27, 0.19, 0.21, 0.16);
        int nx = left + 6;
        this.addRenderableWidget(Button.builder(Component.literal("MISSÕES"), b -> Minecraft.getInstance().setScreen(new PalimpsestQuestScreen()))
                .bounds(nx, navY, nw[0], 16).build());
        nx += nw[0] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("◆ TELEPORTE (18)"), b -> {})
                .bounds(nx, navY, nw[1], 16).build()).active = false;
        nx += nw[1] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("RADAR"), b -> Minecraft.getInstance().setScreen(new SectorCodexScreen()))
                .bounds(nx, navY, nw[2], 16).build());
        nx += nw[2] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("SINTETIZ."), b -> Minecraft.getInstance().setScreen(new SynthesizerScreen()))
                .bounds(nx, navY, nw[3], 16).build());
        nx += nw[3] + 3;
        this.addRenderableWidget(Button.builder(Component.literal("CÓDICE"), b -> Minecraft.getInstance().setScreen(new BlameCodexScreen(0, 0)))
                .bounds(nx, navY, nw[4], 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + pw - 22, navY, 16, 16).build());

        // Left ALL-18-BIOMES Responsive 2-Column x 9-Row Grid
        PalimpsestNoise.SectorType[] all = PalimpsestNoise.SectorType.values();
        int gridTop = top + 26;
        int gridAvailH = Math.max(126, ph - 32);
        int rowStep = Math.max(14, gridAvailH / 9);
        int btnH = Math.max(13, rowStep - 2);

        int gridTotalW = Math.min(224, Math.max(182, (int) (pw * 0.49)));
        int colGap = 4;
        int colW = (gridTotalW - colGap) / 2;
        int maxChars = Math.max(9, (colW - 18) / 6);

        for (int i = 0; i < all.length; i++) {
            final int sid = i;
            int col = i / 9;
            int row = i % 9;
            PalimpsestNoise.SectorType st = all[i];
            boolean visited = (ClientPalimpsestState.visitedSectorsMask & (1 << Math.min(30, i))) != 0;
            String shortName = compactSectorName(st, maxChars);
            String prefix = (sid == selectedSector) ? "▶" : (visited ? "●" : "○");
            String label = prefix + " " + shortName;

            int bx = left + 6 + col * (colW + colGap);
            int by = gridTop + row * rowStep;
            Button btn = Button.builder(Component.literal(label), b -> {
                com.palimpsest.client.audio.PalimpsestUiAudio.playClick();
                selectedSector = sid;
                rebuildWidgets();
            }).bounds(bx, by, colW, btnH).build();
            if (sid == selectedSector) btn.active = false;
            this.addRenderableWidget(btn);
        }

        // Right Side: Floor Selector + Direct Safe Zone / Boss Arena Warp Buttons
        int rx = left + 6 + gridTotalW + 8;
        int rw = Math.max(120, (left + pw - 6) - rx);

        int warpBtnH = Math.max(16, Math.min(19, ph / 14));
        int gap = 3;
        int yBoss = top + ph - 6 - warpBtnH;
        int ySafe = yBoss - gap - warpBtnH;
        int yFloor = ySafe - gap - (warpBtnH - 1);

        boolean hasTrans = clientHasTranslocator();
        String floorTxt = hasTrans ? ("↕ " + SectorTranslocatorItem.FLOOR_LABELS[selectedFloorIdx])
                : "◈ MINHAS BASES (" + com.palimpsest.worldgen.SafeZoneRegistry.getPlayerSafeZoneEntries().size() + ")";
        this.addRenderableWidget(Button.builder(Component.literal(floorTxt), b -> {
            if (hasTrans) {
                selectedFloorIdx = (selectedFloorIdx + 1) % SectorTranslocatorItem.FLOOR_PRESETS.length;
                rebuildWidgets();
            } else {
                Minecraft.getInstance().setScreen(new SectorCodexScreen(0));
            }
        }).bounds(rx, yFloor, rw, warpBtnH - 1).build());

        this.addRenderableWidget(Button.builder(Component.literal("◈ TELEPORTAR P/ ZONA SEGURA"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
            int packed = (selectedFloorIdx << 8) | (selectedSector & 0xFF);
            PacketDistributor.sendToServer(new QuestActionPayload(7, packed));
            onClose();
        }).bounds(rx, ySafe, rw, warpBtnH).build());

        Button bossBtn = Button.builder(Component.literal(hasTrans ? "⚔ TELEPORTAR P/ ARENA CHEFE" : "🔒 ARENA (Requer Translocalizador)"), b -> {
            com.palimpsest.client.audio.PalimpsestUiAudio.playConfirm();
            int packed = (selectedFloorIdx << 8) | (selectedSector & 0xFF);
            PacketDistributor.sendToServer(new QuestActionPayload(2, packed));
            onClose();
        }).bounds(rx, yBoss, rw, warpBtnH).build();
        bossBtn.active = hasTrans;
        this.addRenderableWidget(bossBtn);
    }

    private static boolean clientHasTranslocator() {
        var p = Minecraft.getInstance().player;
        if (p == null) return false;
        if (p.getAbilities().instabuild) return true;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (p.getInventory().getItem(i).is(com.palimpsest.item.ModItems.SECTOR_TRANSLOCATOR.get())) return true;
        }
        return false;
    }

    private static String compactSectorName(PalimpsestNoise.SectorType st, int maxChars) {
        String s = switch (st) {
            case BRUTALIST_INDUSTRIAL -> "Brutalista";
            case CLASSICAL_RUINS -> "Clássico";
            case GOTHIC_VICTORIAN -> "Vitoriano";
            case AQUATIC_AQUEDUCTS -> "Aquedutos";
            case VERTICAL_ELEVATORS -> "Elevadores";
            case LABYRINTH_STAIRS -> "Labirinto";
            case ABYSSAL_VOID -> "Abissal";
            case MEGADECK_EXPANSE -> "Megadeck";
            case MONOLITH_FIELD -> "Monólitos";
            case CONDUIT_JUNGLE -> "Tubulações";
            case TECTONIC_FISSURE -> "Fenda Rocha";
            case SERVICE_SHAFTS -> "Poços Serv.";
            case HOLOGRAPHIC_SECTOR -> "Holográfico";
            case CORRUPTED_INFECTION -> "Infectado";
            case CYBER_MEGACITY -> "Metrópole";
            case IVORY_CITADEL -> "Alabastro";
            case BLACK_HORIZON -> "Horiz. Negro";
            case OBSIDIAN_EXPANSE -> "Plan. Vazio";
        };
        return (s.length() > maxChars) ? s.substring(0, Math.max(4, maxChars - 1)) + "…" : s;
    }

    @Override
    protected void renderPanelBackground(GuiGraphics g) {
        int pw = panelW();
        int ph = panelH();
        int left = panelLeft();
        int top = panelTop();
        drawPanelFrame(g, left, top, pw, ph, 0xF007090E, 0xFFC8A96E, 0xFFC8A96E, 0xFF5CE6FF, 0xFF1A1C1F);
        g.fill(left + 6, top + 23, left + pw - 6, top + 24, 0xFF28303B);
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int pw = panelW();
        int ph = panelH();
        int left = panelLeft();
        int top = panelTop();

        int gridTotalW = Math.min(224, Math.max(182, (int) (pw * 0.49)));
        int rx = left + 6 + gridTotalW + 8;
        int rw = Math.max(120, (left + pw - 6) - rx);
        int warpBtnH = Math.max(16, Math.min(19, ph / 14));
        int buttonsTop = top + ph - 6 - (warpBtnH * 3 + 5);

        PalimpsestNoise.SectorType sel = PalimpsestNoise.SectorType.byId(selectedSector);

        // Artistic Sector Preview Thumbnail (crisp, never blurred!)
        int previewAreaH = Math.max(52, buttonsTop - (top + 27) - 50);
        int thumbH = Math.max(46, Math.min(92, previewAreaH));
        int thumbW = Math.min(rw - 4, (int) Math.round(thumbH * 16.0 / 9.0));
        int tx = rx + (rw - thumbW) / 2;
        int ty = top + 27;

        g.fill(tx - 2, ty - 2, tx + thumbW + 2, ty + thumbH + 2, 0xFFC8A96E);
        ResourceLocation previewTex = ResourceLocation.fromNamespaceAndPath(
                PalimpsestMod.MOD_ID, "textures/gui/sectors/" + sel.key + ".png");
        g.blit(previewTex, tx, ty, 0, 0, thumbW, thumbH, thumbW, thumbH);

        // Overlay badge showing Biome Index & Danger Rating Stars
        String stars = "★".repeat(sel.dangerTier) + "☆".repeat(Math.max(0, 6 - sel.dangerTier));
        String badge = "#" + (sel.id + 1) + "/18  " + stars;
        int bw = Math.min(thumbW - 4, this.font.width(badge) + 8);
        g.fill(tx + 3, ty + 3, tx + 3 + bw, ty + 15, 0xCC06080C);
        drawClippedString(g, badge, tx + 6, ty + 5, bw - 4, sel.dangerTier >= 5 ? 0xFFFF4455 : 0xFFE8C872, true);

        // Sector Details cleanly clipped & wrapped strictly above warp buttons
        int dy = ty + thumbH + 5;
        int maxTextY = buttonsTop - 4;
        String titleShort = sel.displayTitle.split("—")[0].trim();
        drawClippedString(g, titleShort, rx, dy, rw, 0xFFE8C872, true);
        dy += 10;
        if (dy + 9 <= maxTextY) {
            drawClippedString(g, "Y=" + sel.defaultArrivalY + "m | " + sel.materialLabel, rx, dy, rw, 0xFF72FFAA, false);
            dy += 10;
        }
        drawWrappedClipped(g, climateLabel(sel), rx, dy, rw, maxTextY, 9, 0xFFB8BCC6);
    }

    private static String climateLabel(PalimpsestNoise.SectorType s) {
        return switch (s) {
            case MEGADECK_EXPANSE -> "Tempestades de Raios Reais & Arcos de Alta Tensão";
            case IVORY_CITADEL -> "Cânion Alabastro Luminoso & Correntes de Vapor";
            case CYBER_MEGACITY -> "Átrio Neon Escuro & Chuva Estática Elétrica";
            case BLACK_HORIZON -> "Céu Negro Absoluto, Crosta Rachada & Pilar Colossal";
            case OBSIDIAN_EXPANSE -> "Vazio Negro Infinito, Torre Solitária & Mega-Túneis";
            case HOLOGRAPHIC_SECTOR -> "Pisos Holográficos Reais vs. Ilusões Sem Colisão";
            case CORRUPTED_INFECTION -> "Esporos Corrompidos, Glitches & Fusão de Biomas";
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> "Vapor Hidráulico Pressurizado & Condensado";
            case TECTONIC_FISSURE -> "Fenda Sísmica, Brasas Tectônicas & Viadutos";
            case VERTICAL_ELEVATORS -> "Correntes de Ar Ascendentes & Poços de Elevador";
            case LABYRINTH_STAIRS -> "Gravidade Instável & Glifos Não-Euclidianos";
            case CLASSICAL_RUINS -> "Poeira Dourada & Templos de Mármore Clássico";
            case GOTHIC_VICTORIAN -> "Catedral a Vapor, Engrenagens & Exaustores";
            case MONOLITH_FIELD -> "Monólitos Deslocados & Poeira dos Construtores";
            case SERVICE_SHAFTS -> "Dutos Apertados, Goteiras & Pescadores Elétricos";
            case ABYSSAL_VOID -> "Vazio Abissal Profundo & Citadelas Flutuantes";
            default -> "Maquinário Brutalista, Faíscas & Penumbra Industrial";
        };
    }
}
