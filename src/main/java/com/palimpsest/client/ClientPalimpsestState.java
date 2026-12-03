package com.palimpsest.client;

public final class ClientPalimpsestState {

    public static boolean hasGeneAuth = false;
    public static int memorySync = 0;
    public static int threatLevel = 1;
    public static int verticalDepth = 0;
    public static long activeEpoch = 0L;
    public static int defeatedBosses = 0;
    public static boolean abyssalUnlocked = false;
    public static int teleportJamTicks = 0;

    // v1.1.1 BLAME! 4-Act Narrative Campaign, Permanent Codex & Safeguard Alert State
    public static int currentAct = 1;
    public static int storyStepsMask = 0;
    public static int unlockedLogsMask = 1;
    public static int safeguardAlert = 0;
    public static int signaturesDelivered = 0;
    public static int siliconDecrypted = 0;
    public static boolean recognizedBearer = false;

    // v1.2.0 Living Megastructure Power Grid Cycle (0=NOMINAL, 1=POWER_SURGE, 2=BLACKOUT)
    public static int powerPhase = 0;
    public static int powerTicksRemaining = 4200;
    public static int powerFlickerTicks = 0;

    // 10-Mission Campaign & Live 3D Waypoint Target
    public static int questCompletedMask = 0;
    public static int activeQuestId = 0;
    public static int questTargetX = -12;
    public static int questTargetY = 66;
    public static int questTargetZ = 0;
    public static int visitedSectorsMask = 1;

    // Camera Shake
    private static int shakeTicks = 0;
    private static float shakeIntensity = 0.0F;

    // Opening Intro & Ending Cinematics (280 ticks = 14 seconds)
    public static final int INTRO_DURATION = 280;
    public static int introMode = 0; // 0 = Opening 2089, 1 = Ending A, 2 = Ending B
    public static int introTicks = 0;

    // Sector Entry Title Banner (110 ticks = 5.5 seconds)
    public static final int BANNER_DURATION = 110;
    public static String bannerTitle = "";
    public static String bannerSubtitle = "";
    public static int bannerTicks = 0;

    private ClientPalimpsestState() {}

    public static void triggerShake(int ticks, float intensity) {
        shakeTicks = Math.max(shakeTicks, ticks);
        shakeIntensity = Math.max(shakeIntensity, intensity);
    }

    public static float getShakeIntensity() {
        return shakeTicks > 0 ? shakeIntensity : 0.0F;
    }

    public static void triggerIntro(int mode) {
        introMode = mode;
        introTicks = INTRO_DURATION;
    }

    public static void triggerBanner(String title, String subtitle) {
        bannerTitle = title;
        bannerSubtitle = subtitle;
        bannerTicks = BANNER_DURATION;
    }

    public static void tick() {
        if (shakeTicks > 0) {
            shakeTicks--;
            shakeIntensity *= 0.86F;
            if (shakeTicks == 0) shakeIntensity = 0.0F;
        }
        if (introTicks > 0) introTicks--;
        if (bannerTicks > 0) bannerTicks--;
        if (teleportJamTicks > 0) teleportJamTicks--;
        if (powerFlickerTicks > 0) powerFlickerTicks--;
        if (powerTicksRemaining > 0) powerTicksRemaining--;
    }
}
