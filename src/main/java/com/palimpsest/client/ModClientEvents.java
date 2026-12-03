package com.palimpsest.client;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.ModBlockEntities;
import com.palimpsest.client.renderer.AnimatedPropRenderer;
import com.palimpsest.client.renderer.BlastDoorRenderer;
import com.palimpsest.client.renderer.ElevatorCabinRenderer;
import com.palimpsest.client.renderer.HologramWallRenderer;
import com.palimpsest.client.renderer.LoreProjectorRenderer;
import com.palimpsest.client.renderer.PalimpsestGeoRenderer;
import com.palimpsest.client.renderer.SafeguardExarchRenderer;
import com.palimpsest.client.ui.PalimpsestMenuKeys;
import com.palimpsest.client.weapon.FirstPersonWeaponState;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.worldgen.PalimpsestBiomes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = PalimpsestMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ModClientEvents {

    private ModClientEvents() {}

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers e) {
        // 5 Custom Animated / Holographic BlockEntityRenderers (including v1.1.0 Holographic NPC Shrine!)
        e.registerBlockEntityRenderer(ModBlockEntities.HOLOGRAM_WALL.get(), HologramWallRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.LORE_PROJECTOR.get(), LoreProjectorRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.HOLOGRAM_ALTAR.get(), com.palimpsest.client.renderer.HologramAltarRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.ANIMATED_PROP.get(), AnimatedPropRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.BLAST_DOOR.get(), BlastDoorRenderer::new);

        // 7 Regular Sector Defenses & Builders
        e.registerEntityRenderer(ModEntities.SAFEGUARD_EXTERMINATOR.get(), c -> new PalimpsestGeoRenderer<>(c, "safeguard_exterminator", "safeguard_exterminator", 0.45F, 1.0F));
        e.registerEntityRenderer(ModEntities.STONE_SENTINEL.get(), c -> new PalimpsestGeoRenderer<>(c, "stone_sentinel", "stone_sentinel", 0.65F, 1.15F));
        e.registerEntityRenderer(ModEntities.STEAM_AUTOMATON.get(), c -> new PalimpsestGeoRenderer<>(c, "steam_automaton", "steam_automaton", 0.70F, 1.15F));
        e.registerEntityRenderer(ModEntities.ENERGY_WRAITH.get(), c -> new PalimpsestGeoRenderer<>(c, "energy_wraith", "energy_wraith", 0.45F, 1.05F));
        e.registerEntityRenderer(ModEntities.AQUEDUCT_STALKER.get(), c -> new PalimpsestGeoRenderer<>(c, "aqueduct_stalker", "aqueduct_stalker", 0.55F, 1.0F));
        e.registerEntityRenderer(ModEntities.SILICON_LIFE.get(), c -> new PalimpsestGeoRenderer<>(c, "silicon_life", "silicon_life", 0.55F, 1.05F));
        e.registerEntityRenderer(ModEntities.BUILDER.get(), c -> new PalimpsestGeoRenderer<>(c, "builder", "builder", 1.35F, 1.0F));
        e.registerEntityRenderer(ModEntities.PATH_BUILDER.get(), c -> new PalimpsestGeoRenderer<>(c, "path_builder", "path_builder", 0.72F, 1.05F));
        e.registerEntityRenderer(ModEntities.ELEVATOR_CABIN.get(), ElevatorCabinRenderer::new);

        // 5 Non-Humanoid Biomechanical / Alien Entities
        e.registerEntityRenderer(ModEntities.GRAV_TURRET.get(), c -> new PalimpsestGeoRenderer<>(c, "grav_turret", "grav_turret", 0.55F, 1.15F));
        e.registerEntityRenderer(ModEntities.SILICON_HARVESTER.get(), c -> new PalimpsestGeoRenderer<>(c, "silicon_harvester", "silicon_harvester", 0.75F, 1.15F));
        e.registerEntityRenderer(ModEntities.ABYSSAL_MEDUSA.get(), c -> new PalimpsestGeoRenderer<>(c, "abyssal_medusa", "abyssal_medusa", 0.60F, 1.10F));
        e.registerEntityRenderer(ModEntities.PIPE_CRAWLER.get(), c -> new PalimpsestGeoRenderer<>(c, "pipe_crawler", "pipe_crawler", 0.50F, 1.05F));
        e.registerEntityRenderer(ModEntities.CHORUS_OBELISK.get(), c -> new PalimpsestGeoRenderer<>(c, "chorus_obelisk", "chorus_obelisk", 0.65F, 1.18F));

        // 6 Living Ecosystem Fauna
        e.registerEntityRenderer(ModEntities.MAINTENANCE_DRONE.get(), c -> new PalimpsestGeoRenderer<>(c, "maintenance_drone", "maintenance_drone", 0.35F, 1.0F));
        e.registerEntityRenderer(ModEntities.BIOLUM_RAY.get(), c -> new PalimpsestGeoRenderer<>(c, "biolum_ray", "biolum_ray", 0.45F, 1.1F));
        e.registerEntityRenderer(ModEntities.SILICON_BEETLE.get(), c -> new PalimpsestGeoRenderer<>(c, "silicon_beetle", "silicon_beetle", 0.40F, 1.0F));
        e.registerEntityRenderer(ModEntities.QUANTUM_MOTH.get(), c -> new PalimpsestGeoRenderer<>(c, "quantum_moth", "quantum_moth", 0.30F, 1.0F));
        e.registerEntityRenderer(ModEntities.WORKER_AUTOMATON.get(), c -> new PalimpsestGeoRenderer<>(c, "worker_automaton", "worker_automaton", 0.45F, 0.92F));
        e.registerEntityRenderer(ModEntities.CABLE_EEL.get(), c -> new PalimpsestGeoRenderer<>(c, "cable_eel", "cable_eel", 0.40F, 1.05F));

        // 5 Lore Anomalies (4 GDD NPCs + Multiplayer Ending B Integrated Anomaly)
        e.registerEntityRenderer(ModEntities.THE_ARCHITECT.get(), c -> new PalimpsestGeoRenderer<>(c, "the_architect", "the_architect", 0.45F, 1.0F));
        e.registerEntityRenderer(ModEntities.THE_MONK.get(), c -> new PalimpsestGeoRenderer<>(c, "the_monk", "the_monk", 0.45F, 1.0F));
        e.registerEntityRenderer(ModEntities.THE_CHILD.get(), c -> new PalimpsestGeoRenderer<>(c, "the_child", "the_child", 0.35F, 0.72F));
        e.registerEntityRenderer(ModEntities.THE_ENGINEER.get(), c -> new PalimpsestGeoRenderer<>(c, "the_engineer", "the_engineer", 0.45F, 1.0F));
        e.registerEntityRenderer(ModEntities.INTEGRATED_ANOMALY.get(), c -> new PalimpsestGeoRenderer<>(c, "the_architect", "integrated_anomaly", 0.45F, 1.05F));
        e.registerEntityRenderer(ModEntities.SECTOR_SURVIVOR.get(), c -> new PalimpsestGeoRenderer<>(c, "the_architect", "sector_survivor", 0.45F, 1.0F));
        e.registerEntityRenderer(ModEntities.SECTOR_MERCHANT.get(), c -> new PalimpsestGeoRenderer<>(c, "the_architect", "sector_merchant", 0.45F, 1.0F));

        // 11 Sub-Bosses & Sector Bosses (Monumental Proportions!)
        e.registerEntityRenderer(ModEntities.THE_LICTOR.get(), c -> new PalimpsestGeoRenderer<>(c, "the_lictor", "the_lictor", 0.9F, 1.45F));
        e.registerEntityRenderer(ModEntities.MNEMOSYNE.get(), c -> new PalimpsestGeoRenderer<>(c, "mnemosyne", "mnemosyne", 1.2F, 1.55F));
        e.registerEntityRenderer(ModEntities.THE_INSPECTOR.get(), c -> new PalimpsestGeoRenderer<>(c, "the_inspector", "the_inspector", 0.6F, 1.15F));
        e.registerEntityRenderer(ModEntities.MOTHER_MACHINE.get(), c -> new PalimpsestGeoRenderer<>(c, "mother_machine", "mother_machine", 1.5F, 1.35F));
        e.registerEntityRenderer(ModEntities.THE_DIVER.get(), c -> new PalimpsestGeoRenderer<>(c, "the_diver", "the_diver", 0.7F, 1.2F));
        e.registerEntityRenderer(ModEntities.DUCT_LEVIATHAN.get(), c -> new PalimpsestGeoRenderer<>(c, "duct_leviathan", "duct_leviathan", 1.4F, 1.5F));
        e.registerEntityRenderer(ModEntities.NETWORK_ARCHON.get(), c -> new PalimpsestGeoRenderer<>(c, "network_archon", "network_archon", 1.2F, 1.45F));
        e.registerEntityRenderer(ModEntities.SAFEGUARD_EXARCH.get(), SafeguardExarchRenderer::new);
        e.registerEntityRenderer(ModEntities.THE_COUNTERWEIGHT.get(), c -> new PalimpsestGeoRenderer<>(c, "the_counterweight", "the_counterweight", 1.35F, 1.45F));
        e.registerEntityRenderer(ModEntities.IMPOSSIBLE_CARTOGRAPHER.get(), c -> new PalimpsestGeoRenderer<>(c, "impossible_cartographer", "impossible_cartographer", 1.1F, 1.40F));
        e.registerEntityRenderer(ModEntities.THE_FIRST_ERROR.get(), c -> new PalimpsestGeoRenderer<>(c, "the_first_error", "the_first_error", 0.7F, 1.25F));
        e.registerEntityRenderer(ModEntities.THE_PALIMPSEST.get(), c -> new PalimpsestGeoRenderer<>(c, "the_palimpsest", "the_palimpsest", 1.6F, 1.65F));

        // 30 Brand-New Expansion Mobs (10 Passive + 20 Hostile) + 4 Varied Detailed Colossal Robots (v1.1.0!)
        com.palimpsest.entity.ExpansionEntities.registerRenderers(e);
        com.palimpsest.entity.ColossalRobotEntities.registerRenderers(e);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent e) {
        e.register(PalimpsestBiomes.MEGASTRUCTURE_EFFECTS, new PalimpsestDimensionEffects());
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent e) {
        e.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, "palimpsest_hud"),
                PalimpsestHudOverlay::render
        );
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(FirstPersonWeaponState.ADS_KEY);
        e.register(PalimpsestMenuKeys.QUESTS_KEY);
        e.register(PalimpsestMenuKeys.CODEX_KEY);
        e.register(PalimpsestMenuKeys.SYNTH_KEY);
        e.register(PalimpsestMenuKeys.GBE_MODE_KEY);
        e.register(PalimpsestMenuKeys.CODEX_LOG_KEY);
    }
}
