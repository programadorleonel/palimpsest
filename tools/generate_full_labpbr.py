#!/usr/bin/env python3
"""
Generates 100% LabPBR 1.3 compliant normal (_n.png) and specular (_s.png) maps
for EVERY block texture in assets/palimpsest/textures/block/ (including all 96 previously uncovered
expansion blocks, flora, and animated texture strips with exact frame-aligned tile wrapping!).

LabPBR 1.3 channel encoding:
  _n.png:
    R = Normal X (0..255, 128=flat)
    G = Normal Y (0..255, 128=flat)
    B = Ambient Occlusion (0..255, 255=unoccluded)
    A = Heightmap for POM/Relief (1..255)
  _s.png:
    R = Perceptual Smoothness (0..255)
    G = F0 / Reflectance (0..229 dielectric, 230..254 metallic)
    B = Porosity / Subsurface Scattering (0..64 porosity, 65..255 SSS)
    A = Emissive Intensity (0..254; 255 treated as 0 in LabPBR 1.3!)
"""

import math
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX_DIR = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest" / "textures" / "block"


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(round(v))))


def classify_material(name: str):
    n = name.lower()
    if any(k in n for k in ("holo", "glitch", "strobe", "strip_light", "conduit", "beacon", "light_slit", "floodlight", "brazier", "lamp", "fluorescent", "reactor", "furnace", "capacitor", "star_block", "molten", "cyst", "zero_g", "download_crystal", "anomaly_pad")):
        return "emissive"
    if any(k in n for k in ("steel", "metal", "pipe", "brass", "copper", "gear", "boiler", "grate", "catwalk", "alloy", "machinery", "door", "elevator", "galvanized", "megadeck", "vent", "console", "server", "terminal", "crate", "valve", "barrier", "cable")):
        return "metal"
    if any(k in n for k in ("marble", "alabaster", "frieze", "mosaic", "statue", "inscription", "quartz")):
        return "marble"
    if any(k in n for k in ("water", "coolant", "liquid")):
        return "water"
    if any(k in n for k in ("flower", "lily", "orchid", "lotus", "kelp", "grass", "bell", "fern", "seaweed", "reed", "shroom", "thorn", "vine", "ivy", "moss", "clover", "blossom", "plant", "anemone", "sprout", "mushroom", "fungus", "algae", "coral", "root", "tendril", "spore", "bud", "stalk", "frond", "leaf", "bloom", "bulb", "bush", "cluster", "tuft", "herb", "creeper", "weed", "briar")):
        return "flora"
    return "concrete"


def generate_labpbr_pair(src_path: Path):
    stem = src_path.stem
    n_path = TEX_DIR / f"{stem}_n.png"
    s_path = TEX_DIR / f"{stem}_s.png"

    im = Image.open(src_path).convert("RGBA")
    w, h = im.size
    # Support animated texture strips frame-by-frame so tile borders wrap per frame!
    frame_h = w if (h > w and h % w == 0) else h
    num_frames = h // frame_h

    mat = classify_material(stem)
    px = im.load()

    n_img = Image.new("RGBA", (w, h))
    s_img = Image.new("RGBA", (w, h))
    npx = n_img.load()
    spx = s_img.load()

    # Smooth, photorealistic bevel strength (prevents noisy tin-foil shimmering on 32x32 textures!)
    strength = {"metal": 1.35, "concrete": 1.45, "marble": 0.95, "flora": 0.75, "emissive": 0.85, "water": 0.55}[mat]

    for f in range(num_frames):
        y0 = f * frame_h
        # Precompute height field for this frame
        raw_lum = [[0.0] * w for _ in range(frame_h)]
        sat = [[0.0] * w for _ in range(frame_h)]
        alp = [[0] * w for _ in range(frame_h)]
        for ly in range(frame_h):
            for lx in range(w):
                r, g, b, a = px[lx, y0 + ly]
                alp[ly][lx] = a
                l = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                mx = max(r, g, b) / 255.0
                mn = min(r, g, b) / 255.0
                s = 0.0 if mx < 1e-4 else (mx - mn) / mx
                raw_lum[ly][lx] = l
                sat[ly][lx] = s

        # Gentle 3x3 Gaussian pre-filter before Sobel so normal slopes are silky-smooth without pixel aliasing!
        lum = [[0.0] * w for _ in range(frame_h)]
        for ly in range(frame_h):
            ym = (ly - 1) % frame_h
            yp = (ly + 1) % frame_h
            for lx in range(w):
                xm = (lx - 1) % w
                xp = (lx + 1) % w
                lum[ly][lx] = (
                    raw_lum[ym][xm] + 2.0 * raw_lum[ym][lx] + raw_lum[ym][xp]
                    + 2.0 * raw_lum[ly][xm] + 4.0 * raw_lum[ly][lx] + 2.0 * raw_lum[ly][xp]
                    + raw_lum[yp][xm] + 2.0 * raw_lum[yp][lx] + raw_lum[yp][xp]
                ) / 16.0

        for ly in range(frame_h):
            ym = (ly - 1) % frame_h
            yp = (ly + 1) % frame_h
            for lx in range(w):
                xm = (lx - 1) % w
                xp = (lx + 1) % w

                # 3x3 Sobel gradient for crisp LabPBR normal relief
                tl, tc, tr = lum[ym][xm], lum[ym][lx], lum[ym][xp]
                ml, mc, mr = lum[ly][xm], lum[ly][lx], lum[ly][xp]
                bl, bc, br = lum[yp][xm], lum[yp][lx], lum[yp][xp]

                dx = (tr + 2.0 * mr + br) - (tl + 2.0 * ml + bl)
                dy = (bl + 2.0 * bc + br) - (tl + 2.0 * tc + tr)

                nx = -dx * strength
                ny = -dy * strength
                nz = 1.0
                inv_len = 1.0 / math.sqrt(nx * nx + ny * ny + nz * nz)
                nx *= inv_len
                ny *= inv_len

                # Local cavity AO (dark crevices lower AO)
                avg_nb = (tl + tc + tr + ml + mr + bl + bc + br) / 8.0
                ao = clamp(255 * max(0.35, min(1.0, 0.88 + (mc - avg_nb) * 1.4)))
                height_val = clamp(18 + mc * 237, 1, 255)

                npx[lx, y0 + ly] = (
                    clamp((nx * 0.5 + 0.5) * 255.0),
                    clamp((ny * 0.5 + 0.5) * 255.0),
                    ao,
                    height_val,
                )

                # LabPBR 1.3 Specular Map (_s.png)
                r, g, b, a = px[lx, y0 + ly]
                s_val = sat[ly][lx]
                bright_glow = (mc > 0.62 and s_val > 0.34) or (mc > 0.84 and mat == "emissive")

                if mat == "metal":
                    smooth = clamp(120 + mc * 95)
                    f0 = clamp(232 + (1 if "copper" in stem or "brass" in stem else 0))  # Metallic LabPBR F0 >= 230
                    porosity = 0
                    emissive = clamp(195 * mc) if bright_glow else 0
                elif mat == "marble":
                    smooth = clamp(115 + mc * 75)
                    f0 = 18  # Polished stone dielectric F0 ~ 7%
                    porosity = 12
                    emissive = clamp(160 * mc) if (s_val > 0.45 and mc > 0.68) else 0
                elif mat == "emissive":
                    smooth = clamp(165 + mc * 70)
                    f0 = 24
                    porosity = 0
                    emissive = clamp(95 + mc * 155, 0, 254) if (mc > 0.35 or s_val > 0.25) else 28
                elif mat == "flora":
                    smooth = clamp(65 + mc * 60)
                    f0 = 10
                    porosity = 140  # LabPBR Subsurface Scattering for foliage!
                    emissive = clamp(175 * mc, 0, 240) if (a > 40 and (mc > 0.56 and s_val > 0.30)) else 0
                elif mat == "water":
                    smooth = 245
                    f0 = 6
                    porosity = 0
                    emissive = 24
                else:  # brutalist concrete / stone / ash
                    smooth = clamp(28 + mc * 52)
                    f0 = 10  # Dielectric concrete F0 ~ 4%
                    porosity = clamp(32 + (1.0 - mc) * 28, 0, 64)
                    emissive = clamp(200 * mc, 0, 245) if bright_glow else 0

                spx[lx, y0 + ly] = (smooth, f0, porosity, emissive)

    n_img.save(n_path)
    s_img.save(s_path)

    # Mirror .mcmeta for animated textures so normal & specular atlases animate in lockstep in Iris/Sodium!
    base_meta = TEX_DIR / f"{stem}.png.mcmeta"
    if base_meta.exists():
        meta_txt = base_meta.read_text(encoding="utf-8")
        (TEX_DIR / f"{stem}_n.png.mcmeta").write_text(meta_txt, encoding="utf-8")
        (TEX_DIR / f"{stem}_s.png.mcmeta").write_text(meta_txt, encoding="utf-8")


def main():
    count = 0
    for p in sorted(TEX_DIR.glob("*.png")):
        if p.name.endswith("_n.png") or p.name.endswith("_s.png"):
            continue
        generate_labpbr_pair(p)
        count += 1
    print(f"SUCCESS: Generated LabPBR 1.3 _n.png & _s.png pairs for ALL {count} base block textures ({count * 2} total maps)!")


if __name__ == "__main__":
    main()
