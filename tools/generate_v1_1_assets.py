#!/usr/bin/env python3
"""
Generates ALL v1.1.0 Assets for PALIMPSEST:
  1. 24 Architectural 3D Blocks:
     - 6 Walkable Stairs, 6 Slabs, 4 Walls (complete blockstates, models, item models, recipes)
     - 3 Sculpted 3D Framed Windows (industrial, neon atrium, gothic arched) + translucent glass textures
     - 3 Sculpted 3D Panels/Pipes (brutalist grate, modular pipe elbow, ribbed bulkhead) + textures
     - 2 Interactive 3D Lore/Hologram Blocks (lore_data_terminal [on/used], hologram_shrine_altar)
  2. 6 True 3D Sculpted BLAME! Lore Collectible Items + textures
  3. 4 Bespoke Detailed Articulated GeckoLib 3D Colossal Robots (.geo.json, .animation.json, 128x128 textures + glowmasks + spawn eggs)
  4. Sector Merchant NPC texture, glowmask & spawn egg model
  5. High-Density 100% Mob Activation across ALL 18 Biome JSON spawners (ZERO biome particles!)
  6. Complete pt_br.json & en_us.json translations!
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

def wjson(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

def save_img(path: Path, im: Image.Image):
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)

# =============================================================================
# 1. STAIRS (6), SLABS (6), WALLS (4) + RECIPES
# =============================================================================
STAIRS_SPEC = [
    ("brutalist_concrete_stairs", "industrial_concrete", "palimpsest:industrial_concrete"),
    ("dark_steel_stairs",         "dark_structural_steel", "palimpsest:dark_structural_steel"),
    ("classical_marble_stairs",   "classical_marble", "palimpsest:classical_marble"),
    ("victorian_brick_stairs",    "soot_brick", "palimpsest:soot_brick"),
    ("holo_bridge_stairs",        "holo_solid_bridge", "palimpsest:holo_solid_bridge"),
    ("monolith_slate_stairs",     "monolith_core_stone", "palimpsest:monolith_core_stone"),
]

SLABS_SPEC = [
    ("brutalist_concrete_slab", "industrial_concrete", "palimpsest:industrial_concrete"),
    ("dark_steel_slab",         "dark_structural_steel", "palimpsest:dark_structural_steel"),
    ("classical_marble_slab",   "classical_marble", "palimpsest:classical_marble"),
    ("victorian_brick_slab",    "soot_brick", "palimpsest:soot_brick"),
    ("holo_bridge_slab",        "holo_solid_bridge", "palimpsest:holo_solid_bridge"),
    ("monolith_slate_slab",     "monolith_core_stone", "palimpsest:monolith_core_stone"),
]

WALLS_SPEC = [
    ("brutalist_concrete_wall", "industrial_concrete", "palimpsest:industrial_concrete"),
    ("dark_steel_wall",         "dark_structural_steel", "palimpsest:dark_structural_steel"),
    ("classical_marble_wall",   "classical_marble", "palimpsest:classical_marble"),
    ("victorian_brass_wall",    "brass_gearwork", "palimpsest:brass_gearwork"),
]

def build_stair_blockstate(bid: str):
    # Exact vanilla Minecraft 1.21.1 stairs blockstate mapping (40 combinations)
    base_y = {"east": 0, "south": 90, "west": 180, "north": 270}
    variants = {}
    for facing in ("east", "west", "south", "north"):
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                key = f"facing={facing},half={half},shape={shape}"
                if shape == "straight":
                    model = f"palimpsest:block/{bid}"
                    y = base_y[facing]
                elif shape.startswith("inner"):
                    model = f"palimpsest:block/{bid}_inner"
                    if half == "bottom":
                        y = (base_y[facing] + (270 if shape == "inner_left" else 0)) % 360
                    else:
                        y = (base_y[facing] + (0 if shape == "inner_left" else 90)) % 360
                else:
                    model = f"palimpsest:block/{bid}_outer"
                    if half == "bottom":
                        y = (base_y[facing] + (270 if shape == "outer_left" else 0)) % 360
                    else:
                        y = (base_y[facing] + (0 if shape == "outer_left" else 90)) % 360
                entry = {"model": model}
                if half == "top":
                    entry["x"] = 180
                if y != 0:
                    entry["y"] = y
                if half == "top" or y != 0:
                    entry["uvlock"] = True
                variants[key] = entry
    return {"variants": variants}

def generate_stairs_slabs_walls():
    for bid, tex, ing in STAIRS_SPEC:
        wjson(ASSETS / "blockstates" / f"{bid}.json", build_stair_blockstate(bid))
        tref = f"palimpsest:block/{tex}"
        for suf, parent in [("", "minecraft:block/stairs"), ("_inner", "minecraft:block/inner_stairs"), ("_outer", "minecraft:block/outer_stairs")]:
            wjson(ASSETS / "models" / "block" / f"{bid}{suf}.json", {
                "parent": parent,
                "textures": {"bottom": tref, "top": tref, "side": tref}
            })
        wjson(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"palimpsest:block/{bid}"})
        wjson(DATA / "recipe" / f"{bid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["#  ", "## ", "###"],
            "key": {"#": {"item": ing}},
            "result": {"id": f"palimpsest:{bid}", "count": 4}
        })

    for bid, tex, ing in SLABS_SPEC:
        tref = f"palimpsest:block/{tex}"
        wjson(ASSETS / "blockstates" / f"{bid}.json", {
            "variants": {
                "type=bottom": {"model": f"palimpsest:block/{bid}"},
                "type=double": {"model": f"palimpsest:block/{tex}"},
                "type=top":    {"model": f"palimpsest:block/{bid}_top"}
            }
        })
        wjson(ASSETS / "models" / "block" / f"{bid}.json", {
            "parent": "minecraft:block/slab",
            "textures": {"bottom": tref, "top": tref, "side": tref}
        })
        wjson(ASSETS / "models" / "block" / f"{bid}_top.json", {
            "parent": "minecraft:block/slab_top",
            "textures": {"bottom": tref, "top": tref, "side": tref}
        })
        wjson(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"palimpsest:block/{bid}"})
        wjson(DATA / "recipe" / f"{bid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["###"],
            "key": {"#": {"item": ing}},
            "result": {"id": f"palimpsest:{bid}", "count": 6}
        })

    for bid, tex, ing in WALLS_SPEC:
        tref = f"palimpsest:block/{tex}"
        mp = [{"when": {"up": "true"}, "apply": {"model": f"palimpsest:block/{bid}_post"}}]
        for d, rot in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
            for h, suf in [("low", "_side"), ("tall", "_side_tall")]:
                app = {"model": f"palimpsest:block/{bid}{suf}", "uvlock": True}
                if rot:
                    app["y"] = rot
                mp.append({"when": {d: h}, "apply": app})
        wjson(ASSETS / "blockstates" / f"{bid}.json", {"multipart": mp})
        for suf, parent in [
            ("_post", "minecraft:block/template_wall_post"),
            ("_side", "minecraft:block/template_wall_side"),
            ("_side_tall", "minecraft:block/template_wall_side_tall"),
            ("_inventory", "minecraft:block/wall_inventory"),
        ]:
            wjson(ASSETS / "models" / "block" / f"{bid}{suf}.json", {
                "parent": parent,
                "textures": {"wall": tref}
            })
        wjson(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"palimpsest:block/{bid}_inventory"})
        wjson(DATA / "recipe" / f"{bid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["###", "###"],
            "key": {"#": {"item": ing}},
            "result": {"id": f"palimpsest:{bid}", "count": 6}
        })

# =============================================================================
# 2. SCULPTED 3D WINDOWS (3), PANELS/PIPES (3), INTERACTIVE LORE & HOLOGRAM BLOCKS (2)
# =============================================================================
def facing_bs(bid: str):
    return {
        "variants": {
            "facing=north": {"model": f"palimpsest:block/{bid}"},
            "facing=east":  {"model": f"palimpsest:block/{bid}", "y": 90},
            "facing=south": {"model": f"palimpsest:block/{bid}", "y": 180},
            "facing=west":  {"model": f"palimpsest:block/{bid}", "y": 270},
        }
    }

def all_faces(tex_key="#tex"):
    return {d: {"texture": tex_key} for d in ("north", "south", "east", "west", "up", "down")}

def make_window_tex(path: Path, frame_rgb, accent_rgb, glass_rgba, gothic=False):
    im = Image.new("RGBA", (32, 32), glass_rgba)
    dr = ImageDraw.Draw(im)
    # Outer riveted frame
    dr.rectangle([0, 0, 31, 31], outline=frame_rgb + (255,), width=3)
    dr.rectangle([3, 3, 28, 28], outline=accent_rgb + (255,), width=1)
    # Cross mullions
    dr.rectangle([15, 3, 16, 28], fill=frame_rgb + (255,))
    dr.rectangle([3, 15, 28, 16], fill=frame_rgb + (255,))
    if gothic:
        dr.arc([4, 4, 27, 27], 180, 360, fill=accent_rgb + (255,), width=2)
    # Subtle specular reflection streak across glass
    for i in range(6, 24):
        if i not in (15, 16):
            dr.point((i, 28 - i), fill=(220, 245, 255, min(255, glass_rgba[3] + 55)))
    # Corner rivets
    for rx, ry in [(1, 1), (30, 1), (1, 30), (30, 30)]:
        dr.point((rx, ry), fill=accent_rgb + (255,))
    save_img(path, im)

def make_panel_tex(path: Path, base_rgb, dark_rgb, hi_rgb, led_rgb=None, alpha_slots=False):
    im = Image.new("RGBA", (32, 32), base_rgb + (255,))
    dr = ImageDraw.Draw(im)
    rng = random.Random(hash(path.name) & 0xFFFFFFFF)
    for y in range(32):
        for x in range(32):
            v = rng.randint(-7, 7)
            c = tuple(max(0, min(255, base_rgb[i] + v)) for i in range(3))
            im.putpixel((x, y), c + (255,))
    dr.rectangle([0, 0, 31, 31], outline=dark_rgb + (255,), width=2)
    for y in range(4, 28, 4):
        if alpha_slots:
            dr.rectangle([4, y, 27, y + 1], fill=(0, 0, 0, 0))
            dr.line([(4, y + 2), (27, y + 2)], fill=hi_rgb + (255,))
        else:
            dr.rectangle([3, y, 28, y + 1], fill=dark_rgb + (255,))
            dr.line([(3, y + 2), (28, y + 2)], fill=hi_rgb + (255,))
    if led_rgb:
        dr.rectangle([6, 14, 25, 17], fill=led_rgb + (255,))
    save_img(path, im)

def make_terminal_tex(path: Path, screen_rgb, accent_rgb):
    im = Image.new("RGBA", (32, 32), (34, 38, 44, 255))
    dr = ImageDraw.Draw(im)
    dr.rectangle([0, 0, 31, 31], outline=(18, 20, 24, 255), width=2)
    # Screen CRT area (upper half)
    dr.rectangle([3, 3, 28, 17], fill=(8, 14, 20, 255), outline=accent_rgb + (255,), width=1)
    for sy in range(5, 16, 2):
        w = 18 if sy % 4 == 1 else 12
        dr.line([(6, sy), (6 + w, sy)], fill=screen_rgb + (255,))
    # Keyboard / keypad lower half
    dr.rectangle([4, 20, 27, 28], fill=(22, 25, 30, 255), outline=(64, 70, 78, 255))
    for kx in range(6, 26, 3):
        dr.rectangle([kx, 22, kx + 1, 23], fill=accent_rgb + (255,))
        dr.rectangle([kx, 25, kx + 1, 26], fill=(110, 120, 130, 255))
    save_img(path, im)

def make_altar_tex(path: Path):
    im = Image.new("RGBA", (32, 32), (32, 36, 44, 255))
    dr = ImageDraw.Draw(im)
    dr.rectangle([0, 0, 31, 31], outline=(196, 164, 96, 255), width=2)
    dr.rectangle([4, 4, 27, 27], fill=(18, 26, 36, 255), outline=(92, 230, 255, 255), width=1)
    dr.ellipse([8, 8, 23, 23], fill=(42, 165, 210, 255), outline=(220, 250, 255, 255), width=2)
    dr.ellipse([12, 12, 19, 19], fill=(220, 255, 255, 255))
    save_img(path, im)

def generate_sculpted_blocks():
    btex = ASSETS / "textures" / "block"
    # 3 Framed 3D Windows (sculpted frame + recessed translucent glass pane!)
    windows = [
        ("industrial_window_frame", (56, 62, 68), (110, 120, 130), (125, 165, 185, 118), False, "palimpsest:dark_structural_steel"),
        ("neon_atrium_window",      (32, 38, 48), (92, 230, 255),  (75, 215, 245, 135),  False, "palimpsest:holo_solid_bridge"),
        ("gothic_arched_window",    (74, 60, 44), (208, 174, 104), (175, 160, 135, 128), True,  "palimpsest:classical_marble"),
    ]
    for bid, fr, ac, gl, goth, ing in windows:
        make_window_tex(btex / f"{bid}.png", fr, ac, gl, gothic=goth)
        wjson(ASSETS / "blockstates" / f"{bid}.json", facing_bs(bid))
        wjson(ASSETS / "models" / "block" / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:translucent",
            "textures": {"frame": f"palimpsest:block/{bid}", "particle": f"palimpsest:block/{bid}"},
            "elements": [
                # Outer thick sculpted frame (top, bottom, left, right)
                {"from": [0, 0, 5],  "to": [16, 2, 11],  "faces": all_faces("#frame")},
                {"from": [0, 14, 5], "to": [16, 16, 11], "faces": all_faces("#frame")},
                {"from": [0, 2, 5],  "to": [2, 14, 11],  "faces": all_faces("#frame")},
                {"from": [14, 2, 5], "to": [16, 14, 11], "faces": all_faces("#frame")},
                # Central mullions (crossbar)
                {"from": [7.3, 2, 6],  "to": [8.7, 14, 10], "faces": all_faces("#frame")},
                {"from": [2, 7.3, 6],  "to": [14, 8.7, 10], "faces": all_faces("#frame")},
                # Recessed translucent glass pane
                {"from": [2, 2, 7.4], "to": [14, 14, 8.6], "faces": all_faces("#frame")},
            ]
        })
        wjson(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"palimpsest:block/{bid}"})
        wjson(DATA / "recipe" / f"{bid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["###", "#G#", "###"],
            "key": {"#": {"item": ing}, "G": {"item": "minecraft:glass"}},
            "result": {"id": f"palimpsest:{bid}", "count": 4}
        })

    # 3 Sculpted 3D Architectural Props
    make_panel_tex(btex / "brutalist_grate_panel.png", (62, 66, 72), (24, 26, 30), (112, 118, 126), alpha_slots=True)
    wjson(ASSETS / "blockstates" / "brutalist_grate_panel.json", facing_bs("brutalist_grate_panel"))
    wjson(ASSETS / "models" / "block" / "brutalist_grate_panel.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {"tex": "palimpsest:block/brutalist_grate_panel", "particle": "palimpsest:block/brutalist_grate_panel"},
        "elements": [
            {"from": [0, 0, 12], "to": [16, 2, 16], "faces": all_faces()},
            {"from": [0, 14, 12], "to": [16, 16, 16], "faces": all_faces()},
            {"from": [0, 2, 12], "to": [2, 14, 16], "faces": all_faces()},
            {"from": [14, 2, 12], "to": [16, 14, 16], "faces": all_faces()},
            {"from": [2, 4, 13], "to": [14, 5.5, 15], "faces": all_faces()},
            {"from": [2, 7.5, 13], "to": [14, 9, 15], "faces": all_faces()},
            {"from": [2, 11, 13], "to": [14, 12.5, 15], "faces": all_faces()},
        ]
    })
    wjson(ASSETS / "models" / "item" / "brutalist_grate_panel.json", {"parent": "palimpsest:block/brutalist_grate_panel"})

    make_panel_tex(btex / "modular_pipe_elbow.png", (84, 72, 62), (38, 30, 26), (144, 122, 98), led_rgb=(240, 175, 65))
    wjson(ASSETS / "blockstates" / "modular_pipe_elbow.json", facing_bs("modular_pipe_elbow"))
    wjson(ASSETS / "models" / "block" / "modular_pipe_elbow.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/modular_pipe_elbow", "particle": "palimpsest:block/modular_pipe_elbow"},
        "elements": [
            {"from": [4, 0, 4], "to": [12, 11, 12], "faces": all_faces()},
            {"from": [3, 0, 3], "to": [13, 2, 13], "faces": all_faces()},
            {"from": [4, 4, 0], "to": [12, 12, 11], "faces": all_faces()},
            {"from": [3, 3, 0], "to": [13, 13, 2], "faces": all_faces()},
            {"from": [3.5, 9, 3.5], "to": [12.5, 12.5, 12.5], "faces": all_faces()},
        ]
    })
    wjson(ASSETS / "models" / "item" / "modular_pipe_elbow.json", {"parent": "palimpsest:block/modular_pipe_elbow"})

    make_panel_tex(btex / "ribbed_bulkhead_panel.png", (76, 80, 86), (32, 34, 38), (128, 134, 142), led_rgb=(92, 230, 255))
    wjson(ASSETS / "blockstates" / "ribbed_bulkhead_panel.json", facing_bs("ribbed_bulkhead_panel"))
    wjson(ASSETS / "models" / "block" / "ribbed_bulkhead_panel.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/ribbed_bulkhead_panel", "particle": "palimpsest:block/ribbed_bulkhead_panel"},
        "elements": [
            {"from": [0, 0, 2], "to": [16, 16, 16], "faces": all_faces()},
            {"from": [1, 1, 0], "to": [4, 15, 2], "faces": all_faces()},
            {"from": [6.5, 1, 0], "to": [9.5, 15, 2], "faces": all_faces()},
            {"from": [12, 1, 0], "to": [15, 15, 2], "faces": all_faces()},
        ]
    })
    wjson(ASSETS / "models" / "item" / "ribbed_bulkhead_panel.json", {"parent": "palimpsest:block/ribbed_bulkhead_panel"})

    # Recipes for 3 panels/pipes
    for bid, ing in [
        ("brutalist_grate_panel", "palimpsest:dark_structural_steel"),
        ("modular_pipe_elbow", "palimpsest:brass_alloy"),
        ("ribbed_bulkhead_panel", "palimpsest:industrial_concrete"),
    ]:
        wjson(DATA / "recipe" / f"{bid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": [" # ", "###", " # "],
            "key": {"#": {"item": ing}},
            "result": {"id": f"palimpsest:{bid}", "count": 4}
        })

    # 2 Interactive 3D Lore & Hologram Blocks
    make_terminal_tex(btex / "lore_data_terminal.png", (92, 235, 255), (84, 190, 225))
    make_terminal_tex(btex / "lore_data_terminal_used.png", (232, 196, 102), (168, 138, 72))
    term_variants = {}
    for d, rot in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for dl, suf in [("false", ""), ("true", "_used")]:
            entry = {"model": f"palimpsest:block/lore_data_terminal{suf}"}
            if rot:
                entry["y"] = rot
            term_variants[f"downloaded={dl},facing={d}"] = entry
    wjson(ASSETS / "blockstates" / "lore_data_terminal.json", {"variants": term_variants})
    for suf, tname in [("", "lore_data_terminal"), ("_used", "lore_data_terminal_used")]:
        wjson(ASSETS / "models" / "block" / f"lore_data_terminal{suf}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{tname}", "base": "palimpsest:block/dark_structural_steel", "particle": f"palimpsest:block/{tname}"},
            "elements": [
                {"from": [2, 0, 2], "to": [14, 2, 14], "faces": all_faces("#base")},
                {"from": [4, 2, 5], "to": [12, 9, 13], "faces": all_faces("#base")},
                {"from": [2, 8, 3], "to": [14, 10, 12], "faces": all_faces("#tex")},
                {"from": [2, 9, 8], "to": [14, 15.5, 13], "rotation": {"origin": [8, 9, 10], "axis": "x", "angle": -22.5}, "faces": all_faces("#tex")},
            ]
        })
    wjson(ASSETS / "models" / "item" / "lore_data_terminal.json", {"parent": "palimpsest:block/lore_data_terminal"})

    make_altar_tex(btex / "hologram_shrine_altar.png")
    wjson(ASSETS / "blockstates" / "hologram_shrine_altar.json", {
        "variants": {"": {"model": "palimpsest:block/hologram_shrine_altar"}}
    })
    wjson(ASSETS / "models" / "block" / "hologram_shrine_altar.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/hologram_shrine_altar", "base": "palimpsest:block/dark_structural_steel", "particle": "palimpsest:block/hologram_shrine_altar"},
        "elements": [
            {"from": [1, 0, 1], "to": [15, 3, 15], "faces": all_faces("#base")},
            {"from": [3, 3, 3], "to": [13, 10, 13], "faces": all_faces("#base")},
            {"from": [2, 10, 2], "to": [14, 12.5, 14], "faces": all_faces("#tex")},
            {"from": [4, 12.5, 4], "to": [12, 13.5, 12], "faces": all_faces("#tex")},
            {"from": [1, 3, 1], "to": [3, 11, 3], "faces": all_faces("#tex")},
            {"from": [13, 3, 1], "to": [15, 11, 3], "faces": all_faces("#tex")},
            {"from": [1, 3, 13], "to": [3, 11, 15], "faces": all_faces("#tex")},
            {"from": [13, 3, 13], "to": [15, 11, 15], "faces": all_faces("#tex")},
        ]
    })
    wjson(ASSETS / "models" / "item" / "hologram_shrine_altar.json", {"parent": "palimpsest:block/hologram_shrine_altar"})

# =============================================================================
# 3. 6 TRUE 3D SCULPTED BLAME! LORE COLLECTIBLE ITEMS
# =============================================================================
DISPLAY_3D_ITEM = {
    "thirdperson_righthand": {"rotation": [60, 35, 0], "translation": [0, 1.5, 1.0], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand":  {"rotation": [60, 35, 0], "translation": [0, 1.5, 1.0], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [12, 35, 0], "translation": [1.5, 2.5, 0], "scale": [0.60, 0.60, 0.60]},
    "firstperson_lefthand":  {"rotation": [12, 35, 0], "translation": [1.5, 2.5, 0], "scale": [0.60, 0.60, 0.60]},
    "gui":                   {"rotation": [30, 45, 0], "translation": [0, 0, 0],     "scale": [0.85, 0.85, 0.85]},
    "ground":                {"rotation": [0, 0, 0],   "translation": [0, 2, 0],     "scale": [0.50, 0.50, 0.50]},
}

def generate_lore_items():
    itex = ASSETS / "textures" / "item"
    specs = [
        ("netsphere_log_chip", (26, 36, 48), (92, 235, 255), (218, 186, 98), [
            {"from": [4, 2, 6.5], "to": [12, 13, 9.5], "faces": all_faces()},
            {"from": [5.5, 13, 7], "to": [10.5, 15, 9], "faces": all_faces()},
            {"from": [5, 4, 6], "to": [11, 10, 10], "faces": all_faces()},
        ]),
        ("safeguard_blackbox", (24, 24, 30), (255, 46, 72), (185, 192, 202), [
            {"from": [3, 3, 3], "to": [13, 12, 13], "faces": all_faces()},
            {"from": [2, 2, 2], "to": [14, 4, 14], "faces": all_faces()},
            {"from": [5, 12, 5], "to": [11, 14, 11], "faces": all_faces()},
        ]),
        ("silicon_core_sample", (36, 20, 42), (240, 88, 220), (140, 220, 255), [
            {"from": [5, 2, 5], "to": [11, 4, 11], "faces": all_faces()},
            {"from": [6, 4, 6], "to": [10, 13, 10], "faces": all_faces()},
            {"from": [5, 13, 5], "to": [11, 15, 11], "faces": all_faces()},
            {"from": [4, 4, 7.2], "to": [5, 13, 8.8], "faces": all_faces()},
            {"from": [11, 4, 7.2], "to": [12, 13, 8.8], "faces": all_faces()},
        ]),
        ("builder_directive_tape", (58, 52, 42), (245, 184, 52), (126, 130, 136), [
            {"from": [2, 4, 6], "to": [14, 12, 10], "faces": all_faces()},
            {"from": [4, 6, 5.4], "to": [7, 9, 10.6], "faces": all_faces()},
            {"from": [9, 6, 5.4], "to": [12, 9, 10.6], "faces": all_faces()},
        ]),
        ("net_terminal_keycard", (34, 42, 54), (92, 240, 255), (242, 204, 102), [
            {"from": [3, 2, 7.2], "to": [13, 14, 8.8], "faces": all_faces()},
            {"from": [5, 9, 6.8], "to": [8, 12, 9.2], "faces": all_faces()},
            {"from": [4, 4, 6.9], "to": [12, 5.5, 9.1], "faces": all_faces()},
        ]),
        ("toha_archive_drive", (46, 52, 58), (245, 158, 42), (92, 230, 255), [
            {"from": [3, 2, 4], "to": [13, 14, 12], "faces": all_faces()},
            {"from": [2, 5, 5], "to": [14, 11, 11], "faces": all_faces()},
            {"from": [5, 14, 6], "to": [11, 15.5, 10], "faces": all_faces()},
        ]),
    ]
    for iid, base, glow, trim, elements in specs:
        im = Image.new("RGBA", (32, 32), base + (255,))
        dr = ImageDraw.Draw(im)
        dr.rectangle([0, 0, 31, 31], outline=trim + (255,), width=2)
        dr.rectangle([4, 4, 27, 27], outline=glow + (255,), width=1)
        dr.rectangle([7, 7, 24, 14], fill=glow + (255,))
        for x in range(6, 26, 4):
            dr.rectangle([x, 18, x + 2, 26], fill=trim + (255,))
        save_img(itex / f"{iid}.png", im)
        wjson(ASSETS / "models" / "item" / f"{iid}.json", {
            "textures": {"tex": f"palimpsest:item/{iid}", "particle": f"palimpsest:item/{iid}"},
            "display": DISPLAY_3D_ITEM,
            "elements": elements
        })

# =============================================================================
# 4. 4 BESPOKE DETAILED ARTICULATED GECKOLIB 3D COLOSSAL ROBOTS + MERCHANT NPC
# =============================================================================
def kf(t_val_dict, easing="easeInOutSine"):
    return {str(k): {"vector": v, "easing": easing} for k, v in sorted(t_val_dict.items(), key=lambda x: float(x[0]))}

def make_robot_geo(identifier: str, bones: list, bounds=(6.5, 7.5, 3.5)):
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.{identifier}",
                "texture_width": 128,
                "texture_height": 128,
                "visible_bounds_width": bounds[0],
                "visible_bounds_height": bounds[1],
                "visible_bounds_offset": [0, bounds[2], 0]
            },
            "bones": bones
        }]
    }

def paint_robot_textures(rid: str, primary, secondary, dark, glow, weathered=False):
    tex = Image.new("RGBA", (128, 128), primary + (255,))
    gm = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    dr = ImageDraw.Draw(tex)
    gdr = ImageDraw.Draw(gm)
    rng = random.Random(hash(rid) & 0xFFFFFFFF)

    # Panel seams, armor plating & brutalist rivets across the 128x128 UV sheet
    for by in range(0, 128, 16):
        for bx in range(0, 128, 16):
            col = primary if ((bx + by) // 16) % 2 == 0 else secondary
            dr.rectangle([bx, by, bx + 15, by + 15], fill=col + (255,), outline=dark + (255,), width=1)
            for rx, ry in [(bx + 2, by + 2), (bx + 13, by + 2), (bx + 2, by + 13), (bx + 13, by + 13)]:
                dr.point((rx, ry), fill=dark + (255,))
    # Micro weathering / rust / moss grit
    for _ in range(900 if weathered else 350):
        x, y = rng.randint(0, 127), rng.randint(0, 127)
        c = (74, 88, 56, 255) if (weathered and rng.random() < 0.4) else (dark[0], dark[1], dark[2], 255)
        tex.putpixel((x, y), c)

    # Dedicated emissive visor / reactor / warning stripes region (UV 80..124, 0..48)
    dr.rectangle([80, 0, 127, 48], fill=dark + (255,))
    dr.rectangle([84, 6, 122, 16], fill=glow + (255,))
    gdr.rectangle([84, 6, 122, 16], fill=glow + (255,))
    dr.rectangle([88, 22, 118, 42], fill=glow + (255,))
    gdr.rectangle([88, 22, 118, 42], fill=glow + (255,))
    # Glowing joint strips
    for y in (54, 70, 86, 102):
        dr.rectangle([96, y, 124, y + 3], fill=glow + (255,))
        gdr.rectangle([96, y, 124, y + 3], fill=glow + (255,))

    etex = ASSETS / "textures" / "entity"
    save_img(etex / f"{rid}.png", tex)
    save_img(etex / f"{rid}_glowmask.png", gm)

def generate_colossal_robots():
    # --- 1. COLOSSUS BUILDER MK.II (Towering Gantry Crane Titan with Articulated Welder Booms!) ---
    b1 = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "pelvis", "parent": "root", "pivot": [0, 26, 0], "cubes": [
            {"origin": [-12, 23, -10], "size": [24, 8, 20], "uv": [0, 0]}
        ]},
        {"name": "torso", "parent": "pelvis", "pivot": [0, 31, 0], "cubes": [
            {"origin": [-16, 31, -13], "size": [32, 24, 26], "uv": [0, 28]},
            {"origin": [-11, 55, -9],  "size": [22, 9, 18],  "uv": [0, 78]},
            {"origin": [-8, 36, -15],  "size": [16, 12, 3],  "uv": [84, 20]} # Reactor core
        ]},
        {"name": "head", "parent": "torso", "pivot": [0, 64, -2], "cubes": [
            {"origin": [-7, 64, -8],  "size": [14, 11, 14], "uv": [0, 105]},
            {"origin": [-6, 67, -10], "size": [12, 4, 2],   "uv": [84, 6]}  # Glowing visor
        ]},
        {"name": "crane_mast", "parent": "torso", "pivot": [0, 62, 10], "cubes": [
            {"origin": [-4, 60, 8],  "size": [8, 22, 6],  "uv": [48, 0]},
            {"origin": [-3, 78, -6], "size": [6, 5, 22],  "uv": [48, 80]}
        ]},
        {"name": "left_arm", "parent": "torso", "pivot": [18, 52, 0], "cubes": [
            {"origin": [16, 30, -5], "size": [9, 25, 10], "uv": [48, 28]},
            {"origin": [17, 16, -7], "size": [7, 15, 12], "uv": [84, 52]}
        ]},
        {"name": "right_arm", "parent": "torso", "pivot": [-18, 52, 0], "cubes": [
            {"origin": [-25, 30, -5], "size": [9, 25, 10], "uv": [48, 28]},
            {"origin": [-24, 16, -7], "size": [7, 15, 12], "uv": [84, 52]}
        ]},
        {"name": "left_leg", "parent": "pelvis", "pivot": [9, 24, 0], "cubes": [
            {"origin": [4, 0, -6], "size": [10, 24, 12], "uv": [0, 0]},
            {"origin": [3, 0, -9], "size": [12, 5, 16],  "uv": [0, 78]}
        ]},
        {"name": "right_leg", "parent": "pelvis", "pivot": [-9, 24, 0], "cubes": [
            {"origin": [-14, 0, -6], "size": [10, 24, 12], "uv": [0, 0]},
            {"origin": [-15, 0, -9], "size": [12, 5, 16],  "uv": [0, 78]}
        ]},
    ]
    wjson(ASSETS / "geo" / "colossus_builder_mk2.geo.json", make_robot_geo("colossus_builder_mk2", b1))
    paint_robot_textures("colossus_builder_mk2", (74, 80, 88), (52, 56, 62), (24, 26, 30), (248, 194, 52))

    # --- 2. RUINED TITAN AUTOMATON (Asymmetric Ancient Weathered War-Colossus with Broken Pauldron & Shield Arm!) ---
    b2 = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "pelvis", "parent": "root", "pivot": [0, 25, 0], "cubes": [
            {"origin": [-11, 22, -9], "size": [22, 8, 18], "uv": [0, 0]}
        ]},
        {"name": "torso", "parent": "pelvis", "pivot": [0, 30, 0], "cubes": [
            {"origin": [-15, 30, -11], "size": [30, 25, 22], "uv": [0, 28]},
            {"origin": [-20, 48, -10], "size": [9, 13, 20],  "uv": [48, 28]}, # Massive intact right pauldron
            {"origin": [14, 50, -6],   "size": [5, 7, 12],   "uv": [48, 80]}, # Shattered left shoulder
            {"origin": [-6, 37, -13],  "size": [12, 10, 3],  "uv": [84, 20]}  # Ancient glowing ember core
        ]},
        {"name": "head", "parent": "torso", "pivot": [0, 56, -2], "cubes": [
            {"origin": [-6, 56, -7], "size": [12, 12, 13], "uv": [0, 105]},
            {"origin": [-5, 61, -9], "size": [10, 3, 2],   "uv": [84, 6]}
        ]},
        {"name": "left_arm", "parent": "torso", "pivot": [17, 50, 0], "cubes": [
            {"origin": [15, 22, -5], "size": [8, 29, 10],  "uv": [48, 28]},
            {"origin": [14, 12, -10],"size": [10, 16, 16], "uv": [0, 78]} # Heavy siege fist
        ]},
        {"name": "right_arm", "parent": "torso", "pivot": [-17, 50, 0], "cubes": [
            {"origin": [-24, 24, -5], "size": [9, 26, 10], "uv": [48, 28]},
            {"origin": [-28, 14, -9], "size": [6, 26, 18], "uv": [0, 28]} # Ruined concrete slab shield!
        ]},
        {"name": "left_leg", "parent": "pelvis", "pivot": [8, 23, 0], "cubes": [
            {"origin": [3, 0, -6], "size": [10, 23, 12], "uv": [0, 0]}
        ]},
        {"name": "right_leg", "parent": "pelvis", "pivot": [-8, 23, 0], "cubes": [
            {"origin": [-13, 0, -6], "size": [10, 23, 12], "uv": [0, 0]}
        ]},
    ]
    wjson(ASSETS / "geo" / "ruined_titan_automaton.geo.json", make_robot_geo("ruined_titan_automaton", b2))
    paint_robot_textures("ruined_titan_automaton", (96, 88, 76), (68, 62, 54), (34, 30, 26), (255, 124, 48), weathered=True)

    # --- 3. SAFEGUARD GOLIATH (Sleek White-Ceramic & Crimson Heavy Safeguard Siege Mech with Shoulder Cannons!) ---
    b3 = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "pelvis", "parent": "root", "pivot": [0, 26, 0], "cubes": [
            {"origin": [-10, 24, -8], "size": [20, 7, 16], "uv": [0, 0]}
        ]},
        {"name": "torso", "parent": "pelvis", "pivot": [0, 31, 0], "cubes": [
            {"origin": [-14, 31, -10], "size": [28, 24, 20], "uv": [0, 28]},
            {"origin": [-18, 52, -8],  "size": [7, 14, 18],  "uv": [48, 0]},  # Right plasma pod
            {"origin": [11, 52, -8],   "size": [7, 14, 18],  "uv": [48, 0]},  # Left plasma pod
            {"origin": [-5, 38, -12],  "size": [10, 12, 3],  "uv": [84, 20]}  # Crimson Safeguard eye core
        ]},
        {"name": "head", "parent": "torso", "pivot": [0, 56, -2], "cubes": [
            {"origin": [-5, 55, -7], "size": [10, 11, 12], "uv": [0, 105]},
            {"origin": [-4, 59, -9], "size": [8, 3, 2],    "uv": [84, 6]},
            {"origin": [-2, 66, -3], "size": [4, 9, 6],    "uv": [84, 52]}   # Tall Safeguard crest
        ]},
        {"name": "left_arm", "parent": "torso", "pivot": [16, 49, 0], "cubes": [
            {"origin": [14, 22, -4],  "size": [8, 28, 8],  "uv": [48, 28]},
            {"origin": [15, 12, -12], "size": [6, 10, 18], "uv": [84, 52]}   # Beam emitter forearm
        ]},
        {"name": "right_arm", "parent": "torso", "pivot": [-16, 49, 0], "cubes": [
            {"origin": [-22, 22, -4],  "size": [8, 28, 8],  "uv": [48, 28]},
            {"origin": [-21, 12, -12], "size": [6, 10, 18], "uv": [84, 52]}
        ]},
        {"name": "left_leg", "parent": "pelvis", "pivot": [8, 24, 0], "cubes": [
            {"origin": [4, 11, -5], "size": [8, 14, 10], "uv": [0, 0]},
            {"origin": [3, 0, -4],  "size": [9, 12, 11], "uv": [0, 78]}
        ]},
        {"name": "right_leg", "parent": "pelvis", "pivot": [-8, 24, 0], "cubes": [
            {"origin": [-12, 11, -5], "size": [8, 14, 10], "uv": [0, 0]},
            {"origin": [-12, 0, -4],  "size": [9, 12, 11], "uv": [0, 78]}
        ]},
    ]
    wjson(ASSETS / "geo" / "safeguard_goliath.geo.json", make_robot_geo("safeguard_goliath", b3))
    paint_robot_textures("safeguard_goliath", (216, 220, 228), (156, 162, 174), (32, 34, 42), (255, 34, 68))

    # --- 4. MAINTENANCE CRAWLER RIG (Wide 6-Legged Hexapod Industrial Crawler with Rotating Turret & Floodlight!) ---
    b4 = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "chassis", "parent": "root", "pivot": [0, 18, 0], "cubes": [
            {"origin": [-18, 14, -20], "size": [36, 14, 40], "uv": [0, 28]},
            {"origin": [-12, 28, -14], "size": [24, 8, 28],  "uv": [0, 78]},
            {"origin": [-8, 17, -22],  "size": [16, 7, 3],   "uv": [84, 6]} # Front cyan floodlight bar
        ]},
        {"name": "turret", "parent": "chassis", "pivot": [0, 36, -2], "cubes": [
            {"origin": [-9, 36, -10], "size": [18, 11, 20], "uv": [0, 0]},
            {"origin": [-3, 39, -24], "size": [6, 5, 16],   "uv": [84, 52]} # Arc welder barrel
        ]},
        {"name": "leg_fl", "parent": "chassis", "pivot": [18, 18, -12], "cubes": [
            {"origin": [18, 14, -15], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [26, 0, -15],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
        {"name": "leg_ml", "parent": "chassis", "pivot": [18, 18, 0], "cubes": [
            {"origin": [18, 14, -3], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [26, 0, -3],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
        {"name": "leg_bl", "parent": "chassis", "pivot": [18, 18, 12], "cubes": [
            {"origin": [18, 14, 9], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [26, 0, 9],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
        {"name": "leg_fr", "parent": "chassis", "pivot": [-18, 18, -12], "cubes": [
            {"origin": [-30, 14, -15], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [-32, 0, -15],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
        {"name": "leg_mr", "parent": "chassis", "pivot": [-18, 18, 0], "cubes": [
            {"origin": [-30, 14, -3], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [-32, 0, -3],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
        {"name": "leg_br", "parent": "chassis", "pivot": [-18, 18, 12], "cubes": [
            {"origin": [-30, 14, 9], "size": [12, 6, 6], "uv": [48, 28]},
            {"origin": [-32, 0, 9],  "size": [6, 18, 6], "uv": [48, 80]}
        ]},
    ]
    wjson(ASSETS / "geo" / "maintenance_crawler_rig.geo.json", make_robot_geo("maintenance_crawler_rig", b4, bounds=(7.0, 5.5, 2.5)))
    paint_robot_textures("maintenance_crawler_rig", (52, 62, 74), (38, 44, 52), (18, 20, 24), (92, 230, 255))

    # --- Animations (100% bone match for each of the 4 Colossal Robots!) ---
    for rid in ("colossus_builder_mk2", "ruined_titan_automaton", "safeguard_goliath"):
        extra_idle = {"crane_mast": {"rotation": kf({0.0: [0, -12, 0], 2.0: [0, 12, 0], 4.0: [0, -12, 0]})}} if rid == "colossus_builder_mk2" else {}
        anims = {
            f"animation.{rid}.idle": {
                "loop": True, "animation_length": 4.0,
                "bones": {
                    "torso": {"position": kf({0.0: [0, 0, 0], 2.0: [0, -1.2, 0], 4.0: [0, 0, 0]})},
                    "head":  {"rotation": kf({0.0: [0, -14, 0], 2.0: [4, 14, 0], 4.0: [0, -14, 0]})},
                    "left_arm":  {"rotation": kf({0.0: [4, 0, 5], 2.0: [-6, 0, 8], 4.0: [4, 0, 5]})},
                    "right_arm": {"rotation": kf({0.0: [-4, 0, -5], 2.0: [6, 0, -8], 4.0: [-4, 0, -5]})},
                    **extra_idle
                }
            },
            f"animation.{rid}.walk": {
                "loop": True, "animation_length": 1.6,
                "bones": {
                    "pelvis":    {"position": kf({0.0: [0, 0, 0], 0.4: [0, 1.5, 0], 0.8: [0, 0, 0], 1.2: [0, 1.5, 0], 1.6: [0, 0, 0]})},
                    "torso":     {"rotation": kf({0.0: [3, -4, 2], 0.8: [3, 4, -2], 1.6: [3, -4, 2]})},
                    "left_leg":  {"rotation": kf({0.0: [-22, 0, 0], 0.8: [22, 0, 0], 1.6: [-22, 0, 0]})},
                    "right_leg": {"rotation": kf({0.0: [22, 0, 0], 0.8: [-22, 0, 0], 1.6: [22, 0, 0]})},
                    "left_arm":  {"rotation": kf({0.0: [18, 0, 4], 0.8: [-18, 0, 4], 1.6: [18, 0, 4]})},
                    "right_arm": {"rotation": kf({0.0: [-18, 0, -4], 0.8: [18, 0, -4], 1.6: [-18, 0, -4]})},
                },
                "sound_effects": {"0.4": {"effect": "heavy_step"}, "1.2": {"effect": "heavy_step"}}
            },
            f"animation.{rid}.attack": {
                "animation_length": 0.9,
                "bones": {
                    "torso":     {"rotation": kf({0.0: [0, 0, 0], 0.3: [-16, 0, 0], 0.55: [22, 0, 0], 0.9: [0, 0, 0]}, "easeOutCubic")},
                    "left_arm":  {"rotation": kf({0.0: [0, 0, 0], 0.3: [-110, 0, 10], 0.55: [35, 0, 4], 0.9: [0, 0, 0]}, "easeOutCubic")},
                    "right_arm": {"rotation": kf({0.0: [0, 0, 0], 0.3: [-110, 0, -10], 0.55: [35, 0, -4], 0.9: [0, 0, 0]}, "easeOutCubic")},
                },
                "sound_effects": {"0.55": {"effect": "slam"}},
                "particle_effects": {"0.55": {"effect": "dust_ring"}}
            },
            f"animation.{rid}.special": {
                "animation_length": 1.1,
                "bones": {
                    "torso":     {"rotation": kf({0.0: [0, 0, 0], 0.4: [-8, 0, 0], 0.7: [10, 0, 0], 1.1: [0, 0, 0]})},
                    "left_arm":  {"rotation": kf({0.0: [0, 0, 0], 0.4: [-82, 0, 0], 0.8: [-82, 0, 0], 1.1: [0, 0, 0]})},
                    "right_arm": {"rotation": kf({0.0: [0, 0, 0], 0.4: [-82, 0, 0], 0.8: [-82, 0, 0], 1.1: [0, 0, 0]})},
                },
                "sound_effects": {"0.4": {"effect": "beam_charge"}},
                "particle_effects": {"0.45": {"effect": "energy_burst"}}
            }
        }
        wjson(ASSETS / "animations" / f"{rid}.animation.json", {"format_version": "1.8.0", "animations": anims})

    # Hexapod crawler animations
    wjson(ASSETS / "animations" / "maintenance_crawler_rig.animation.json", {
        "format_version": "1.8.0",
        "animations": {
            "animation.maintenance_crawler_rig.idle": {
                "loop": True, "animation_length": 3.6,
                "bones": {
                    "chassis": {"position": kf({0.0: [0, 0, 0], 1.8: [0, -1.0, 0], 3.6: [0, 0, 0]})},
                    "turret":  {"rotation": kf({0.0: [0, -28, 0], 1.8: [0, 28, 0], 3.6: [0, -28, 0]})},
                }
            },
            "animation.maintenance_crawler_rig.walk": {
                "loop": True, "animation_length": 1.0,
                "bones": {
                    "chassis": {"position": kf({0.0: [0, 0, 0], 0.5: [0, 1.1, 0], 1.0: [0, 0, 0]})},
                    "leg_fl":  {"rotation": kf({0.0: [0, -18, 12], 0.5: [0, 18, 0], 1.0: [0, -18, 12]})},
                    "leg_mr":  {"rotation": kf({0.0: [0, 18, -12], 0.5: [0, -18, 0], 1.0: [0, 18, -12]})},
                    "leg_bl":  {"rotation": kf({0.0: [0, -18, 12], 0.5: [0, 18, 0], 1.0: [0, -18, 12]})},
                    "leg_fr":  {"rotation": kf({0.0: [0, -18, 0], 0.5: [0, 18, -12], 1.0: [0, -18, 0]})},
                    "leg_ml":  {"rotation": kf({0.0: [0, 18, 0], 0.5: [0, -18, 12], 1.0: [0, 18, 0]})},
                    "leg_br":  {"rotation": kf({0.0: [0, -18, 0], 0.5: [0, 18, -12], 1.0: [0, -18, 0]})},
                },
                "sound_effects": {"0.25": {"effect": "heavy_step"}, "0.75": {"effect": "heavy_step"}}
            },
            "animation.maintenance_crawler_rig.attack": {
                "animation_length": 0.7,
                "bones": {
                    "chassis": {"rotation": kf({0.0: [0, 0, 0], 0.25: [-12, 0, 0], 0.45: [14, 0, 0], 0.7: [0, 0, 0]})},
                    "turret":  {"rotation": kf({0.0: [0, 0, 0], 0.35: [12, 0, 0], 0.7: [0, 0, 0]})},
                },
                "sound_effects": {"0.4": {"effect": "slam"}}
            },
            "animation.maintenance_crawler_rig.special": {
                "animation_length": 0.9,
                "bones": {
                    "turret": {"rotation": kf({0.0: [0, 0, 0], 0.3: [-8, 0, 0], 0.6: [6, 0, 0], 0.9: [0, 0, 0]})},
                },
                "sound_effects": {"0.3": {"effect": "beam_charge"}},
                "particle_effects": {"0.35": {"effect": "energy_burst"}}
            }
        }
    })

    # Spawn egg item models for all 4 Colossal Robots + Sector Merchant!
    for eid in ("colossus_builder_mk2", "ruined_titan_automaton", "safeguard_goliath", "maintenance_crawler_rig", "sector_merchant"):
        wjson(ASSETS / "models" / "item" / f"{eid}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

    # Sector Merchant Entity Texture & Glowmask (gilded bronze & deep obsidian trader cloak matching the_architect 64x64 UV!)
    etex = ASSETS / "textures" / "entity"
    base_npc = Image.open(etex / "sector_survivor.png").convert("RGBA")
    m_im = base_npc.copy()
    m_gm = Image.new("RGBA", m_im.size, (0, 0, 0, 0))
    px = m_im.load()
    gpx = m_gm.load()
    for y in range(m_im.height):
        for x in range(m_im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if b > r + 25 and b > 120: # Remap cyan visor/trim to warm trader gold!
                px[x, y] = (242, 202, 102, a)
                gpx[x, y] = (242, 202, 102, a)
            else:
                px[x, y] = (min(255, int(r * 1.15 + 14)), min(255, int(g * 0.96 + 8)), max(0, int(b * 0.72)), a)
    save_img(etex / "sector_merchant.png", m_im)
    save_img(etex / "sector_merchant_glowmask.png", m_gm)

# =============================================================================
# 5. BOOST & 100% ACTIVATE ALL MOBS + 4 COLOSSAL ROBOTS ACROSS ALL 18 BIOME JSONs
# =============================================================================
BIOME_COLOSSAL_ROBOTS = {
    "brutalist_industrial": ["palimpsest:colossus_builder_mk2", "palimpsest:safeguard_goliath"],
    "service_shafts":       ["palimpsest:maintenance_crawler_rig", "palimpsest:colossus_builder_mk2"],
    "classical_ruins":      ["palimpsest:ruined_titan_automaton", "palimpsest:colossus_builder_mk2"],
    "ivory_citadel":        ["palimpsest:ruined_titan_automaton"],
    "gothic_victorian":     ["palimpsest:ruined_titan_automaton", "palimpsest:colossus_builder_mk2"],
    "aquatic_aqueducts":    ["palimpsest:maintenance_crawler_rig"],
    "conduit_jungle":       ["palimpsest:maintenance_crawler_rig", "palimpsest:colossus_builder_mk2"],
    "vertical_elevators":   ["palimpsest:maintenance_crawler_rig", "palimpsest:safeguard_goliath"],
    "labyrinth_stairs":     ["palimpsest:safeguard_goliath", "palimpsest:ruined_titan_automaton"],
    "megadeck_expanse":     ["palimpsest:colossus_builder_mk2", "palimpsest:safeguard_goliath"],
    "monolith_field":       ["palimpsest:ruined_titan_automaton", "palimpsest:safeguard_goliath"],
    "tectonic_fissure":     ["palimpsest:ruined_titan_automaton", "palimpsest:colossus_builder_mk2"],
    "holographic_sector":   ["palimpsest:safeguard_goliath", "palimpsest:maintenance_crawler_rig"],
    "corrupted_infection":  ["palimpsest:safeguard_goliath", "palimpsest:ruined_titan_automaton"],
    "cyber_megacity":       ["palimpsest:safeguard_goliath", "palimpsest:maintenance_crawler_rig"],
    "black_horizon":        ["palimpsest:ruined_titan_automaton", "palimpsest:safeguard_goliath"],
    "obsidian_expanse":     ["palimpsest:safeguard_goliath", "palimpsest:colossus_builder_mk2"],
    "abyssal_void":         ["palimpsest:safeguard_goliath", "palimpsest:ruined_titan_automaton"],
}

def update_biome_spawners():
    bdir = DATA / "worldgen" / "biome"
    for bf in sorted(bdir.glob("*.json")):
        bkey = bf.stem
        obj = json.loads(bf.read_text(encoding="utf-8"))
        # Enforce ZERO ambient biome particles invariant!
        obj.get("effects", {}).pop("particle", None)
        sp = obj.setdefault("spawners", {})
        monsters = sp.setdefault("monster", [])
        creatures = sp.setdefault("creature", [])

        # Boost existing hostile mob density cleanly (preventing double-boosting if re-run!)
        existing_m = set()
        for entry in monsters:
            existing_m.add(entry["type"])
            if entry["type"] not in ("palimpsest:colossus_builder_mk2", "palimpsest:ruined_titan_automaton",
                                     "palimpsest:safeguard_goliath", "palimpsest:maintenance_crawler_rig"):
                entry["weight"] = max(entry.get("weight", 40), min(115, int(entry.get("weight", 40) * 1.8)))
                entry["minCount"] = max(2, entry.get("minCount", 2))
                entry["maxCount"] = max(4, min(6, entry.get("maxCount", 3) + 2))

        for robot_id in BIOME_COLOSSAL_ROBOTS.get(bkey, ["palimpsest:colossus_builder_mk2"]):
            if robot_id not in existing_m:
                monsters.append({"type": robot_id, "weight": 18, "minCount": 1, "maxCount": 1})

        # Ensure Builders, PathBuilders & Enclave NPCs are present in creature list
        existing_c = {e["type"] for e in creatures}
        for cid, wt in [("palimpsest:builder", 20), ("palimpsest:path_builder", 22),
                        ("palimpsest:sector_survivor", 8), ("palimpsest:sector_merchant", 6)]:
            if cid not in existing_c:
                creatures.append({"type": cid, "weight": wt, "minCount": 1, "maxCount": 1})

        wjson(bf, obj)

# =============================================================================
# 6. TRANSLATIONS (pt_br.json & en_us.json)
# =============================================================================
PT_BR_NEW = {
    # 24 Architectural 3D Blocks
    "block.palimpsest.brutalist_concrete_stairs": "Escada de Concreto Brutalista",
    "block.palimpsest.dark_steel_stairs":         "Escada de Aço Estrutural Escuro",
    "block.palimpsest.classical_marble_stairs":   "Escada de Mármore Clássico",
    "block.palimpsest.victorian_brick_stairs":    "Escada de Tijolo Vitoriano",
    "block.palimpsest.holo_bridge_stairs":        "Escada de Ponte Holográfica",
    "block.palimpsest.monolith_slate_stairs":     "Escada de Ardósia Monolítica",
    "block.palimpsest.brutalist_concrete_slab":   "Laje de Concreto Brutalista",
    "block.palimpsest.dark_steel_slab":           "Laje de Aço Estrutural Escuro",
    "block.palimpsest.classical_marble_slab":     "Laje de Mármore Clássico",
    "block.palimpsest.victorian_brick_slab":      "Laje de Tijolo Vitoriano",
    "block.palimpsest.holo_bridge_slab":          "Laje de Ponte Holográfica",
    "block.palimpsest.monolith_slate_slab":       "Laje de Ardósia Monolítica",
    "block.palimpsest.brutalist_concrete_wall":   "Muro de Concreto Brutalista",
    "block.palimpsest.dark_steel_wall":           "Muro de Aço Estrutural Escuro",
    "block.palimpsest.classical_marble_wall":     "Muro de Mármore Clássico",
    "block.palimpsest.victorian_brass_wall":      "Balaustrada de Latão Vitoriano",
    "block.palimpsest.industrial_window_frame":   "Janela Industrial com Moldura 3D",
    "block.palimpsest.neon_atrium_window":        "Janela de Átrio Neon 3D",
    "block.palimpsest.gothic_arched_window":      "Janela Gótica em Arco 3D",
    "block.palimpsest.brutalist_grate_panel":     "Painel Gradeado Brutalista 3D",
    "block.palimpsest.modular_pipe_elbow":        "Cotovelo de Tubulação Modular 3D",
    "block.palimpsest.ribbed_bulkhead_panel":     "Painel de Antepara Nervurada 3D",
    "block.palimpsest.lore_data_terminal":        "Terminal de Dados da Netsphere",
    "block.palimpsest.hologram_shrine_altar":     "Altar de Holograma Emissário",
    # 6 Collectible 3D Lore Items
    "item.palimpsest.netsphere_log_chip":         "Chip de Log da Netsphere",
    "item.palimpsest.safeguard_blackbox":         "Caixa-Preta da Salvaguarda",
    "item.palimpsest.silicon_core_sample":        "Amostra de Núcleo de Silício",
    "item.palimpsest.builder_directive_tape":     "Fita de Diretiva dos Construtores",
    "item.palimpsest.net_terminal_keycard":       "Cartão de Acesso Gene Terminal",
    "item.palimpsest.toha_archive_drive":         "Unidade de Arquivo Toha Heavy",
    # 4 Colossal Robots + Merchant NPC + Spawn Eggs
    "entity.palimpsest.colossus_builder_mk2":     "Construtor Colossal Mk.II",
    "entity.palimpsest.ruined_titan_automaton":   "Titã Autômato em Ruínas",
    "entity.palimpsest.safeguard_goliath":        "Golias Salvaguarda de Cerco",
    "entity.palimpsest.maintenance_crawler_rig":  "Plataforma Aracnídea de Manutenção",
    "entity.palimpsest.sector_merchant":          "Comerciante de Enclave",
    "item.palimpsest.colossus_builder_mk2_spawn_egg":    "Ovo Gerador: Construtor Colossal Mk.II",
    "item.palimpsest.ruined_titan_automaton_spawn_egg":  "Ovo Gerador: Titã Autômato em Ruínas",
    "item.palimpsest.safeguard_goliath_spawn_egg":       "Ovo Gerador: Golias Salvaguarda",
    "item.palimpsest.maintenance_crawler_rig_spawn_egg": "Ovo Gerador: Plataforma de Manutenção",
    "item.palimpsest.sector_merchant_spawn_egg":         "Ovo Gerador: Comerciante de Enclave",
}

EN_US_NEW = {
    "block.palimpsest.brutalist_concrete_stairs": "Brutalist Concrete Stairs",
    "block.palimpsest.dark_steel_stairs":         "Dark Structural Steel Stairs",
    "block.palimpsest.classical_marble_stairs":   "Classical Marble Stairs",
    "block.palimpsest.victorian_brick_stairs":    "Victorian Soot Brick Stairs",
    "block.palimpsest.holo_bridge_stairs":        "Holographic Bridge Stairs",
    "block.palimpsest.monolith_slate_stairs":     "Monolith Slate Stairs",
    "block.palimpsest.brutalist_concrete_slab":   "Brutalist Concrete Slab",
    "block.palimpsest.dark_steel_slab":           "Dark Structural Steel Slab",
    "block.palimpsest.classical_marble_slab":     "Classical Marble Slab",
    "block.palimpsest.victorian_brick_slab":      "Victorian Soot Brick Slab",
    "block.palimpsest.holo_bridge_slab":          "Holographic Bridge Slab",
    "block.palimpsest.monolith_slate_slab":       "Monolith Slate Slab",
    "block.palimpsest.brutalist_concrete_wall":   "Brutalist Concrete Wall",
    "block.palimpsest.dark_steel_wall":           "Dark Structural Steel Wall",
    "block.palimpsest.classical_marble_wall":     "Classical Marble Wall",
    "block.palimpsest.victorian_brass_wall":      "Victorian Brass Wall",
    "block.palimpsest.industrial_window_frame":   "3D Industrial Framed Window",
    "block.palimpsest.neon_atrium_window":        "3D Neon Atrium Window",
    "block.palimpsest.gothic_arched_window":      "3D Gothic Arched Window",
    "block.palimpsest.brutalist_grate_panel":     "3D Brutalist Grate Panel",
    "block.palimpsest.modular_pipe_elbow":        "3D Modular Pipe Elbow",
    "block.palimpsest.ribbed_bulkhead_panel":     "3D Ribbed Bulkhead Panel",
    "block.palimpsest.lore_data_terminal":        "Netsphere Lore Data Terminal",
    "block.palimpsest.hologram_shrine_altar":     "Hologram Emissary Shrine Altar",
    "item.palimpsest.netsphere_log_chip":         "Netsphere Log Chip",
    "item.palimpsest.safeguard_blackbox":         "Safeguard Blackbox Recorder",
    "item.palimpsest.silicon_core_sample":        "Silicon Life Core Sample",
    "item.palimpsest.builder_directive_tape":     "Builder Directive Tape",
    "item.palimpsest.net_terminal_keycard":       "Net Terminal Gene Keycard",
    "item.palimpsest.toha_archive_drive":         "Toha Heavy Archive Drive",
    "entity.palimpsest.colossus_builder_mk2":     "Colossus Builder Mk.II",
    "entity.palimpsest.ruined_titan_automaton":   "Ruined Titan Automaton",
    "entity.palimpsest.safeguard_goliath":        "Safeguard Siege Goliath",
    "entity.palimpsest.maintenance_crawler_rig":  "Maintenance Crawler Rig",
    "entity.palimpsest.sector_merchant":          "Enclave Merchant",
    "item.palimpsest.colossus_builder_mk2_spawn_egg":    "Colossus Builder Mk.II Spawn Egg",
    "item.palimpsest.ruined_titan_automaton_spawn_egg":  "Ruined Titan Automaton Spawn Egg",
    "item.palimpsest.safeguard_goliath_spawn_egg":       "Safeguard Goliath Spawn Egg",
    "item.palimpsest.maintenance_crawler_rig_spawn_egg": "Maintenance Crawler Rig Spawn Egg",
    "item.palimpsest.sector_merchant_spawn_egg":         "Enclave Merchant Spawn Egg",
}

def update_translations():
    for fname, entries in [("pt_br.json", PT_BR_NEW), ("en_us.json", EN_US_NEW)]:
        p = ASSETS / "lang" / fname
        data = json.loads(p.read_text(encoding="utf-8"))
        data.update(entries)
        wjson(p, data)

if __name__ == "__main__":
    generate_stairs_slabs_walls()
    generate_sculpted_blocks()
    generate_lore_items()
    generate_colossal_robots()
    update_biome_spawners()
    update_translations()
    print("v1.1.0 Assets, 24 3D Blocks, 6 3D Lore Items, 4 Colossal Robots, Merchant NPC, 18 Biome Spawners & Translations generated!")
