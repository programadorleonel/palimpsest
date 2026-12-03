package com.palimpsest.sound;

import com.palimpsest.PalimpsestMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, PalimpsestMod.MOD_ID);

    // Sector-Specific Ambiences (Section 10.1 of PALIMPSEST GDD)
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_AQUATIC = register("ambient_aquatic");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_VERTICAL = register("ambient_vertical");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_LABYRINTH = register("ambient_labyrinth");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_ABYSSAL = register("ambient_abyssal");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_VICTORIAN = register("ambient_victorian");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_CLASSICAL = register("ambient_classical");
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT_BRUTALIST = register("ambient_brutalist");

    // Pursuit & Spatial Scale Contrast Audio (Section 10.2)
    public static final DeferredHolder<SoundEvent, SoundEvent> PLAYER_DRY_STEP = register("player_dry_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENEMY_DISTANT_STEP = register("enemy_distant_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> INTIMATE_BREATH = register("intimate_breath");

    // Arsenal & Tools SFX
    public static final DeferredHolder<SoundEvent, SoundEvent> GBE_CHARGE = register("gbe_charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> GBE_FIRE = register("gbe_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAILGUN_FIRE = register("railgun_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> PLASMA_SLASH = register("plasma_slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> PILEBUNKER_BLAST = register("pilebunker_blast");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESONANCE_WAVE = register("resonance_wave");
    public static final DeferredHolder<SoundEvent, SoundEvent> PHASE_DASH = register("phase_dash");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRANSLOCATOR_WARP = register("translocator_warp");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLOGRAM_HUM = register("hologram_hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAPPLE_FIRE = register("grapple_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> HARPOON_FIRE = register("harpoon_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_BLOCK = register("shield_block");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHARD_RIFLE_FIRE = register("shard_rifle_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAL_INJECT = register("heal_inject");

    // Network, Bosses, Intro & Endings
    public static final DeferredHolder<SoundEvent, SoundEvent> NETWORK_ALERT = register("network_alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_PHASE = register("boss_phase");
    public static final DeferredHolder<SoundEvent, SoundEvent> BUILDER_WELD = register("builder_weld");
    public static final DeferredHolder<SoundEvent, SoundEvent> INTRO_DRONE = register("intro_drone");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDING_CHIME = register("ending_chime");

    // v1.1.4 Dynamic Seamless-Loop Soundscapes & Reactive Threat Layer
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUNDSCAPE_MEGASTRUCTURE_DRONE = register("soundscape_megastructure_drone");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUNDSCAPE_HIGH_ENERGY = register("soundscape_high_energy");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUNDSCAPE_URBAN_RUINS = register("soundscape_urban_ruins");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUNDSCAPE_SILICON = register("soundscape_silicon");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUNDSCAPE_SAFE_ZONE = register("soundscape_safe_zone");
    public static final DeferredHolder<SoundEvent, SoundEvent> THREAT_PULSE_LOOP = register("threat_pulse_loop");

    // v1.1.4 Distant Scale, Armor Foley & High-Tech Weapon Mechanics
    public static final DeferredHolder<SoundEvent, SoundEvent> DISTANT_STRUCTURE_GROAN = register("distant_structure_groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> DISTANT_THUNDER_METAL = register("distant_thunder_metal");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARMOR_HEAVY_STEP = register("armor_heavy_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARMOR_LIGHT_STEP = register("armor_light_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> WEAPON_EQUIP_CLICK = register("weapon_equip_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> GBE_CHARGE_LOOP = register("gbe_charge_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> GBE_COOLDOWN_VENT = register("gbe_cooldown_vent");

    // v1.1.4 Multi-Phase Mega-Structural Blast Doors
    public static final DeferredHolder<SoundEvent, SoundEvent> DOOR_HYDRAULIC_UNLOCK = register("door_hydraulic_unlock");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOOR_HEAVY_SLIDE = register("door_heavy_slide");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOOR_IMPACT_SEAL = register("door_impact_seal");

    // v1.1.4 Colossal Robots & Safeguard Acoustic Signatures
    public static final DeferredHolder<SoundEvent, SoundEvent> COLOSSUS_SEISMIC_STEP = register("colossus_seismic_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> COLOSSUS_SONAR_PING = register("colossus_sonar_ping");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAFEGUARD_TELEPORT = register("safeguard_teleport");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAFEGUARD_SCANNER = register("safeguard_scanner");
    public static final DeferredHolder<SoundEvent, SoundEvent> SAFEGUARD_VOCAL = register("safeguard_vocal");

    // v1.1.4 Diegetic UI Feedback & Filtered Radio Audio Logs
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_TERMINAL_CLICK = register("ui_terminal_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_DATA_CONFIRM = register("ui_data_confirm");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_HOLOGRAM_STATIC = register("ui_hologram_static");
    public static final DeferredHolder<SoundEvent, SoundEvent> AUDIO_LOG_TRANSMISSION = register("audio_log_transmission");

    private ModSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(PalimpsestMod.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
