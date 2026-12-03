#!/usr/bin/env python3
"""v1.2.0 Asset Generator: 64x64 HD PBR Block/Item Textures, Sculpted 3D Models, Blockstates,
Loot Tables, Pickaxe Tags, Recipes (incl. 2x2 Industrial Fabricator!), and PT-BR/EN-US Translations."""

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


def write_labpbr(png_path: Path, emissive_mask=None, metal_val=230, rough_val=135):
    """Generates matching LabPBR 1.3 _n.png (Sobel normal + height) and _s.png (smoothness, F0, porosity, emissive)."""
    im = Image.open(png_path).convert("RGBA")
    w, h = im.size
    px = im.load()

    lum = [[(px[x, y][0] * 0.299 + px[x, y][1] * 0.587 + px[x, y][2] * 0.114) / 255.0 for y in range(h)] for x in range(w)]

    norm = Image.new("RGBA", (w, h))
    spec = Image.new("RGBA", (w, h))
    npx = norm.load()
    spx = spec.load()

    for x in range(w):
        for y in range(h):
            xm = (x - 1) % w
            xp = (x + 1) % w
            ym = (y - 1) % h
            yp = (y + 1) % h
            dx = (lum[xp][y] - lum[xm][y]) * 2.4
            dy = (lum[x][yp] - lum[x][ym]) * 2.4
            nx, ny, nz = -dx, -dy, 1.0
            ln = math.sqrt(nx * nx + ny * ny + nz * nz)
            nx, ny = nx / ln, ny / ln
            height_a = clamp(180 + lum[x][y] * 70, 40, 255)
            npx[x, y] = (clamp((nx * 0.5 + 0.5) * 255), clamp((ny * 0.5 + 0.5) * 255), 255, height_a)

            em = 0
            if emissive_mask is not None:
                em = emissive_mask(x, y, px[x, y])
            smooth = clamp(255 - rough_val + int(lum[x][y] * 40), 40, 245)
            spx[x, y] = (smooth, metal_val if em == 0 else 60, 12, em if em > 0 else 255)

    base = png_path.stem
    norm.save(png_path.parent / f"{base}_n.png")
    spec.save(png_path.parent / f"{base}_s.png")


def gen_industrial_fabricator():
    # Top 64x64: Heavy bolted dark steel workbench with glowing cyan 3x3 crafting matrix!
    rng = random.Random(1201)
    top = Image.new("RGBA", (64, 64), (36, 40, 47, 255))
    tp = top.load()
    for x in range(64):
        for y in range(64):
            c = noise_grain(rng, (38, 43, 50), 6)
            if x < 4 or x >= 60 or y < 4 or y >= 60:
                c = noise_grain(rng, (62, 68, 76), 5)
            tp[x, y] = (*c, 255)
    d = ImageDraw.Draw(top)
    d.rectangle([5, 5, 58, 58], outline=(200, 169, 110, 255), width=2)
    # Glowing 3x3 Holographic Crafting Grid slots!
    for gx in range(3):
        for gy in range(3):
            x0, y0 = 10 + gx * 15, 10 + gy * 15
            d.rectangle([x0, y0, x0 + 12, y0 + 12], fill=(14, 24, 34, 255), outline=(88, 232, 255, 255), width=1)
            d.rectangle([x0 + 3, y0 + 3, x0 + 9, y0 + 9], fill=(22, 48, 64, 255))
    # Corner rivets
    for rx, ry in [(2, 2), (61, 2), (2, 61), (61, 61)]:
        d.rectangle([rx - 1, ry - 1, rx + 1, ry + 1], fill=(215, 185, 125, 255))
    p_top = TEX_BLOCK / "industrial_fabricator_top.png"
    top.save(p_top)
    write_labpbr(p_top, lambda x, y, c: 220 if (c[2] > 200 and c[1] > 180) else 0, metal_val=235, rough_val=110)

    # Side 64x64: Heavy industrial table skirt with tool bay & cyan indicator strip
    side = Image.new("RGBA", (64, 64), (32, 36, 42, 255))
    sp = side.load()
    for x in range(64):
        for y in range(64):
            c = noise_grain(rng, (34, 38, 45), 6)
            if y < 10:
                c = noise_grain(rng, (58, 63, 72), 5)
            sp[x, y] = (*c, 255)
    ds = ImageDraw.Draw(side)
    ds.rectangle([0, 9, 63, 12], fill=(200, 169, 110, 255))
    ds.rectangle([8, 18, 55, 48], fill=(18, 22, 28, 255), outline=(86, 94, 106, 255), width=2)
    ds.rectangle([12, 22, 51, 26], fill=(82, 230, 255, 255))
    for lx in range(14, 50, 8):
        ds.line([(lx, 30), (lx, 44)], fill=(120, 130, 142, 255), width=2)
    p_side = TEX_BLOCK / "industrial_fabricator_side.png"
    side.save(p_side)
    write_labpbr(p_side, lambda x, y, c: 210 if (c[2] > 200 and c[1] > 180) else 0, metal_val=230, rough_val=120)


def gen_portable_safe_dome():
    rng = random.Random(1202)
    im = Image.new("RGBA", (64, 64), (24, 30, 38, 255))
    px = im.load()
    for x in range(64):
        for y in range(64):
            c = noise_grain(rng, (28, 34, 43), 5)
            if x < 6 or x >= 58 or y < 6 or y >= 58:
                c = noise_grain(rng, (56, 62, 72), 5)
            px[x, y] = (*c, 255)
    d = ImageDraw.Draw(im)
    d.rectangle([6, 6, 57, 57], outline=(208, 174, 108, 255), width=2)
    d.ellipse([14, 14, 50, 50], fill=(16, 54, 72, 255), outline=(92, 238, 255, 255), width=3)
    d.ellipse([23, 23, 41, 41], fill=(130, 248, 255, 255))
    d.line([(32, 6), (32, 14)], fill=(92, 238, 255, 255), width=2)
    d.line([(32, 50), (32, 57)], fill=(92, 238, 255, 255), width=2)
    d.line([(6, 32), (14, 32)], fill=(92, 238, 255, 255), width=2)
    d.line([(50, 32), (57, 32)], fill=(92, 238, 255, 255), width=2)
    p = TEX_BLOCK / "portable_safe_dome.png"
    im.save(p)
    write_labpbr(p, lambda x, y, c: 240 if (c[2] > 210 and c[1] > 190) else 0, metal_val=238, rough_val=95)


def gen_cracked_catwalk_grate():
    rng = random.Random(1203)
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # Rusty iron frame & broken grated slats
    d.rectangle([0, 0, 63, 63], outline=(76, 64, 56, 255), width=5)
    for x in range(8, 56, 10):
        d.rectangle([x, 5, x + 3, 58], fill=noise_grain(rng, (68, 60, 54), 8) + (255,))
    for y in range(8, 56, 10):
        d.rectangle([5, y, 58, y + 3], fill=noise_grain(rng, (78, 62, 50), 8) + (255,))
    # Jagged fracture chasm slicing diagonally across the grate!
    for i in range(64):
        cx = i
        cy = clamp(i + int(math.sin(i * 0.25) * 6), 4, 59)
        d.rectangle([cx - 2, cy - 2, cx + 2, cy + 2], fill=(0, 0, 0, 0))
        # Orange rust fracture edges
        if cy + 3 < 63:
            d.point((cx, cy + 3), fill=(154, 78, 36, 255))
        if cy - 3 >= 0:
            d.point((cx, cy - 3), fill=(142, 68, 32, 255))
    p = TEX_BLOCK / "cracked_catwalk_grate.png"
    im.save(p)
    write_labpbr(p, None, metal_val=215, rough_val=175)


def gen_resource_vein(name, host_rgb, vein_rgb, glow_rgb, emissive=False, seed=1210):
    rng = random.Random(seed)
    im = Image.new("RGBA", (64, 64), (*host_rgb, 255))
    px = im.load()
    # Industrial concrete/steel host with seam joints
    for x in range(64):
        for y in range(64):
            c = noise_grain(rng, host_rgb, 8)
            if x % 32 == 0 or y % 32 == 0:
                c = tuple(clamp(v - 18) for v in c)
            px[x, y] = (*c, 255)
    d = ImageDraw.Draw(im)
    # Branching organic ore/conduit veins carved into the industrial block!
    for b in range(5):
        vx = rng.randint(6, 56)
        vy = rng.randint(6, 56)
        ang = rng.uniform(0, math.tau)
        for step in range(rng.randint(12, 24)):
            vx = clamp(vx + math.cos(ang) * 2.1, 3, 60)
            vy = clamp(vy + math.sin(ang) * 2.1, 3, 60)
            ang += rng.uniform(-0.55, 0.55)
            d.ellipse([vx - 3, vy - 3, vx + 3, vy + 3], fill=(*noise_grain(rng, vein_rgb, 14), 255))
            if step % 2 == 0:
                d.ellipse([vx - 1, vy - 1, vx + 1, vy + 1], fill=(*glow_rgb, 255))
    p = TEX_BLOCK / f"{name}.png"
    im.save(p)
    if emissive:
        def is_glow(x, y, c):
            dist = abs(c[0] - glow_rgb[0]) + abs(c[1] - glow_rgb[1]) + abs(c[2] - glow_rgb[2])
            return 235 if dist < 65 else 0
        write_labpbr(p, is_glow, metal_val=232, rough_val=130)
    else:
        write_labpbr(p, None, metal_val=228, rough_val=145)


def gen_signal_locator_item():
    rng = random.Random(1250)
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # Sleek handheld cyber-brutalist parabolic radar scanner
    d.rounded_rectangle([18, 22, 46, 58], radius=6, fill=(38, 44, 52, 255), outline=(200, 169, 110, 255), width=2)
    d.rectangle([24, 30, 40, 44], fill=(12, 28, 38, 255), outline=(88, 234, 255, 255), width=2)
    # Sonar rings on screen
    d.ellipse([28, 33, 36, 41], outline=(88, 234, 255, 255), width=1)
    d.point((32, 37), fill=(255, 220, 110, 255))
    # Dual glowing antenna prongs on top
    d.rectangle([22, 6, 26, 22], fill=(72, 78, 88, 255))
    d.rectangle([38, 10, 42, 22], fill=(72, 78, 88, 255))
    d.ellipse([21, 3, 27, 9], fill=(92, 240, 255, 255))
    d.ellipse([37, 7, 43, 13], fill=(248, 200, 102, 255))
    d.rectangle([25, 48, 39, 53], fill=(64, 70, 80, 255))
    TEX_ITEM.mkdir(parents=True, exist_ok=True)
    im.save(TEX_ITEM / "signal_locator.png")


def write_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def gen_models_and_blockstates():
    # 1. industrial_fabricator (Sculpted 3D workbench with glowing holographic top grid!)
    write_json(MOD_BLOCK / "industrial_fabricator.json", {
        "parent": "minecraft:block/block",
        "textures": {
            "top": "palimpsest:block/industrial_fabricator_top",
            "side": "palimpsest:block/industrial_fabricator_side",
            "steel": "palimpsest:block/dark_structural_steel",
            "particle": "palimpsest:block/industrial_fabricator_top"
        },
        "elements": [
            # 4 Heavy industrial legs
            {"from": [0, 0, 0], "to": [3, 11, 3], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [13, 0, 0], "to": [16, 11, 3], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [0, 0, 13], "to": [3, 11, 16], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [13, 0, 13], "to": [16, 11, 16], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}},
            # Lower salvage shelf
            {"from": [2, 3, 2], "to": [14, 5, 14], "faces": {f: {"texture": "#side"} for f in ("north", "south", "east", "west", "up", "down")}},
            # Armored tabletop
            {"from": [0, 11, 0], "to": [16, 15, 16], "faces": {
                "up": {"texture": "#top", "neoforge_data": {"block_light": 14, "sky_light": 14}},
                "down": {"texture": "#steel"},
                "north": {"texture": "#side"}, "south": {"texture": "#side"},
                "east": {"texture": "#side"}, "west": {"texture": "#side"}
            }}
        ]
    })
    write_json(BLOCKSTATES / "industrial_fabricator.json", {"variants": {"": {"model": "palimpsest:block/industrial_fabricator"}}})
    write_json(MOD_ITEM / "industrial_fabricator.json", {"parent": "palimpsest:block/industrial_fabricator"})

    # 2. portable_safe_dome (3D tripod holographic emitter with floating glowing crystal core!)
    write_json(MOD_BLOCK / "portable_safe_dome.json", {
        "parent": "minecraft:block/block",
        "textures": {
            "core": "palimpsest:block/portable_safe_dome",
            "steel": "palimpsest:block/dark_structural_steel",
            "particle": "palimpsest:block/portable_safe_dome"
        },
        "elements": [
            {"from": [2, 0, 2], "to": [14, 3, 14], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [4, 3, 4], "to": [12, 7, 12], "faces": {f: {"texture": "#core"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [5, 7, 5], "to": [11, 14, 11], "neoforge_data": {"block_light": 15, "sky_light": 15},
             "faces": {f: {"texture": "#core"} for f in ("north", "south", "east", "west", "up", "down")}},
            {"from": [3, 14, 3], "to": [13, 16, 13], "faces": {f: {"texture": "#steel"} for f in ("north", "south", "east", "west", "up", "down")}}
        ]
    })
    write_json(BLOCKSTATES / "portable_safe_dome.json", {"variants": {"": {"model": "palimpsest:block/portable_safe_dome"}}})
    write_json(MOD_ITEM / "portable_safe_dome.json", {"parent": "palimpsest:block/portable_safe_dome"})

    # 3. cracked_catwalk_grate (normal & stressed 3D steel deck)
    write_json(MOD_BLOCK / "cracked_catwalk_grate.json", {
        "parent": "minecraft:block/cube_all",
        "render_type": "minecraft:cutout",
        "textures": {"all": "palimpsest:block/cracked_catwalk_grate"}
    })
    write_json(BLOCKSTATES / "cracked_catwalk_grate.json", {
        "variants": {
            "stressed=false": {"model": "palimpsest:block/cracked_catwalk_grate"},
            "stressed=true": {"model": "palimpsest:block/cracked_catwalk_grate", "y": 90}
        }
    })
    write_json(MOD_ITEM / "cracked_catwalk_grate.json", {"parent": "palimpsest:block/cracked_catwalk_grate"})

    # 4. 4 Mineable Resource Veins (cube_all + full HD LabPBR textures)
    for vname in ("salvage_alloy_vein", "energized_conduit_vein", "pressurized_brass_vein", "quantum_crystal_vein"):
        write_json(MOD_BLOCK / f"{vname}.json", {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"palimpsest:block/{vname}"}
        })
        write_json(BLOCKSTATES / f"{vname}.json", {"variants": {"": {"model": f"palimpsest:block/{vname}"}}})
        write_json(MOD_ITEM / f"{vname}.json", {"parent": f"palimpsest:block/{vname}"})

    # 5. signal_locator 3D handheld item model
    write_json(MOD_ITEM / "signal_locator.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "palimpsest:item/signal_locator"}
    })


def gen_loot_tables():
    def self_drop(block_id):
        write_json(LOOT_BLOCKS / f"{block_id}.json", {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "entries": [{"type": "minecraft:item", "name": f"palimpsest:{block_id}"}],
                "conditions": [{"condition": "minecraft:survives_explosion"}]
            }]
        })

    def vein_drop(block_id, main_item, min_c, max_c, bonus_item=None, bonus_chance=0.0):
        pools = [{
            "rolls": 1.0,
            "entries": [{
                "type": "minecraft:item",
                "name": f"palimpsest:{main_item}",
                "functions": [
                    {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": min_c, "max": max_c}},
                    {"function": "minecraft:explosion_decay"}
                ]
            }]
        }]
        if bonus_item:
            pools.append({
                "rolls": 1.0,
                "entries": [{"type": "minecraft:item", "name": f"palimpsest:{bonus_item}"}],
                "conditions": [{"condition": "minecraft:random_chance", "chance": bonus_chance}]
            })
        write_json(LOOT_BLOCKS / f"{block_id}.json", {"type": "minecraft:block", "pools": pools})

    self_drop("industrial_fabricator")
    self_drop("portable_safe_dome")
    self_drop("cracked_catwalk_grate")
    vein_drop("salvage_alloy_vein", "structural_scrap", 2.0, 4.0)
    vein_drop("energized_conduit_vein", "data_conductor", 2.0, 3.0, "energy_cell", 0.28)
    vein_drop("pressurized_brass_vein", "brass_alloy", 2.0, 4.0)
    vein_drop("quantum_crystal_vein", "quantum_core", 1.0, 2.0, "memory_shard", 0.45)


def gen_recipes():
    # 1. 2x2 inventory-craftable Industrial Fabricator (4x Structural Scrap -> instant 3x3 crafting table!)
    write_json(RECIPES / "industrial_fabricator.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SS", "SS"],
        "key": {"S": {"item": "palimpsest:structural_scrap"}},
        "result": {"id": "palimpsest:industrial_fabricator", "count": 1}
    })
    # 2. Portable Holographic Safe Zone Dome Generator (3x3)
    write_json(RECIPES / "portable_safe_dome.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["CDC", "DQD", "SSS"],
        "key": {
            "C": {"item": "palimpsest:energy_cell"},
            "D": {"item": "palimpsest:data_conductor"},
            "Q": {"item": "palimpsest:quantum_core"},
            "S": {"item": "palimpsest:structural_scrap"}
        },
        "result": {"id": "palimpsest:portable_safe_dome", "count": 1}
    })
    # 3. Signal Locator (2x2 shapeless -> craftable anywhere!)
    write_json(RECIPES / "signal_locator.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [
            {"item": "palimpsest:data_conductor"},
            {"item": "palimpsest:data_conductor"},
            {"item": "palimpsest:energy_cell"},
            {"item": "palimpsest:structural_scrap"}
        ],
        "result": {"id": "palimpsest:signal_locator", "count": 1}
    })


def update_pickaxe_tag():
    tag_path = MC_TAGS / "pickaxe.json"
    if tag_path.exists():
        data = json.loads(tag_path.read_text(encoding="utf-8"))
    else:
        data = {"replace": False, "values": []}
    vals = data.setdefault("values", [])
    for b in (
        "palimpsest:industrial_fabricator",
        "palimpsest:portable_safe_dome",
        "palimpsest:cracked_catwalk_grate",
        "palimpsest:salvage_alloy_vein",
        "palimpsest:energized_conduit_vein",
        "palimpsest:pressurized_brass_vein",
        "palimpsest:quantum_crystal_vein",
    ):
        if b not in vals:
            vals.append(b)
    write_json(tag_path, data)


def update_translations():
    pt_add = {
        "block.palimpsest.industrial_fabricator": "Bancada de Fabricação Industrial (3×3)",
        "block.palimpsest.portable_safe_dome": "Gerador de Domo Seguro Portátil",
        "block.palimpsest.cracked_catwalk_grate": "Grade de Passarela Rachada",
        "block.palimpsest.salvage_alloy_vein": "Veio de Liga Estrutural",
        "block.palimpsest.energized_conduit_vein": "Veio de Condutor Energizado",
        "block.palimpsest.pressurized_brass_vein": "Veio de Latão Pressurizado",
        "block.palimpsest.quantum_crystal_vein": "Veio de Cristal Quântico",
        "item.palimpsest.signal_locator": "Localizador de Sinal da Megaestrutura"
    }
    en_add = {
        "block.palimpsest.industrial_fabricator": "Industrial Fabrication Workbench (3×3)",
        "block.palimpsest.portable_safe_dome": "Portable Holographic Safe Dome",
        "block.palimpsest.cracked_catwalk_grate": "Cracked Catwalk Grate",
        "block.palimpsest.salvage_alloy_vein": "Structural Alloy Vein",
        "block.palimpsest.energized_conduit_vein": "Energized Conduit Vein",
        "block.palimpsest.pressurized_brass_vein": "Pressurized Brass Vein",
        "block.palimpsest.quantum_crystal_vein": "Quantum Crystal Vein",
        "item.palimpsest.signal_locator": "Megastructure Signal Locator"
    }
    for fname, adds in (("pt_br.json", pt_add), ("en_us.json", en_add)):
        p = ASSETS / "lang" / fname
        d = json.loads(p.read_text(encoding="utf-8"))
        d.update(adds)
        write_json(p, d)


if __name__ == "__main__":
    gen_industrial_fabricator()
    gen_portable_safe_dome()
    gen_cracked_catwalk_grate()
    gen_resource_vein("salvage_alloy_vein", (66, 70, 76), (118, 126, 136), (168, 178, 190), emissive=False, seed=1211)
    gen_resource_vein("energized_conduit_vein", (56, 62, 68), (38, 148, 178), (96, 242, 255), emissive=True, seed=1212)
    gen_resource_vein("pressurized_brass_vein", (60, 56, 52), (176, 136, 64), (242, 204, 114), emissive=True, seed=1213)
    gen_resource_vein("quantum_crystal_vein", (36, 34, 44), (156, 74, 212), (244, 196, 255), emissive=True, seed=1214)
    gen_signal_locator_item()
    gen_models_and_blockstates()
    gen_loot_tables()
    gen_recipes()
    update_pickaxe_tag()
    update_translations()
    print("v1.2.0 assets, 64x64 HD LabPBR textures, 3D models, loot tables, recipes & lang updated cleanly!")
