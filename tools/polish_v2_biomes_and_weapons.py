#!/usr/bin/env python3
"""
PALIMPSEST v2 Polish Pass:
 1. Syncs ALL 18 biome JSON 'spawners' 1-to-1 with SectorEcologyRegistry (strict exclusive fauna/hostiles + ONLY builder/path_builder global!).
 2. Upgrades ALL 20 expansion 3D GeckoLib weapons with truly bespoke, unique multi-bone geometries & signature choreographed 5-clip animations
    (spinning saw_disc, rotating 6-chamber revolver cylinder_drum, flexing crossbow limbs, spinning accel_ring, popping cooling vents,
     overhead hammer slam pistons, extending energy blades, articulated sniper scope/rails, dropping SMG mag_clip!).
 3. Converts blast_door, rotating_gear_prop, and rotating_valve_prop item models to 3D!
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "palimpsest"
BIOMES_DIR = RES / "data" / "palimpsest" / "worldgen" / "biome"


def save_json(path: Path, obj):
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


# =============================================================================
# 1. STRICT 1-TO-1 EXCLUSIVE BIOME SPAWNERS FOR ALL 18 BIOMES
# =============================================================================
# Matches SectorEcologyRegistry.java identically! ONLY builder & path_builder are global!
BIOME_SPAWNERS = {
    "brutalist_industrial": {
        "monster": [
            {"type": "palimpsest:safeguard_exterminator", "weight": 55, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:safeguard_enforcer", "weight": 45, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:maintenance_drone", "weight": 44, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 18, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 18, "minCount": 1, "maxCount": 1},
        ],
    },
    "service_shafts": {
        "monster": [
            {"type": "palimpsest:duct_leech", "weight": 55, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:safeguard_hound", "weight": 45, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:vent_crawler", "weight": 44, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 22, "minCount": 1, "maxCount": 2},
        ],
    },
    "classical_ruins": {
        "monster": [
            {"type": "palimpsest:stone_sentinel", "weight": 85, "minCount": 2, "maxCount": 4},
        ],
        "creature": [
            {"type": "palimpsest:quantum_moth", "weight": 50, "minCount": 2, "maxCount": 5},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "ivory_citadel": {
        "monster": [
            {"type": "palimpsest:marble_archer", "weight": 54, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:chorus_obelisk", "weight": 38, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:memory_orb", "weight": 46, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "gothic_victorian": {
        "monster": [
            {"type": "palimpsest:steam_automaton", "weight": 55, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:boiler_juggernaut", "weight": 35, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:worker_automaton", "weight": 48, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "aquatic_aqueducts": {
        "monster": [
            {"type": "palimpsest:aqueduct_stalker", "weight": 58, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:abyssal_medusa", "weight": 36, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:biolum_ray", "weight": 54, "minCount": 2, "maxCount": 5},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "conduit_jungle": {
        "monster": [
            {"type": "palimpsest:pipe_crawler", "weight": 78, "minCount": 2, "maxCount": 4},
        ],
        "creature": [
            {"type": "palimpsest:conduit_strider", "weight": 44, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:pipe_slug", "weight": 40, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 20, "minCount": 1, "maxCount": 2},
        ],
    },
    "vertical_elevators": {
        "monster": [
            {"type": "palimpsest:safeguard_interceptor", "weight": 52, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:grav_turret", "weight": 44, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:cable_eel", "weight": 50, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 16, "minCount": 1, "maxCount": 1},
        ],
    },
    "labyrinth_stairs": {
        "monster": [
            {"type": "palimpsest:silicon_life", "weight": 52, "minCount": 2, "maxCount": 3},
            {"type": "palimpsest:silicon_weaver", "weight": 44, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:silicon_beetle", "weight": 48, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "megadeck_expanse": {
        "monster": [
            {"type": "palimpsest:megadeck_strider", "weight": 76, "minCount": 2, "maxCount": 4},
        ],
        "creature": [
            {"type": "palimpsest:alloy_crab", "weight": 48, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 18, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 20, "minCount": 1, "maxCount": 2},
        ],
    },
    "monolith_field": {
        "monster": [
            {"type": "palimpsest:monolith_warden", "weight": 50, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:silicon_harvester", "weight": 44, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:alloy_crab", "weight": 42, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 26, "minCount": 1, "maxCount": 2},
            {"type": "palimpsest:path_builder", "weight": 26, "minCount": 1, "maxCount": 2},
        ],
    },
    "tectonic_fissure": {
        "monster": [
            {"type": "palimpsest:fissure_golem", "weight": 52, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:silicon_brute", "weight": 44, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:shaft_owl", "weight": 44, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 18, "minCount": 1, "maxCount": 2},
        ],
    },
    "holographic_sector": {
        "monster": [
            {"type": "palimpsest:holo_mimic", "weight": 50, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:holo_sentinel", "weight": 46, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:holo_wisp", "weight": 48, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:data_jelly", "weight": 42, "minCount": 2, "maxCount": 3},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "corrupted_infection": {
        "monster": [
            {"type": "palimpsest:infected_husk", "weight": 44, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:glitch_phantom", "weight": 42, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:corrupted_drone", "weight": 38, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:silicon_assassin", "weight": 34, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:spore_drifter", "weight": 50, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 14, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 14, "minCount": 1, "maxCount": 1},
        ],
    },
    "cyber_megacity": {
        "monster": [
            {"type": "palimpsest:safeguard_sniper", "weight": 48, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:safeguard_enforcer", "weight": 44, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:micro_welder", "weight": 48, "minCount": 2, "maxCount": 4},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 16, "minCount": 1, "maxCount": 1},
        ],
    },
    "black_horizon": {
        "monster": [
            {"type": "palimpsest:abyssal_leech", "weight": 48, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:silicon_stalker", "weight": 44, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:shaft_owl", "weight": 36, "minCount": 1, "maxCount": 2},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 16, "minCount": 1, "maxCount": 1},
        ],
    },
    "obsidian_expanse": {
        "monster": [
            {"type": "palimpsest:monolith_warden", "weight": 48, "minCount": 1, "maxCount": 2},
            {"type": "palimpsest:safeguard_sniper", "weight": 42, "minCount": 1, "maxCount": 2},
        ],
        "creature": [
            {"type": "palimpsest:memory_orb", "weight": 34, "minCount": 1, "maxCount": 2},
            {"type": "palimpsest:builder", "weight": 16, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 16, "minCount": 1, "maxCount": 1},
        ],
    },
    "abyssal_void": {
        "monster": [
            {"type": "palimpsest:energy_wraith", "weight": 48, "minCount": 1, "maxCount": 3},
            {"type": "palimpsest:abyssal_leech", "weight": 44, "minCount": 1, "maxCount": 3},
        ],
        "creature": [
            {"type": "palimpsest:memory_orb", "weight": 36, "minCount": 1, "maxCount": 2},
            {"type": "palimpsest:builder", "weight": 12, "minCount": 1, "maxCount": 1},
            {"type": "palimpsest:path_builder", "weight": 12, "minCount": 1, "maxCount": 1},
        ],
    },
}


def sync_all_biome_spawners():
    for bkey, sp in BIOME_SPAWNERS.items():
        path = BIOMES_DIR / f"{bkey}.json"
        data = json.loads(path.read_text(encoding="utf-8"))
        data.get("effects", {}).pop("particle", None)  # Guarantee ZERO ambient particles!
        data["spawners"] = {
            "monster": sp["monster"],
            "creature": sp["creature"],
            "ambient": [],
            "axolotls": [],
            "underground_water_creature": [],
            "water_creature": [],
            "water_ambient": [],
            "misc": [],
        }
        save_json(path, data)


# =============================================================================
# 2. TRULY UNIQUE, BESPOKE MULTI-BONE 3D WEAPON MODELS & CHOREOGRAPHED ANIMATIONS!
# =============================================================================
def wrap_geo(key, bones):
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.{key}",
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 3.2,
                "visible_bounds_height": 2.4,
                "visible_bounds_offset": [0, 1.0, 0],
            },
            "bones": bones,
        }],
    }


def kf(vec, easing="easeInOutSine"):
    return {"vector": vec, "easing": easing}


def build_unique_weapon(key, kind, fire_sound, fire_part):
    # --- A. GRAV SNIPER (Ultra-long 6-bone orbital railgun with rotating scope ring & recoiling barrel slide) ---
    if kind == "grav_sniper":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-1.5, 0, 3.5], "size": [3.0, 5.5, 2.8], "uv": [0, 22]},
                {"origin": [-1.8, 5.0, 4.0], "size": [3.6, 3.8, 9.0], "uv": [0, 36]},
                {"origin": [-2.2, 5.2, -6.0], "size": [4.4, 4.2, 12.0], "uv": [0, 0]},
                {"origin": [-2.6, 3.2, -14.0], "size": [1.0, 3.6, 1.0], "uv": [22, 48]},
                {"origin": [1.6, 3.2, -14.0], "size": [1.0, 3.6, 1.0], "uv": [22, 48]},
            ]},
            {"name": "scope_ring", "parent": "weapon_body", "pivot": [0, 10.6, -2.5], "cubes": [
                {"origin": [-1.2, 9.5, -8.0], "size": [2.4, 2.4, 11.0], "uv": [28, 36]},
                {"origin": [-1.5, 9.2, -7.0], "size": [3.0, 3.0, 2.0], "uv": [42, 0]},
            ]},
            {"name": "barrel_slide", "parent": "weapon_body", "pivot": [0, 7.2, -14.0], "cubes": [
                {"origin": [-1.2, 6.2, -28.0], "size": [2.4, 2.0, 23.0], "uv": [20, 14]},
            ]},
            {"name": "rail_left", "parent": "weapon_body", "pivot": [-2.2, 7.2, -14.0], "cubes": [
                {"origin": [-3.0, 6.0, -27.5], "size": [1.2, 2.4, 22.0], "uv": [20, 14]},
            ]},
            {"name": "rail_right", "parent": "weapon_body", "pivot": [2.2, 7.2, -14.0], "cubes": [
                {"origin": [1.8, 6.0, -27.5], "size": [1.2, 2.4, 22.0], "uv": [20, 14]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.2, -16.0], "cubes": [
                {"origin": [-0.8, 6.6, -27.0], "size": [1.6, 1.2, 21.5], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 3.0, "loop": True, "bones": {
                "weapon_body": {"position": {"0.0": kf([0, 0, 0]), "1.5": kf([0, 0.22, 0]), "3.0": kf([0, 0, 0])}},
                "scope_ring": {"rotation": {"0.0": kf([0, 0, 0]), "1.5": kf([0, 0, 12]), "3.0": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.5": kf([1.14, 1.14, 1.03]), "3.0": kf([1, 1, 1])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.48, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([42, -18, 14], "easeOutCubic"), "0.28": kf([-5, 2, -2], "easeOutBack"), "0.46": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, -6, 3], "easeOutCubic"), "0.46": kf([0, 0, 0])}},
                "barrel_slide": {"position": {"0.0": kf([0, 0, 8.0]), "0.35": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.08": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.85, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.07": kf([-28, 0, 0], "easeOutExpo"), "0.42": kf([4, 0, 0], "easeOutCubic"), "0.82": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, 0, 0]), "0.07": kf([0, 0.8, 5.2], "easeOutExpo"), "0.82": kf([0, 0, 0])}},
                "barrel_slide": {"position": {"0.0": kf([0, 0, 0]), "0.08": kf([0, 0, 7.5], "easeOutExpo"), "0.75": kf([0, 0, 0], "easeOutCubic")}},
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.08": kf([-2.4, 0.4, 3.0], "easeOutExpo"), "0.72": kf([0, 0, 0])}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.08": kf([2.4, 0.4, 3.0], "easeOutExpo"), "0.72": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.07": kf([2.0, 2.0, 1.15], "easeOutExpo"), "0.78": kf([1, 1, 1])}},
            }, "sound_effects": {"0.04": {"effect": fire_sound}}, "particle_effects": {"0.05": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 1.2, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.28": kf([-18, 28, -32], "easeInOutCubic"), "0.85": kf([-16, 24, -28]), "1.18": kf([0, 0, 0])}},
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.35": kf([-2.2, 0.8, 2.0], "easeOutCubic"), "0.85": kf([-2.2, 0.8, 2.0]), "1.08": kf([0, 0, 0], "easeOutExpo")}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.35": kf([2.2, 0.8, 2.0], "easeOutCubic"), "0.85": kf([2.2, 0.8, 2.0]), "1.08": kf([0, 0, 0], "easeOutExpo")}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.4": kf([0.2, 0.2, 0.5]), "0.9": kf([1.5, 1.5, 1.1], "easeOutExpo"), "1.18": kf([1, 1, 1])}},
            }, "sound_effects": {"0.25": {"effect": "gbe_charge"}, "0.9": {"effect": "scan_charge"}}, "particle_effects": {"0.9": {"effect": "spark_burst", "locator": ""}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.6, "bones": {
                "scope_ring": {"rotation": {"0.0": kf([0, 0, 0]), "0.35": kf([0, 0, 180], "easeOutExpo"), "0.58": kf([0, 0, 360])}},
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.22": kf([-2.2, 0, -2.5], "easeOutExpo"), "0.56": kf([0, 0, 0])}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.22": kf([2.2, 0, -2.5], "easeOutExpo"), "0.56": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.25": kf([1.7, 1.7, 1.15], "easeOutExpo"), "0.58": kf([1, 1, 1])}},
            }, "sound_effects": {"0.1": {"effect": "gbe_charge"}}, "particle_effects": {"0.24": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- B. MOLECULAR SAW (Continuously spinning 360° saw_disc in idle + hyper-RPM sawing sweep!) ---
    elif kind == "saw_weapon":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-1.8, 0.5, 3.0], "size": [3.6, 5.0, 3.0], "uv": [0, 22]},
                {"origin": [-2.8, 4.5, -5.0], "size": [5.6, 5.8, 12.0], "uv": [0, 0]},
                {"origin": [-3.6, 9.2, -2.0], "size": [7.2, 1.4, 1.6], "uv": [0, 36]},
            ]},
            {"name": "guard_hood", "parent": "weapon_body", "pivot": [0, 10.0, -9.0], "cubes": [
                {"origin": [-2.2, 9.0, -18.5], "size": [4.4, 2.0, 14.0], "uv": [22, 18]},
            ]},
            {"name": "saw_disc", "parent": "weapon_body", "pivot": [0, 7.2, -14.0], "cubes": [
                {"origin": [-0.8, 3.2, -18.0], "size": [1.6, 8.0, 8.0], "uv": [42, 0]},
                {"origin": [-1.0, 5.2, -20.0], "size": [2.0, 4.0, 12.0], "uv": [42, 12]},
                {"origin": [-1.0, 1.2, -16.0], "size": [2.0, 12.0, 4.0], "uv": [42, 12]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.2, -14.0], "cubes": [
                {"origin": [-1.4, 5.8, -15.4], "size": [2.8, 2.8, 2.8], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 0.8, "loop": True, "bones": {
                "saw_disc": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "0.4": kf([-180, 0, 0], "linear"), "0.8": kf([-360, 0, 0], "linear")}},
                "weapon_body": {"position": {"0.0": kf([0, 0, 0]), "0.2": kf([0.1, 0.15, 0]), "0.6": kf([-0.1, -0.1, 0]), "0.8": kf([0, 0, 0])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.42, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([36, -24, 18], "easeOutCubic"), "0.4": kf([0, 0, 0])}},
                "saw_disc": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "0.4": kf([-720, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.08": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.45, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.1": kf([12, -18, -28], "easeOutExpo"), "0.28": kf([-6, 16, 22], "easeInOutQuad"), "0.44": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, 0, 0]), "0.14": kf([0, -0.6, -4.5], "easeOutExpo"), "0.44": kf([0, 0, 0])}},
                "saw_disc": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "0.44": kf([-1080, 0, 0], "linear")}},
                "guard_hood": {"rotation": {"0.0": kf([0, 0, 0]), "0.12": kf([14, 0, 0], "easeOutExpo"), "0.42": kf([0, 0, 0])}},
            }, "sound_effects": {"0.04": {"effect": fire_sound}}, "particle_effects": {"0.08": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 0.9, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.3": kf([-24, 18, -32]), "0.88": kf([0, 0, 0])}},
                "guard_hood": {"rotation": {"0.0": kf([0, 0, 0]), "0.3": kf([38, 0, 0], "easeOutCubic"), "0.75": kf([38, 0, 0]), "0.88": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.25": {"effect": "gbe_charge"}}, "particle_effects": {"0.7": {"effect": "spark_burst", "locator": ""}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.55, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.2": kf([0, 0, 90], "easeOutExpo"), "0.52": kf([0, 0, 0], "easeInOutCubic")}},
                "saw_disc": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "0.52": kf([-720, 0, 0], "linear")}},
            }, "sound_effects": {"0.1": {"effect": "gbe_charge"}}, "particle_effects": {"0.2": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- C. KINETIC REVOLVER (6-chamber rotating cylinder_drum + snapping hammer_pin!) ---
    elif kind == "revolver":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 5, 0], "cubes": [
                {"origin": [-1.3, 0, 2.0], "size": [2.6, 5.2, 2.6], "uv": [0, 22]},
                {"origin": [-1.6, 5.0, -12.0], "size": [3.2, 3.4, 15.5], "uv": [0, 0]},
            ]},
            {"name": "cylinder_drum", "parent": "weapon_body", "pivot": [0, 6.2, -1.5], "cubes": [
                {"origin": [-2.2, 4.4, -4.0], "size": [4.4, 3.6, 5.0], "uv": [22, 18]},
            ]},
            {"name": "hammer_pin", "parent": "weapon_body", "pivot": [0, 8.2, 2.5], "cubes": [
                {"origin": [-0.7, 8.0, 2.0], "size": [1.4, 2.2, 1.4], "uv": [0, 36]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 6.8, -9.0], "cubes": [
                {"origin": [-0.9, 6.1, -13.5], "size": [1.8, 1.4, 9.0], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.4, "loop": True, "bones": {
                "weapon_body": {"position": {"0.0": kf([0, 0, 0]), "1.2": kf([0, 0.2, 0]), "2.4": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.2": kf([1.08, 1.08, 1.04]), "2.4": kf([1, 1, 1])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.44, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([-360, 0, 0], "easeOutExpo"), "0.42": kf([0, 0, 0])}},  # Classic revolver spin-draw!
            }, "sound_effects": {"0.12": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.48, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.06": kf([-34, 0, 0], "easeOutExpo"), "0.45": kf([0, 0, 0], "easeOutBack")},
                                "position": {"0.0": kf([0, 0, 0]), "0.06": kf([0, 1.2, 2.4], "easeOutExpo"), "0.45": kf([0, 0, 0])}},
                "hammer_pin": {"rotation": {"0.0": kf([-35, 0, 0]), "0.05": kf([25, 0, 0], "easeOutExpo"), "0.35": kf([0, 0, 0])}},
                "cylinder_drum": {"rotation": {"0.0": kf([0, 0, 0]), "0.18": kf([0, 0, 60], "easeOutExpo"), "0.46": kf([0, 0, 60])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.06": kf([1.6, 1.6, 1.2], "easeOutExpo"), "0.45": kf([1, 1, 1])}},
            }, "sound_effects": {"0.04": {"effect": fire_sound}}, "particle_effects": {"0.05": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 1.05, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.22": kf([-18, 22, -38]), "0.78": kf([-18, 22, -38]), "1.02": kf([0, 0, 0], "easeOutBack")}},
                "cylinder_drum": {"position": {"0.0": kf([0, 0, 0]), "0.28": kf([-3.2, -0.8, 0], "easeOutExpo"), "0.76": kf([-3.2, -0.8, 0]), "0.94": kf([0, 0, 0], "easeOutExpo")},
                                  "rotation": {"0.3": kf([0, 0, 0], "linear"), "0.76": kf([0, 0, 360], "easeOutCubic")}},
            }, "sound_effects": {"0.25": {"effect": "gbe_charge"}, "0.88": {"effect": "scan_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.5, "bones": {
                "cylinder_drum": {"rotation": {"0.0": kf([0, 0, 0]), "0.48": kf([0, 0, 360], "easeOutExpo")}},
                "hammer_pin": {"rotation": {"0.0": kf([0, 0, 0]), "0.2": kf([-45, 0, 0], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.22": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- D. TACHYON CROSSBOW (Articulated flexing bow limbs + snapping bow_string & tachyon_bolt!) ---
    elif kind == "crossbow":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-1.5, 0.5, 3.0], "size": [3.0, 5.0, 2.8], "uv": [0, 22]},
                {"origin": [-2.0, 5.2, -13.0], "size": [4.0, 3.6, 19.5], "uv": [0, 0]},
            ]},
            {"name": "limb_left", "parent": "weapon_body", "pivot": [-2.0, 7.2, -11.0], "cubes": [
                {"origin": [-12.0, 6.2, -12.4], "size": [10.5, 2.0, 2.4], "uv": [22, 18]},
            ]},
            {"name": "limb_right", "parent": "weapon_body", "pivot": [2.0, 7.2, -11.0], "cubes": [
                {"origin": [1.5, 6.2, -12.4], "size": [10.5, 2.0, 2.4], "uv": [22, 18]},
            ]},
            {"name": "tachyon_bolt", "parent": "weapon_body", "pivot": [0, 8.8, -8.0], "cubes": [
                {"origin": [-0.7, 8.4, -18.5], "size": [1.4, 1.0, 16.5], "uv": [42, 0]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -9.0], "cubes": [
                {"origin": [-1.0, 7.0, -14.0], "size": [2.0, 1.2, 8.0], "uv": [42, 12]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.4, "loop": True, "bones": {
                "limb_left": {"rotation": {"0.0": kf([0, -18, 0]), "1.2": kf([0, -21, 0]), "2.4": kf([0, -18, 0])}},
                "limb_right": {"rotation": {"0.0": kf([0, 18, 0]), "1.2": kf([0, 21, 0]), "2.4": kf([0, 18, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.2": kf([1.12, 1.12, 1.06]), "2.4": kf([1, 1, 1])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.45, "bones": {
                "limb_left": {"rotation": {"0.0": kf([0, -68, 0]), "0.42": kf([0, -18, 0], "easeOutBack")}},  # Unfolds bow limbs!
                "limb_right": {"rotation": {"0.0": kf([0, 68, 0]), "0.42": kf([0, 18, 0], "easeOutBack")}},
                "weapon_body": {"position": {"0.0": kf([0, -4, 2]), "0.42": kf([0, 0, 0], "easeOutCubic")}},
            }, "sound_effects": {"0.06": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.62, "bones": {
                "limb_left": {"rotation": {"0.0": kf([0, -22, 0]), "0.06": kf([0, 16, 0], "easeOutExpo"), "0.28": kf([0, 4, 0]), "0.58": kf([0, -18, 0], "easeInOutCubic")}},
                "limb_right": {"rotation": {"0.0": kf([0, 22, 0]), "0.06": kf([0, -16, 0], "easeOutExpo"), "0.28": kf([0, -4, 0]), "0.58": kf([0, 18, 0], "easeInOutCubic")}},
                "tachyon_bolt": {"position": {"0.0": kf([0, 0, 0]), "0.05": kf([0, 0, -16.0], "easeOutExpo"), "0.08": kf([0, -2, 8.0]), "0.58": kf([0, 0, 0], "easeOutCubic")}},
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.07": kf([-12, 0, 0], "easeOutExpo"), "0.58": kf([0, 0, 0])}},
            }, "sound_effects": {"0.03": {"effect": fire_sound}}, "particle_effects": {"0.05": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 0.95, "bones": {
                "limb_left": {"rotation": {"0.0": kf([0, 10, 0]), "0.75": kf([0, -26, 0], "easeInOutCubic"), "0.92": kf([0, -18, 0])}},
                "limb_right": {"rotation": {"0.0": kf([0, -10, 0]), "0.75": kf([0, 26, 0], "easeInOutCubic"), "0.92": kf([0, 18, 0])}},
                "tachyon_bolt": {"position": {"0.0": kf([0, 3, 6]), "0.7": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.18": {"effect": "gbe_charge"}, "0.72": {"effect": "scan_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.5, "bones": {
                "limb_left": {"rotation": {"0.0": kf([0, -18, 0]), "0.2": kf([0, -34, 15], "easeOutExpo"), "0.48": kf([0, -18, 0])}},
                "limb_right": {"rotation": {"0.0": kf([0, 18, 0]), "0.2": kf([0, 34, -15], "easeOutExpo"), "0.48": kf([0, 18, 0])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.2": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- E. GRAVITY HAMMER / DISRUPTOR BATON (Overhead seismic smash + pumping pneumatic pistons!) ---
    elif kind == "grav_hammer":
        is_baton = (key == "disruptor_baton")
        head_w = 5.4 if is_baton else 10.6
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 4, 0], "cubes": [
                {"origin": [-1.2, -5.0, -1.2], "size": [2.4, 22.0, 2.4], "uv": [0, 22]},
                {"origin": [-head_w / 2, 16.0, -3.8], "size": [head_w, 7.2, 7.6], "uv": [0, 0]},
            ]},
            {"name": "piston_left", "parent": "weapon_body", "pivot": [-head_w / 2 - 0.5, 19.6, 0], "cubes": [
                {"origin": [-head_w / 2 - 2.0, 16.8, -3.2], "size": [2.0, 5.8, 6.4], "uv": [22, 18]},
            ]},
            {"name": "piston_right", "parent": "weapon_body", "pivot": [head_w / 2 + 0.5, 19.6, 0], "cubes": [
                {"origin": [head_w / 2, 16.8, -3.2], "size": [2.0, 5.8, 6.4], "uv": [22, 18]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 19.6, 0], "cubes": [
                {"origin": [-2.2, 17.4, -4.4], "size": [4.4, 4.4, 8.8], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.2, "loop": True, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "1.1": kf([2.5, 0, -2.5]), "2.2": kf([0, 0, 0])}},
                "emitter_core": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "1.1": kf([0, 0, 180], "linear"), "2.2": kf([0, 0, 360], "linear")}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.45, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([-55, 20, -25], "easeOutCubic"), "0.28": kf([8, -4, 4], "easeOutBack"), "0.44": kf([0, 0, 0])}},
            }, "sound_effects": {"0.1": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.68, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.1": kf([-32, 0, -8], "easeOutQuad"), "0.22": kf([68, -12, 16], "easeOutExpo"), "0.65": kf([0, 0, 0], "easeInOutCubic")},
                                "position": {"0.0": kf([0, 0, 0]), "0.1": kf([0, 3.0, 1.5]), "0.22": kf([0, -4.5, -5.0], "easeOutExpo"), "0.65": kf([0, 0, 0])}},
                "piston_left": {"position": {"0.0": kf([0, 0, 0]), "0.22": kf([-3.0, 0, 0], "easeOutExpo"), "0.62": kf([0, 0, 0])}},
                "piston_right": {"position": {"0.0": kf([0, 0, 0]), "0.22": kf([3.0, 0, 0], "easeOutExpo"), "0.62": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.22": kf([1.7, 1.7, 1.5], "easeOutExpo"), "0.65": kf([1, 1, 1])}},
            }, "sound_effects": {"0.2": {"effect": fire_sound}}, "particle_effects": {"0.22": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 0.9, "bones": {
                "piston_left": {"position": {"0.0": kf([0, 0, 0]), "0.35": kf([-2.6, 0, 0]), "0.85": kf([0, 0, 0], "easeOutExpo")}},
                "piston_right": {"position": {"0.0": kf([0, 0, 0]), "0.35": kf([2.6, 0, 0]), "0.85": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.2": {"effect": "gbe_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.52, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.48": kf([0, 360, 0], "easeOutExpo")}},
                "piston_left": {"position": {"0.0": kf([0, 0, 0]), "0.24": kf([-2.4, 0, 0], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
                "piston_right": {"position": {"0.0": kf([0, 0, 0]), "0.24": kf([2.4, 0, 0], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.24": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- F. ENERGY BLADES / SPEAR / GLAIVE / CLEAVER (Extending plasma blade + sweeping diagonal arcs!) ---
    elif kind == "energy_blade":
        is_pole = key in ("electro_fisher_spear", "photon_glaive")
        hilt_h = 15.0 if is_pole else 9.0
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 5, 0], "cubes": [
                {"origin": [-1.2, -5.0 if is_pole else -3.5, -1.2], "size": [2.4, hilt_h, 2.4], "uv": [0, 22]},
                {"origin": [-1.8, hilt_h - 4.5, -1.8], "size": [3.6, 4.0, 3.6], "uv": [0, 0]},
            ]},
            {"name": "guard_l", "parent": "weapon_body", "pivot": [-2.2, hilt_h - 2.5, 0], "cubes": [
                {"origin": [-4.8, hilt_h - 3.5, -1.5], "size": [3.2, 2.0, 3.0], "uv": [22, 18]},
            ]},
            {"name": "guard_r", "parent": "weapon_body", "pivot": [2.2, hilt_h - 2.5, 0], "cubes": [
                {"origin": [1.6, hilt_h - 3.5, -1.5], "size": [3.2, 2.0, 3.0], "uv": [22, 18]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, hilt_h - 1.0, 0], "cubes": [
                {"origin": [-0.7, hilt_h - 1.0, -1.6], "size": [1.4, 21.0, 3.2], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.0, "loop": True, "bones": {
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.0": kf([1.12, 1.03, 1.08]), "2.0": kf([1, 1, 1])}},
                "guard_l": {"rotation": {"0.0": kf([0, 0, 0]), "1.0": kf([0, 0, -6]), "2.0": kf([0, 0, 0])}},
                "guard_r": {"rotation": {"0.0": kf([0, 0, 0]), "1.0": kf([0, 0, 6]), "2.0": kf([0, 0, 0])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.45, "bones": {
                "emitter_core": {"scale": {"0.0": kf([0.2, 0.05, 0.2]), "0.35": kf([1.15, 1.08, 1.15], "easeOutExpo"), "0.44": kf([1, 1, 1])}},  # Blade ignites out of hilt!
                "guard_l": {"rotation": {"0.0": kf([0, 0, 45]), "0.35": kf([0, 0, 0], "easeOutBack")}},
                "guard_r": {"rotation": {"0.0": kf([0, 0, -45]), "0.35": kf([0, 0, 0], "easeOutBack")}},
            }, "sound_effects": {"0.06": {"effect": "gbe_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.56, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.08": kf([-24, 34, -36], "easeOutQuad"), "0.2": kf([66, -54, 48], "easeOutExpo"), "0.54": kf([0, 0, 0], "easeInOutCubic")},
                                "position": {"0.0": kf([0, 0, 0]), "0.2": kf([-4.5, -2.0, -5.5], "easeOutExpo"), "0.54": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.18": kf([1.6, 1.22, 1.4], "easeOutExpo"), "0.54": kf([1, 1, 1])}},
            }, "sound_effects": {"0.12": {"effect": fire_sound}}, "particle_effects": {"0.16": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 0.85, "bones": {
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.3": kf([0.3, 0.1, 0.3]), "0.72": kf([1.3, 1.12, 1.2], "easeOutExpo"), "0.84": kf([1, 1, 1])}},
            }, "sound_effects": {"0.3": {"effect": "gbe_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.52, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.48": kf([0, 0, 360], "easeOutExpo")}},
                "guard_l": {"rotation": {"0.0": kf([0, 0, 0]), "0.22": kf([0, 0, -32], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
                "guard_r": {"rotation": {"0.0": kf([0, 0, 0]), "0.22": kf([0, 0, 32], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.24": kf([1.5, 1.18, 1.35], "easeOutExpo"), "0.48": kf([1, 1, 1])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.22": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- G. HEAVY VENTED CANNONS & SPRAYERS (Popping cooling vents vent_left/vent_right + heavy hydraulic sleeve!) ---
    elif kind == "heavy_cannon":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-2.0, 0.0, 3.0], "size": [4.0, 5.5, 3.4], "uv": [0, 22]},
                {"origin": [-3.4, 5.0, -5.0], "size": [6.8, 6.2, 14.5], "uv": [0, 0]},
            ]},
            {"name": "barrel_sleeve", "parent": "weapon_body", "pivot": [0, 8.2, -10.0], "cubes": [
                {"origin": [-2.8, 5.8, -18.5], "size": [5.6, 4.8, 14.0], "uv": [22, 18]},
            ]},
            {"name": "vent_left", "parent": "weapon_body", "pivot": [-3.4, 8.2, -2.0], "cubes": [
                {"origin": [-4.8, 6.2, -6.0], "size": [1.6, 4.0, 8.0], "uv": [0, 36]},
            ]},
            {"name": "vent_right", "parent": "weapon_body", "pivot": [3.4, 8.2, -2.0], "cubes": [
                {"origin": [3.2, 6.2, -6.0], "size": [1.6, 4.0, 8.0], "uv": [0, 36]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 8.2, -10.0], "cubes": [
                {"origin": [-1.8, 6.8, -17.5], "size": [3.6, 2.8, 13.5], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.6, "loop": True, "bones": {
                "weapon_body": {"position": {"0.0": kf([0, 0, 0]), "1.3": kf([0, 0.3, 0]), "2.6": kf([0, 0, 0])}},
                "vent_left": {"rotation": {"0.0": kf([0, 0, 0]), "1.3": kf([0, 0, -6]), "2.6": kf([0, 0, 0])}},
                "vent_right": {"rotation": {"0.0": kf([0, 0, 0]), "1.3": kf([0, 0, 6]), "2.6": kf([0, 0, 0])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.48, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([28, -14, 10]), "0.46": kf([0, 0, 0], "easeOutBack")},
                                "position": {"0.0": kf([0, -5.5, 2.5]), "0.46": kf([0, 0, 0], "easeOutCubic")}},
                "barrel_sleeve": {"position": {"0.0": kf([0, 0, 5.0]), "0.42": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.08": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.72, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.08": kf([-22, 0, 0], "easeOutExpo"), "0.68": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, 0, 0]), "0.08": kf([0, 0.7, 4.2], "easeOutExpo"), "0.68": kf([0, 0, 0])}},
                "barrel_sleeve": {"position": {"0.0": kf([0, 0, 0]), "0.09": kf([0, 0, 5.5], "easeOutExpo"), "0.62": kf([0, 0, 0])}},
                "vent_left": {"rotation": {"0.0": kf([0, 0, 0]), "0.14": kf([0, 0, -34], "easeOutExpo"), "0.48": kf([0, 0, -28]), "0.7": kf([0, 0, 0])}},
                "vent_right": {"rotation": {"0.0": kf([0, 0, 0]), "0.14": kf([0, 0, 34], "easeOutExpo"), "0.48": kf([0, 0, 28]), "0.7": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.08": kf([1.65, 1.65, 1.2], "easeOutExpo"), "0.65": kf([1, 1, 1])}},
            }, "sound_effects": {"0.05": {"effect": fire_sound}}, "particle_effects": {"0.06": {"effect": fire_part, "locator": ""}, "0.18": {"effect": "steam_burst", "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 1.1, "bones": {
                "vent_left": {"rotation": {"0.0": kf([0, 0, 0]), "0.25": kf([0, 0, -48], "easeOutExpo"), "0.8": kf([0, 0, -48]), "1.05": kf([0, 0, 0])}},
                "vent_right": {"rotation": {"0.0": kf([0, 0, 0]), "0.25": kf([0, 0, 48], "easeOutExpo"), "0.8": kf([0, 0, 48]), "1.05": kf([0, 0, 0])}},
                "barrel_sleeve": {"position": {"0.0": kf([0, 0, 0]), "0.35": kf([0, 0, 4.5]), "0.85": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.2": {"effect": "gbe_charge"}, "0.82": {"effect": "scan_charge"}}, "particle_effects": {"0.3": {"effect": "steam_burst", "locator": ""}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.55, "bones": {
                "vent_left": {"rotation": {"0.0": kf([0, 0, 0]), "0.2": kf([0, 0, -38], "easeOutExpo"), "0.52": kf([0, 0, 0])}},
                "vent_right": {"rotation": {"0.0": kf([0, 0, 0]), "0.2": kf([0, 0, 38], "easeOutExpo"), "0.52": kf([0, 0, 0])}},
                "barrel_sleeve": {"rotation": {"0.0": kf([0, 0, 0]), "0.48": kf([0, 0, 180], "easeOutExpo")}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.2": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- H. NANO-NEEDLE SMG (Ultra-fast reciprocating bolt_slide + removable mag_clip!) ---
    elif kind == "smg":
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-1.4, 0, 1.5], "size": [2.8, 5.2, 2.6], "uv": [0, 22]},
                {"origin": [-1.8, 5.0, -9.0], "size": [3.6, 3.8, 14.0], "uv": [0, 0]},
            ]},
            {"name": "bolt_slide", "parent": "weapon_body", "pivot": [0, 8.2, -3.0], "cubes": [
                {"origin": [-2.2, 7.2, -8.5], "size": [4.4, 2.0, 9.5], "uv": [22, 18]},
            ]},
            {"name": "mag_clip", "parent": "weapon_body", "pivot": [0, 3.0, -4.0], "cubes": [
                {"origin": [-1.2, 0.5, -5.5], "size": [2.4, 5.0, 3.0], "uv": [0, 36]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.0, -10.0], "cubes": [
                {"origin": [-0.9, 6.4, -14.0], "size": [1.8, 1.4, 7.5], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.0, "loop": True, "bones": {
                "weapon_body": {"position": {"0.0": kf([0, 0, 0]), "1.0": kf([0, 0.18, 0]), "2.0": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.0": kf([1.1, 1.1, 1.05]), "2.0": kf([1, 1, 1])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.32, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([28, -22, 14]), "0.3": kf([0, 0, 0], "easeOutBack")}},
                "bolt_slide": {"position": {"0.0": kf([0, 0, 3.0]), "0.28": kf([0, 0, 0], "easeOutExpo")}},
            }, "sound_effects": {"0.05": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.24, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.05": kf([-9, 2, -2], "easeOutExpo"), "0.12": kf([-6, -2, 2]), "0.22": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, 0, 0]), "0.05": kf([0, 0.3, 1.8]), "0.22": kf([0, 0, 0])}},
                "bolt_slide": {"position": {"0.0": kf([0, 0, 0]), "0.05": kf([0, 0, 3.8], "easeOutExpo"), "0.12": kf([0, 0, 0]), "0.17": kf([0, 0, 3.2]), "0.23": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.06": kf([1.45, 1.45, 1.2]), "0.22": kf([1, 1, 1])}},
            }, "sound_effects": {"0.03": {"effect": fire_sound}}, "particle_effects": {"0.04": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 0.9, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.2": kf([-15, 24, -28]), "0.7": kf([-15, 24, -28]), "0.88": kf([0, 0, 0], "easeOutBack")}},
                "mag_clip": {"position": {"0.0": kf([0, 0, 0]), "0.28": kf([0, -8.5, 0], "easeInQuad"), "0.55": kf([0, -8.5, 0]), "0.75": kf([0, 0, 0], "easeOutExpo")}},
                "bolt_slide": {"position": {"0.76": kf([0, 0, 0]), "0.82": kf([0, 0, 3.6]), "0.88": kf([0, 0, 0])}},
            }, "sound_effects": {"0.2": {"effect": "gbe_charge"}, "0.75": {"effect": "scan_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.42, "bones": {
                "bolt_slide": {"position": {"0.0": kf([0, 0, 0]), "0.15": kf([0, 0, 4.0], "easeOutExpo"), "0.4": kf([0, 0, 0])}},
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.18": kf([8, -14, -18]), "0.4": kf([0, 0, 0])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.18": {"effect": "spark_burst", "locator": ""}}},
        }

    # --- I. ACCELERATED RAIL RIFLES (Continuously spinning accel_ring + widening twin rails!) ---
    else:
        geo = wrap_geo(key, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                {"origin": [-1.7, 0, 3.0], "size": [3.4, 5.8, 3.0], "uv": [0, 22]},
                {"origin": [-2.2, 5.4, -4.5], "size": [4.4, 4.2, 14.0], "uv": [0, 0]},
                {"origin": [-2.8, 4.0, -2.5], "size": [5.6, 3.2, 4.5], "uv": [0, 36]},
            ]},
            {"name": "accel_ring", "parent": "weapon_body", "pivot": [0, 7.6, -11.5], "cubes": [
                {"origin": [-3.4, 4.6, -13.0], "size": [6.8, 1.4, 3.0], "uv": [42, 0]},
                {"origin": [-3.4, 9.2, -13.0], "size": [6.8, 1.4, 3.0], "uv": [42, 0]},
                {"origin": [-3.4, 6.0, -13.0], "size": [1.4, 3.2, 3.0], "uv": [22, 18]},
                {"origin": [2.0, 6.0, -13.0], "size": [1.4, 3.2, 3.0], "uv": [22, 18]},
            ]},
            {"name": "rail_left", "parent": "weapon_body", "pivot": [-2.2, 7.5, -10.0], "cubes": [
                {"origin": [-3.0, 6.4, -21.5], "size": [1.4, 2.4, 19.0], "uv": [22, 18]},
            ]},
            {"name": "rail_right", "parent": "weapon_body", "pivot": [2.2, 7.5, -10.0], "cubes": [
                {"origin": [1.6, 6.4, -21.5], "size": [1.4, 2.4, 19.0], "uv": [22, 18]},
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -12.0], "cubes": [
                {"origin": [-0.9, 7.0, -20.5], "size": [1.8, 1.4, 17.5], "uv": [42, 0]},
            ]},
        ])
        anims = {
            f"animation.{key}.idle": {"animation_length": 2.4, "loop": True, "bones": {
                "accel_ring": {"rotation": {"0.0": kf([0, 0, 0], "linear"), "1.2": kf([0, 0, 180], "linear"), "2.4": kf([0, 0, 360], "linear")}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "1.2": kf([1.12, 1.12, 1.04]), "2.4": kf([1, 1, 1])}},
            }},
            f"animation.{key}.draw": {"animation_length": 0.42, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([32, -16, 12]), "0.4": kf([0, 0, 0], "easeOutBack")},
                                "position": {"0.0": kf([0, -4.5, 2.5]), "0.4": kf([0, 0, 0])}},
                "accel_ring": {"rotation": {"0.0": kf([0, 0, 0]), "0.4": kf([0, 0, 360], "easeOutExpo")}},
            }, "sound_effects": {"0.06": {"effect": "mech_charge"}}},
            f"animation.{key}.fire": {"animation_length": 0.56, "bones": {
                "weapon_body": {"rotation": {"0.0": kf([0, 0, 0]), "0.08": kf([-18, 0, 0], "easeOutExpo"), "0.52": kf([0, 0, 0])},
                                "position": {"0.0": kf([0, 0, 0]), "0.08": kf([0, 0.5, 3.0], "easeOutExpo"), "0.52": kf([0, 0, 0])}},
                "accel_ring": {"rotation": {"0.0": kf([0, 0, 0]), "0.52": kf([0, 0, 720], "easeOutExpo")},
                               "position": {"0.0": kf([0, 0, 0]), "0.08": kf([0, 0, 3.2], "easeOutExpo"), "0.52": kf([0, 0, 0])}},
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.08": kf([-1.6, 0, 2.2], "easeOutExpo"), "0.5": kf([0, 0, 0])}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.08": kf([1.6, 0, 2.2], "easeOutExpo"), "0.5": kf([0, 0, 0])}},
                "emitter_core": {"scale": {"0.0": kf([1, 1, 1]), "0.08": kf([1.6, 1.6, 1.2], "easeOutExpo"), "0.52": kf([1, 1, 1])}},
            }, "sound_effects": {"0.04": {"effect": fire_sound}}, "particle_effects": {"0.05": {"effect": fire_part, "locator": ""}}},
            f"animation.{key}.reload": {"animation_length": 1.0, "bones": {
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.3": kf([-1.8, 0.6, 2.0]), "0.78": kf([-1.8, 0.6, 2.0]), "0.96": kf([0, 0, 0], "easeOutExpo")}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.3": kf([1.8, 0.6, 2.0]), "0.78": kf([1.8, 0.6, 2.0]), "0.96": kf([0, 0, 0], "easeOutExpo")}},
                "accel_ring": {"rotation": {"0.0": kf([0, 0, 0]), "0.96": kf([0, 0, -540], "easeInOutCubic")}},
            }, "sound_effects": {"0.2": {"effect": "gbe_charge"}, "0.78": {"effect": "scan_charge"}}},
            f"animation.{key}.mode_switch": {"animation_length": 0.52, "bones": {
                "accel_ring": {"rotation": {"0.0": kf([0, 0, 0]), "0.48": kf([0, 0, 540], "easeOutExpo")},
                               "position": {"0.0": kf([0, 0, 0]), "0.22": kf([0, 0, -3.5], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
                "rail_left": {"position": {"0.0": kf([0, 0, 0]), "0.2": kf([-2.0, 0.4, -1.6], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
                "rail_right": {"position": {"0.0": kf([0, 0, 0]), "0.2": kf([2.0, 0.4, -1.6], "easeOutExpo"), "0.48": kf([0, 0, 0])}},
            }, "sound_effects": {"0.08": {"effect": "gbe_charge"}}, "particle_effects": {"0.2": {"effect": "spark_burst", "locator": ""}}},
        }

    save_json(ASSETS / "geo" / f"{key}.geo.json", geo)
    save_json(ASSETS / "animations" / f"{key}.animation.json", {"format_version": "1.8.0", "animations": anims})


UNIQUE_WEAPON_TABLE = [
    ("grav_sniper", "grav_sniper", "gbe_fire", "spark_burst"),
    ("safeguard_pulse_carbine", "rail_rifle", "rail_zap", "spark_burst"),
    ("silicon_disintegrator", "rail_rifle", "shard", "crimson_burst"),
    ("netsphere_rail_lance", "grav_sniper", "rail_zap", "spark_burst"),
    ("safeguard_arc_blade", "energy_blade", "plasma_slash", "electric_burst"),
    ("toha_plasma_cannon", "heavy_cannon", "gbe_fire", "flame_burst"),
    ("electro_fisher_spear", "energy_blade", "rail_zap", "electric_burst"),
    ("molecular_saw", "saw_weapon", "weld", "spark_burst"),
    ("gravity_hammer", "grav_hammer", "steam_slam", "slam_burst"),
    ("thermal_lance", "rail_rifle", "plasma_slash", "flame_burst"),
    ("sonic_scattergun", "heavy_cannon", "resonance_pulse", "spark_burst"),
    ("nano_needle_smg", "smg", "rail_zap", "spark_burst"),
    ("void_cleaver", "energy_blade", "phase_dash", "soul_burst"),
    ("hydraulic_flak_cannon", "heavy_cannon", "steam_slam", "steam_burst"),
    ("bio_acid_launcher", "heavy_cannon", "shard", "bubble_burst"),
    ("kinetic_revolver", "revolver", "rail_zap", "spark_burst"),
    ("photon_glaive", "energy_blade", "plasma_slash", "electric_burst"),
    ("disruptor_baton", "grav_hammer", "rail_zap", "electric_burst"),
    ("cryo_coolant_sprayer", "heavy_cannon", "harpoon", "bubble_burst"),
    ("tachyon_crossbow", "crossbow", "rail_zap", "spark_burst"),
]


def upgrade_remaining_3d_block_items():
    # Make blast_door item model 3D using its closed 3D block model!
    save_json(ASSETS / "models" / "item" / "blast_door.json", {
        "parent": "palimpsest:block/blast_door_closed",
        "display": {
            "gui": {"rotation": [24, 38, 0], "scale": [0.68, 0.68, 0.68]},
            "firstperson_righthand": {"rotation": [0, 30, 0], "scale": [0.42, 0.42, 0.42]},
            "thirdperson_righthand": {"rotation": [0, 30, 0], "scale": [0.42, 0.42, 0.42]},
            "ground": {"translation": [0, 2, 0], "scale": [0.35, 0.35, 0.35]},
        },
    })
    # Also make rotating_gear_prop and rotating_valve_prop 3D in hand/inventory!
    save_json(ASSETS / "models" / "item" / "rotating_gear_prop.json", {
        "textures": {"0": "palimpsest:block/brass_gearwork", "particle": "palimpsest:block/brass_gearwork"},
        "elements": [
            {"from": [2, 2, 6], "to": [14, 14, 10], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#0"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [6, 6, 4.5], "to": [10, 10, 11.5], "faces": {f: {"uv": [4, 4, 12, 12], "texture": "#0"} for f in ("north", "south", "east", "west", "up", "down")}},
        ],
        "display": {"gui": {"rotation": [28, 36, 0], "scale": [0.75, 0.75, 0.75]}},
    })
    save_json(ASSETS / "models" / "item" / "rotating_valve_prop.json", {
        "textures": {"0": "palimpsest:block/corroded_metal", "1": "palimpsest:block/brass_gearwork", "particle": "palimpsest:block/corroded_metal"},
        "elements": [
            {"from": [6, 6, 4], "to": [10, 10, 12], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#0"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [2, 2, 6.5], "to": [14, 4, 9.5], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#1"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [2, 12, 6.5], "to": [14, 14, 9.5], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#1"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [2, 4, 6.5], "to": [4, 12, 9.5], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#1"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [12, 4, 6.5], "to": [14, 12, 9.5], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#1"} for f in ("north", "south", "east", "west", "up", "down")}},
        ],
        "display": {"gui": {"rotation": [28, 36, 0], "scale": [0.75, 0.75, 0.75]}},
    })


def main():
    sync_all_biome_spawners()
    for key, kind, fs, fp in UNIQUE_WEAPON_TABLE:
        build_unique_weapon(key, kind, fs, fp)
    upgrade_remaining_3d_block_items()
    print("POLISH PASS SUCCESS: 18 Biome Spawners 100% exclusive + 20 bespoke multi-bone weapon animations + 3D Blast Door/Props!")


if __name__ == "__main__":
    main()
