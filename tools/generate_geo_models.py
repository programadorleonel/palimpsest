#!/usr/bin/env python3
"""
Articulated 3D Model Generator (.geo.json) for PALIMPSEST (GeckoLib 4.7.6 / NeoForge 1.21.1).
Generates:
  - 28 bespoke multi-bone articulated entity 3D models (covering all 29 registered entities:
    7 defenses/builders, 6 living ecosystem fauna, 4 lore anomalies + integrated anomaly,
    and 11 sub-bosses & monumental sector bosses including Network Archon, Counterweight & Cartographer!)
  - 11 bespoke 3D weapon & traversal tool models (all weapons upgraded to full 3D GeoItems!).
"""

import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest"
GEO_DIR = ASSETS / "geo"


def save_json(path: Path, data: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)


def make_geo(name: str, tw: int, th: int, bw: float, bh: float, bones: list):
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.{name}",
                "texture_width": tw,
                "texture_height": th,
                "visible_bounds_width": bw,
                "visible_bounds_height": bh,
                "visible_bounds_offset": [0, bh / 2.0, 0]
            },
            "bones": bones
        }]
    }


def cube(origin, size, uv, inflate=0.0, mirror=False, rotation=None, pivot=None):
    c = {"origin": [round(v, 2) for v in origin], "size": [round(v, 2) for v in size], "uv": uv}
    if inflate:
        c["inflate"] = inflate
    if mirror:
        c["mirror"] = True
    if rotation:
        c["rotation"] = rotation
    if pivot:
        c["pivot"] = pivot
    return c


def articulated_biped(
    h_thigh=7, h_shin=7, h_pelvis=3, h_torso=6, h_chest=6, w_torso=8,
    w_arm=3.5, h_upper_arm=6, h_forearm=6, head_size=7,
    extra_pelvis=None, extra_torso=None, extra_chest=None, extra_head=None,
    visor_cubes=None, extra_r_upper=None, extra_r_fore=None,
    extra_l_upper=None, extra_l_fore=None, extra_r_thigh=None, extra_l_thigh=None,
    halo_cubes=None, halo_outer_cubes=None, wing_l_cubes=None, wing_r_cubes=None
):
    """
    Rich multi-bone articulated humanoid rig:
    root -> pelvis -> torso -> chest -> neck -> head (+ visor)
                    -> right_arm -> right_forearm
                    -> left_arm  -> left_forearm
                    -> right_thigh -> right_shin
                    -> left_thigh  -> left_shin
                    (+ optional halo, halo_outer, wing_l, wing_r)
    """
    leg_h = h_thigh + h_shin
    pelvis_y = leg_h
    torso_y = pelvis_y + h_pelvis
    chest_y = torso_y + h_torso
    neck_y = chest_y + h_chest
    head_y = neck_y + 1.5
    sh_y = neck_y - 1.2
    sh_x = w_torso / 2.0 + 1.0
    hip_x = max(2.2, w_torso * 0.27)

    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "pelvis", "parent": "root", "pivot": [0, pelvis_y, 0], "cubes": [
            cube([-w_torso * 0.48, pelvis_y, -2.4], [w_torso * 0.96, h_pelvis, 4.8], [0, 26])
        ] + (extra_pelvis or [])},
        {"name": "torso", "parent": "pelvis", "pivot": [0, torso_y, 0], "cubes": [
            cube([-w_torso * 0.44, torso_y, -2.2], [w_torso * 0.88, h_torso, 4.4], [0, 16])
        ] + (extra_torso or [])},
        {"name": "chest", "parent": "torso", "pivot": [0, chest_y, 0], "cubes": [
            cube([-w_torso * 0.56, chest_y, -3.0], [w_torso * 1.12, h_chest, 6.0], [0, 14]),
            # Sculpted armored clavicle collar + dorsal spine core
            cube([-w_torso * 0.52, chest_y + h_chest - 1.5, -3.3], [w_torso * 1.04, 1.8, 6.6], [30, 16]),
            cube([-1.6, chest_y + 1.0, 2.8], [3.2, h_chest - 1.5, 1.5], [28, 2]),
        ] + (extra_chest or [])},
        {"name": "neck", "parent": "chest", "pivot": [0, neck_y, 0], "cubes": [
            cube([-1.5, neck_y - 0.5, -1.5], [3.0, 2.4, 3.0], [20, 0])
        ]},
        {"name": "head", "parent": "neck", "pivot": [0, head_y, 0], "cubes": [
            cube([-head_size / 2.0, head_y, -head_size / 2.0], [head_size, head_size, head_size], [0, 0])
        ] + (extra_head or [])},
        {"name": "visor", "parent": "head", "pivot": [0, head_y + head_size * 0.45, -head_size / 2.0], "cubes": visor_cubes or [
            cube([-head_size * 0.44, head_y + head_size * 0.34, -head_size / 2.0 - 0.6], [head_size * 0.88, 2.0, 1.0], [28, 0])
        ]},
        # Right Arm + Articulated Forearm
        {"name": "right_arm", "parent": "chest", "pivot": [-sh_x, sh_y, 0], "cubes": [
            cube([-sh_x - w_arm * 0.8, sh_y - 1.2, -w_arm * 0.65], [w_arm * 1.15, 2.6, w_arm * 1.3], [32, 24]),
            cube([-sh_x - w_arm * 0.65, sh_y - h_upper_arm, -w_arm * 0.5], [w_arm, h_upper_arm, w_arm], [0, 36])
        ] + (extra_r_upper or [])},
        {"name": "right_forearm", "parent": "right_arm", "pivot": [-sh_x - w_arm * 0.15, sh_y - h_upper_arm, 0], "cubes": [
            cube([-sh_x - w_arm * 0.6, sh_y - h_upper_arm - h_forearm, -w_arm * 0.48], [w_arm * 0.92, h_forearm, w_arm * 0.96], [14, 36])
        ] + (extra_r_fore or [])},
        # Left Arm + Articulated Forearm
        {"name": "left_arm", "parent": "chest", "pivot": [sh_x, sh_y, 0], "cubes": [
            cube([sh_x - w_arm * 0.35, sh_y - 1.2, -w_arm * 0.65], [w_arm * 1.15, 2.6, w_arm * 1.3], [32, 24], mirror=True),
            cube([sh_x - w_arm * 0.35, sh_y - h_upper_arm, -w_arm * 0.5], [w_arm, h_upper_arm, w_arm], [0, 36], mirror=True)
        ] + (extra_l_upper or [])},
        {"name": "left_forearm", "parent": "left_arm", "pivot": [sh_x + w_arm * 0.15, sh_y - h_upper_arm, 0], "cubes": [
            cube([sh_x - w_arm * 0.32, sh_y - h_upper_arm - h_forearm, -w_arm * 0.48], [w_arm * 0.92, h_forearm, w_arm * 0.96], [14, 36], mirror=True)
        ] + (extra_l_fore or [])},
        # Articulated Thighs & Shins
        {"name": "right_thigh", "parent": "pelvis", "pivot": [-hip_x, pelvis_y, 0], "cubes": [
            cube([-hip_x - 1.9, h_shin, -2.0], [3.8, h_thigh, 4.0], [28, 36])
        ] + (extra_r_thigh or [])},
        {"name": "right_shin", "parent": "right_thigh", "pivot": [-hip_x, h_shin, 0], "cubes": [
            cube([-hip_x - 1.75, 0, -1.85], [3.5, h_shin, 3.7], [42, 36]),
            cube([-hip_x - 1.9, 0, -2.8], [3.8, 1.8, 4.8], [28, 48])
        ]},
        {"name": "left_thigh", "parent": "pelvis", "pivot": [hip_x, pelvis_y, 0], "cubes": [
            cube([hip_x - 1.9, h_shin, -2.0], [3.8, h_thigh, 4.0], [28, 36], mirror=True)
        ] + (extra_l_thigh or [])},
        {"name": "left_shin", "parent": "left_thigh", "pivot": [hip_x, h_shin, 0], "cubes": [
            cube([hip_x - 1.75, 0, -1.85], [3.5, h_shin, 3.7], [42, 36], mirror=True),
            cube([hip_x - 1.9, 0, -2.8], [3.8, 1.8, 4.8], [28, 48], mirror=True)
        ]},
    ]
    if halo_cubes:
        bones.append({"name": "halo", "parent": "chest", "pivot": [0, head_y + 4, 2], "cubes": halo_cubes})
    if halo_outer_cubes:
        bones.append({"name": "halo_outer", "parent": "chest", "pivot": [0, head_y + 4, 2], "cubes": halo_outer_cubes})
    if wing_l_cubes:
        bones.append({"name": "wing_l", "parent": "chest", "pivot": [w_torso * 0.5, chest_y + h_chest * 0.6, 3.2], "cubes": wing_l_cubes})
    if wing_r_cubes:
        bones.append({"name": "wing_r", "parent": "chest", "pivot": [-w_torso * 0.5, chest_y + h_chest * 0.6, 3.2], "cubes": wing_r_cubes})
    return bones


def ring_cubes(cx, cy, cz, r, thickness=1.6, depth=1.6, uv=None):
    uv = uv or [28, 0]
    s = r * 0.72
    return [
        cube([cx - r, cy + r - thickness, cz - depth / 2], [r * 2, thickness, depth], uv),
        cube([cx - r, cy - r, cz - depth / 2], [r * 2, thickness, depth], uv),
        cube([cx - r, cy - r, cz - depth / 2], [thickness, r * 2, depth], uv),
        cube([cx + r - thickness, cy - r, cz - depth / 2], [thickness, r * 2, depth], uv),
        cube([cx - s - 1, cy + s - 1, cz - depth / 2], [2.4, 2.4, depth], uv),
        cube([cx + s - 1.4, cy + s - 1, cz - depth / 2], [2.4, 2.4, depth], uv),
        cube([cx - s - 1, cy - s - 1.4, cz - depth / 2], [2.4, 2.4, depth], uv),
        cube([cx + s - 1.4, cy - s - 1.4, cz - depth / 2], [2.4, 2.4, depth], uv),
    ]


def colossal_mech_bones(is_mother=False):
    """Articulated 4-legged / heavy boom industrial colossus (Builder & Mother Machine)."""
    return [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "chassis", "parent": "root", "pivot": [0, 22, 0], "cubes": [
            cube([-15, 20, -13], [30, 18, 26], [0, 0]),
            cube([-12, 38, -10], [24, 10, 20], [0, 44]),
            cube([-9, 24, -15], [18, 11, 3], [28, 0]),  # glowing furnace/sensor front plate
            cube([-17, 25, -7], [3, 10, 14], [0, 44]),
            cube([14, 25, -7], [3, 10, 14], [0, 44]),
        ] + ([
            cube([-11, 48, -8], [22, 6, 16], [0, 44]),
            cube([-5, 54, -5], [10, 8, 10], [28, 0]),  # crown furnace turret
        ] if is_mother else [])},
        {"name": "sensor_head", "parent": "chassis", "pivot": [0, 46 if is_mother else 43, -10], "cubes": [
            cube([-6, 44 if is_mother else 40, -15], [12, 8, 9], [0, 0]),
            cube([-5, 46 if is_mother else 42, -16], [10, 3, 2], [28, 0]),
        ]},
        {"name": "smokestack_r", "parent": "chassis", "pivot": [-11, 46, 8], "cubes": [
            cube([-14, 46, 5], [5, 16 if is_mother else 10, 5], [0, 44]),
            cube([-15, 60 if is_mother else 54, 4], [7, 2.5, 7], [28, 0]),
        ]},
        {"name": "smokestack_l", "parent": "chassis", "pivot": [11, 46, 8], "cubes": [
            cube([9, 46, 5], [5, 16 if is_mother else 10, 5], [0, 44]),
            cube([8, 60 if is_mother else 54, 4], [7, 2.5, 7], [28, 0]),
        ]},
        {"name": "right_boom", "parent": "chassis", "pivot": [-16, 36, 0], "cubes": [
            cube([-22, 22, -4], [6, 18, 8], [0, 74]),
            cube([-23, 35, -5], [8, 5, 10], [28, 0]),
        ]},
        {"name": "right_claw", "parent": "right_boom", "pivot": [-19, 22, 0], "cubes": [
            cube([-22, 10, -5], [6, 12, 10], [0, 74]),
            cube([-23, 7, -11], [3, 6, 12], [28, 0]),
            cube([-18, 7, -11], [3, 6, 12], [28, 0]),
        ]},
        {"name": "left_boom", "parent": "chassis", "pivot": [16, 36, 0], "cubes": [
            cube([16, 22, -4], [6, 18, 8], [0, 74], mirror=True),
            cube([15, 35, -5], [8, 5, 10], [28, 0]),
        ]},
        {"name": "left_claw", "parent": "left_boom", "pivot": [19, 22, 0], "cubes": [
            cube([16, 10, -5], [6, 12, 10], [0, 74], mirror=True),
            cube([16, 7, -11], [3, 6, 12], [28, 0]),
            cube([20, 7, -11], [3, 6, 12], [28, 0]),
        ]},
        {"name": "leg_fl", "parent": "root", "pivot": [11, 20, -9], "cubes": [cube([8, 0, -12], [6, 21, 6], [28, 74])]},
        {"name": "leg_fr", "parent": "root", "pivot": [-11, 20, -9], "cubes": [cube([-14, 0, -12], [6, 21, 6], [28, 74])]},
        {"name": "leg_bl", "parent": "root", "pivot": [11, 20, 9], "cubes": [cube([8, 0, 6], [6, 21, 6], [28, 74])]},
        {"name": "leg_br", "parent": "root", "pivot": [-11, 20, 9], "cubes": [cube([-14, 0, 6], [6, 21, 6], [28, 74])]},
    ]


def leviathan_bones():
    """Massive multi-segment articulated hydraulic sea serpent (Duct Leviathan)."""
    return [
        {"name": "root", "pivot": [0, 14, 0]},
        {"name": "head_main", "parent": "root", "pivot": [0, 16, -12], "cubes": [
            cube([-8, 12, -26], [16, 11, 16], [0, 0]),
            cube([-7, 15, -28], [14, 4, 3], [28, 0]),  # bioluminescent sonar visor array
            cube([-3, 23, -24], [6, 4, 14], [28, 0]),  # dorsal head fin
        ]},
        {"name": "jaw", "parent": "head_main", "pivot": [0, 12, -14], "cubes": [
            cube([-6.5, 8, -25], [13, 4, 13], [0, 18]),
            cube([-6, 11, -24], [2, 2.5, 10], [28, 0]),
            cube([4, 11, -24], [2, 2.5, 10], [28, 0]),
        ]},
        {"name": "seg1", "parent": "root", "pivot": [0, 15, -10], "cubes": [
            cube([-9, 9, -10], [18, 14, 16], [0, 16]),
            cube([-2, 23, -8], [4, 6, 12], [28, 0]),
        ]},
        {"name": "fin_r", "parent": "seg1", "pivot": [-9, 13, -4], "cubes": [
            cube([-24, 11, -8], [15, 2.5, 11], [0, 36]),
            cube([-22, 11.5, -5], [12, 1.5, 4], [28, 0]),
        ]},
        {"name": "fin_l", "parent": "seg1", "pivot": [9, 13, -4], "cubes": [
            cube([9, 11, -8], [15, 2.5, 11], [0, 36], mirror=True),
            cube([10, 11.5, -5], [12, 1.5, 4], [28, 0]),
        ]},
        {"name": "seg2", "parent": "seg1", "pivot": [0, 15, 6], "cubes": [
            cube([-7.5, 10, 6], [15, 12, 15], [0, 16]),
            cube([-1.5, 22, 8], [3, 5, 11], [28, 0]),
        ]},
        {"name": "seg3", "parent": "seg2", "pivot": [0, 15, 21], "cubes": [
            cube([-5.5, 11, 21], [11, 9, 14], [0, 36]),
            cube([-1, 20, 23], [2, 4, 10], [28, 0]),
        ]},
        {"name": "tail_fin", "parent": "seg3", "pivot": [0, 15, 35], "cubes": [
            cube([-2, 12, 35], [4, 6, 12], [0, 36]),
            cube([-1, 5, 42], [2, 20, 11], [28, 0]),
        ]},
    ]


def safeguard_exarch_bones():
    """
    Non-blocky Tsutomu Nihei Level 10 Biomechanical Arachnid-Seraph (36 articulated bones!):
      - Segmented arched spine (spine_1 -> spine_2 -> spine_3 -> abdomen -> tail_spike)
      - Splitting thoracic armor plates (chest_plate_l, chest_plate_r) enclosing glowing exposed_core!
      - Elongated skeletal biomechanical cranium with 6 sensors & dual mandibles
      - 4 dangling flexible cable tendrils (cable_1..4)
      - 6 multi-jointed arachnid IK legs (leg_r1..3, leg_l1..3: coxa -> femur -> tibia -> claw)
    """
    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "spine_1", "parent": "root", "pivot": [0, 26, 0], "cubes": [
            cube([-6, 22, -6], [12, 8, 12], [0, 0]),
            cube([-8, 25, -4], [16, 4, 8], [0, 22]),  # angled biomechanical ribcage
        ]},
        {"name": "spine_2", "parent": "spine_1", "pivot": [0, 30, -4], "cubes": [
            cube([-5, 29, -11], [10, 9, 10], [0, 0], rotation=[-18, 0, 0], pivot=[0, 30, -4]),
            cube([-2, 37, -10], [4, 7, 3], [58, 0], rotation=[-24, 0, 0], pivot=[0, 37, -9]),  # dorsal blade crest
        ]},
        # Splitting Thoracic Armor Plates + Glowing Exposed Weakpoint Core!
        {"name": "chest_plate_l", "parent": "spine_2", "pivot": [5, 33, -10], "cubes": [
            cube([1, 29, -14], [7, 10, 4], [0, 38], rotation=[0, -14, 8], pivot=[5, 33, -10]),
            cube([3, 31, -15], [4, 2, 2], [58, 0]),
        ]},
        {"name": "chest_plate_r", "parent": "spine_2", "pivot": [-5, 33, -10], "cubes": [
            cube([-8, 29, -14], [7, 10, 4], [0, 38], mirror=True, rotation=[0, 14, -8], pivot=[-5, 33, -10]),
            cube([-7, 31, -15], [4, 2, 2], [58, 0]),
        ]},
        {"name": "exposed_core", "parent": "spine_2", "pivot": [0, 33, -11], "cubes": [
            cube([-3.5, 29.5, -13.5], [7, 7, 5], [58, 0]),   # blazing weakpoint orb inside chest!
            cube([-2.0, 31.0, -14.5], [4, 4, 2], [58, 0]),
        ]},
        # Elongated Skeletal Head + Mandibles + 6 Optical Visors
        {"name": "neck", "parent": "spine_2", "pivot": [0, 38, -10], "cubes": [
            cube([-2.2, 37, -15], [4.4, 5, 7], [0, 22], rotation=[-22, 0, 0], pivot=[0, 38, -10]),
        ]},
        {"name": "head", "parent": "neck", "pivot": [0, 42, -16], "cubes": [
            cube([-4.2, 39, -25], [8.4, 6.5, 11], [0, 0], rotation=[12, 0, 0], pivot=[0, 42, -16]),
            cube([-2.5, 44, -27], [5, 3, 12], [0, 38], rotation=[22, 0, 0], pivot=[0, 44, -18]),  # swept Nihei occipital crest
            # 6 glowing crimson optical sensors
            cube([-3.8, 41.5, -26], [2.0, 1.4, 1.4], [58, 0]),
            cube([1.8, 41.5, -26], [2.0, 1.4, 1.4], [58, 0]),
            cube([-2.6, 43.2, -25.8], [1.6, 1.2, 1.4], [58, 0]),
            cube([1.0, 43.2, -25.8], [1.6, 1.2, 1.4], [58, 0]),
            cube([-1.2, 40.2, -26.2], [2.4, 1.4, 1.4], [58, 0]),
        ]},
        {"name": "jaw_l", "parent": "head", "pivot": [3, 39, -22], "cubes": [cube([2.2, 36.5, -29], [1.6, 2.2, 8], [58, 0], rotation=[10, -12, 0], pivot=[3, 39, -22])]},
        {"name": "jaw_r", "parent": "head", "pivot": [-3, 39, -22], "cubes": [cube([-3.8, 36.5, -29], [1.6, 2.2, 8], [58, 0], rotation=[10, 12, 0], pivot=[-3, 39, -22])]},
        # Rear Segmented Spine & Abdomen Tail
        {"name": "spine_3", "parent": "spine_1", "pivot": [0, 26, 6], "cubes": [
            cube([-5.5, 22, 6], [11, 7, 10], [0, 22], rotation=[14, 0, 0], pivot=[0, 26, 6]),
        ]},
        {"name": "abdomen", "parent": "spine_3", "pivot": [0, 23, 16], "cubes": [
            cube([-7, 18, 15], [14, 10, 14], [0, 0], rotation=[22, 0, 0], pivot=[0, 23, 16]),
            cube([-4, 26, 18], [8, 3, 9], [58, 0], rotation=[22, 0, 0], pivot=[0, 23, 16]),
        ]},
        {"name": "tail_spike", "parent": "abdomen", "pivot": [0, 20, 28], "cubes": [
            cube([-2, 18, 28], [4, 4, 14], [0, 38], rotation=[34, 0, 0], pivot=[0, 20, 28]),
            cube([-1, 16, 40], [2, 2, 10], [58, 0], rotation=[46, 0, 0], pivot=[0, 18, 40]),
        ]},
        # 4 Flexible Hanging Biomechanical Cables
        {"name": "cable_1", "parent": "spine_2", "pivot": [5, 29, -6], "cubes": [cube([4.4, 13, -7], [1.4, 16, 1.4], [0, 64])]},
        {"name": "cable_2", "parent": "spine_2", "pivot": [-5, 29, -6], "cubes": [cube([-5.8, 13, -7], [1.4, 16, 1.4], [0, 64])]},
        {"name": "cable_3", "parent": "abdomen", "pivot": [5, 19, 18], "cubes": [cube([4.4, 6, 17], [1.4, 14, 1.4], [0, 64])]},
        {"name": "cable_4", "parent": "abdomen", "pivot": [-5, 19, 18], "cubes": [cube([-5.8, 6, 17], [1.4, 14, 1.4], [0, 64])]},
        # Crown Orbital Safeguard Ring
        {"name": "halo", "parent": "spine_2", "pivot": [0, 44, -6], "cubes": ring_cubes(0, 44, -6, 13, 1.8, 1.8, [58, 0])},
    ]

    # 6 Multi-Jointed Arachnid IK Legs (3 right, 3 left -> 18 articulated IK leg bones!)
    leg_specs = [
        ("leg_r1", -1, -7, 26, -5, -24),
        ("leg_r2", -1, -8, 25,  1,   0),
        ("leg_r3", -1, -7, 25,  8,  26),
        ("leg_l1",  1,  7, 26, -5,  24),
        ("leg_l2",  1,  8, 25,  1,   0),
        ("leg_l3",  1,  7, 25,  8, -26),
    ]
    for pref, sgn, px, py, pz, base_yaw in leg_specs:
        fx = px + sgn * 18
        fy = py + 11
        tx = fx + sgn * 14
        ty = 0
        bones.append({
            "name": f"{pref}_coxa", "parent": "spine_1", "pivot": [px, py, pz],
            "rotation": [0, base_yaw, 0],
            "cubes": [cube([px if sgn > 0 else px - 5, py - 2, pz - 2], [5, 4, 4], [0, 38])]
        })
        bones.append({
            "name": f"{pref}_femur", "parent": f"{pref}_coxa", "pivot": [px + sgn * 4, py, pz],
            "cubes": [
                cube([px + 4 if sgn > 0 else px - 22, py - 1.5, pz - 1.8], [18, 3.2, 3.6], [0, 64],
                     rotation=[0, 0, -32 * sgn], pivot=[px + sgn * 4, py, pz]),
                cube([fx - 2.5, fy - 2, pz - 2.2], [5, 4.5, 4.4], [58, 0]),  # glowing knee hydraulic joint!
            ]
        })
        bones.append({
            "name": f"{pref}_tibia", "parent": f"{pref}_femur", "pivot": [fx, fy, pz],
            "cubes": [
                cube([fx - 1.4, 2, pz - 1.4], [2.8, fy - 2, 2.8], [0, 64],
                     rotation=[0, 0, 22 * sgn], pivot=[fx, fy, pz]),
                cube([tx - 1.2 if sgn > 0 else tx - 1.6, ty, pz - 1.2], [2.4, 6, 2.4], [58, 0]),  # needle talon claw!
            ]
        })
    return bones


def counterweight_bones():
    """Monumental Vertical Elevators Boss: Suspended kinetic counterweight colossus with twin spinning cable drums!"""
    return [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "core_block", "parent": "root", "pivot": [0, 24, 0], "cubes": [
            cube([-11, 14, -9], [22, 24, 18], [0, 14]),
            cube([-13, 18, -7], [26, 16, 14], [0, 16]),
            cube([-6, 20, -10.5], [12, 12, 3], [28, 0]),  # glowing gravity gyro core
            cube([-6, 20, 7.5], [12, 12, 3], [28, 0]),
        ]},
        {"name": "head_visor", "parent": "core_block", "pivot": [0, 39, 0], "cubes": [
            cube([-6, 38, -6], [12, 8, 12], [0, 0]),
            cube([-5, 41, -7], [10, 3, 2], [28, 0]),
        ]},
        {"name": "drum_l", "parent": "core_block", "pivot": [15, 34, 0], "cubes": [
            cube([12, 28, -6], [7, 12, 12], [0, 36]),
            cube([13, 30, -7], [5, 8, 14], [28, 0]),
        ]},
        {"name": "drum_r", "parent": "core_block", "pivot": [-15, 34, 0], "cubes": [
            cube([-19, 28, -6], [7, 12, 12], [0, 36]),
            cube([-18, 30, -7], [5, 8, 14], [28, 0]),
        ]},
        {"name": "right_arm", "parent": "core_block", "pivot": [-14, 28, 0], "cubes": [
            cube([-21, 14, -4], [7, 16, 8], [0, 36])
        ]},
        {"name": "right_forearm", "parent": "right_arm", "pivot": [-17.5, 14, 0], "cubes": [
            cube([-22, 2, -5.5], [9, 13, 11], [28, 36]),
            cube([-21, 0, -4.5], [7, 3, 9], [28, 0]),  # slam hammer face
        ]},
        {"name": "left_arm", "parent": "core_block", "pivot": [14, 28, 0], "cubes": [
            cube([14, 14, -4], [7, 16, 8], [0, 36], mirror=True)
        ]},
        {"name": "left_forearm", "parent": "left_arm", "pivot": [17.5, 14, 0], "cubes": [
            cube([13, 2, -5.5], [9, 13, 11], [28, 36], mirror=True),
            cube([14, 0, -4.5], [7, 3, 9], [28, 0]),
        ]},
        {"name": "halo", "parent": "core_block", "pivot": [0, 48, 0], "cubes": ring_cubes(0, 48, 0, 12, 2.0, 2.0)},
    ]


# ==============================================================================
# 6 BESPOKE LIVING ECOSYSTEM FAUNA 3D SKELETONS
# ==============================================================================
def fauna_models():
    return {
        "maintenance_drone": make_geo("maintenance_drone", 64, 64, 1.5, 1.5, [
            {"name": "root", "pivot": [0, 8, 0]},
            {"name": "chassis", "parent": "root", "pivot": [0, 10, 0], "cubes": [
                cube([-5, 6, -5], [10, 8, 10], [0, 0]),
                cube([-6, 8, -3], [12, 4, 6], [0, 18]),
            ]},
            {"name": "eye_lens", "parent": "chassis", "pivot": [0, 10, -5], "cubes": [
                cube([-2.5, 8, -6.5], [5, 4, 2], [28, 0]),
            ]},
            {"name": "rotor_ring", "parent": "chassis", "pivot": [0, 15, 0], "cubes": [
                cube([-7, 14.5, -1], [14, 1.2, 2], [28, 0]),
                cube([-1, 14.5, -7], [2, 1.2, 14], [28, 0]),
            ]},
            {"name": "arm_l", "parent": "chassis", "pivot": [5, 7, -1], "cubes": [cube([4.5, 2, -4], [2, 5, 4], [0, 36])]},
            {"name": "arm_r", "parent": "chassis", "pivot": [-5, 7, -1], "cubes": [cube([-6.5, 2, -4], [2, 5, 4], [0, 36])]},
        ]),
        "biolum_ray": make_geo("biolum_ray", 64, 64, 2.2, 1.2, [
            {"name": "root", "pivot": [0, 6, 0]},
            {"name": "body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-4.5, 4.5, -8], [9, 3.2, 15], [0, 0]),
                cube([-3, 6.8, -7], [6, 1.5, 10], [28, 0]),
            ]},
            {"name": "wing_l", "parent": "body", "pivot": [4.5, 6, -1], "cubes": [
                cube([4.5, 5.2, -6], [8, 1.6, 11], [0, 18]),
                cube([5, 5.6, -4], [7, 1.0, 3], [28, 0]),
            ]},
            {"name": "wing_l_tip", "parent": "wing_l", "pivot": [12.5, 6, -1], "cubes": [
                cube([12.5, 5.4, -4], [6, 1.2, 7], [28, 0]),
            ]},
            {"name": "wing_r", "parent": "body", "pivot": [-4.5, 6, -1], "cubes": [
                cube([-12.5, 5.2, -6], [8, 1.6, 11], [0, 18], mirror=True),
                cube([-12, 5.6, -4], [7, 1.0, 3], [28, 0]),
            ]},
            {"name": "wing_r_tip", "parent": "wing_r", "pivot": [-12.5, 6, -1], "cubes": [
                cube([-18.5, 5.4, -4], [6, 1.2, 7], [28, 0]),
            ]},
            {"name": "tail_1", "parent": "body", "pivot": [0, 6, 7], "cubes": [cube([-1.2, 5.3, 7], [2.4, 1.4, 9], [0, 36])]},
            {"name": "tail_2", "parent": "tail_1", "pivot": [0, 6, 16], "cubes": [cube([-0.7, 5.5, 16], [1.4, 1.0, 8], [28, 0])]},
        ]),
        "silicon_beetle": make_geo("silicon_beetle", 64, 64, 1.6, 1.2, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "carapace", "parent": "root", "pivot": [0, 5, 0], "cubes": [
                cube([-5.5, 3.5, -6], [11, 5.5, 13], [0, 0]),
                cube([-4, 8.5, -4], [8, 2.0, 10], [28, 0]),  # glowing dorsal ridge
            ]},
            {"name": "head", "parent": "carapace", "pivot": [0, 5, -6], "cubes": [
                cube([-3.5, 3.5, -10], [7, 4.0, 4.5], [0, 18]),
            ]},
            {"name": "mandible_l", "parent": "head", "pivot": [2.2, 4.5, -10], "cubes": [cube([1.6, 3.8, -14], [1.6, 1.6, 4.5], [28, 0])]},
            {"name": "mandible_r", "parent": "head", "pivot": [-2.2, 4.5, -10], "cubes": [cube([-3.2, 3.8, -14], [1.6, 1.6, 4.5], [28, 0])]},
            {"name": "leg_l1", "parent": "carapace", "pivot": [5.5, 4.5, -3.5], "cubes": [cube([5.5, 0, -4.5], [3.5, 4.5, 2], [0, 36])]},
            {"name": "leg_l2", "parent": "carapace", "pivot": [5.5, 4.5, 0.5], "cubes": [cube([5.5, 0, -0.5], [3.5, 4.5, 2], [0, 36])]},
            {"name": "leg_l3", "parent": "carapace", "pivot": [5.5, 4.5, 4.5], "cubes": [cube([5.5, 0, 3.5], [3.5, 4.5, 2], [0, 36])]},
            {"name": "leg_r1", "parent": "carapace", "pivot": [-5.5, 4.5, -3.5], "cubes": [cube([-9, 0, -4.5], [3.5, 4.5, 2], [0, 36])]},
            {"name": "leg_r2", "parent": "carapace", "pivot": [-5.5, 4.5, 0.5], "cubes": [cube([-9, 0, -0.5], [3.5, 4.5, 2], [0, 36])]},
            {"name": "leg_r3", "parent": "carapace", "pivot": [-5.5, 4.5, 4.5], "cubes": [cube([-9, 0, 3.5], [3.5, 4.5, 2], [0, 36])]},
        ]),
        "quantum_moth": make_geo("quantum_moth", 64, 64, 1.5, 1.2, [
            {"name": "root", "pivot": [0, 8, 0]},
            {"name": "body", "parent": "root", "pivot": [0, 8, 0], "cubes": [
                cube([-2, 6.5, -5], [4, 3.2, 10], [0, 0]),
                cube([-1.5, 7, -7], [3, 2.5, 2.5], [28, 0]),
            ]},
            {"name": "wing_l_top", "parent": "body", "pivot": [2, 8.5, -1], "cubes": [
                cube([2, 8.2, -5.5], [10, 0.8, 7], [28, 0]),
            ]},
            {"name": "wing_l_bot", "parent": "body", "pivot": [2, 8.2, 2.5], "cubes": [
                cube([2, 7.9, 1], [7, 0.7, 5.5], [0, 18]),
            ]},
            {"name": "wing_r_top", "parent": "body", "pivot": [-2, 8.5, -1], "cubes": [
                cube([-12, 8.2, -5.5], [10, 0.8, 7], [28, 0], mirror=True),
            ]},
            {"name": "wing_r_bot", "parent": "body", "pivot": [-2, 8.2, 2.5], "cubes": [
                cube([-9, 7.9, 1], [7, 0.7, 5.5], [0, 18], mirror=True),
            ]},
        ]),
        "worker_automaton": make_geo("worker_automaton", 64, 64, 1.6, 2.2, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "pelvis", "parent": "root", "pivot": [0, 8, 0], "cubes": [cube([-4, 8, -3], [8, 3, 6], [0, 26])]},
            {"name": "torso", "parent": "pelvis", "pivot": [0, 11, 0], "cubes": [
                cube([-5, 11, -4], [10, 9, 8], [0, 14]),
                cube([-3.5, 13, 4], [7, 6, 3], [28, 0]),  # brass gear pack
            ]},
            {"name": "head", "parent": "torso", "pivot": [0, 20, 0], "cubes": [
                cube([-3.5, 20, -3.5], [7, 6, 7], [0, 0]),
                cube([-2.5, 22, -4.1], [5, 2, 1], [28, 0]),  # warm amber lens
                cube([-1, 26, -1], [2, 3, 2], [28, 0]),
            ]},
            {"name": "right_arm", "parent": "torso", "pivot": [-5.8, 18, 0], "cubes": [cube([-8, 10, -1.8], [3, 9, 3.6], [0, 36])]},
            {"name": "left_arm", "parent": "torso", "pivot": [5.8, 18, 0], "cubes": [cube([5, 10, -1.8], [3, 9, 3.6], [0, 36], mirror=True)]},
            {"name": "right_leg", "parent": "pelvis", "pivot": [-2.5, 8, 0], "cubes": [cube([-4.2, 0, -2], [3.2, 8, 4], [28, 36])]},
            {"name": "left_leg", "parent": "pelvis", "pivot": [2.5, 8, 0], "cubes": [cube([1.0, 0, -2], [3.2, 8, 4], [28, 36], mirror=True)]},
        ]),
        "cable_eel": make_geo("cable_eel", 64, 64, 2.0, 1.2, [
            {"name": "root", "pivot": [0, 8, 0]},
            {"name": "head", "parent": "root", "pivot": [0, 8, -9], "cubes": [
                cube([-3, 6, -15], [6, 4.5, 7], [0, 0]),
                cube([-2.5, 7.2, -16], [5, 2, 2], [28, 0]),
            ]},
            {"name": "seg1", "parent": "head", "pivot": [0, 8, -8], "cubes": [
                cube([-2.6, 6.2, -8], [5.2, 4, 8], [0, 16]),
                cube([-0.8, 10.2, -7], [1.6, 2, 6], [28, 0]),
            ]},
            {"name": "seg2", "parent": "seg1", "pivot": [0, 8, 0], "cubes": [
                cube([-2.2, 6.5, 0], [4.4, 3.4, 8], [0, 16]),
                cube([-0.7, 9.9, 1], [1.4, 1.8, 6], [28, 0]),
            ]},
            {"name": "seg3", "parent": "seg2", "pivot": [0, 8, 8], "cubes": [
                cube([-1.7, 6.8, 8], [3.4, 2.8, 8], [0, 36]),
            ]},
            {"name": "tail_fin", "parent": "seg3", "pivot": [0, 8, 16], "cubes": [
                cube([-0.8, 5.5, 16], [1.6, 5.2, 9], [28, 0]),
            ]},
        ]),
    }


# ==============================================================================
# ALL 11 3D WEAPON & TRAVERSAL TOOL MODELS (.geo.json)
# ==============================================================================
def weapon_models():
    return {
        # 1. Classic GBE (keeps exact bones: root, gbe_body, barrel_slide, emitter_core)
        "gbe": make_geo("gbe", 64, 64, 2.0, 2.0, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "gbe_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-2.0, 0, 2.2], [4.0, 6.5, 3.6], [0, 22]),           # sculpted grip
                cube([-2.2, 5.5, -7.2], [4.4, 4.4, 14.4], [0, 0]),        # brutalist frame
                cube([-2.6, 6.8, -5.0], [5.2, 2.0, 10.0], [0, 36]),       # side stabilizer ribs
            ]},
            {"name": "barrel_slide", "parent": "gbe_body", "pivot": [0, 8.2, -5.0], "cubes": [
                cube([-1.7, 8.8, -11.5], [3.4, 2.2, 13.5], [22, 18]),
                cube([-1.5, 5.0, -11.0], [3.0, 1.6, 9.5], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "gbe_body", "pivot": [0, 7.6, -9.2], "cubes": [
                cube([-1.1, 6.4, -12.6], [2.2, 2.4, 10.6], [42, 0]),      # glowing emissive core
            ]},
        ]),
        # 2. GBE Mk-II (Heavy Twin-Core Cannon)
        "gbe_mk2": make_geo("gbe_mk2", 64, 64, 2.4, 2.0, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-2.2, 0, 2.5], [4.4, 6.5, 4.0], [0, 22]),
                cube([-3.2, 5.2, -8.5], [6.4, 5.8, 17.5], [0, 0]),
                cube([-3.8, 6.5, -4.0], [7.6, 3.2, 10.5], [0, 36]),
            ]},
            {"name": "barrel_top", "parent": "weapon_body", "pivot": [0, 9.5, -7.0], "cubes": [
                cube([-2.6, 9.2, -16.0], [5.2, 2.2, 15.0], [22, 18]),
            ]},
            {"name": "barrel_bot", "parent": "weapon_body", "pivot": [0, 5.2, -7.0], "cubes": [
                cube([-2.4, 4.4, -15.5], [4.8, 2.0, 14.0], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -11.0], "cubes": [
                cube([-1.6, 6.5, -16.8], [3.2, 2.6, 13.5], [42, 0]),
            ]},
        ]),
        # 3. Electro-Fisher Rail Rifle (twin long electromagnetic rails + capacitor drum)
        "electro_rifle": make_geo("electro_rifle", 64, 64, 2.6, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-1.8, 0, 3.0], [3.6, 6.0, 3.2], [0, 22]),
                cube([-2.2, 5.5, -4.0], [4.4, 4.2, 14.0], [0, 0]),
                cube([-2.8, 4.0, -2.5], [5.6, 3.4, 4.5], [0, 36]),  # capacitor cell
            ]},
            {"name": "rail_left", "parent": "weapon_body", "pivot": [-2.2, 7.5, -10.0], "cubes": [
                cube([-3.0, 6.4, -20.0], [1.4, 2.4, 17.5], [22, 18]),
            ]},
            {"name": "rail_right", "parent": "weapon_body", "pivot": [2.2, 7.5, -10.0], "cubes": [
                cube([1.6, 6.4, -20.0], [1.4, 2.4, 17.5], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.6, -12.0], "cubes": [
                cube([-0.9, 7.0, -19.5], [1.8, 1.4, 16.5], [42, 0]),
            ]},
        ]),
        # 4. Thermal Plasma Cutter (industrial twin-prong rotary saw / plasma arc head)
        "plasma_cutter": make_geo("plasma_cutter", 64, 64, 2.2, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-2.0, 0, 2.0], [4.0, 6.2, 3.6], [0, 22]),
                cube([-2.8, 5.4, -7.0], [5.6, 5.2, 13.5], [0, 0]),
                cube([-3.4, 6.2, -3.5], [6.8, 3.6, 6.0], [0, 36]),
            ]},
            {"name": "jaw_top", "parent": "weapon_body", "pivot": [0, 10.0, -7.0], "cubes": [
                cube([-1.6, 9.2, -15.5], [3.2, 2.0, 9.5], [22, 18]),
            ]},
            {"name": "jaw_bot", "parent": "weapon_body", "pivot": [0, 5.8, -7.0], "cubes": [
                cube([-1.6, 4.8, -15.5], [3.2, 2.0, 9.5], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.8, -12.0], "cubes": [
                cube([-0.8, 6.8, -16.5], [1.6, 2.2, 10.5], [42, 0]),
            ]},
        ]),
        # 5. Victorian Steam Pilebunker (heavy brass forearm gauntlet + telescoping steel stake)
        "steam_pilebunker": make_geo("steam_pilebunker", 64, 64, 2.4, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-3.2, 3.5, -5.0], [6.4, 6.4, 14.0], [0, 0]),
                cube([-4.0, 8.5, -1.0], [2.4, 4.5, 4.5], [0, 36]),  # steam exhaust pipe L
                cube([1.6, 8.5, -1.0], [2.4, 4.5, 4.5], [0, 36]),   # steam exhaust pipe R
            ]},
            {"name": "piston_spike", "parent": "weapon_body", "pivot": [0, 6.8, -7.0], "cubes": [
                cube([-1.8, 5.0, -17.0], [3.6, 3.6, 13.0], [22, 18]),
                cube([-1.1, 5.7, -21.5], [2.2, 2.2, 5.0], [42, 0]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 6.8, 2.0], "cubes": [
                cube([-2.2, 5.0, -3.0], [4.4, 3.6, 8.0], [42, 0]),
            ]},
        ]),
        # 6. Acoustic Resonance Cannon (flared tuning-fork sonic projector + vibrating rings)
        "resonance_cannon": make_geo("resonance_cannon", 64, 64, 2.4, 2.0, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-2.0, 0, 2.5], [4.0, 6.0, 3.6], [0, 22]),
                cube([-3.0, 5.2, -6.5], [6.0, 5.5, 13.5], [0, 0]),
            ]},
            {"name": "ring_front", "parent": "weapon_body", "pivot": [0, 7.8, -13.0], "cubes": [
                cube([-4.5, 10.8, -14.2], [9.0, 1.5, 2.4], [42, 0]),
                cube([-4.5, 3.6, -14.2], [9.0, 1.5, 2.4], [42, 0]),
                cube([-4.5, 3.6, -14.2], [1.5, 8.7, 2.4], [42, 0]),
                cube([3.0, 3.6, -14.2], [1.5, 8.7, 2.4], [42, 0]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.8, -9.0], "cubes": [
                cube([-2.0, 5.8, -12.0], [4.0, 4.0, 6.5], [42, 0]),
            ]},
        ]),
        # 7. Quantum Phase Blade (monomolecular segmented katana/blade with floating energy edge)
        "phase_blade": make_geo("phase_blade", 64, 64, 1.6, 3.0, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 4, 0], "cubes": [
                cube([-1.3, -4.0, -1.3], [2.6, 9.0, 2.6], [0, 22]),   # hilt
                cube([-3.5, 4.5, -2.0], [7.0, 2.0, 4.0], [0, 0]),     # brutalist crossguard
            ]},
            {"name": "blade_core", "parent": "weapon_body", "pivot": [0, 6.5, 0], "cubes": [
                cube([-1.2, 6.5, -0.7], [2.4, 20.0, 1.4], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "blade_core", "pivot": [0, 16.5, 0], "cubes": [
                cube([-0.6, 6.8, -1.4], [1.2, 22.0, 2.8], [42, 0]),   # glowing quantum edge
            ]},
        ]),
        # 8. Aqueduct Hydraulic Harpoon (long pressurized bronze lance + barbed head)
        "aqueduct_harpoon": make_geo("aqueduct_harpoon", 64, 64, 2.6, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-1.8, 0, 3.0], [3.6, 5.8, 3.2], [0, 22]),
                cube([-2.4, 5.4, -7.0], [4.8, 4.2, 15.5], [0, 0]),
                cube([-3.2, 6.4, -2.0], [6.4, 2.4, 6.0], [0, 36]),    # pressurized tank
            ]},
            {"name": "harpoon_spear", "parent": "weapon_body", "pivot": [0, 7.5, -10.0], "cubes": [
                cube([-0.9, 6.8, -22.0], [1.8, 1.6, 16.0], [22, 18]),
                cube([-3.2, 7.0, -21.0], [6.4, 1.2, 4.0], [42, 0]),   # glowing trident barbs
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.5, -7.0], "cubes": [
                cube([-1.4, 6.2, -10.0], [2.8, 2.6, 6.0], [42, 0]),
            ]},
        ]),
        # 9. Kinetic Phase Shield (hexagonal brutalist buckler + expanding golden holographic barrier!)
        "kinetic_phase_shield": make_geo("kinetic_phase_shield", 64, 64, 2.2, 2.4, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 8, 0], "cubes": [
                cube([-4.5, 2.0, -1.5], [9.0, 12.0, 3.0], [0, 0]),
                cube([-1.5, 5.5, 1.5], [3.0, 5.0, 2.5], [0, 22]),     # rear forearm brace
            ]},
            {"name": "wing_left", "parent": "weapon_body", "pivot": [-4.5, 8.0, 0], "cubes": [
                cube([-9.5, 3.0, -1.2], [5.0, 10.0, 2.2], [22, 18]),
            ]},
            {"name": "wing_right", "parent": "weapon_body", "pivot": [4.5, 8.0, 0], "cubes": [
                cube([4.5, 3.0, -1.2], [5.0, 10.0, 2.2], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 8.0, -1.8], "cubes": [
                cube([-7.5, 1.0, -2.6], [15.0, 14.0, 1.2], [42, 0]),  # glowing golden kinetic barrier plate!
            ]},
        ]),
        # 10. Gravitational Grappling Hook (compact winch pistol + 3-claw anchor head)
        "grappling_hook": make_geo("grappling_hook", 64, 64, 2.0, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-1.8, 0, 1.5], [3.6, 5.8, 3.2], [0, 22]),
                cube([-2.4, 5.2, -6.5], [4.8, 4.4, 11.5], [0, 0]),
                cube([-3.0, 6.2, -1.5], [6.0, 3.0, 3.0], [0, 36]),    # winch spool drum
            ]},
            {"name": "hook_head", "parent": "weapon_body", "pivot": [0, 7.4, -7.5], "cubes": [
                cube([-1.2, 6.2, -13.5], [2.4, 2.4, 6.5], [22, 18]),
                cube([-4.2, 7.0, -12.5], [8.4, 1.2, 2.4], [42, 0]),   # anchor prongs
                cube([-0.6, 3.2, -12.5], [1.2, 8.4, 2.4], [42, 0]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.4, -4.5], "cubes": [
                cube([-1.2, 6.4, -7.5], [2.4, 2.0, 5.0], [42, 0]),
            ]},
        ]),
        # 11. Silicon Shard Rifle (biomechanical crimson ribbed carbine with split crystal muzzle)
        "silicon_shard_rifle": make_geo("silicon_shard_rifle", 64, 64, 2.5, 1.8, [
            {"name": "root", "pivot": [0, 0, 0]},
            {"name": "weapon_body", "parent": "root", "pivot": [0, 6, 0], "cubes": [
                cube([-1.8, 0, 2.8], [3.6, 6.0, 3.2], [0, 22]),
                cube([-2.6, 5.2, -8.5], [5.2, 4.6, 17.0], [0, 0]),
                cube([-3.2, 6.2, -5.0], [6.4, 2.6, 8.5], [0, 36]),    # biomechanical carapace ribs
            ]},
            {"name": "shard_crown", "parent": "weapon_body", "pivot": [0, 7.5, -10.0], "cubes": [
                cube([-3.2, 8.6, -16.0], [1.6, 1.8, 8.0], [22, 18]),
                cube([1.6, 8.6, -16.0], [1.6, 1.8, 8.0], [22, 18]),
                cube([-0.8, 4.4, -16.5], [1.6, 1.8, 8.5], [22, 18]),
            ]},
            {"name": "emitter_core", "parent": "weapon_body", "pivot": [0, 7.5, -11.5], "cubes": [
                cube([-1.2, 6.2, -17.5], [2.4, 2.6, 11.5], [42, 0]),  # glowing crimson silicon crystal core
            ]},
        ]),
    }


def main():
    GEO_DIR.mkdir(parents=True, exist_ok=True)
    geos = {}

    # ------------------------------------------------------------------
    # 7 REGULAR SECTOR DEFENSES & BUILDERS
    # ------------------------------------------------------------------
    geos["safeguard_exterminator"] = make_geo("safeguard_exterminator", 64, 64, 1.8, 2.8, articulated_biped(
        h_thigh=8, h_shin=8, h_pelvis=3, h_torso=6, h_chest=6, w_torso=6.5, w_arm=2.8, h_upper_arm=7, h_forearm=7, head_size=6,
        extra_chest=[cube([-2, 26, 3], [4, 7, 2.5], [28, 0])],
        extra_head=[cube([-1, 39, -2], [2, 3, 6], [28, 0])],
        extra_r_fore=[cube([-6.8, 12, -8], [1.8, 2.4, 11], [28, 0])],  # integrated safeguard razor blade
        extra_l_fore=[cube([5.0, 12, -8], [1.8, 2.4, 11], [28, 0])],
    ))
    geos["stone_sentinel"] = make_geo("stone_sentinel", 64, 64, 2.2, 3.2, articulated_biped(
        h_thigh=8, h_shin=8, h_pelvis=4, h_torso=7, h_chest=7, w_torso=11, w_arm=4.4, h_upper_arm=7, h_forearm=7, head_size=7.5,
        extra_head=[cube([-1.2, 42, -5], [2.4, 5, 10], [28, 0])],  # Roman centurion crest
        extra_l_fore=[cube([7.5, 12, -6], [2.4, 16, 11], [0, 14])],  # towering marble scutum shield
        extra_r_fore=[cube([-9.5, 6, -4], [2.2, 32, 2.2], [28, 0]), cube([-10.5, 34, -8], [3.5, 7, 7], [28, 0])],  # halberd
    ))
    geos["steam_automaton"] = make_geo("steam_automaton", 64, 64, 2.4, 3.0, articulated_biped(
        h_thigh=7, h_shin=7, h_pelvis=4, h_torso=7, h_chest=8, w_torso=12, w_arm=4.6, h_upper_arm=7, h_forearm=7, head_size=7,
        extra_chest=[
            cube([-5.5, 29, 3.2], [4, 11, 4], [0, 36]),  # dual Victorian brass boilers
            cube([1.5, 29, 3.2], [4, 11, 4], [0, 36]),
            cube([-4.5, 24, -4.2], [9, 6, 2], [28, 0]),  # glowing coal furnace grate
        ],
        extra_r_fore=[cube([-10.5, 13, -7], [5, 5, 11], [28, 0])],  # pneumatic steam pilebunker fist
    ))
    geos["energy_wraith"] = make_geo("energy_wraith", 64, 64, 2.0, 2.8, articulated_biped(
        h_thigh=7, h_shin=7, h_pelvis=3, h_torso=7, h_chest=6, w_torso=7, w_arm=2.8, h_upper_arm=7, h_forearm=7, head_size=6.5,
        halo_cubes=ring_cubes(0, 39, 2, 7.5, 1.5, 1.5),
    ))
    geos["aqueduct_stalker"] = make_geo("aqueduct_stalker", 64, 64, 2.0, 2.5, articulated_biped(
        h_thigh=6, h_shin=7, h_pelvis=3, h_torso=6, h_chest=6, w_torso=8, w_arm=3.2, h_upper_arm=7, h_forearm=8, head_size=6.5,
        extra_chest=[cube([-1.2, 23, 3.2], [2.4, 9, 4.5], [28, 0])],  # bioluminescent dorsal fin
        extra_r_fore=[cube([-6.8, 8, -7], [2.0, 2.4, 9.5], [28, 0])],
        extra_l_fore=[cube([4.8, 8, -7], [2.0, 2.4, 9.5], [28, 0])],
    ))
    geos["silicon_life"] = make_geo("silicon_life", 64, 64, 2.2, 3.4, articulated_biped(
        h_thigh=9, h_shin=9, h_pelvis=3, h_torso=7, h_chest=7, w_torso=7.5, w_arm=3.0, h_upper_arm=8, h_forearm=9, head_size=6.5,
        extra_head=[
            cube([-5, 42, -2], [2.2, 9, 2.2], [28, 0]),
            cube([2.8, 42, -2], [2.2, 9, 2.2], [28, 0]),
        ],
        extra_r_fore=[cube([-6.8, 12, -10], [2.2, 3.0, 14], [28, 0])],  # crimson biomechanical arm cannon
    ))
    geos["builder"] = make_geo("builder", 128, 128, 4.5, 5.2, colossal_mech_bones(is_mother=False))

    # ------------------------------------------------------------------
    # 6 LIVING ECOSYSTEM FAUNA
    # ------------------------------------------------------------------
    geos.update(fauna_models())

    # ------------------------------------------------------------------
    # 4 LORE ANOMALY NPCs (integrated_anomaly reuses the_architect)
    # ------------------------------------------------------------------
    geos["the_architect"] = make_geo("the_architect", 64, 64, 1.6, 2.4, articulated_biped(
        h_thigh=6, h_shin=6, h_pelvis=3, h_torso=6, h_chest=6, w_torso=8, w_arm=3.2, h_upper_arm=6, h_forearm=6, head_size=7,
        extra_chest=[cube([-4.5, 22, 2.8], [9, 7, 3.5], [0, 36])],  # explorer survey pack
        extra_r_fore=[cube([-6.5, 11, -5], [3.5, 4.5, 1.2], [28, 0])],  # glowing holo-slate tablet
    ))
    geos["the_monk"] = make_geo("the_monk", 64, 64, 1.6, 2.4, articulated_biped(
        h_thigh=6, h_shin=6, h_pelvis=3, h_torso=6, h_chest=6, w_torso=8.5, w_arm=3.5, h_upper_arm=6, h_forearm=6, head_size=7.5,
        extra_head=[cube([-4.3, 28, -4.3], [8.6, 8.2, 8.6], [0, 14])],  # monastic hood
        extra_pelvis=[cube([-4.6, 4, -3.2], [9.2, 10, 6.4], [0, 16])],  # robe skirt
    ))
    geos["the_child"] = make_geo("the_child", 64, 64, 1.4, 2.0, articulated_biped(
        h_thigh=5, h_shin=5, h_pelvis=2.5, h_torso=5, h_chest=5, w_torso=7, w_arm=2.8, h_upper_arm=5, h_forearm=5, head_size=7,
        halo_cubes=ring_cubes(0, 31, 1.5, 5.5, 1.2, 1.2),
    ))
    geos["the_engineer"] = make_geo("the_engineer", 64, 64, 1.6, 2.4, articulated_biped(
        h_thigh=6, h_shin=6, h_pelvis=3, h_torso=6, h_chest=6, w_torso=8, w_arm=3.2, h_upper_arm=6, h_forearm=6, head_size=7,
        extra_chest=[cube([-3.5, 22, -3.6], [7, 5, 1.5], [28, 0])],  # Project 2089 chest console
        halo_cubes=ring_cubes(0, 35, 2, 6.5, 1.2, 1.2),
    ))

    # ------------------------------------------------------------------
    # 11 SUB-BOSSES & MONUMENTAL SECTOR BOSSES (INCLUDING 3 BRAND-NEW!)
    # ------------------------------------------------------------------
    geos["the_lictor"] = make_geo("the_lictor", 64, 64, 2.8, 4.4, articulated_biped(
        h_thigh=9, h_shin=9, h_pelvis=4, h_torso=8, h_chest=8, w_torso=12, w_arm=4.5, h_upper_arm=8, h_forearm=8, head_size=8,
        extra_head=[cube([-1.6, 47, -6], [3.2, 7, 12], [28, 0])],
        extra_r_fore=[cube([-10, 6, -4], [2.8, 38, 2.8], [28, 0]), cube([-12, 36, -9], [5, 10, 10], [28, 0])],  # colossal fasces axe
        halo_cubes=ring_cubes(0, 48, 2, 10, 1.8, 1.8),
    ))
    geos["mnemosyne"] = make_geo("mnemosyne", 64, 64, 3.6, 4.8, articulated_biped(
        h_thigh=8, h_shin=8, h_pelvis=4, h_torso=8, h_chest=9, w_torso=11, w_arm=4.0, h_upper_arm=8, h_forearm=8, head_size=8,
        extra_pelvis=[cube([-6, 3, -4], [12, 14, 8], [0, 16])],  # imperial flowing marble gown
        halo_cubes=ring_cubes(0, 46, 3, 12, 2.0, 2.0),
        halo_outer_cubes=ring_cubes(0, 46, 3, 17, 1.6, 1.6),
        wing_l_cubes=[cube([6, 22, 3], [14, 20, 2], [28, 0]), cube([10, 16, 4], [10, 12, 1.8], [0, 16])],
        wing_r_cubes=[cube([-20, 22, 3], [14, 20, 2], [28, 0]), cube([-20, 16, 4], [10, 12, 1.8], [0, 16])],
    ))
    geos["the_inspector"] = make_geo("the_inspector", 64, 64, 2.2, 3.2, articulated_biped(
        h_thigh=8, h_shin=8, h_pelvis=3, h_torso=7, h_chest=7, w_torso=9, w_arm=3.6, h_upper_arm=7, h_forearm=8, head_size=7.5,
        extra_head=[cube([-4.5, 41, -4.5], [9, 6, 9], [0, 14]), cube([-6, 40.5, -6], [12, 1.4, 12], [0, 14])],  # Victorian top hat
        extra_l_fore=[cube([6.5, 13, -7], [4.5, 6.5, 4.5], [28, 0])],  # glowing fog-disruptor lantern
        extra_r_fore=[cube([-8, 12, -10], [2.0, 2.5, 13], [28, 0])],   # cane blade
    ))
    geos["mother_machine"] = make_geo("mother_machine", 128, 128, 5.2, 5.8, colossal_mech_bones(is_mother=True))
    geos["the_diver"] = make_geo("the_diver", 64, 64, 2.4, 3.2, articulated_biped(
        h_thigh=7, h_shin=7, h_pelvis=4, h_torso=7, h_chest=8, w_torso=11.5, w_arm=4.4, h_upper_arm=7, h_forearm=7, head_size=8.5,
        extra_head=[cube([-4.6, 34, -4.6], [9.2, 9.2, 9.2], [0, 14]), cube([-3, 37, -5.4], [6, 4.5, 2], [28, 0])],  # brass diving bell helmet
        extra_chest=[cube([-5, 24, 3.5], [4, 10, 4], [0, 36]), cube([1, 24, 3.5], [4, 10, 4], [0, 36])],
        extra_r_fore=[cube([-9.5, 11, -13], [2.4, 2.4, 18], [28, 0])],  # heavy abyssal harpoon
    ))
    geos["duct_leviathan"] = make_geo("duct_leviathan", 64, 64, 5.0, 4.0, leviathan_bones())

    # 3 BRAND-NEW SECTOR BOSSES + BIOMECHANICAL IK SAFEGUARD EXARCH!
    geos["network_archon"] = make_geo("network_archon", 64, 64, 3.4, 4.8, articulated_biped(
        h_thigh=9, h_shin=9, h_pelvis=4, h_torso=8, h_chest=9, w_torso=11, w_arm=4.0, h_upper_arm=8, h_forearm=9, head_size=7.5,
        extra_head=[cube([-5, 45, -2], [2, 7, 3], [28, 0]), cube([3, 45, -2], [2, 7, 3], [28, 0])],  # safeguard antenna horns
        extra_chest=[
            cube([-11, 36, -6], [4, 4, 14], [28, 0]),  # twin shoulder rail-cannons!
            cube([7, 36, -6], [4, 4, 14], [28, 0]),
        ],
        extra_r_fore=[cube([-9.5, 14, -12], [3.2, 3.4, 15], [28, 0])],
        extra_l_fore=[cube([6.3, 14, -12], [3.2, 3.4, 15], [28, 0])],
        halo_cubes=ring_cubes(0, 47, 3, 11, 1.8, 1.8),
        halo_outer_cubes=ring_cubes(0, 47, 3, 16, 1.4, 1.4),
    ))
    geos["safeguard_exarch"] = make_geo("safeguard_exarch", 128, 128, 6.2, 5.2, safeguard_exarch_bones())
    geos["the_counterweight"] = make_geo("the_counterweight", 64, 64, 3.8, 5.0, counterweight_bones())
    geos["impossible_cartographer"] = make_geo("impossible_cartographer", 64, 64, 3.4, 4.6, articulated_biped(
        h_thigh=8, h_shin=8, h_pelvis=4, h_torso=8, h_chest=8, w_torso=9.5, w_arm=3.5, h_upper_arm=8, h_forearm=8, head_size=7.5,
        extra_pelvis=[cube([-5.5, 3, -4], [11, 15, 8], [0, 14])],  # floating Piranesi surveyor cloak
        extra_r_fore=[cube([-8.5, 10, -8], [2.2, 18, 2.2], [28, 0])],  # golden architectural compass staff
        halo_cubes=ring_cubes(0, 45, 2, 10.5, 1.8, 1.8),
        halo_outer_cubes=ring_cubes(0, 45, 2, 16.0, 1.5, 1.5),
        wing_l_cubes=[cube([5.5, 24, 3.2], [11, 16, 2.4], [0, 16]), cube([7, 26, 4], [8, 11, 1.5], [28, 0])],
        wing_r_cubes=[cube([-16.5, 24, 3.2], [11, 16, 2.4], [0, 16]), cube([-15, 26, 4], [8, 11, 1.5], [28, 0])],
    ))

    geos["the_first_error"] = make_geo("the_first_error", 64, 64, 2.4, 3.6, articulated_biped(
        h_thigh=9, h_shin=9, h_pelvis=3, h_torso=8, h_chest=7, w_torso=8, w_arm=3.2, h_upper_arm=8, h_forearm=9, head_size=7,
        halo_cubes=ring_cubes(0, 45, 2, 9, 1.6, 1.6),
    ))
    geos["the_palimpsest"] = make_geo("the_palimpsest", 64, 64, 4.8, 5.8, articulated_biped(
        h_thigh=9, h_shin=9, h_pelvis=4, h_torso=9, h_chest=10, w_torso=14, w_arm=4.8, h_upper_arm=9, h_forearm=9, head_size=9,
        extra_chest=[cube([-4, 29, -4.5], [8, 8, 2.5], [28, 0])],  # glowing heart of 2089
        halo_cubes=ring_cubes(0, 50, 3, 14, 2.2, 2.2),
        halo_outer_cubes=ring_cubes(0, 50, 3, 21, 1.8, 1.8),
        wing_l_cubes=[cube([8, 24, 4], [18, 24, 2.5], [0, 14]), cube([10, 28, 5], [14, 16, 2.0], [28, 0])],
        wing_r_cubes=[cube([-26, 24, 4], [18, 24, 2.5], [0, 14]), cube([-24, 28, 5], [14, 16, 2.0], [28, 0])],
    ))

    # ------------------------------------------------------------------
    # 5 BESPOKE NON-HUMANOID BIOMECHANICAL / ALIEN ENTITIES
    # ------------------------------------------------------------------
    geos.update(non_humanoid_models())

    # ------------------------------------------------------------------
    # ALL 11 3D WEAPONS & TRAVERSAL GEAR
    # ------------------------------------------------------------------
    geos.update(weapon_models())

    for key, data in geos.items():
        save_json(GEO_DIR / f"{key}.geo.json", data)

    print(f"Generated {len(geos)} articulated 3D .geo.json models (34 entity skeletons + 11 3D weapons)!")


def non_humanoid_models():
    """5 Distinct Non-Humanoid Biomechanical / Alien 3D Rigs."""
    # 1. Grav Turret — Floating octahedral gyro-turret with 3 blades & counter-rotating rings
    grav_turret = make_geo("grav_turret", 64, 64, 2.2, 2.4, [
        {"name": "root", "pivot": [0, 12, 0]},
        {"name": "core_octa", "parent": "root", "pivot": [0, 14, 0], "cubes": [
            cube([-5, 9, -5], [10, 10, 10], [0, 0], rotation=[0, 45, 0], pivot=[0, 14, 0]),
            cube([-4, 10, -4], [8, 8, 8], [0, 18], rotation=[45, 0, 45], pivot=[0, 14, 0]),
            cube([-2.5, 5, -2.5], [5, 4, 5], [0, 36]),
            cube([-2.5, 19, -2.5], [5, 4, 5], [0, 36]),
        ]},
        {"name": "eye_lens", "parent": "core_octa", "pivot": [0, 14, -6], "cubes": [
            cube([-2.5, 11.5, -8.5], [5, 5, 3], [28, 0]),
            cube([-1.5, 12.5, -9.8], [3, 3, 2], [28, 0]),
        ]},
        {"name": "ring_outer", "parent": "root", "pivot": [0, 14, 0], "cubes": ring_cubes(0, 14, 0, 11.5, 1.8, 1.8)},
        {"name": "ring_inner", "parent": "root", "pivot": [0, 14, 0], "rotation": [35, 0, 25], "cubes": ring_cubes(0, 14, 0, 8.8, 1.4, 1.4)},
        {"name": "blade_1", "parent": "core_octa", "pivot": [0, 14, 7], "cubes": [
            cube([-1.2, 6, 7], [2.4, 16, 4], [0, 24], rotation=[12, 0, 0], pivot=[0, 14, 7]),
            cube([-0.8, 8, 10.5], [1.6, 12, 1.5], [28, 0], rotation=[12, 0, 0], pivot=[0, 14, 7]),
        ]},
        {"name": "blade_2", "parent": "core_octa", "pivot": [6.5, 14, -3.5], "rotation": [0, 120, 0], "cubes": [
            cube([5.3, 6, -5.5], [2.4, 16, 4], [0, 24]),
            cube([5.7, 8, -2.0], [1.6, 12, 1.5], [28, 0]),
        ]},
        {"name": "blade_3", "parent": "core_octa", "pivot": [-6.5, 14, -3.5], "rotation": [0, -120, 0], "cubes": [
            cube([-7.7, 6, -5.5], [2.4, 16, 4], [0, 24]),
            cube([-7.3, 8, -2.0], [1.6, 12, 1.5], [28, 0]),
        ]},
    ])

    # 2. Silicon Harvester — Tall quadrupedal biomechanical stilt-strider with scythe-proboscis
    silicon_harvester = make_geo("silicon_harvester", 64, 64, 2.8, 3.6, [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "carapace", "parent": "root", "pivot": [0, 28, 0], "cubes": [
            cube([-6, 25, -8], [12, 7, 16], [0, 0]),
            cube([-4, 31, -6], [8, 4, 12], [0, 18]),
            cube([-2, 34, -4], [4, 3, 10], [28, 0]),   # glowing biomechanical spine fin
            cube([-5, 27, 7], [10, 4, 5], [0, 36]),    # rear fuel sac
        ]},
        {"name": "head", "parent": "carapace", "pivot": [0, 28, -8], "cubes": [
            cube([-4, 23, -15], [8, 7, 8], [0, 0]),
            cube([-3.2, 26, -16], [2.2, 1.8, 1.4], [28, 0]),
            cube([1.0, 26, -16], [2.2, 1.8, 1.4], [28, 0]),
            cube([-1.5, 24, -16.2], [3.0, 1.4, 1.4], [28, 0]),
        ]},
        {"name": "scythe", "parent": "head", "pivot": [0, 23, -13], "cubes": [
            cube([-1.2, 14, -15], [2.4, 10, 2.5], [0, 36], rotation=[-18, 0, 0], pivot=[0, 23, -13]),
            cube([-0.8, 8, -19], [1.6, 9, 4.0], [28, 0], rotation=[-36, 0, 0], pivot=[0, 15, -15]),
        ]},
        # 4 Tall Articulated Stilt Legs
        {"name": "leg_fl", "parent": "carapace", "pivot": [6, 27, -5], "cubes": [
            cube([6, 25, -6.5], [9, 3, 3], [0, 18], rotation=[0, 0, -24], pivot=[6, 27, -5]),
            cube([12.5, 0, -6.2], [2.6, 26, 2.6], [0, 36], rotation=[0, 0, 8], pivot=[13.8, 25, -5]),
            cube([12.8, 0, -6.0], [2.0, 5, 2.0], [28, 0]),
        ]},
        {"name": "leg_fr", "parent": "carapace", "pivot": [-6, 27, -5], "cubes": [
            cube([-15, 25, -6.5], [9, 3, 3], [0, 18], mirror=True, rotation=[0, 0, 24], pivot=[-6, 27, -5]),
            cube([-15.1, 0, -6.2], [2.6, 26, 2.6], [0, 36], mirror=True, rotation=[0, 0, -8], pivot=[-13.8, 25, -5]),
            cube([-14.8, 0, -6.0], [2.0, 5, 2.0], [28, 0]),
        ]},
        {"name": "leg_bl", "parent": "carapace", "pivot": [6, 27, 6], "cubes": [
            cube([6, 25, 4.5], [9, 3, 3], [0, 18], rotation=[0, 0, -24], pivot=[6, 27, 6]),
            cube([12.5, 0, 4.8], [2.6, 26, 2.6], [0, 36], rotation=[0, 0, 8], pivot=[13.8, 25, 6]),
            cube([12.8, 0, 5.0], [2.0, 5, 2.0], [28, 0]),
        ]},
        {"name": "leg_br", "parent": "carapace", "pivot": [-6, 27, 6], "cubes": [
            cube([-15, 25, 4.5], [9, 3, 3], [0, 18], mirror=True, rotation=[0, 0, 24], pivot=[-6, 27, 6]),
            cube([-15.1, 0, 4.8], [2.6, 26, 2.6], [0, 36], mirror=True, rotation=[0, 0, -8], pivot=[-13.8, 25, 6]),
            cube([-14.8, 0, 5.0], [2.0, 5, 2.0], [28, 0]),
        ]},
    ])

    # 3. Abyssal Medusa — Hovering bioluminescent bell-dome with 6 trailing articulated tentacles
    medusa_bones = [
        {"name": "root", "pivot": [0, 14, 0]},
        {"name": "bell_dome", "parent": "root", "pivot": [0, 22, 0], "cubes": [
            cube([-8, 19, -8], [16, 5, 16], [0, 0]),
            cube([-6.5, 24, -6.5], [13, 4.5, 13], [0, 18]),
            cube([-4, 28.5, -4], [8, 3, 8], [28, 0]),
            cube([-8.6, 20, -2], [17.2, 2.2, 4], [28, 0]),
            cube([-2, 20, -8.6], [4, 2.2, 17.2], [28, 0]),
        ]},
        {"name": "core_orb", "parent": "bell_dome", "pivot": [0, 18, 0], "cubes": [
            cube([-3, 13, -3], [6, 6, 6], [28, 0]),
        ]},
    ]
    for i in range(6):
        ang = (math.pi * 2.0 * i) / 6.0
        tx = round(math.cos(ang) * 6.0, 2)
        tz = round(math.sin(ang) * 6.0, 2)
        medusa_bones.append({
            "name": f"tentacle_{i + 1}", "parent": "bell_dome", "pivot": [tx, 19, tz],
            "cubes": [
                cube([tx - 1.0, 7, tz - 1.0], [2.0, 12, 2.0], [0, 36]),
                cube([tx - 0.8, 1, tz - 0.8], [1.6, 6.5, 1.6], [28, 0]),
            ]
        })
    abyssal_medusa = make_geo("abyssal_medusa", 64, 64, 2.2, 2.8, medusa_bones)

    # 4. Pipe Crawler — Low-profile 6-segment armored centipede with pincers & crawler legs
    crawler_bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "head", "parent": "root", "pivot": [0, 4, -10], "cubes": [
            cube([-4.5, 1.5, -16], [9, 5, 7], [0, 0]),
            cube([-3.5, 4.0, -16.6], [2.5, 1.6, 1.2], [28, 0]),
            cube([1.0, 4.0, -16.6], [2.5, 1.6, 1.2], [28, 0]),
        ]},
        {"name": "mandible_l", "parent": "head", "pivot": [3.5, 3, -16], "cubes": [
            cube([2.5, 2, -21], [2.0, 2.0, 5.5], [28, 0], rotation=[0, -18, 0], pivot=[3.5, 3, -16]),
        ]},
        {"name": "mandible_r", "parent": "head", "pivot": [-3.5, 3, -16], "cubes": [
            cube([-4.5, 2, -21], [2.0, 2.0, 5.5], [28, 0], rotation=[0, 18, 0], pivot=[-3.5, 3, -16]),
        ]},
    ]
    parent_seg = "head"
    for idx in range(1, 6):
        z0 = -9 + (idx - 1) * 7
        w = 8.4 - idx * 0.5
        hw = w / 2.0
        crawler_bones.append({
            "name": f"seg_{idx}", "parent": parent_seg, "pivot": [0, 4, z0],
            "cubes": [
                cube([-hw, 1.5, z0], [w, 5.0 - idx * 0.3, 6.5], [0, 18]),
                cube([-hw * 0.5, 6.0 - idx * 0.3, z0 + 1], [hw, 1.2, 4.5], [28, 0]),
                # Left & Right armored scuttling legs
                cube([hw, 0, z0 + 2], [4.2, 2.2, 1.8], [0, 36], rotation=[0, 0, 22], pivot=[hw, 2.2, z0 + 3]),
                cube([-hw - 4.2, 0, z0 + 2], [4.2, 2.2, 1.8], [0, 36], mirror=True, rotation=[0, 0, -22], pivot=[-hw, 2.2, z0 + 3]),
            ]
        })
        parent_seg = f"seg_{idx}"
    pipe_crawler = make_geo("pipe_crawler", 64, 64, 2.2, 1.0, crawler_bones)

    # 5. Chorus Obelisk — Floating monolithic pyramid split into 3 counter-rotating tiers + golden crystal
    chorus_obelisk = make_geo("chorus_obelisk", 64, 64, 2.2, 3.8, [
        {"name": "root", "pivot": [0, 14, 0]},
        {"name": "crystal_core", "parent": "root", "pivot": [0, 22, 0], "cubes": [
            cube([-3.0, 11, -3.0], [6.0, 22, 6.0], [28, 0], rotation=[0, 45, 0], pivot=[0, 22, 0]),
        ]},
        {"name": "tier_bottom", "parent": "root", "pivot": [0, 10, 0], "cubes": [
            cube([-7, 5, -7], [14, 8, 14], [0, 0]),
            cube([-7.4, 8, -2.5], [14.8, 2.5, 5], [28, 0]),
            cube([-2.5, 8, -7.4], [5, 2.5, 14.8], [28, 0]),
        ]},
        {"name": "tier_mid", "parent": "root", "pivot": [0, 22, 0], "cubes": [
            cube([-5.5, 17, -5.5], [11, 9, 11], [0, 18]),
            cube([-5.9, 20.5, -2], [11.8, 2.2, 4], [28, 0]),
            cube([-2, 20.5, -5.9], [4, 2.2, 11.8], [28, 0]),
        ]},
        {"name": "tier_top", "parent": "root", "pivot": [0, 34, 0], "cubes": [
            cube([-4, 29, -4], [8, 7, 8], [0, 0]),
            cube([-2.2, 36, -2.2], [4.4, 6, 4.4], [28, 0]),
        ]},
        {"name": "halo", "parent": "root", "pivot": [0, 22, 0], "rotation": [24, 0, -18], "cubes": ring_cubes(0, 22, 0, 10.5, 1.6, 1.6)},
    ])

    # 6. Path Builder — Autonomous BLAME! Spider-Crane Bridge Constructor
    path_builder = make_geo("path_builder", 64, 64, 2.6, 2.8, [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "chassis", "parent": "root", "pivot": [0, 16, 0], "cubes": [
            cube([-7, 13, -7], [14, 8, 14], [0, 0]),
            cube([-5, 21, -4], [10, 4, 10], [0, 18]),
        ]},
        {"name": "sensor_head", "parent": "chassis", "pivot": [0, 19, -7], "cubes": [
            cube([-4, 16, -12], [8, 6, 6], [0, 0]),
            cube([-3, 18, -13], [6, 2.2, 1.5], [28, 0]),
        ]},
        {"name": "hopper_drum", "parent": "chassis", "pivot": [0, 26, 4], "cubes": [
            cube([-5, 23, 0], [10, 7, 9], [0, 36]),
            cube([-3.5, 25, 1.5], [7, 3, 6], [28, 0]),
        ]},
        {"name": "crane_l", "parent": "chassis", "pivot": [7, 19, -3], "cubes": [
            cube([6, 17, -14], [3, 3.5, 13], [0, 18]),
        ]},
        {"name": "welder_l", "parent": "crane_l", "pivot": [7.5, 18, -14], "cubes": [
            cube([6.5, 12, -20], [2.2, 7, 7], [28, 0]),
        ]},
        {"name": "crane_r", "parent": "chassis", "pivot": [-7, 19, -3], "cubes": [
            cube([-9, 17, -14], [3, 3.5, 13], [0, 18], mirror=True),
        ]},
        {"name": "welder_r", "parent": "crane_r", "pivot": [-7.5, 18, -14], "cubes": [
            cube([-8.7, 12, -20], [2.2, 7, 7], [28, 0]),
        ]},
        {"name": "leg_fl", "parent": "chassis", "pivot": [7, 14, -5], "cubes": [
            cube([7, 12, -6.5], [6, 3, 3], [0, 36], rotation=[0, 0, -25], pivot=[7, 14, -5]),
            cube([11, 0, -6.2], [2.8, 14, 2.8], [0, 36]),
        ]},
        {"name": "leg_fr", "parent": "chassis", "pivot": [-7, 14, -5], "cubes": [
            cube([-13, 12, -6.5], [6, 3, 3], [0, 36], mirror=True, rotation=[0, 0, 25], pivot=[-7, 14, -5]),
            cube([-13.8, 0, -6.2], [2.8, 14, 2.8], [0, 36], mirror=True),
        ]},
        {"name": "leg_bl", "parent": "chassis", "pivot": [7, 14, 5], "cubes": [
            cube([7, 12, 3.5], [6, 3, 3], [0, 36], rotation=[0, 0, -25], pivot=[7, 14, 5]),
            cube([11, 0, 3.8], [2.8, 14, 2.8], [0, 36]),
        ]},
        {"name": "leg_br", "parent": "chassis", "pivot": [-7, 14, 5], "cubes": [
            cube([-13, 12, 3.5], [6, 3, 3], [0, 36], mirror=True, rotation=[0, 0, 25], pivot=[-7, 14, 5]),
            cube([-13.8, 0, 3.8], [2.8, 14, 2.8], [0, 36], mirror=True),
        ]},
    ])

    # 7. Elevator Cabin — 3x3 Armored Rideable BLAME! Megastructure Lift
    elevator_cabin = make_geo("elevator_cabin", 64, 64, 3.4, 3.6, [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "deck", "parent": "root", "pivot": [0, 2, 0], "cubes": [
            cube([-22, 0, -22], [44, 4, 44], [0, 0]),      # 3x3 heavy armored deck
            cube([-23, 3, -23], [46, 3, 3], [0, 18]),      # front steel bumper rail
            cube([-23, 3, 20], [46, 3, 3], [0, 18]),       # rear steel bumper rail
            cube([-23, 4, -23], [4, 38, 4], [0, 36]),      # 4 vertical cage frame pillars
            cube([19, 4, -23], [4, 38, 4], [0, 36]),
            cube([-23, 4, 19], [4, 38, 4], [0, 36]),
            cube([19, 4, 19], [4, 38, 4], [0, 36]),
            cube([-22, 40, -22], [44, 3, 4], [28, 0]),     # glowing overhead beacon bars
            cube([-22, 40, 18], [44, 3, 4], [28, 0]),
        ]},
        {"name": "piston_l", "parent": "deck", "pivot": [22, 20, 0], "cubes": [
            cube([21, 10, -4], [4, 20, 8], [28, 0]),
        ]},
        {"name": "piston_r", "parent": "deck", "pivot": [-22, 20, 0], "cubes": [
            cube([-25, 10, -4], [4, 20, 8], [28, 0]),
        ]},
    ])

    return {
        "grav_turret": grav_turret,
        "silicon_harvester": silicon_harvester,
        "abyssal_medusa": abyssal_medusa,
        "pipe_crawler": pipe_crawler,
        "chorus_obelisk": chorus_obelisk,
        "path_builder": path_builder,
        "elevator_cabin": elevator_cabin,
    }


if __name__ == "__main__":
    main()
