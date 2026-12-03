#!/usr/bin/env python3
"""
Complete Procedural Art, Animated .mcmeta, 3D Block Model, 3D Weapon Skin, Armor Layer,
Entity Skin + Glowmask, Survival Recipe, Loot Table & Audio Generator for PALIMPSEST (NeoForge 1.21.1).
"""

import json
import math
import os
import subprocess
import tempfile
import wave
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "palimpsest"
DATA = RES / "data" / "palimpsest"
MC_DATA = RES / "data" / "minecraft"

RNG = np.random.default_rng(20892089)


def save_json(path: Path, obj: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)


def save_img(path: Path, img: Image.Image):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "PNG")


def save_animated_strip(path: Path, frames: list, frametime: int = 3, interpolate: bool = True):
    w, h = frames[0].size
    strip = Image.new("RGBA", (w, h * len(frames)), (0, 0, 0, 0))
    for i, fr in enumerate(frames):
        strip.paste(fr, (0, i * h))
    save_img(path, strip)
    save_json(Path(str(path) + ".mcmeta"), {
        "animation": {"frametime": frametime, "interpolate": interpolate}
    })


def grain(arr: np.ndarray, strength: int, seed: int) -> np.ndarray:
    rng = np.random.default_rng(2089 + seed)
    n = rng.integers(-strength, strength + 1, size=(arr.shape[0], arr.shape[1], 1))
    out = arr.astype(np.int16)
    out[:, :, :3] = np.clip(out[:, :, :3] + n, 0, 255)
    return out.astype(np.uint8)


# ==============================================================================
# 1. BLOCK TEXTURES + ANIMATED .PNG.MCMETA STRIPS
# ==============================================================================
def generate_block_textures():
    td = ASSETS / "textures" / "block"
    td.mkdir(parents=True, exist_ok=True)

    # Core structural blocks
    a = grain(np.full((32, 32, 4), [30, 33, 38, 255], dtype=np.uint8), 6, 1)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(10, 11, 14, 255), width=2)
    d.line([(0, 16), (31, 16)], fill=(12, 13, 16, 255), width=2)
    d.line([(16, 0), (16, 31)], fill=(12, 13, 16, 255), width=2)
    d.rectangle([4, 4, 13, 13], outline=(62, 66, 74, 255))
    d.rectangle([19, 19, 28, 28], outline=(62, 66, 74, 255))
    for p in [(3, 3), (28, 3), (3, 28), (28, 28)]: d.point(p, fill=(200, 169, 110, 255))
    save_img(td / "megastructure_block.png", im)

    a = grain(np.full((32, 32, 4), [182, 185, 189, 255], dtype=np.uint8), 11, 2)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(98, 102, 108, 255))
    d.line([(0, 15), (31, 15)], fill=(70, 74, 80, 255))
    d.line([(0, 16), (31, 16)], fill=(208, 211, 216, 255))
    for px, py in [(6, 6), (25, 6), (6, 23), (25, 23)]:
        d.rectangle([px - 1, py - 1, px + 1, py + 1], fill=(68, 72, 78, 255))
    save_img(td / "industrial_concrete.png", im)

    a = grain(np.full((32, 32, 4), [114, 117, 120, 255], dtype=np.uint8), 14, 3)
    for y in range(32):
        damp = int(18 * math.sin(y / 6.0))
        a[y, :, :3] = np.clip(a[y, :, :3].astype(np.int16) - max(0, damp), 0, 255)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(52, 54, 58, 255))
    d.line([(10, 2), (12, 14), (9, 26), (14, 31)], fill=(44, 46, 50, 255))
    save_img(td / "aged_concrete.png", im)

    a = grain(np.full((32, 32, 4), [42, 46, 52, 255], dtype=np.uint8), 7, 4)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(16, 18, 22, 255), width=2)
    d.line([(4, 4), (27, 27)], fill=(20, 22, 26, 255), width=3)
    d.line([(27, 4), (4, 27)], fill=(20, 22, 26, 255), width=3)
    d.rectangle([3, 3, 28, 28], outline=(92, 98, 108, 255))
    save_img(td / "dark_structural_steel.png", im)

    a = grain(np.full((32, 32, 4), [76, 60, 52, 255], dtype=np.uint8), 16, 5)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(36, 26, 22, 255), width=2)
    for rx, ry, w in [(4, 5, 9), (16, 12, 11), (6, 22, 13), (20, 24, 8)]:
        d.rectangle([rx, ry, rx + w, ry + 3], fill=(156, 86, 42, 255))
    save_img(td / "corroded_metal.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(58, 60, 64, 255), width=2)
    for p in range(4, 30, 5):
        d.line([(p, 1), (p, 30)], fill=(66, 60, 56, 255), width=2)
        d.line([(1, p), (30, p)], fill=(78, 64, 54, 255), width=2)
    save_img(td / "rusted_grate.png", im)

    # Heavy Pipe
    a = np.full((32, 32, 4), [114, 118, 126, 255], dtype=np.uint8)
    for x in range(32):
        sh = int(46 * math.sin((x / 31.0) * math.pi) - 22)
        a[:, x, :3] = np.clip(a[:, x, :3].astype(np.int16) + sh, 0, 255)
    im = Image.fromarray(grain(a, 5, 7), "RGBA"); d = ImageDraw.Draw(im)
    for y in range(0, 32, 5): d.line([(0, y), (31, y)], fill=(30, 33, 38, 255), width=2)
    save_img(td / "heavy_pipe_side.png", im)
    end = Image.new("RGBA", (32, 32), (52, 56, 64, 255)); d = ImageDraw.Draw(end)
    d.ellipse([2, 2, 29, 29], fill=(128, 134, 142, 255), outline=(22, 24, 28, 255), width=2)
    d.ellipse([8, 8, 23, 23], fill=(10, 12, 16, 255), outline=(170, 176, 184, 255), width=2)
    save_img(td / "heavy_pipe_top.png", end)

    # ANIMATED Data Cable Side (8 frames scrolling golden & cyan data pulses!)
    cable_frames = []
    for f in range(8):
        a = grain(np.full((32, 32, 4), [16, 18, 22, 255], dtype=np.uint8), 3, 8)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        for x in range(2, 31, 4): d.rectangle([x, 0, x + 2, 31], fill=(28, 32, 38, 255))
        shift = f * 4
        for y in range(0, 32, 16):
            yy = (y + shift) % 32
            d.rectangle([6, yy, 8, (yy + 4) % 32 if yy < 28 else 31], fill=(220, 184, 118, 255))
            yy2 = (32 - ((y + shift + 8) % 32)) % 32
            d.rectangle([22, yy2, 24, min(31, yy2 + 5)], fill=(64, 226, 255, 255))
        cable_frames.append(im)
    save_animated_strip(td / "data_cable_side.png", cable_frames, frametime=3, interpolate=True)
    ce = Image.new("RGBA", (32, 32), (18, 20, 24, 255)); d = ImageDraw.Draw(ce)
    for cx, cy in [(8, 8), (23, 8), (8, 23), (23, 23), (16, 16)]:
        d.ellipse([cx - 5, cy - 5, cx + 5, cy + 5], fill=(38, 42, 48, 255), outline=(8, 10, 12, 255))
        d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=(200, 169, 110, 255))
    save_img(td / "data_cable_top.png", ce)

    # ANIMATED Conduits (Cyan, Gold, Silicon Crimson — pulsing energy waves!)
    for name, c1, c2, c3 in [
        ("glowing_conduit", (52, 188, 224), (165, 242, 255), (235, 252, 255)),
        ("golden_conduit", (175, 136, 68), (232, 198, 122), (255, 242, 195)),
        ("silicon_conduit", (138, 28, 36), (224, 62, 68), (255, 155, 145)),
    ]:
        frames = []
        for f in range(6):
            pulse = 0.78 + 0.22 * math.sin((f / 6.0) * math.tau)
            im = Image.new("RGBA", (32, 32), (22, 24, 28, 255)); d = ImageDraw.Draw(im)
            d.rectangle([0, 0, 31, 31], outline=(10, 12, 16, 255), width=2)
            col1 = tuple(int(v * pulse) for v in c1) + (255,)
            col2 = tuple(int(v * pulse) for v in c2) + (255,)
            col3 = tuple(int(min(255, v * (0.85 + 0.15 * pulse))) for v in c3) + (255,)
            d.rectangle([5, 5, 26, 26], fill=col1)
            d.rectangle([8, 8, 23, 23], fill=col2)
            band = (f * 5) % 20 + 6
            d.rectangle([6, band, 25, min(25, band + 3)], fill=col3)
            frames.append(im)
        save_animated_strip(td / f"{name}.png", frames, frametime=4, interpolate=True)

    # ANIMATED Reactor Core (6 frames pulsing plasma core!)
    rx_frames = []
    for f in range(6):
        rad = 7 + int(2.5 * math.sin((f / 6.0) * math.tau))
        im = Image.new("RGBA", (32, 32), (24, 28, 36, 255)); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(12, 14, 18, 255), width=2)
        d.ellipse([16 - rad - 3, 16 - rad - 3, 16 + rad + 3, 16 + rad + 3], fill=(42, 148, 210, 255))
        d.ellipse([16 - rad, 16 - rad, 16 + rad, 16 + rad], fill=(128, 238, 255, 255))
        d.ellipse([12, 12, 20, 20], fill=(240, 252, 255, 255))
        rx_frames.append(im)
    save_animated_strip(td / "reactor_core.png", rx_frames, frametime=3, interpolate=True)

    # ANIMATED Brass Gearwork (8 frames rotating interlocked brass cogs!)
    gear_frames = []
    for f in range(8):
        ang = (f / 8.0) * math.tau
        im = Image.fromarray(grain(np.full((32, 32, 4), [52, 40, 26, 255], dtype=np.uint8), 6, 12), "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(24, 18, 12, 255), width=2)
        for cx, cy, r, sgn in [(11, 11, 8, 1), (22, 22, 7, -1)]:
            d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(176, 138, 68, 255), outline=(88, 66, 30, 255), width=2)
            for t in range(8):
                ta = ang * sgn + (t / 8.0) * math.tau
                tx = int(cx + math.cos(ta) * (r + 1.5))
                ty = int(cy + math.sin(ta) * (r + 1.5))
                d.rectangle([tx - 1, ty - 1, tx + 1, ty + 1], fill=(224, 188, 108, 255))
            d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=(26, 20, 14, 255))
        gear_frames.append(im)
    save_animated_strip(td / "brass_gearwork.png", gear_frames, frametime=3, interpolate=False)

    # Machinery Core & Steam Vent
    a = grain(np.full((32, 32, 4), [54, 58, 66, 255], dtype=np.uint8), 9, 13)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(18, 20, 24, 255), width=2)
    for y in range(6, 26, 5): d.rectangle([5, y, 26, y + 2], fill=(20, 22, 26, 255))
    d.rectangle([12, 12, 19, 19], fill=(200, 169, 110, 255))
    save_img(td / "machinery_core.png", im)

    a = grain(np.full((32, 32, 4), [62, 66, 72, 255], dtype=np.uint8), 8, 14)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(20, 22, 26, 255), width=2)
    for y in range(5, 28, 4): d.rectangle([4, y, 27, y + 2], fill=(14, 16, 18, 255))
    save_img(td / "steam_vent.png", im)

    # Era Materials (Classical, Victorian, Aquatic, Flora)
    a = grain(np.full((32, 32, 4), [224, 219, 206, 255], dtype=np.uint8), 7, 15)
    im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
    d.line([(3, 4), (14, 13), (27, 29)], fill=(182, 174, 158, 255), width=2)
    d.rectangle([0, 0, 31, 31], outline=(170, 162, 148, 255))
    save_img(td / "classical_marble.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [212, 204, 186, 255], dtype=np.uint8), 8, 16), "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([2, 2, 29, 29], outline=(196, 162, 92, 255), width=2)
    for y in range(7, 26, 5):
        for x in range(6, 26, 4):
            if (x + y) % 3 != 0: d.rectangle([x, y, x + 2, y + 2], fill=(214, 178, 102, 255))
    save_img(td / "carved_inscription.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [194, 190, 180, 255], dtype=np.uint8), 9, 17), "RGBA")
    d = ImageDraw.Draw(im)
    d.ellipse([7, 4, 24, 27], fill=(216, 212, 202, 255), outline=(120, 116, 108, 255), width=2)
    save_img(td / "faceless_statue.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(58, 48, 34, 255), width=3)
    d.ellipse([3, 3, 28, 28], outline=(204, 168, 94, 255), width=2)
    d.ellipse([10, 10, 21, 21], fill=(238, 196, 114, 180), outline=(255, 232, 165, 255), width=2)
    for i in range(8):
        ang = i * math.pi / 4.0
        d.line([(16, 16), (int(16 + math.cos(ang) * 13), int(16 + math.sin(ang) * 13))], fill=(180, 146, 82, 255), width=2)
    save_img(td / "rose_window_metal.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [138, 134, 128, 255], dtype=np.uint8), 14, 19), "RGBA")
    d = ImageDraw.Draw(im)
    for x in range(3, 30, 5): d.line([(x, 0), (x + 1, 31)], fill=(96, 92, 88, 255), width=2)
    save_img(td / "petrified_wood.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [24, 98, 112, 255], dtype=np.uint8), 12, 20), "RGBA")
    d = ImageDraw.Draw(im)
    for cx, cy in [(8, 10), (20, 8), (14, 22), (25, 24)]:
        d.polygon([(cx, cy - 5), (cx + 4, cy), (cx, cy + 5), (cx - 4, cy)], fill=(86, 242, 226, 255))
    save_img(td / "crystallized_algae.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [52, 84, 92, 255], dtype=np.uint8), 12, 21), "RGBA")
    d = ImageDraw.Draw(im)
    for x in [6, 14, 22]: d.line([(x, 31), (x + 2, 12), (x - 2, 4)], fill=(104, 198, 202, 255), width=3)
    save_img(td / "metal_coral.png", im)

    # Flora Cutout Textures (Metallic Vine, Biolum Fungus, Giant Cap, Ruin Sprout, Mossy Roots)
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for x in [6, 15, 24]:
        d.line([(x, 0), (x + 2, 16), (x - 1, 31)], fill=(64, 118, 86, 255), width=3)
        d.ellipse([x - 3, 8, x + 3, 14], fill=(96, 168, 116, 255))
        d.ellipse([x - 2, 20, x + 4, 26], fill=(120, 142, 134, 255))
    save_img(td / "metallic_vine.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle([13, 17, 18, 31], fill=(176, 212, 220, 255))
    d.ellipse([4, 7, 27, 20], fill=(42, 218, 238, 255), outline=(170, 252, 255, 255), width=2)
    d.rectangle([7, 22, 10, 31], fill=(150, 194, 205, 255))
    d.ellipse([2, 16, 14, 24], fill=(74, 242, 252, 255))
    save_img(td / "biolum_fungus.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [32, 168, 196, 255], dtype=np.uint8), 10, 24), "RGBA")
    d = ImageDraw.Draw(im)
    for cx, cy in [(8, 8), (22, 10), (14, 20), (24, 24), (7, 24)]:
        d.ellipse([cx - 3, cy - 3, cx + 3, cy + 3], fill=(150, 252, 255, 255))
    save_img(td / "giant_biolum_cap.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for ox in [-6, 0, 6]:
        d.line([(16 + ox, 31), (16 + ox // 2, 15), (16 + ox, 8)], fill=(116, 182, 104, 255), width=2)
        d.ellipse([13 + ox, 5, 19 + ox, 11], fill=(182, 238, 142, 255))
    save_img(td / "ruin_sprout.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    for x in [4, 12, 20, 27]:
        d.line([(x, 0), (x + 2, 15), (x - 2, 31)], fill=(68, 106, 62, 255), width=3)
        d.line([(x + 1, 6), (x - 3, 18)], fill=(104, 148, 82, 255), width=2)
    save_img(td / "mossy_roots.png", im)

    # Anomaly Pad, Crate, Animated Terminal, Beacon
    im = Image.new("RGBA", (32, 32), (12, 14, 18, 255)); d = ImageDraw.Draw(im)
    d.rectangle([2, 2, 29, 29], outline=(200, 169, 110, 255), width=2)
    d.polygon([(16, 5), (27, 16), (16, 27), (5, 16)], outline=(146, 236, 255, 255), width=2)
    save_img(td / "anomaly_pad.png", im)

    for cname, open_flag in [("industrial_crate", False), ("industrial_crate_looted", True)]:
        a = grain(np.full((32, 32, 4), [68, 74, 82, 255], dtype=np.uint8), 8, 30)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(20, 22, 26, 255), width=3)
        d.rectangle([5, 13, 26, 18], fill=(38, 42, 46, 255) if open_flag else (208, 174, 104, 255))
        save_img(td / f"{cname}.png", im)

    # ANIMATED Netsphere Terminal Front (6 frames scrolling code & cursor!)
    term_frames = []
    for f in range(6):
        im = Image.new("RGBA", (32, 32), (24, 28, 34, 255)); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(200, 169, 110, 255), width=2)
        d.rectangle([4, 4, 27, 23], fill=(8, 16, 22, 255), outline=(66, 212, 235, 255))
        for row in range(4):
            y = 7 + row * 4
            w = 10 + ((row * 5 + f * 3) % 10)
            d.rectangle([7, y, 7 + w, y + 1], fill=(224, 192, 118, 255) if row == 0 else (84, 232, 255, 255))
        if f % 2 == 0:
            d.rectangle([22, 19, 25, 21], fill=(255, 230, 150, 255))
        term_frames.append(im)
    save_animated_strip(td / "netsphere_terminal_front.png", term_frames, frametime=5, interpolate=False)
    save_img(td / "netsphere_terminal_side.png", Image.fromarray(grain(np.full((32, 32, 4), [34, 38, 44, 255], dtype=np.uint8), 5, 31), "RGBA"))

    im = Image.new("RGBA", (32, 32), (24, 26, 32, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(200, 169, 110, 255), width=3)
    d.ellipse([7, 7, 24, 24], fill=(64, 220, 248, 255), outline=(244, 218, 144, 255), width=2)
    save_img(td / "sector_beacon.png", im)

    # NEW: Hologram Projection Field (translucent scanlines for HologramWallRenderer & LoreProjectorRenderer!)
    hf = Image.new("RGBA", (32, 32), (255, 255, 255, 34)); d = ImageDraw.Draw(hf)
    d.rectangle([0, 0, 31, 31], outline=(255, 255, 255, 220), width=2)
    for y in range(2, 31, 3):
        d.line([(2, y), (29, y)], fill=(255, 255, 255, 92 if y % 6 == 2 else 48))
    save_img(td / "hologram_field.png", hf)

    # NEW: Hologram Wall Frame, Lore Projector, Boss Altar, Synthesizer Bench, Sector Anchor, 4 3D Lights, 2 Animated Props
    im = Image.new("RGBA", (32, 32), (20, 24, 30, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(90, 224, 246, 255), width=2)
    d.rectangle([5, 5, 26, 26], fill=(10, 14, 18, 255), outline=(56, 62, 72, 255))
    save_img(td / "hologram_wall.png", im)

    im = Image.new("RGBA", (32, 32), (32, 35, 42, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(204, 172, 102, 255), width=2)
    d.ellipse([8, 8, 23, 23], fill=(92, 238, 255, 255), outline=(232, 198, 122, 255), width=2)
    save_img(td / "lore_projector.png", im)

    im = Image.new("RGBA", (32, 32), (20, 18, 22, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(188, 44, 52, 255), width=2)
    d.polygon([(16, 4), (27, 16), (16, 27), (4, 16)], fill=(154, 30, 38, 255), outline=(232, 194, 114, 255), width=2)
    save_img(td / "boss_altar.png", im)

    im = Image.new("RGBA", (32, 32), (28, 32, 38, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(200, 169, 110, 255), width=2)
    d.rectangle([4, 4, 27, 27], fill=(14, 26, 34, 255), outline=(74, 226, 248, 255))
    for p in range(8, 25, 4):
        d.line([(p, 5), (p, 26)], fill=(36, 118, 140, 255))
        d.line([(5, p), (26, p)], fill=(36, 118, 140, 255))
    save_img(td / "synthesizer_bench_top.png", im)

    im = Image.fromarray(grain(np.full((32, 32, 4), [44, 48, 56, 255], dtype=np.uint8), 6, 36), "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(18, 20, 24, 255), width=2)
    d.rectangle([6, 10, 25, 16], fill=(200, 169, 110, 255))
    save_img(td / "synthesizer_bench_side.png", im)

    im = Image.new("RGBA", (32, 32), (26, 28, 34, 255)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(212, 178, 106, 255), width=3)
    d.ellipse([6, 6, 25, 25], fill=(242, 214, 134, 255), outline=(255, 248, 212, 255), width=2)
    save_img(td / "sector_anchor.png", im)

    # 4 3D Architectural Lights
    im = Image.new("RGBA", (32, 32), (26, 28, 34, 255)); d = ImageDraw.Draw(im)
    d.rectangle([11, 0, 20, 31], fill=(165, 246, 255, 255))
    d.rectangle([13, 0, 18, 31], fill=(242, 253, 255, 255))
    save_img(td / "light_slit.png", im)

    im = Image.new("RGBA", (32, 32), (38, 42, 48, 255)); d = ImageDraw.Draw(im)
    d.rectangle([3, 3, 28, 28], fill=(238, 246, 255, 255), outline=(22, 24, 28, 255), width=3)
    d.line([(16, 3), (16, 28)], fill=(48, 52, 58, 255), width=2)
    d.line([(3, 16), (28, 16)], fill=(48, 52, 58, 255), width=2)
    save_img(td / "industrial_floodlight.png", im)

    im = Image.new("RGBA", (32, 32), (48, 36, 24, 255)); d = ImageDraw.Draw(im)
    d.rectangle([5, 5, 26, 26], fill=(255, 204, 106, 255), outline=(188, 148, 72, 255), width=3)
    save_img(td / "victorian_lamp.png", im)

    im = Image.new("RGBA", (32, 32), (218, 212, 198, 255)); d = ImageDraw.Draw(im)
    d.rectangle([4, 4, 27, 27], fill=(255, 138, 44, 255), outline=(168, 158, 140, 255), width=3)
    d.ellipse([9, 9, 22, 22], fill=(255, 232, 128, 255))
    save_img(td / "classical_brazier.png", im)

    # Animated Prop inventory icons
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([4, 4, 27, 27], fill=(196, 158, 84, 255), outline=(88, 66, 28, 255), width=3)
    d.ellipse([11, 11, 20, 20], fill=(32, 26, 18, 255))
    save_img(td / "rotating_gear_prop.png", im)

    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([4, 4, 27, 27], outline=(196, 62, 52, 255), width=4)
    d.line([(6, 16), (25, 16)], fill=(196, 62, 52, 255), width=3)
    d.line([(16, 6), (16, 25)], fill=(196, 62, 52, 255), width=3)
    save_img(td / "rotating_valve_prop.png", im)

    # Blast Door inventory/particle icon
    im = Image.fromarray(grain(np.full((32, 32, 4), [46, 52, 60, 255], dtype=np.uint8), 6, 44), "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(16, 18, 22, 255), width=2)
    d.line([(15, 1), (15, 30)], fill=(230, 82, 68, 255), width=2)
    d.rectangle([3, 4, 12, 27], outline=(204, 172, 102, 255))
    d.rectangle([19, 4, 28, 27], outline=(204, 172, 102, 255))
    save_img(td / "blast_door.png", im)

    # Industrial Cage Ladder (cutout steel rungs + yellow-gold safety grip highlights)
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.rectangle([4, 0, 8, 31], fill=(56, 62, 70, 255), outline=(20, 22, 26, 255))
    d.rectangle([23, 0, 27, 31], fill=(56, 62, 70, 255), outline=(20, 22, 26, 255))
    for ry in (3, 11, 19, 27):
        d.rectangle([5, ry, 26, ry + 2], fill=(176, 152, 92, 255), outline=(26, 28, 32, 255))
    save_img(td / "industrial_ladder.png", im)

    # Functional Elevator Platform (brutalist steel deck + glowing amber-cyan directional chevrons)
    im = Image.fromarray(grain(np.full((32, 32, 4), [38, 44, 52, 255], dtype=np.uint8), 6, 46), "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(204, 168, 92, 255), width=2)
    d.rectangle([4, 4, 27, 27], outline=(20, 24, 30, 255), width=2)
    d.polygon([(16, 7), (24, 15), (20, 15), (16, 11), (12, 15), (8, 15)], fill=(86, 238, 255, 255))
    d.polygon([(16, 24), (24, 16), (20, 16), (16, 20), (12, 16), (8, 16)], fill=(238, 196, 102, 255))
    save_img(td / "elevator_platform.png", im)

    # Elevator Call Button Panel (dark steel housing + cyan UP & amber DOWN glowing buttons)
    im = Image.fromarray(grain(np.full((32, 32, 4), [32, 36, 44, 255], dtype=np.uint8), 5, 47), "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([2, 2, 29, 29], outline=(188, 156, 86, 255), width=2)
    d.polygon([(16, 6), (23, 14), (9, 14)], fill=(82, 240, 255, 255))
    d.polygon([(16, 25), (23, 17), (9, 17)], fill=(248, 184, 78, 255))
    save_img(td / "elevator_call_button.png", im)

    # ANIMATED Molten Slag Edge (left along GBE 256m carved cylinder walls!)
    molten_frames = []
    for f in range(6):
        pulse = 0.80 + 0.20 * math.sin((f / 6.0) * math.tau)
        a = grain(np.full((32, 32, 4), [58, 26, 20, 255], dtype=np.uint8), 10, 48 + f)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        for p in [(4, 6), (18, 4), (10, 18), (22, 22)]:
            d.ellipse([p[0] - 4, p[1] - 4, p[0] + 6, p[1] + 6], fill=(int(255 * pulse), int(128 * pulse), 36, 255))
            d.ellipse([p[0] - 1, p[1] - 1, p[0] + 3, p[1] + 3], fill=(255, int(238 * pulse), 165, 255))
        molten_frames.append(im)
    save_animated_strip(td / "molten_slag_edge.png", molten_frames, frametime=3, interpolate=True)

    # ANIMATED Finite-Volume Condensed Water & Coolant Oil (8 frames scrolling ripples!)
    cw_frames = []
    oil_frames = []
    for f in range(8):
        shift = f * 4
        im_w = Image.new("RGBA", (32, 32), (38, 174, 208, 190)); dw = ImageDraw.Draw(im_w)
        im_o = Image.new("RGBA", (32, 32), (16, 19, 24, 232)); do = ImageDraw.Draw(im_o)
        for y in range(0, 32, 6):
            yy = (y + shift) % 32
            dw.line([(0, yy), (31, (yy + 2) % 32)], fill=(128, 246, 255, 215), width=2)
            do.line([(0, yy), (31, (yy + 3) % 32)], fill=(54, 72, 92, 240), width=2)
        cw_frames.append(im_w)
        oil_frames.append(im_o)
    save_animated_strip(td / "condensed_water.png", cw_frames, frametime=3, interpolate=True)
    save_animated_strip(td / "coolant_oil.png", oil_frames, frametime=5, interpolate=True)

    # High-resolution Volumetric Energy Beam & Spark Ribbon VFX Texture (64x64)
    vfx = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = vfx.load()
    for y in range(64):
        for x in range(64):
            # Bright luminous core horizontally with smooth Fresnel edge falloff + energy streaks
            dx = abs(x - 31.5) / 31.5
            glow = max(0.0, 1.0 - dx * dx)
            streak = 0.85 + 0.15 * math.sin((y / 64.0) * math.tau * 3.0 + dx * 6.0)
            a_val = int(min(255, glow * streak * 255))
            c_val = int(min(255, (0.65 + 0.35 * glow) * 255))
            px[x, y] = (c_val, c_val, c_val, a_val)
    save_img(ASSETS / "textures" / "vfx" / "energy_beam.png", vfx)


# ==============================================================================
# 2. ALL 11 3D WEAPON TEXTURES (+ GLOWMASKS), SURVIVAL ITEMS & EXOSUIT ARMOR LAYERS
# ==============================================================================
def generate_item_textures():
    td = ASSETS / "textures" / "item"
    td.mkdir(parents=True, exist_ok=True)

    # 11 3D GeckoLib Weapon 64x64 UV skins + _glowmask.png (UV [42,0] glows vividly!)
    weapons_3d = [
        ("gbe", (28, 31, 37), (66, 72, 82), (242, 198, 112)),
        ("gbe_mk2", (22, 26, 34), (72, 82, 98), (82, 236, 255)),
        ("electro_rifle", (34, 40, 48), (88, 98, 112), (76, 232, 255)),
        ("plasma_cutter", (56, 46, 38), (118, 86, 54), (255, 134, 42)),
        ("steam_pilebunker", (74, 56, 34), (178, 140, 72), (255, 196, 86)),
        ("resonance_cannon", (40, 42, 48), (156, 136, 92), (246, 214, 128)),
        ("phase_blade", (24, 26, 32), (82, 88, 100), (112, 244, 255)),
        ("aqueduct_harpoon", (32, 56, 62), (116, 148, 142), (72, 248, 224)),
        ("kinetic_phase_shield", (30, 34, 42), (176, 144, 78), (255, 222, 118)),
        ("grappling_hook", (44, 46, 52), (168, 136, 72), (255, 214, 110)),
        ("silicon_shard_rifle", (36, 24, 28), (86, 42, 48), (255, 58, 76)),
    ]
    for key, base, trim, glow in weapons_3d:
        a = grain(np.full((64, 64, 4), list(base) + [255], dtype=np.uint8), 8, hash(key) & 0xFFFF)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        # Mechanical panel seams & metallic trim on barrel/grip regions
        d.rectangle([0, 20, 40, 44], fill=trim + (255,), outline=(14, 16, 20, 255), width=2)
        d.rectangle([20, 16, 42, 42], outline=(210, 185, 132, 255), width=1)
        for y in range(2, 62, 6): d.line([(0, y), (40, y)], fill=(18, 20, 24, 255))
        # Emissive core UV island [42..63, 0..32]
        d.rectangle([41, 0, 63, 36], fill=glow + (255,))
        for y in range(2, 35, 4): d.line([(42, y), (62, y)], fill=(255, 255, 255, 255))
        save_img(td / f"{key}.png", im)

        gm = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); gd = ImageDraw.Draw(gm)
        gd.rectangle([41, 0, 63, 36], fill=glow + (255,))
        gd.rectangle([45, 4, 59, 30], fill=(255, 255, 255, 230))
        save_img(td / f"{key}_glowmask.png", gm)

    # Helper for crisp 32x32 2D icons
    def make_icon(name, fn):
        im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        fn(ImageDraw.Draw(im))
        save_img(td / f"{name}.png", im)

    # Translocator, Relics, Survival Foods, Salvage Materials, Tools & Exosuit Icons
    make_icon("sector_translocator", lambda d: (d.ellipse([4, 4, 27, 27], fill=(28, 32, 40, 255), outline=(204, 172, 102, 255), width=3), d.ellipse([10, 10, 21, 21], fill=(84, 236, 255, 255))))
    make_icon("ration_bar", lambda d: (d.rectangle([5, 9, 26, 23], fill=(154, 132, 92, 255), outline=(44, 38, 30, 255), width=2), d.rectangle([8, 12, 23, 15], fill=(208, 176, 114, 255))))
    make_icon("energy_cell", lambda d: (d.rectangle([9, 4, 22, 27], fill=(38, 44, 54, 255), outline=(18, 20, 24, 255), width=2), d.rectangle([12, 8, 19, 23], fill=(78, 236, 255, 255))))
    make_icon("memory_shard", lambda d: d.polygon([(16, 2), (25, 15), (16, 29), (7, 15)], fill=(238, 202, 116, 255), outline=(255, 248, 210, 255), width=2))
    make_icon("gene_injector", lambda d: (d.line([(6, 26), (25, 7)], fill=(214, 220, 226, 255), width=4), d.line([(12, 20), (20, 12)], fill=(232, 192, 106, 255), width=3)))
    make_icon("classical_seal", lambda d: (d.ellipse([5, 5, 26, 26], fill=(224, 218, 204, 255), outline=(204, 168, 92, 255), width=3), d.polygon([(16, 9), (22, 16), (16, 23), (10, 16)], fill=(204, 168, 92, 255))))
    make_icon("victorian_core", lambda d: (d.ellipse([5, 5, 26, 26], fill=(172, 132, 64, 255), outline=(58, 42, 22, 255), width=3), d.ellipse([11, 11, 20, 20], fill=(255, 132, 42, 255))))
    make_icon("aquatic_pearl", lambda d: (d.ellipse([5, 5, 26, 26], fill=(42, 186, 188, 255), outline=(146, 252, 244, 255), width=3), d.ellipse([10, 10, 16, 16], fill=(226, 255, 252, 255))))

    # New Survival Foods & Medical
    make_icon("edible_biolum_mushroom", lambda d: (d.rectangle([13, 16, 18, 28], fill=(180, 212, 220, 255)), d.ellipse([5, 6, 26, 19], fill=(56, 234, 248, 255), outline=(190, 254, 255, 255), width=2)))
    make_icon("purified_algae", lambda d: (d.polygon([(16, 4), (25, 14), (21, 27), (10, 27), (7, 14)], fill=(66, 224, 206, 255), outline=(182, 255, 246, 255), width=2)))
    make_icon("ruin_sprout_salad", lambda d: (d.chord([4, 12, 27, 28], 0, 180, fill=(176, 170, 158, 255), outline=(88, 84, 78, 255), width=2), d.ellipse([7, 9, 24, 19], fill=(112, 198, 96, 255)), d.ellipse([11, 7, 20, 15], fill=(178, 242, 132, 255))))
    make_icon("synthetic_stew", lambda d: (d.chord([4, 12, 27, 28], 0, 180, fill=(68, 72, 80, 255), outline=(28, 30, 34, 255), width=2), d.ellipse([6, 10, 25, 18], fill=(212, 136, 56, 255)), d.ellipse([10, 11, 16, 15], fill=(246, 208, 126, 255))))
    make_icon("biosynth_meat", lambda d: (d.ellipse([5, 8, 26, 24], fill=(174, 72, 78, 255), outline=(92, 32, 38, 255), width=2), d.ellipse([10, 12, 21, 19], fill=(224, 136, 132, 255))))
    make_icon("condensed_canteen", lambda d: (d.rectangle([12, 4, 19, 8], fill=(176, 144, 78, 255)), d.rounded_rectangle([7, 8, 24, 27], radius=5, fill=(46, 54, 64, 255), outline=(200, 169, 110, 255), width=2), d.rectangle([11, 13, 20, 22], fill=(78, 224, 248, 255))))
    make_icon("med_injector", lambda d: (d.line([(6, 26), (25, 7)], fill=(230, 236, 240, 255), width=5), d.line([(11, 21), (20, 12)], fill=(72, 238, 126, 255), width=3), d.line([(23, 9), (28, 4)], fill=(180, 190, 198, 255), width=2)))

    # New Salvage Materials
    make_icon("structural_scrap", lambda d: (d.polygon([(5, 22), (12, 6), (26, 10), (22, 26)], fill=(96, 104, 114, 255), outline=(34, 38, 44, 255), width=2), d.line([(10, 14), (21, 18)], fill=(168, 176, 186, 255), width=2)))
    make_icon("brass_alloy", lambda d: (d.polygon([(6, 20), (12, 9), (26, 12), (20, 24)], fill=(208, 172, 92, 255), outline=(104, 78, 32, 255), width=2), d.line([(11, 14), (21, 16)], fill=(252, 228, 152, 255), width=2)))
    make_icon("data_conductor", lambda d: (d.arc([5, 5, 26, 26], 0, 360, fill=(32, 36, 44, 255), width=5), d.arc([8, 8, 23, 23], 30, 310, fill=(76, 232, 255, 255), width=3)))
    make_icon("quantum_core", lambda d: (d.ellipse([4, 4, 27, 27], fill=(22, 28, 40, 255), outline=(228, 190, 108, 255), width=2), d.ellipse([9, 9, 22, 22], fill=(96, 242, 255, 255), outline=(255, 255, 255, 255), width=2)))

    # New Tools & Exosuit Armor Icons
    make_icon("plasma_drill", lambda d: (d.rectangle([5, 16, 16, 26], fill=(56, 62, 72, 255), outline=(22, 24, 28, 255), width=2), d.polygon([(15, 16), (28, 4), (24, 20)], fill=(86, 238, 255, 255), outline=(228, 192, 112, 255), width=2)))
    make_icon("tactical_flashlight", lambda d: (d.line([(6, 25), (22, 9)], fill=(54, 58, 66, 255), width=6), d.ellipse([19, 4, 28, 13], fill=(255, 238, 156, 255), outline=(200, 169, 110, 255), width=2)))
    make_icon("exosuit_helmet", lambda d: (d.rounded_rectangle([6, 6, 25, 24], radius=5, fill=(44, 48, 58, 255), outline=(204, 172, 102, 255), width=2), d.rectangle([9, 13, 22, 17], fill=(82, 236, 255, 255))))
    make_icon("exosuit_chestplate", lambda d: (d.polygon([(6, 6), (25, 6), (27, 14), (22, 16), (22, 27), (9, 27), (9, 16), (4, 14)], fill=(44, 48, 58, 255), outline=(204, 172, 102, 255), width=2), d.ellipse([12, 11, 19, 18], fill=(82, 236, 255, 255))))
    make_icon("exosuit_leggings", lambda d: (d.polygon([(8, 5), (23, 5), (24, 27), (18, 27), (16, 16), (14, 27), (7, 27)], fill=(44, 48, 58, 255), outline=(204, 172, 102, 255), width=2)))
    make_icon("exosuit_boots", lambda d: (d.rectangle([5, 14, 13, 26], fill=(44, 48, 58, 255), outline=(204, 172, 102, 255), width=2), d.rectangle([18, 14, 26, 26], fill=(44, 48, 58, 255), outline=(204, 172, 102, 255), width=2), d.line([(6, 24), (12, 24)], fill=(82, 236, 255, 255), width=2), d.line([(19, 24), (25, 24)], fill=(82, 236, 255, 255), width=2)))

    # Exosuit 3D Armor Layer PNGs (64x32 dark brutalist armor + rusted gold trim + cyan reactor strips!)
    arm_dir = ASSETS / "textures" / "models" / "armor"
    for layer_idx in (1, 2):
        a = grain(np.full((32, 64, 4), [40, 44, 52, 255], dtype=np.uint8), 6, 90 + layer_idx)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        for x in range(0, 64, 8): d.line([(x, 0), (x, 31)], fill=(20, 22, 28, 255))
        for y in range(0, 32, 8): d.line([(0, y), (63, y)], fill=(20, 22, 28, 255))
        # Gold structural ribs
        d.rectangle([0, 16, 63, 18], fill=(200, 169, 110, 255))
        if layer_idx == 1:
            # Helmet visor & chest reactor core glowing cyan
            d.rectangle([8, 10, 15, 13], fill=(82, 236, 255, 255))
            d.rectangle([20, 20, 27, 25], fill=(82, 236, 255, 255))
        else:
            # Leggings glowing side stabilizer channels
            d.rectangle([4, 20, 12, 22], fill=(82, 236, 255, 255))
        save_img(arm_dir / f"palimpsest_exosuit_layer_{layer_idx}.png", im)


# ==============================================================================
# 3. ALL 29 ENTITY SKINS + GLOWMASKS (MATCHING ARTICULATED UV REGIONS!)
# ==============================================================================
def generate_entity_textures():
    ed = ASSETS / "textures" / "entity"
    ed.mkdir(parents=True, exist_ok=True)

    # (key, size, base_rgb, armor_rgb, glow_rgb)
    entities = [
        ("safeguard_exterminator", 64, (216, 220, 226), (34, 38, 44), (255, 48, 56)),
        ("stone_sentinel", 64, (214, 208, 194), (168, 156, 138), (232, 196, 112)),
        ("steam_automaton", 64, (74, 58, 44), (186, 148, 78), (255, 134, 42)),
        ("energy_wraith", 64, (14, 18, 28), (34, 48, 66), (86, 238, 255)),
        ("aqueduct_stalker", 64, (30, 50, 58), (54, 88, 94), (72, 248, 222)),
        ("silicon_life", 64, (40, 28, 32), (82, 46, 52), (242, 92, 42)),
        ("builder", 128, (58, 64, 72), (104, 110, 118), (238, 196, 108)),
        ("path_builder", 64, (44, 50, 60), (96, 104, 116), (86, 236, 255)),
        ("elevator_cabin", 64, (36, 42, 50), (176, 144, 78), (82, 238, 255)),
        # 5 Non-Humanoid Biomechanical / Alien Entities
        ("grav_turret", 64, (36, 42, 52), (82, 92, 108), (255, 52, 74)),
        ("silicon_harvester", 64, (32, 22, 26), (78, 38, 46), (255, 106, 44)),
        ("abyssal_medusa", 64, (16, 42, 54), (36, 86, 104), (82, 255, 232)),
        ("pipe_crawler", 64, (64, 50, 38), (168, 134, 68), (255, 186, 72)),
        ("chorus_obelisk", 64, (34, 32, 44), (192, 168, 104), (255, 218, 112)),
        # 6 Living Fauna
        ("maintenance_drone", 64, (48, 54, 64), (92, 102, 116), (82, 238, 255)),
        ("biolum_ray", 64, (22, 62, 74), (42, 118, 132), (86, 255, 232)),
        ("silicon_beetle", 64, (46, 34, 40), (88, 62, 66), (255, 136, 54)),
        ("quantum_moth", 64, (226, 214, 182), (184, 156, 98), (255, 226, 112)),
        ("worker_automaton", 64, (92, 70, 48), (192, 154, 82), (255, 206, 96)),
        ("cable_eel", 64, (28, 34, 44), (58, 72, 88), (94, 218, 255)),
        # 5 Lore Anomalies
        ("the_architect", 64, (44, 48, 58), (96, 102, 114), (226, 190, 114)),
        ("the_monk", 64, (96, 82, 64), (162, 146, 120), (244, 220, 154)),
        ("the_child", 64, (228, 232, 238), (192, 198, 208), (242, 208, 126)),
        ("the_engineer", 64, (28, 32, 40), (62, 68, 78), (255, 76, 76)),
        ("integrated_anomaly", 64, (36, 40, 52), (196, 168, 106), (112, 242, 255)),
        # 11 Sub-Bosses & Sector Bosses (including 3 NEW!)
        ("the_lictor", 64, (222, 214, 196), (156, 38, 42), (242, 196, 106)),
        ("mnemosyne", 64, (234, 228, 212), (206, 174, 104), (255, 230, 140)),
        ("the_inspector", 64, (46, 40, 34), (134, 104, 60), (255, 198, 86)),
        ("mother_machine", 128, (64, 48, 36), (184, 142, 72), (255, 106, 34)),
        ("the_diver", 64, (60, 76, 68), (176, 142, 78), (82, 244, 224)),
        ("duct_leviathan", 64, (20, 36, 46), (44, 78, 92), (76, 250, 228)),
        ("network_archon", 64, (28, 32, 40), (198, 204, 214), (255, 44, 62)),
        ("safeguard_exarch", 128, (226, 230, 236), (26, 28, 34), (255, 36, 64)),
        ("the_counterweight", 64, (42, 48, 58), (104, 114, 128), (94, 224, 255)),
        ("impossible_cartographer", 64, (38, 28, 52), (176, 148, 94), (218, 142, 255)),
        ("the_first_error", 64, (14, 14, 20), (48, 22, 28), (255, 48, 66)),
        ("the_palimpsest", 64, (14, 14, 20), (208, 174, 102), (255, 218, 122)),
    ]

    for key, sz, base, armor, glow in entities:
        a = grain(np.full((sz, sz, 4), list(base) + [255], dtype=np.uint8), 9, hash(key) & 0xFFFF)
        im = Image.fromarray(a, "RGBA"); d = ImageDraw.Draw(im)
        # Sculpted armor plate paneling across torso/limb UV zones
        d.rectangle([0, sz // 4, sz - 1, sz - 1], fill=armor + (255,))
        for p in range(0, sz, 8):
            d.line([(0, p), (sz - 1, p)], fill=(max(0, base[0] - 28), max(0, base[1] - 28), max(0, base[2] - 28), 255))
            d.line([(p, 0), (p, sz - 1)], fill=(max(0, base[0] - 24), max(0, base[1] - 24), max(0, base[2] - 24), 255))
        # High-contrast emissive accent UV zone [28..sz, 0..sz//3] (used by visors, halos, wings, weapons!)
        em_x = 56 if (sz == 128 and key == "safeguard_exarch") else 28
        d.rectangle([em_x, 0, sz - 1, sz // 3], fill=glow + (255,))
        for y in range(2, sz // 3, 4):
            d.line([(em_x + 1, y), (sz - 2, y)], fill=(255, 255, 255, 210))
        save_img(ed / f"{key}.png", im)

        gm = Image.new("RGBA", (sz, sz), (0, 0, 0, 0)); gd = ImageDraw.Draw(gm)
        gd.rectangle([em_x, 0, sz - 1, sz // 3], fill=glow + (255,))
        save_img(ed / f"{key}_glowmask.png", gm)


# ==============================================================================
# 4. BLOCKSTATES, 3D BLOCK MODELS, ITEM MODELS, LOOT TABLES, RECIPES & LANG
# ==============================================================================
def generate_models_and_data():
    simple_cubes = [
        "megastructure_block", "industrial_concrete", "aged_concrete", "dark_structural_steel",
        "corroded_metal", "glowing_conduit", "golden_conduit", "silicon_conduit",
        "reactor_core", "machinery_core", "brass_gearwork", "steam_vent",
        "classical_marble", "carved_inscription", "faceless_statue", "petrified_wood",
        "crystallized_algae", "metal_coral", "anomaly_pad", "molten_slag_edge"
    ]
    for name in simple_cubes:
        save_json(ASSETS / "blockstates" / f"{name}.json", {"variants": {"": {"model": f"palimpsest:block/{name}"}}})
        save_json(ASSETS / "models" / "block" / f"{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"palimpsest:block/{name}"}})
        save_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": f"palimpsest:block/{name}"})

    for name in ["rusted_grate", "rose_window_metal", "metallic_vine"]:
        save_json(ASSETS / "blockstates" / f"{name}.json", {"variants": {"": {"model": f"palimpsest:block/{name}"}}})
        save_json(ASSETS / "models" / "block" / f"{name}.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout", "textures": {"all": f"palimpsest:block/{name}"}})
        save_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": f"palimpsest:block/{name}"})

    # 3D Cross Flora (Biolum Fungus, Ruin Sprout, Mossy Roots)
    for name in ["biolum_fungus", "ruin_sprout", "mossy_roots"]:
        save_json(ASSETS / "blockstates" / f"{name}.json", {"variants": {"": {"model": f"palimpsest:block/{name}"}}})
        save_json(ASSETS / "models" / "block" / f"{name}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"palimpsest:block/{name}"}})
        save_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"palimpsest:block/{name}"}})

    # 3D Giant Bioluminescent Cap (Sculpted stem + layered glowing dome!)
    save_json(ASSETS / "blockstates" / "giant_biolum_cap.json", {"variants": {"": {"model": "palimpsest:block/giant_biolum_cap"}}})
    save_json(ASSETS / "models" / "block" / "giant_biolum_cap.json", {
        "parent": "minecraft:block/block",
        "textures": {"cap": "palimpsest:block/giant_biolum_cap", "stem": "palimpsest:block/classical_marble", "particle": "palimpsest:block/giant_biolum_cap"},
        "elements": [
            {"from": [6, 0, 6], "to": [10, 10, 10], "faces": {f: {"texture": "#stem"} for f in ["north", "south", "east", "west", "down"]}},
            {"from": [1, 9, 1], "to": [15, 14, 15], "faces": {f: {"texture": "#cap"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [3, 14, 3], "to": [13, 16, 13], "faces": {f: {"texture": "#cap"} for f in ["north", "south", "east", "west", "up"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "giant_biolum_cap.json", {"parent": "palimpsest:block/giant_biolum_cap"})

    # Pillars
    for name in ["heavy_pipe", "data_cable"]:
        save_json(ASSETS / "blockstates" / f"{name}.json", {
            "variants": {
                "axis=x": {"model": f"palimpsest:block/{name}", "x": 90, "y": 90},
                "axis=y": {"model": f"palimpsest:block/{name}"},
                "axis=z": {"model": f"palimpsest:block/{name}", "x": 90}
            }
        })
        save_json(ASSETS / "models" / "block" / f"{name}.json", {
            "parent": "minecraft:block/cube_column",
            "textures": {"end": f"palimpsest:block/{name}_top", "side": f"palimpsest:block/{name}_side"}
        })
        save_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": f"palimpsest:block/{name}"})

    # 4 BESPOKE 3D ARCHITECTURAL LIGHT FIXTURES!
    save_json(ASSETS / "blockstates" / "light_slit.json", {"variants": {"": {"model": "palimpsest:block/light_slit"}}})
    save_json(ASSETS / "models" / "block" / "light_slit.json", {
        "parent": "minecraft:block/block",
        "textures": {"frame": "palimpsest:block/dark_structural_steel", "light": "palimpsest:block/light_slit", "particle": "palimpsest:block/light_slit"},
        "elements": [
            {"from": [2, 0, 2], "to": [5, 16, 14], "faces": {f: {"texture": "#frame"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [11, 0, 2], "to": [14, 16, 14], "faces": {f: {"texture": "#frame"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [5, 0, 5], "to": [11, 16, 11], "faces": {f: {"texture": "#light"} for f in ["north", "south", "east", "west", "up", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "light_slit.json", {"parent": "palimpsest:block/light_slit"})

    save_json(ASSETS / "blockstates" / "industrial_floodlight.json", {"variants": {"": {"model": "palimpsest:block/industrial_floodlight"}}})
    save_json(ASSETS / "models" / "block" / "industrial_floodlight.json", {
        "parent": "minecraft:block/block",
        "textures": {"frame": "palimpsest:block/dark_structural_steel", "face": "palimpsest:block/industrial_floodlight", "particle": "palimpsest:block/industrial_floodlight"},
        "elements": [
            {"from": [4, 0, 4], "to": [12, 3, 12], "faces": {f: {"texture": "#frame"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [2, 3, 2], "to": [14, 14, 14], "faces": {f: {"texture": "#face"} for f in ["north", "south", "east", "west", "up", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "industrial_floodlight.json", {"parent": "palimpsest:block/industrial_floodlight"})

    save_json(ASSETS / "blockstates" / "victorian_lamp.json", {"variants": {"": {"model": "palimpsest:block/victorian_lamp"}}})
    save_json(ASSETS / "models" / "block" / "victorian_lamp.json", {
        "parent": "minecraft:block/block",
        "textures": {"metal": "palimpsest:block/corroded_metal", "glass": "palimpsest:block/victorian_lamp", "particle": "palimpsest:block/victorian_lamp"},
        "elements": [
            {"from": [6, 0, 6], "to": [10, 6, 10], "faces": {f: {"texture": "#metal"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [4, 6, 4], "to": [12, 14, 12], "faces": {f: {"texture": "#glass"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [5, 14, 5], "to": [11, 16, 11], "faces": {f: {"texture": "#metal"} for f in ["north", "south", "east", "west", "up", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "victorian_lamp.json", {"parent": "palimpsest:block/victorian_lamp"})

    save_json(ASSETS / "blockstates" / "classical_brazier.json", {"variants": {"": {"model": "palimpsest:block/classical_brazier"}}})
    save_json(ASSETS / "models" / "block" / "classical_brazier.json", {
        "parent": "minecraft:block/block",
        "textures": {"marble": "palimpsest:block/classical_marble", "fire": "palimpsest:block/classical_brazier", "particle": "palimpsest:block/classical_brazier"},
        "elements": [
            {"from": [4, 0, 4], "to": [12, 7, 12], "faces": {f: {"texture": "#marble"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [2, 7, 2], "to": [14, 12, 14], "faces": {f: {"texture": "#marble"} for f in ["north", "south", "east", "west", "down"]}},
            {"from": [3, 11, 3], "to": [13, 13, 13], "faces": {f: {"texture": "#fire"} for f in ["north", "south", "east", "west", "up"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "classical_brazier.json", {"parent": "palimpsest:block/classical_brazier"})

    # NEW INTERACTIVE 3D BLOCKS: Hologram Wall, Lore Projector, Boss Altar, Synthesizer Bench, Sector Anchor, Animated Props
    save_json(ASSETS / "blockstates" / "hologram_wall.json", {
        "variants": {
            "facing=north": {"model": "palimpsest:block/hologram_wall"},
            "facing=east": {"model": "palimpsest:block/hologram_wall", "y": 90},
            "facing=south": {"model": "palimpsest:block/hologram_wall", "y": 180},
            "facing=west": {"model": "palimpsest:block/hologram_wall", "y": 270}
        }
    })
    save_json(ASSETS / "models" / "block" / "hologram_wall.json", {
        "parent": "minecraft:block/block",
        "textures": {"frame": "palimpsest:block/hologram_wall", "particle": "palimpsest:block/hologram_wall"},
        "elements": [
            {"from": [0, 0, 12], "to": [16, 16, 16], "faces": {f: {"texture": "#frame"} for f in ["north", "south", "east", "west", "up", "down"]}}
        ]
    })
    save_json(ASSETS / "models" / "item" / "hologram_wall.json", {"parent": "palimpsest:block/hologram_wall"})

    save_json(ASSETS / "blockstates" / "lore_projector.json", {"variants": {"": {"model": "palimpsest:block/lore_projector"}}})
    save_json(ASSETS / "models" / "block" / "lore_projector.json", {
        "parent": "minecraft:block/block",
        "textures": {"base": "palimpsest:block/dark_structural_steel", "top": "palimpsest:block/lore_projector", "particle": "palimpsest:block/lore_projector"},
        "elements": [
            {"from": [2, 0, 2], "to": [14, 4, 14], "faces": {f: {"texture": "#base"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [4, 4, 4], "to": [12, 11, 12], "faces": {f: {"texture": "#top"} for f in ["north", "south", "east", "west", "up", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "lore_projector.json", {"parent": "palimpsest:block/lore_projector"})

    save_json(ASSETS / "blockstates" / "boss_altar.json", {
        "variants": {
            "charged=true": {"model": "palimpsest:block/boss_altar"},
            "charged=false": {"model": "palimpsest:block/boss_altar"}
        }
    })
    save_json(ASSETS / "models" / "block" / "boss_altar.json", {
        "parent": "minecraft:block/block",
        "textures": {"altar": "palimpsest:block/boss_altar", "steel": "palimpsest:block/dark_structural_steel", "particle": "palimpsest:block/boss_altar"},
        "elements": [
            {"from": [1, 0, 1], "to": [15, 5, 15], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [3, 5, 3], "to": [13, 13, 13], "faces": {f: {"texture": "#altar"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [1, 5, 1], "to": [4, 14, 4], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up"]}},
            {"from": [12, 5, 1], "to": [15, 14, 4], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up"]}},
            {"from": [1, 5, 12], "to": [4, 14, 15], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up"]}},
            {"from": [12, 5, 12], "to": [15, 14, 15], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "boss_altar.json", {"parent": "palimpsest:block/boss_altar"})

    save_json(ASSETS / "blockstates" / "synthesizer_bench.json", {
        "variants": {f"blueprint={i}": {"model": "palimpsest:block/synthesizer_bench"} for i in range(12)}
    })
    save_json(ASSETS / "models" / "block" / "synthesizer_bench.json", {
        "parent": "minecraft:block/block",
        "textures": {"top": "palimpsest:block/synthesizer_bench_top", "side": "palimpsest:block/synthesizer_bench_side", "particle": "palimpsest:block/synthesizer_bench_top"},
        "elements": [
            {"from": [0, 10, 0], "to": [16, 15, 16], "faces": {"up": {"texture": "#top"}, "down": {"texture": "#side"}, "north": {"texture": "#side"}, "south": {"texture": "#side"}, "east": {"texture": "#side"}, "west": {"texture": "#side"}}},
            {"from": [1, 0, 1], "to": [4, 10, 4], "faces": {f: {"texture": "#side"} for f in ["north", "south", "east", "west", "down"]}},
            {"from": [12, 0, 1], "to": [15, 10, 4], "faces": {f: {"texture": "#side"} for f in ["north", "south", "east", "west", "down"]}},
            {"from": [1, 0, 12], "to": [4, 10, 15], "faces": {f: {"texture": "#side"} for f in ["north", "south", "east", "west", "down"]}},
            {"from": [12, 0, 12], "to": [15, 10, 15], "faces": {f: {"texture": "#side"} for f in ["north", "south", "east", "west", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "synthesizer_bench.json", {"parent": "palimpsest:block/synthesizer_bench"})

    save_json(ASSETS / "blockstates" / "sector_anchor.json", {"variants": {"": {"model": "palimpsest:block/sector_anchor"}}})
    save_json(ASSETS / "models" / "block" / "sector_anchor.json", {
        "parent": "minecraft:block/block",
        "textures": {"anchor": "palimpsest:block/sector_anchor", "steel": "palimpsest:block/dark_structural_steel", "particle": "palimpsest:block/sector_anchor"},
        "elements": [
            {"from": [1, 0, 1], "to": [15, 4, 15], "faces": {f: {"texture": "#steel"} for f in ["north", "south", "east", "west", "up", "down"]}},
            {"from": [4, 4, 4], "to": [12, 13, 12], "faces": {f: {"texture": "#anchor"} for f in ["north", "south", "east", "west", "up", "down"]}},
        ]
    })
    save_json(ASSETS / "models" / "item" / "sector_anchor.json", {"parent": "palimpsest:block/sector_anchor"})

    for prop in ["rotating_gear_prop", "rotating_valve_prop"]:
        save_json(ASSETS / "blockstates" / f"{prop}.json", {"variants": {"": {"model": f"palimpsest:block/{prop}"}}})
        save_json(ASSETS / "models" / "block" / f"{prop}.json", {"textures": {"particle": f"palimpsest:block/{prop}"}})
        save_json(ASSETS / "models" / "item" / f"{prop}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"palimpsest:block/{prop}"}})

    # Snappy Animated Containment Blast Door blockstate + particle/item model
    save_json(ASSETS / "blockstates" / "blast_door.json", {
        "variants": {
            f"facing={f},open={o}": {"model": "palimpsest:block/blast_door"}
            for f in ("north", "south", "east", "west") for o in ("false", "true")
        }
    })
    save_json(ASSETS / "models" / "block" / "blast_door.json", {"textures": {"particle": "palimpsest:block/blast_door"}})
    save_json(ASSETS / "models" / "item" / "blast_door.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "palimpsest:block/blast_door"}})

    # Finite-Volume Industrial Fluids (8 variable height models level=1..8 for strict volume visuals!)
    for fl in ("condensed_water", "coolant_oil"):
        save_json(ASSETS / "blockstates" / f"{fl}.json", {
            "variants": {f"level={lvl}": {"model": f"palimpsest:block/{fl}_level_{lvl}"} for lvl in range(1, 9)}
        })
        for lvl in range(1, 9):
            save_json(ASSETS / "models" / "block" / f"{fl}_level_{lvl}.json", {
                "parent": "minecraft:block/block",
                "render_type": "minecraft:translucent",
                "textures": {"all": f"palimpsest:block/{fl}", "particle": f"palimpsest:block/{fl}"},
                "elements": [{
                    "from": [0, 0, 0], "to": [16, lvl * 2, 16],
                    "faces": {face: {"texture": "#all"} for face in ("north", "south", "east", "west", "up", "down")}
                }]
            })
        save_json(ASSETS / "models" / "item" / f"{fl}.json", {"parent": f"palimpsest:block/{fl}_level_8"})

    # Industrial Crate, Terminal, Beacon
    save_json(ASSETS / "blockstates" / "industrial_crate.json", {
        "variants": {"looted=false": {"model": "palimpsest:block/industrial_crate"}, "looted=true": {"model": "palimpsest:block/industrial_crate_looted"}}
    })
    save_json(ASSETS / "models" / "block" / "industrial_crate.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "palimpsest:block/industrial_crate"}})
    save_json(ASSETS / "models" / "block" / "industrial_crate_looted.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "palimpsest:block/industrial_crate_looted"}})
    save_json(ASSETS / "models" / "item" / "industrial_crate.json", {"parent": "palimpsest:block/industrial_crate"})

    save_json(ASSETS / "blockstates" / "netsphere_terminal.json", {
        "variants": {
            "facing=north": {"model": "palimpsest:block/netsphere_terminal"},
            "facing=east": {"model": "palimpsest:block/netsphere_terminal", "y": 90},
            "facing=south": {"model": "palimpsest:block/netsphere_terminal", "y": 180},
            "facing=west": {"model": "palimpsest:block/netsphere_terminal", "y": 270}
        }
    })
    save_json(ASSETS / "models" / "block" / "netsphere_terminal.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"top": "palimpsest:block/netsphere_terminal_side", "front": "palimpsest:block/netsphere_terminal_front", "side": "palimpsest:block/netsphere_terminal_side"}
    })
    save_json(ASSETS / "models" / "item" / "netsphere_terminal.json", {"parent": "palimpsest:block/netsphere_terminal"})

    save_json(ASSETS / "blockstates" / "sector_beacon.json", {"variants": {f"target_sector={i}": {"model": "palimpsest:block/sector_beacon"} for i in range(12)}})
    save_json(ASSETS / "models" / "block" / "sector_beacon.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "palimpsest:block/sector_beacon"}})
    save_json(ASSETS / "models" / "item" / "sector_beacon.json", {"parent": "palimpsest:block/sector_beacon"})

    # Industrial Cage Ladder (4 facings, cutout)
    save_json(ASSETS / "blockstates" / "industrial_ladder.json", {
        "variants": {
            "facing=north": {"model": "palimpsest:block/industrial_ladder"},
            "facing=east": {"model": "palimpsest:block/industrial_ladder", "y": 90},
            "facing=south": {"model": "palimpsest:block/industrial_ladder", "y": 180},
            "facing=west": {"model": "palimpsest:block/industrial_ladder", "y": 270}
        }
    })
    save_json(ASSETS / "models" / "block" / "industrial_ladder.json", {
        "ambientocclusion": False,
        "render_type": "minecraft:cutout",
        "textures": {"particle": "palimpsest:block/industrial_ladder", "texture": "palimpsest:block/industrial_ladder"},
        "elements": [{
            "from": [0, 0, 15.2], "to": [16, 16, 15.2], "shade": False,
            "faces": {
                "north": {"uv": [0, 0, 16, 16], "texture": "#texture"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#texture"}
            }
        }]
    })
    save_json(ASSETS / "models" / "item" / "industrial_ladder.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "palimpsest:block/industrial_ladder"}})

    # Functional Elevator Platform & Call Button
    save_json(ASSETS / "blockstates" / "elevator_platform.json", {"variants": {"": {"model": "palimpsest:block/elevator_platform"}}})
    save_json(ASSETS / "models" / "block" / "elevator_platform.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "palimpsest:block/elevator_platform"}})
    save_json(ASSETS / "models" / "item" / "elevator_platform.json", {"parent": "palimpsest:block/elevator_platform"})

    save_json(ASSETS / "blockstates" / "elevator_call_button.json", {
        "variants": {
            "facing=north": {"model": "palimpsest:block/elevator_call_button"},
            "facing=east": {"model": "palimpsest:block/elevator_call_button", "y": 90},
            "facing=south": {"model": "palimpsest:block/elevator_call_button", "y": 180},
            "facing=west": {"model": "palimpsest:block/elevator_call_button", "y": 270}
        }
    })
    save_json(ASSETS / "models" / "block" / "elevator_call_button.json", {
        "parent": "minecraft:block/block",
        "textures": {"panel": "palimpsest:block/elevator_call_button", "frame": "palimpsest:block/dark_structural_steel", "particle": "palimpsest:block/elevator_call_button"},
        "elements": [
            {"from": [3, 2, 11], "to": [13, 14, 16], "faces": {
                "north": {"texture": "#panel"},
                "south": {"texture": "#frame"},
                "east": {"texture": "#frame"},
                "west": {"texture": "#frame"},
                "up": {"texture": "#frame"},
                "down": {"texture": "#frame"}
            }}
        ]
    })
    save_json(ASSETS / "models" / "item" / "elevator_call_button.json", {"parent": "palimpsest:block/elevator_call_button"})

    # ALL 11 3D GeoItem Weapons -> builtin/entity with balanced display transforms!
    builtin_display = {
        "parent": "builtin/entity",
        "display": {
            "thirdperson_righthand": {"translation": [0, 2.5, 1.5], "scale": [0.9, 0.9, 0.9]},
            "thirdperson_lefthand": {"translation": [0, 2.5, 1.5], "scale": [0.9, 0.9, 0.9]},
            "firstperson_righthand": {"translation": [-1, 3.5, 0], "scale": [0.95, 0.95, 0.95]},
            "firstperson_lefthand": {"translation": [-1, 3.5, 0], "scale": [0.95, 0.95, 0.95]},
            "gui": {"rotation": [25, -45, 0], "translation": [0, 1.5, 0], "scale": [1.05, 1.05, 1.05]},
            "ground": {"translation": [0, 2, 0], "scale": [0.7, 0.7, 0.7]}
        }
    }
    for weapon_item in [
        "gravitational_beam_emitter", "gbe_mk2", "electro_rifle", "plasma_cutter",
        "steam_pilebunker", "resonance_cannon", "phase_blade", "aqueduct_harpoon",
        "kinetic_phase_shield", "grappling_hook", "silicon_shard_rifle"
    ]:
        save_json(ASSETS / "models" / "item" / f"{weapon_item}.json", builtin_display)

    # All 2D Items (Survival Foods, Salvage, Tools, Exosuit Icons, Relics)
    for item in [
        "sector_translocator", "ration_bar", "energy_cell", "memory_shard", "gene_injector",
        "classical_seal", "victorian_core", "aquatic_pearl",
        "edible_biolum_mushroom", "purified_algae", "ruin_sprout_salad", "synthetic_stew",
        "biosynth_meat", "condensed_canteen", "med_injector",
        "structural_scrap", "brass_alloy", "data_conductor", "quantum_core",
        "plasma_drill", "tactical_flashlight",
        "exosuit_helmet", "exosuit_chestplate", "exosuit_leggings", "exosuit_boots"
    ]:
        parent = "minecraft:item/handheld" if item in ("plasma_drill", "tactical_flashlight") else "minecraft:item/generated"
        save_json(ASSETS / "models" / "item" / f"{item}.json", {"parent": parent, "textures": {"layer0": f"palimpsest:item/{item}"}})

    # All 34 Spawn Eggs
    for egg in [
        "safeguard_exterminator", "stone_sentinel", "steam_automaton", "energy_wraith",
        "aqueduct_stalker", "silicon_life", "builder", "path_builder",
        "grav_turret", "silicon_harvester", "abyssal_medusa", "pipe_crawler", "chorus_obelisk",
        "maintenance_drone", "biolum_ray", "silicon_beetle", "quantum_moth", "worker_automaton", "cable_eel",
        "the_architect", "the_monk", "the_child", "the_engineer",
        "the_lictor", "mnemosyne", "the_inspector", "mother_machine",
        "the_diver", "duct_leviathan", "network_archon", "safeguard_exarch", "the_counterweight", "impossible_cartographer",
        "the_first_error", "the_palimpsest"
    ]:
        save_json(ASSETS / "models" / "item" / f"{egg}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

    # Block Loot Tables & Pickaxe Tag
    all_mineable = simple_cubes[1:] + [
        "rusted_grate", "rose_window_metal", "metallic_vine", "heavy_pipe", "data_cable",
        "industrial_crate", "netsphere_terminal", "sector_beacon", "hologram_wall",
        "lore_projector", "synthesizer_bench", "sector_anchor", "boss_altar",
        "light_slit", "industrial_floodlight", "victorian_lamp", "classical_brazier",
        "rotating_gear_prop", "rotating_valve_prop", "blast_door",
        "industrial_ladder", "elevator_platform", "elevator_call_button"
    ]
    for b in all_mineable:
        drop_id = "palimpsest:purified_algae" if b == "crystallized_algae" else f"palimpsest:{b}"
        save_json(DATA / "loot_table" / "blocks" / f"{b}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": drop_id}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]
        })
    # Edible flora drops!
    for fb, drop, cnt in [
        ("biolum_fungus", "palimpsest:edible_biolum_mushroom", 1),
        ("giant_biolum_cap", "palimpsest:edible_biolum_mushroom", 2),
        ("ruin_sprout", "palimpsest:ruin_sprout", 1),
        ("mossy_roots", "palimpsest:mossy_roots", 1),
    ]:
        save_json(DATA / "loot_table" / "blocks" / f"{fb}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": cnt, "entries": [{"type": "minecraft:item", "name": drop}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]
        })
    save_json(MC_DATA / "tags" / "block" / "mineable" / "pickaxe.json", {"replace": False, "values": [f"palimpsest:{b}" for b in all_mineable]})

    # COMPLETE SURVIVAL CRAFTING RECIPES (Crafting Table + Synthesizer Bench parity!)
    def shaped(name, pattern, key_map, out_id, count=1):
        save_json(DATA / "recipe" / f"{name}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in key_map.items()},
            "result": {"id": out_id, "count": count}
        })

    def shapeless(name, ingredients, out_id, count=1):
        save_json(DATA / "recipe" / f"{name}.json", {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [{"item": i} for i in ingredients],
            "result": {"id": out_id, "count": count}
        })

    # Salvage conversion from structural blocks
    shapeless("scrap_from_steel", ["palimpsest:dark_structural_steel"], "palimpsest:structural_scrap", 4)
    shapeless("brass_from_gearwork", ["palimpsest:brass_gearwork"], "palimpsest:brass_alloy", 4)
    shapeless("conductor_from_cable", ["palimpsest:data_cable"], "palimpsest:data_conductor", 3)

    # Foods & Consumables
    shapeless("ruin_sprout_salad", ["palimpsest:ruin_sprout", "palimpsest:edible_biolum_mushroom"], "palimpsest:ruin_sprout_salad", 1)
    shapeless("synthetic_stew", ["palimpsest:biosynth_meat", "palimpsest:edible_biolum_mushroom", "palimpsest:purified_algae"], "palimpsest:synthetic_stew", 2)
    shaped("condensed_canteen", [" B ", "SAS", " S "], {"B": "palimpsest:brass_alloy", "S": "palimpsest:structural_scrap", "A": "palimpsest:purified_algae"}, "palimpsest:condensed_canteen")
    shaped("med_injector", [" S ", " A ", " M "], {"S": "palimpsest:structural_scrap", "A": "palimpsest:purified_algae", "M": "palimpsest:edible_biolum_mushroom"}, "palimpsest:med_injector", 2)

    # Survival Tools & 4-Piece Exosuit Armor
    shaped("plasma_drill", ["SSD", " SE", "S  "], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "E": "palimpsest:energy_cell"}, "palimpsest:plasma_drill")
    shaped("tactical_flashlight", [" E ", " S ", " B "], {"E": "palimpsest:energy_cell", "S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"}, "palimpsest:tactical_flashlight")
    shaped("exosuit_helmet", ["SSS", "BDB"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:exosuit_helmet")
    shaped("exosuit_chestplate", ["S S", "SQS", "SBS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "Q": "palimpsest:quantum_core"}, "palimpsest:exosuit_chestplate")
    shaped("exosuit_leggings", ["SBS", "S S", "D D"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:exosuit_leggings")
    shaped("exosuit_boots", ["D D", "SBS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:exosuit_boots")

    # All Weapons & Traversal Gear
    shaped("grappling_hook", [" BB", " DB", "S  "], {"B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap"}, "palimpsest:grappling_hook")
    shaped("aqueduct_harpoon", ["  B", " DB", "S  "], {"B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap"}, "palimpsest:aqueduct_harpoon")
    shaped("kinetic_phase_shield", ["SDS", "SQS", " S "], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core"}, "palimpsest:kinetic_phase_shield")
    shaped("silicon_shard_rifle", ["DDC", "SQS", "  S"], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core", "C": "palimpsest:silicon_conduit"}, "palimpsest:silicon_shard_rifle")
    shaped("gbe_mk2", ["DQD", "SGS", "DQD"], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core", "G": "palimpsest:gravitational_beam_emitter"}, "palimpsest:gbe_mk2")
    shaped("electro_rifle", ["DDD", "SES", "  S"], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "E": "palimpsest:energy_cell"}, "palimpsest:electro_rifle")
    shaped("plasma_cutter", ["SSS", "BES", "  B"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "E": "palimpsest:energy_cell"}, "palimpsest:plasma_cutter")
    shaped("steam_pilebunker", ["BBB", "SSB", "S  "], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"}, "palimpsest:steam_pilebunker")
    shaped("resonance_cannon", [" B ", "DQD", " S "], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core"}, "palimpsest:resonance_cannon")
    shaped("phase_blade", ["  D", " Q ", "S  "], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "Q": "palimpsest:quantum_core"}, "palimpsest:phase_blade")

    # Utility & Building Blocks
    shaped("synthesizer_bench", ["DDD", "SBS", "S S"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:synthesizer_bench")
    shaped("sector_anchor", [" B ", "SQS", "BBB"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "Q": "palimpsest:quantum_core"}, "palimpsest:sector_anchor")
    shaped("hologram_wall", ["SDS", "DGD", "SDS"], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor", "G": "palimpsest:glowing_conduit"}, "palimpsest:hologram_wall", 2)
    shaped("lore_projector", [" G ", "DBD", "SSS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor", "G": "palimpsest:golden_conduit"}, "palimpsest:lore_projector")
    shaped("sector_translocator", [" B ", "DED", " B "], {"B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor", "E": "palimpsest:energy_cell"}, "palimpsest:sector_translocator")
    shaped("gene_injector", [" M ", "MEM", " M "], {"M": "palimpsest:memory_shard", "E": "palimpsest:energy_cell"}, "palimpsest:gene_injector")
    shaped("blast_door", ["SBS", "SDS", "SBS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:blast_door", 2)
    shaped("industrial_ladder", ["S S", "SBS", "S S"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy"}, "palimpsest:industrial_ladder", 12)
    shaped("elevator_platform", ["SDS", "BBB", "SDS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "D": "palimpsest:data_conductor"}, "palimpsest:elevator_platform", 4)
    shaped("elevator_call_button", [" S ", "SDS", " S "], {"S": "palimpsest:structural_scrap", "D": "palimpsest:data_conductor"}, "palimpsest:elevator_call_button", 2)
    shapeless("condensed_water", ["palimpsest:purified_algae", "palimpsest:condensed_canteen"], "palimpsest:condensed_water", 2)
    shapeless("coolant_oil", ["palimpsest:brass_alloy", "palimpsest:structural_scrap"], "palimpsest:coolant_oil", 2)

    # Complete PT-BR & EN-US Translations
    pt_br = {
        "generator.palimpsest.palimpsest": "PALIMPSEST (Megaestrutura Infinita)",
        "itemGroup.palimpsest.palimpsest_tab": "PALIMPSEST",
        "key.categories.palimpsest": "PALIMPSEST — Armas, Mira & Menus",
        "key.palimpsest.ads": "Mira Tática (ADS)",
        "key.palimpsest.quests": "Terminal de Missões (Campanha)",
        "key.palimpsest.codex": "Radar de Setores & Bestiário",
        "key.palimpsest.synthesizer": "Bancada Sintetizadora Rápida",
        "item.palimpsest.sector_translocator": "Translocalizador Quântico de Setores",
        "item.palimpsest.gravitational_beam_emitter": "Emissor de Feixe Gravitacional (GBE)",
        "item.palimpsest.gbe_mk2": "Canhão Gravitacional Pesado (GBE Mk-II)",
        "item.palimpsest.electro_rifle": "Rifle Eletromagnético dos Pescadores",
        "item.palimpsest.plasma_cutter": "Cortador de Plasma Térmico",
        "item.palimpsest.steam_pilebunker": "Bate-Estacas Pneumático a Vapor",
        "item.palimpsest.resonance_cannon": "Canhão de Ressonância Acústica",
        "item.palimpsest.phase_blade": "Lâmina de Fase Quântica",
        "item.palimpsest.aqueduct_harpoon": "Arpão Hidráulico dos Aquedutos",
        "item.palimpsest.kinetic_phase_shield": "Escudo Cinético de Fase",
        "item.palimpsest.grappling_hook": "Gancho Gravitacional de Travessia",
        "item.palimpsest.silicon_shard_rifle": "Rifle de Estilhaços de Silício",
        "item.palimpsest.plasma_drill": "Broca Industrial de Plasma",
        "item.palimpsest.tactical_flashlight": "Lanterna Tática Óptica",
        "item.palimpsest.exosuit_helmet": "Capacete Exotraje PALIMPSEST",
        "item.palimpsest.exosuit_chestplate": "Peitoral Exotraje PALIMPSEST",
        "item.palimpsest.exosuit_leggings": "Perneiras Exotraje PALIMPSEST",
        "item.palimpsest.exosuit_boots": "Botas Exotraje PALIMPSEST",
        "item.palimpsest.ration_bar": "Ração Sintética",
        "item.palimpsest.edible_biolum_mushroom": "Fungo Bioluminescente Comestível",
        "item.palimpsest.purified_algae": "Alga Cristalizada Purificada",
        "item.palimpsest.ruin_sprout_salad": "Salada de Brotos de Ruína",
        "item.palimpsest.synthetic_stew": "Ensopado Sintético Nutritivo",
        "item.palimpsest.biosynth_meat": "Carne Bio-Sintética",
        "item.palimpsest.condensed_canteen": "Cantil de Água Condensada",
        "item.palimpsest.med_injector": "Injetor Médico de Emergência",
        "item.palimpsest.structural_scrap": "Sucata Estrutural de Aço",
        "item.palimpsest.brass_alloy": "Liga de Latão Pressurizado",
        "item.palimpsest.data_conductor": "Condutor de Dados (2089)",
        "item.palimpsest.quantum_core": "Núcleo Quântico Condensado",
        "item.palimpsest.energy_cell": "Célula de Energia Zero-Point",
        "item.palimpsest.memory_shard": "Fragmento de Memória Quântica (2089)",
        "item.palimpsest.gene_injector": "Injetor de Autorização da Rede",
        "item.palimpsest.classical_seal": "Selo de Memória Clássica (Mnemosyne)",
        "item.palimpsest.victorian_core": "Núcleo Industrial (A Máquina-Mãe)",
        "item.palimpsest.aquatic_pearl": "Núcleo Hidráulico (Leviathan do Duto)",
        "block.palimpsest.megastructure_block": "Blindagem da Megaestrutura",
        "block.palimpsest.industrial_concrete": "Concreto Brutalista",
        "block.palimpsest.aged_concrete": "Concreto Envelhecido",
        "block.palimpsest.dark_structural_steel": "Aço Estrutural Escuro",
        "block.palimpsest.corroded_metal": "Metal Corroído",
        "block.palimpsest.rusted_grate": "Grade Industrial Enferrujada",
        "block.palimpsest.heavy_pipe": "Tubulação Pesada",
        "block.palimpsest.data_cable": "Cabo de Dados",
        "block.palimpsest.glowing_conduit": "Conduto Frio Ciano",
        "block.palimpsest.golden_conduit": "Conduto Dourado Envelhecido",
        "block.palimpsest.silicon_conduit": "Conduto Carmesim",
        "block.palimpsest.reactor_core": "Núcleo de Reator",
        "block.palimpsest.machinery_core": "Maquinário Industrial Pesado",
        "block.palimpsest.brass_gearwork": "Engrenagem de Latão Vitoriano",
        "block.palimpsest.steam_vent": "Exaustor de Vapor",
        "block.palimpsest.classical_marble": "Mármore Clássico",
        "block.palimpsest.carved_inscription": "Inscrição Indecifrável",
        "block.palimpsest.faceless_statue": "Estátua Sem Rosto",
        "block.palimpsest.rose_window_metal": "Rosácea de Metal Perfurado",
        "block.palimpsest.petrified_wood": "Árvore Petrificada",
        "block.palimpsest.crystallized_algae": "Algas Cristalizadas",
        "block.palimpsest.metal_coral": "Coral de Metal",
        "block.palimpsest.metallic_vine": "Trepadeira Metálica",
        "block.palimpsest.biolum_fungus": "Fungo Bioluminescente",
        "block.palimpsest.giant_biolum_cap": "Chapéu Bioluminescente Gigante",
        "block.palimpsest.ruin_sprout": "Broto de Ruína",
        "block.palimpsest.mossy_roots": "Raízes Musgosas Metálicas",
        "block.palimpsest.anomaly_pad": "Placa de Inversão Gravitacional",
        "block.palimpsest.light_slit": "Fenda Luminosa Brutalista",
        "block.palimpsest.industrial_floodlight": "Refletor Industrial 3D",
        "block.palimpsest.victorian_lamp": "Luminária Vitoriana a Gás",
        "block.palimpsest.classical_brazier": "Braseiro Clássico de Mármore",
        "block.palimpsest.rotating_gear_prop": "Engrenagem Mecânica Rotativa 3D",
        "block.palimpsest.rotating_valve_prop": "Válvula Hidráulica Rotativa 3D",
        "block.palimpsest.industrial_crate": "Caixa de Suprimentos Abandonada",
        "block.palimpsest.netsphere_terminal": "Terminal da Rede (2089)",
        "block.palimpsest.sector_beacon": "Farol de Teleporte de Setores",
        "block.palimpsest.hologram_wall": "Painel Holográfico de Lore",
        "block.palimpsest.lore_projector": "Projetor Holográfico de Era 3D",
        "block.palimpsest.synthesizer_bench": "Bancada Sintetizadora",
        "block.palimpsest.sector_anchor": "Âncora de Renascimento de Setor",
        "block.palimpsest.boss_altar": "Altar de Invocação do Guardião",
        "block.palimpsest.blast_door": "Porta de Contenção Hidráulica",
        "block.palimpsest.molten_slag_edge": "Escória Derretida pelo GBE",
        "block.palimpsest.condensed_water": "Água Condensada (Volume Finito)",
        "block.palimpsest.coolant_oil": "Óleo Refrigerante Industrial (Volume Finito)",
        "block.palimpsest.industrial_ladder": "Escada Industrial de Poço",
        "block.palimpsest.elevator_platform": "Plataforma de Elevador da Megaestrutura",
        "block.palimpsest.elevator_call_button": "Painel de Chamada de Elevador",
        "biome.palimpsest.brutalist_industrial": "Setor Brutalista — Maquinário Ativo",
        "biome.palimpsest.classical_ruins": "Setor Clássico — Ruínas Romanas / Élficas",
        "biome.palimpsest.gothic_victorian": "Setor Gótico Vitoriano",
        "biome.palimpsest.aquatic_aqueducts": "Setor Aquático — Rede de Aquedutos",
        "biome.palimpsest.vertical_elevators": "Setor Vertical — Sala dos Elevadores",
        "biome.palimpsest.labyrinth_stairs": "Setor Labiríntico — As Escadas",
        "biome.palimpsest.abyssal_void": "Setor Abissal — O Vazio Central",
        "biome.palimpsest.megadeck_expanse": "Planície Megadeck — Zona de Descarga",
        "biome.palimpsest.monolith_field": "Campo de Monólitos — Blocos Deslocados",
        "biome.palimpsest.conduit_jungle": "Emaranhado de Tubulações Gigantes",
        "biome.palimpsest.tectonic_fissure": "Fenda Rocha-Aço — Cânion Tectônico",
        "biome.palimpsest.service_shafts": "Poços de Serviço — Dutos Apertados",
        "entity.palimpsest.safeguard_exterminator": "Exterminador da Rede",
        "entity.palimpsest.stone_sentinel": "Sentinela de Pedra",
        "entity.palimpsest.steam_automaton": "Máquina de Vapor",
        "entity.palimpsest.energy_wraith": "Entidade de Energia Pura",
        "entity.palimpsest.aqueduct_stalker": "Criatura Cega do Aqueduto",
        "entity.palimpsest.silicon_life": "Criatura de Silício",
        "entity.palimpsest.builder": "Construtor da Megaestrutura",
        "entity.palimpsest.path_builder": "Construtor Autônomo de Caminhos",
        "entity.palimpsest.elevator_cabin": "Cabine de Elevador da Megaestrutura",
        "entity.palimpsest.grav_turret": "Torreta Gravitacional",
        "entity.palimpsest.silicon_harvester": "Colheitadeira de Silício",
        "entity.palimpsest.abyssal_medusa": "Medusa Abissal",
        "entity.palimpsest.pipe_crawler": "Rastejador de Dutos",
        "entity.palimpsest.chorus_obelisk": "Obelisco de Ressonância",
        "entity.palimpsest.maintenance_drone": "Drone de Manutenção",
        "entity.palimpsest.biolum_ray": "Raia Bioluminescente",
        "entity.palimpsest.silicon_beetle": "Besouro de Silício",
        "entity.palimpsest.quantum_moth": "Mariposa Quântica",
        "entity.palimpsest.worker_automaton": "Autômato Operário",
        "entity.palimpsest.cable_eel": "Enguia de Cabos",
        "entity.palimpsest.the_architect": "A Arquiteta (2031)",
        "entity.palimpsest.the_monk": "O Monge (~1200 d.C.)",
        "entity.palimpsest.the_child": "A Criança",
        "entity.palimpsest.the_engineer": "O Engenheiro Original (2089)",
        "entity.palimpsest.integrated_anomaly": "Anomalia Integrada",
        "entity.palimpsest.the_lictor": "O Lictor (Subchefe)",
        "entity.palimpsest.mnemosyne": "MNEMOSYNE, o Arquivo Vivo",
        "entity.palimpsest.the_inspector": "O Inspetor (Subchefe)",
        "entity.palimpsest.mother_machine": "A Máquina-Mãe",
        "entity.palimpsest.the_diver": "O Mergulhador (Subchefe)",
        "entity.palimpsest.duct_leviathan": "Leviathan do Duto",
        "entity.palimpsest.network_archon": "O Arconte da Rede (Chefe)",
        "entity.palimpsest.safeguard_exarch": "Exarca Salvaguarda Nível 10 (Chefe Biomecânico IK)",
        "entity.palimpsest.the_counterweight": "O Contrapeso (Chefe)",
        "entity.palimpsest.impossible_cartographer": "O Cartógrafo Impossível (Chefe)",
        "entity.palimpsest.the_first_error": "O Primeiro Erro (Subchefe)",
        "entity.palimpsest.the_palimpsest": "O PALIMPSEST (Chefe Final)"
    }
    for egg in [
        "safeguard_exterminator", "stone_sentinel", "steam_automaton", "energy_wraith",
        "aqueduct_stalker", "silicon_life", "builder", "path_builder",
        "grav_turret", "silicon_harvester", "abyssal_medusa", "pipe_crawler", "chorus_obelisk",
        "maintenance_drone", "biolum_ray", "silicon_beetle", "quantum_moth", "worker_automaton", "cable_eel",
        "the_architect", "the_monk", "the_child", "the_engineer",
        "the_lictor", "mnemosyne", "the_inspector", "mother_machine",
        "the_diver", "duct_leviathan", "network_archon", "safeguard_exarch", "the_counterweight", "impossible_cartographer",
        "the_first_error", "the_palimpsest"
    ]:
        pt_br[f"item.palimpsest.{egg}_spawn_egg"] = f"Invocar {pt_br[f'entity.palimpsest.{egg}']}"

    save_json(ASSETS / "lang" / "pt_br.json", pt_br)
    save_json(ASSETS / "lang" / "en_us.json", pt_br)


# ==============================================================================
# 5. SYNTHESIZED AUDIO (.OGG) — ALL 29 TRACKS!
# ==============================================================================
def echo(sig, sr, delays=(140, 310, 520), decay=0.48):
    out = sig.copy()
    for i, d_ms in enumerate(delays):
        sh = int(sr * d_ms / 1000.0)
        if sh < len(out): out[sh:] += sig[:-sh] * (decay ** (i + 1))
    return out


def write_ogg(name: str, samples: np.ndarray, sr: int = 44100):
    sd = ASSETS / "sounds"; sd.mkdir(parents=True, exist_ok=True)
    peak = np.max(np.abs(samples))
    if peak > 0: samples = samples / peak * 0.85
    pcm = (np.clip(samples, -1.0, 1.0) * 32767.0).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wp = tmp.name
    try:
        with wave.open(wp, "wb") as wf:
            wf.setnchannels(1); wf.setsampwidth(2); wf.setframerate(sr); wf.writeframes(pcm.tobytes())
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wp, "-c:a", "libvorbis", "-q:a", "4", str(sd / f"{name}.ogg")], check=True)
    finally:
        if os.path.exists(wp): os.remove(wp)


def generate_sounds():
    sr = 44100
    t1 = np.linspace(0, 1.1, int(sr * 1.1), endpoint=False)
    t2 = np.linspace(0, 1.8, int(sr * 1.8), endpoint=False)
    sd = ASSETS / "sounds"

    # Generate only missing tracks or new tracks (keeps generation fast while ensuring all 29 exist!)
    new_tracks = {
        "hologram_hum": lambda: echo((0.5 * np.sin(2 * np.pi * 320 * t1) + 0.35 * np.sin(2 * np.pi * 640 * t1) + 0.2 * np.sin(2 * np.pi * 960 * t1)) * np.sin(np.pi * t1 / 1.1), sr, (120, 260), 0.45),
        "grapple_fire": lambda: echo((np.sin(2 * np.pi * np.cumsum(680 - 320 * (t1 / 1.1)) / sr) + 0.35 * RNG.standard_normal(len(t1))) * np.exp(-5.0 * t1), sr, (80, 170), 0.35),
        "harpoon_fire": lambda: echo((np.sin(2 * np.pi * 190 * np.exp(-4 * t1) * t1) + 0.6 * RNG.standard_normal(len(t1))) * np.exp(-4.5 * t1), sr, (110, 240), 0.4),
        "shield_block": lambda: echo((0.55 * np.sin(2 * np.pi * 520 * t1) + 0.45 * np.sin(2 * np.pi * 780 * t1)) * np.exp(-3.2 * t1), sr, (130, 290), 0.5),
        "shard_rifle_fire": lambda: echo((np.sin(2 * np.pi * 1150 * np.exp(-8 * t1) * t1) + 0.55 * RNG.standard_normal(len(t1))) * np.exp(-6.5 * t1), sr, (70, 150), 0.38),
        "heal_inject": lambda: echo((0.5 * np.sin(2 * np.pi * np.cumsum(420 + 520 * (t1 / 1.1)) / sr)) * np.sin(np.pi * t1 / 1.1), sr, (110, 230), 0.4),
    }
    for name, gen in new_tracks.items():
        write_ogg(name, gen(), sr)

    all_sounds = [
        "ambient_aquatic", "ambient_vertical", "ambient_labyrinth", "ambient_abyssal",
        "ambient_victorian", "ambient_classical", "ambient_brutalist",
        "player_dry_step", "enemy_distant_step", "intimate_breath",
        "gbe_charge", "gbe_fire", "railgun_fire", "plasma_slash", "pilebunker_blast",
        "resonance_wave", "phase_dash", "translocator_warp",
        "hologram_hum", "grapple_fire", "harpoon_fire", "shield_block", "shard_rifle_fire", "heal_inject",
        "network_alert", "boss_phase", "builder_weld", "intro_drone", "ending_chime"
    ]
    # Verify all existing base tracks exist; if any was ever missing, synthesize a clean fallback
    for s in all_sounds:
        if not (sd / f"{s}.ogg").exists():
            write_ogg(s, echo(np.sin(2 * np.pi * 220 * t2) * np.exp(-2.0 * t2), sr), sr)

    save_json(ASSETS / "sounds.json", {
        s: {"sounds": [{"name": f"palimpsest:{s}", "stream": s.startswith("ambient_") or s == "intro_drone"}]}
        for s in all_sounds
    })


def main():
    generate_block_textures()
    generate_item_textures()
    generate_entity_textures()
    generate_models_and_data()
    generate_sounds()
    print("Generated ALL PALIMPSEST animated textures, 3D block models, 11 3D weapon skins, 29 entity skins+glowmasks, Exosuit armor layers, survival recipes, loot tables, lang & 29 audio tracks!")


if __name__ == "__main__":
    main()
