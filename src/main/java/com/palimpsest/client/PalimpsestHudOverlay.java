package com.palimpsest.client;

import com.palimpsest.client.ui.QuestWaypointRenderer;
import com.palimpsest.item.GravitationalBeamEmitterItem;
import com.palimpsest.item.ModItems;
import com.palimpsest.item.SectorTranslocatorItem;
import com.palimpsest.quest.PalimpsestQuests;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/**
 * PALIMPSEST Visual Identity Overlay:
 *  - Exact palette: Void #060608 | Structure #1A1C1F | Rusted Gold #C8A96E | Blood Danger #8B2020
 *  - Opening 2089 Cinematic Intro & Endings A / B Full-Screen Sequences
 *  - Architectural Sector Entry Title Banners
 *  - Diegetic Top-Left Megastructure Telemetry & Weapon/Translocator Readout
 */
public final class PalimpsestHudOverlay {

    private static final int COL_BG = 0xCC060608;
    private static final int COL_STRUCT = 0xFF1A1C1F;
    private static final int COL_GOLD = 0xFFC8A96E;
    private static final int COL_DANGER = 0xFF8B2020;
    private static final int COL_TEXT = 0xFFE2E0D8;

    private PalimpsestHudOverlay() {}

    public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.options.hideGui) return;

        int sw = g.guiWidth();
        int sh = g.guiHeight();

        // 1. Full-screen Cinematic Intro / Ending Sequence
        if (ClientPalimpsestState.introTicks > 0) {
            renderCinematicSequence(g, mc, sw, sh);
            return;
        }

        // 2.5 BLAME! Gravitational Sniper 6x Tactical Scope Overlay when aiming!
        if (com.palimpsest.client.weapon.FirstPersonWeaponState.isGravSniperAiming(player)) {
            renderGravSniperScope(g, mc, player, sw, sh);
        }

        // 2. Architectural Sector Entry Banner
        if (ClientPalimpsestState.bannerTicks > 0) {
            renderSectorBanner(g, mc, sw);
        }

        if (mc.getDebugOverlay().showDebugScreen()) return;

        boolean inPalimpsest = PalimpsestBiomes.isInPalimpsest(mc.level);
        ItemStack held = player.getMainHandItem();
        boolean holdingGbe = held.is(ModItems.GRAVITATIONAL_BEAM_EMITTER.get());
        boolean holdingTrans = held.is(ModItems.SECTOR_TRANSLOCATOR.get());

        if (!inPalimpsest && !holdingGbe && !holdingTrans) return;

        int x = 10;
        int y = 10;

        if (inPalimpsest) {
            PalimpsestNoise.SectorType sector = PalimpsestBiomes.getSectorAt(mc.level, player.blockPosition());
            int alert = ClientPalimpsestState.safeguardAlert;
            int w = 242;
            int h = ClientPalimpsestState.teleportJamTicks > 0 ? 68 : 58;

            g.fill(x - 3, y - 3, x + w, y + h, COL_BG);
            int sideAccent = ClientPalimpsestState.recognizedBearer ? 0xFF56FF9A
                    : (alert >= 70 ? 0xFFFF2E44 : (ClientPalimpsestState.abyssalUnlocked ? COL_GOLD : COL_DANGER));
            g.fill(x - 3, y - 3, x - 1, y + h, sideAccent);
            g.fill(x - 3, y + h - 1, x + w, y + h, COL_STRUCT);

            long trueY = ClientPalimpsestState.activeEpoch * com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN + player.getBlockY();
            long trueBand = Math.floorDiv(trueY, (long) com.palimpsest.worldgen.PalimpsestChunkGenerator.BAND_HEIGHT);
            String bandTag = (trueBand >= 0 ? "+" : "") + trueBand;
            String depthLabel = "FAIXA " + bandTag + " [" + (trueBand - 1) + "|" + trueBand + "|" + (trueBand + 1) + "] | Y:" + trueY;
            g.drawString(mc.font, "PALIMPSEST // " + depthLabel, x + 4, y, COL_GOLD, true);
            g.drawString(mc.font, sector.displayTitle, x + 4, y + 11, COL_TEXT, false);

            var actDef = com.palimpsest.narrative.BlameCampaignEngine.actDef(ClientPalimpsestState.currentAct);
            String actBadge = ClientPalimpsestState.recognizedBearer
                    ? "PORTADOR RECONHECIDO // NETSPHERE"
                    : actDef.roman() + " | CÓDICE " + Integer.bitCount(ClientPalimpsestState.unlockedLogsMask & 0xFFFF) + "/16";
            g.drawString(mc.font, actBadge, x + 4, y + 22, ClientPalimpsestState.recognizedBearer ? 0xFF56FF9A : 0xFF5CE6FF, false);

            // Subtle Diegetic Safeguard Alert Bar (v1.1.1)
            int alertCol = alert >= 70 ? 0xFFFF3848 : (alert >= 45 ? 0xFFFF9A38 : (alert >= 20 ? 0xFFE8C872 : 0xFF5C7488));
            String alertTxt = "SALVAGUARDA: " + com.palimpsest.narrative.SafeguardAlertDirector.alertLabel(alert) + " (" + alert + "%)";
            g.drawString(mc.font, alertTxt, x + 4, y + 34, alertCol, alert >= 45);
            int barW = w - 12;
            g.fill(x + 4, y + 45, x + 4 + barW, y + 49, 0xFF141820);
            if (alert > 0) {
                g.fill(x + 4, y + 45, x + 4 + Math.round(barW * (alert / 100.0F)), y + 49, alertCol);
            }

            if (ClientPalimpsestState.teleportJamTicks > 0) {
                g.drawString(mc.font, "! INTERFERÊNCIA: TELEPORTE BLOQUEADO !", x + 4, y + 53, 0xFFFF4444, true);
            }
            y += h + 8;

            // v1.2.0 Live Power Grid Phase Indicator Banner (when Surge or Blackout is active!)
            int pPhase = ClientPalimpsestState.powerPhase;
            if (pPhase != com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_NOMINAL) {
                boolean isBlackout = (pPhase == com.palimpsest.worldgen.MegastructurePowerCycle.PHASE_BLACKOUT);
                int pCol = isBlackout ? 0xFFFF3848 : 0xFF5CE6FF;
                int secs = Math.max(0, ClientPalimpsestState.powerTicksRemaining / 20);
                String pLabel = (isBlackout ? "⚠ APAGÃO DE SETOR (" : "⚡ SURTO DE ALTA TENSÃO (") + secs + "s)";
                g.fill(x - 3, y - 3, x + w, y + 13, COL_BG);
                g.fill(x - 3, y - 3, x - 1, y + 13, pCol);
                g.drawString(mc.font, pLabel, x + 4, y, pCol, true);
                y += 20;
            }

            // Render Live 3D In-World Mission Waypoint Marker on player's viewport!
            QuestWaypointRenderer.renderScreenWaypoint(g, mc, sw, sh);

            // Render Top-Right Active Mission Tracker & Menu Hotkeys Panel!
            renderMissionTracker(g, mc, player, sw);
        }

        if (holdingTrans) {
            PalimpsestNoise.SectorType target = SectorTranslocatorItem.getTargetSector(held);
            int w = 216;
            g.fill(x - 3, y - 3, x + w, y + 24, COL_BG);
            g.fill(x - 3, y - 3, x - 1, y + 24, COL_GOLD);
            g.drawString(mc.font, "TRANSLOCALIZADOR // DESTINO:", x + 4, y, COL_GOLD, true);
            g.drawString(mc.font, target.displayTitle, x + 4, y + 11, COL_TEXT, false);
            y += 32;
        }

        if (held.getItem() instanceof com.palimpsest.item.PalimpsestJackhammerItem jh) {
            int w = 216;
            g.fill(x - 3, y - 3, x + w, y + 24, COL_BG);
            g.fill(x - 3, y - 3, x - 1, y + 24, 0xFF5CE6FF);
            g.drawString(mc.font, jh.getDrillTier().displayName.toUpperCase(), x + 4, y, COL_GOLD, true);
            g.drawString(mc.font, "MODO: " + jh.getModeLabel(held) + " [Shift+Dir]", x + 4, y + 11, 0xFF5CE6FF, false);
            y += 32;
        }

        // Any Safe Zone (Origin Spawn OR Per-Sector Safe Zone Outpost!) HUD indicator!
        if (com.palimpsest.worldgen.SafeZoneRegistry.isInsideAnySafeZone(mc.level, player.getX(), player.getY(), player.getZ())) {
            g.drawCenteredString(mc.font, "◈ ZONA SEGURA HOLOGRÁFICA — PROTEÇÃO ATIVA ◈", sw / 2, 12, 0xFF5CE6FF);
        }

        if (holdingGbe || held.getItem() instanceof com.palimpsest.item.GravSniperItem || held.getItem() instanceof com.palimpsest.item.GbeMk2Item) {
            int tier = GravitationalBeamEmitterItem.getPowerLevel(held);
            int energy = GravitationalBeamEmitterItem.getEnergy(held);
            int w = 212;
            int accent = tier >= 3 ? 0xFFCC2828 : COL_GOLD;
            g.fill(x - 3, y - 3, x + w, y + 32, COL_BG);
            g.fill(x - 3, y - 3, x - 1, y + 32, accent);
            String label = (held.getItem() instanceof com.palimpsest.item.GravSniperItem)
                    ? "SNIPER GRAV // MODO " + com.palimpsest.item.GravSniperItem.getMode(held) + "/3 | " + energy + "%"
                    : "GBE // NÍVEL " + tier + " | " + energy + "% [ALT: Modo]";
            g.drawString(mc.font, label, x + 4, y, accent, true);
            int barW = w - 12;
            g.fill(x + 4, y + 14, x + 4 + barW, y + 20, COL_STRUCT);
            g.fill(x + 4, y + 14, x + 4 + Math.round(barW * energy / 100.0F), y + 20, accent);
            g.drawString(mc.font, "Tecla [ALT] troca modo | [V] Mira ADS", x + 4, y + 22, 0xFF9EA2AC, false);
        }
    }

    private static void renderGravSniperScope(GuiGraphics g, Minecraft mc, Player player, int sw, int sh) {
        int cx = sw / 2, cy = sh / 2;
        int r = Math.min(sw, sh) / 2 - 14;
        // Darkened peripheral optical vignette bars
        g.fill(0, 0, Math.max(0, cx - r), sh, 0xE6040508);
        g.fill(Math.min(sw, cx + r), 0, sw, sh, 0xE6040508);
        g.fill(cx - r, 0, cx + r, Math.max(0, cy - r), 0xE6040508);
        g.fill(cx - r, Math.min(sh, cy + r), cx + r, sh, 0xE6040508);
        // Razor cyan-crimson tactical crosshairs & mil-dot scale
        g.fill(cx - r, cy, cx + r, cy + 1, 0xAA5CE6FF);
        g.fill(cx, cy - r, cx + 1, cy + r, 0xAA5CE6FF);
        g.fill(cx - 4, cy - 4, cx + 5, cy - 3, 0xFFFF2846);
        g.fill(cx - 4, cy + 4, cx + 5, cy + 5, 0xFFFF2846);
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF2846);
        for (int t = 24; t < r; t += 24) {
            g.fill(cx - t, cy - 4, cx - t + 1, cy + 5, 0x88E8C872);
            g.fill(cx + t, cy - 4, cx + t + 1, cy + 5, 0x88E8C872);
            g.fill(cx - 4, cy + t, cx + 5, cy + t + 1, 0x88E8C872);
        }
        int mode = com.palimpsest.item.GravSniperItem.getMode(player.getMainHandItem());
        String rangeTxt = mode == 1 ? "1.024m" : (mode == 2 ? "2.048m" : "3.072m");
        g.drawCenteredString(mc.font, "◈ SNIPER GRAVITACIONAL 6x // ALCANCE: " + rangeTxt + " // [ALT] MODO ◈", cx, cy + r - 18, 0xFF5CE6FF);
    }

    private static void renderMissionTracker(GuiGraphics g, Minecraft mc, Player player, int sw) {
        PalimpsestQuests.QuestDef q = PalimpsestQuests.byId(ClientPalimpsestState.activeQuestId);
        int done = Integer.bitCount(ClientPalimpsestState.questCompletedMask);
        int total = PalimpsestQuests.ALL.length;
        double truePlayerY = ClientPalimpsestState.activeEpoch * (double) com.palimpsest.worldgen.PalimpsestChunkGenerator.EPOCH_SPAN + player.getY();
        int dist = (int) Math.round(new Vec3(player.getX(), truePlayerY, player.getZ()).distanceTo(
                new Vec3(ClientPalimpsestState.questTargetX + 0.5, ClientPalimpsestState.questTargetY + 1.0, ClientPalimpsestState.questTargetZ + 0.5)));

        int panelW = 210;
        int rx = sw - panelW - 10;
        int ry = 10;
        List<FormattedCharSequence> lines = mc.font.split(Component.literal(q.objective()), panelW - 12);
        int panelH = 44 + lines.size() * 10;

        g.fill(rx, ry, rx + panelW, ry + panelH, COL_BG);
        g.fill(rx + panelW - 2, ry, rx + panelW, ry + panelH, 0xFF5CE6FF);
        g.fill(rx, ry + panelH - 1, rx + panelW, ry + panelH, COL_STRUCT);

        g.drawString(mc.font, "◆ MISSÃO " + q.code() + " (" + done + "/" + total + ") — " + dist + "m", rx + 6, ry + 5, 0xFF5CE6FF, true);
        g.drawString(mc.font, q.title(), rx + 6, ry + 16, COL_GOLD, true);

        int ly = ry + 28;
        for (FormattedCharSequence seq : lines) {
            g.drawString(mc.font, seq, rx + 6, ly, COL_TEXT, false);
            ly += 10;
        }
        g.drawString(mc.font, "[L] Códice  [J] Missões  [M] Teleporte  [K] Sintetizar", rx + 6, ry + panelH - 11, 0xFF9EA2AC, false);
    }

    private static void renderSectorBanner(GuiGraphics g, Minecraft mc, int sw) {
        int ticks = ClientPalimpsestState.bannerTicks;
        float alpha;
        if (ticks > ClientPalimpsestState.BANNER_DURATION - 20) {
            alpha = (ClientPalimpsestState.BANNER_DURATION - ticks) / 20.0F;
        } else if (ticks < 25) {
            alpha = ticks / 25.0F;
        } else {
            alpha = 1.0F;
        }
        int a = Math.max(8, Math.min(255, (int) (alpha * 255)));
        int goldA = (a << 24) | 0x00C8A96E;
        int whiteA = (a << 24) | 0x00EAE8E0;
        int bgA = ((int) (alpha * 165) << 24) | 0x00060608;

        int cy = 44;
        int tw = Math.max(mc.font.width(ClientPalimpsestState.bannerTitle), mc.font.width(ClientPalimpsestState.bannerSubtitle)) + 44;
        int left = (sw - tw) / 2;

        g.fill(left, cy - 8, left + tw, cy + 26, bgA);
        g.fill(left, cy - 8, left + tw, cy - 7, goldA);
        g.fill(left, cy + 25, left + tw, cy + 26, goldA);

        g.drawCenteredString(mc.font, ClientPalimpsestState.bannerTitle, sw / 2, cy, goldA);
        g.drawCenteredString(mc.font, ClientPalimpsestState.bannerSubtitle, sw / 2, cy + 12, whiteA);
    }

    private static void renderCinematicSequence(GuiGraphics g, Minecraft mc, int sw, int sh) {
        int elapsed = ClientPalimpsestState.INTRO_DURATION - ClientPalimpsestState.introTicks;
        int mode = ClientPalimpsestState.introMode;

        // Smooth cinema veil fade-out in final 65 ticks so player transitions seamlessly into the world!
        float bgAlpha = (ClientPalimpsestState.introTicks < 65) ? (ClientPalimpsestState.introTicks / 65.0F) : 0.94F;
        int veilColor = ((int) (bgAlpha * 255) << 24) | (mode == 2 ? 0x00141008 : 0x00060608);
        g.fill(0, 0, sw, sh, veilColor);

        // Cinema letterbox gold rules
        int lineAlpha = (int) (Math.min(1.0F, bgAlpha * 1.15F) * 200);
        int ruleCol = (lineAlpha << 24) | 0x00C8A96E;
        g.fill(sw / 8, sh / 2 - 36, sw - sw / 8, sh / 2 - 35, ruleCol);
        g.fill(sw / 8, sh / 2 + 36, sw - sw / 8, sh / 2 + 37, ruleCol);

        String line1;
        String line2;
        int col1 = 0xFFEAE8E0;
        int col2 = COL_GOLD;

        if (mode == 0) {
            if (elapsed < 60) {
                line1 = "2089 // SÍNTESE QUÂNTICA INICIADA";
                line2 = "A estrutura não parou. Ela aprendeu. Ela cresceu.";
            } else if (elapsed < 125) {
                line1 = "A REDE ELIMINA QUALQUER ANOMALIA.";
                line2 = "VOCÊ É UMA ANOMALIA.";
                col2 = 0xFFD83030;
            } else if (elapsed < 190) {
                line1 = "CADA SETOR É UM FÓSSIL DE UMA ERA HUMANA.";
                line2 = "Sem fim para cima. Sem fim para baixo.";
            } else {
                line1 = "P  A  L  I  M  P  S  E  S  T";
                line2 = "[ USE O TRANSLOCALIZADOR OU O FAROL PARA EXPLORAR OS 7 SETORES ]";
                col1 = COL_GOLD;
                col2 = 0xFFB8B6B0;
            }
        } else if (mode == 1) {
            line1 = "ENDING A // [ DESTRUIR ]";
            line2 = "Você apagou este ciclo. Pela primeira vez em milênios... o silêncio.";
            col1 = 0xFFD83030;
        } else {
            line1 = "ENDING B // [ INTEGRAR ]";
            line2 = "Sua memória agora vive na Megaestrutura. Outros jogadores encontrarão seu eco.";
            col1 = COL_GOLD;
        }

        g.drawCenteredString(mc.font, line1, sw / 2, sh / 2 - 12, col1);
        g.drawCenteredString(mc.font, line2, sw / 2, sh / 2 + 6, col2);
    }
}
