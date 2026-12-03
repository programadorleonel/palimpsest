#!/usr/bin/env python3
"""
PALIMPSEST v1.1.2 Lead Technical Artist Visual Pipeline:
  1. Upgrades ALL 238 base block textures (including all 10 animated strips frame-by-frame!)
     to crisp 64x64 HD with unified cyber-brutalist color grading, procedural concrete aggregate,
     brushed metal grain, expansion joints, rivets, dry rust/soot, and crisp cutout alpha.
  2. Generates 4 weighted contextual 64x64 variants (_v0.._v3) + weighted blockstates for
     18 core structural Megastructure blocks (zero grid repetition!).
  3. Generates full Continuity/OptiFine CTM (47-tile method=ctm for 8 flagship wall/glass blocks +
     2x2 method=repeat monumental megapanels for 3 deck/hull blocks!).
  4. Upgrades 26 flat machinery/pipe/beam/console/vent/light/grate/glass blocks into true
     multi-element 3D Blockbench JSON models with isolated NeoForge fullbright emissive details
     and clean cutout_mipped / translucent render_types.
  5. Replaces ALL 83 flat minecraft:block/cross flora models with 6 bespoke sculpted 3D
     biomechanical/organic plant geometries (ZERO flat cross plants left!).
  6. Adds tintindex=0 to shared brutalist structural blocks + matching stairs/slabs/walls
     for unified dynamic PalimpsestBlockColors biome atmospheric integration!
"""

import json
import math
import random
from pathlib import Path
from PIL import Image, ImageDraw, ImageEnhance

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest"
TEX_DIR = ASSETS / "textures" / "block"
BS_DIR = ASSETS / "blockstates"
M_BLK = ASSETS / "models" / "block"
M_ITM = ASSETS / "models" / "item"
CTM_DIR = ASSETS / "optifine" / "ctm"

def wjson(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(round(v))))

def hash2(x, y, seed):
    n = (x * 374761393 + y * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0

def value_noise(x, y, scale, seed):
    fx = x / scale
    fy = y / scale
    ix = int(math.floor(fx))
    iy = int(math.floor(fy))
    tx = fx - ix
    ty = fy - iy
    tx = tx * tx * (3.0 - 2.0 * tx)
    ty = ty * ty * (3.0 - 2.0 * ty)
    v00 = hash2(ix, iy, seed)
    v10 = hash2(ix + 1, iy, seed)
    v01 = hash2(ix, iy + 1, seed)
    v11 = hash2(ix + 1, iy + 1, seed)
    a = v00 + (v10 - v00) * tx
    b = v01 + (v11 - v01) * tx
    return a + (b - a) * ty

def classify_tex(stem: str):
    n = stem.lower()
    if any(k in n for k in ("window", "glass", "barrier", "membrane")):
        return "glass"
    if any(k in n for k in ("flower", "lily", "orchid", "lotus", "kelp", "grass", "bell", "fern",
                            "seaweed", "reed", "shroom", "thorn", "vine", "ivy", "moss", "clover",
                            "blossom", "plant", "anemone", "sprout", "mushroom", "fungus", "algae",
                            "coral", "root", "tendril", "spore", "bud", "stalk", "frond", "leaf",
                            "bloom", "bulb", "bush", "cluster", "tuft", "herb", "creeper", "weed",
                            "briar", "lichen", "mold", "thistle", "poppy", "tulip", "rose", "polyp",
                            "mycelium", "nightshade", "shoot")):
        return "flora"
    if any(k in n for k in ("holo", "glitch", "strobe", "strip_light", "conduit", "beacon",
                            "light_slit", "floodlight", "brazier", "lamp", "fluorescent",
                            "reactor", "furnace", "capacitor", "starlight", "molten", "cyst",
                            "zero_g", "download_crystal", "anomaly_pad", "terminal", "altar", "server")):
        return "tech_emissive"
    if any(k in n for k in ("water", "coolant", "oil")):
        return "fluid"
    if any(k in n for k in ("marble", "alabaster", "frieze", "mosaic", "statue", "inscription")):
        return "marble"
    if any(k in n for k in ("steel", "metal", "pipe", "brass", "copper", "gear", "boiler", "grate",
                            "catwalk", "alloy", "machinery", "door", "elevator", "galvanized",
                            "megadeck", "vent", "console", "crate", "valve", "cable", "beam",
                            "piston", "duct", "hull", "hatch", "bulkhead", "turbine", "ironwork", "fin", "builder")):
        return "metal"
    return "concrete"

# =============================================================================
# 1. UPGRADE ALL 238 BASE BLOCK TEXTURES TO 64x64 HD (WITH ANIMATED STRIPS!)
# =============================================================================
def enhance_frame_64(frame32: Image.Image, stem: str, frame_idx: int) -> Image.Image:
    mat = classify_tex(stem)
    seed = (hash(stem) ^ (frame_idx * 9176)) & 0x7FFFFFFF

    if mat == "flora":
        # Crisp botanical upscaling with clean cutout alpha (zero hazy dark edges!)
        up = frame32.resize((64, 64), Image.Resampling.BICUBIC)
        px = up.load()
        for y in range(64):
            for x in range(64):
                r, g, b, a = px[x, y]
                if a < 115:
                    px[x, y] = (0, 0, 0, 0)
                else:
                    n = (value_noise(x, y, 4.0, seed) - 0.5) * 20.0
                    # Highlight luminous cores on glowing flora
                    lum = 0.299 * r + 0.587 * g + 0.114 * b
                    boost = 1.08 if lum > 155 else 1.0
                    px[x, y] = (clamp(r * boost + n), clamp(g * boost + n), clamp(b * boost + n), 255)
        return up

    up = frame32.resize((64, 64), Image.Resampling.LANCZOS)
    px = up.load()

    if mat == "glass":
        for y in range(64):
            for x in range(64):
                r, g, b, a = px[x, y]
                if a > 210:
                    # Solid frame bevel & brushed metallic grain
                    n = (value_noise(x, y, 3.0, seed) - 0.5) * 16.0
                    px[x, y] = (clamp(r + n), clamp(g + n), clamp(b + n), 255)
                elif a > 12:
                    # Clean translucent glass with subtle diagonal specular streak
                    streak = 18 if ((x + y) % 29 in (0, 1)) else 0
                    px[x, y] = (clamp(r + streak), clamp(g + streak), clamp(b + streak), clamp(a, 78, 148))
        return up

    if mat == "fluid":
        for y in range(64):
            for x in range(64):
                r, g, b, a = px[x, y]
                ripple = math.sin((x * 0.25) + (y * 0.18) + frame_idx * 0.9) * 8.0
                n = (value_noise(x, y, 6.0, seed) - 0.5) * 12.0
                px[x, y] = (clamp(r + ripple + n), clamp(g + ripple + n), clamp(b + ripple + n), a)
        return up

    # Unified cyber-brutalist color discipline + high-frequency 64px surface synthesis!
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            if a < 110:
                px[x, y] = (0, 0, 0, 0)
                continue

            lum = 0.299 * r + 0.587 * g + 0.114 * b
            sat = (max(r, g, b) - min(r, g, b)) / 255.0
            is_emissive_px = (mat == "tech_emissive" and (lum > 152 or (sat > 0.42 and lum > 95)))

            if is_emissive_px:
                # Preserve vibrant high-contrast emissive focal points (cyan/amber/crimson/sterile white!)
                px[x, y] = (clamp(r * 1.07), clamp(g * 1.07), clamp(b * 1.07), 255)
                continue

            if mat == "concrete":
                # 2-octave concrete aggregate + subtle formwork expansion joints & soot weathering
                n1 = (value_noise(x, y, 8.0, seed) - 0.5) * 18.0
                n2 = (value_noise(x, y, 2.2, seed + 17) - 0.5) * 14.0
                seam = 0.0
                if x in (0, 63) or y in (0, 63):
                    seam = -22.0
                elif x == 1 or y == 1:
                    seam = +9.0
                elif x == 32 or y == 32:
                    seam = -10.0
                elif x == 33 or y == 33:
                    seam = +5.0
                # Tie-rod concrete formwork holes at quad corners
                if (x in (8, 9, 54, 55)) and (y in (8, 9, 54, 55)):
                    seam -= 26.0
                # Subtle cool cyber-brutalist desaturation (12%)
                nr = r * 0.88 + lum * 0.12 + n1 + n2 + seam
                ng = g * 0.88 + lum * 0.12 + n1 + n2 + seam
                nb = b * 0.88 + lum * 0.12 + n1 + n2 + seam + 1.5
                px[x, y] = (clamp(nr), clamp(ng), clamp(nb), 255)

            elif mat == "metal" or mat == "tech_emissive":
                # Anisotropic brushed metal micro-grain + crisp panel bevels + corner bolts!
                brush = (value_noise(x * 0.35, y * 1.6, 2.0, seed + 31) - 0.5) * 14.0
                micro = (value_noise(x, y, 3.0, seed + 59) - 0.5) * 8.0
                bevel = 0.0
                if x in (0, 63) or y in (0, 63):
                    bevel = -26.0
                elif x == 1 or y == 1:
                    bevel = +16.0
                elif x == 62 or y == 62:
                    bevel = -12.0
                # Corner hex-rivets
                if (x in (4, 5, 58, 59)) and (y in (4, 5, 58, 59)):
                    bevel = +18.0 if (x in (4, 58) and y in (4, 58)) else -16.0
                px[x, y] = (clamp(r + brush + micro + bevel),
                            clamp(g + brush + micro + bevel),
                            clamp(b + brush + micro + bevel + 1.0), 255)

            elif mat == "marble":
                # Delicate 64px mineral marble veins + subtle polished tile edge
                vein_w = math.sin(x * 0.16 + value_noise(x, y, 10.0, seed) * 5.0)
                vein = -14.0 if abs(vein_w) < 0.12 else 0.0
                n = (value_noise(x, y, 5.0, seed + 9) - 0.5) * 8.0
                edge = -14.0 if (x in (0, 63) or y in (0, 63)) else (6.0 if (x == 1 or y == 1) else 0.0)
                px[x, y] = (clamp(r + vein + n + edge),
                            clamp(g + vein + n + edge),
                            clamp(b + vein + n + edge), 255)
    return up

def upgrade_all_block_textures_to_64():
    upgraded = 0
    for p in sorted(TEX_DIR.glob("*.png")):
        stem = p.stem
        if stem.endswith("_n") or stem.endswith("_s"):
            continue
        # Skip generated contextual variants from previous runs (regenerated cleanly in step 2)
        if stem.endswith(("_v1", "_v2", "_v3")):
            continue
        im = Image.open(p).convert("RGBA")
        w, h = im.size
        if w >= 64:
            # Already 64x64 HD — keep idempotent!
            continue
        if h > w and h % w == 0:
            # Animated vertical sprite strip: upgrade EVERY frame cleanly!
            n_frames = h // w
            out = Image.new("RGBA", (64, 64 * n_frames))
            for f in range(n_frames):
                sub = im.crop((0, f * w, w, (f + 1) * w))
                out.paste(enhance_frame_64(sub, stem, f), (0, f * 64))
            out.save(p)
        else:
            out = enhance_frame_64(im, stem, 0)
            out.save(p)
        upgraded += 1
    print(f"Step 1: Upgraded {upgraded} base block textures (including animated strips) to 64x64 HD!")

# =============================================================================
# 2. WEIGHTED CONTEXTUAL VARIANTS (_v1, _v2, _v3) + TINTABLE ARCHITECTURAL BLOCKS
# =============================================================================
WEIGHTED_BLOCKS = [
    "industrial_concrete", "aged_concrete", "ribbed_concrete", "stained_concrete",
    "fractured_concrete", "reinforced_concrete_slab_block", "dark_structural_steel",
    "bolted_steel_plate", "riveted_hull", "galvanized_deck", "megadeck_panel",
    "monolith_core_stone", "classical_marble", "cracked_marble_tile", "soot_brick",
    "tectonic_basalt_steel", "infected_concrete", "abyssal_obsidian_alloy"
]

TINTED_BLOCKS = {
    "industrial_concrete", "aged_concrete", "dark_structural_steel", "corroded_metal",
    "rusted_grate", "reinforced_concrete_slab_block", "ribbed_concrete", "stained_concrete",
    "fractured_concrete", "bolted_steel_plate", "riveted_hull", "galvanized_deck",
    "catwalk_mesh", "megadeck_panel", "monolith_core_stone"
}

def make_cube_model(tex_ref: str, tinted: bool):
    if not tinted:
        return {"parent": "minecraft:block/cube_all", "textures": {"all": tex_ref}}
    faces = {d: {"texture": "#all", "cullface": d, "tintindex": 0}
             for d in ("down", "up", "north", "south", "west", "east")}
    return {
        "parent": "minecraft:block/block",
        "textures": {"all": tex_ref, "particle": tex_ref},
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]
    }

def generate_contextual_variants():
    for bid in WEIGHTED_BLOCKS:
        base_path = TEX_DIR / f"{bid}.png"
        if not base_path.exists():
            continue
        base_im = Image.open(base_path).convert("RGBA")
        rng = random.Random(hash(bid) & 0xFFFFFFFF)

        # v1: Hairline structural cracks, dry rust streaks & industrial grime
        v1 = base_im.copy()
        dr1 = ImageDraw.Draw(v1)
        cx, cy = rng.randint(10, 24), rng.randint(6, 18)
        for _ in range(28):
            nx = clamp(cx + rng.randint(-2, 3), 2, 61)
            ny = clamp(cy + rng.randint(0, 3), 2, 61)
            dr1.line([(cx, cy), (nx, ny)], fill=(18, 20, 24, 255), width=1)
            dr1.point((clamp(nx + 1, 0, 63), ny), fill=(125, 128, 132, 255))
            cx, cy = nx, ny
        # Subtle soot/rust drip at top edge
        for dx in range(6, 58, 9):
            drip_h = rng.randint(5, 16)
            for dy in range(2, drip_h):
                r, g, b, a = v1.getpixel((dx, dy))
                v1.putpixel((dx, dy), (clamp(r * 0.84 + 10), clamp(g * 0.80 + 4), clamp(b * 0.78), a))
        v1.save(TEX_DIR / f"{bid}_v1.png")

        # v2: Bolted recessed maintenance service hatch plate
        v2 = base_im.copy()
        dr2 = ImageDraw.Draw(v2)
        dr2.rectangle([12, 12, 51, 51], outline=(16, 18, 22, 255), width=2)
        dr2.rectangle([14, 14, 49, 49], outline=(118, 122, 128, 255), width=1)
        for rx, ry in [(16, 16), (46, 16), (16, 46), (46, 46)]:
            dr2.rectangle([rx, ry, rx + 2, ry + 2], fill=(30, 34, 38, 255))
            dr2.point((rx, ry), fill=(150, 156, 164, 255))
        dr2.rectangle([42, 29, 46, 35], fill=(22, 24, 28, 255)) # Recessed latch handle
        v2.save(TEX_DIR / f"{bid}_v2.png")

        # v3: Embedded conduit seam & brutalist industrial stencil marks
        v3 = base_im.copy()
        dr3 = ImageDraw.Draw(v3)
        dr3.rectangle([0, 26, 63, 37], outline=(20, 22, 26, 255), width=2)
        dr3.line([(0, 28), (63, 28)], fill=(116, 122, 128, 255))
        dr3.line([(0, 31), (63, 31)], fill=(28, 32, 36, 255))
        dr3.line([(0, 32), (63, 32)], fill=(28, 32, 36, 255))
        # Subtle industrial alignment notches
        for sx in (10, 20, 44, 54):
            dr3.rectangle([sx, 14, sx + 4, 16], fill=(168, 152, 108, 255))
        v3.save(TEX_DIR / f"{bid}_v3.png")

        tinted = bid in TINTED_BLOCKS
        wjson(M_BLK / f"{bid}.json", make_cube_model(f"palimpsest:block/{bid}", tinted))
        wjson(M_BLK / f"{bid}_v1.json", make_cube_model(f"palimpsest:block/{bid}_v1", tinted))
        wjson(M_BLK / f"{bid}_v2.json", make_cube_model(f"palimpsest:block/{bid}_v2", tinted))
        wjson(M_BLK / f"{bid}_v3.json", make_cube_model(f"palimpsest:block/{bid}_v3", tinted))

        # Weighted Contextual Blockstate (breaks ALL repetition natively in Vanilla/Sodium/Iris!)
        wjson(BS_DIR / f"{bid}.json", {
            "variants": {
                "": [
                    {"model": f"palimpsest:block/{bid}",    "weight": 46},
                    {"model": f"palimpsest:block/{bid}",    "weight": 12, "y": 90},
                    {"model": f"palimpsest:block/{bid}_v1", "weight": 20},
                    {"model": f"palimpsest:block/{bid}_v1", "weight": 8,  "y": 180},
                    {"model": f"palimpsest:block/{bid}_v2", "weight": 14},
                    {"model": f"palimpsest:block/{bid}_v3", "weight": 12},
                ]
            }
        })

    # Ensure corroded_metal (non-weighted tinted block) also has tintindex=0
    wjson(M_BLK / "corroded_metal.json", make_cube_model("palimpsest:block/corroded_metal", True))

    # Upgrade tinted architectural Stairs, Slabs & Walls to share exact tintindex=0 biome tint!
    tinted_arch = [
        ("brutalist_concrete", "industrial_concrete", True),
        ("dark_steel",         "dark_structural_steel", True),
        ("monolith_slate",     "monolith_core_stone", False),
    ]
    for prefix, tex, has_wall in tinted_arch:
        tref = f"palimpsest:block/{tex}"
        tfaces = lambda: {d: {"texture": "#all", "tintindex": 0} for d in ("down", "up", "north", "south", "west", "east")}
        # Slab bottom & top with tintindex=0
        wjson(M_BLK / f"{prefix}_slab.json", {
            "parent": "minecraft:block/block",
            "textures": {"all": tref, "particle": tref},
            "elements": [{"from": [0, 0, 0], "to": [16, 8, 16], "faces": tfaces()}]
        })
        wjson(M_BLK / f"{prefix}_slab_top.json", {
            "parent": "minecraft:block/block",
            "textures": {"all": tref, "particle": tref},
            "elements": [{"from": [0, 8, 0], "to": [16, 16, 16], "faces": tfaces()}]
        })
        # Stairs straight, inner, outer with tintindex=0
        wjson(M_BLK / f"{prefix}_stairs.json", {
            "parent": "minecraft:block/block",
            "textures": {"all": tref, "particle": tref},
            "elements": [
                {"from": [0, 0, 0], "to": [16, 8, 16], "faces": tfaces()},
                {"from": [8, 8, 0], "to": [16, 16, 16], "faces": tfaces()},
            ]
        })
        wjson(M_BLK / f"{prefix}_stairs_inner.json", {
            "parent": "minecraft:block/block",
            "textures": {"all": tref, "particle": tref},
            "elements": [
                {"from": [0, 0, 0], "to": [16, 8, 16], "faces": tfaces()},
                {"from": [8, 8, 0], "to": [16, 16, 16], "faces": tfaces()},
                {"from": [0, 8, 8], "to": [8, 16, 16], "faces": tfaces()},
            ]
        })
        wjson(M_BLK / f"{prefix}_stairs_outer.json", {
            "parent": "minecraft:block/block",
            "textures": {"all": tref, "particle": tref},
            "elements": [
                {"from": [0, 0, 0], "to": [16, 8, 16], "faces": tfaces()},
                {"from": [8, 8, 8], "to": [16, 16, 16], "faces": tfaces()},
            ]
        })
        if has_wall:
            wjson(M_BLK / f"{prefix}_wall_post.json", {
                "parent": "minecraft:block/block",
                "textures": {"all": tref, "particle": tref},
                "elements": [{"from": [4, 0, 4], "to": [12, 16, 12], "faces": tfaces()}]
            })
            wjson(M_BLK / f"{prefix}_wall_side.json", {
                "parent": "minecraft:block/block",
                "textures": {"all": tref, "particle": tref},
                "elements": [{"from": [5, 0, 0], "to": [11, 14, 8], "faces": tfaces()}]
            })
            wjson(M_BLK / f"{prefix}_wall_side_tall.json", {
                "parent": "minecraft:block/block",
                "textures": {"all": tref, "particle": tref},
                "elements": [{"from": [5, 0, 0], "to": [11, 16, 8], "faces": tfaces()}]
            })
            wjson(M_BLK / f"{prefix}_wall_inventory.json", {
                "parent": "minecraft:block/block",
                "textures": {"all": tref, "particle": tref},
                "elements": [
                    {"from": [4, 0, 4], "to": [12, 16, 12], "faces": tfaces()},
                    {"from": [0, 0, 5], "to": [16, 13, 11], "faces": tfaces()},
                ]
            })
    print(f"Step 2: Generated 4 weighted contextual 64x64 variants for {len(WEIGHTED_BLOCKS)} structural blocks + unified tinted stairs/slabs/walls!")

# =============================================================================
# 3. CONTINUITY / OPTIFINE CTM CONNECTED TEXTURES (47-TILE CTM + 2x2 REPEAT!)
# =============================================================================
# Standard OptiFine / Continuity 47-tile connectivity table (top, right, bottom, left, tl, tr, br, bl)
# True means connected to neighbor on that edge/corner -> dissolve border on that side!
CTM_47_MAP = [
    # 0..11
    (0,0,0,0, 0,0,0,0), (0,1,0,0, 0,0,0,0), (0,1,0,1, 0,0,0,0), (0,0,0,1, 0,0,0,0),
    (0,1,1,0, 0,0,0,0), (0,0,1,1, 0,0,0,0), (0,1,1,1, 0,0,0,0), (0,1,1,0, 0,0,1,0),
    (0,1,1,1, 0,0,1,0), (0,1,1,1, 0,0,0,1), (0,0,1,1, 0,0,0,1), (0,1,1,1, 0,0,1,1),
    # 12..23
    (0,0,1,0, 0,0,0,0), (0,1,1,0, 0,0,1,0), (0,1,1,1, 0,0,1,1), (0,0,1,1, 0,0,0,1),
    (1,1,0,0, 0,0,0,0), (1,0,0,1, 0,0,0,0), (1,1,0,1, 0,0,0,0), (1,1,1,0, 0,0,0,0),
    (1,1,1,0, 0,1,0,0), (1,1,1,0, 0,0,1,0), (1,1,1,0, 0,1,1,0), (1,0,1,1, 0,0,0,0),
    # 24..35
    (1,0,1,0, 0,0,0,0), (1,1,1,0, 0,1,1,0), (1,1,1,1, 1,1,1,1), (1,0,1,1, 1,0,0,1),
    (1,0,1,1, 1,0,0,0), (1,0,1,1, 0,0,0,1), (1,1,0,1, 0,1,0,0), (1,1,0,1, 1,0,0,0),
    (1,1,1,1, 0,0,0,0), (1,1,1,1, 1,0,0,0), (1,1,1,1, 0,1,0,0), (1,1,1,1, 0,0,1,0),
    # 36..46
    (1,0,0,0, 0,0,0,0), (1,1,0,0, 0,1,0,0), (1,1,0,1, 1,1,0,0), (1,0,0,1, 1,0,0,0),
    (1,1,1,1, 0,0,0,1), (1,1,1,1, 1,1,0,0), (1,1,1,1, 0,1,1,0), (1,1,1,1, 0,0,1,1),
    (1,1,1,1, 1,0,0,1), (1,1,1,1, 1,0,1,0), (1,1,1,1, 0,1,0,1),
]

CTM_47_BLOCKS = [
    ("industrial_concrete",   (26, 28, 32, 255), (122, 128, 134, 255)),
    ("dark_structural_steel", (16, 18, 22, 255), (96, 104, 114, 255)),
    ("bolted_steel_plate",    (18, 20, 24, 255), (112, 118, 126, 255)),
    ("megadeck_panel",        (24, 26, 30, 255), (138, 144, 152, 255)),
    ("reinforced_glass_block",(38, 46, 56, 255), (126, 174, 198, 255)),
    ("holo_safe_barrier",     (36, 182, 224, 235), (146, 246, 255, 255)),
    ("classical_marble",      (92, 86, 76, 255), (222, 214, 196, 255)),
    ("monolith_core_stone",   (20, 22, 26, 255), (98, 102, 108, 255)),
]

CTM_REPEAT_BLOCKS = ["aged_concrete", "galvanized_deck", "abyssal_obsidian_alloy"]

def generate_ctm_connected_textures():
    for bid, dark_rim, hi_rim in CTM_47_BLOCKS:
        src = Image.open(TEX_DIR / f"{bid}.png").convert("RGBA")
        # Build clean borderless interior canvas by cloning inner pixels to outer 4px rim
        interior = src.copy()
        for i in range(4):
            interior.paste(src.crop((4, 4, 60, 5)), (4, i))
            interior.paste(src.crop((4, 59, 60, 60)), (4, 60 + i))
        for i in range(4):
            interior.paste(interior.crop((4, 0, 5, 64)), (i, 0))
            interior.paste(interior.crop((59, 0, 60, 64)), (60 + i, 0))

        out_dir = CTM_DIR / bid
        out_dir.mkdir(parents=True, exist_ok=True)
        for idx, (ct, cr, cb, cl, tl, tr, br, bl) in enumerate(CTM_47_MAP):
            tile = interior.copy()
            dr = ImageDraw.Draw(tile)
            # Draw bold industrial frame border ONLY on unconnected outer edges!
            if not ct:
                dr.rectangle([0, 0, 63, 2], fill=dark_rim)
                dr.line([(2, 3), (61, 3)], fill=hi_rim)
            if not cb:
                dr.rectangle([0, 61, 63, 63], fill=dark_rim)
            if not cl:
                dr.rectangle([0, 0, 2, 63], fill=dark_rim)
                dr.line([(3, 2), (3, 61)], fill=hi_rim)
            if not cr:
                dr.rectangle([61, 0, 63, 63], fill=dark_rim)
            # Draw crisp corner gusset bolts where two adjacent sides connect but diagonal does not
            if ct and cl and not tl:
                dr.rectangle([0, 0, 4, 4], fill=dark_rim)
                dr.point((3, 3), fill=hi_rim)
            if ct and cr and not tr:
                dr.rectangle([59, 0, 63, 4], fill=dark_rim)
                dr.point((60, 3), fill=hi_rim)
            if cb and cr and not br:
                dr.rectangle([59, 59, 63, 63], fill=dark_rim)
                dr.point((60, 60), fill=hi_rim)
            if cb and cl and not bl:
                dr.rectangle([0, 59, 4, 63], fill=dark_rim)
                dr.point((3, 60), fill=hi_rim)
            tile.save(out_dir / f"{idx}.png")

        (out_dir / f"{bid}.properties").write_text(
            f"matchBlocks=palimpsest:{bid}\nmethod=ctm\ntiles=0-46\nconnect=block\n",
            encoding="utf-8"
        )

    # 2x2 Monumental Repeat Megapanels (4 interlocking 64x64 tiles = 128x128 continuous architectural bay!)
    for bid in CTM_REPEAT_BLOCKS:
        src = Image.open(TEX_DIR / f"{bid}.png").convert("RGBA")
        out_dir = CTM_DIR / bid
        out_dir.mkdir(parents=True, exist_ok=True)
        for ty in range(2):
            for tx in range(2):
                tile = src.copy()
                dr = ImageDraw.Draw(tile)
                # Outer megapanel seam on perimeter of the 2x2 quad
                if ty == 0:
                    dr.rectangle([0, 0, 63, 2], fill=(20, 22, 26, 255))
                    dr.line([(0, 3), (63, 3)], fill=(122, 128, 134, 255))
                if ty == 1:
                    dr.rectangle([0, 61, 63, 63], fill=(20, 22, 26, 255))
                if tx == 0:
                    dr.rectangle([0, 0, 2, 63], fill=(20, 22, 26, 255))
                if tx == 1:
                    dr.rectangle([61, 0, 63, 63], fill=(20, 22, 26, 255))
                tile.save(out_dir / f"{ty * 2 + tx}.png")
        (out_dir / f"{bid}.properties").write_text(
            f"matchBlocks=palimpsest:{bid}\nmethod=repeat\nwidth=2\nheight=2\ntiles=0-3\n",
            encoding="utf-8"
        )
    print(f"Step 3: Generated Continuity/OptiFine CTM packs for {len(CTM_47_BLOCKS)} 47-tile blocks + {len(CTM_REPEAT_BLOCKS)} 2x2 megapanels!")

# =============================================================================
# 4. DEEP 3D SCULPTED MACHINERY, PROPS, BEAMS, PIPES, GRATES & ISOLATED EMISSIVES
# =============================================================================
def f_all(tk="#tex", tint=False):
    out = {}
    for d in ("north", "south", "east", "west", "up", "down"):
        entry = {"texture": tk}
        if tint:
            entry["tintindex"] = 0
        out[d] = entry
    return out

def elem(fr, to, tk="#tex", emissive=False, rot=None, tint=False):
    e = {"from": fr, "to": to, "faces": f_all(tk, tint=tint)}
    if emissive:
        e["shade"] = False
        e["neoforge_data"] = {"block_light": 15, "sky_light": 15}
    if rot:
        e["rotation"] = rot
    return e

def upgrade_3d_industrial_models():
    steel = "palimpsest:block/dark_structural_steel"
    bolted = "palimpsest:block/bolted_steel_plate"
    cyan = "palimpsest:block/cyan_strip_light"
    amber = "palimpsest:block/amber_warning_light"
    red = "palimpsest:block/red_alert_strobe"

    # 1. Structural I-Beam Girder (dark_alloy_beam)
    wjson(M_BLK / "dark_alloy_beam.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/dark_alloy_beam", "particle": "palimpsest:block/dark_alloy_beam"},
        "elements": [
            elem([0, 0, 0],   [16, 3, 16]),  # Bottom flange
            elem([0, 13, 0],  [16, 16, 16]), # Top flange
            elem([5.5, 3, 0], [10.5, 13, 16]), # Central web
            elem([0, 3, 5.5], [16, 13, 10.5]), # Cross web for seamless vertical & horizontal joints
        ]
    })

    # 2. Server Racks (server_rack_active with isolated fullbright LED strips + server_rack_dead)
    for bid, active in [("server_rack_active", True), ("server_rack_dead", False)]:
        elems = [
            elem([0, 0, 0],   [16, 2, 16], "#frame"),
            elem([0, 14, 0],  [16, 16, 16], "#frame"),
            elem([0, 2, 0],   [2, 14, 16], "#frame"),
            elem([14, 2, 0],  [16, 14, 16], "#frame"),
            elem([2, 2, 2],   [14, 14, 14], "#tex"), # Recessed server bay core
            # 3 protruding 3D server blade cartridges
            elem([2.5, 3, 1],   [13.5, 5.2, 15], "#tex"),
            elem([2.5, 6.8, 1], [13.5, 9.0, 15], "#tex"),
            elem([2.5, 10.6, 1],[13.5, 12.8, 15], "#tex"),
        ]
        if active:
            elems += [
                elem([3.5, 4.0, 0.5],  [6.5, 4.6, 15.5], "#led", emissive=True),
                elem([9.5, 7.8, 0.5],  [12.5, 8.4, 15.5], "#led", emissive=True),
                elem([3.5, 11.4, 0.5], [8.5, 12.0, 15.5], "#led", emissive=True),
            ]
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": steel, "led": cyan, "particle": f"palimpsest:block/{bid}"},
            "elements": elems
        })

    # 3. Maintenance Console (3D angled terminal desk + recessed fullbright monitor!)
    wjson(M_BLK / "maintenance_console.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/maintenance_console", "frame": steel, "led": cyan, "particle": "palimpsest:block/maintenance_console"},
        "elements": [
            elem([1, 0, 1], [15, 2, 15], "#frame"),
            elem([2, 2, 3], [14, 9, 14], "#frame"),
            elem([1, 8, 1], [15, 10.5, 14], "#tex"),
            elem([2, 10, 7], [14, 15.5, 13], "#tex", rot={"origin": [8, 10, 10], "axis": "x", "angle": -22.5}),
            elem([3.5, 11.2, 6.6], [12.5, 14.3, 7.1], "#led", emissive=True, rot={"origin": [8, 10, 10], "axis": "x", "angle": -22.5}),
        ]
    })

    # 4. Capacitor Bank & Transformer Coil (exposed 3D coils + fullbright glowing core!)
    for bid, led_tex in [("capacitor_bank", cyan), ("transformer_coil", amber)]:
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": steel, "led": led_tex, "particle": f"palimpsest:block/{bid}"},
            "elements": [
                elem([0, 0, 0], [16, 2.5, 16], "#frame"),
                elem([0, 13.5, 0], [16, 16, 16], "#frame"),
                # 4 armored corner struts
                elem([0.5, 2.5, 0.5], [3, 13.5, 3], "#frame"),
                elem([13, 2.5, 0.5], [15.5, 13.5, 3], "#frame"),
                elem([0.5, 2.5, 13], [3, 13.5, 15.5], "#frame"),
                elem([13, 2.5, 13], [15.5, 13.5, 15.5], "#frame"),
                # Central glowing coil column + 3 heavy flange rings
                elem([5, 2.5, 5], [11, 13.5, 11], "#led", emissive=True),
                elem([3.5, 4.2, 3.5], [12.5, 5.8, 12.5], "#tex"),
                elem([3.5, 7.2, 3.5], [12.5, 8.8, 12.5], "#tex"),
                elem([3.5, 10.2, 3.5], [12.5, 11.8, 12.5], "#tex"),
            ]
        })

    # 5. Vents, Turbines & Cooling Fins (recessed 3D industrial louvers & fins!)
    for bid in ("heavy_vent_grille", "cooling_fin_block", "intake_turbine_block"):
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:cutout_mipped",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": steel, "particle": f"palimpsest:block/{bid}"},
            "elements": [
                elem([0, 0, 0],   [16, 2, 16], "#frame"),
                elem([0, 14, 0],  [16, 16, 16], "#frame"),
                elem([0, 2, 0],   [2, 14, 16], "#frame"),
                elem([14, 2, 0],  [16, 14, 16], "#frame"),
                elem([2, 2, 2],   [14, 14, 14], "#tex"),
                # Protruding 3D horizontal cooling/vent louver blades
                elem([2, 3.5, 0.8], [14, 5.0, 15.2], "#tex"),
                elem([2, 7.2, 0.8], [14, 8.7, 15.2], "#tex"),
                elem([2, 10.9, 0.8], [14, 12.4, 15.2], "#tex"),
            ]
        })

    # 6. Multi-Tube Pipe Bundles, Hydraulic Casings, Ducts, Cable Trays & Fiber-Optic Conduits!
    for bid in ("copper_pipe_bundle", "brass_pipe_casing", "hydraulic_piston_casing", "insulated_duct"):
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": bolted, "particle": f"palimpsest:block/{bid}"},
            "elements": [
                # Dual parallel heavy flanged pipes with clamping collars
                elem([2, 2, 0],   [7.5, 7.5, 16], "#tex"),
                elem([8.5, 8.5, 0],[14, 14, 16], "#tex"),
                elem([8.5, 2, 0], [14, 7.5, 16], "#tex"),
                elem([2, 8.5, 0], [7.5, 14, 16], "#tex"),
                elem([1, 1, 2],   [15, 15, 4], "#frame"),
                elem([1, 1, 12],  [15, 15, 14], "#frame"),
            ]
        })

    for bid, has_glow in [("cable_tray_block", False), ("fiber_optic_conduit", True)]:
        elems = [
            elem([0, 0, 0],   [16, 2.5, 16], "#frame"),
            elem([0, 2.5, 0], [2, 8, 16], "#frame"),
            elem([14, 2.5, 0],[16, 8, 16], "#frame"),
            elem([3, 2.5, 0], [5.5, 6.5, 16], "#tex", emissive=has_glow),
            elem([6.8, 2.5, 0],[9.2, 6.5, 16], "#tex", emissive=has_glow),
            elem([10.5, 2.5, 0],[13, 6.5, 16], "#tex", emissive=has_glow),
            elem([2, 7, 3],   [14, 8.5, 5], "#frame"),
            elem([2, 7, 11],  [14, 8.5, 13], "#frame"),
        ]
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": steel, "particle": f"palimpsest:block/{bid}"},
            "elements": elems
        })

    # 7. Fluted Classical Marble Column (stepped plinth + 3D fluted octagonal drum + capital!)
    wjson(M_BLK / "fluted_marble_column.json", {
        "parent": "minecraft:block/block",
        "textures": {"tex": "palimpsest:block/fluted_marble_column", "particle": "palimpsest:block/fluted_marble_column"},
        "elements": [
            elem([0, 0, 0],   [16, 2, 16]),
            elem([0, 14, 0],  [16, 16, 16]),
            elem([2, 2, 2],   [14, 14, 14]),
            elem([1, 2, 4],   [15, 14, 12]),
            elem([4, 2, 1],   [12, 14, 15]),
        ]
    })

    # 8. Recessed 3D Armored Light Fixtures with ISOLATED Fullbright Diffusers!
    for bid in ("amber_warning_light", "red_alert_strobe", "cyan_strip_light", "cool_fluorescent_panel", "abyssal_starlight_node"):
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{bid}", "frame": steel, "particle": f"palimpsest:block/{bid}"},
            "elements": [
                elem([0, 0, 0],   [16, 2.5, 16], "#frame"),
                elem([0, 13.5, 0],[16, 16, 16], "#frame"),
                elem([0, 2.5, 0], [2.5, 13.5, 2.5], "#frame"),
                elem([13.5, 2.5, 0],[16, 13.5, 2.5], "#frame"),
                elem([0, 2.5, 13.5],[2.5, 13.5, 16], "#frame"),
                elem([13.5, 2.5, 13.5],[16, 13.5, 16], "#frame"),
                # Recessed isolated fullbright luminous diffuser core!
                elem([1.8, 2.5, 1.8], [14.2, 13.5, 14.2], "#tex", emissive=True),
            ]
        })

    # 9. Cutout Industrial Grates & Meshes (clean cutout_mipped + 3D rim framing!)
    for bid in ("catwalk_mesh", "sewage_grate", "rusted_grate", "infected_grate", "victorian_ironwork", "glitch_wireframe"):
        tinted = bid in TINTED_BLOCKS
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:cutout_mipped",
            "textures": {"tex": f"palimpsest:block/{bid}", "particle": f"palimpsest:block/{bid}"},
            "elements": [
                elem([0, 0, 0], [16, 16, 16], "#tex", tint=tinted),
            ]
        })

    # 10. Translucent Glass & Holographic Barriers (zero z-fighting, clean translucent render_type!)
    for bid in ("reinforced_glass_block", "holo_safe_barrier", "electro_fisher_barrier", "infected_membrane"):
        wjson(M_BLK / f"{bid}.json", {
            "parent": "minecraft:block/block",
            "render_type": "minecraft:translucent",
            "textures": {"tex": f"palimpsest:block/{bid}", "particle": f"palimpsest:block/{bid}"},
            "elements": [
                {"from": [0, 0, 0], "to": [16, 16, 16],
                 "faces": {d: {"texture": "#tex", "cullface": d} for d in ("down", "up", "north", "south", "west", "east")}}
            ]
        })
    print("Step 4: Upgraded 29 industrial props, machines, pipes, beams, grates, glass & light fixtures to sculpted 3D models with isolated fullbright emissives!")

# =============================================================================
# 5. REPLACE ALL 83 FLAT CROSS FLORA WITH 6 BESPOKE 3D ORGANIC/BIOMECHANICAL MODELS!
# =============================================================================
def build_3d_flora_model(bid: str, tex_ref: str):
    n = bid.lower()
    glowing = any(k in n for k in ("holo", "pixel", "scanline", "prism", "wireframe", "photon", "data",
                                   "vector", "neon", "grid", "biolum", "crystal", "abyssal", "void",
                                   "quantum", "arc", "error", "viral", "infected", "corrupted",
                                   "gravity", "echo", "solder", "amber", "boiler", "fissure", "oil_cap"))

    # Archetype 1: 3D Bioluminescent Pipe Mushroom Cluster (curved stem + stepped glowing 3D caps!)
    if any(k in n for k in ("mushroom", "shroom", "fungus", "polyp", "mycelium", "spore")):
        elems = [
            elem([6.5, 0, 6.5], [9.5, 7, 9.5]),
            elem([3, 7, 3],     [13, 10.5, 13], emissive=glowing),
            elem([5, 10.5, 5],  [11, 12.2, 11], emissive=glowing),
            elem([10.5, 0, 3.5],[12.5, 4.5, 5.5]),
            elem([8.5, 4.5, 2], [14.5, 6.8, 7.5], emissive=glowing),
            elem([3.2, 0, 10.2],[5.0, 3.5, 12.0]),
            elem([1.8, 3.5, 8.8],[6.4, 5.2, 13.4], emissive=glowing),
        ]
    # Archetype 2: 3D Branched Crystal / Floral Prongs (central radiant spire + 4 angled crystalline petals!)
    elif any(k in n for k in ("crystal", "prism", "lotus", "orchid", "flower", "blossom",
                              "poppy", "tulip", "rose", "lily", "bell", "anemone", "bloom")):
        elems = [
            elem([5.5, 0, 5.5], [10.5, 2.5, 10.5]),
            elem([6.8, 2, 6.8], [9.2, 13.5, 9.2], emissive=glowing),
            elem([6.2, 2.5, 3], [9.8, 10.5, 5.8], emissive=glowing, rot={"origin": [8, 2.5, 8], "axis": "x", "angle": -22.5}),
            elem([6.2, 2.5, 10.2],[9.8, 10.5, 13], emissive=glowing, rot={"origin": [8, 2.5, 8], "axis": "x", "angle": 22.5}),
            elem([3, 2.5, 6.2], [5.8, 10.5, 9.8], emissive=glowing, rot={"origin": [8, 2.5, 8], "axis": "z", "angle": 22.5}),
            elem([10.2, 2.5, 6.2],[13, 10.5, 9.8], emissive=glowing, rot={"origin": [8, 2.5, 8], "axis": "z", "angle": -22.5}),
        ]
    # Archetype 3: 3D Metallic Moss, Lichen & Mold Pads (layered undulating floor colonies!)
    elif any(k in n for k in ("moss", "lichen", "mold", "clover", "algae")):
        elems = [
            elem([1, 0, 1],     [15, 1.8, 15]),
            elem([2.5, 1.8, 3], [9.5, 3.6, 10], emissive=glowing),
            elem([8, 1.8, 7],   [14, 4.2, 13.5], emissive=glowing),
            elem([4, 3.6, 5],   [7, 6.0, 8], emissive=glowing),
            elem([10, 4.2, 9],  [12.5, 7.2, 11.5], emissive=glowing),
        ]
    # Archetype 4: 3D Synthetic Reeds, Grass, Kelp & Stalks (multi-height segmented tubes!)
    elif any(k in n for k in ("reed", "grass", "kelp", "seaweed", "stalk", "shoot")):
        elems = [
            elem([3, 0, 4],     [5.2, 12.5, 6.2]),
            elem([2.6, 11, 3.6],[5.6, 13.8, 6.6], emissive=glowing),
            elem([7, 0, 7],     [9.4, 15.2, 9.4]),
            elem([6.6, 13.5, 6.6],[9.8, 16.0, 9.8], emissive=glowing),
            elem([10.5, 0, 4.5],[12.5, 9.8, 6.5]),
            elem([5.5, 0, 11],  [7.8, 11.2, 13.2], emissive=glowing),
            elem([11, 0, 10],   [13.2, 13.0, 12.2]),
        ]
    # Archetype 5: 3D Rebar Vines, Ivy & Synthetic Tendrils (twisting climbing wire-tendril coils!)
    elif any(k in n for k in ("vine", "ivy", "tendril", "root")):
        elems = [
            elem([4, 0, 4],     [12, 2, 12]),
            elem([5, 1.5, 5],   [7.5, 9, 7.5], rot={"origin": [8, 2, 8], "axis": "z", "angle": 22.5}),
            elem([8.5, 1.5, 8.5],[11, 11, 11], rot={"origin": [8, 2, 8], "axis": "x", "angle": -22.5}),
            elem([5.5, 6, 8],   [10.5, 8.5, 10.5], emissive=glowing, rot={"origin": [8, 7, 8], "axis": "y", "angle": 45}),
            elem([6.5, 9, 6.5], [9.5, 14.5, 9.5], emissive=glowing, rot={"origin": [8, 9, 8], "axis": "z", "angle": -22.5}),
        ]
    # Archetype 6: 3D Biomechanical Ferns, Sprouts & Thorns (central stem + 4 cascading angled 3D fronds!)
    else:
        elems = [
            elem([6.5, 0, 6.5], [9.5, 5.5, 9.5]),
            elem([6.5, 4, 1],   [9.5, 6.0, 8],  emissive=glowing, rot={"origin": [8, 5, 8], "axis": "x", "angle": 22.5}),
            elem([6.5, 4, 8],   [9.5, 6.0, 15], emissive=glowing, rot={"origin": [8, 5, 8], "axis": "x", "angle": -22.5}),
            elem([1, 5.5, 6.5], [8, 7.5, 9.5],  emissive=glowing, rot={"origin": [8, 6.5, 8], "axis": "z", "angle": -22.5}),
            elem([8, 5.5, 6.5], [15, 7.5, 9.5], emissive=glowing, rot={"origin": [8, 6.5, 8], "axis": "z", "angle": 22.5}),
            elem([6.8, 5.5, 6.8],[9.2, 11.5, 9.2], emissive=glowing),
        ]

    return {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout_mipped",
        "textures": {"tex": tex_ref, "particle": tex_ref},
        "elements": elems
    }

def upgrade_all_cross_flora_to_3d():
    upgraded = 0
    for mf in sorted(M_BLK.glob("*.json")):
        d = json.loads(mf.read_text(encoding="utf-8"))
        if d.get("parent") == "minecraft:block/cross":
            tex_ref = d.get("textures", {}).get("cross", f"palimpsest:block/{mf.stem}")
            wjson(mf, build_3d_flora_model(mf.stem, tex_ref))
            # Upgrade corresponding item model to render the real 3D block model in inventory too!
            itm = M_ITM / f"{mf.stem}.json"
            if itm.exists():
                wjson(itm, {"parent": f"palimpsest:block/{mf.stem}"})
            upgraded += 1
    print(f"Step 5: Replaced ALL {upgraded} flat minecraft:block/cross flora models with bespoke sculpted 3D botanical/biomechanical models!")

if __name__ == "__main__":
    upgrade_all_block_textures_to_64()
    generate_contextual_variants()
    generate_ctm_connected_textures()
    upgrade_3d_industrial_models()
    upgrade_all_cross_flora_to_3d()
    print("=== PALIMPSEST v1.1.2 VISUAL ART & 3D GEOMETRY UPGRADE COMPLETE ===")
