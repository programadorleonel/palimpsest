#!/usr/bin/env python3
"""
LabPBR 1.3 Procedural PBR Map Generator (_n.png Normal + Height + AO, _s.png Smoothness + Metallic F0 + Emissive)
for PALIMPSEST (Iris Shaders / Complementary / BSL compatible).
Computes accurate Sobel height-to-normal tangent vectors using numpy across all megastructure block textures!
"""

from pathlib import Path
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
BLOCK_TEX_DIR = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest" / "textures" / "block"

METALLIC_KEYWORDS = ("steel", "metal", "pipe", "gear", "grate", "megastructure", "machinery", "vent", "crate", "door", "anchor", "altar", "bench", "projector", "beacon", "terminal", "cable", "coral", "rose")
EMISSIVE_KEYWORDS = ("conduit", "reactor", "light", "lamp", "brazier", "molten", "hologram", "biolum", "algae", "beacon", "anchor", "altar")
WET_KEYWORDS = ("water", "oil", "algae", "aged")


def generate_pbr_for_texture(png_path: Path):
    name = png_path.stem
    if name.endswith("_n") or name.endswith("_s") or name == "hologram_field":
        return False

    im = Image.open(png_path).convert("RGBA")
    arr = np.asarray(im, dtype=np.float32) / 255.0
    h, w, _ = arr.shape
    # If animated strip (h > w), process tile-by-tile so normal seam wraps cleanly per frame!
    frame_h = w if (h > w and h % w == 0) else h
    num_frames = h // frame_h

    n_out = np.zeros((h, w, 4), dtype=np.uint8)
    s_out = np.zeros((h, w, 4), dtype=np.uint8)

    is_metal = any(k in name for k in METALLIC_KEYWORDS)
    is_emissive = any(k in name for k in EMISSIVE_KEYWORDS)
    is_wet = any(k in name for k in WET_KEYWORDS)

    for fi in range(num_frames):
        tile = arr[fi * frame_h:(fi + 1) * frame_h, :, :]
        lum = 0.299 * tile[:, :, 0] + 0.587 * tile[:, :, 1] + 0.114 * tile[:, :, 2]
        alpha = tile[:, :, 3]

        # Sobel height gradients with wrap-around tiling
        p = np.pad(lum, 1, mode="wrap")
        gx = (p[:-2, 2:] + 2.0 * p[1:-1, 2:] + p[2:, 2:]) - (p[:-2, :-2] + 2.0 * p[1:-1, :-2] + p[2:, :-2])
        gy = (p[2:, :-2] + 2.0 * p[2:, 1:-1] + p[2:, 2:]) - (p[:-2, :-2] + 2.0 * p[:-2, 1:-1] + p[:-2, 2:])

        strength = 2.4 if is_metal else 1.8
        nx = -gx * strength
        ny = -gy * strength
        nz = np.ones_like(nx)
        inv_len = 1.0 / np.sqrt(nx * nx + ny * ny + nz * nz + 1e-6)
        nx *= inv_len
        ny *= inv_len

        # LabPBR 1.3 _n.png: R = normal.x, G = normal.y, B = AO, A = height
        ao = np.clip(0.55 + lum * 0.45, 0.2, 1.0)
        height = np.clip(lum * 0.85 + 0.1, 0.05, 1.0)
        nf = n_out[fi * frame_h:(fi + 1) * frame_h]
        nf[:, :, 0] = np.clip((nx * 0.5 + 0.5) * 255.0, 0, 255).astype(np.uint8)
        nf[:, :, 1] = np.clip((ny * 0.5 + 0.5) * 255.0, 0, 255).astype(np.uint8)
        nf[:, :, 2] = np.clip(ao * 255.0, 0, 255).astype(np.uint8)
        nf[:, :, 3] = np.where(alpha > 0.1, np.clip(height * 255.0, 1, 255), 255).astype(np.uint8)

        # LabPBR 1.3 _s.png: R = perceptual smoothness, G = F0/metallic (>=230 metal), B = porosity/SSS, A = emissive (0-254)
        smooth = np.clip((0.72 if is_wet else (0.58 if is_metal else 0.24)) + (lum - 0.5) * 0.28, 0.05, 0.96)
        f0 = np.full_like(lum, 234.0 if is_metal else (18.0 if is_wet else 10.0))
        porosity = np.full_like(lum, 0.0 if is_metal else (45.0 if is_wet else 90.0))
        if is_emissive:
            emissive = np.where(lum > 0.52, np.clip((lum - 0.45) * 440.0, 0, 254), 0.0)
        else:
            emissive = np.zeros_like(lum)

        sf = s_out[fi * frame_h:(fi + 1) * frame_h]
        sf[:, :, 0] = np.clip(smooth * 255.0, 0, 255).astype(np.uint8)
        sf[:, :, 1] = np.clip(f0, 0, 255).astype(np.uint8)
        sf[:, :, 2] = np.clip(porosity, 0, 255).astype(np.uint8)
        sf[:, :, 3] = np.where(emissive > 8, emissive, 255).astype(np.uint8)  # 255 = no emission in LabPBR 1.3!

    Image.fromarray(n_out, "RGBA").save(BLOCK_TEX_DIR / f"{name}_n.png", "PNG")
    Image.fromarray(s_out, "RGBA").save(BLOCK_TEX_DIR / f"{name}_s.png", "PNG")
    return True


def main():
    count = 0
    for p in sorted(BLOCK_TEX_DIR.glob("*.png")):
        if generate_pbr_for_texture(p):
            count += 1
    print(f"Generated LabPBR 1.3 Normal (_n.png) + Specular (_s.png) maps for {count} block textures ({count * 2} PBR files)!")


if __name__ == "__main__":
    main()
