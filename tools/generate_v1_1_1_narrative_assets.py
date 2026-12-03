#!/usr/bin/env python3
"""
Generates ALL v1.1.1 Narrative & Environmental Storytelling Assets for PALIMPSEST:
  - 2 Sculpted 3D Environmental Storytelling Blocks (fallen_traveler_remains, dormant_builder_chassis)
    with facing x inspected blockstates, active/empty 3D models, textures & item models
  - 8 True 3D Sculpted BLAME! Campaign & Codex Relics (models + textures)
  - Complete pt_br.json & en_us.json translations (including key.palimpsest.blame_codex)
"""

import json
import random
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "palimpsest"

def wjson(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

def save_img(path: Path, im: Image.Image):
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)

def all_faces(tk="#tex"):
    return {d: {"texture": tk} for d in ("north", "south", "east", "west", "up", "down")}

DISPLAY_3D_ITEM = {
    "thirdperson_righthand": {"rotation": [58, 35, 0], "translation": [0, 1.5, 1.0], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand":  {"rotation": [58, 35, 0], "translation": [0, 1.5, 1.0], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [12, 35, 0], "translation": [1.5, 2.5, 0], "scale": [0.60, 0.60, 0.60]},
    "firstperson_lefthand":  {"rotation": [12, 35, 0], "translation": [1.5, 2.5, 0], "scale": [0.60, 0.60, 0.60]},
    "gui":                   {"rotation": [30, 45, 0], "translation": [0, 0, 0],     "scale": [0.85, 0.85, 0.85]},
    "ground":                {"rotation": [0, 0, 0],   "translation": [0, 2, 0],     "scale": [0.50, 0.50, 0.50]},
}

def make_block_tex(path: Path, base, dark, accent, led):
    im = Image.new("RGBA", (32, 32), base + (255,))
    dr = ImageDraw.Draw(im)
    rng = random.Random(hash(path.name) & 0xFFFFFFFF)
    for y in range(32):
        for x in range(32):
            v = rng.randint(-9, 9)
            c = tuple(max(0, min(255, base[i] + v)) for i in range(3))
            im.putpixel((x, y), c + (255,))
    dr.rectangle([0, 0, 31, 31], outline=dark + (255,), width=2)
    dr.rectangle([4, 4, 27, 27], outline=accent + (255,), width=1)
    dr.rectangle([8, 8, 23, 14], fill=dark + (255,))
    dr.rectangle([10, 10, 21, 12], fill=led + (255,))
    for y in range(18, 28, 3):
        dr.line([(6, y), (25, y)], fill=dark + (255,))
    save_img(path, im)

def generate_environmental_blocks():
    btex = ASSETS / "textures" / "block"

    # 1. Fallen Traveler Remains (slumped exosuit + skull + blinking cyan audio recorder!)
    make_block_tex(btex / "fallen_traveler_remains.png", (118, 114, 106), (36, 38, 42), (186, 178, 162), (92, 235, 255))
    make_block_tex(btex / "fallen_traveler_remains_empty.png", (98, 94, 88), (30, 32, 36), (144, 138, 126), (52, 58, 64))
    ft_vars = {}
    for d, rot in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for ins, suf in [("false", ""), ("true", "_empty")]:
            e = {"model": f"palimpsest:block/fallen_traveler_remains{suf}"}
            if rot:
                e["y"] = rot
            ft_vars[f"facing={d},inspected={ins}"] = e
    wjson(ASSETS / "blockstates" / "fallen_traveler_remains.json", {"variants": ft_vars})
    for suf, tname in [("", "fallen_traveler_remains"), ("_empty", "fallen_traveler_remains_empty")]:
        wjson(ASSETS / "models" / "block" / f"fallen_traveler_remains{suf}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{tname}", "steel": "palimpsest:block/dark_structural_steel", "particle": f"palimpsest:block/{tname}"},
            "elements": [
                # Outstretched armored legs resting on concrete deck
                {"from": [4, 0, 2],  "to": [7, 3, 10],  "faces": all_faces("#steel")},
                {"from": [9, 0, 2],  "to": [12, 3, 10], "faces": all_faces("#steel")},
                # Slumped exosuit torso leaning back against corridor wall
                {"from": [4, 2, 9],  "to": [12, 10, 14], "rotation": {"origin": [8, 2, 11], "axis": "x", "angle": -22.5}, "faces": all_faces("#tex")},
                # Tilted visor helmet / weathered skull
                {"from": [5.5, 9, 10], "to": [10.5, 13.5, 14.5], "rotation": {"origin": [8, 10, 12], "axis": "z", "angle": 12.5}, "faces": all_faces("#tex")},
                # Portable audio recorder & decoder resting beside hand
                {"from": [1, 0, 7],  "to": [4, 2.2, 11], "faces": all_faces("#tex")},
            ]
        })
    wjson(ASSETS / "models" / "item" / "fallen_traveler_remains.json", {"parent": "palimpsest:block/fallen_traveler_remains"})

    # 2. Dormant Builder Chassis (frozen industrial constructor halted mid-weld!)
    make_block_tex(btex / "dormant_builder_chassis.png", (76, 80, 84), (26, 28, 32), (168, 142, 74), (248, 184, 52))
    make_block_tex(btex / "dormant_builder_chassis_empty.png", (62, 66, 70), (22, 24, 28), (112, 102, 72), (56, 52, 46))
    db_vars = {}
    for d, rot in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
        for ins, suf in [("false", ""), ("true", "_empty")]:
            e = {"model": f"palimpsest:block/dormant_builder_chassis{suf}"}
            if rot:
                e["y"] = rot
            db_vars[f"facing={d},inspected={ins}"] = e
    wjson(ASSETS / "blockstates" / "dormant_builder_chassis.json", {"variants": db_vars})
    for suf, tname in [("", "dormant_builder_chassis"), ("_empty", "dormant_builder_chassis_empty")]:
        wjson(ASSETS / "models" / "block" / f"dormant_builder_chassis{suf}.json", {
            "parent": "minecraft:block/block",
            "textures": {"tex": f"palimpsest:block/{tname}", "steel": "palimpsest:block/bolted_steel_plate", "particle": f"palimpsest:block/{tname}"},
            "elements": [
                # Heavy tripod/crawler treads
                {"from": [1, 0, 2],  "to": [5, 5, 14],  "faces": all_faces("#steel")},
                {"from": [11, 0, 2], "to": [15, 5, 14], "faces": all_faces("#steel")},
                # Central armored reactor chassis
                {"from": [3, 4, 3],  "to": [13, 12, 13], "faces": all_faces("#tex")},
                # Frozen raised welding gantry arm reaching upward
                {"from": [6, 11, 8], "to": [10, 16, 12], "rotation": {"origin": [8, 12, 10], "axis": "x", "angle": 22.5}, "faces": all_faces("#steel")},
                {"from": [5, 9, 1],  "to": [11, 13, 4],  "faces": all_faces("#tex")},
            ]
        })
    wjson(ASSETS / "models" / "item" / "dormant_builder_chassis.json", {"parent": "palimpsest:block/dormant_builder_chassis"})

def generate_narrative_items():
    itex = ASSETS / "textures" / "item"
    items = [
        ("netsphere_codex_device", (24, 30, 40), (92, 235, 255), (218, 184, 98), [
            {"from": [3, 1.5, 6.8], "to": [13, 14.5, 9.2], "faces": all_faces()},
            {"from": [4, 5, 6.3],   "to": [12, 13, 9.7],   "faces": all_faces()},
            {"from": [5, 2.5, 6.4], "to": [11, 4, 9.6],    "faces": all_faces()},
        ]),
        ("damaged_terminal_decoder", (52, 48, 44), (242, 174, 58), (112, 122, 132), [
            {"from": [3, 2, 5.5],   "to": [13, 12, 10.5],  "faces": all_faces()},
            {"from": [4, 12, 6.5],  "to": [7, 15, 9.5],    "faces": all_faces()},
            {"from": [10, 12, 7.2], "to": [11.5, 15.5, 8.8], "faces": all_faces()},
        ]),
        ("netsphere_signature_fragment", (22, 34, 46), (86, 245, 255), (235, 210, 122), [
            {"from": [5, 3, 5],     "to": [11, 13, 11],    "rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45}, "faces": all_faces()},
            {"from": [3, 6.5, 3],   "to": [13, 9.5, 13],   "faces": all_faces()},
        ]),
        ("provisional_auth_core", (30, 32, 40), (255, 64, 86), (232, 198, 102), [
            {"from": [3.5, 3.5, 3.5], "to": [12.5, 12.5, 12.5], "faces": all_faces()},
            {"from": [2, 6, 6],     "to": [14, 10, 10],    "faces": all_faces()},
            {"from": [6, 2, 6],     "to": [10, 14, 10],    "faces": all_faces()},
        ]),
        ("researcher_id_tag", (46, 52, 62), (92, 230, 255), (218, 196, 134), [
            {"from": [4, 2, 7.2],   "to": [12, 13.5, 8.8], "faces": all_faces()},
            {"from": [6.5, 13.5, 7], "to": [9.5, 15.5, 9], "faces": all_faces()},
            {"from": [5, 8, 6.9],   "to": [8, 11.5, 9.1],  "faces": all_faces()},
        ]),
        ("safeguard_report_disk", (26, 24, 32), (255, 42, 68), (168, 174, 186), [
            {"from": [2.5, 2.5, 7], "to": [13.5, 13.5, 9], "faces": all_faces()},
            {"from": [5.5, 5.5, 6.4], "to": [10.5, 10.5, 9.6], "faces": all_faces()},
        ]),
        ("traveler_audio_log", (58, 50, 42), (242, 186, 72), (126, 122, 116), [
            {"from": [3, 3, 6],     "to": [13, 12, 10],    "faces": all_faces()},
            {"from": [4.5, 5.5, 5.4], "to": [7.2, 8.2, 10.6], "faces": all_faces()},
            {"from": [8.8, 5.5, 5.4], "to": [11.5, 8.2, 10.6], "faces": all_faces()},
            {"from": [10.5, 12, 7.4], "to": [12, 15, 8.6], "faces": all_faces()},
        ]),
        ("net_terminal_gene_seal", (28, 36, 48), (110, 255, 210), (248, 212, 104), [
            {"from": [4, 4, 6.5],   "to": [12, 12, 9.5],   "rotation": {"origin": [8, 8, 8], "axis": "z", "angle": 45}, "faces": all_faces()},
            {"from": [5, 2, 7],     "to": [11, 14, 9],     "faces": all_faces()},
            {"from": [2, 5, 7],     "to": [14, 11, 9],     "faces": all_faces()},
        ]),
    ]
    for iid, base, glow, trim, elems in items:
        im = Image.new("RGBA", (32, 32), base + (255,))
        dr = ImageDraw.Draw(im)
        dr.rectangle([0, 0, 31, 31], outline=trim + (255,), width=2)
        dr.rectangle([4, 4, 27, 27], outline=glow + (255,), width=1)
        dr.rectangle([7, 7, 24, 15], fill=glow + (255,))
        for x in range(6, 26, 4):
            dr.rectangle([x, 19, x + 2, 26], fill=trim + (255,))
        save_img(itex / f"{iid}.png", im)
        wjson(ASSETS / "models" / "item" / f"{iid}.json", {
            "textures": {"tex": f"palimpsest:item/{iid}", "particle": f"palimpsest:item/{iid}"},
            "display": DISPLAY_3D_ITEM,
            "elements": elems
        })

PT_BR_V111 = {
    "key.palimpsest.blame_codex": "Abrir Códice da Netsphere & Campanha (Atos I–IV)",
    "block.palimpsest.fallen_traveler_remains": "Restos de Viajante Errante",
    "block.palimpsest.dormant_builder_chassis": "Construtor Congelado em Obra",
    "item.palimpsest.netsphere_codex_device": "Códice da Netsphere",
    "item.palimpsest.damaged_terminal_decoder": "Decodificador de Terminal Danificado",
    "item.palimpsest.netsphere_signature_fragment": "Fragmento de Assinatura da Netsphere",
    "item.palimpsest.provisional_auth_core": "Núcleo de Autorização Provisório",
    "item.palimpsest.researcher_id_tag": "Placa de Identificação de Pesquisador",
    "item.palimpsest.safeguard_report_disk": "Relatório Tático da Salvaguarda",
    "item.palimpsest.traveler_audio_log": "Diário de Áudio de Viajante",
    "item.palimpsest.net_terminal_gene_seal": "Selo do Gene Terminal de Rede",
}

EN_US_V111 = {
    "key.palimpsest.blame_codex": "Open Netsphere Codex & Campaign (Acts I-IV)",
    "block.palimpsest.fallen_traveler_remains": "Fallen Wanderer Remains",
    "block.palimpsest.dormant_builder_chassis": "Frozen Builder Chassis",
    "item.palimpsest.netsphere_codex_device": "Netsphere Codex Device",
    "item.palimpsest.damaged_terminal_decoder": "Damaged Terminal Decoder",
    "item.palimpsest.netsphere_signature_fragment": "Netsphere Signature Fragment",
    "item.palimpsest.provisional_auth_core": "Provisional Authorization Core",
    "item.palimpsest.researcher_id_tag": "Administration Researcher ID Tag",
    "item.palimpsest.safeguard_report_disk": "Safeguard Tactical Report Disk",
    "item.palimpsest.traveler_audio_log": "Wanderer Audio Journal",
    "item.palimpsest.net_terminal_gene_seal": "Net Terminal Gene Seal",
}

def update_langs():
    for fname, entries in [("pt_br.json", PT_BR_V111), ("en_us.json", EN_US_V111)]:
        p = ASSETS / "lang" / fname
        d = json.loads(p.read_text(encoding="utf-8"))
        d.update(entries)
        wjson(p, d)

if __name__ == "__main__":
    generate_environmental_blocks()
    generate_narrative_items()
    update_langs()
    print("v1.1.1 Narrative 3D Relics (8), Environmental Storytelling 3D Blocks (2) & Translations generated!")
