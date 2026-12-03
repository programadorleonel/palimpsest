#!/usr/bin/env python3
"""v1.3.0 Asset Generator:
- 5 Progressive Cyber-Brutalist Tech Jackhammers (64x64 HD icons + handheld models + evolutionary recipes)
- 5 Varied Tiered Tech Storage Chests (64x64 HD LabPBR textures + 5 distinct 3D shapes + directional blockstates + loot + recipes)
- 13 Functional & Decorative Base Blocks (64x64 HD LabPBR textures + sculpted 3D models + directional blockstates + loot + recipes)
- Pickaxe mineable tags + PT-BR & EN-US translations!"""

import json
import math
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/palimpsest"
DATA = ROOT / "src/main/resources/data/palimpsest"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block/mineable"

TEX_BLOCK = ASSETS / "textures/block"
TEX_ITEM = ASSETS / "textures/item"
MOD_BLOCK = ASSETS / "models/block"
MOD_ITEM = ASSETS / "models/item"
BLOCKSTATES = ASSETS / "blockstates"
LOOT_BLOCKS = DATA / "loot_table/blocks"
RECIPES = DATA / "recipe"


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(round(v))))


def noise_grain(rng, base, spread):
    return tuple(clamp(c + rng.randint(-spread, spread)) for c in base)


def write_labpbr(png_path: Path, emissive_fn=None, metal_val=220, rough_val=130):
    im = Image.open(png_path).convert("RGBA")
    w, h = im.size
    px = im.load()
    lum = [[(px[x, y][0] * 0.299 + px[x, y][1] * 0.587 + px[x, y][2] * 0.114) / 255.0 for y in range(h)] for x in range(w)]
    norm = Image.new("RGBA", (w, h))
    spec = Image.new("RGBA", (w, h))
    npx, spx = norm.load(), spec.load()

    for x in range(w):
        for y in range(h):
            dx = (lum[(x + 1) % w][y] - lum[(x - 1) % w][y]) * 2.3
            dy = (lum[x][(y + 1) % h] - lum[x][(y - 1) % h]) * 2.3
            nx, ny, nz = -dx, -dy, 1.0
            ln = math.sqrt(nx * nx + ny * ny + nz * nz)
            height_a = clamp(180 + lum[x][y] * 70, 40, 255)
            npx[x, y] = (clamp((nx / ln * 0.5 + 0.5) * 255), clamp((ny / ln * 0.5 + 0.5) * 255), 255, height_a)
            em = emissive_fn(x, y, px[x, y]) if emissive_fn else 0
            smooth = clamp(255 - rough_val + int(lum[x][y] * 40), 40, 245)
            spx[x, y] = (smooth, metal_val if em == 0 else 60, 10, em if em > 0 else 255)

    base = png_path.stem
    norm.save(png_path.parent / f"{base}_n.png")
    spec.save(png_path.parent / f"{base}_s.png")


def make_metal_panel(seed, base_rgb, trim_rgb, accent_rgb=None, style="panel"):
    rng = random.Random(seed)
    im = Image.new("RGBA", (64, 64), (*base_rgb, 255))
    px = im.load()
    for x in range(64):
        for y in range(64):
            c = noise_grain(rng, base_rgb, 6)
            if x < 4 or x >= 60 or y < 4 or y >= 60:
                c = noise_grain(rng, trim_rgb, 5)
            elif (x in (4, 59) or y in (4, 59)):
                c = tuple(clamp(v - 22) for v in base_rgb)
            # Rivets in corners
            if (x in (7, 8, 55, 56)) and (y in (7, 8, 55, 56)):
                c = tuple(clamp(v + 35) for v in trim_rgb)
            px[x, y] = (*c, 255)

    d = ImageDraw.Draw(im)
    if style == "crate":
        d.line([(6, 6), (57, 57)], fill=(*trim_rgb, 255), width=4)
        d.line([(57, 6), (6, 57)], fill=(*trim_rgb, 255), width=4)
        d.rectangle([22, 26, 42, 38], fill=(*accent_rgb, 255))
    elif style == "brass":
        d.rectangle([4, 24, 59, 31], fill=(*trim_rgb, 255))
        d.rectangle([26, 22, 38, 36], fill=(*accent_rgb, 255))
        d.rectangle([29, 25, 35, 31], fill=(24, 24, 28, 255))
    elif style == "locker":
        for ly in (12, 16, 20, 24):
            d.rectangle([14, ly, 50, ly + 2], fill=(16, 18, 22, 255))
        d.rectangle([48, 30, 53, 44], fill=(*accent_rgb, 255))
        d.line([(32, 6), (32, 57)], fill=(18, 20, 26, 255), width=2)
    elif style == "toha":
        for i in range(6, 58, 12):
            d.rectangle([i, 6, i + 4, 12], fill=(*accent_rgb, 255))
            d.rectangle([i, 52, i + 4, 58], fill=(*accent_rgb, 255))
        d.rectangle([16, 20, 48, 44], outline=(*accent_rgb, 255), width=2)
        d.rectangle([24, 28, 40, 36], fill=(80, 235, 255, 255))
    elif style == "quantum":
        d.ellipse([12, 12, 52, 52], outline=(*accent_rgb, 255), width=3)
        d.ellipse([20, 20, 44, 44], fill=(*accent_rgb, 255))
        d.ellipse([26, 26, 38, 38], fill=(235, 252, 255, 255))
    elif style == "hazard":
        for y in range(64):
            for x in range(64):
                diag = ((x + y) // 8) % 2
                if x < 10 or x >= 54 or y < 10 or y >= 54:
                    c = noise_grain(rng, (226, 182, 42) if diag == 0 else (26, 28, 32), 7)
                    px[x, y] = (*c, 255)
    elif style == "glass":
        im = Image.new("RGBA", (64, 64), (24, 42, 52, 92))
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 63, 63], outline=(42, 48, 56, 255), width=5)
        d.rectangle([5, 5, 58, 58], outline=(92, 224, 248, 185), width=1)
        d.line([(12, 18), (24, 10)], fill=(180, 240, 255, 110), width=2)
        d.line([(42, 52), (54, 42)], fill=(180, 240, 255, 90), width=2)
    elif style == "pylon":
        d.rectangle([24, 4, 40, 60], fill=(*accent_rgb, 255))
        d.rectangle([28, 4, 36, 60], fill=(215, 252, 255, 255))
    elif style == "pod":
        d.rectangle([8, 12, 56, 52], fill=(20, 32, 46, 255), outline=(*accent_rgb, 255), width=2)
        d.rectangle([14, 18, 50, 46], fill=(54, 168, 210, 255))
        d.rectangle([18, 22, 46, 34], fill=(160, 240, 255, 255))
    elif style == "holomap":
        d.rectangle([8, 8, 56, 56], fill=(8, 20, 30, 255), outline=(*accent_rgb, 255), width=2)
        for k in range(14, 52, 8):
            d.line([(k, 10), (k, 54)], fill=(42, 168, 210, 255), width=1)
            d.line([(10, k), (54, k)], fill=(42, 168, 210, 255), width=1)
        d.ellipse([24, 24, 40, 40], outline=(110, 255, 210, 255), width=2)
        d.rectangle([30, 30, 34, 34], fill=(240, 255, 255, 255))
    elif style == "fluorescent":
        d.rectangle([6, 20, 58, 44], fill=(228, 248, 255, 255), outline=(110, 220, 255, 255), width=2)
    elif style == "amber":
        d.rectangle([10, 10, 54, 54], fill=(250, 178, 58, 255), outline=(72, 56, 36, 255), width=3)
        d.rectangle([18, 18, 46, 46], fill=(255, 228, 140, 255))
        for k in (18, 32, 46):
            d.line([(k, 10), (k, 54)], fill=(42, 36, 30, 255), width=2)
    elif style == "hydroponic":
        d.rectangle([8, 8, 56, 56], fill=(18, 46, 36, 255), outline=(*accent_rgb, 255), width=2)
        for sx, sy in [(18, 20), (30, 16), (44, 24), (22, 38), (36, 40), (46, 44)]:
            d.ellipse([sx - 5, sy - 5, sx + 5, sy + 5], fill=(64, 232, 152, 255))
            d.ellipse([sx - 2, sy - 2, sx + 2, sy + 2], fill=(165, 255, 215, 255))
    elif style == "console":
        d.rectangle([8, 8, 56, 36], fill=(10, 24, 34, 255), outline=(*accent_rgb, 255), width=2)
        for ry in (14, 20, 26, 30):
            w = rng.randint(18, 40)
            d.rectangle([12, ry, 12 + w, ry + 2], fill=(*accent_rgb, 255))
        d.rectangle([10, 42, 54, 54], fill=(28, 32, 38, 255))
        for kx in range(14, 50, 6):
            d.rectangle([kx, 45, kx + 3, 50], fill=(224, 186, 86, 255))
    elif style == "rack":
        d.rectangle([12, 6, 52, 58], fill=(26, 30, 38, 255), outline=(*accent_rgb, 255), width=2)
        d.rectangle([28, 10, 36, 54], fill=(*trim_rgb, 255))
        d.rectangle([16, 18, 48, 24], fill=(*trim_rgb, 255))
    elif style == "weapon_mount":
        for gx in range(12, 54, 8):
            for gy in range(12, 54, 8):
                d.rectangle([gx, gy, gx + 2, gy + 2], fill=(14, 16, 20, 255))
        d.rectangle([10, 26, 54, 30], fill=(*accent_rgb, 255))
        d.rectangle([10, 42, 54, 46], fill=(*trim_rgb, 255))
    return im


def gen_jackhammer_icon(path: Path, body_rgb, trim_rgb, glow_rgb, tier: int):
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # T-handle grip at top-right (handheld diagonal tool orientation!)
    d.line([(40, 12), (54, 26)], fill=(*trim_rgb, 255), width=6)
    d.line([(42, 14), (52, 24)], fill=(26, 28, 34, 255), width=2)
    # Heavy pneumatic/graviton chassis diagonal body
    for off in range(-6, 7):
        col = body_rgb if abs(off) < 5 else trim_rgb
        d.line([(20 + off, 40 + off), (44 + off, 16 + off)], fill=(*col, 255), width=2)
    # Glowing energy coils along barrel (more coils on higher tiers!)
    for c in range(tier):
        t = 0.25 + c * 0.14
        cx = int(20 + (42 - 20) * t)
        cy = int(40 + (18 - 40) * t)
        d.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill=(*glow_rgb, 255))
        d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=(245, 255, 255, 255))
    # Heavy chisel / plasma drill bit at bottom-left!
    d.polygon([(8, 56), (18, 38), (26, 46)], fill=(*trim_rgb, 255))
    d.polygon([(8, 56), (16, 42), (22, 48)], fill=(*glow_rgb, 255))
    d.line([(9, 55), (17, 47)], fill=(250, 255, 255, 255), width=2)
    im.save(path)


def write_dir_blockstate(bid: str):
    bs = {
        "variants": {
            "facing=north": {"model": f"palimpsest:block/{bid}"},
            "facing=east":  {"model": f"palimpsest:block/{bid}", "y": 90},
            "facing=south": {"model": f"palimpsest:block/{bid}", "y": 180},
            "facing=west":  {"model": f"palimpsest:block/{bid}", "y": 270},
        }
    }
    (BLOCKSTATES / f"{bid}.json").write_text(json.dumps(bs, indent=2) + "\n", encoding="utf-8")


def box_elem(f, t, tex="#all", uv_full=True):
    face = {"texture": tex}
    if uv_full:
        face["uv"] = [0, 0, 16, 16]
    return {
        "from": f, "to": t,
        "faces": {side: dict(face) for side in ("north", "south", "east", "west", "up", "down")}
    }


def write_3d_block_model(bid: str, elements, extra_tex=None, render_type=None):
    tex = {"all": f"palimpsest:block/{bid}", "particle": f"palimpsest:block/{bid}"}
    if extra_tex:
        tex.update(extra_tex)
    m = {"parent": "minecraft:block/block", "textures": tex, "elements": elements}
    if render_type:
        m["render_type"] = render_type
    (MOD_BLOCK / f"{bid}.json").write_text(json.dumps(m, indent=2) + "\n", encoding="utf-8")
    (MOD_ITEM / f"{bid}.json").write_text(json.dumps({"parent": f"palimpsest:block/{bid}"}, indent=2) + "\n", encoding="utf-8")


def write_self_loot(bid: str):
    lt = {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": f"palimpsest:{bid}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    }
    (LOOT_BLOCKS / f"{bid}.json").write_text(json.dumps(lt, indent=2) + "\n", encoding="utf-8")


def write_recipe(rid: str, category: str, pattern, key, out_id: str, count=1):
    obj = {
        "type": "minecraft:crafting_shaped",
        "category": category,
        "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()},
        "result": {"id": out_id, "count": count}
    }
    (RECIPES / f"{rid}.json").write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def main():
    # ------------------------------------------------------------------
    # 1. 5 PROGRESSIVE JACKHAMMER ICONS, ITEM MODELS & EVOLUTION RECIPES
    # ------------------------------------------------------------------
    jackhammers = [
        ("scrap_jackhammer",     (72, 76, 84),  (124, 128, 136), (236, 178, 68),  1),
        ("hydraulic_jackhammer", (118, 92, 48), (196, 158, 72),  (255, 206, 86),  2),
        ("plasma_jackhammer",    (42, 54, 68),  (88, 118, 146),  (72, 232, 255),  3),
        ("sonic_breaker_drill",  (56, 42, 74),  (118, 86, 154),  (198, 112, 255), 4),
        ("graviton_excavator",   (24, 24, 30),  (204, 168, 86),  (92, 255, 198),  5),
    ]
    for jid, b, tr, gl, tier in jackhammers:
        gen_jackhammer_icon(TEX_ITEM / f"{jid}.png", b, tr, gl, tier)
        (MOD_ITEM / f"{jid}.json").write_text(json.dumps({
            "parent": "minecraft:item/handheld",
            "textures": {"layer0": f"palimpsest:item/{jid}"}
        }, indent=2) + "\n", encoding="utf-8")

    # Evolutionary 3x3 Crafting Recipes (from Tier 1 early-game -> Tier 5 endgame!)
    write_recipe("scrap_jackhammer", "equipment",
                 ["SS ", " S ", " S "],
                 {"S": "palimpsest:structural_scrap"},
                 "palimpsest:scrap_jackhammer")
    write_recipe("hydraulic_jackhammer", "equipment",
                 [" B ", "BJB", " C "],
                 {"B": "palimpsest:brass_alloy", "J": "palimpsest:scrap_jackhammer", "C": "palimpsest:energy_cell"},
                 "palimpsest:hydraulic_jackhammer")
    write_recipe("plasma_jackhammer", "equipment",
                 [" D ", "DJD", " C "],
                 {"D": "palimpsest:data_conductor", "J": "palimpsest:hydraulic_jackhammer", "C": "palimpsest:energy_cell"},
                 "palimpsest:plasma_jackhammer")
    write_recipe("sonic_breaker_drill", "equipment",
                 [" T ", "QJQ", " T "],
                 {"T": "palimpsest:mat_tectonic_slate", "Q": "palimpsest:quantum_core", "J": "palimpsest:plasma_jackhammer"},
                 "palimpsest:sonic_breaker_drill")
    write_recipe("graviton_excavator", "equipment",
                 [" H ", "QJQ", " H "],
                 {"H": "palimpsest:mat_horizon_matter", "Q": "palimpsest:quantum_core", "J": "palimpsest:sonic_breaker_drill"},
                 "palimpsest:graviton_excavator")

    # ------------------------------------------------------------------
    # 2. 5 VARIED TECH STORAGE CHESTS (TEXTURES + 5 DISTINCT 3D MODELS!)
    # ------------------------------------------------------------------
    glow_cyan = lambda x, y, rgba: 210 if (rgba[2] > 190 and rgba[1] > 160) else 0
    glow_amber = lambda x, y, rgba: 190 if (rgba[0] > 210 and rgba[1] > 150 and rgba[2] < 130) else 0
    glow_bright = lambda x, y, rgba: 230 if (rgba[0] + rgba[1] + rgba[2] > 520) else 0

    block_tex_specs = [
        # 5 Storage Chests
        ("scrap_supply_crate",    1301, (64, 68, 74),  (98, 102, 108), (196, 146, 58), "crate",        glow_amber),
        ("brass_lockbox",         1302, (88, 68, 38),  (184, 144, 64), (242, 198, 86), "brass",        glow_amber),
        ("steel_storage_locker",  1303, (46, 52, 60),  (82, 90, 102),  (82, 234, 255), "locker",       glow_cyan),
        ("toha_cargo_vault",      1304, (54, 58, 66),  (92, 98, 108),  (228, 182, 54), "toha",         glow_cyan),
        ("quantum_archive_chest", 1305, (20, 26, 36),  (58, 72, 94),   (86, 242, 255), "quantum",      glow_cyan),
        # 13 Base Building & Decor Blocks
        ("safe_zone_pylon",       1306, (34, 40, 48),  (68, 76, 88),   (84, 244, 255), "pylon",        glow_cyan),
        ("base_sleeping_pod",     1307, (38, 44, 52),  (78, 86, 98),   (86, 232, 255), "pod",          glow_cyan),
        ("holo_map_table",        1308, (28, 34, 42),  (66, 76, 90),   (82, 240, 255), "holomap",      glow_cyan),
        ("fluorescent_tube_lamp", 1309, (48, 52, 58),  (82, 88, 96),   (220, 248, 255),"fluorescent",  glow_bright),
        ("amber_beacon_lamp",     1310, (44, 40, 36),  (86, 74, 54),   (255, 190, 68), "amber",        glow_amber),
        ("reinforced_glass_pane", 1311, (26, 40, 50),  (52, 60, 70),   (92, 224, 248), "glass",        glow_cyan),
        ("steel_work_desk",       1312, (42, 46, 54),  (78, 84, 94),   (82, 232, 255), "console",      glow_cyan),
        ("industrial_chair",      1313, (46, 50, 58),  (84, 88, 98),   (198, 162, 82), "panel",        None),
        ("armor_display_rack",    1314, (36, 40, 48),  (84, 90, 102),  (84, 238, 255), "rack",         glow_cyan),
        ("weapon_wall_mount",     1315, (38, 42, 50),  (74, 80, 90),   (232, 176, 62), "weapon_mount", glow_amber),
        ("hydroponic_planter",    1316, (38, 44, 50),  (72, 82, 92),   (78, 236, 160), "hydroponic",   glow_cyan),
        ("server_monitor_console",1317, (28, 34, 44),  (64, 74, 88),   (82, 236, 255), "console",      glow_cyan),
        ("hazard_floor_tile",     1318, (48, 52, 58),  (72, 76, 84),   (226, 182, 42), "hazard",       None),
    ]

    all_new_blocks = []
    for bid, seed, base, trim, acc, style, em_fn in block_tex_specs:
        all_new_blocks.append(bid)
        im = make_metal_panel(seed, base, trim, acc, style)
        p = TEX_BLOCK / f"{bid}.png"
        im.save(p)
        write_labpbr(p, emissive_fn=em_fn, metal_val=190 if style == "glass" else 225, rough_val=60 if style == "glass" else 125)
        write_dir_blockstate(bid)
        write_self_loot(bid)

    # Distinct 3D Block Models for all 5 Storage Chests
    write_3d_block_model("scrap_supply_crate", [
        box_elem([1, 0, 1], [15, 9, 15]),
        box_elem([0.5, 9, 0.5], [15.5, 11, 15.5]),
        box_elem([6, 7, 0], [10, 10, 1]),
    ])
    write_3d_block_model("brass_lockbox", [
        box_elem([0.5, 0, 2], [15.5, 9, 14]),
        box_elem([0.5, 9, 2], [15.5, 12, 14]),
        box_elem([6.5, 7, 1], [9.5, 11, 2]),
        box_elem([4, 12, 7], [12, 13, 9]),
    ])
    write_3d_block_model("steel_storage_locker", [
        box_elem([1, 0, 2], [15, 16, 14]),
        box_elem([2, 1, 1.5], [14, 15, 2]),
        box_elem([11, 7, 1], [13, 11, 1.5]),
    ])
    write_3d_block_model("toha_cargo_vault", [
        box_elem([0, 0, 0], [16, 13, 16]),
        box_elem([1, 13, 1], [15, 15, 15]),
        box_elem([0, 13, 0], [3, 15.5, 3]),
        box_elem([13, 13, 0], [16, 15.5, 3]),
        box_elem([0, 13, 13], [3, 15.5, 16]),
        box_elem([13, 13, 13], [16, 15.5, 16]),
    ])
    write_3d_block_model("quantum_archive_chest", [
        box_elem([1, 0, 1], [15, 4, 15]),
        box_elem([2, 4, 2], [4, 13, 4]),
        box_elem([12, 4, 2], [14, 13, 4]),
        box_elem([2, 4, 12], [4, 13, 14]),
        box_elem([12, 4, 12], [14, 13, 14]),
        box_elem([4.5, 5, 4.5], [11.5, 12, 11.5]),
        box_elem([1, 13, 1], [15, 15, 15]),
    ])

    # Distinct 3D Block Models for all 13 Base & Decor Blocks
    write_3d_block_model("safe_zone_pylon", [
        box_elem([3, 0, 3], [13, 3, 13]),
        box_elem([6, 3, 6], [10, 13, 10]),
        box_elem([5, 13, 5], [11, 16, 11]),
    ])
    write_3d_block_model("base_sleeping_pod", [
        box_elem([1, 0, 1], [15, 5, 15]),
        box_elem([2, 5, 2], [14, 11, 14]),
        box_elem([1, 5, 1], [3, 12, 15]),
        box_elem([13, 5, 1], [15, 12, 15]),
    ])
    write_3d_block_model("holo_map_table", [
        box_elem([4, 0, 4], [12, 8, 12]),
        box_elem([1, 8, 1], [15, 11, 15]),
        box_elem([4.5, 12, 4.5], [11.5, 15.5, 11.5]),
    ])
    write_3d_block_model("fluorescent_tube_lamp", [
        box_elem([1, 13, 5], [15, 16, 11]),
        box_elem([2, 11.5, 6], [14, 13, 10]),
    ])
    write_3d_block_model("amber_beacon_lamp", [
        box_elem([4, 2, 4], [12, 5, 12]),
        box_elem([5, 5, 5], [11, 12, 11]),
        box_elem([4, 12, 4], [12, 14, 12]),
    ])
    write_3d_block_model("reinforced_glass_pane", [
        box_elem([0, 0, 0], [16, 16, 16]),
    ], render_type="translucent")
    write_3d_block_model("steel_work_desk", [
        box_elem([0, 0, 2], [2, 11, 4]),
        box_elem([14, 0, 2], [16, 11, 4]),
        box_elem([0, 0, 12], [2, 11, 14]),
        box_elem([14, 0, 12], [16, 11, 14]),
        box_elem([0, 11, 1], [16, 13, 15]),
        box_elem([3, 13, 11], [13, 16, 14]),
    ])
    write_3d_block_model("industrial_chair", [
        box_elem([4, 0, 4], [12, 2, 12]),
        box_elem([6.5, 2, 6.5], [9.5, 7, 9.5]),
        box_elem([3, 7, 3], [13, 9, 13]),
        box_elem([3, 9, 11], [13, 15, 13]),
    ])
    write_3d_block_model("armor_display_rack", [
        box_elem([2, 0, 3], [14, 2, 13]),
        box_elem([7, 2, 7], [9, 16, 9]),
        box_elem([3, 11, 6.5], [13, 13, 9.5]),
        box_elem([5, 14, 6.5], [11, 16, 9.5]),
    ])
    write_3d_block_model("weapon_wall_mount", [
        box_elem([1, 2, 13], [15, 14, 16]),
        box_elem([3, 5, 10.5], [5, 7, 13]),
        box_elem([11, 5, 10.5], [13, 7, 13]),
        box_elem([3, 10, 10.5], [5, 12, 13]),
        box_elem([11, 10, 10.5], [13, 12, 13]),
    ])
    write_3d_block_model("hydroponic_planter", [
        box_elem([1, 0, 1], [15, 7, 15]),
        box_elem([1, 7, 1], [2.5, 13, 2.5]),
        box_elem([13.5, 7, 1], [15, 13, 2.5]),
        box_elem([1, 7, 13.5], [2.5, 13, 15]),
        box_elem([13.5, 7, 13.5], [15, 13, 15]),
        box_elem([1, 12, 1], [15, 13.5, 15]),
    ])
    write_3d_block_model("server_monitor_console", [
        box_elem([1, 0, 3], [15, 9, 14]),
        box_elem([1, 9, 2], [15, 11, 14]),
        box_elem([2, 11, 9], [14, 16, 13]),
    ])
    write_3d_block_model("hazard_floor_tile", [
        box_elem([0, 0, 0], [16, 16, 16]),
    ])

    # ------------------------------------------------------------------
    # 3. 18 CATEGORIZED 3x3 RECIPES FOR CHESTS & BASE DECOR (ALL AUTO-FILL!)
    # ------------------------------------------------------------------
    # 5 Progressive Storage Chests
    write_recipe("scrap_supply_crate", "redstone",
                 ["SSS", "S S", "SSS"],
                 {"S": "palimpsest:structural_scrap"},
                 "palimpsest:scrap_supply_crate")
    write_recipe("brass_lockbox", "redstone",
                 [" B ", "BCB", " B "],
                 {"B": "palimpsest:brass_alloy", "C": "palimpsest:scrap_supply_crate"},
                 "palimpsest:brass_lockbox")
    write_recipe("steel_storage_locker", "redstone",
                 ["SDS", "SLS", "SDS"],
                 {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "L": "palimpsest:brass_lockbox"},
                 "palimpsest:steel_storage_locker")
    write_recipe("toha_cargo_vault", "redstone",
                 ["BEB", "BVB", "BEB"],
                 {"B": "palimpsest:brass_alloy", "E": "palimpsest:energy_cell", "V": "palimpsest:steel_storage_locker"},
                 "palimpsest:toha_cargo_vault")
    write_recipe("quantum_archive_chest", "redstone",
                 ["DQD", "QVQ", "DQD"],
                 {"D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core", "V": "palimpsest:toha_cargo_vault"},
                 "palimpsest:quantum_archive_chest")

    # 13 Functional & Decorative Base Blocks
    write_recipe("safe_zone_pylon", "redstone",
                 [" D ", " S ", "SBS"],
                 {"D": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"},
                 "palimpsest:safe_zone_pylon", count=4)
    write_recipe("base_sleeping_pod", "redstone",
                 ["SDS", "SES", "BBB"],
                 {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "E": "palimpsest:energy_cell", "B": "palimpsest:brass_alloy"},
                 "palimpsest:base_sleeping_pod")
    write_recipe("holo_map_table", "redstone",
                 ["DDD", "BEB", "SSS"],
                 {"D": "palimpsest:data_conductor", "B": "palimpsest:brass_alloy", "E": "palimpsest:energy_cell", "S": "palimpsest:structural_scrap"},
                 "palimpsest:holo_map_table")
    write_recipe("fluorescent_tube_lamp", "building",
                 ["SES", "DDD"],
                 {"S": "palimpsest:structural_scrap", "E": "palimpsest:energy_cell", "D": "palimpsest:data_conductor"},
                 "palimpsest:fluorescent_tube_lamp", count=6)
    write_recipe("amber_beacon_lamp", "building",
                 [" B ", "BEB", " B "],
                 {"B": "palimpsest:brass_alloy", "E": "palimpsest:energy_cell"},
                 "palimpsest:amber_beacon_lamp", count=4)
    write_recipe("reinforced_glass_pane", "building",
                 ["SDS", "D D", "SDS"],
                 {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor"},
                 "palimpsest:reinforced_glass_pane", count=8)
    write_recipe("steel_work_desk", "building",
                 ["SSS", "S S", "B B"],
                 {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"},
                 "palimpsest:steel_work_desk", count=2)
    write_recipe("industrial_chair", "building",
                 ["S  ", "SSS", "B B"],
                 {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"},
                 "palimpsest:industrial_chair", count=2)
    write_recipe("armor_display_rack", "building",
                 [" S ", "SDS", "BBB"],
                 {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "B": "palimpsest:brass_alloy"},
                 "palimpsest:armor_display_rack")
    write_recipe("weapon_wall_mount", "building",
                 ["SBS", "S S"],
                 {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"},
                 "palimpsest:weapon_wall_mount", count=2)
    write_recipe("hydroponic_planter", "redstone",
                 ["SES", "AAA", "SSS"],
                 {"S": "palimpsest:structural_scrap", "E": "palimpsest:energy_cell", "A": "palimpsest:purified_algae"},
                 "palimpsest:hydroponic_planter")
    write_recipe("server_monitor_console", "building",
                 ["DDD", "SES", "SBS"],
                 {"D": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap", "E": "palimpsest:energy_cell", "B": "palimpsest:brass_alloy"},
                 "palimpsest:server_monitor_console")
    write_recipe("hazard_floor_tile", "building",
                 ["BSB", "SBS", "BSB"],
                 {"B": "palimpsest:brass_alloy", "S": "palimpsest:structural_scrap"},
                 "palimpsest:hazard_floor_tile", count=8)

    # ------------------------------------------------------------------
    # 4. PICKAXE MINEABLE TAG UPDATE
    # ------------------------------------------------------------------
    pick_path = MC_TAGS / "pickaxe.json"
    pick_data = json.loads(pick_path.read_text(encoding="utf-8"))
    vals = set(pick_data.get("values", []))
    for bid in all_new_blocks:
        vals.add(f"palimpsest:{bid}")
    pick_data["values"] = sorted(vals)
    pick_path.write_text(json.dumps(pick_data, indent=2) + "\n", encoding="utf-8")

    # ------------------------------------------------------------------
    # 5. PT-BR & EN-US TRANSLATIONS
    # ------------------------------------------------------------------
    pt_add = {
        "item.palimpsest.scrap_jackhammer": "Britadeira Pneumática Mk-I (Sucata)",
        "item.palimpsest.hydraulic_jackhammer": "Britadeira Hidráulica Mk-II (Latão)",
        "item.palimpsest.plasma_jackhammer": "Perfuratriz de Arco de Plasma Mk-III",
        "item.palimpsest.sonic_breaker_drill": "Rompedor Sônico Tectônico Mk-IV",
        "item.palimpsest.graviton_excavator": "Escavadora Gravitacional Mk-V",
        "block.palimpsest.scrap_supply_crate": "Caixa de Suprimentos de Sucata (18 Slots)",
        "block.palimpsest.brass_lockbox": "Cofre Hidráulico de Latão (27 Slots)",
        "block.palimpsest.steel_storage_locker": "Armário Vertical de Aço (36 Slots)",
        "block.palimpsest.toha_cargo_vault": "Cofre de Carga Toha Heavy (45 Slots)",
        "block.palimpsest.quantum_archive_chest": "Câmara Quântica de Armazenamento (54 Slots)",
        "block.palimpsest.safe_zone_pylon": "Poste Demarcador de Zona Segura",
        "block.palimpsest.base_sleeping_pod": "Cápsula de Estase (Respawn de Base)",
        "block.palimpsest.holo_map_table": "Mesa de Mapa Holográfico 3D",
        "block.palimpsest.fluorescent_tube_lamp": "Luminária Tubular Industrial",
        "block.palimpsest.amber_beacon_lamp": "Farol Âmbar de Base",
        "block.palimpsest.reinforced_glass_pane": "Vidro Blindado Panorâmico",
        "block.palimpsest.steel_work_desk": "Escrivaninha Técnica de Aço",
        "block.palimpsest.industrial_chair": "Cadeira Industrial Articulada",
        "block.palimpsest.armor_display_rack": "Suporte Iluminado de Exotraje",
        "block.palimpsest.weapon_wall_mount": "Painel Tático de Armas",
        "block.palimpsest.hydroponic_planter": "Cultivador Hidropônico UV",
        "block.palimpsest.server_monitor_console": "Console de Monitoramento de Base",
        "block.palimpsest.hazard_floor_tile": "Piso de Segurança Industrial",
    }
    en_add = {
        "item.palimpsest.scrap_jackhammer": "Pneumatic Scrap Jackhammer Mk-I",
        "item.palimpsest.hydraulic_jackhammer": "Pressurized Hydraulic Jackhammer Mk-II",
        "item.palimpsest.plasma_jackhammer": "Plasma Arc Jackhammer Mk-III",
        "item.palimpsest.sonic_breaker_drill": "Tectonic Sonic Breaker Mk-IV",
        "item.palimpsest.graviton_excavator": "Graviton Excavator Mk-V",
        "block.palimpsest.scrap_supply_crate": "Scrap Supply Crate (18 Slots)",
        "block.palimpsest.brass_lockbox": "Hydraulic Brass Lockbox (27 Slots)",
        "block.palimpsest.steel_storage_locker": "Vertical Steel Storage Locker (36 Slots)",
        "block.palimpsest.toha_cargo_vault": "Toha Heavy Cargo Vault (45 Slots)",
        "block.palimpsest.quantum_archive_chest": "Quantum Archive Chamber (54 Slots)",
        "block.palimpsest.safe_zone_pylon": "Safe Zone Perimeter Pylon",
        "block.palimpsest.base_sleeping_pod": "Stasis Sleeping Pod (Base Respawn)",
        "block.palimpsest.holo_map_table": "3D Holographic Map Table",
        "block.palimpsest.fluorescent_tube_lamp": "Industrial Fluorescent Tube Lamp",
        "block.palimpsest.amber_beacon_lamp": "Amber Bulkhead Beacon Lamp",
        "block.palimpsest.reinforced_glass_pane": "Armored Panoramic Glass",
        "block.palimpsest.steel_work_desk": "Steel Engineering Work Desk",
        "block.palimpsest.industrial_chair": "Articulated Industrial Chair",
        "block.palimpsest.armor_display_rack": "Illuminated Exosuit Display Rack",
        "block.palimpsest.weapon_wall_mount": "Tactical Weapon Wall Mount",
        "block.palimpsest.hydroponic_planter": "UV Hydroponic Planter",
        "block.palimpsest.server_monitor_console": "Base Telemetry Monitor Console",
        "block.palimpsest.hazard_floor_tile": "Industrial Hazard Floor Tile",
    }

    for fname, additions in (("pt_br.json", pt_add), ("en_us.json", en_add)):
        lp = ASSETS / "lang" / fname
        d = json.loads(lp.read_text(encoding="utf-8"))
        d.update(additions)
        lp.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    print(f"Generated v1.3.0 assets: 5 Jackhammers, 5 Storage Chests, 13 Base/Decor blocks, 23 recipes & PT-BR/EN-US lang!")


if __name__ == "__main__":
    main()
