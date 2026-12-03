#!/usr/bin/env python3
"""
Senior Technical Animator Pipeline for PALIMPSEST (GeckoLib 4.7.6 / NeoForge 1.21.1).
Generates ALL 39 bespoke cinematic .animation.json files (28 articulated entity skeletons + 11 3D weapons):
  - Multi-bone articulated kinematics: pelvis -> torso -> chest -> neck -> head/visor,
    two-segment arms (upper + forearm), two-segment legs (thigh + shin), orbiting halos,
    wings, mechs, serpentine leviathan, counterweight drums, 6 living fauna, and 11 3D weapons!
  - Real GeckoLib 4.7.6 sound_effects & particle_effects keyframes synced to footfalls, strikes,
    steam vents, rail discharges, shield deployments, and boss phase roars.
  - Automatic 100% bone validation against each corresponding .geo.json!
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest"
GEO_DIR = ASSETS / "geo"
ANIM_DIR = ASSETS / "animations"


def kf(x, y, z, easing="easeInOutSine"):
    return {"vector": [round(x, 3), round(y, 3), round(z, 3)], "easing": easing}


def track(frames: dict):
    return {str(t): frames[t] for t in sorted(frames.keys(), key=lambda s: float(s))}


def anim_clip(length: float, loop, bones: dict, sounds=None, particles=None):
    clip = {"animation_length": round(length, 3), "bones": {}}
    if loop is not False:
        clip["loop"] = loop
    for bname, props in bones.items():
        bdata = {}
        for channel in ("rotation", "position", "scale"):
            if channel in props and props[channel]:
                bdata[channel] = track(props[channel])
        if bdata:
            clip["bones"][bname] = bdata
    if sounds:
        clip["sound_effects"] = {str(t): {"effect": eff} for t, eff in sorted(sounds.items(), key=lambda kv: float(kv[0]))}
    if particles:
        clip["particle_effects"] = {str(t): {"effect": eff, "locator": ""} for t, eff in sorted(particles.items(), key=lambda kv: float(kv[0]))}
    return clip


def load_geo_bones(key: str) -> set:
    with open(GEO_DIR / f"{key}.geo.json", encoding="utf-8") as f:
        data = json.load(f)
    return {b["name"] for b in data["minecraft:geometry"][0]["bones"]}


def filter_and_save(key: str, clips: dict):
    valid_bones = load_geo_bones(key)
    for cname, clip in clips.items():
        clip["bones"] = {b: v for b, v in clip["bones"].items() if b in valid_bones}
    ANIM_DIR.mkdir(parents=True, exist_ok=True)
    with open(ANIM_DIR / f"{key}.animation.json", "w", encoding="utf-8") as f:
        json.dump({"format_version": "1.8.0", "animations": clips}, f, indent=2)


# ==============================================================================
# ARTICULATED BIPED CHOREOGRAPHY BUILDER (Parameterized by Archetype & Weight)
# ==============================================================================
def make_articulated_biped_anims(
    key: str,
    style: str = "standard",  # agile | heavy | floaty | monumental | npc
    step_sound: str = "step",
    atk_sound: str = "plasma_slash",
    atk_particle: str = "spark_burst",
    spec_sound: str = "boss_roar",
    spec_particle: str = "rune_glow",
    has_attack: bool = True,
):
    is_agile = style == "agile"
    is_heavy = style in ("heavy", "monumental")
    is_floaty = style == "floaty"
    is_mon = style == "monumental"
    is_npc = style == "npc"

    idle_len = 2.6 if is_agile else (3.6 if is_heavy else 3.0)
    mid = round(idle_len / 2.0, 2)
    q1 = round(idle_len * 0.25, 2)
    q3 = round(idle_len * 0.75, 2)
    lean = 12 if is_agile else (3 if is_heavy else (-2 if is_floaty else 2))
    bob = 2.4 if is_floaty else (0.55 if is_heavy else 0.75)

    idle = anim_clip(idle_len, True, {
        "root": {"position": {"0.0": kf(0, 0, 0), str(mid): kf(0, bob if is_floaty else -0.35, 0), str(idle_len): kf(0, 0, 0)}},
        "pelvis": {"rotation": {"0.0": kf(lean * 0.4, -2, 0), str(mid): kf(lean * 0.55, 2, 0), str(idle_len): kf(lean * 0.4, -2, 0)}},
        "torso": {"rotation": {"0.0": kf(lean * 0.5, 0, 0), str(mid): kf(lean * 0.7 + 2.5, 1.5, 1), str(idle_len): kf(lean * 0.5, 0, 0)}},
        "chest": {"rotation": {"0.0": kf(2, 0, 0), str(q1): kf(0, 2, 0.8), str(mid): kf(-3, 0, 0), str(q3): kf(0, -2, -0.8), str(idle_len): kf(2, 0, 0)}},
        "neck": {"rotation": {"0.0": kf(-2, 0, 0), str(mid): kf(2, 3, 0), str(idle_len): kf(-2, 0, 0)}},
        "head": {"rotation": {
            "0.0": kf(-4 if is_agile else 1, -3, 0),
            str(q1): kf(-2 if is_agile else 2, 14 if is_agile else 5, 4 if is_agile else 1, "easeOutExpo" if is_agile else "easeInOutSine"),
            str(mid): kf(2, 4, 0),
            str(q3): kf(-4 if is_agile else 0, -14 if is_agile else -6, -4 if is_agile else -1, "easeOutExpo" if is_agile else "easeInOutSine"),
            str(idle_len): kf(-4 if is_agile else 1, -3, 0)
        }},
        "visor": {"scale": {"0.0": kf(1, 1, 1), str(mid): kf(1.06, 1.12, 1.05), str(idle_len): kf(1, 1, 1)}},
        "right_arm": {"rotation": {"0.0": kf(-14, -4, 8), str(mid): kf(-22, -6, 12), str(idle_len): kf(-14, -4, 8)}},
        "right_forearm": {"rotation": {"0.0": kf(-22, 0, 0), str(mid): kf(-34, 0, -4), str(idle_len): kf(-22, 0, 0)}},
        "left_arm": {"rotation": {"0.0": kf(-12, 4, -8), str(mid): kf(-20, 6, -12), str(idle_len): kf(-12, 4, -8)}},
        "left_forearm": {"rotation": {"0.0": kf(-18, 0, 0), str(mid): kf(-28, 0, 4), str(idle_len): kf(-18, 0, 0)}},
        "right_thigh": {"rotation": {"0.0": kf(12 if is_floaty else -3, 3, 2), str(mid): kf(18 if is_floaty else -5, 3, 2), str(idle_len): kf(12 if is_floaty else -3, 3, 2)}},
        "right_shin": {"rotation": {"0.0": kf(18 if is_floaty else 5, 0, 0), str(mid): kf(26 if is_floaty else 8, 0, 0), str(idle_len): kf(18 if is_floaty else 5, 0, 0)}},
        "left_thigh": {"rotation": {"0.0": kf(10 if is_floaty else 3, -3, -2), str(mid): kf(16 if is_floaty else 5, -3, -2), str(idle_len): kf(10 if is_floaty else 3, -3, -2)}},
        "left_shin": {"rotation": {"0.0": kf(16 if is_floaty else 4, 0, 0), str(mid): kf(24 if is_floaty else 7, 0, 0), str(idle_len): kf(16 if is_floaty else 4, 0, 0)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), str(mid): kf(8, 180, -6, "linear"), str(idle_len): kf(0, 360, 0, "linear")}},
        "halo_outer": {"rotation": {"0.0": kf(15, 0, 0, "linear"), str(mid): kf(-15, -180, 12, "linear"), str(idle_len): kf(15, -360, 0, "linear")}},
        "wing_l": {"rotation": {"0.0": kf(0, 12, 6), str(mid): kf(4, 28, -4), str(idle_len): kf(0, 12, 6)}},
        "wing_r": {"rotation": {"0.0": kf(0, -12, -6), str(mid): kf(4, -28, 4), str(idle_len): kf(0, -12, -6)}},
    })

    w_len = 0.68 if is_agile else (1.36 if is_heavy else (1.04 if is_npc else 0.96))
    w_q1 = round(w_len * 0.25, 3)
    w_m = round(w_len * 0.50, 3)
    w_q3 = round(w_len * 0.75, 3)
    stride = 44 if is_agile else (26 if is_heavy else (14 if is_floaty else 32))
    arm_sw = 46 if is_agile else (24 if is_heavy else 30)

    walk_sounds = None if is_floaty or is_npc else {str(w_q1): step_sound, str(w_q3): step_sound}
    walk = anim_clip(w_len, True, {
        "root": {"position": {
            "0.0": kf(0, 0.2 if is_floaty else 0, 0),
            str(w_q1): kf(0, 2.0 if is_floaty else (0.9 if is_agile else 0.65), 0, "easeOutQuad"),
            str(w_m): kf(0, 0.5 if is_floaty else -0.45, 0, "easeInQuad"),
            str(w_q3): kf(0, 2.2 if is_floaty else (0.9 if is_agile else 0.65), 0, "easeOutQuad"),
            str(w_len): kf(0, 0.2 if is_floaty else 0, 0, "easeInQuad"),
        }},
        "pelvis": {"rotation": {"0.0": kf(lean + 4, 6, 3), str(w_m): kf(lean + 4, -6, -3), str(w_len): kf(lean + 4, 6, 3)}},
        "torso": {"rotation": {"0.0": kf(6 if is_agile else 4, -5, -2), str(w_m): kf(6 if is_agile else 4, 5, 2), str(w_len): kf(6 if is_agile else 4, -5, -2)}},
        "chest": {"rotation": {"0.0": kf(4, -7, 0), str(w_m): kf(4, 7, 0), str(w_len): kf(4, -7, 0)}},
        "head": {"rotation": {"0.0": kf(-8 if is_agile else -2, 4, 0), str(w_m): kf(-8 if is_agile else -2, -4, 0), str(w_len): kf(-8 if is_agile else -2, 4, 0)}},
        "right_arm": {"rotation": {"0.0": kf(arm_sw, 0, 10), str(w_m): kf(-arm_sw, -8, 12), str(w_len): kf(arm_sw, 0, 10)}},
        "right_forearm": {"rotation": {"0.0": kf(-20, 0, 0), str(w_m): kf(-44, 0, 0), str(w_len): kf(-20, 0, 0)}},
        "left_arm": {"rotation": {"0.0": kf(-arm_sw, 8, -12), str(w_m): kf(arm_sw, 0, -10), str(w_len): kf(-arm_sw, 8, -12)}},
        "left_forearm": {"rotation": {"0.0": kf(-44, 0, 0), str(w_m): kf(-20, 0, 0), str(w_len): kf(-44, 0, 0)}},
        "right_thigh": {"rotation": {"0.0": kf(-stride, 0, 0), str(w_m): kf(stride, 0, 0), str(w_len): kf(-stride, 0, 0)}},
        "right_shin": {"rotation": {"0.0": kf(8, 0, 0), str(w_q1): kf(stride * 1.15, 0, 0), str(w_m): kf(16, 0, 0), str(w_q3): kf(6, 0, 0), str(w_len): kf(8, 0, 0)}},
        "left_thigh": {"rotation": {"0.0": kf(stride, 0, 0), str(w_m): kf(-stride, 0, 0), str(w_len): kf(stride, 0, 0)}},
        "left_shin": {"rotation": {"0.0": kf(16, 0, 0), str(w_q1): kf(6, 0, 0), str(w_m): kf(8, 0, 0), str(w_q3): kf(stride * 1.15, 0, 0), str(w_len): kf(16, 0, 0)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), str(w_len): kf(0, 180, 0, "linear")}},
        "halo_outer": {"rotation": {"0.0": kf(0, 0, 0, "linear"), str(w_len): kf(0, -180, 0, "linear")}},
        "wing_l": {"rotation": {"0.0": kf(8, 16, 0), str(w_m): kf(12, 34, -8), str(w_len): kf(8, 16, 0)}},
        "wing_r": {"rotation": {"0.0": kf(8, -16, 0), str(w_m): kf(12, -34, 8), str(w_len): kf(8, -16, 0)}},
    }, sounds=walk_sounds)

    clips = {f"animation.{key}.idle": idle, f"animation.{key}.walk": walk}

    if has_attack:
        a_len = 0.62 if is_agile else (0.95 if is_mon else 0.78)
        t_wind = round(a_len * 0.28, 3)
        t_hit = round(a_len * 0.46, 3)
        t_follow = round(a_len * 0.68, 3)
        attack = anim_clip(a_len, False, {
            "pelvis": {"rotation": {"0.0": kf(0, 0, 0), str(t_wind): kf(-8, -26, -5, "easeInBack"), str(t_hit): kf(22, 32, 6, "easeOutExpo"), str(t_follow): kf(14, 18, 3, "easeOutCubic"), str(a_len): kf(0, 0, 0)}},
            "torso": {"rotation": {"0.0": kf(0, 0, 0), str(t_wind): kf(-10, -22, 0, "easeInBack"), str(t_hit): kf(26, 28, 0, "easeOutExpo"), str(a_len): kf(0, 0, 0)}},
            "chest": {"rotation": {"0.0": kf(0, 0, 0), str(t_wind): kf(-6, -16, -4, "easeInBack"), str(t_hit): kf(18, 22, 6, "easeOutExpo"), str(a_len): kf(0, 0, 0)}},
            "head": {"rotation": {"0.0": kf(0, 0, 0), str(t_wind): kf(6, 24, 4, "easeInBack"), str(t_hit): kf(-16, -24, -4, "easeOutExpo"), str(a_len): kf(0, 0, 0)}},
            "right_arm": {"rotation": {"0.0": kf(-14, 0, 8), str(t_wind): kf(-155, -24, 28, "easeInBack"), str(t_hit): kf(16, 34, -14, "easeOutExpo"), str(t_follow): kf(8, 16, -4, "easeOutCubic"), str(a_len): kf(-14, 0, 8)}},
            "right_forearm": {"rotation": {"0.0": kf(-22, 0, 0), str(t_wind): kf(-68, 0, 0, "easeInBack"), str(t_hit): kf(-4, 0, 0, "easeOutExpo"), str(a_len): kf(-22, 0, 0)}},
            "left_arm": {"rotation": {"0.0": kf(-12, 0, -8), str(t_wind): kf(-65, 18, -24, "easeInBack"), str(t_hit): kf(-105, -22, -12, "easeOutExpo"), str(a_len): kf(-12, 0, -8)}},
            "left_forearm": {"rotation": {"0.0": kf(-18, 0, 0), str(t_wind): kf(-52, 0, 0), str(t_hit): kf(-12, 0, 0, "easeOutExpo"), str(a_len): kf(-18, 0, 0)}},
            "halo": {"rotation": {"0.0": kf(0, 0, 0), str(t_hit): kf(25, 220, 0, "easeOutExpo"), str(a_len): kf(0, 360, 0)}},
        }, sounds={str(t_hit): atk_sound}, particles={str(t_hit): atk_particle})

        s_len = 1.45 if is_mon else 1.15
        s_w = round(s_len * 0.30, 3)
        s_p = round(s_len * 0.52, 3)
        s_h = round(s_len * 0.72, 3)
        special = anim_clip(s_len, False, {
            "root": {"position": {"0.0": kf(0, 0, 0), str(s_w): kf(0, -1.8, 0, "easeInCubic"), str(s_p): kf(0, 5.5 if is_mon else 2.5, 0, "easeOutExpo"), str(s_h): kf(0, 4.2 if is_mon else 1.8, 0), str(s_len): kf(0, 0, 0, "easeInOutSine")}},
            "torso": {"rotation": {"0.0": kf(0, 0, 0), str(s_w): kf(24, 0, 0, "easeInCubic"), str(s_p): kf(-18, 0, 0, "easeOutExpo"), str(s_len): kf(0, 0, 0)}},
            "chest": {"rotation": {"0.0": kf(0, 0, 0), str(s_w): kf(16, 0, 0), str(s_p): kf(-14, 0, 0, "easeOutExpo"), str(s_len): kf(0, 0, 0)}},
            "head": {"rotation": {"0.0": kf(0, 0, 0), str(s_w): kf(18, 0, 0), str(s_p): kf(-28, 0, 0, "easeOutExpo"), str(s_len): kf(0, 0, 0)}},
            "right_arm": {"rotation": {"0.0": kf(-14, 0, 8), str(s_w): kf(-55, -20, 26), str(s_p): kf(-145, 24, 48, "easeOutExpo"), str(s_len): kf(-14, 0, 8)}},
            "right_forearm": {"rotation": {"0.0": kf(-22, 0, 0), str(s_w): kf(-64, 0, 0), str(s_p): kf(-8, 0, 0, "easeOutExpo"), str(s_len): kf(-22, 0, 0)}},
            "left_arm": {"rotation": {"0.0": kf(-12, 0, -8), str(s_w): kf(-55, 20, -26), str(s_p): kf(-145, -24, -48, "easeOutExpo"), str(s_len): kf(-12, 0, -8)}},
            "left_forearm": {"rotation": {"0.0": kf(-18, 0, 0), str(s_w): kf(-64, 0, 0), str(s_p): kf(-8, 0, 0, "easeOutExpo"), str(s_len): kf(-18, 0, 0)}},
            "halo": {"rotation": {"0.0": kf(0, 0, 0), str(s_p): kf(45, 360, 0, "easeOutExpo"), str(s_len): kf(0, 720, 0)}},
            "halo_outer": {"rotation": {"0.0": kf(0, 0, 0), str(s_p): kf(-45, -360, 20, "easeOutExpo"), str(s_len): kf(0, -720, 0)}},
            "wing_l": {"rotation": {"0.0": kf(0, 12, 0), str(s_w): kf(0, -10, 16), str(s_p): kf(-12, 58, -14, "easeOutExpo"), str(s_len): kf(0, 12, 0)}},
            "wing_r": {"rotation": {"0.0": kf(0, -12, 0), str(s_w): kf(0, 10, -16), str(s_p): kf(-12, -58, 14, "easeOutExpo"), str(s_len): kf(0, -12, 0)}},
        }, sounds={str(s_p): spec_sound}, particles={str(s_w): "spark_burst", str(s_p): spec_particle})

        clips[f"animation.{key}.attack"] = attack
        clips[f"animation.{key}.special"] = special

    filter_and_save(key, clips)


# ==============================================================================
# SPECIALIZED NON-BIPED RIGS (MECHS, LEVIATHAN, COUNTERWEIGHT, 6 FAUNA)
# ==============================================================================
def anim_colossal_mech(key: str, is_mother: bool):
    idle = anim_clip(4.0, True, {
        "chassis": {"position": {"0.0": kf(0, 0, 0), "2.0": kf(0, -1.2, 0), "4.0": kf(0, 0, 0)},
                    "rotation": {"0.0": kf(1, 0, 0), "2.0": kf(-1.5, 0, 0), "4.0": kf(1, 0, 0)}},
        "sensor_head": {"rotation": {"0.0": kf(0, -12, 0), "2.0": kf(4, 14, 0), "4.0": kf(0, -12, 0)}},
        "right_boom": {"rotation": {"0.0": kf(-8, 0, 4), "2.0": kf(-14, 0, 8), "4.0": kf(-8, 0, 4)}},
        "right_claw": {"rotation": {"0.0": kf(-16, 0, 0), "2.0": kf(-28, 0, 0), "4.0": kf(-16, 0, 0)}},
        "left_boom": {"rotation": {"0.0": kf(-6, 0, -4), "2.0": kf(-12, 0, -8), "4.0": kf(-6, 0, -4)}},
        "left_claw": {"rotation": {"0.0": kf(-14, 0, 0), "2.0": kf(-24, 0, 0), "4.0": kf(-14, 0, 0)}},
        "smokestack_r": {"scale": {"0.0": kf(1, 1, 1), "2.0": kf(1.06, 0.94, 1.06), "4.0": kf(1, 1, 1)}},
        "smokestack_l": {"scale": {"0.0": kf(1, 1, 1), "2.0": kf(1.06, 0.94, 1.06), "4.0": kf(1, 1, 1)}},
    }, particles={"2.0": "steam_vent"})

    walk = anim_clip(1.6, True, {
        "chassis": {"position": {"0.0": kf(0, 0, 0), "0.4": kf(0, 1.4, 0), "0.8": kf(0, -0.6, 0), "1.2": kf(0, 1.4, 0), "1.6": kf(0, 0, 0)},
                    "rotation": {"0.0": kf(3, 0, 3), "0.8": kf(3, 0, -3), "1.6": kf(3, 0, 3)}},
        "leg_fl": {"rotation": {"0.0": kf(-22, 0, 0), "0.8": kf(22, 0, 0), "1.6": kf(-22, 0, 0)}},
        "leg_br": {"rotation": {"0.0": kf(-22, 0, 0), "0.8": kf(22, 0, 0), "1.6": kf(-22, 0, 0)}},
        "leg_fr": {"rotation": {"0.0": kf(22, 0, 0), "0.8": kf(-22, 0, 0), "1.6": kf(22, 0, 0)}},
        "leg_bl": {"rotation": {"0.0": kf(22, 0, 0), "0.8": kf(-22, 0, 0), "1.6": kf(22, 0, 0)}},
        "right_boom": {"rotation": {"0.0": kf(10, 0, 4), "0.8": kf(-14, 0, 6), "1.6": kf(10, 0, 4)}},
        "left_boom": {"rotation": {"0.0": kf(-14, 0, -6), "0.8": kf(10, 0, -4), "1.6": kf(-14, 0, -6)}},
    }, sounds={"0.4": "step", "1.2": "step"}, particles={"0.8": "steam_vent"})

    clips = {f"animation.{key}.idle": idle, f"animation.{key}.walk": walk}
    if is_mother:
        clips[f"animation.{key}.attack"] = anim_clip(1.0, False, {
            "chassis": {"rotation": {"0.0": kf(0, 0, 0), "0.32": kf(-14, -18, 0, "easeInBack"), "0.52": kf(24, 22, 0, "easeOutExpo"), "1.0": kf(0, 0, 0)}},
            "right_boom": {"rotation": {"0.0": kf(-8, 0, 4), "0.32": kf(-115, 0, 22, "easeInBack"), "0.52": kf(26, 0, -8, "easeOutExpo"), "1.0": kf(-8, 0, 4)}},
            "right_claw": {"rotation": {"0.0": kf(-16, 0, 0), "0.32": kf(-55, 0, 0), "0.52": kf(18, 0, 0, "easeOutExpo"), "1.0": kf(-16, 0, 0)}},
            "left_boom": {"rotation": {"0.0": kf(-6, 0, -4), "0.32": kf(-95, 0, -18, "easeInBack"), "0.52": kf(22, 0, 6, "easeOutExpo"), "1.0": kf(-6, 0, -4)}},
        }, sounds={"0.52": "steam_slam"}, particles={"0.52": "slam_impact"})
        clips[f"animation.{key}.special"] = anim_clip(1.6, False, {
            "chassis": {"position": {"0.0": kf(0, 0, 0), "0.5": kf(0, -3.5, 0, "easeInCubic"), "0.82": kf(0, 4.5, 0, "easeOutExpo"), "1.6": kf(0, 0, 0)}},
            "right_boom": {"rotation": {"0.0": kf(-8, 0, 4), "0.5": kf(-40, 0, 12), "0.82": kf(-135, 0, 38, "easeOutExpo"), "1.6": kf(-8, 0, 4)}},
            "left_boom": {"rotation": {"0.0": kf(-6, 0, -4), "0.5": kf(-40, 0, -12), "0.82": kf(-135, 0, -38, "easeOutExpo"), "1.6": kf(-6, 0, -4)}},
            "sensor_head": {"rotation": {"0.0": kf(0, 0, 0), "0.82": kf(-24, 0, 0, "easeOutExpo"), "1.6": kf(0, 0, 0)}},
        }, sounds={"0.82": "boss_roar"}, particles={"0.5": "steam_vent", "0.82": "flame_arc"})
    else:
        clips[f"animation.{key}.build"] = anim_clip(1.8, False, {
            "chassis": {"rotation": {"0.0": kf(0, 0, 0), "0.45": kf(16, 0, 0), "1.35": kf(16, 0, 0), "1.8": kf(0, 0, 0)}},
            "right_boom": {"rotation": {"0.0": kf(-8, 0, 4), "0.45": kf(-72, 14, -8), "0.9": kf(-58, 8, -4), "1.35": kf(-74, 16, -8), "1.8": kf(-8, 0, 4)}},
            "left_boom": {"rotation": {"0.0": kf(-6, 0, -4), "0.45": kf(-72, -14, 8), "0.9": kf(-60, -8, 4), "1.35": kf(-74, -16, 8), "1.8": kf(-6, 0, -4)}},
            "right_claw": {"rotation": {"0.0": kf(-16, 0, 0), "0.45": kf(-40, 0, 0), "1.35": kf(-22, 0, 0), "1.8": kf(-16, 0, 0)}},
            "left_claw": {"rotation": {"0.0": kf(-14, 0, 0), "0.45": kf(-40, 0, 0), "1.35": kf(-22, 0, 0), "1.8": kf(-14, 0, 0)}},
        }, sounds={"0.5": "weld", "1.2": "weld"}, particles={"0.5": "spark_burst", "1.0": "spark_burst"})
    filter_and_save(key, clips)


def anim_duct_leviathan():
    k = "duct_leviathan"
    idle = anim_clip(3.2, True, {
        "root": {"position": {"0.0": kf(0, 0, 0), "1.6": kf(0, 2.2, 0), "3.2": kf(0, 0, 0)}},
        "head_main": {"rotation": {"0.0": kf(0, -10, 0), "1.6": kf(4, 10, 0), "3.2": kf(0, -10, 0)}},
        "jaw": {"rotation": {"0.0": kf(4, 0, 0), "1.6": kf(16, 0, 0), "3.2": kf(4, 0, 0)}},
        "seg1": {"rotation": {"0.0": kf(0, 12, 0), "1.6": kf(0, -12, 0), "3.2": kf(0, 12, 0)}},
        "seg2": {"rotation": {"0.0": kf(0, -18, 0), "1.6": kf(0, 18, 0), "3.2": kf(0, -18, 0)}},
        "seg3": {"rotation": {"0.0": kf(0, 22, 0), "1.6": kf(0, -22, 0), "3.2": kf(0, 22, 0)}},
        "tail_fin": {"rotation": {"0.0": kf(0, -28, 0), "1.6": kf(0, 28, 0), "3.2": kf(0, -28, 0)}},
        "fin_l": {"rotation": {"0.0": kf(0, 0, -14), "1.6": kf(0, 0, 14), "3.2": kf(0, 0, -14)}},
        "fin_r": {"rotation": {"0.0": kf(0, 0, 14), "1.6": kf(0, 0, -14), "3.2": kf(0, 0, 14)}},
    }, particles={"1.6": "bubble_burst"})

    walk = anim_clip(1.2, True, {
        "head_main": {"rotation": {"0.0": kf(0, -16, 0), "0.6": kf(0, 16, 0), "1.2": kf(0, -16, 0)}},
        "seg1": {"rotation": {"0.0": kf(0, 20, 0), "0.6": kf(0, -20, 0), "1.2": kf(0, 20, 0)}},
        "seg2": {"rotation": {"0.0": kf(0, -28, 0), "0.6": kf(0, 28, 0), "1.2": kf(0, -28, 0)}},
        "seg3": {"rotation": {"0.0": kf(0, 34, 0), "0.6": kf(0, -34, 0), "1.2": kf(0, 34, 0)}},
        "tail_fin": {"rotation": {"0.0": kf(0, -42, 0), "0.6": kf(0, 42, 0), "1.2": kf(0, -42, 0)}},
        "fin_l": {"rotation": {"0.0": kf(0, 12, -22), "0.6": kf(0, -12, 22), "1.2": kf(0, 12, -22)}},
        "fin_r": {"rotation": {"0.0": kf(0, -12, 22), "0.6": kf(0, 12, -22), "1.2": kf(0, -12, 22)}},
    }, particles={"0.6": "bubble_burst"})

    attack = anim_clip(0.85, False, {
        "head_main": {"rotation": {"0.0": kf(0, 0, 0), "0.25": kf(-22, 0, 0, "easeInBack"), "0.45": kf(20, 0, 0, "easeOutExpo"), "0.85": kf(0, 0, 0)}},
        "jaw": {"rotation": {"0.0": kf(6, 0, 0), "0.28": kf(54, 0, 0, "easeOutBack"), "0.45": kf(2, 0, 0, "easeInQuint"), "0.85": kf(6, 0, 0)}},
        "seg1": {"rotation": {"0.0": kf(0, 0, 0), "0.25": kf(-14, 0, 0), "0.45": kf(16, 0, 0, "easeOutExpo"), "0.85": kf(0, 0, 0)}},
    }, sounds={"0.42": "harpoon_fire"}, particles={"0.42": "bubble_burst"})

    special = anim_clip(1.4, False, {
        "root": {"position": {"0.0": kf(0, 0, 0), "0.5": kf(0, 6.0, 0, "easeOutExpo"), "1.4": kf(0, 0, 0)}},
        "head_main": {"rotation": {"0.0": kf(0, 0, 0), "0.5": kf(-34, 0, 0, "easeOutExpo"), "1.4": kf(0, 0, 0)}},
        "jaw": {"rotation": {"0.0": kf(6, 0, 0), "0.5": kf(62, 0, 0, "easeOutExpo"), "1.0": kf(52, 0, 0), "1.4": kf(6, 0, 0)}},
    }, sounds={"0.5": "boss_roar"}, particles={"0.5": "bubble_burst"})

    filter_and_save(k, {f"animation.{k}.idle": idle, f"animation.{k}.walk": walk, f"animation.{k}.attack": attack, f"animation.{k}.special": special})


def anim_counterweight():
    k = "the_counterweight"
    idle = anim_clip(3.2, True, {
        "root": {"position": {"0.0": kf(0, 1.0, 0), "1.6": kf(0, 4.2, 0), "3.2": kf(0, 1.0, 0)}},
        "core_block": {"rotation": {"0.0": kf(2, 0, 0), "1.6": kf(-2, 0, 0), "3.2": kf(2, 0, 0)}},
        "drum_l": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.2": kf(360, 0, 0, "linear")}},
        "drum_r": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.2": kf(-360, 0, 0, "linear")}},
        "right_arm": {"rotation": {"0.0": kf(-10, 0, 8), "1.6": kf(-20, 0, 14), "3.2": kf(-10, 0, 8)}},
        "left_arm": {"rotation": {"0.0": kf(-10, 0, -8), "1.6": kf(-20, 0, -14), "3.2": kf(-10, 0, -8)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.2": kf(0, 360, 0, "linear")}},
    })
    walk = anim_clip(1.2, True, {
        "root": {"position": {"0.0": kf(0, 2.0, 0), "0.6": kf(0, 4.5, 0), "1.2": kf(0, 2.0, 0)}},
        "core_block": {"rotation": {"0.0": kf(10, 0, 4), "0.6": kf(10, 0, -4), "1.2": kf(10, 0, 4)}},
        "drum_l": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.2": kf(360, 0, 0, "linear")}},
        "drum_r": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.2": kf(-360, 0, 0, "linear")}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.2": kf(0, 360, 0, "linear")}},
    })
    attack = anim_clip(0.95, False, {
        "root": {"position": {"0.0": kf(0, 2, 0), "0.35": kf(0, 8, 0, "easeOutQuad"), "0.52": kf(0, -1.5, 0, "easeInQuint"), "0.95": kf(0, 2, 0)}},
        "right_arm": {"rotation": {"0.0": kf(-10, 0, 8), "0.35": kf(-160, 0, 18, "easeInBack"), "0.52": kf(25, 0, 4, "easeOutExpo"), "0.95": kf(-10, 0, 8)}},
        "left_arm": {"rotation": {"0.0": kf(-10, 0, -8), "0.35": kf(-160, 0, -18, "easeInBack"), "0.52": kf(25, 0, -4, "easeOutExpo"), "0.95": kf(-10, 0, -8)}},
        "right_forearm": {"rotation": {"0.0": kf(-12, 0, 0), "0.35": kf(-40, 0, 0), "0.52": kf(0, 0, 0, "easeOutExpo"), "0.95": kf(-12, 0, 0)}},
        "left_forearm": {"rotation": {"0.0": kf(-12, 0, 0), "0.35": kf(-40, 0, 0), "0.52": kf(0, 0, 0, "easeOutExpo"), "0.95": kf(-12, 0, 0)}},
    }, sounds={"0.52": "steam_slam"}, particles={"0.52": "slam_impact"})
    special = anim_clip(1.4, False, {
        "root": {"position": {"0.0": kf(0, 2, 0), "0.5": kf(0, 14, 0, "easeOutExpo"), "0.75": kf(0, -2.5, 0, "easeInQuint"), "1.4": kf(0, 2, 0)}},
        "drum_l": {"rotation": {"0.0": kf(0, 0, 0), "0.75": kf(720, 0, 0, "easeInQuint"), "1.4": kf(1080, 0, 0)}},
        "drum_r": {"rotation": {"0.0": kf(0, 0, 0), "0.75": kf(-720, 0, 0, "easeInQuint"), "1.4": kf(-1080, 0, 0)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0), "0.75": kf(35, 540, 0, "easeOutExpo"), "1.4": kf(0, 720, 0)}},
    }, sounds={"0.75": "steam_slam"}, particles={"0.5": "spark_burst", "0.75": "slam_impact"})
    filter_and_save(k, {f"animation.{k}.idle": idle, f"animation.{k}.walk": walk, f"animation.{k}.attack": attack, f"animation.{k}.special": special})


def anim_safeguard_exarch():
    """Catmull-Rom smooth biomechanical spider-seraph choreography (legs driven live by ArachnidIkSolver!)."""
    k = "safeguard_exarch"
    idle = anim_clip(3.2, True, {
        "spine_1": {"position": {"0.0": kf(0, 0, 0, "catmullrom"), "1.6": kf(0, 1.8, 0, "catmullrom"), "3.2": kf(0, 0, 0, "catmullrom")}},
        "spine_2": {"rotation": {"0.0": kf(2, 0, 0, "catmullrom"), "1.6": kf(-6, 0, 0, "catmullrom"), "3.2": kf(2, 0, 0, "catmullrom")}},
        "head": {"rotation": {"0.0": kf(0, -14, -3, "easeInOutSine"), "0.9": kf(-6, 18, 5, "easeOutExpo"), "2.1": kf(4, -16, -4, "easeOutExpo"), "3.2": kf(0, -14, -3, "easeInOutSine")}},
        "jaw_l": {"rotation": {"0.0": kf(0, 0, 0), "1.6": kf(0, -14, 0), "3.2": kf(0, 0, 0)}},
        "jaw_r": {"rotation": {"0.0": kf(0, 0, 0), "1.6": kf(0, 14, 0), "3.2": kf(0, 0, 0)}},
        "abdomen": {"rotation": {"0.0": kf(-4, 0, 0), "1.6": kf(6, 0, 0), "3.2": kf(-4, 0, 0)}},
        "tail_spike": {"rotation": {"0.0": kf(-10, -8, 0), "1.6": kf(12, 8, 0), "3.2": kf(-10, -8, 0)}},
        "cable_1": {"rotation": {"0.0": kf(6, 0, 5), "1.6": kf(-8, 0, -5), "3.2": kf(6, 0, 5)}},
        "cable_2": {"rotation": {"0.0": kf(-6, 0, -5), "1.6": kf(8, 0, 5), "3.2": kf(-6, 0, -5)}},
        "cable_3": {"rotation": {"0.0": kf(10, 0, 4), "1.6": kf(-10, 0, -4), "3.2": kf(10, 0, 4)}},
        "cable_4": {"rotation": {"0.0": kf(-10, 0, -4), "1.6": kf(10, 0, 4), "3.2": kf(-10, 0, -4)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.2": kf(0, 360, 0, "linear")}},
    })
    walk = anim_clip(1.0, True, {
        "spine_1": {"position": {"0.0": kf(0, 0, 0), "0.25": kf(0, 1.4, 0), "0.5": kf(0, -0.5, 0), "0.75": kf(0, 1.4, 0), "1.0": kf(0, 0, 0)},
                    "rotation": {"0.0": kf(6, 5, 4), "0.5": kf(6, -5, -4), "1.0": kf(6, 5, 4)}},
        "head": {"rotation": {"0.0": kf(-10, -6, 0), "0.5": kf(-10, 6, 0), "1.0": kf(-10, -6, 0)}},
        "abdomen": {"rotation": {"0.0": kf(6, -8, 0), "0.5": kf(6, 8, 0), "1.0": kf(6, -8, 0)}},
        "tail_spike": {"rotation": {"0.0": kf(12, -16, 0), "0.5": kf(12, 16, 0), "1.0": kf(12, -16, 0)}},
        "cable_1": {"rotation": {"0.0": kf(22, 0, 0), "0.5": kf(34, 0, 8), "1.0": kf(22, 0, 0)}},
        "cable_2": {"rotation": {"0.0": kf(34, 0, -8), "0.5": kf(22, 0, 0), "1.0": kf(34, 0, -8)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.0": kf(0, 360, 0, "linear")}},
    }, sounds={"0.25": "step", "0.75": "step"})
    charge = anim_clip(1.2, True, {
        "spine_2": {"rotation": {"0.0": kf(-18, 0, 0), "0.6": kf(-26, 0, 0), "1.2": kf(-18, 0, 0)}},
        "head": {"rotation": {"0.0": kf(-16, -24, 0), "0.6": kf(-16, 24, 0), "1.2": kf(-16, -24, 0)}},
        "jaw_l": {"rotation": {"0.0": kf(0, -34, 0), "0.6": kf(0, -48, 0), "1.2": kf(0, -34, 0)}},
        "jaw_r": {"rotation": {"0.0": kf(0, 34, 0), "0.6": kf(0, 48, 0), "1.2": kf(0, 34, 0)}},
        "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.2": kf(25, 720, 0, "linear")}},
    }, particles={"0.3": "soul_burst", "0.9": "spark_burst"})
    attack = anim_clip(0.8, False, {
        "spine_2": {"rotation": {"0.0": kf(0, 0, 0), "0.24": kf(-22, 0, 0, "easeInBack"), "0.42": kf(32, 0, 0, "easeOutExpo"), "0.8": kf(0, 0, 0)}},
        "head": {"rotation": {"0.0": kf(0, 0, 0), "0.24": kf(-20, 0, 0), "0.42": kf(24, 0, 0, "easeOutExpo"), "0.8": kf(0, 0, 0)}},
        "jaw_l": {"rotation": {"0.0": kf(0, 0, 0), "0.24": kf(0, -45, 0), "0.42": kf(0, 8, 0, "easeOutExpo"), "0.8": kf(0, 0, 0)}},
        "jaw_r": {"rotation": {"0.0": kf(0, 0, 0), "0.24": kf(0, 45, 0), "0.42": kf(0, -8, 0, "easeOutExpo"), "0.8": kf(0, 0, 0)}},
    }, sounds={"0.42": "gbe_fire"}, particles={"0.42": "spark_burst"})
    filter_and_save(k, {
        f"animation.{k}.idle": idle,
        f"animation.{k}.walk": walk,
        f"animation.{k}.charge": charge,
        f"animation.{k}.attack": attack,
    })


def anim_living_fauna():
    # 1. Maintenance Drone
    k = "maintenance_drone"
    drone_loop = anim_clip(1.6, True, {
        "root": {"position": {"0.0": kf(0, 0, 0), "0.8": kf(0, 2.2, 0), "1.6": kf(0, 0, 0)}},
        "chassis": {"rotation": {"0.0": kf(4, -6, 3), "0.8": kf(-4, 6, -3), "1.6": kf(4, -6, 3)}},
        "rotor_ring": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.6": kf(0, 720, 0, "linear")}},
        "arm_l": {"rotation": {"0.0": kf(-10, 0, 0), "0.8": kf(-28, 0, 8), "1.6": kf(-10, 0, 0)}},
        "arm_r": {"rotation": {"0.0": kf(-28, 0, 0), "0.8": kf(-10, 0, -8), "1.6": kf(-28, 0, 0)}},
    }, particles={"0.8": "spark_burst"})
    filter_and_save(k, {f"animation.{k}.idle": drone_loop, f"animation.{k}.walk": drone_loop})

    # 2. Bioluminescent Ray
    k = "biolum_ray"
    ray_glide = anim_clip(2.0, True, {
        "root": {"position": {"0.0": kf(0, 0, 0), "1.0": kf(0, 1.8, 0), "2.0": kf(0, 0, 0)}},
        "wing_l": {"rotation": {"0.0": kf(0, 0, -24), "1.0": kf(0, 0, 26), "2.0": kf(0, 0, -24)}},
        "wing_l_tip": {"rotation": {"0.0": kf(0, 0, 18), "0.5": kf(0, 0, -28), "1.5": kf(0, 0, 28), "2.0": kf(0, 0, 18)}},
        "wing_r": {"rotation": {"0.0": kf(0, 0, 24), "1.0": kf(0, 0, -26), "2.0": kf(0, 0, 24)}},
        "wing_r_tip": {"rotation": {"0.0": kf(0, 0, -18), "0.5": kf(0, 0, 28), "1.5": kf(0, 0, -28), "2.0": kf(0, 0, -18)}},
        "tail_1": {"rotation": {"0.0": kf(8, 0, 0), "1.0": kf(-8, 0, 0), "2.0": kf(8, 0, 0)}},
        "tail_2": {"rotation": {"0.0": kf(-12, 0, 0), "1.0": kf(12, 0, 0), "2.0": kf(-12, 0, 0)}},
    }, particles={"1.0": "bubble_burst"})
    filter_and_save(k, {f"animation.{k}.idle": ray_glide, f"animation.{k}.walk": ray_glide})

    # 3. Silicon Beetle
    k = "silicon_beetle"
    b_idle = anim_clip(2.0, True, {
        "carapace": {"position": {"0.0": kf(0, 0, 0), "1.0": kf(0, 0.4, 0), "2.0": kf(0, 0, 0)}},
        "mandible_l": {"rotation": {"0.0": kf(0, 0, 0), "0.4": kf(0, -18, 0), "1.0": kf(0, 0, 0), "2.0": kf(0, 0, 0)}},
        "mandible_r": {"rotation": {"0.0": kf(0, 0, 0), "0.4": kf(0, 18, 0), "1.0": kf(0, 0, 0), "2.0": kf(0, 0, 0)}},
    })
    b_walk = anim_clip(0.48, True, {
        "carapace": {"rotation": {"0.0": kf(2, 0, 4), "0.24": kf(2, 0, -4), "0.48": kf(2, 0, 4)}},
        "leg_l1": {"rotation": {"0.0": kf(0, 22, 0), "0.24": kf(0, -22, 0), "0.48": kf(0, 22, 0)}},
        "leg_l2": {"rotation": {"0.0": kf(0, -22, 0), "0.24": kf(0, 22, 0), "0.48": kf(0, -22, 0)}},
        "leg_l3": {"rotation": {"0.0": kf(0, 22, 0), "0.24": kf(0, -22, 0), "0.48": kf(0, 22, 0)}},
        "leg_r1": {"rotation": {"0.0": kf(0, -22, 0), "0.24": kf(0, 22, 0), "0.48": kf(0, -22, 0)}},
        "leg_r2": {"rotation": {"0.0": kf(0, 22, 0), "0.24": kf(0, -22, 0), "0.48": kf(0, 22, 0)}},
        "leg_r3": {"rotation": {"0.0": kf(0, -22, 0), "0.24": kf(0, 22, 0), "0.48": kf(0, -22, 0)}},
    })
    filter_and_save(k, {f"animation.{k}.idle": b_idle, f"animation.{k}.walk": b_walk})

    # 4. Quantum Moth
    k = "quantum_moth"
    moth_flap = anim_clip(0.64, True, {
        "root": {"position": {"0.0": kf(0, 0, 0), "0.32": kf(0, 1.8, 0), "0.64": kf(0, 0, 0)}},
        "wing_l_top": {"rotation": {"0.0": kf(0, 0, -48), "0.32": kf(0, 0, 42), "0.64": kf(0, 0, -48)}},
        "wing_l_bot": {"rotation": {"0.0": kf(0, 0, -34), "0.32": kf(0, 0, 34), "0.64": kf(0, 0, -34)}},
        "wing_r_top": {"rotation": {"0.0": kf(0, 0, 48), "0.32": kf(0, 0, -42), "0.64": kf(0, 0, 48)}},
        "wing_r_bot": {"rotation": {"0.0": kf(0, 0, 34), "0.32": kf(0, 0, -34), "0.64": kf(0, 0, 34)}},
    })
    filter_and_save(k, {f"animation.{k}.idle": moth_flap, f"animation.{k}.walk": moth_flap})

    # 5. Worker Automaton
    k = "worker_automaton"
    w_idle = anim_clip(2.4, True, {
        "torso": {"rotation": {"0.0": kf(2, -4, 0), "1.2": kf(-2, 4, 0), "2.4": kf(2, -4, 0)}},
        "head": {"rotation": {"0.0": kf(0, -10, 0), "1.2": kf(4, 12, 0), "2.4": kf(0, -10, 0)}},
        "right_arm": {"rotation": {"0.0": kf(-14, 0, 6), "1.2": kf(-26, 0, 10), "2.4": kf(-14, 0, 6)}},
        "left_arm": {"rotation": {"0.0": kf(-14, 0, -6), "1.2": kf(-22, 0, -10), "2.4": kf(-14, 0, -6)}},
    })
    w_walk = anim_clip(0.84, True, {
        "torso": {"rotation": {"0.0": kf(5, 0, 4), "0.42": kf(5, 0, -4), "0.84": kf(5, 0, 4)}},
        "right_leg": {"rotation": {"0.0": kf(-30, 0, 0), "0.42": kf(30, 0, 0), "0.84": kf(-30, 0, 0)}},
        "left_leg": {"rotation": {"0.0": kf(30, 0, 0), "0.42": kf(-30, 0, 0), "0.84": kf(30, 0, 0)}},
        "right_arm": {"rotation": {"0.0": kf(28, 0, 8), "0.42": kf(-28, 0, 8), "0.84": kf(28, 0, 8)}},
        "left_arm": {"rotation": {"0.0": kf(-28, 0, -8), "0.42": kf(28, 0, -8), "0.84": kf(-28, 0, -8)}},
    })
    filter_and_save(k, {f"animation.{k}.idle": w_idle, f"animation.{k}.walk": w_walk})

    # 6. Cable Eel
    k = "cable_eel"
    eel_swim = anim_clip(1.2, True, {
        "head": {"rotation": {"0.0": kf(0, -14, 0), "0.6": kf(0, 14, 0), "1.2": kf(0, -14, 0)}},
        "seg1": {"rotation": {"0.0": kf(0, 22, 0), "0.6": kf(0, -22, 0), "1.2": kf(0, 22, 0)}},
        "seg2": {"rotation": {"0.0": kf(0, -28, 0), "0.6": kf(0, 28, 0), "1.2": kf(0, -28, 0)}},
        "seg3": {"rotation": {"0.0": kf(0, 32, 0), "0.6": kf(0, -32, 0), "1.2": kf(0, 32, 0)}},
        "tail_fin": {"rotation": {"0.0": kf(0, -38, 0), "0.6": kf(0, 38, 0), "1.2": kf(0, -38, 0)}},
    }, particles={"0.6": "spark_burst"})
    filter_and_save(k, {f"animation.{k}.idle": eel_swim, f"animation.{k}.walk": eel_swim})


# ==============================================================================
# ALL 11 3D WEAPON ANIMATIONS (IDLE + CHARGE/FIRE WITH RECOIL, VENTS & KEYFRAMES!)
# ==============================================================================
def anim_all_weapons():
    # 1. Classic GBE (idle, charge, fire)
    k = "gbe"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(2.8, True, {
            "gbe_body": {"position": {"0.0": kf(0, 0, 0), "1.4": kf(0, 0.25, 0), "2.8": kf(0, 0, 0)}},
            "emitter_core": {"scale": {"0.0": kf(1, 1, 1), "1.4": kf(1.06, 1.06, 1.04), "2.8": kf(1, 1, 1)}},
        }),
        f"animation.{k}.charge": anim_clip(0.9, "hold_on_last_frame", {
            "barrel_slide": {"position": {"0.0": kf(0, 0, 0), "0.9": kf(0, 0.45, 2.6, "easeOutCubic")}},
            "emitter_core": {"scale": {"0.0": kf(1, 1, 1), "0.5": kf(1.18, 1.18, 1.06), "0.9": kf(1.36, 1.36, 1.12, "easeOutExpo")}},
        }, sounds={"0.05": "gbe_charge"}, particles={"0.4": "spark_burst", "0.85": "spark_burst"}),
        f"animation.{k}.fire": anim_clip(0.7, False, {
            "gbe_body": {
                "position": {"0.0": kf(0, 0, 0), "0.08": kf(0, 0.6, 4.2, "easeOutExpo"), "0.38": kf(0, -0.2, 0.4, "easeOutCubic"), "0.7": kf(0, 0, 0)},
                "rotation": {"0.0": kf(0, 0, 0), "0.08": kf(-24, 0, 0, "easeOutExpo"), "0.42": kf(3, 0, 0, "easeOutCubic"), "0.7": kf(0, 0, 0)},
            },
            "barrel_slide": {"position": {"0.0": kf(0, 0.45, 2.6), "0.08": kf(0, 0.8, 4.0, "easeOutExpo"), "0.7": kf(0, 0, 0, "easeInOutSine")}},
            "emitter_core": {"scale": {"0.0": kf(1.4, 1.4, 1.15), "0.08": kf(1.6, 1.6, 1.25, "easeOutExpo"), "0.7": kf(1, 1, 1)}},
        }, particles={"0.06": "spark_burst"}),
    })

    # 2..11 All remaining 10 3D Weapons!
    weapon_specs = [
        ("gbe_mk2", "gbe_fire", "spark_burst", {
            "barrel_top": {"position": {"0.0": kf(0, 0, 0), "0.09": kf(0, 1.4, 2.8, "easeOutExpo"), "0.62": kf(0, 0, 0)}},
            "barrel_bot": {"position": {"0.0": kf(0, 0, 0), "0.09": kf(0, -1.2, 2.8, "easeOutExpo"), "0.62": kf(0, 0, 0)}},
        }),
        ("electro_rifle", "rail_zap", "spark_burst", {
            "rail_left": {"position": {"0.0": kf(0, 0, 0), "0.08": kf(-1.2, 0, 2.0, "easeOutExpo"), "0.52": kf(0, 0, 0)}},
            "rail_right": {"position": {"0.0": kf(0, 0, 0), "0.08": kf(1.2, 0, 2.0, "easeOutExpo"), "0.52": kf(0, 0, 0)}},
        }),
        ("plasma_cutter", "plasma_slash", "flame_arc", {
            "jaw_top": {"rotation": {"0.0": kf(0, 0, 0), "0.14": kf(-22, 0, 0, "easeOutExpo"), "0.58": kf(0, 0, 0)}},
            "jaw_bot": {"rotation": {"0.0": kf(0, 0, 0), "0.14": kf(22, 0, 0, "easeOutExpo"), "0.58": kf(0, 0, 0)}},
        }),
        ("steam_pilebunker", "steam_slam", "steam_vent", {
            "piston_spike": {"position": {"0.0": kf(0, 0, 0), "0.08": kf(0, 0, -9.5, "easeOutExpo"), "0.34": kf(0, 0, -8.5), "0.64": kf(0, 0, 0, "easeInOutSine")}},
        }),
        ("resonance_cannon", "resonance_pulse", "rune_glow", {
            "ring_front": {
                "rotation": {"0.0": kf(0, 0, 0), "0.18": kf(0, 0, 180, "easeOutExpo"), "0.62": kf(0, 0, 360)},
                "scale": {"0.0": kf(1, 1, 1), "0.14": kf(1.38, 1.38, 1.15, "easeOutExpo"), "0.62": kf(1, 1, 1)},
            },
        }),
        ("phase_blade", "phase_dash", "spark_burst", {
            "blade_core": {"rotation": {"0.0": kf(0, 0, 0), "0.12": kf(58, -28, -16, "easeOutExpo"), "0.52": kf(0, 0, 0, "easeInOutSine")}},
        }),
        ("aqueduct_harpoon", "harpoon_fire", "bubble_burst", {
            "harpoon_spear": {"position": {"0.0": kf(0, 0, 0), "0.09": kf(0, 0, -10.5, "easeOutExpo"), "0.58": kf(0, 0, 0, "easeInOutSine")}},
        }),
        ("kinetic_phase_shield", "shield_block", "rune_glow", {
            "wing_left": {"position": {"0.0": kf(0, 0, 0), "0.14": kf(-2.4, 0, -0.8, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
            "wing_right": {"position": {"0.0": kf(0, 0, 0), "0.14": kf(2.4, 0, -0.8, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
        }),
        ("grappling_hook", "grapple_fire", "spark_burst", {
            "hook_head": {
                "position": {"0.0": kf(0, 0, 0), "0.10": kf(0, 0, -8.0, "easeOutExpo"), "0.55": kf(0, 0, 0)},
                "rotation": {"0.0": kf(0, 0, 0), "0.15": kf(0, 0, 180, "easeOutExpo"), "0.55": kf(0, 0, 360)},
            },
        }),
        ("silicon_shard_rifle", "shard_fire", "soul_burst", {
            "shard_crown": {"scale": {"0.0": kf(1, 1, 1), "0.09": kf(1.32, 1.32, 1.12, "easeOutExpo"), "0.52": kf(1, 1, 1)}},
        }),
    ]

    for key, snd, ptc, extra_fire in weapon_specs:
        idle = anim_clip(2.4, True, {
            "weapon_body": {"position": {"0.0": kf(0, 0, 0), "1.2": kf(0, 0.25, 0), "2.4": kf(0, 0, 0)}},
            "emitter_core": {"scale": {"0.0": kf(1, 1, 1), "1.2": kf(1.08, 1.08, 1.05), "2.4": kf(1, 1, 1)}},
        })
        fire_bones = {
            "weapon_body": {
                "position": {"0.0": kf(0, 0, 0), "0.09": kf(0, 0.4, 2.8, "easeOutExpo"), "0.58": kf(0, 0, 0)},
                "rotation": {"0.0": kf(0, 0, 0), "0.09": kf(-18, 0, 0, "easeOutExpo"), "0.58": kf(0, 0, 0)},
            },
            "emitter_core": {"scale": {"0.0": kf(1, 1, 1), "0.09": kf(1.45, 1.45, 1.25, "easeOutExpo"), "0.58": kf(1, 1, 1)}},
        }
        fire_bones.update(extra_fire)
        fire = anim_clip(0.65, False, fire_bones, sounds={"0.06": snd}, particles={"0.06": ptc})
        filter_and_save(key, {f"animation.{key}.idle": idle, f"animation.{key}.fire": fire})


def main():
    # Regular sector defenses (bipeds)
    make_articulated_biped_anims("safeguard_exterminator", "agile", "step", "rail_zap", "spark_burst", "alert", "spark_burst")
    make_articulated_biped_anims("stone_sentinel", "heavy", "step", "steam_slam", "slam_impact", "boss_roar", "rune_glow")
    make_articulated_biped_anims("steam_automaton", "heavy", "step", "steam_slam", "steam_vent", "steam_slam", "flame_arc")
    make_articulated_biped_anims("energy_wraith", "floaty", "step", "rail_zap", "spark_burst", "phase_dash", "soul_burst")
    make_articulated_biped_anims("aqueduct_stalker", "agile", "step", "harpoon_fire", "bubble_burst", "harpoon_fire", "bubble_burst")
    make_articulated_biped_anims("silicon_life", "agile", "step", "shard_fire", "soul_burst", "shard_fire", "soul_burst")

    # Lore Anomalies (NPCs)
    make_articulated_biped_anims("the_architect", "npc", has_attack=False)
    make_articulated_biped_anims("the_monk", "npc", has_attack=False)
    make_articulated_biped_anims("the_child", "floaty", has_attack=False)
    make_articulated_biped_anims("the_engineer", "npc", has_attack=False)

    # Humanoid Sub-Bosses & Bosses
    make_articulated_biped_anims("the_lictor", "monumental", "step", "steam_slam", "slam_impact", "boss_roar", "rune_glow")
    make_articulated_biped_anims("mnemosyne", "monumental", "step", "resonance_pulse", "rune_glow", "boss_roar", "rune_glow")
    make_articulated_biped_anims("the_inspector", "agile", "step", "plasma_slash", "steam_vent", "alert", "steam_vent")
    make_articulated_biped_anims("the_diver", "heavy", "step", "harpoon_fire", "bubble_burst", "steam_slam", "bubble_burst")
    make_articulated_biped_anims("network_archon", "monumental", "step", "rail_zap", "spark_burst", "gbe_fire", "spark_burst")
    make_articulated_biped_anims("impossible_cartographer", "floaty", "step", "phase_dash", "rune_glow", "boss_roar", "soul_burst")
    make_articulated_biped_anims("the_first_error", "agile", "step", "phase_dash", "soul_burst", "boss_roar", "soul_burst")
    make_articulated_biped_anims("the_palimpsest", "monumental", "step", "gbe_fire", "rune_glow", "boss_roar", "soul_burst")

    # Non-Biped Colossi, Serpents & Biomechanical IK Exarch
    anim_colossal_mech("builder", is_mother=False)
    anim_colossal_mech("mother_machine", is_mother=True)
    anim_duct_leviathan()
    anim_counterweight()
    anim_safeguard_exarch()

    # 6 Living Fauna
    anim_living_fauna()

    # 5 Non-Humanoid Biomechanical / Alien Entities
    anim_non_humanoid_mobs()

    # All 11 3D Weapons
    anim_all_weapons()

    print("Generated ALL 45 articulated GeckoLib 4.7.6 super-animations with sound & particle keyframes!")


def anim_non_humanoid_mobs():
    # 1. Grav Turret — Counter-rotating gyroscopic rings + tri-blade recoil flare
    k = "grav_turret"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(3.0, True, {
            "root": {"position": {"0.0": kf(0, 0, 0), "1.5": kf(0, 2.8, 0), "3.0": kf(0, 0, 0)}},
            "core_octa": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.0": kf(0, 360, 0, "linear")}},
            "ring_outer": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.0": kf(15, -360, -15, "linear")}},
            "ring_inner": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.0": kf(-360, 180, 0, "linear")}},
        }),
        f"animation.{k}.walk": anim_clip(1.5, True, {
            "root": {"position": {"0.0": kf(0, 1.0, 0), "0.75": kf(0, 3.2, 0), "1.5": kf(0, 1.0, 0)}},
            "core_octa": {"rotation": {"0.0": kf(12, 0, 0, "linear"), "1.5": kf(12, 360, 0, "linear")}},
            "ring_outer": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.5": kf(0, -360, 0, "linear")}},
            "ring_inner": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.5": kf(360, 0, 360, "linear")}},
        }),
        f"animation.{k}.attack": anim_clip(0.75, False, {
            "eye_lens": {"scale": {"0.0": kf(1, 1, 1), "0.22": kf(1.55, 1.55, 1.3, "easeOutExpo"), "0.75": kf(1, 1, 1)}},
            "blade_1": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-28, 0, 0, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
            "blade_2": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-28, 0, 0, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
            "blade_3": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-28, 0, 0, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
            "ring_outer": {"rotation": {"0.0": kf(0, 0, 0), "0.25": kf(0, 260, 0, "easeOutExpo"), "0.75": kf(0, 360, 0)}},
        }, sounds={"0.22": "rail_zap"}, particles={"0.22": "spark_burst"}),
        f"animation.{k}.special": anim_clip(1.0, False, {
            "core_octa": {"rotation": {"0.0": kf(0, 0, 0), "0.5": kf(0, 720, 0, "easeOutExpo"), "1.0": kf(0, 720, 0)}},
            "ring_inner": {"scale": {"0.0": kf(1, 1, 1), "0.4": kf(1.35, 1.35, 1.35, "easeOutExpo"), "1.0": kf(1, 1, 1)}},
        }, sounds={"0.4": "alert"}, particles={"0.4": "spark_burst"}),
    })

    # 2. Silicon Harvester — Biomechanical stilt-strider gait + predatory scythe slash
    k = "silicon_harvester"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(2.8, True, {
            "carapace": {"position": {"0.0": kf(0, 0, 0), "1.4": kf(0, -1.6, 0), "2.8": kf(0, 0, 0)}},
            "head": {"rotation": {"0.0": kf(4, -10, 0), "1.4": kf(-4, 10, 0), "2.8": kf(4, -10, 0)}},
            "scythe": {"rotation": {"0.0": kf(0, 0, 0), "1.4": kf(14, 0, 0), "2.8": kf(0, 0, 0)}},
        }),
        f"animation.{k}.walk": anim_clip(0.9, True, {
            "carapace": {"position": {"0.0": kf(0, 0, 0), "0.225": kf(0, 1.8, 0), "0.45": kf(0, -0.6, 0), "0.675": kf(0, 1.8, 0), "0.9": kf(0, 0, 0)},
                         "rotation": {"0.0": kf(4, 0, 4), "0.45": kf(4, 0, -4), "0.9": kf(4, 0, 4)}},
            "leg_fl": {"rotation": {"0.0": kf(-28, 0, 0), "0.45": kf(28, 0, 0), "0.9": kf(-28, 0, 0)}},
            "leg_br": {"rotation": {"0.0": kf(-28, 0, 0), "0.45": kf(28, 0, 0), "0.9": kf(-28, 0, 0)}},
            "leg_fr": {"rotation": {"0.0": kf(28, 0, 0), "0.45": kf(-28, 0, 0), "0.9": kf(28, 0, 0)}},
            "leg_bl": {"rotation": {"0.0": kf(28, 0, 0), "0.45": kf(-28, 0, 0), "0.9": kf(28, 0, 0)}},
            "scythe": {"rotation": {"0.0": kf(-12, 0, 0), "0.45": kf(12, 0, 0), "0.9": kf(-12, 0, 0)}},
        }, sounds={"0.225": "step", "0.675": "step"}),
        f"animation.{k}.attack": anim_clip(0.7, False, {
            "carapace": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-16, 0, 0, "easeInBack"), "0.4": kf(22, 0, 0, "easeOutExpo"), "0.7": kf(0, 0, 0)}},
            "head": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-24, 0, 0, "easeInBack"), "0.4": kf(26, 0, 0, "easeOutExpo"), "0.7": kf(0, 0, 0)}},
            "scythe": {"rotation": {"0.0": kf(0, 0, 0), "0.22": kf(-62, 0, 0, "easeInBack"), "0.4": kf(46, 0, 0, "easeOutExpo"), "0.7": kf(0, 0, 0)}},
        }, sounds={"0.38": "plasma_slash"}, particles={"0.38": "soul_burst"}),
        f"animation.{k}.special": anim_clip(1.0, False, {
            "carapace": {"position": {"0.0": kf(0, 0, 0), "0.35": kf(0, 3.5, 0, "easeOutExpo"), "1.0": kf(0, 0, 0)}},
            "head": {"rotation": {"0.0": kf(0, 0, 0), "0.35": kf(-32, 0, 0, "easeOutExpo"), "1.0": kf(0, 0, 0)}},
            "scythe": {"rotation": {"0.0": kf(0, 0, 0), "0.35": kf(-82, 0, 0, "easeOutExpo"), "1.0": kf(0, 0, 0)}},
        }, sounds={"0.35": "shard_fire"}, particles={"0.35": "soul_burst"}),
    })

    # 3. Abyssal Medusa — Rhythmic bell-pulsation + 6 trailing wave tentacles + EMP discharge
    k = "abyssal_medusa"
    t_idle = {
        "root": {"position": {"0.0": kf(0, 0, 0), "1.4": kf(0, 4.2, 0), "2.8": kf(0, 0, 0)}},
        "bell_dome": {"scale": {"0.0": kf(1.05, 0.94, 1.05), "1.4": kf(0.92, 1.12, 0.92), "2.8": kf(1.05, 0.94, 1.05)}},
        "core_orb": {"scale": {"0.0": kf(1, 1, 1), "1.4": kf(1.22, 1.22, 1.22), "2.8": kf(1, 1, 1)}},
    }
    t_walk = {
        "root": {"position": {"0.0": kf(0, 0.5, 0), "0.7": kf(0, 4.8, 0), "1.4": kf(0, 0.5, 0)}},
        "bell_dome": {"rotation": {"0.0": kf(16, 0, 0), "0.7": kf(24, 0, 0), "1.4": kf(16, 0, 0)},
                      "scale": {"0.0": kf(1.12, 0.88, 1.12), "0.7": kf(0.88, 1.18, 0.88), "1.4": kf(1.12, 0.88, 1.12)}},
    }
    t_spec = {
        "bell_dome": {"scale": {"0.0": kf(1, 1, 1), "0.35": kf(0.82, 1.25, 0.82, "easeInBack"), "0.55": kf(1.32, 0.78, 1.32, "easeOutExpo"), "1.1": kf(1, 1, 1)}},
        "core_orb": {"scale": {"0.0": kf(1, 1, 1), "0.55": kf(1.75, 1.75, 1.75, "easeOutExpo"), "1.1": kf(1, 1, 1)}},
    }
    for i in range(1, 7):
        sgn = 1 if i % 2 == 0 else -1
        t_idle[f"tentacle_{i}"] = {"rotation": {"0.0": kf(12 * sgn, 0, 10 * sgn), "1.4": kf(-14 * sgn, 0, -10 * sgn), "2.8": kf(12 * sgn, 0, 10 * sgn)}}
        t_walk[f"tentacle_{i}"] = {"rotation": {"0.0": kf(26, 0, 8 * sgn), "0.7": kf(42, 0, -8 * sgn), "1.4": kf(26, 0, 8 * sgn)}}
        t_spec[f"tentacle_{i}"] = {"rotation": {"0.0": kf(0, 0, 0), "0.55": kf(-44 * sgn, 0, 44 * sgn, "easeOutExpo"), "1.1": kf(0, 0, 0)}}
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(2.8, True, t_idle),
        f"animation.{k}.walk": anim_clip(1.4, True, t_walk, particles={"0.7": "bubble_burst"}),
        f"animation.{k}.attack": anim_clip(0.75, False, t_spec, sounds={"0.5": "rail_zap"}, particles={"0.5": "spark_burst"}),
        f"animation.{k}.special": anim_clip(1.1, False, t_spec, sounds={"0.55": "resonance_pulse"}, particles={"0.55": "spark_burst"}),
    })

    # 4. Pipe Crawler — Sinuous 6-segment centipede undulation + snapping hydraulic mandibles
    k = "pipe_crawler"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(2.2, True, {
            "head": {"rotation": {"0.0": kf(0, -8, 0), "1.1": kf(0, 8, 0), "2.2": kf(0, -8, 0)}},
            "mandible_l": {"rotation": {"0.0": kf(0, -6, 0), "1.1": kf(0, 14, 0), "2.2": kf(0, -6, 0)}},
            "mandible_r": {"rotation": {"0.0": kf(0, 6, 0), "1.1": kf(0, -14, 0), "2.2": kf(0, 6, 0)}},
            "seg_1": {"rotation": {"0.0": kf(0, 6, 0), "1.1": kf(0, -6, 0), "2.2": kf(0, 6, 0)}},
            "seg_3": {"rotation": {"0.0": kf(0, -8, 0), "1.1": kf(0, 8, 0), "2.2": kf(0, -8, 0)}},
        }),
        f"animation.{k}.walk": anim_clip(0.64, True, {
            "head": {"rotation": {"0.0": kf(0, -14, 0), "0.32": kf(0, 14, 0), "0.64": kf(0, -14, 0)}},
            "seg_1": {"rotation": {"0.0": kf(0, 18, 0), "0.32": kf(0, -18, 0), "0.64": kf(0, 18, 0)}},
            "seg_2": {"rotation": {"0.0": kf(0, -22, 0), "0.32": kf(0, 22, 0), "0.64": kf(0, -22, 0)}},
            "seg_3": {"rotation": {"0.0": kf(0, 24, 0), "0.32": kf(0, -24, 0), "0.64": kf(0, 24, 0)}},
            "seg_4": {"rotation": {"0.0": kf(0, -26, 0), "0.32": kf(0, 26, 0), "0.64": kf(0, -26, 0)}},
            "seg_5": {"rotation": {"0.0": kf(0, 28, 0), "0.32": kf(0, -28, 0), "0.64": kf(0, 28, 0)}},
        }),
        f"animation.{k}.attack": anim_clip(0.55, False, {
            "head": {"rotation": {"0.0": kf(0, 0, 0), "0.18": kf(-22, 0, 0, "easeInBack"), "0.32": kf(16, 0, 0, "easeOutExpo"), "0.55": kf(0, 0, 0)}},
            "mandible_l": {"rotation": {"0.0": kf(0, 0, 0), "0.18": kf(0, -34, 0), "0.32": kf(0, 22, 0, "easeOutExpo"), "0.55": kf(0, 0, 0)}},
            "mandible_r": {"rotation": {"0.0": kf(0, 0, 0), "0.18": kf(0, 34, 0), "0.32": kf(0, -22, 0, "easeOutExpo"), "0.55": kf(0, 0, 0)}},
        }, sounds={"0.3": "plasma_slash"}, particles={"0.3": "spark_burst"}),
        f"animation.{k}.special": anim_clip(0.75, False, {
            "head": {"rotation": {"0.0": kf(0, 0, 0), "0.35": kf(-35, 0, 0, "easeOutExpo"), "0.75": kf(0, 0, 0)}},
            "mandible_l": {"rotation": {"0.0": kf(0, 0, 0), "0.35": kf(0, -40, 0), "0.75": kf(0, 0, 0)}},
            "mandible_r": {"rotation": {"0.0": kf(0, 0, 0), "0.35": kf(0, 40, 0), "0.75": kf(0, 0, 0)}},
        }, sounds={"0.35": "alert"}),
    })

    # 5. Chorus Obelisk — Counter-rotating floating pyramid tiers + golden resonance flare
    k = "chorus_obelisk"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(4.0, True, {
            "root": {"position": {"0.0": kf(0, 0, 0), "2.0": kf(0, 3.6, 0), "4.0": kf(0, 0, 0)}},
            "tier_bottom": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "4.0": kf(0, 360, 0, "linear")}},
            "tier_mid": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "4.0": kf(0, -360, 0, "linear")}},
            "tier_top": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "4.0": kf(0, 360, 0, "linear")}},
            "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "4.0": kf(0, -360, 0, "linear")}},
        }),
        f"animation.{k}.walk": anim_clip(2.0, True, {
            "root": {"position": {"0.0": kf(0, 1.2, 0), "1.0": kf(0, 4.4, 0), "2.0": kf(0, 1.2, 0)}},
            "tier_bottom": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "2.0": kf(0, 360, 0, "linear")}},
            "tier_mid": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "2.0": kf(0, -360, 0, "linear")}},
            "tier_top": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "2.0": kf(0, 360, 0, "linear")}},
            "halo": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "2.0": kf(0, -360, 0, "linear")}},
        }),
        f"animation.{k}.attack": anim_clip(0.95, False, {
            "tier_top": {"position": {"0.0": kf(0, 0, 0), "0.4": kf(0, 5.5, 0, "easeOutExpo"), "0.95": kf(0, 0, 0)}},
            "tier_bottom": {"position": {"0.0": kf(0, 0, 0), "0.4": kf(0, -3.5, 0, "easeOutExpo"), "0.95": kf(0, 0, 0)}},
            "crystal_core": {"scale": {"0.0": kf(1, 1, 1), "0.4": kf(1.5, 1.25, 1.5, "easeOutExpo"), "0.95": kf(1, 1, 1)}},
        }, sounds={"0.4": "resonance_pulse"}, particles={"0.4": "rune_glow"}),
        f"animation.{k}.special": anim_clip(1.25, False, {
            "tier_top": {"position": {"0.0": kf(0, 0, 0), "0.48": kf(0, 8.0, 0, "easeOutExpo"), "1.25": kf(0, 0, 0)},
                         "rotation": {"0.0": kf(0, 0, 0), "0.48": kf(0, 540, 0, "easeOutExpo"), "1.25": kf(0, 720, 0)}},
            "tier_mid": {"rotation": {"0.0": kf(0, 0, 0), "0.48": kf(0, -540, 0, "easeOutExpo"), "1.25": kf(0, -720, 0)}},
            "tier_bottom": {"position": {"0.0": kf(0, 0, 0), "0.48": kf(0, -4.5, 0, "easeOutExpo"), "1.25": kf(0, 0, 0)}},
            "crystal_core": {"scale": {"0.0": kf(1, 1, 1), "0.48": kf(1.75, 1.35, 1.75, "easeOutExpo"), "1.25": kf(1, 1, 1)}},
            "halo": {"scale": {"0.0": kf(1, 1, 1), "0.48": kf(1.45, 1.45, 1.45, "easeOutExpo"), "1.25": kf(1, 1, 1)}},
        }, sounds={"0.48": "resonance_pulse"}, particles={"0.48": "rune_glow"}),
    })

    # 6. Path Builder — Spider-Crane Bridge Constructor
    k = "path_builder"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(3.2, True, {
            "chassis": {"position": {"0.0": kf(0, 0, 0), "1.6": kf(0, -0.8, 0), "3.2": kf(0, 0, 0)}},
            "sensor_head": {"rotation": {"0.0": kf(0, -16, 0), "1.6": kf(4, 16, 0), "3.2": kf(0, -16, 0)}},
            "hopper_drum": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "3.2": kf(0, 360, 0, "linear")}},
        }),
        f"animation.{k}.walk": anim_clip(1.0, True, {
            "chassis": {"position": {"0.0": kf(0, 0, 0), "0.25": kf(0, 1.0, 0), "0.5": kf(0, -0.4, 0), "0.75": kf(0, 1.0, 0), "1.0": kf(0, 0, 0)}},
            "leg_fl": {"rotation": {"0.0": kf(-22, 0, 0), "0.5": kf(22, 0, 0), "1.0": kf(-22, 0, 0)}},
            "leg_br": {"rotation": {"0.0": kf(-22, 0, 0), "0.5": kf(22, 0, 0), "1.0": kf(-22, 0, 0)}},
            "leg_fr": {"rotation": {"0.0": kf(22, 0, 0), "0.5": kf(-22, 0, 0), "1.0": kf(22, 0, 0)}},
            "leg_bl": {"rotation": {"0.0": kf(22, 0, 0), "0.5": kf(-22, 0, 0), "1.0": kf(22, 0, 0)}},
            "hopper_drum": {"rotation": {"0.0": kf(0, 0, 0, "linear"), "1.0": kf(0, 180, 0, "linear")}},
        }, sounds={"0.25": "step", "0.75": "step"}),
        f"animation.{k}.build": anim_clip(1.2, False, {
            "chassis": {"rotation": {"0.0": kf(0, 0, 0), "0.3": kf(14, 0, 0), "0.9": kf(14, 0, 0), "1.2": kf(0, 0, 0)}},
            "crane_l": {"rotation": {"0.0": kf(0, 0, 0), "0.3": kf(24, -12, 0), "0.6": kf(16, -6, 0), "0.9": kf(26, -14, 0), "1.2": kf(0, 0, 0)}},
            "crane_r": {"rotation": {"0.0": kf(0, 0, 0), "0.3": kf(24, 12, 0), "0.6": kf(16, 6, 0), "0.9": kf(26, 14, 0), "1.2": kf(0, 0, 0)}},
            "welder_l": {"rotation": {"0.0": kf(0, 0, 0), "0.3": kf(-28, 0, 0), "0.9": kf(-14, 0, 0), "1.2": kf(0, 0, 0)}},
            "welder_r": {"rotation": {"0.0": kf(0, 0, 0), "0.3": kf(-28, 0, 0), "0.9": kf(-14, 0, 0), "1.2": kf(0, 0, 0)}},
        }, sounds={"0.35": "weld", "0.85": "weld"}, particles={"0.35": "spark_burst", "0.85": "spark_burst"}),
    })

    # 7. Elevator Cabin — Rideable Industrial Lift
    k = "elevator_cabin"
    filter_and_save(k, {
        f"animation.{k}.idle": anim_clip(2.0, True, {
            "piston_l": {"position": {"0.0": kf(0, 0, 0), "1.0": kf(0, 0.4, 0), "2.0": kf(0, 0, 0)}},
            "piston_r": {"position": {"0.0": kf(0, 0, 0), "1.0": kf(0, 0.4, 0), "2.0": kf(0, 0, 0)}},
        }),
        f"animation.{k}.move": anim_clip(0.5, True, {
            "piston_l": {"position": {"0.0": kf(0, -1.5, 0), "0.25": kf(0, 1.5, 0), "0.5": kf(0, -1.5, 0)}},
            "piston_r": {"position": {"0.0": kf(0, 1.5, 0), "0.25": kf(0, -1.5, 0), "0.5": kf(0, 1.5, 0)}},
        }),
    })


if __name__ == "__main__":
    main()
