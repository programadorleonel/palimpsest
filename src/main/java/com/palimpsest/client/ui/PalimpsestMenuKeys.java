package com.palimpsest.client.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.palimpsest.PalimpsestMod;
import com.palimpsest.network.QuestActionPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PalimpsestMenuKeys {

    public static final KeyMapping QUESTS_KEY = new KeyMapping(
            "key.palimpsest.quests", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.palimpsest");
    public static final KeyMapping CODEX_KEY = new KeyMapping(
            "key.palimpsest.codex", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, "key.categories.palimpsest");
    public static final KeyMapping SYNTH_KEY = new KeyMapping(
            "key.palimpsest.synthesizer", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.palimpsest");
    public static final KeyMapping GBE_MODE_KEY = new KeyMapping(
            "key.palimpsest.gbe_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "key.categories.palimpsest");
    public static final KeyMapping CODEX_LOG_KEY = new KeyMapping(
            "key.palimpsest.blame_codex", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, "key.categories.palimpsest");

    private PalimpsestMenuKeys() {}

    public static void openSynthesizerClient() {
        Minecraft.getInstance().setScreen(new SynthesizerScreen());
    }

    public static void openTeleportGuiClient() {
        Minecraft.getInstance().setScreen(new SectorTeleportScreen());
    }

    public static void open3DMapClient() {
        Minecraft.getInstance().setScreen(new SectorCodexScreen(0));
    }

    public static void openLoreArchiveClient(com.palimpsest.worldgen.PalimpsestNoise.SectorType sector, int dossierIdx) {
        Minecraft.getInstance().setScreen(new LoreArchiveScreen(sector, dossierIdx));
    }

    public static void openMerchantTradeClient(String merchantName, com.palimpsest.worldgen.PalimpsestNoise.SectorType sector) {
        Minecraft.getInstance().setScreen(new MerchantTradeScreen(merchantName, sector));
    }

    public static void openBlameCodexClient(int initialTab, int initialLog) {
        Minecraft.getInstance().setScreen(new BlameCodexScreen(initialTab, initialLog));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        if (QUESTS_KEY.consumeClick()) {
            mc.setScreen(new PalimpsestQuestScreen());
        } else if (CODEX_KEY.consumeClick()) {
            mc.setScreen(new SectorCodexScreen(0));
        } else if (SYNTH_KEY.consumeClick()) {
            mc.setScreen(new SynthesizerScreen());
        } else if (CODEX_LOG_KEY.consumeClick()) {
            mc.setScreen(new BlameCodexScreen(0, 0));
        } else if (GBE_MODE_KEY.consumeClick()) {
            net.minecraft.world.item.ItemStack held = mc.player.getMainHandItem();
            if (held.getItem() instanceof com.palimpsest.item.SectorTranslocatorItem) {
                mc.setScreen(new SectorTeleportScreen());
            } else if (WeaponModeRadialScreen.supportsRadial(held)) {
                mc.setScreen(new WeaponModeRadialScreen(held));
            } else {
                PacketDistributor.sendToServer(new QuestActionPayload(3, 0));
            }
        }
    }

    /**
     * Ensures players can select 32 -> 128 Chunks inside Video Settings EVEN when Sodium 0.8.13 replaces the vanilla VideoScreen!
     * (Vanilla VideoSettingsScreen natively gets 2..128 via OptionsRenderDistanceMixin; this adds a direct 128-chunk control to Sodium's GUI too!)
     */
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        String cls = screen.getClass().getName();
        if (cls.contains("SodiumOptions") || cls.contains("VideoSettingsScreen")) {
            Minecraft mc = Minecraft.getInstance();
            int cur = mc.options.renderDistance().get();
            int bx = screen.width - 178;
            int by = 6;
            Button minus = Button.builder(Component.literal("-16"), b -> {
                int nv = Math.max(2, mc.options.renderDistance().get() - 16);
                mc.options.renderDistance().set(nv);
                mc.options.save();
                if (mc.levelRenderer != null) mc.levelRenderer.needsUpdate();
                mc.setScreen(screen);
            }).bounds(bx, by, 30, 18).build();

            Button readout = Button.builder(Component.literal("Chunks: " + cur + "/128"), b -> {
                int nv = (mc.options.renderDistance().get() >= 128) ? 32 : Math.min(128, mc.options.renderDistance().get() + 16);
                mc.options.renderDistance().set(nv);
                mc.options.save();
                if (mc.levelRenderer != null) mc.levelRenderer.needsUpdate();
                mc.setScreen(screen);
            }).bounds(bx + 32, by, 108, 18).build();

            Button plus = Button.builder(Component.literal("+16"), b -> {
                int nv = Math.min(128, mc.options.renderDistance().get() + 16);
                mc.options.renderDistance().set(nv);
                mc.options.save();
                if (mc.levelRenderer != null) mc.levelRenderer.needsUpdate();
                mc.setScreen(screen);
            }).bounds(bx + 142, by, 30, 18).build();

            event.addListener(minus);
            event.addListener(readout);
            event.addListener(plus);
        }
    }
}
