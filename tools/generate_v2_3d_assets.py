#!/usr/bin/env python3
"""
PALIMPSEST v2 Cyber-Brutalist 3D Asset & Resource Generator:
 1. Upgrades all 11 existing GeckoLib weapon .animation.json files to full 5-clip sets (idle/draw/fire/reload/mode_switch).
 2. Generates all 20 expansion 3D GeckoLib weapons (.geo.json, 5-clip .animation.json, 64x64 texture + glowmask, builtin/entity item JSON).
 3. Generates all 12 sculpted 3D GeckoLib armor sets (geo/armor_<key>.geo.json, animations/armor_<key>.animation.json,
    textures/armor/<key>.png + _glowmask.png, 48 3D Blockbench item models + textures, 48 crafting recipes).
 4. Converts all 5 new exploration tools (+5 recipes), 12 progression materials, 4 BLAME! gadgets, grav_harness,
    sector_translocator, exosuit, and 20 existing tools/consumables/salvage/relics to sculpted 3D Blockbench JSON models!
 5. Generates all 18 artistic 160x90 sector preview thumbnails (textures/gui/sectors/<sector_key>.png).
 6. Generates sector_survivor texture + glowmask + spawn egg model, updates sector_beacon blockstate (0..17),
    and updates both pt_br.json and en_us.json with complete translations.
"""

import json
import math
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "palimpsest"
DATA = RES / "data" / "palimpsest"

for sub in [
    ASSETS / "geo",
    ASSETS / "animations",
    ASSETS / "textures" / "item",
    ASSETS / "textures" / "armor",
    ASSETS / "textures" / "entity",
    ASSETS / "textures" / "gui" / "sectors",
    ASSETS / "models" / "item",
    ASSETS / "blockstates",
    DATA / "recipe",
]:
    sub.mkdir(parents=True, exist_ok=True)


def save_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(v)))


def shade(rgb, factor):
    return (clamp(rgb[0] * factor), clamp(rgb[1] * factor), clamp(rgb[2] * factor), 255)


# =============================================================================
# 1. UPGRADE ALL 11 EXISTING WEAPON ANIMATIONS (ADD draw / reload / mode_switch)
# =============================================================================
EXISTING_WEAPONS = [
    "gbe", "gbe_mk2", "electro_rifle", "plasma_cutter", "steam_pilebunker",
    "resonance_cannon", "phase_blade", "aqueduct_harpoon", "kinetic_phase_shield",
    "grappling_hook", "silicon_shard_rifle"
]


def upgrade_existing_weapon_animations():
    for key in EXISTING_WEAPONS:
        geo_path = ASSETS / "geo" / f"{key}.geo.json"
        anim_path = ASSETS / "animations" / f"{key}.animation.json"
        if not geo_path.exists() or not anim_path.exists():
            continue
        geo = json.loads(geo_path.read_text(encoding="utf-8"))
        bones = [b["name"] for b in geo["minecraft:geometry"][0]["bones"]]
        anim = json.loads(anim_path.read_text(encoding="utf-8"))
        anims = anim.setdefault("animations", {})

        # Find body, core, and movable secondary bones strictly within bones!
        body_bone = next((b for b in bones if "body" in b or "frame" in b or "hilt" in b or "handle" in b),
                         bones[1] if len(bones) > 1 else bones[0])
        core_bone = next((b for b in bones if "core" in b or "emitter" in b or "blade" in b or "crystal" in b), None)
        slide_bones = [b for b in bones if b not in ("root", body_bone, core_bone)]

        # DRAW clip
        draw_bones = {
            body_bone: {
                "rotation": {
                    "0.0": {"vector": [32, -16, 12], "easing": "easeOutCubic"},
                    "0.22": {"vector": [-4, 2, -2], "easing": "easeOutBack"},
                    "0.38": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                },
                "position": {
                    "0.0": {"vector": [0, -5.0, 2.5], "easing": "easeOutCubic"},
                    "0.22": {"vector": [0, 0.4, -0.4], "easing": "easeOutBack"},
                    "0.38": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                },
            }
        }
        if core_bone:
            draw_bones[core_bone] = {
                "scale": {
                    "0.0": {"vector": [0.7, 0.7, 0.7], "easing": "easeOutSine"},
                    "0.28": {"vector": [1.18, 1.18, 1.12], "easing": "easeOutExpo"},
                    "0.38": {"vector": [1.0, 1.0, 1.0], "easing": "easeInOutSine"},
                }
            }
        anims[f"animation.{key}.draw"] = {
            "animation_length": 0.4,
            "bones": draw_bones,
            "sound_effects": {"0.05": {"effect": "mech_charge"}},
        }

        # RELOAD clip
        reload_bones = {
            body_bone: {
                "rotation": {
                    "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                    "0.25": {"vector": [-18, 22, -28], "easing": "easeInOutCubic"},
                    "0.68": {"vector": [-22, 18, -24], "easing": "easeInOutSine"},
                    "0.86": {"vector": [6, -4, 4], "easing": "easeOutBack"},
                    "1.05": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                },
                "position": {
                    "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                    "0.25": {"vector": [1.4, -1.8, 1.2], "easing": "easeInOutCubic"},
                    "0.72": {"vector": [1.0, -1.2, 0.8], "easing": "easeInOutSine"},
                    "1.05": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                },
            }
        }
        if core_bone:
            reload_bones[core_bone] = {
                "scale": {
                    "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                    "0.35": {"vector": [0.4, 0.4, 0.4], "easing": "easeInQuad"},
                    "0.75": {"vector": [1.35, 1.35, 1.2], "easing": "easeOutExpo"},
                    "1.05": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                }
            }
        for idx, sb in enumerate(slide_bones[:2]):
            sgn = -1 if idx == 0 else 1
            reload_bones[sb] = {
                "position": {
                    "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                    "0.3": {"vector": [sgn * 1.1, 0.4, 2.0], "easing": "easeOutCubic"},
                    "0.75": {"vector": [sgn * 1.1, 0.4, 2.0], "easing": "easeInOutSine"},
                    "0.95": {"vector": [0, 0, 0], "easing": "easeOutExpo"},
                }
            }
        anims[f"animation.{key}.reload"] = {
            "animation_length": 1.1,
            "bones": reload_bones,
            "sound_effects": {"0.2": {"effect": "gbe_charge"}, "0.78": {"effect": "scan_charge"}},
            "particle_effects": {"0.78": {"effect": "spark_burst", "locator": ""}},
        }

        # MODE SWITCH clip (mechanical barrel/rail shift on Left Alt radial selection!)
        mode_bones = {
            body_bone: {
                "rotation": {
                    "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                    "0.16": {"vector": [10, -12, -16], "easing": "easeOutCubic"},
                    "0.36": {"vector": [-4, 6, 6], "easing": "easeOutBack"},
                    "0.52": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                }
            }
        }
        if core_bone:
            mode_bones[core_bone] = {
                "scale": {
                    "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                    "0.22": {"vector": [1.45, 1.45, 1.3], "easing": "easeOutExpo"},
                    "0.52": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                }
            }
        for idx, sb in enumerate(slide_bones[:2]):
            sgn = -1 if idx == 0 else 1
            mode_bones[sb] = {
                "position": {
                    "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                    "0.18": {"vector": [sgn * 1.6, 0.35, -1.6], "easing": "easeOutExpo"},
                    "0.5": {"vector": [0, 0, 0], "easing": "easeInOutCubic"},
                }
            }
        anims[f"animation.{key}.mode_switch"] = {
            "animation_length": 0.55,
            "bones": mode_bones,
            "sound_effects": {"0.12": {"effect": "gbe_charge"}},
            "particle_effects": {"0.2": {"effect": "spark_burst", "locator": ""}},
        }

        save_json(anim_path, anim)


# =============================================================================
# 2. GENERATE ALL 20 EXPANSION 3D GECKOLIB WEAPONS
# =============================================================================
# (key, silhouette, body_rgb, accent_rgb, glow_rgb, fire_sound, fire_particle)
EXPANSION_WEAPON_SPECS = [
    ("grav_sniper", "sniper", (34, 38, 46), (112, 120, 134), (255, 64, 82), "gbe_fire", "spark_burst"),
    ("safeguard_pulse_carbine", "rail_rifle", (44, 52, 64), (168, 178, 192), (76, 236, 255), "rail_zap", "spark_burst"),
    ("silicon_disintegrator", "rail_rifle", (38, 24, 30), (96, 48, 56), (255, 72, 118), "shard", "crimson_burst"),
    ("netsphere_rail_lance", "sniper", (48, 54, 62), (192, 168, 110), (255, 206, 92), "rail_zap", "spark_burst"),
    ("safeguard_arc_blade", "energy_blade", (32, 38, 48), (144, 156, 172), (82, 242, 255), "plasma_slash", "electric_burst"),
    ("toha_plasma_cannon", "heavy_cannon", (58, 62, 66), (186, 122, 46), (255, 136, 48), "gbe_fire", "flame_burst"),
    ("electro_fisher_spear", "energy_blade", (56, 48, 40), (156, 128, 72), (92, 232, 255), "rail_zap", "electric_burst"),
    ("molecular_saw", "saw_weapon", (50, 52, 56), (168, 74, 42), (255, 164, 52), "weld", "spark_burst"),
    ("gravity_hammer", "grav_hammer", (42, 44, 50), (138, 146, 158), (255, 196, 78), "steam_slam", "slam_burst"),
    ("thermal_lance", "sniper", (54, 40, 34), (168, 92, 48), (255, 110, 38), "plasma_slash", "flame_burst"),
    ("sonic_scattergun", "heavy_cannon", (44, 48, 58), (120, 144, 168), (108, 246, 255), "resonance_pulse", "spark_burst"),
    ("nano_needle_smg", "smg_pistol", (36, 40, 48), (132, 142, 156), (86, 255, 224), "rail_zap", "spark_burst"),
    ("void_cleaver", "energy_blade", (22, 18, 28), (82, 48, 112), (210, 96, 255), "phase_dash", "soul_burst"),
    ("hydraulic_flak_cannon", "heavy_cannon", (62, 50, 38), (176, 138, 74), (255, 176, 68), "steam_slam", "steam_burst"),
    ("bio_acid_launcher", "heavy_cannon", (32, 44, 34), (82, 116, 64), (144, 255, 76), "shard", "bubble_burst"),
    ("kinetic_revolver", "smg_pistol", (48, 50, 56), (182, 150, 88), (255, 198, 74), "rail_zap", "spark_burst"),
    ("photon_glaive", "energy_blade", (38, 46, 58), (186, 206, 224), (92, 246, 255), "plasma_slash", "electric_burst"),
    ("disruptor_baton", "grav_hammer", (34, 40, 50), (124, 140, 162), (74, 226, 255), "rail_zap", "electric_burst"),
    ("cryo_coolant_sprayer", "heavy_cannon", (46, 58, 68), (154, 188, 206), (112, 244, 255), "harpoon", "bubble_burst"),
    ("tachyon_crossbow", "crossbow", (38, 42, 54), (168, 176, 196), (120, 236, 255), "rail_zap", "spark_burst"),
]

BUILTIN_ENTITY_DISPLAY = {
    "parent": "builtin/entity",
    "display": {
        "thirdperson_righthand": {"translation": [0, 2.5, 1.5], "scale": [0.9, 0.9, 0.9]},
        "thirdperson_lefthand": {"translation": [0, 2.5, 1.5], "scale": [0.9, 0.9, 0.9]},
        "firstperson_righthand": {"translation": [-1, 3.5, 0], "scale": [0.95, 0.95, 0.95]},
        "firstperson_lefthand": {"translation": [-1, 3.5, 0], "scale": [0.95, 0.95, 0.95]},
        "gui": {"rotation": [25, -45, 0], "translation": [0, 1.5, 0], "scale": [1.0, 1.0, 1.0]},
        "ground": {"translation": [0, 2, 0], "scale": [0.7, 0.7, 0.7]},
    },
}


def build_weapon_geo(key: str, silhouette: str):
    if silhouette == "sniper":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.5, 0.0, 3.5], "size": [3.0, 5.5, 2.8], "uv": [0, 22]},        # grip
                    {"origin": [-1.8, 5.0, 4.0], "size": [3.6, 3.8, 8.5], "uv": [0, 36]},        # heavy stock
                    {"origin": [-2.0, 5.2, -5.0], "size": [4.0, 4.0, 11.0], "uv": [0, 0]},       # receiver
                    {"origin": [-1.1, 9.5, -6.5], "size": [2.2, 2.2, 9.5], "uv": [28, 36]},      # telescopic scope
                    {"origin": [-2.6, 3.5, -13.0], "size": [1.0, 3.5, 1.0], "uv": [22, 48]},     # bipod L
                    {"origin": [1.6, 3.5, -13.0], "size": [1.0, 3.5, 1.0], "uv": [22, 48]},      # bipod R
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-2.0, 7.2, -12.0],
                "cubes": [{"origin": [-2.6, 6.2, -26.0], "size": [1.2, 2.0, 22.0], "uv": [20, 14]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [2.0, 7.2, -12.0],
                "cubes": [{"origin": [1.4, 6.2, -26.0], "size": [1.2, 2.0, 22.0], "uv": [20, 14]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.2, -14.0],
                "cubes": [{"origin": [-0.8, 6.6, -25.0], "size": [1.6, 1.2, 20.5], "uv": [42, 0]}],
            },
        ]
    elif silhouette == "heavy_cannon":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-2.0, 0.0, 3.0], "size": [4.0, 5.5, 3.4], "uv": [0, 22]},
                    {"origin": [-3.4, 5.0, -5.0], "size": [6.8, 6.2, 14.5], "uv": [0, 0]},
                    {"origin": [-4.2, 5.8, -1.5], "size": [8.4, 4.4, 6.0], "uv": [0, 36]},
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-3.2, 8.2, -9.0],
                "cubes": [{"origin": [-4.0, 6.4, -18.5], "size": [2.0, 3.8, 14.5], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [3.2, 8.2, -9.0],
                "cubes": [{"origin": [2.0, 6.4, -18.5], "size": [2.0, 3.8, 14.5], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 8.2, -10.0],
                "cubes": [{"origin": [-1.8, 6.8, -17.5], "size": [3.6, 2.8, 13.5], "uv": [42, 0]}],
            },
        ]
    elif silhouette == "energy_blade":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 5, 0],
                "cubes": [
                    {"origin": [-1.2, -3.5, -1.2], "size": [2.4, 9.0, 2.4], "uv": [0, 22]},      # grip
                    {"origin": [-3.6, 5.0, -2.0], "size": [7.2, 2.2, 4.0], "uv": [0, 36]},       # handguard
                    {"origin": [-1.5, 7.0, -1.5], "size": [3.0, 4.0, 3.0], "uv": [0, 0]},        # emitter housing
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-2.0, 9.5, 0],
                "cubes": [{"origin": [-2.4, 7.2, -1.0], "size": [1.0, 12.0, 2.0], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [2.0, 9.5, 0],
                "cubes": [{"origin": [1.4, 7.2, -1.0], "size": [1.0, 12.0, 2.0], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 16.0, 0],
                "cubes": [{"origin": [-0.8, 8.0, -1.4], "size": [1.6, 22.0, 2.8], "uv": [42, 0]}],
            },
        ]
    elif silhouette == "saw_weapon":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.8, 0.5, 3.0], "size": [3.6, 5.0, 3.0], "uv": [0, 22]},
                    {"origin": [-2.6, 4.5, -4.0], "size": [5.2, 5.5, 11.0], "uv": [0, 0]},
                    {"origin": [-3.4, 8.8, -1.0], "size": [6.8, 1.4, 1.4], "uv": [0, 36]},
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-2.0, 7.2, -10.0],
                "cubes": [{"origin": [-2.4, 6.2, -18.0], "size": [1.0, 2.2, 15.0], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [2.0, 7.2, -10.0],
                "cubes": [{"origin": [1.4, 6.2, -18.0], "size": [1.0, 2.2, 15.0], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.2, -14.0],
                "cubes": [
                    {"origin": [-0.7, 4.0, -21.0], "size": [1.4, 6.4, 15.5], "uv": [42, 0]},
                ],
            },
        ]
    elif silhouette == "grav_hammer":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.2, -6.0, -1.2], "size": [2.4, 24.0, 2.4], "uv": [0, 22]},     # shaft
                    {"origin": [-5.2, 17.0, -4.2], "size": [10.4, 7.5, 8.4], "uv": [0, 0]},      # brutalist head
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-5.5, 20.5, 0],
                "cubes": [{"origin": [-6.8, 17.5, -3.5], "size": [1.8, 6.5, 7.0], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [5.5, 20.5, 0],
                "cubes": [{"origin": [5.0, 17.5, -3.5], "size": [1.8, 6.5, 7.0], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 20.8, 0],
                "cubes": [{"origin": [-3.0, 18.2, -4.8], "size": [6.0, 5.2, 9.6], "uv": [42, 0]}],
            },
        ]
    elif silhouette == "crossbow":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.5, 0.5, 3.0], "size": [3.0, 5.0, 2.8], "uv": [0, 22]},
                    {"origin": [-2.0, 5.2, -12.0], "size": [4.0, 3.6, 18.5], "uv": [0, 0]},
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-2.0, 7.2, -10.5],
                "cubes": [{"origin": [-11.5, 6.2, -12.0], "size": [10.0, 2.0, 2.4], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [2.0, 7.2, -10.5],
                "cubes": [{"origin": [1.5, 6.2, -12.0], "size": [10.0, 2.0, 2.4], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -9.0],
                "cubes": [{"origin": [-0.8, 7.2, -17.0], "size": [1.6, 1.2, 14.5], "uv": [42, 0]}],
            },
        ]
    elif silhouette == "smg_pistol":
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.4, 0.0, 1.5], "size": [2.8, 5.2, 2.6], "uv": [0, 22]},
                    {"origin": [-1.8, 5.0, -7.0], "size": [3.6, 3.8, 12.0], "uv": [0, 0]},
                    {"origin": [-1.2, 2.2, -4.0], "size": [2.4, 3.2, 2.6], "uv": [0, 36]},
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-1.8, 7.0, -8.0],
                "cubes": [{"origin": [-2.4, 6.0, -13.5], "size": [1.0, 2.0, 9.5], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [1.8, 7.0, -8.0],
                "cubes": [{"origin": [1.4, 6.0, -13.5], "size": [1.0, 2.0, 9.5], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.0, -9.0],
                "cubes": [{"origin": [-0.9, 6.4, -13.0], "size": [1.8, 1.4, 9.0], "uv": [42, 0]}],
            },
        ]
    else:  # rail_rifle
        bones = [
            {"name": "root", "pivot": [0, 0, 0]},
            {
                "name": "weapon_body", "parent": "root", "pivot": [0, 6, 0],
                "cubes": [
                    {"origin": [-1.7, 0.0, 3.0], "size": [3.4, 5.8, 3.0], "uv": [0, 22]},
                    {"origin": [-2.2, 5.4, -4.5], "size": [4.4, 4.2, 14.0], "uv": [0, 0]},
                    {"origin": [-2.8, 4.0, -2.5], "size": [5.6, 3.2, 4.5], "uv": [0, 36]},
                ],
            },
            {
                "name": "rail_left", "parent": "weapon_body", "pivot": [-2.2, 7.5, -10.0],
                "cubes": [{"origin": [-3.0, 6.4, -20.0], "size": [1.4, 2.4, 17.5], "uv": [22, 18]}],
            },
            {
                "name": "rail_right", "parent": "weapon_body", "pivot": [2.2, 7.5, -10.0],
                "cubes": [{"origin": [1.6, 6.4, -20.0], "size": [1.4, 2.4, 17.5], "uv": [22, 18]}],
            },
            {
                "name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -12.0],
                "cubes": [{"origin": [-0.9, 7.0, -19.5], "size": [1.8, 1.4, 16.5], "uv": [42, 0]}],
            },
        ]

    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.{key}",
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 3.0,
                "visible_bounds_height": 2.2,
                "visible_bounds_offset": [0, 1.0, 0],
            },
            "bones": bones,
        }],
    }


def build_weapon_animations(key: str, silhouette: str, fire_sound: str, fire_particle: str):
    is_melee = silhouette in ("energy_blade", "grav_hammer")
    fire_rot = [48, -14, -18] if is_melee else [-18, 0, 0]
    fire_pos = [0, -1.6, -2.5] if is_melee else [0, 0.5, 3.0]
    return {
        "format_version": "1.8.0",
        "animations": {
            f"animation.{key}.idle": {
                "animation_length": 2.4,
                "loop": True,
                "bones": {
                    "weapon_body": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "1.2": {"vector": [0, 0.28, 0], "easing": "easeInOutSine"},
                            "2.4": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        }
                    },
                    "emitter_core": {
                        "scale": {
                            "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                            "1.2": {"vector": [1.09, 1.09, 1.05], "easing": "easeInOutSine"},
                            "2.4": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                        }
                    },
                },
            },
            f"animation.{key}.draw": {
                "animation_length": 0.4,
                "bones": {
                    "weapon_body": {
                        "rotation": {
                            "0.0": {"vector": [34, -16, 12], "easing": "easeOutCubic"},
                            "0.22": {"vector": [-4, 2, -2], "easing": "easeOutBack"},
                            "0.38": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        },
                        "position": {
                            "0.0": {"vector": [0, -5.0, 2.5], "easing": "easeOutCubic"},
                            "0.22": {"vector": [0, 0.4, -0.4], "easing": "easeOutBack"},
                            "0.38": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        },
                    },
                    "emitter_core": {
                        "scale": {
                            "0.0": {"vector": [0.65, 0.65, 0.65], "easing": "easeOutSine"},
                            "0.28": {"vector": [1.22, 1.22, 1.12], "easing": "easeOutExpo"},
                            "0.38": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                        }
                    },
                },
                "sound_effects": {"0.05": {"effect": "mech_charge"}},
            },
            f"animation.{key}.fire": {
                "animation_length": 0.58,
                "bones": {
                    "weapon_body": {
                        "rotation": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.08": {"vector": fire_rot, "easing": "easeOutExpo"},
                            "0.52": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        },
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.08": {"vector": fire_pos, "easing": "easeOutExpo"},
                            "0.52": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        },
                    },
                    "rail_left": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.08": {"vector": [-1.2, 0, 2.0], "easing": "easeOutExpo"},
                            "0.48": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        }
                    },
                    "rail_right": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.08": {"vector": [1.2, 0, 2.0], "easing": "easeOutExpo"},
                            "0.48": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        }
                    },
                    "emitter_core": {
                        "scale": {
                            "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                            "0.08": {"vector": [1.5, 1.5, 1.25], "easing": "easeOutExpo"},
                            "0.52": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                        }
                    },
                },
                "sound_effects": {"0.05": {"effect": fire_sound}},
                "particle_effects": {"0.06": {"effect": fire_particle, "locator": ""}},
            },
            f"animation.{key}.reload": {
                "animation_length": 1.05,
                "bones": {
                    "weapon_body": {
                        "rotation": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.24": {"vector": [-20, 22, -26], "easing": "easeInOutCubic"},
                            "0.68": {"vector": [-22, 18, -22], "easing": "easeInOutSine"},
                            "0.86": {"vector": [6, -4, 4], "easing": "easeOutBack"},
                            "1.02": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        }
                    },
                    "rail_left": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.28": {"vector": [-1.2, 0.5, 2.2], "easing": "easeOutCubic"},
                            "0.75": {"vector": [-1.2, 0.5, 2.2], "easing": "easeInOutSine"},
                            "0.95": {"vector": [0, 0, 0], "easing": "easeOutExpo"},
                        }
                    },
                    "rail_right": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.28": {"vector": [1.2, 0.5, 2.2], "easing": "easeOutCubic"},
                            "0.75": {"vector": [1.2, 0.5, 2.2], "easing": "easeInOutSine"},
                            "0.95": {"vector": [0, 0, 0], "easing": "easeOutExpo"},
                        }
                    },
                    "emitter_core": {
                        "scale": {
                            "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                            "0.35": {"vector": [0.4, 0.4, 0.4], "easing": "easeInQuad"},
                            "0.78": {"vector": [1.35, 1.35, 1.2], "easing": "easeOutExpo"},
                            "1.02": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                        }
                    },
                },
                "sound_effects": {"0.2": {"effect": "gbe_charge"}, "0.78": {"effect": "scan_charge"}},
                "particle_effects": {"0.78": {"effect": "spark_burst", "locator": ""}},
            },
            f"animation.{key}.mode_switch": {
                "animation_length": 0.52,
                "bones": {
                    "weapon_body": {
                        "rotation": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.16": {"vector": [10, -12, -16], "easing": "easeOutCubic"},
                            "0.36": {"vector": [-4, 6, 6], "easing": "easeOutBack"},
                            "0.5": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                        }
                    },
                    "rail_left": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.18": {"vector": [-1.8, 0.4, -1.8], "easing": "easeOutExpo"},
                            "0.48": {"vector": [0, 0, 0], "easing": "easeInOutCubic"},
                        }
                    },
                    "rail_right": {
                        "position": {
                            "0.0": {"vector": [0, 0, 0], "easing": "easeInOutSine"},
                            "0.18": {"vector": [1.8, 0.4, -1.8], "easing": "easeOutExpo"},
                            "0.48": {"vector": [0, 0, 0], "easing": "easeInOutCubic"},
                        }
                    },
                    "emitter_core": {
                        "scale": {
                            "0.0": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                            "0.2": {"vector": [1.48, 1.48, 1.3], "easing": "easeOutExpo"},
                            "0.5": {"vector": [1, 1, 1], "easing": "easeInOutSine"},
                        }
                    },
                },
                "sound_effects": {"0.1": {"effect": "gbe_charge"}},
                "particle_effects": {"0.18": {"effect": "spark_burst", "locator": ""}},
            },
        },
    }


def make_weapon_textures(key: str, body_rgb, accent_rgb, glow_rgb):
    rng = random.Random(hash(key) & 0xFFFFFFFF)
    img = Image.new("RGBA", (64, 64), (*body_rgb, 255))
    glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    gp = glow.load()

    # Brushed brutalist metal grain + panel seams across entire 64x64 UV sheet
    for y in range(64):
        for x in range(64):
            n = rng.randint(-10, 10)
            r, g, b = body_rgb
            if (x % 8 == 0) or (y % 8 == 0):
                n -= 16
            elif (x % 8 == 1) or (y % 8 == 1):
                n += 8
            px[x, y] = (clamp(r + n), clamp(g + n), clamp(b + n), 255)

    d = ImageDraw.Draw(img)
    gd = ImageDraw.Draw(glow)

    # Rail plates region (x: 20..44, y: 14..52) -> metallic accent
    d.rectangle([20, 14, 41, 50], fill=(*accent_rgb, 255))
    for y in range(16, 50, 4):
        d.line([20, y, 41, y], fill=shade(accent_rgb, 0.65))
        d.line([20, y + 1, 41, y + 1], fill=shade(accent_rgb, 1.2))
    # Subtle glowing side vent strips on rails
    for y in range(20, 46, 6):
        d.rectangle([26, y, 34, y + 1], fill=(*glow_rgb, 255))
        gd.rectangle([26, y, 34, y + 1], fill=(*glow_rgb, 255))

    # Grip & trim region (x: 0..19, y: 22..56) -> dark ribbed grip + accent rivets
    d.rectangle([0, 22, 19, 56], fill=shade(body_rgb, 0.72))
    for y in range(24, 54, 3):
        d.line([1, y, 18, y], fill=shade(body_rgb, 0.48))
    d.rectangle([0, 36, 19, 46], fill=(*accent_rgb, 255))

    # Emitter Core UV region (x: 42..63, y: 0..42) -> luminous high-energy plasma core!
    for y in range(0, 44):
        for x in range(42, 64):
            band = 0.85 + 0.15 * math.sin(y * 0.75 + x * 0.35)
            c = (clamp(glow_rgb[0] * band), clamp(glow_rgb[1] * band), clamp(glow_rgb[2] * band), 255)
            px[x, y] = c
            gp[x, y] = c
    # Bright white-hot inner filament lines
    for x in (48, 54, 58):
        d.line([x, 2, x, 40], fill=(255, 255, 255, 255))
        gd.line([x, 2, x, 40], fill=(255, 255, 255, 255))

    img.save(ASSETS / "textures" / "item" / f"{key}.png")
    glow.save(ASSETS / "textures" / "item" / f"{key}_glowmask.png")


def generate_expansion_weapons():
    for key, sil, body_rgb, acc_rgb, glow_rgb, fsound, fpart in EXPANSION_WEAPON_SPECS:
        save_json(ASSETS / "geo" / f"{key}.geo.json", build_weapon_geo(key, sil))
        save_json(ASSETS / "animations" / f"{key}.animation.json", build_weapon_animations(key, sil, fsound, fpart))
        make_weapon_textures(key, body_rgb, acc_rgb, glow_rgb)
        save_json(ASSETS / "models" / "item" / f"{key}.json", BUILTIN_ENTITY_DISPLAY)


# =============================================================================
# 3. GENERATE ALL 12 SCULPTED 3D GECKOLIB ARMOR SETS (48 PIECES + RECIPES!)
# =============================================================================
# (key, mat_id, pt_name, en_name, base_rgb, trim_rgb, glow_rgb, style)
ARMOR_SET_SPECS = [
    ("brutalist_shock", "mat_brutalist_alloy", "Choque Brutalista", "Brutalist Shock", (66, 70, 76), (132, 138, 146), (255, 198, 72), "heavy"),
    ("electro_fisher", "mat_fisher_mesh", "Pescador Elétrico", "Electro-Fisher", (54, 60, 68), (162, 128, 76), (76, 232, 255), "recon"),
    ("hydraulic_diver", "mat_hydraulic_plate", "Mergulhador Hidráulico", "Hydraulic Diver", (32, 64, 72), (108, 152, 158), (82, 255, 224), "diver"),
    ("victorian_steam", "mat_pressurized_bronze", "Vapor Vitoriano", "Victorian Steam", (72, 54, 40), (192, 148, 72), (255, 162, 58), "steam"),
    ("alabaster_praetor", "mat_quantum_marble", "Pretor de Alabastro", "Alabaster Praetor", (222, 218, 206), (198, 172, 108), (255, 226, 132), "knight"),
    ("megacity_cyber", "mat_megacity_fiber", "Ciber-Metrópole", "Cyber Megacity", (32, 36, 48), (112, 124, 152), (68, 240, 255), "cyber"),
    ("holo_phase", "mat_holo_prism", "Fase Holográfica", "Holo-Phase", (24, 52, 74), (102, 186, 228), (106, 252, 255), "cyber"),
    ("toha_heavy", "mat_toha_core", "Toha Heavy Industrial", "Toha Heavy Industrial", (74, 78, 84), (206, 142, 48), (255, 182, 56), "heavy"),
    ("tectonic_bastion", "mat_tectonic_slate", "Bastião Tectônico", "Tectonic Bastion", (48, 46, 52), (122, 92, 74), (255, 114, 54), "heavy"),
    ("silicon_carapace", "mat_silicon_chitin", "Carapaça de Silício", "Silicon Carapace", (36, 22, 30), (106, 46, 62), (255, 62, 104), "bio"),
    ("safeguard_lv9", "mat_safeguard_frame", "Salvaguarda Nível 9", "Safeguard Level 9", (226, 232, 238), (58, 66, 78), (255, 42, 72), "cyber"),
    ("horizon_abyssal", "mat_horizon_matter", "Horizonte Abissal", "Abyssal Horizon", (18, 18, 24), (78, 68, 108), (188, 92, 255), "knight"),
]


def build_armor_geo(set_key: str, style: str):
    # Exact GeckoLib 4 GeoArmorRenderer bones!
    head_cubes = [
        {"origin": [-4.0, 24.0, -4.0], "size": [8, 8, 8], "inflate": 0.55, "uv": [0, 0]},
        # Sculpted glowing visor strip
        {"origin": [-4.3, 26.8, -4.9], "size": [8.6, 2.2, 1.2], "uv": [40, 0]},
        # Chin / jaw guard
        {"origin": [-3.4, 23.6, -4.8], "size": [6.8, 2.4, 1.2], "uv": [0, 16]},
    ]
    if style in ("heavy", "diver"):
        head_cubes.append({"origin": [-4.8, 26.0, -2.0], "size": [1.4, 3.5, 4.0], "uv": [24, 16]})
        head_cubes.append({"origin": [3.4, 26.0, -2.0], "size": [1.4, 3.5, 4.0], "uv": [24, 16]})
        head_cubes.append({"origin": [-2.0, 32.4, -3.5], "size": [4.0, 1.5, 7.5], "uv": [0, 16]})
    elif style in ("cyber", "recon"):
        head_cubes.append({"origin": [-4.8, 28.0, 0.5], "size": [1.0, 6.2, 1.0], "uv": [40, 10]})
        head_cubes.append({"origin": [3.8, 28.0, 0.5], "size": [1.0, 6.2, 1.0], "uv": [40, 10]})
        head_cubes.append({"origin": [-2.5, 32.2, -4.4], "size": [5.0, 1.2, 8.6], "uv": [0, 16]})
    elif style in ("knight", "steam"):
        head_cubes.append({"origin": [-1.2, 32.2, -4.6], "size": [2.4, 3.6, 9.6], "uv": [0, 16]})
        head_cubes.append({"origin": [-4.9, 25.0, -1.0], "size": [1.2, 5.2, 2.6], "uv": [24, 16]})
        head_cubes.append({"origin": [3.7, 25.0, -1.0], "size": [1.2, 5.2, 2.6], "uv": [24, 16]})
    else:  # bio
        head_cubes.append({"origin": [-5.2, 30.0, -2.5], "size": [1.8, 5.2, 2.2], "uv": [24, 16]})
        head_cubes.append({"origin": [3.4, 30.0, -2.5], "size": [1.8, 5.2, 2.2], "uv": [24, 16]})

    body_cubes = [
        {"origin": [-4.0, 12.0, -2.0], "size": [8, 12, 4], "inflate": 0.55, "uv": [0, 20]},
        # Sculpted breastplate rib armor
        {"origin": [-4.6, 17.0, -3.2], "size": [9.2, 6.2, 1.6], "uv": [0, 36]},
        # Back reactor pack / power spine
        {"origin": [-3.2, 14.5, 2.2], "size": [6.4, 8.5, 2.6], "uv": [24, 24]},
        # Armored collar ring
        {"origin": [-4.4, 23.2, -2.6], "size": [8.8, 1.6, 5.2], "uv": [0, 44]},
    ]
    if style in ("heavy", "steam"):
        body_cubes.append({"origin": [-3.8, 22.0, 2.8], "size": [1.8, 5.5, 1.8], "uv": [24, 36]})
        body_cubes.append({"origin": [2.0, 22.0, 2.8], "size": [1.8, 5.5, 1.8], "uv": [24, 36]})

    core_pulse_cubes = [
        {"origin": [-1.8, 18.4, -3.8], "size": [3.6, 3.4, 1.0], "uv": [44, 0]},   # front chest reactor
        {"origin": [-1.6, 16.5, 4.4], "size": [3.2, 4.8, 0.8], "uv": [44, 10]},   # back reactor glow
    ]

    r_arm_cubes = [
        {"origin": [-8.0, 12.0, -2.0], "size": [4, 12, 4], "inflate": 0.45, "uv": [0, 20]},
        {"origin": [-9.2, 20.5, -2.8], "size": [5.2, 4.4, 5.6], "uv": [0, 36]},   # sculpted shoulder pauldron
        {"origin": [-8.8, 13.0, -2.6], "size": [4.8, 4.2, 5.2], "uv": [24, 24]},  # forearm gauntlet
    ]
    l_arm_cubes = [
        {"origin": [4.0, 12.0, -2.0], "size": [4, 12, 4], "inflate": 0.45, "uv": [0, 20]},
        {"origin": [4.0, 20.5, -2.8], "size": [5.2, 4.4, 5.6], "uv": [0, 36]},
        {"origin": [4.0, 13.0, -2.6], "size": [4.8, 4.2, 5.2], "uv": [24, 24]},
    ]

    r_leg_cubes = [
        {"origin": [-4.0, 0.0, -2.0], "size": [4, 12, 4], "inflate": 0.42, "uv": [0, 20]},
        {"origin": [-4.7, 5.2, -2.8], "size": [4.8, 4.5, 5.4], "uv": [0, 36]},    # thigh plate
        {"origin": [-4.4, 4.6, -3.2], "size": [4.0, 2.6, 1.0], "uv": [44, 0]},    # glowing knee actuator
    ]
    l_leg_cubes = [
        {"origin": [0.0, 0.0, -2.0], "size": [4, 12, 4], "inflate": 0.42, "uv": [0, 20]},
        {"origin": [-0.1, 5.2, -2.8], "size": [4.8, 4.5, 5.4], "uv": [0, 36]},
        {"origin": [0.4, 4.6, -3.2], "size": [4.0, 2.6, 1.0], "uv": [44, 0]},
    ]

    r_boot_cubes = [
        {"origin": [-4.0, 0.0, -2.0], "size": [4, 5.5, 4], "inflate": 0.58, "uv": [24, 24]},
        {"origin": [-4.4, 0.0, -3.6], "size": [4.8, 2.6, 2.0], "uv": [0, 44]},    # armored toe cap
        {"origin": [-4.9, 1.2, 1.6], "size": [1.4, 3.0, 1.6], "uv": [44, 10]},    # ankle thruster
    ]
    l_boot_cubes = [
        {"origin": [0.0, 0.0, -2.0], "size": [4, 5.5, 4], "inflate": 0.58, "uv": [24, 24]},
        {"origin": [-0.4, 0.0, -3.6], "size": [4.8, 2.6, 2.0], "uv": [0, 44]},
        {"origin": [3.5, 1.2, 1.6], "size": [1.4, 3.0, 1.6], "uv": [44, 10]},
    ]

    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.armor_{set_key}",
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 2.4,
                "visible_bounds_height": 3.0,
                "visible_bounds_offset": [0, 1.2, 0],
            },
            "bones": [
                {"name": "armorHead", "pivot": [0, 24, 0], "cubes": head_cubes},
                {"name": "armorBody", "pivot": [0, 24, 0], "cubes": body_cubes},
                {"name": "core_pulse", "parent": "armorBody", "pivot": [0, 20, 0], "cubes": core_pulse_cubes},
                {"name": "armorRightArm", "pivot": [-5, 22, 0], "cubes": r_arm_cubes},
                {"name": "armorLeftArm", "pivot": [5, 22, 0], "cubes": l_arm_cubes},
                {"name": "armorRightLeg", "pivot": [-2, 12, 0], "cubes": r_leg_cubes},
                {"name": "armorLeftLeg", "pivot": [2, 12, 0], "cubes": l_leg_cubes},
                {"name": "armorRightBoot", "pivot": [-2, 12, 0], "cubes": r_boot_cubes},
                {"name": "armorLeftBoot", "pivot": [2, 12, 0], "cubes": l_boot_cubes},
            ],
        }],
    }


def build_armor_animation(set_key: str):
    return {
        "format_version": "1.8.0",
        "animations": {
            f"animation.armor_{set_key}.idle": {
                "animation_length": 2.4,
                "loop": True,
                "bones": {
                    "core_pulse": {
                        "scale": {
                            "0.0": {"vector": [1.0, 1.0, 1.0], "easing": "easeInOutSine"},
                            "1.2": {"vector": [1.1, 1.1, 1.14], "easing": "easeInOutSine"},
                            "2.4": {"vector": [1.0, 1.0, 1.0], "easing": "easeInOutSine"},
                        }
                    }
                },
            }
        },
    }


def make_armor_textures(set_key: str, base_rgb, trim_rgb, glow_rgb):
    rng = random.Random(hash("armor_" + set_key) & 0xFFFFFFFF)
    img = Image.new("RGBA", (64, 64), (*base_rgb, 255))
    glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    gp = glow.load()

    for y in range(64):
        for x in range(64):
            n = rng.randint(-9, 9)
            r, g, b = base_rgb
            if x % 8 == 0 or y % 8 == 0:
                n -= 18
            px[x, y] = (clamp(r + n), clamp(g + n), clamp(b + n), 255)

    d = ImageDraw.Draw(img)
    gd = ImageDraw.Draw(glow)

    # Secondary trim plates (x: 0..38, y: 36..58) and (x: 24..40, y: 16..42)
    d.rectangle([0, 36, 36, 58], fill=(*trim_rgb, 255))
    d.rectangle([24, 16, 39, 36], fill=shade(trim_rgb, 0.85))
    for y in range(38, 58, 4):
        d.line([0, y, 36, y], fill=shade(trim_rgb, 0.62))
        d.line([0, y + 1, 36, y + 1], fill=shade(trim_rgb, 1.18))

    # Emissive visor + chest reactor + knee/thruster UV region (x: 40..63, y: 0..40)
    for y in range(0, 42):
        for x in range(40, 64):
            p = 0.84 + 0.16 * math.sin(y * 0.6 + x * 0.4)
            c = (clamp(glow_rgb[0] * p), clamp(glow_rgb[1] * p), clamp(glow_rgb[2] * p), 255)
            px[x, y] = c
            gp[x, y] = c
    d.line([48, 2, 48, 38], fill=(255, 255, 255, 255))
    gd.line([48, 2, 48, 38], fill=(255, 255, 255, 255))

    img.save(ASSETS / "textures" / "armor" / f"{set_key}.png")
    glow.save(ASSETS / "textures" / "armor" / f"{set_key}_glowmask.png")


# =============================================================================
# 4. 3D BLOCKBENCH JSON ITEM MODELS (ARMOR PIECES, TOOLS, GADGETS, MATERIALS, CONSUMABLES!)
# =============================================================================
def make_3d_item_atlas_texture(item_id: str, main_rgb, trim_rgb, glow_rgb):
    """Generates a structured 32x32 3-zone palette texture (0..15 main armor/metal, 16..31 trim, bottom 16..31 glow)."""
    rng = random.Random(hash("tex3d_" + item_id) & 0xFFFFFFFF)
    img = Image.new("RGBA", (32, 32), (*main_rgb, 255))
    px = img.load()
    for y in range(32):
        for x in range(32):
            if y < 16 and x < 16:
                rgb = main_rgb
            elif y < 16 and x >= 16:
                rgb = trim_rgb
            elif y >= 16 and x < 16:
                rgb = shade(main_rgb, 0.65)[:3]
            else:
                rgb = glow_rgb
            n = rng.randint(-10, 10)
            if x % 4 == 0 or y % 4 == 0:
                n -= 12
            px[x, y] = (clamp(rgb[0] + n), clamp(rgb[1] + n), clamp(rgb[2] + n), 255)
    img.save(ASSETS / "textures" / "item" / f"{item_id}.png")


def box(f, t, zone="main"):
    """Helper to create a Blockbench cuboid mapped to one of the 4 UV quadrants of a 32x32 item texture."""
    uv_map = {
        "main": [1, 1, 7, 7],
        "trim": [9, 1, 15, 7],
        "dark": [1, 9, 7, 15],
        "glow": [9, 9, 15, 15],
    }
    uv = uv_map[zone]
    return {
        "from": f,
        "to": t,
        "faces": {
            "north": {"uv": uv, "texture": "#0"},
            "east": {"uv": uv, "texture": "#0"},
            "south": {"uv": uv, "texture": "#0"},
            "west": {"uv": uv, "texture": "#0"},
            "up": {"uv": uv, "texture": "#0"},
            "down": {"uv": uv, "texture": "#0"},
        },
    }


ITEM_3D_DISPLAY_STANDARD = {
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 2.0, 0.5], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 2.0, 0.5], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [0, -25, 0], "translation": [0, 2.5, 0], "scale": [0.58, 0.58, 0.58]},
    "firstperson_lefthand": {"rotation": [0, -25, 0], "translation": [0, 2.5, 0], "scale": [0.58, 0.58, 0.58]},
    "gui": {"rotation": [28, 38, 0], "translation": [0, 0, 0], "scale": [0.85, 0.85, 0.85]},
    "ground": {"translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
    "fixed": {"rotation": [0, 180, 0], "scale": [0.75, 0.75, 0.75]},
}


def save_3d_item_model(item_id: str, elements, main_rgb, trim_rgb, glow_rgb, display=None):
    make_3d_item_atlas_texture(item_id, main_rgb, trim_rgb, glow_rgb)
    model = {
        "credit": "PALIMPSEST 3D Cyber-Brutalist Asset",
        "texture_size": [32, 32],
        "textures": {"0": f"palimpsest:item/{item_id}", "particle": f"palimpsest:item/{item_id}"},
        "elements": elements,
        "display": display or ITEM_3D_DISPLAY_STANDARD,
    }
    save_json(ASSETS / "models" / "item" / f"{item_id}.json", model)


def armor_slot_elements(slot: str):
    if slot == "helmet":
        return [
            box([3, 3, 3], [13, 13, 13], "main"),
            box([2.5, 7, 2.2], [13.5, 10, 3.6], "glow"),   # visor
            box([4, 13, 4], [12, 14.5, 12], "trim"),       # top crest
            box([2, 6, 6], [3, 14, 8], "trim"),            # antenna L
            box([13, 6, 6], [14, 14, 8], "trim"),          # antenna R
        ]
    elif slot == "chestplate":
        return [
            box([3, 2, 5], [13, 14, 11], "main"),
            box([0.5, 9, 4.5], [3.5, 14.5, 11.5], "trim"), # pauldron L
            box([12.5, 9, 4.5], [15.5, 14.5, 11.5], "trim"), # pauldron R
            box([6, 7.5, 4.2], [10, 11.5, 5.2], "glow"),   # chest reactor
            box([5, 4, 11], [11, 13, 13.5], "dark"),       # back power pack
        ]
    elif slot == "leggings":
        return [
            box([3, 11, 5], [13, 14, 11], "trim"),         # tactical belt
            box([6.5, 11.5, 4.4], [9.5, 13.5, 5.2], "glow"), # belt buckle
            box([3, 2, 5.5], [7.4, 11, 10.5], "main"),     # thigh L
            box([8.6, 2, 5.5], [13, 11, 10.5], "main"),    # thigh R
            box([3.5, 5, 4.8], [7, 7.5, 5.6], "glow"),     # knee L
            box([9, 5, 4.8], [12.5, 7.5, 5.6], "glow"),    # knee R
        ]
    else:  # boots
        return [
            box([2.5, 1, 5], [7.2, 10, 11], "main"),
            box([8.8, 1, 5], [13.5, 10, 11], "main"),
            box([2.2, 1, 3.2], [7.4, 4.2, 5.4], "trim"),   # toe L
            box([8.6, 1, 3.2], [13.8, 4.2, 5.4], "trim"),  # toe R
            box([2.8, 3, 10.8], [6.8, 6.5, 12.2], "glow"), # thruster L
            box([9.2, 3, 10.8], [13.2, 6.5, 12.2], "glow"), # thruster R
        ]


def generate_armors_and_recipes():
    for set_key, mat_id, pt_name, en_name, base_rgb, trim_rgb, glow_rgb, style in ARMOR_SET_SPECS:
        save_json(ASSETS / "geo" / f"armor_{set_key}.geo.json", build_armor_geo(set_key, style))
        save_json(ASSETS / "animations" / f"armor_{set_key}.animation.json", build_armor_animation(set_key))
        make_armor_textures(set_key, base_rgb, trim_rgb, glow_rgb)

        for slot, pattern in [
            ("helmet", ["MMM", "M M"]),
            ("chestplate", ["M M", "MSM", "MMM"]),
            ("leggings", ["MMM", "M M", "S S"]),
            ("boots", ["M M", "S S"]),
        ]:
            piece_id = f"{set_key}_{slot}"
            save_3d_item_model(piece_id, armor_slot_elements(slot), base_rgb, trim_rgb, glow_rgb)
            recipe = {
                "type": "minecraft:crafting_shaped",
                "pattern": pattern,
                "key": {
                    "M": {"item": f"palimpsest:{mat_id}"},
                    "S": {"item": "palimpsest:structural_scrap"},
                },
                "result": {"id": f"palimpsest:{piece_id}", "count": 1},
            }
            if slot == "helmet":
                recipe["key"].pop("S")
            save_json(DATA / "recipe" / f"{piece_id}.json", recipe)

    # Also upgrade the original 4 Exosuit armor pieces to 3D Blockbench item models!
    for slot in ("helmet", "chestplate", "leggings", "boots"):
        save_3d_item_model(f"exosuit_{slot}", armor_slot_elements(slot), (46, 52, 62), (176, 148, 92), (76, 232, 255))


def generate_3d_tools_materials_consumables():
    # --- 5 BRAND-NEW 3D EXPLORATION TOOLS + CRAFTING RECIPES ---
    save_3d_item_model("structural_plasma_saw", [
        box([6.5, 2, 10], [9.5, 7, 14], "dark"),          # handle
        box([5.5, 5, 5], [10.5, 10, 12], "main"),         # motor housing
        box([5, 10, 7], [11, 11.5, 9], "trim"),           # top guard grip
        box([7.3, 3.5, 0.5], [8.7, 11.5, 7.5], "glow"),   # circular plasma disk
        box([6.5, 8.5, 2], [9.5, 11.2, 6], "trim"),       # upper blade shroud
    ], (58, 62, 68), (186, 134, 58), (255, 148, 42))

    save_3d_item_model("mag_climbing_claws", [
        box([4.5, 3, 8], [11.5, 9, 14], "main"),          # forearm cuff
        box([5.5, 4, 6], [10.5, 8, 9], "trim"),           # magnetic coil ring
        box([5, 6.5, 1], [6.4, 8.2, 7], "glow"),          # claw prong 1
        box([7.3, 7.2, 0.5], [8.7, 8.8, 7], "glow"),      # claw prong 2
        box([9.6, 6.5, 1], [11, 8.2, 7], "glow"),         # claw prong 3
    ], (42, 48, 58), (156, 168, 182), (74, 240, 255))

    save_3d_item_model("deployable_bridge_gun", [
        box([6.5, 1.5, 9.5], [9.5, 6.5, 12.5], "dark"),   # pistol grip
        box([5.5, 6, 4.5], [10.5, 10.5, 13], "main"),     # emitter barrel
        box([2.5, 6.8, 2], [13.5, 9.8, 5.5], "trim"),     # wide holographic bridge projector bar
        box([3.5, 7.5, 1.2], [12.5, 9.0, 2.4], "glow"),   # projection lens strip
    ], (38, 46, 58), (112, 146, 178), (82, 248, 255))

    save_3d_item_model("kinetic_breach_charge", [
        box([3, 3, 5], [13, 13, 11], "main"),             # heavy explosive brick
        box([2.4, 2.4, 6], [4.6, 4.6, 10], "trim"),       # clamp 1
        box([11.4, 2.4, 6], [13.6, 4.6, 10], "trim"),     # clamp 2
        box([2.4, 11.4, 6], [4.6, 13.6, 10], "trim"),     # clamp 3
        box([11.4, 11.4, 6], [13.6, 13.6, 10], "trim"),   # clamp 4
        box([5.8, 5.8, 4.2], [10.2, 10.2, 11.8], "glow"), # central detonator ring
    ], (52, 48, 46), (168, 124, 52), (255, 76, 48))

    save_3d_item_model("structural_survey_scanner", [
        box([3.5, 2, 6.5], [12.5, 11, 9.5], "main"),      # handheld chassis
        box([4.5, 4, 5.8], [11.5, 9.8, 6.6], "glow"),     # glowing radar display
        box([11, 11, 7.2], [12.2, 15.5, 8.4], "trim"),    # telescopic antenna
        box([10.4, 14.5, 6.6], [12.8, 15.8, 9.0], "glow"), # radar tip
    ], (40, 48, 54), (164, 152, 116), (86, 255, 182))

    # 5 Tool Crafting Recipes
    tool_recipes = [
        ("structural_plasma_saw", [" Q ", "SSS", " D "], {"Q": "palimpsest:quantum_core", "S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor"}),
        ("mag_climbing_claws", ["S S", "SDS", " B "], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "B": "palimpsest:brass_alloy"}),
        ("deployable_bridge_gun", ["DDD", "SQS", " S "], {"Q": "palimpsest:quantum_core", "S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor"}),
        ("kinetic_breach_charge", ["SBS", "BQB", "SBS"], {"Q": "palimpsest:energy_cell", "S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"}),
        ("structural_survey_scanner", [" D ", "SQS", " S "], {"Q": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap", "D": "palimpsest:energy_cell"}),
    ]
    for tid, pat, keymap in tool_recipes:
        save_json(DATA / "recipe" / f"{tid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pat,
            "key": {k: {"item": v} for k, v in keymap.items()},
            "result": {"id": f"palimpsest:{tid}", "count": 4 if tid == "kinetic_breach_charge" else 1},
        })

    # --- 12 EXCLUSIVE SECTOR PROGRESSION MATERIALS (3D Ingots / Cores / Prisms!) ---
    mat_styles = [
        ("mat_brutalist_alloy", (78, 82, 88), (154, 160, 168), (255, 198, 72), "ingot"),
        ("mat_fisher_mesh", (58, 66, 76), (178, 138, 76), (76, 234, 255), "plate"),
        ("mat_hydraulic_plate", (38, 76, 84), (118, 166, 174), (82, 255, 224), "plate"),
        ("mat_pressurized_bronze", (92, 68, 42), (208, 162, 76), (255, 164, 58), "ingot"),
        ("mat_quantum_marble", (228, 224, 212), (204, 178, 112), (255, 232, 138), "prism"),
        ("mat_megacity_fiber", (38, 44, 58), (122, 138, 168), (68, 240, 255), "coil"),
        ("mat_holo_prism", (30, 62, 86), (116, 196, 236), (108, 255, 255), "prism"),
        ("mat_toha_core", (76, 82, 88), (212, 146, 48), (255, 188, 56), "core"),
        ("mat_tectonic_slate", (52, 48, 56), (132, 98, 76), (255, 118, 54), "plate"),
        ("mat_silicon_chitin", (42, 26, 36), (116, 52, 68), (255, 62, 108), "prism"),
        ("mat_safeguard_frame", (228, 234, 240), (62, 70, 82), (255, 42, 74), "core"),
        ("mat_horizon_matter", (20, 18, 28), (88, 74, 122), (192, 96, 255), "core"),
    ]
    for mid, c1, c2, c3, shape in mat_styles:
        if shape == "ingot":
            els = [box([3, 4, 5], [13, 9, 11], "main"), box([4, 9, 6], [12, 11, 10], "trim"), box([5, 6, 4.6], [11, 8, 11.4], "glow")]
        elif shape == "plate":
            els = [box([2, 5, 2], [14, 9, 14], "main"), box([3.5, 9, 3.5], [12.5, 10.5, 12.5], "trim"), box([6, 10, 6], [10, 11.2, 10], "glow")]
        elif shape == "prism":
            els = [box([5, 2, 5], [11, 14, 11], "main"), box([4, 5, 4], [12, 11, 12], "trim"), box([6, 3, 6], [10, 13, 10], "glow")]
        elif shape == "coil":
            els = [box([3, 3, 5], [13, 13, 11], "dark"), box([4, 4, 4], [12, 12, 12], "trim"), box([5.5, 5.5, 3.4], [10.5, 10.5, 12.6], "glow")]
        else:  # core
            els = [box([4, 4, 4], [12, 12, 12], "glow"), box([3, 3, 3], [5.5, 13, 5.5], "main"), box([10.5, 3, 10.5], [13, 13, 13], "main"), box([3, 3, 10.5], [5.5, 13, 13], "trim"), box([10.5, 3, 3], [13, 13, 5.5], "trim")]
        save_3d_item_model(mid, els, c1, c2, c3)

    # --- 4 BLAME! GADGETS + GRAV HARNESS + SECTOR TRANSLOCATOR ---
    save_3d_item_model("killy_regen_implant", [
        box([5, 2, 5], [11, 14, 11], "main"),
        box([6, 4, 4.4], [10, 12, 11.6], "glow"),
        box([4.2, 12, 4.2], [11.8, 14.5, 11.8], "trim"),
        box([4.2, 1.5, 4.2], [11.8, 3.5, 11.8], "trim"),
    ], (42, 48, 56), (178, 186, 196), (72, 255, 154))

    save_3d_item_model("cibo_holo_decoy", [
        box([3, 2, 3], [13, 5.5, 13], "main"),
        box([4.5, 5.5, 4.5], [11.5, 8.5, 11.5], "trim"),
        box([6, 8.5, 6], [10, 13.5, 10], "glow"),
    ], (38, 46, 58), (154, 188, 214), (82, 246, 255))

    save_3d_item_model("emp_grenade", [
        box([5, 2, 5], [11, 12, 11], "main"),
        box([4.4, 4.5, 4.4], [11.6, 6.2, 11.6], "glow"),
        box([4.4, 8.0, 4.4], [11.6, 9.7, 11.6], "glow"),
        box([6, 12, 6], [10, 14.5, 10], "trim"),
    ], (44, 48, 54), (192, 138, 62), (82, 232, 255))

    save_3d_item_model("net_gene_scanner", [
        box([3.5, 3, 5], [12.5, 10, 12], "main"),
        box([4.2, 5, 3.6], [7.4, 8.5, 5.5], "glow"),
        box([8.6, 5, 3.6], [11.8, 8.5, 5.5], "glow"),
        box([5, 10, 7], [11, 12, 10], "trim"),
    ], (42, 46, 54), (198, 168, 92), (255, 224, 96))

    save_3d_item_model("grav_harness", [
        box([2, 6, 4], [14, 10, 12], "main"),
        box([5.5, 5.2, 3.2], [10.5, 10.8, 5.0], "glow"),  # central grav ring
        box([1.2, 5.5, 5.5], [3.2, 10.5, 10.5], "trim"),  # left thruster
        box([12.8, 5.5, 5.5], [14.8, 10.5, 10.5], "trim"), # right thruster
    ], (36, 42, 52), (176, 186, 198), (78, 242, 255))

    save_3d_item_model("sector_translocator", [
        box([3.5, 2, 3.5], [12.5, 5, 12.5], "main"),
        box([3.5, 5, 3.5], [5.2, 12, 5.2], "trim"),
        box([10.8, 5, 3.5], [12.5, 12, 5.2], "trim"),
        box([3.5, 5, 10.8], [5.2, 12, 12.5], "trim"),
        box([10.8, 5, 10.8], [12.5, 12, 12.5], "trim"),
        box([6, 6.5, 6], [10, 12.5, 10], "glow"),
    ], (34, 40, 52), (192, 164, 96), (82, 244, 255))

    # --- 20 EXISTING TOOLS, CONSUMABLES, SALVAGE MATERIALS & BOSS RELICS -> 3D BLOCKBENCH MODELS! ---
    existing_3d_specs = [
        ("plasma_drill", (54, 58, 66), (176, 124, 54), (255, 146, 48), [
            box([6.5, 1.5, 9], [9.5, 6.5, 12], "dark"),
            box([5, 6, 5], [11, 11, 13], "main"),
            box([6, 6.8, 2], [10, 10.2, 5], "trim"),
            box([7, 7.6, 0.2], [9, 9.4, 2.5], "glow"),
        ]),
        ("tactical_flashlight", (44, 48, 54), (144, 152, 162), (255, 246, 184), [
            box([6, 6, 4], [10, 10, 14], "main"),
            box([5.2, 5.2, 1.5], [10.8, 10.8, 4.5], "trim"),
            box([5.8, 5.8, 1.0], [10.2, 10.2, 1.8], "glow"),
        ]),
        ("energy_cell", (40, 48, 56), (156, 168, 178), (74, 242, 255), [
            box([4.5, 2, 4.5], [11.5, 14, 11.5], "main"),
            box([5.5, 4, 4.0], [10.5, 12, 12.0], "glow"),
            box([4, 12.5, 4], [12, 14.5, 12], "trim"),
            box([4, 1.5, 4], [12, 3.5, 12], "trim"),
        ]),
        ("med_injector", (210, 216, 222), (186, 46, 56), (78, 255, 154), [
            box([6.5, 3, 6.5], [9.5, 11, 9.5], "glow"),
            box([5.8, 9.5, 5.8], [10.2, 13, 10.2], "main"),
            box([7.4, 0.5, 7.4], [8.6, 3.5, 8.6], "trim"),
            box([6, 13, 6], [10, 14.5, 10], "trim"),
        ]),
        ("condensed_canteen", (56, 68, 76), (144, 158, 168), (82, 224, 255), [
            box([4, 2, 5.5], [12, 11.5, 10.5], "main"),
            box([6.5, 11.5, 6.5], [9.5, 14, 9.5], "trim"),
            box([5, 5, 5.0], [11, 9, 11.0], "glow"),
        ]),
        ("ration_bar", (132, 118, 92), (192, 168, 114), (222, 198, 126), [
            box([3, 5.5, 4.5], [13, 9.5, 11.5], "main"),
            box([2.6, 5.2, 4.2], [5.5, 9.8, 11.8], "trim"),
            box([10.5, 5.2, 4.2], [13.4, 9.8, 11.8], "trim"),
        ]),
        ("synthetic_stew", (72, 76, 82), (186, 128, 62), (242, 178, 76), [
            box([3, 3, 3], [13, 8, 13], "main"),
            box([4, 7.5, 4], [12, 9.2, 12], "glow"),
            box([2.5, 6.5, 6], [13.5, 8.2, 10], "trim"),
        ]),
        ("edible_biolum_mushroom", (44, 62, 68), (118, 198, 186), (82, 255, 228), [
            box([6.5, 2, 6.5], [9.5, 8, 9.5], "main"),
            box([3.5, 7.5, 3.5], [12.5, 12, 12.5], "glow"),
            box([5, 11.5, 5], [11, 13.5, 11], "trim"),
        ]),
        ("purified_algae", (34, 88, 78), (82, 176, 152), (96, 255, 212), [
            box([4, 3, 4], [12, 11, 12], "main"),
            box([5, 5, 5], [11, 13, 11], "glow"),
            box([3.5, 2, 3.5], [12.5, 4.2, 12.5], "trim"),
        ]),
        ("ruin_sprout_salad", (72, 96, 62), (188, 178, 144), (146, 232, 118), [
            box([3, 3, 3], [13, 7.5, 13], "trim"),
            box([4, 7, 4], [12, 10.5, 12], "main"),
            box([5.5, 9.5, 5.5], [10.5, 12, 10.5], "glow"),
        ]),
        ("biosynth_meat", (128, 56, 52), (186, 124, 102), (222, 118, 104), [
            box([3, 4, 4.5], [13, 9.5, 11.5], "main"),
            box([4.5, 9, 5.5], [11.5, 10.8, 10.5], "trim"),
            box([6, 5.5, 4.0], [10, 8.0, 12.0], "glow"),
        ]),
        ("structural_scrap", (78, 82, 88), (138, 142, 148), (112, 118, 126), [
            box([2, 4, 5], [14, 7.5, 11], "main"),
            box([4, 7.5, 3], [12, 10.5, 13], "trim"),
            box([6, 3, 6], [10, 11.5, 10], "dark"),
        ]),
        ("brass_alloy", (118, 92, 48), (206, 166, 78), (242, 206, 112), [
            box([3, 4, 5], [13, 9, 11], "main"),
            box([4, 9, 6], [12, 11, 10], "trim"),
        ]),
        ("data_conductor", (42, 48, 58), (154, 122, 68), (74, 236, 255), [
            box([3, 5, 3], [13, 11, 13], "main"),
            box([4.5, 4, 4.5], [11.5, 12, 11.5], "glow"),
            box([2.5, 7, 2.5], [13.5, 9, 13.5], "trim"),
        ]),
        ("quantum_core", (36, 42, 54), (188, 164, 96), (92, 248, 255), [
            box([4.5, 4.5, 4.5], [11.5, 11.5, 11.5], "glow"),
            box([3, 3, 3], [6, 13, 6], "main"),
            box([10, 3, 10], [13, 13, 13], "main"),
            box([3, 3, 10], [6, 13, 13], "trim"),
            box([10, 3, 3], [13, 13, 6], "trim"),
        ]),
        ("memory_shard", (36, 56, 74), (168, 186, 212), (108, 244, 255), [
            box([5.5, 2, 5.5], [10.5, 14, 10.5], "glow"),
            box([4.5, 4, 6.5], [11.5, 11, 9.5], "trim"),
        ]),
        ("gene_injector", (48, 52, 62), (202, 168, 84), (255, 218, 92), [
            box([6, 3, 6], [10, 11, 10], "glow"),
            box([5, 10, 5], [11, 14, 11], "main"),
            box([7.2, 0.5, 7.2], [8.8, 3.5, 8.8], "trim"),
        ]),
        ("classical_seal", (218, 212, 196), (196, 166, 94), (255, 224, 126), [
            box([3, 3, 6], [13, 13, 10], "main"),
            box([4.5, 4.5, 5.2], [11.5, 11.5, 10.8], "trim"),
            box([6, 6, 4.8], [10, 10, 11.2], "glow"),
        ]),
        ("victorian_core", (84, 62, 42), (196, 150, 72), (255, 136, 46), [
            box([3.5, 3.5, 3.5], [12.5, 12.5, 12.5], "main"),
            box([2.5, 6.5, 2.5], [13.5, 9.5, 13.5], "trim"),
            box([5.5, 5.5, 2.8], [10.5, 10.5, 13.2], "glow"),
        ]),
        ("aquatic_pearl", (24, 68, 76), (86, 178, 184), (82, 255, 232), [
            box([4, 4, 4], [12, 12, 12], "glow"),
            box([3, 6, 3], [13, 10, 13], "trim"),
            box([6, 3, 6], [10, 13, 10], "main"),
        ]),
    ]
    for iid, c1, c2, c3, els in existing_3d_specs:
        save_3d_item_model(iid, els, c1, c2, c3)


# =============================================================================
# 5. GENERATE ALL 18 ARTISTIC SECTOR PREVIEW THUMBNAILS (160x90 PNG)
# =============================================================================
SECTOR_KEYS = [
    "brutalist_industrial", "classical_ruins", "gothic_victorian", "aquatic_aqueducts",
    "vertical_elevators", "labyrinth_stairs", "abyssal_void", "megadeck_expanse",
    "monolith_field", "conduit_jungle", "tectonic_fissure", "service_shafts",
    "holographic_sector", "corrupted_infection", "cyber_megacity", "ivory_citadel",
    "black_horizon", "obsidian_expanse",
]


def generate_sector_thumbnails():
    W, H = 160, 90
    for key in SECTOR_KEYS:
        img = Image.new("RGBA", (W, H), (14, 16, 20, 255))
        d = ImageDraw.Draw(img)
        rng = random.Random(hash("thumb_" + key) & 0xFFFFFFFF)

        if key == "cyber_megacity":
            # Image 2: Dark subterranean commercial atrium with giant sloped monolith panels & glowing neon signage!
            for y in range(H):
                v = int(12 + 16 * (y / H))
                d.line([0, y, W, y], fill=(v, v + 3, v + 8, 255))
            # Giant angled brutalist side walls
            d.polygon([(0, 0), (54, 0), (32, 90), (0, 90)], fill=(34, 38, 46, 255))
            d.polygon([(160, 0), (106, 0), (128, 90), (160, 90)], fill=(30, 34, 42, 255))
            # Recessed central bridge & grand staircase
            d.polygon([(58, 90), (102, 90), (88, 34), (72, 34)], fill=(48, 52, 60, 255))
            for sy in range(40, 90, 4):
                w = int(8 + (sy - 34) * 0.34)
                d.line([80 - w, sy, 80 + w, sy], fill=(18, 22, 28, 255))
            # Neon cyan & amber commercial signboards along the atrium!
            for sx, sy, sw, sh, col in [
                (8, 20, 28, 10, (68, 236, 255)), (10, 46, 24, 12, (255, 190, 68)),
                (122, 16, 30, 10, (255, 76, 118)), (126, 42, 26, 14, (78, 246, 255)),
                (64, 14, 32, 8, (255, 220, 110)),
            ]:
                d.rectangle([sx, sy, sx + sw, sy + sh], fill=(14, 18, 24, 255), outline=(*col, 255))
                d.line([sx + 3, sy + sh // 2, sx + sw - 3, sy + sh // 2], fill=(*col, 255))

        elif key == "ivory_citadel":
            # Image 3: Stark luminous white arched canyon with parabolic sky bridges & pale mist!
            for y in range(H):
                v = int(206 + 34 * (1 - y / H))
                d.line([0, y, W, y], fill=(v, v - 3, v - 8, 255))
            # Sheer stark white cliffs left & right with dark colonnade arches
            d.rectangle([0, 0, 48, 90], fill=(238, 236, 230, 255))
            d.rectangle([118, 0, 160, 90], fill=(230, 228, 222, 255))
            for ax in range(4, 44, 10):
                d.rectangle([ax, 14, ax + 6, 32], fill=(42, 44, 48, 255))
                d.rectangle([ax, 46, ax + 6, 66], fill=(48, 50, 56, 255))
            # Sweeping parabolic arched bridges across the abyss
            for by in (28, 52, 74):
                d.line([48, by, 118, by - 4], fill=(82, 82, 86, 255), width=4)
                d.arc([48, by - 2, 118, by + 26], 180, 360, fill=(64, 64, 70, 255), width=3)
            # Pale mist ribbons drifting across the lower canyon
            for my in (60, 68, 78):
                d.line([10, my, 150, my - 5], fill=(252, 252, 255, 200), width=2)

        elif key == "black_horizon":
            # Image 4: Pitch-black void sky + pale cracked megastructure crust + colossal tilted spire!
            d.rectangle([0, 0, W, H], fill=(4, 4, 6, 255))
            # Giant tilted dark-slate spire rising off the top of the frame
            d.polygon([(38, 0), (54, 0), (66, 78), (48, 78)], fill=(42, 44, 50, 255))
            d.line([(38, 0), (48, 78)], fill=(120, 124, 134, 255))
            # Broken tilted concrete cubes & drums on the right
            d.polygon([(114, 34), (150, 26), (158, 74), (122, 76)], fill=(168, 170, 174, 255))
            d.rectangle([94, 48, 112, 74], fill=(138, 140, 146, 255))
            # Pale cracked megastructure crust floor with central abyss fissure
            d.polygon([(0, 68), (58, 72), (46, 90), (0, 90)], fill=(186, 188, 192, 255))
            d.polygon([(68, 70), (160, 58), (160, 90), (56, 90)], fill=(198, 200, 204, 255))
            d.line([(58, 72), (46, 90)], fill=(8, 8, 12, 255), width=3)

        elif key == "obsidian_expanse":
            # Image 5: Pitch-black zenith + sweeping flat gray-black plain + solitary tilted white concrete tower!
            d.rectangle([0, 0, W, H], fill=(3, 3, 5, 255))
            # Sweeping industrial grid horizon plain
            d.polygon([(0, 58), (160, 52), (160, 90), (0, 90)], fill=(76, 78, 84, 255))
            for gx in range(-40, 200, 22):
                d.line([(80, 55), (gx, 90)], fill=(42, 44, 48, 255))
            # Distant ribbed steel mega-tunnel on left horizon
            d.arc([-10, 48, 42, 72], 180, 360, fill=(32, 34, 38, 255), width=6)
            # Solitary tilted stark-white bastion tower on the right
            d.polygon([(104, 18), (144, 14), (156, 90), (118, 90)], fill=(232, 234, 238, 255))
            d.polygon([(104, 18), (118, 90), (112, 90), (98, 24)], fill=(154, 158, 166, 255))
            d.rectangle([130, 8, 142, 16], fill=(210, 212, 218, 255))  # rooftop bulkhead

        elif key == "megadeck_expanse":
            # High-energy storm plain with colossal sloped pylons & bright lightning bolts!
            for y in range(H):
                v = int(28 + 26 * (y / H))
                d.line([0, y, W, y], fill=(v, v + 2, v + 8, 255))
            d.rectangle([0, 58, W, H], fill=(74, 78, 86, 255))
            d.polygon([(20, 14), (54, 14), (66, 58), (30, 58)], fill=(152, 156, 164, 255))
            d.polygon([(106, 22), (126, 22), (132, 58), (112, 58)], fill=(116, 120, 128, 255))
            # Jagged white-cyan lightning strikes!
            for lx in (14, 88, 142):
                pts = [(lx, 0), (lx + 6, 18), (lx - 4, 34), (lx + 5, 50), (lx - 2, 62)]
                d.line(pts, fill=(140, 244, 255, 255), width=3)
                d.line(pts, fill=(255, 255, 255, 255), width=1)

        elif key == "conduit_jungle":
            # Image 1: Intertwined colossal metallic pipes & slim suspended walkway!
            d.rectangle([0, 0, W, H], fill=(28, 32, 36, 255))
            for i in range(9):
                x0 = rng.randint(-10, W)
                y0 = rng.randint(-10, H)
                x1 = rng.randint(0, W + 10)
                y1 = rng.randint(0, H + 10)
                c = 58 + i * 8
                d.line([(x0, y0), (x1, y1)], fill=(c, c + 4, c + 6, 255), width=12)
                d.line([(x0, y0), (x1, y1)], fill=(c + 26, c + 28, c + 30, 255), width=3)
            d.line([(20, 58), (144, 82)], fill=(20, 22, 26, 255), width=6)
            d.line([(20, 55), (144, 79)], fill=(96, 228, 255, 255), width=1)

        elif key == "holographic_sector":
            d.rectangle([0, 0, W, H], fill=(6, 16, 28, 255))
            for x in range(0, W, 14):
                d.line([(x, 0), (x, H)], fill=(18, 92, 128, 255))
            for y in range(0, H, 12):
                d.line([(0, y), (W, y)], fill=(18, 92, 128, 255))
            d.rectangle([24, 52, 136, 70], outline=(82, 252, 255, 255), width=2)
            d.rectangle([62, 54, 96, 68], fill=(255, 48, 86, 140), outline=(255, 76, 108, 255))  # fake floor warning!

        elif key == "corrupted_infection":
            d.rectangle([0, 0, W, H], fill=(18, 8, 16, 255))
            for _ in range(28):
                rx, ry = rng.randint(0, 140), rng.randint(0, 80)
                rw, rh = rng.randint(6, 26), rng.randint(3, 10)
                col = rng.choice([(255, 42, 92), (176, 48, 255), (62, 246, 212), (46, 32, 42)])
                d.rectangle([rx, ry, rx + rw, ry + rh], fill=(*col, 255))

        else:
            # Rich architectural compositions for the remaining 10 BLAME! biomes
            palettes = {
                "brutalist_industrial": ((26, 30, 36), (76, 82, 90), (82, 232, 255)),
                "classical_ruins": ((188, 182, 168), (228, 222, 206), (255, 212, 102)),
                "gothic_victorian": ((32, 24, 20), (106, 78, 48), (255, 168, 62)),
                "aquatic_aqueducts": ((12, 34, 42), (42, 86, 98), (78, 255, 224)),
                "vertical_elevators": ((16, 20, 28), (58, 66, 78), (255, 198, 72)),
                "labyrinth_stairs": ((24, 26, 32), (88, 92, 102), (176, 142, 255)),
                "abyssal_void": ((6, 6, 10), (26, 24, 34), (255, 58, 86)),
                "monolith_field": ((32, 34, 40), (118, 122, 130), (255, 204, 88)),
                "tectonic_fissure": ((24, 18, 20), (88, 66, 62), (255, 108, 42)),
                "service_shafts": ((20, 22, 26), (62, 66, 72), (76, 224, 255)),
            }
            bg, fg, acc = palettes[key]
            for y in range(H):
                f = 0.75 + 0.35 * (y / H)
                d.line([0, y, W, y], fill=shade(bg, f))
            # Architectural pillars, arches, decks, and glowing conduits
            for px0 in range(10, W, 28):
                w = rng.randint(10, 18)
                d.rectangle([px0, 0, px0 + w, H], fill=shade(fg, rng.uniform(0.75, 1.15)))
                d.line([px0 + w // 2, 0, px0 + w // 2, H], fill=(*acc, 255))
            d.rectangle([0, 62, W, 72], fill=shade(fg, 0.85))
            d.line([0, 62, W, 62], fill=(*acc, 255), width=2)

        # Crisp framing vignette
        d.rectangle([0, 0, W - 1, H - 1], outline=(82, 182, 212, 180))
        img.save(ASSETS / "textures" / "gui" / "sectors" / f"{key}.png")


# =============================================================================
# 6. SECTOR SURVIVOR TEXTURES + SECTOR BEACON 0..17 + TRANSLATIONS
# =============================================================================
def generate_survivor_and_beacon():
    # Survivor NPC skin (64x64 matching the_architect geo) + cyan visor glowmask
    base = ASSETS / "textures" / "entity" / "the_architect.png"
    out = ASSETS / "textures" / "entity" / "sector_survivor.png"
    glow = ASSETS / "textures" / "entity" / "sector_survivor_glowmask.png"
    if base.exists():
        im = Image.open(base).convert("RGBA")
        # Tint into distinct cool-slate survivor coat + cyan accents
        px = im.load()
        g_im = Image.new("RGBA", im.size, (0, 0, 0, 0))
        gp = g_im.load()
        for y in range(im.height):
            for x in range(im.width):
                r, g, b, a = px[x, y]
                if a == 0:
                    continue
                if r > 170 and g > 130 and b < 140:  # remap golden highlights -> cyan visor/patch
                    px[x, y] = (76, 236, 255, a)
                    gp[x, y] = (76, 236, 255, a)
                else:
                    px[x, y] = (clamp(r * 0.85), clamp(g * 0.95 + 10), clamp(b * 1.1 + 18), a)
        im.save(out)
        g_im.save(glow)
    else:
        Image.new("RGBA", (64, 64), (56, 72, 86, 255)).save(out)
        Image.new("RGBA", (64, 64), (76, 236, 255, 255)).save(glow)

    save_json(ASSETS / "models" / "item" / "sector_survivor_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

    # Update sector_beacon blockstate for all 18 sectors (0..17)!
    save_json(ASSETS / "blockstates" / "sector_beacon.json", {
        "variants": {f"target_sector={i}": {"model": "palimpsest:block/sector_beacon"} for i in range(18)}
    })


def update_translations():
    pt_path = ASSETS / "lang" / "pt_br.json"
    en_path = ASSETS / "lang" / "en_us.json"
    pt = json.loads(pt_path.read_text(encoding="utf-8"))
    en = json.loads(en_path.read_text(encoding="utf-8"))

    # New keybind & entity
    pt["key.palimpsest.gbe_mode"] = "Menu Radial de Modos da Arma (Alt)"
    en["key.palimpsest.gbe_mode"] = "Weapon Mode Radial Menu (Alt)"
    pt["entity.palimpsest.sector_survivor"] = "Sobrevivente da Zona Segura"
    en["entity.palimpsest.sector_survivor"] = "Safe Zone Survivor"
    pt["item.palimpsest.sector_survivor_spawn_egg"] = "Ovo Gerador de Sobrevivente da Zona Segura"
    en["item.palimpsest.sector_survivor_spawn_egg"] = "Safe Zone Survivor Spawn Egg"

    # 4 New Biomes
    biomes_pt = {
        "cyber_megacity": "Metrópole Subterrânea (Átrio Comercial)",
        "ivory_citadel": "Cidadela de Alabastro (Arcos Monolíticos)",
        "black_horizon": "Horizonte Negro (Espiral do Abismo)",
        "obsidian_expanse": "Planície do Vazio (Torre Solitária)",
    }
    biomes_en = {
        "cyber_megacity": "Subterranean Megacity (Commercial Atrium)",
        "ivory_citadel": "Ivory Citadel (Monolithic Arches)",
        "black_horizon": "Black Horizon (Abyssal Spire)",
        "obsidian_expanse": "Obsidian Expanse (Solitary Tower)",
    }
    for k, v in biomes_pt.items():
        pt[f"biome.palimpsest.{k}"] = v
    for k, v in biomes_en.items():
        en[f"biome.palimpsest.{k}"] = v

    # 12 Sector Progression Materials
    mats_pt = {
        "mat_brutalist_alloy": "Liga de Aço Brutalista",
        "mat_fisher_mesh": "Malha dos Pescadores Elétricos",
        "mat_hydraulic_plate": "Chapa Hidráulica Pressurizada",
        "mat_pressurized_bronze": "Bronze a Vapor Reforçado",
        "mat_quantum_marble": "Mármore Quântico Alabastro",
        "mat_megacity_fiber": "Fibra Óptica da Metrópole",
        "mat_holo_prism": "Prisma de Fase Holográfica",
        "mat_toha_core": "Núcleo Industrial Toha Heavy",
        "mat_tectonic_slate": "Placa Tectônica de Basalto",
        "mat_silicon_chitin": "Carapaça de Silício Assimilado",
        "mat_safeguard_frame": "Estrutura Salvaguarda Nível 9",
        "mat_horizon_matter": "Matéria Condensada do Horizonte",
    }
    mats_en = {
        "mat_brutalist_alloy": "Brutalist Steel Alloy",
        "mat_fisher_mesh": "Electro-Fisher Conductive Mesh",
        "mat_hydraulic_plate": "Pressurized Hydraulic Plate",
        "mat_pressurized_bronze": "Reinforced Steam Bronze",
        "mat_quantum_marble": "Quantum Alabaster Marble",
        "mat_megacity_fiber": "Megacity Armored Fiber",
        "mat_holo_prism": "Holographic Phase Prism",
        "mat_toha_core": "Toha Heavy Industrial Core",
        "mat_tectonic_slate": "Tectonic Basalt Slate",
        "mat_silicon_chitin": "Assimilated Silicon Chitin",
        "mat_safeguard_frame": "Safeguard Level 9 Frame",
        "mat_horizon_matter": "Condensed Horizon Matter",
    }
    for k, v in mats_pt.items():
        pt[f"item.palimpsest.{k}"] = v
    for k, v in mats_en.items():
        en[f"item.palimpsest.{k}"] = v

    # 5 Exploration Utility Tools
    tools_pt = {
        "structural_plasma_saw": "Serra Estrutural de Plasma 3D",
        "mag_climbing_claws": "Garras Magnéticas de Escalada 3D",
        "deployable_bridge_gun": "Lançador de Ponte Holográfica 3D",
        "kinetic_breach_charge": "Carga Cinética de Demolição 3D",
        "structural_survey_scanner": "Scanner Topográfico de POIs 3D",
    }
    tools_en = {
        "structural_plasma_saw": "3D Structural Plasma Saw",
        "mag_climbing_claws": "3D Magnetic Climbing Claws",
        "deployable_bridge_gun": "3D Deployable Bridge Gun",
        "kinetic_breach_charge": "3D Kinetic Breach Charge",
        "structural_survey_scanner": "3D Structural Survey Scanner",
    }
    for k, v in tools_pt.items():
        pt[f"item.palimpsest.{k}"] = v
    for k, v in tools_en.items():
        en[f"item.palimpsest.{k}"] = v

    # 12 Armor Sets x 4 Pieces = 48 Translations
    slot_pt = {"helmet": "Capacete", "chestplate": "Peitoral", "leggings": "Perneiras", "boots": "Botas"}
    slot_en = {"helmet": "Helmet", "chestplate": "Chestplate", "leggings": "Leggings", "boots": "Boots"}
    for set_key, _, pt_name, en_name, *_ in ARMOR_SET_SPECS:
        for sl in ("helmet", "chestplate", "leggings", "boots"):
            pt[f"item.palimpsest.{set_key}_{sl}"] = f"{slot_pt[sl]} {pt_name}"
            en[f"item.palimpsest.{set_key}_{sl}"] = f"{en_name} {slot_en[sl]}"

    save_json(pt_path, pt)
    save_json(en_path, en)


def main():
    upgrade_existing_weapon_animations()
    generate_expansion_weapons()
    generate_armors_and_recipes()
    generate_3d_tools_materials_consumables()
    generate_sector_thumbnails()
    generate_survivor_and_beacon()
    update_translations()
    print("SUCCESS: Generated all v2 3D weapons (31 total), 12 3D GeckoLib armor sets (48 pieces + recipes),")
    print("         5 exploration tools (+recipes), 12 materials, 3D models for all gadgets/consumables,")
    print("         18 artistic sector thumbnails, sector_survivor textures, sector_beacon 0..17, and translations!")


if __name__ == "__main__":
    main()
