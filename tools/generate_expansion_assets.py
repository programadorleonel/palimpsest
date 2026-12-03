#!/usr/bin/env python3
"""
Mega-Expansion Procedural Asset, Texture, Glowmask, LabPBR, Model, Blockstate, Loot Table,
Recipe & Translation Generator for PALIMPSEST:
  - 90 New Blocks (Holographic Solid/Fake Traps, Safe Dome, Infected/Glitch, BLAME! Functional, Architecture)
  - 80 New Plants / Biomechanical Flora (across all 14 biomes)
  - 20 New Weapons (led by Gravitational Sniper Rifle) + 4 BLAME! Gadgets + Grav-Harness
  - 30 New Mobs (10 Passive + 20 Hostile) with bespoke textures + glowmasks + spawn eggs
  - 2 New Biomes translations + Left Alt Keybind translation
"""

import json
import math
import re
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "palimpsest"
DATA = RES / "data" / "palimpsest"
MC_DATA = RES / "data" / "minecraft"


def save_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)


def save_img(path: Path, img: Image.Image):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "PNG")


def hex_rgb(h: int):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255)


def make_noise(w, h, base_rgb, strength, seed, alpha=255):
    rng = np.random.default_rng(seed)
    arr = np.zeros((h, w, 4), dtype=np.uint8)
    arr[:, :, 0] = base_rgb[0]
    arr[:, :, 1] = base_rgb[1]
    arr[:, :, 2] = base_rgb[2]
    arr[:, :, 3] = alpha
    n = rng.integers(-strength, strength + 1, size=(h, w, 1))
    arr[:, :, :3] = np.clip(arr[:, :, :3].astype(np.int16) + n, 0, 255).astype(np.uint8)
    return arr


# ==============================================================================
# 1. 90 BRAND-NEW BLOCKS
# ==============================================================================
TRANSLUCENT_BLOCKS = {
    "holo_fake_floor", "holo_fake_bridge", "holo_safe_barrier", "holo_grid_wall",
    "holo_glass_pane", "infected_membrane", "glitch_void_tile",
    "electro_fisher_barrier", "reinforced_glass_block"
}
CUTOUT_BLOCKS = {
    "holo_phase_grate", "infected_grate", "glitch_wireframe",
    "catwalk_mesh", "sewage_grate", "victorian_ironwork"
}
INDESTRUCTIBLE_BLOCKS = {"holo_safe_barrier"}

BLOCKS_90 = [
    # 15 Holographic
    ("holo_solid_floor", "Piso Holográfico Sólido", "Solid Holographic Floor", "holo_solid", 0x168EA8, 0x62F4FF),
    ("holo_fake_floor", "Piso Holográfico Ilusório (Falso)", "Illusory Holographic Floor", "holo_fake", 0x168EA8, 0x62F4FF),
    ("holo_solid_bridge", "Ponte Holográfica Sólida", "Solid Holographic Bridge", "holo_solid", 0x1E6FB8, 0x80E8FF),
    ("holo_fake_bridge", "Ponte Holográfica Ilusória (Falsa)", "Illusory Holographic Bridge", "holo_fake", 0x1E6FB8, 0x80E8FF),
    ("holo_safe_barrier", "Barreira de Proteção Holográfica", "Holographic Safe Zone Barrier", "holo_barrier", 0x24C6E6, 0xE8C872),
    ("holo_grid_wall", "Parede de Grade Holográfica", "Holographic Grid Wall", "holo_grid", 0x107694, 0x5CE6FF),
    ("holo_pillar", "Pilar Holográfico", "Holographic Pillar", "pillar", 0x136E88, 0x6EF4FF),
    ("holo_stairs_block", "Bloco Escalonado Holográfico", "Holographic Stepped Block", "holo_solid", 0x1B7FA0, 0x6CE8FF),
    ("holo_data_panel", "Painel de Dados Holográfico", "Holographic Data Panel", "console", 0x0C3448, 0x5CE6FF),
    ("holo_warning_strip", "Faixa de Alerta Holográfica", "Holographic Warning Strip", "hazard", 0x183848, 0xF5B841),
    ("holo_emitter_base", "Base Emissora de Holograma", "Hologram Emitter Base", "machinery", 0x262C36, 0x5CE6FF),
    ("holo_glass_pane", "Vidro Holográfico Reforçado", "Holographic Barrier Glass", "holo_barrier", 0x20A6C8, 0x8AF4FF),
    ("holo_phase_grate", "Grade de Fase Holográfica", "Holographic Phase Grate", "grate", 0x1C88A8, 0x6CF2FF),
    ("holo_beacon_node", "Nó Farol Holográfico", "Holographic Beacon Node", "lamp", 0x28B8DC, 0xB6FFFF),
    ("holo_decoy_projector_block", "Projetor Fixo de Isca Holográfica", "Stationary Holo-Decoy Projector", "machinery", 0x1E2634, 0x4CE8FF),
    # 18 Infected & Glitch
    ("infected_concrete", "Concreto Infectado", "Infected Concrete", "infected", 0x56444A, 0xD82858),
    ("infected_steel", "Aço Estrutural Infectado", "Infected Structural Steel", "infected", 0x362432, 0xC83078),
    ("infected_biomass", "Biomassa de Silício Infectada", "Infected Silicon Biomass", "biomass", 0x581628, 0xE63E6D),
    ("infected_cyst", "Cisto Pulsante Infectado", "Pulsating Infected Cyst", "lamp", 0x7A1846, 0xFF4C9E),
    ("infected_tendril_block", "Bloco de Tentáculos Infectados", "Infected Tendril Mass", "biomass", 0x441222, 0xB82852),
    ("infected_grate", "Grade Corrompida", "Corrupted Grate", "grate", 0x4C2230, 0xD63664),
    ("infected_membrane", "Membrana Biomecânica Infectada", "Infected Biomechanical Membrane", "holo_barrier", 0x8A1C3C, 0xFF5A8A),
    ("infected_bone_plate", "Placa Óssea de Silício", "Ossified Silicon Plate", "panel", 0xA89C92, 0x6E2038),
    ("glitch_matrix_block", "Bloco Matriz Bugada", "Glitched Matrix Block", "glitch", 0x1A0B24, 0xFF2AE8),
    ("glitch_wireframe", "Armação Wireframe Bugada", "Glitched Wireframe", "grate", 0x220832, 0x38F8FF),
    ("glitch_static_block", "Bloco de Estática Corrompida", "Corrupted Static Block", "glitch", 0x24202C, 0x5CE6FF),
    ("glitch_void_tile", "Piso Bugado Sem Colisão", "Glitched Void Trap Tile", "glitch_trap", 0x260C36, 0xFF38D4),
    ("glitch_fragment_panel", "Painel Fragmentado de Biomas", "Spliced Biome Fragment Panel", "glitch", 0x382A44, 0xE8C872),
    ("glitch_data_leak", "Vazamento de Código Corrompido", "Corrupted Data Leak", "glitch", 0x0E2C3C, 0xFF36B8),
    ("corrupted_marble", "Mármore Clássico Corrompido", "Corrupted Classical Marble", "infected", 0xB8AAB0, 0xA82058),
    ("corrupted_gearwork", "Engrenagem Vitoriana Corrompida", "Corrupted Brass Gearwork", "infected", 0x6E5238, 0xC82874),
    ("corrupted_pipe", "Tubulação Inchada Corrompida", "Corrupted Hydraulic Pipe", "infected", 0x52343A, 0xE83862),
    ("silicon_assimilation_pod", "Cápsula de Assimilação de Silício", "Silicon Assimilation Pod", "pod", 0x2E1028, 0xFF3C8A),
    # 7 BLAME! Functional
    ("toha_gravity_furnace", "Fornalha Gravitacional Toha Heavy", "Toha Heavy Gravity Furnace", "furnace", 0x262830, 0xF5B841),
    ("zero_g_corridor_block", "Emissor de Corredor Gravidade Zero", "Zero-G Corridor Emitter", "lamp", 0x1C3852, 0x62EFFF),
    ("safeguard_download_crystal", "Cristal de Download da Salvaguarda", "Safeguard Download Crystal", "lamp", 0x164258, 0x4CE8FF),
    ("builder_schematic_beacon", "Farol Esquemático de Construtores", "Builder Schematic Beacon", "console", 0x2E323A, 0xE8C872),
    ("gravity_anchor_plate", "Placa Âncora Gravitacional", "Gravity Anchor Plate", "panel", 0x2E3440, 0x5CE6FF),
    ("net_relay_pylon", "Pilone Relé da Rede", "Net-Sphere Relay Pylon", "pillar", 0x242C38, 0x5CE6FF),
    ("electro_fisher_barrier", "Barreira dos Pescadores Elétricos", "Electro-Fisher Energy Barrier", "holo_barrier", 0xC89836, 0xFFE680),
    # 50 Architectural / Industrial / Era Density Blocks
    ("reinforced_concrete_slab_block", "Concreto Reforçado Blindado", "Reinforced Armored Concrete", "concrete", 0x9C9FA6, 0x5A5E66),
    ("ribbed_concrete", "Concreto Nervurado Brutalista", "Brutalist Ribbed Concrete", "pillar", 0x8E929A, 0x4E525A),
    ("stained_concrete", "Concreto Manchado de Condensado", "Stained Concrete", "concrete", 0x7A7E82, 0x464B48),
    ("fractured_concrete", "Concreto Fraturado", "Fractured Concrete", "concrete", 0x86888E, 0x36383E),
    ("bolted_steel_plate", "Placa de Aço Parafusada", "Bolted Steel Plate", "panel", 0x3C424C, 0x727A88),
    ("riveted_hull", "Casco Rebitado Pesado", "Heavy Riveted Hull", "panel", 0x2E323A, 0x5C626E),
    ("hazard_stripe_steel", "Aço com Faixas de Perigo", "Hazard Stripe Steel", "hazard", 0x282A30, 0xEAB308),
    ("dark_alloy_beam", "Viga de Liga Escura", "Dark Alloy Structural Beam", "pillar", 0x22262E, 0x4C5462),
    ("galvanized_deck", "Convés de Aço Galvanizado", "Galvanized Steel Deck", "panel", 0x7E8690, 0xAAB2BC),
    ("catwalk_mesh", "Tela Metálica de Passarela", "Catwalk Mesh Grating", "grate", 0x4E545E, 0x848C98),
    ("heavy_vent_grille", "Grade de Ventilação Pesada", "Heavy Intake Vent Grille", "vent", 0x363A42, 0x181A20),
    ("intake_turbine_block", "Turbina de Exaustão Industrial", "Industrial Intake Turbine", "machinery", 0x383E48, 0xC8A96E),
    ("pressure_bulkhead", "Antepara de Alta Pressão", "High-Pressure Bulkhead", "panel", 0x262A32, 0x8B2020),
    ("reinforced_glass_block", "Vidro Blindado Industrial", "Reinforced Industrial Glass", "holo_barrier", 0x628A9E, 0xBCE4F6),
    ("amber_warning_light", "Luz de Alerta Âmbar", "Amber Warning Light", "lamp", 0x5A3A12, 0xFFB830),
    ("red_alert_strobe", "Estrobo de Alerta Vermelho", "Red Alert Strobe", "lamp", 0x581418, 0xFF2838),
    ("cyan_strip_light", "Faixa Luminosa Ciano", "Cyan Strip Light", "lamp", 0x164454, 0x5CE6FF),
    ("cool_fluorescent_panel", "Painel Fluorescente Frio", "Cool Fluorescent Panel", "lamp", 0x9CB4BC, 0xE8FAFF),
    ("server_rack_active", "Rack de Servidores Ativo", "Active Server Rack", "console", 0x181C24, 0x38E89E),
    ("server_rack_dead", "Rack de Servidores Desligado", "Dead Server Rack", "console", 0x1C1E22, 0x4A4E56),
    ("capacitor_bank", "Banco de Capacitores", "High-Voltage Capacitor Bank", "machinery", 0x242C36, 0x48D8FF),
    ("transformer_coil", "Bobina Transformadora", "Transformer Coil Block", "pillar", 0x3C342C, 0xD99636),
    ("cooling_fin_block", "Bloco Dissipador de Calor", "Heat-Sink Cooling Fins", "vent", 0x68707A, 0x343A42),
    ("hydraulic_piston_casing", "Carcaça de Pistão Hidráulico", "Hydraulic Piston Casing", "pillar", 0x4C4A46, 0xA89C7E),
    ("copper_pipe_bundle", "Feixe de Tubos de Cobre", "Copper Pipe Bundle", "pillar", 0x8A5236, 0xC87E52),
    ("insulated_duct", "Duto Térmico Isolado", "Insulated Thermal Duct", "panel", 0x686C72, 0x989CA2),
    ("sewage_grate", "Grade de Escoamento", "Drainage Grate", "grate", 0x38443C, 0x66786A),
    ("oil_stained_plate", "Chapa Manchada de Óleo", "Oil-Stained Plate", "panel", 0x222428, 0x121418),
    ("cable_tray_block", "Bandeja de Cabos", "Industrial Cable Tray", "vent", 0x363A40, 0xC8A96E),
    ("fiber_optic_conduit", "Conduto de Fibra Óptica", "Fiber-Optic Conduit", "console", 0x162432, 0x58F0FF),
    ("brass_pipe_casing", "Tubulação de Latão Vitoriano", "Victorian Brass Pipe Casing", "pillar", 0x8A6C34, 0xD8B460),
    ("victorian_ironwork", "Gradil de Ferro Vitoriano", "Victorian Wrought Ironwork", "grate", 0x262426, 0x7A6848),
    ("soot_brick", "Tijolo de Fuligem Industrial", "Soot-Stained Brick", "brick", 0x3A3432, 0x221E1C),
    ("copper_boiler_plate", "Chapa de Caldeira de Cobre", "Copper Boiler Plate", "panel", 0x88482E, 0xD68A54),
    ("clockwork_panel", "Painel de Relojoaria", "Clockwork Panel", "machinery", 0x4A3A24, 0xE2BA64),
    ("fluted_marble_column", "Coluna de Mármore Estriada", "Fluted Marble Column", "pillar", 0xDDD8CC, 0xB4ACA0),
    ("cracked_marble_tile", "Ladrilho de Mármore Rachado", "Cracked Marble Tile", "concrete", 0xD4CEC2, 0x8E867A),
    ("gilded_frieze", "Friso Clássico Dourado", "Gilded Classical Frieze", "panel", 0xCFC6B2, 0xD8AF4A),
    ("ancient_mosaic", "Mosaico Antigo", "Ancient Classical Mosaic", "mosaic", 0xC8BFA8, 0x966838),
    ("tectonic_basalt_steel", "Basalto Fundido ao Aço", "Tectonic Basalt-Steel", "concrete", 0x363A42, 0x626874),
    ("fissure_ore_vein", "Veio Mineral de Fenda", "Tectonic Fissure Vein", "infected", 0x3A3E46, 0xEAB308),
    ("strata_shale", "Xisto de Estrato Profundo", "Deep Strata Shale", "pillar", 0x4E5258, 0x34383E),
    ("monolith_core_stone", "Rocha-Núcleo de Monólito", "Monolith Core Stone", "concrete", 0x92969E, 0x686E78),
    ("monolith_seam_plate", "Placa de Junta de Monólito", "Monolith Seam Plate", "panel", 0x747A84, 0xC4CAD4),
    ("megadeck_panel", "Painel de Convés Megadeck", "Megadeck Floor Panel", "panel", 0x66707C, 0x3C444E),
    ("megadeck_capacitor_tile", "Ladrilho Capacitor Megadeck", "Megadeck Capacitor Tile", "console", 0x2E4256, 0x56E4FF),
    ("abyssal_obsidian_alloy", "Liga Obsidiana Abissal", "Abyssal Obsidian Alloy", "panel", 0x14121C, 0x36284A),
    ("abyssal_starlight_node", "Nó Estelar Abissal", "Abyssal Starlight Node", "lamp", 0x181424, 0xE8C872),
    ("service_hatch_panel", "Escotilha de Serviço", "Service Hatch Panel", "panel", 0x484E54, 0x7E868E),
    ("maintenance_console", "Console de Manutenção", "Maintenance Console", "console", 0x222A34, 0x56E8FF),
]
assert len(BLOCKS_90) == 90, f"Expected 90 blocks, got {len(BLOCKS_90)}"


def render_block_texture(bid: str, style: str, c1_hex: int, c2_hex: int, idx: int) -> Image.Image:
    c1 = hex_rgb(c1_hex)
    c2 = hex_rgb(c2_hex)
    seed = 7000 + idx * 31
    rng = np.random.default_rng(seed)

    if style in ("holo_solid", "holo_fake"):
        alpha = 185 if style == "holo_fake" else 225
        arr = make_noise(32, 32, c1, 8, seed, alpha=alpha)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(*c2, 235), width=2)
        for p in range(4, 30, 8):
            d.line([(p, 2), (p, 29)], fill=(*c2, 130))
            d.line([(2, p), (29, p)], fill=(*c2, 130))
        d.rectangle([10, 10, 21, 21], outline=(*c2, 210))
        if style == "holo_fake":
            # Subtle broken scanline & magenta/amber glitch pixel tell for observant players!
            d.line([(6, 15), (25, 15)], fill=(255, 120, 180, 155))
            d.point((15, 16), fill=(255, 220, 90, 230))
            d.point((16, 16), fill=(255, 220, 90, 230))
        return im

    if style == "holo_barrier":
        arr = make_noise(32, 32, c1, 5, seed, alpha=115)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(*c2, 215), width=1)
        for i in range(-16, 32, 8):
            d.line([(i, 0), (i + 32, 31)], fill=(*c2, 95))
            d.line([(i + 32, 0), (i, 31)], fill=(*c2, 70))
        d.rectangle([12, 12, 19, 19], outline=(*c2, 185))
        return im

    if style == "holo_grid":
        arr = make_noise(32, 32, c1, 6, seed, alpha=145)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(*c2, 230), width=2)
        for y in range(4, 30, 4):
            d.line([(2, y), (29, y)], fill=(*c2, 125))
        return im

    if style == "grate":
        im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(*c1, 255), width=2)
        for p in range(5, 30, 5):
            d.line([(p, 1), (p, 30)], fill=(*c1, 255), width=2)
            d.line([(1, p), (30, p)], fill=(*c2, 255), width=1)
        return im

    if style in ("glitch", "glitch_trap"):
        alpha = 180 if style == "glitch_trap" else 255
        arr = make_noise(32, 32, c1, 18, seed, alpha=alpha)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        for _ in range(18):
            x0 = int(rng.integers(0, 26))
            y0 = int(rng.integers(0, 30))
            w = int(rng.integers(3, 14))
            col = c2 if rng.random() < 0.5 else (60, 245, 255)
            d.rectangle([x0, y0, min(31, x0 + w), min(31, y0 + 2)], fill=(*col, alpha))
        d.rectangle([0, 0, 31, 31], outline=(*c2, 240))
        return im

    if style in ("infected", "biomass", "pod"):
        arr = make_noise(32, 32, c1, 16, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(max(0, c1[0] - 25), max(0, c1[1] - 25), max(0, c1[2] - 25), 255))
        for _ in range(7):
            pts = [(int(rng.integers(2, 30)), int(rng.integers(2, 30))) for _ in range(4)]
            d.line(pts, fill=(*c2, 255), width=2)
        if style == "pod":
            d.ellipse([6, 6, 25, 25], fill=(*c2, 255), outline=(255, 210, 240, 255), width=2)
            d.ellipse([11, 11, 20, 20], fill=(255, 230, 250, 255))
        return im

    if style == "hazard":
        arr = make_noise(32, 32, c1, 7, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        for i in range(-32, 64, 10):
            d.polygon([(i, 0), (i + 5, 0), (i - 10, 31), (i - 15, 31)], fill=(*c2, 255))
        d.rectangle([0, 0, 31, 31], outline=(16, 18, 22, 255), width=2)
        return im

    if style == "lamp":
        arr = make_noise(32, 32, c1, 8, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(24, 26, 32, 255), width=3)
        d.rectangle([5, 5, 26, 26], fill=(*c2, 255))
        d.rectangle([9, 9, 22, 22], fill=(min(255, c2[0] + 60), min(255, c2[1] + 60), min(255, c2[2] + 60), 255))
        return im

    if style == "furnace":
        arr = make_noise(32, 32, c1, 8, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(14, 16, 20, 255), width=2)
        d.ellipse([5, 5, 26, 26], fill=(20, 24, 34, 255), outline=(*c2, 255), width=2)
        d.ellipse([9, 9, 22, 22], fill=(92, 232, 255, 255))
        d.ellipse([13, 13, 18, 18], fill=(255, 255, 255, 255))
        return im

    if style == "console":
        arr = make_noise(32, 32, c1, 6, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(14, 16, 20, 255), width=2)
        d.rectangle([4, 4, 27, 16], fill=(10, 20, 28, 255), outline=(*c2, 255))
        for y in range(6, 15, 3):
            w = int(rng.integers(6, 20))
            d.line([(6, y), (6 + w, y)], fill=(*c2, 255))
        for bx in range(5, 26, 5):
            d.rectangle([bx, 20, bx + 2, 23], fill=(*c2, 255))
            d.rectangle([bx, 25, bx + 2, 27], fill=(200, 169, 110, 255))
        return im

    if style == "pillar":
        arr = make_noise(32, 32, c1, 9, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        for x in range(2, 31, 6):
            d.line([(x, 0), (x, 31)], fill=(*c2, 255), width=2)
        d.line([(0, 0), (31, 0)], fill=(*c2, 255), width=2)
        d.line([(0, 31), (31, 31)], fill=(*c2, 255), width=2)
        return im

    if style == "vent":
        arr = make_noise(32, 32, c1, 7, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 31, 31], outline=(20, 22, 26, 255), width=2)
        for y in range(4, 29, 4):
            d.rectangle([4, y, 27, y + 1], fill=(*c2, 255))
        return im

    if style == "brick":
        arr = make_noise(32, 32, c1, 12, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        for y in range(0, 32, 8):
            d.line([(0, y), (31, y)], fill=(*c2, 255))
            off = 0 if (y // 8) % 2 == 0 else 8
            for x in range(off, 32, 16):
                d.line([(x, y), (x, y + 7)], fill=(*c2, 255))
        return im

    if style == "mosaic":
        arr = make_noise(32, 32, c1, 9, seed)
        im = Image.fromarray(arr, "RGBA")
        d = ImageDraw.Draw(im)
        for y in range(0, 32, 4):
            for x in range(0, 32, 4):
                col = c2 if ((x // 4 + y // 4) % 3 == 0) else c1
                d.rectangle([x, y, x + 2, y + 2], fill=(*col, 255))
        return im

    # Default panel / machinery / concrete
    arr = make_noise(32, 32, c1, 10, seed)
    im = Image.fromarray(arr, "RGBA")
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 31, 31], outline=(*c2, 255), width=2)
    d.line([(0, 16), (31, 16)], fill=(*c2, 255))
    if style == "machinery":
        d.ellipse([7, 7, 24, 24], outline=(*c2, 255), width=2)
        d.rectangle([13, 13, 18, 18], fill=(*c2, 255))
    else:
        for px, py in [(4, 4), (27, 4), (4, 27), (27, 27)]:
            d.rectangle([px - 1, py - 1, px + 1, py + 1], fill=(*c2, 255))
    return im


def generate_pbr_pair(albedo_path: Path, is_metal: bool, is_emissive: bool):
    im = Image.open(albedo_path).convert("RGBA")
    arr = np.array(im, dtype=np.float32)
    lum = (0.299 * arr[:, :, 0] + 0.587 * arr[:, :, 1] + 0.114 * arr[:, :, 2]) / 255.0
    gx = np.roll(lum, -1, axis=1) - np.roll(lum, 1, axis=1)
    gy = np.roll(lum, -1, axis=0) - np.roll(lum, 1, axis=0)
    nx = np.clip(-gx * 2.2, -1.0, 1.0)
    ny = np.clip(-gy * 2.2, -1.0, 1.0)
    n_img = np.zeros((32, 32, 4), dtype=np.uint8)
    n_img[:, :, 0] = np.clip((nx * 0.5 + 0.5) * 255.0, 0, 255).astype(np.uint8)
    n_img[:, :, 1] = np.clip((ny * 0.5 + 0.5) * 255.0, 0, 255).astype(np.uint8)
    n_img[:, :, 2] = 255
    n_img[:, :, 3] = np.clip(lum * 255.0, 1, 255).astype(np.uint8)
    save_img(albedo_path.with_name(albedo_path.stem + "_n.png"), Image.fromarray(n_img, "RGBA"))

    s_img = np.zeros((32, 32, 4), dtype=np.uint8)
    s_img[:, :, 0] = 175 if is_metal else 85
    s_img[:, :, 1] = 232 if is_metal else 14
    s_img[:, :, 2] = 0
    s_img[:, :, 3] = np.where(lum > 0.72, 220, 0).astype(np.uint8) if is_emissive else 0
    save_img(albedo_path.with_name(albedo_path.stem + "_s.png"), Image.fromarray(s_img, "RGBA"))


# ==============================================================================
# 2. 80 BRAND-NEW PLANTS / BIOMECHANICAL FLORA
# ==============================================================================
PLANTS_80 = [
    # 12 Brutalist
    ("rust_fern", "Samambaia de Ferrugem", "Rust Fern", 0x7A4C36, 0xC87A46),
    ("wire_moss", "Musgo de Fiação", "Wire Moss", 0x3C6854, 0x62E4B8),
    ("steel_lichen", "Líquen de Aço", "Steel Lichen", 0x687A7E, 0xA8C8CC),
    ("oil_cap_mushroom", "Cogumelo Chapéu-de-Óleo", "Oil-Cap Mushroom", 0x262830, 0x5CE6FF),
    ("slag_sprout", "Broto de Escória", "Slag Sprout", 0x5A3628, 0xFF7830),
    ("rebar_vine", "Trepadeira Vergalhão", "Rebar Vine", 0x4E5448, 0x8E7652),
    ("vent_mold", "Mofo de Ventilação", "Vent Mold", 0x3E5A4E, 0x7CF4C0),
    ("scrap_thistle", "Cardo de Sucata", "Scrap Thistle", 0x5E6268, 0xC8A96E),
    ("concrete_clover", "Trevo de Concreto", "Concrete Clover", 0x4C7458, 0x84C88E),
    ("static_grass", "Capim Estático", "Static Grass", 0x3C6C7A, 0x66EEFF),
    ("solder_bloom", "Flor de Solda", "Solder Bloom", 0x6C7278, 0xFFD452),
    ("dust_reed", "Junco de Poeira", "Dust Reed", 0x7E786E, 0xB8B0A0),
    # 12 Holographic
    ("holo_fern", "Samambaia Holográfica", "Holographic Fern", 0x16A2C4, 0x7CF8FF),
    ("holo_lotus", "Lótus Holográfico", "Holographic Lotus", 0x2088D8, 0x9CF4FF),
    ("pixel_orchid", "Orquídea de Pixel", "Pixel Orchid", 0x24B4DC, 0xFF8CF8),
    ("scanline_reed", "Junco de Varredura", "Scanline Reed", 0x1486A6, 0x66EEFF),
    ("prism_moss", "Musgo Prismático", "Prism Moss", 0x28A8C8, 0xA8FFE8),
    ("wireframe_lily", "Lírio Wireframe", "Wireframe Lily", 0x1E92D4, 0x76F4FF),
    ("photon_sprout", "Broto de Fóton", "Photon Sprout", 0x28BCE0, 0xFFFFFF),
    ("data_clover", "Trevo de Dados", "Data Clover", 0x1A96B4, 0x6AF0C8),
    ("vector_grass", "Grama Vetorial", "Vector Grass", 0x1680A8, 0x5CE6FF),
    ("hologram_tulip", "Tulipa Holográfica", "Hologram Tulip", 0x30A4E8, 0xFFE878),
    ("neon_mycelium", "Micélio Neon", "Neon Mycelium", 0x1A78B8, 0x52FFE8),
    ("grid_blossom", "Flor de Grade", "Grid Blossom", 0x22A8D8, 0xB8F8FF),
    # 14 Infected / Corrupted
    ("infected_spore_pod", "Vagem de Esporos Infectados", "Infected Spore Pod", 0x7A1638, 0xFF4288),
    ("crimson_tendril_plant", "Tentáculo Carmesim", "Crimson Tendril", 0x681024, 0xE62E54),
    ("glitch_weed", "Erva Bugada", "Glitch Weed", 0x4A1468, 0xFF36F0),
    ("corrupted_blossom", "Flor Corrompida", "Corrupted Blossom", 0x6E1854, 0x5CE6FF),
    ("silicon_polyp", "Pólipo de Silício", "Silicon Polyp", 0x461A2A, 0xFF6A38),
    ("necrotic_fern", "Samambaia Necrótica", "Necrotic Fern", 0x4E1C28, 0x9E2E48),
    ("tumor_fungus", "Fungo Tumoral", "Tumor Fungus", 0x641838, 0xFF5C98),
    ("static_thorn", "Espinho de Estática", "Static Thorn", 0x3A1648, 0xE862FF),
    ("viral_lotus", "Lótus Viral", "Viral Lotus", 0x7E1A48, 0xFF48A8),
    ("blight_reed", "Junco da Praga", "Blight Reed", 0x4C2232, 0xC83A64),
    ("error_flower", "Flor de Erro Crítico", "Error Flower", 0x260E38, 0xFF28D8),
    ("flesh_moss", "Musgo Carnoso", "Flesh Moss", 0x6A1C2A, 0xC84256),
    ("mutant_stalk", "Caule Mutante", "Mutant Stalk", 0x521842, 0xFF66B8),
    ("parasite_bloom", "Flor Parasita", "Parasite Bloom", 0x661230, 0xFF3E72),
    # 8 Classical
    ("marble_ivy", "Hera de Mármore", "Marble Ivy", 0x4E7A56, 0xD8D2C4),
    ("laurel_sprout", "Broto de Louro Clássico", "Classical Laurel Sprout", 0x4A7E44, 0xD8AF4A),
    ("petrified_rose", "Rosa Petrificada", "Petrified Rose", 0x8A847C, 0xE8B872),
    ("golden_olive_shoot", "Ramo de Oliveira Dourada", "Golden Olive Shoot", 0x6C7C52, 0xF2CA52),
    ("temple_fern", "Samambaia do Templo", "Temple Fern", 0x426E4A, 0x86B87E),
    ("column_moss", "Musgo de Coluna", "Column Moss", 0x587654, 0xA8BE98),
    ("amber_lily", "Lírio de Âmbar", "Amber Lily", 0x6A7846, 0xF5B442),
    ("statue_vine", "Vinha de Estátua", "Statue Vine", 0x5A6A58, 0xC8C2B4),
    # 8 Victorian
    ("soot_rose", "Rosa de Fuligem", "Soot Rose", 0x3A282C, 0xC83C4C),
    ("brass_thorn", "Espinho de Latão", "Brass Thorn", 0x6E5430, 0xD8B458),
    ("steam_fern", "Samambaia a Vapor", "Steam Fern", 0x4C5A4C, 0xB8C8B8),
    ("clockwork_ivy", "Hera de Relojoaria", "Clockwork Ivy", 0x5C4C32, 0xE8C872),
    ("boiler_shroom", "Cogumelo de Caldeira", "Boiler Shroom", 0x6A3A24, 0xFF8C36),
    ("velvet_nightshade", "Beladona de Veludo", "Velvet Nightshade", 0x382038, 0x9C42A8),
    ("amber_orchid", "Orquídea Âmbar", "Amber Orchid", 0x5E4424, 0xFFB842),
    ("ash_bell", "Campânula de Cinza", "Ash Bell", 0x524E4C, 0xD6B484),
    # 10 Aquatic & Conduit
    ("aqueduct_kelp", "Alga de Aqueduto", "Aqueduct Kelp", 0x1E6C64, 0x4CE8D0),
    ("crystal_anemone", "Anêmona Cristalina", "Crystal Anemone", 0x1C7894, 0x76F8FF),
    ("copper_reed", "Junco de Cobre", "Copper Reed", 0x7A4C34, 0x38B89C),
    ("coolant_lily", "Lírio de Refrigerante", "Coolant Lily", 0x1A6A7C, 0x62F4E4),
    ("hydro_moss", "Hidro-Musgo", "Hydro Moss", 0x266E5E, 0x58D8B8),
    ("biolum_seaweed", "Alga Bioluminescente", "Bioluminescent Seaweed", 0x185E6C, 0x56FFE8),
    ("pipe_barnacle_bloom", "Flor Craca de Tubo", "Pipe Barnacle Bloom", 0x3C565E, 0x68E4D8),
    ("condensate_fern", "Samambaia de Condensado", "Condensate Fern", 0x2A7268, 0x74E6D6),
    ("aqua_lotus", "Lótus Aquático", "Aqua Lotus", 0x1E7E96, 0x9CF8FF),
    ("silt_grass", "Capim de Sedimento", "Silt Grass", 0x446258, 0x7CA694),
    # 8 Vertical & Labyrinth
    ("cable_orchid", "Orquídea de Cabo", "Cable Orchid", 0x323E54, 0x78C8FF),
    ("shaft_moss", "Musgo de Poço", "Shaft Moss", 0x344E4A, 0x64B8A8),
    ("void_bellflower", "Campânula do Abismo", "Void Bellflower", 0x3A2458, 0xBA7CFF),
    ("escher_fern", "Samambaia de Escher", "Escher Fern", 0x463868, 0x9A84D8),
    ("gravity_bloom", "Flor Gravitacional", "Gravity Bloom", 0x2E3868, 0x6CE4FF),
    ("echo_mushroom", "Cogumelo Eco", "Echo Mushroom", 0x3C2C54, 0xC88CFF),
    ("chasm_vine", "Trepadeira do Precipício", "Chasm Vine", 0x3E4652, 0x7C94A8),
    ("spiral_reed", "Junco Espiral", "Spiral Reed", 0x4A3C62, 0x9E88D4),
    # 8 Exotic
    ("arc_grass", "Capim de Arco Elétrico", "Electric Arc Grass", 0x24567A, 0x66EEFF),
    ("monolith_lichen", "Líquen de Monólito", "Monolith Lichen", 0x6E747E, 0xB8C2CC),
    ("fissure_blossom", "Flor da Fenda Tectônica", "Tectonic Fissure Blossom", 0x4E4644, 0xFFB838),
    ("basalt_fern", "Samambaia de Basalto", "Basalt Fern", 0x3C4048, 0x86929C),
    ("abyssal_star_flower", "Flor Estelar Abissal", "Abyssal Star Flower", 0x1E1432, 0xFFE27A),
    ("void_lotus", "Lótus do Vazio", "Void Lotus", 0x26123C, 0xD878FF),
    ("dark_crystal_sprout", "Broto de Cristal Sombrio", "Dark Crystal Sprout", 0x1C182C, 0x78D8FF),
    ("quantum_poppy", "Papoula Quântica", "Quantum Poppy", 0x2C2448, 0xF5C852),
]
assert len(PLANTS_80) == 80, f"Expected 80 plants, got {len(PLANTS_80)}"


def render_plant_texture(pid: str, stem_hex: int, bloom_hex: int, idx: int) -> Image.Image:
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    s = hex_rgb(stem_hex)
    b = hex_rgb(bloom_hex)
    variant = idx % 6
    if variant == 0:  # Fern
        d.line([(16, 31), (16, 7)], fill=(*s, 255), width=2)
        for y in range(10, 29, 4):
            span = 4 + (y - 8) // 3
            d.line([(16, y), (16 - span, y - 3)], fill=(*s, 255), width=2)
            d.line([(16, y), (16 + span, y - 3)], fill=(*b, 255), width=2)
        d.ellipse([13, 4, 18, 9], fill=(*b, 255))
    elif variant == 1:  # Lotus / Blossom
        d.line([(16, 31), (16, 15)], fill=(*s, 255), width=2)
        d.line([(16, 25), (9, 20)], fill=(*s, 255), width=2)
        d.line([(16, 25), (23, 20)], fill=(*s, 255), width=2)
        d.polygon([(16, 6), (9, 14), (16, 19), (23, 14)], fill=(*b, 255))
        d.polygon([(16, 9), (12, 14), (16, 17), (20, 14)], fill=(255, 255, 255, 220))
    elif variant == 2:  # Glowing Mushroom / Cap
        d.rectangle([14, 17, 17, 31], fill=(*s, 255))
        d.pieslice([5, 7, 26, 23], 180, 360, fill=(*b, 255), outline=(*s, 255))
        d.rectangle([8, 13, 23, 17], fill=(*b, 255))
        for px in (10, 16, 21):
            d.point((px, 11), fill=(255, 255, 255, 240))
    elif variant == 3:  # Reeds / Grass stalks
        for bx, top in [(8, 12), (13, 6), (18, 9), (23, 14)]:
            d.line([(bx, 31), (bx + (1 if bx < 16 else -1), top)], fill=(*s, 255), width=2)
            d.ellipse([bx - 1, top - 2, bx + 2, top + 2], fill=(*b, 255))
    elif variant == 4:  # Tendril / Vine Cluster
        d.line([(16, 31), (11, 22), (18, 14), (13, 6)], fill=(*s, 255), width=2)
        d.line([(16, 31), (22, 23), (17, 16), (23, 9)], fill=(*s, 255), width=2)
        for px, py in [(13, 6), (23, 9), (11, 22), (22, 23)]:
            d.ellipse([px - 2, py - 2, px + 2, py + 2], fill=(*b, 255))
    else:  # Crystal / Spore Pod
        d.polygon([(16, 5), (10, 18), (14, 31), (18, 31), (22, 18)], fill=(*s, 255))
        d.polygon([(16, 8), (12, 18), (16, 26), (20, 18)], fill=(*b, 255))
        d.line([(16, 10), (16, 23)], fill=(255, 255, 255, 210))
    return im


# ==============================================================================
# 3. 20 NEW WEAPONS + 4 BLAME! GADGETS + GRAV-HARNESS (25 NEW ITEMS)
# ==============================================================================
ITEMS_25 = [
    # 20 New Weapons
    ("grav_sniper", "Rifle Sniper Gravitacional (BLAME!)", "Gravitational Sniper Rifle", "sniper", 0x1E222A, 0xFF2846),
    ("safeguard_pulse_carbine", "Carabina de Pulso Salvaguarda", "Safeguard Pulse Carbine", "rifle", 0xD2D6DC, 0x4CE8FF),
    ("silicon_disintegrator", "Desintegrador de Silício", "Silicon Life Disintegrator", "rifle", 0x2E1822, 0xFF4268),
    ("netsphere_rail_lance", "Lança Ferroviária da Rede", "Net-Sphere Rail Lance", "sniper", 0x282E3A, 0xF5C852),
    ("safeguard_arc_blade", "Lâmina de Arco Salvaguarda", "Safeguard Arc Blade", "blade", 0xCBD2DC, 0x52EEFF),
    ("toha_plasma_cannon", "Canhão de Plasma Toha Heavy", "Toha Heavy Plasma Cannon", "cannon", 0x3A3E46, 0xFF9428),
    ("electro_fisher_spear", "Lança dos Pescadores Elétricos", "Electro-Fisher Shock Spear", "spear", 0x5A4832, 0x5CE6FF),
    ("molecular_saw", "Serra Mono-Molecular", "Mono-Molecular Saw", "saw", 0x3C424A, 0xFF5630),
    ("gravity_hammer", "Martelo Gravitacional", "Gravitational Warhammer", "hammer", 0x2A303A, 0xE8C872),
    ("thermal_lance", "Lança Térmica Industrial", "Industrial Thermal Lance", "spear", 0x4A3A32, 0xFF6820),
    ("sonic_scattergun", "Escopeta Sônica de Choque", "Sonic Scattergun", "cannon", 0x363A46, 0x7CF4FF),
    ("nano_needle_smg", "Submetralhadora Nano-Agulha", "Nano-Needle SMG", "smg", 0x282E38, 0x56E8FF),
    ("void_cleaver", "Cutelo do Vazio", "Abyssal Void Cleaver", "blade", 0x181024, 0xC852FF),
    ("hydraulic_flak_cannon", "Canhão Flak Hidráulico", "Hydraulic Flak Cannon", "cannon", 0x5A4A38, 0xE8B44C),
    ("bio_acid_launcher", "Lançador Bio-Ácido", "Bio-Acid Launcher", "cannon", 0x26382E, 0x76FF4C),
    ("kinetic_revolver", "Revólver Cinético Pesado", "Heavy Kinetic Revolver", "smg", 0x3E424A, 0xE8C872),
    ("photon_glaive", "Glaive Fotônica Holográfica", "Holographic Photon Glaive", "spear", 0x1E384A, 0x62F4FF),
    ("disruptor_baton", "Bastão Disruptor Salvaguarda", "Safeguard Disruptor Baton", "blade", 0x2C323C, 0x4CE8FF),
    ("cryo_coolant_sprayer", "Projetor Criogênico de Fluido", "Cryo-Coolant Sprayer", "rifle", 0x2C4658, 0x9CF8FF),
    ("tachyon_crossbow", "Besta de Táquions", "Tachyon Crossbow", "sniper", 0x222634, 0x5CE6FF),
    # 4 BLAME! Gadgets + Grav-Harness
    ("killy_regen_implant", "Implante Regenerativo de Killy", "Killy Cybernetic Regen Implant", "gadget", 0x262C36, 0x4CF88A),
    ("cibo_holo_decoy", "Projetor de Isca Holográfica de Cibo", "Cibo Holographic Decoy Projector", "gadget", 0x1C2A3A, 0x5CE6FF),
    ("emp_grenade", "Granada EMP dos Pescadores Elétricos", "Electro-Fisher EMP Grenade", "orb", 0x2E343E, 0xF5C852),
    ("net_gene_scanner", "Scanner de Gene Terminal de Rede", "Net-Terminal Gene Scanner", "gadget", 0x1C2634, 0x5CE6FF),
    ("grav_harness", "Cinto Gravitacional de Travessia (Fixo)", "Soulbound Grav-Traversal Harness", "harness", 0x1E2634, 0x5CE6FF),
]
assert len(ITEMS_25) == 25


def render_item_texture(iid: str, shape: str, c1_hex: int, c2_hex: int) -> Image.Image:
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c1 = hex_rgb(c1_hex)
    c2 = hex_rgb(c2_hex)
    hi = tuple(min(255, v + 55) for v in c1)

    if shape == "sniper":
        d.line([(3, 27), (29, 3)], fill=(*c1, 255), width=4)
        d.line([(6, 22), (27, 5)], fill=(*c2, 255), width=2)
        d.rectangle([11, 10, 20, 14], fill=(*hi, 255), outline=(*c2, 255))
        d.line([(5, 25), (10, 28)], fill=(*c1, 255), width=3)
    elif shape in ("rifle", "smg"):
        d.line([(5, 25), (26, 7)], fill=(*c1, 255), width=5)
        d.line([(9, 21), (25, 8)], fill=(*c2, 255), width=2)
        d.line([(11, 22), (12, 28)], fill=(*hi, 255), width=3)
    elif shape == "cannon":
        d.line([(4, 26), (27, 6)], fill=(*c1, 255), width=7)
        d.line([(8, 22), (25, 8)], fill=(*c2, 255), width=3)
        d.ellipse([22, 4, 29, 11], fill=(*c2, 255))
    elif shape == "blade":
        d.line([(5, 27), (11, 21)], fill=(*c1, 255), width=3)
        d.line([(9, 19), (14, 24)], fill=(*c2, 255), width=2)
        d.polygon([(11, 20), (28, 3), (29, 7), (14, 22)], fill=(*c2, 255))
        d.line([(13, 19), (27, 5)], fill=(255, 255, 255, 230))
    elif shape == "spear":
        d.line([(4, 28), (24, 8)], fill=(*c1, 255), width=2)
        d.polygon([(20, 8), (29, 3), (24, 12)], fill=(*c2, 255))
        d.line([(21, 9), (28, 4)], fill=(255, 255, 255, 220))
    elif shape == "hammer":
        d.line([(5, 27), (21, 11)], fill=(*c1, 255), width=3)
        d.polygon([(15, 7), (23, 3), (29, 11), (21, 16)], fill=(*c1, 255), outline=(*c2, 255))
        d.line([(18, 9), (25, 11)], fill=(*c2, 255), width=2)
    elif shape == "saw":
        d.line([(5, 26), (14, 18)], fill=(*c1, 255), width=4)
        d.ellipse([12, 4, 28, 20], fill=(*c1, 255), outline=(*c2, 255), width=2)
        d.ellipse([17, 9, 23, 15], fill=(*c2, 255))
    elif shape == "orb":
        d.ellipse([7, 7, 24, 24], fill=(*c1, 255), outline=(*c2, 255), width=2)
        d.ellipse([12, 12, 19, 19], fill=(*c2, 255))
        d.rectangle([13, 3, 18, 7], fill=(*hi, 255))
    elif shape == "harness":
        d.rounded_rectangle([4, 10, 27, 22], radius=4, fill=(*c1, 255), outline=(*c2, 255), width=2)
        d.ellipse([11, 11, 20, 20], fill=(*c2, 255))
        d.ellipse([14, 14, 17, 17], fill=(255, 255, 255, 255))
        d.line([(8, 10), (11, 5)], fill=(*c2, 255), width=2)
        d.line([(23, 10), (20, 5)], fill=(*c2, 255), width=2)
    else:  # gadget
        d.rounded_rectangle([6, 6, 25, 25], radius=3, fill=(*c1, 255), outline=(*c2, 255), width=2)
        d.rectangle([10, 10, 21, 17], fill=(10, 18, 26, 255), outline=(*c2, 255))
        d.line([(12, 13), (19, 13)], fill=(*c2, 255), width=2)
        d.rectangle([13, 20, 18, 23], fill=(232, 200, 114, 255))
    return im


# ==============================================================================
# 4. 30 BRAND-NEW MOBS (10 PASSIVE + 20 HOSTILE)
# ==============================================================================
MOBS_30 = [
    # 10 Passive
    ("holo_wisp", "Fogo-Fátuo Holográfico", "Holographic Wisp", 0x164E63, 0x5CE6FF),
    ("data_jelly", "Água-Viva de Dados", "Data Jelly", 0x1E293B, 0x38BDF8),
    ("micro_welder", "Micro-Soldador Autônomo", "Micro-Welder", 0x3F3F46, 0xF59E0B),
    ("vent_crawler", "Rastejador de Ventilação", "Vent Crawler", 0x44403C, 0xA8A29E),
    ("alloy_crab", "Caranguejo de Liga Metálica", "Alloy Crab", 0x52525B, 0x38BDF8),
    ("shaft_owl", "Coruja de Poço", "Shaft Owl", 0xE2E8F0, 0xFBBF24),
    ("conduit_strider", "Andarilho de Condutos", "Conduit Strider", 0x64748B, 0x67E8F9),
    ("spore_drifter", "Flutuador de Esporos", "Spore Drifter", 0x581C87, 0xE879F9),
    ("pipe_slug", "Lesma de Tubulação", "Pipe Slug", 0x064E3B, 0x34D399),
    ("memory_orb", "Orbe de Memória 2089", "2089 Memory Orb", 0x78350F, 0xFDE047),
    # 20 Hostile
    ("safeguard_sniper", "Sniper Salvaguarda", "Safeguard Sniper", 0xD4D4D8, 0x06B6D4),
    ("safeguard_hound", "Cão de Caça Salvaguarda", "Safeguard Hound", 0xE4E4E7, 0xEF4444),
    ("safeguard_interceptor", "Interceptor Salvaguarda", "Safeguard Interceptor", 0xCBD5E1, 0x38BDF8),
    ("safeguard_enforcer", "Executor Blindado Salvaguarda", "Safeguard Enforcer", 0x27272A, 0xDC2626),
    ("silicon_assassin", "Assassino de Silício", "Silicon Life Assassin", 0x1F1218, 0xF43F5E),
    ("silicon_brute", "Brutamontes de Silício", "Silicon Life Brute", 0x2A141A, 0xEA580C),
    ("silicon_weaver", "Tecelão de Silício", "Silicon Life Weaver", 0x311022, 0xD946EF),
    ("silicon_stalker", "Perseguidor de Silício", "Silicon Life Stalker", 0x1C1917, 0xFB923C),
    ("infected_husk", "Carcaça Infectada", "Infected Husk", 0x4C0519, 0xE11D48),
    ("glitch_phantom", "Fantasma Glitch", "Glitch Phantom", 0x3B0764, 0xEC4899),
    ("corrupted_drone", "Drone Corrompido", "Corrupted Drone", 0x581C87, 0xF43F5E),
    ("holo_mimic", "Mímico Holográfico", "Holographic Mimic", 0x0E7490, 0x22D3EE),
    ("holo_sentinel", "Sentinela Holográfica", "Holographic Sentinel", 0x155E75, 0x67E8F9),
    ("fissure_golem", "Golem da Fenda Tectônica", "Tectonic Fissure Golem", 0x334155, 0xF59E0B),
    ("monolith_warden", "Guardião do Monólito", "Monolith Warden", 0x475569, 0xE2E8F0),
    ("megadeck_strider", "Andador da Planície Megadeck", "Megadeck Strider", 0x1E3A5F, 0x38BDF8),
    ("duct_leech", "Sanguessuga de Dutos", "Duct Leech", 0x1E293B, 0x10B981),
    ("boiler_juggernaut", "Colosso de Caldeira", "Boiler Juggernaut", 0x7C2D12, 0xFBBF24),
    ("marble_archer", "Arqueiro de Mármore", "Marble Sentinel Archer", 0xE7E5E4, 0xD97706),
    ("abyssal_leech", "Parasita Abissal", "Abyssal Leech", 0x09090B, 0xA855F7),
]
assert len(MOBS_30) == 30


def render_entity_textures(eid: str, c1_hex: int, c2_hex: int, idx: int):
    c1 = hex_rgb(c1_hex)
    c2 = hex_rgb(c2_hex)
    seed = 9000 + idx * 47
    arr = make_noise(64, 64, c1, 14, seed)
    im = Image.fromarray(arr, "RGBA")
    d = ImageDraw.Draw(im)

    glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    dg = ImageDraw.Draw(glow)

    # Armored seam lines & biomechanical plating panels across 64x64 UV map
    for y in range(0, 64, 8):
        d.line([(0, y), (63, y)], fill=(max(0, c1[0] - 28), max(0, c1[1] - 28), max(0, c1[2] - 28), 255))
    for x in range(0, 64, 16):
        d.line([(x, 0), (x, 63)], fill=(min(255, c1[0] + 24), min(255, c1[1] + 24), min(255, c1[2] + 24), 255))

    # Glowing eyes/visor UV band + chest core + energy veins (rendered via AutoGlowingGeoLayer!)
    for rx0, ry0, rx1, ry1 in [(2, 4, 14, 7), (28, 0, 38, 6), (4, 18, 14, 22), (26, 20, 36, 24), (6, 40, 20, 42)]:
        d.rectangle([rx0, ry0, rx1, ry1], fill=(*c2, 255))
        dg.rectangle([rx0, ry0, rx1, ry1], fill=(*c2, 255))

    save_img(ASSETS / "textures" / "entity" / f"{eid}.png", im)
    save_img(ASSETS / "textures" / "entity" / f"{eid}_glowmask.png", glow)


def main():
    pt_br_path = ASSETS / "lang" / "pt_br.json"
    en_us_path = ASSETS / "lang" / "en_us.json"
    pt_br = json.loads(pt_br_path.read_text(encoding="utf-8"))
    en_us = json.loads(en_us_path.read_text(encoding="utf-8"))

    # 1. Generate 90 New Blocks
    pickaxe_tag_path = MC_DATA / "tags" / "block" / "mineable" / "pickaxe.json"
    pickaxe_tag = json.loads(pickaxe_tag_path.read_text(encoding="utf-8"))
    pickaxe_vals = set(pickaxe_tag.get("values", []))

    for i, (bid, pt_name, en_name, style, c1, c2) in enumerate(BLOCKS_90):
        tex = render_block_texture(bid, style, c1, c2, i)
        tpath = ASSETS / "textures" / "block" / f"{bid}.png"
        save_img(tpath, tex)

        if bid not in TRANSLUCENT_BLOCKS and bid not in CUTOUT_BLOCKS:
            is_metal = style in ("panel", "machinery", "hazard", "console", "furnace", "vent")
            is_emissive = style in ("lamp", "console", "furnace", "glitch", "pod")
            generate_pbr_pair(tpath, is_metal, is_emissive)

        save_json(ASSETS / "blockstates" / f"{bid}.json", {
            "variants": {"": {"model": f"palimpsest:block/{bid}"}}
        })

        bmodel = {"parent": "minecraft:block/cube_all", "textures": {"all": f"palimpsest:block/{bid}"}}
        if bid in TRANSLUCENT_BLOCKS:
            bmodel["render_type"] = "minecraft:translucent"
        elif bid in CUTOUT_BLOCKS:
            bmodel["render_type"] = "minecraft:cutout"
        save_json(ASSETS / "models" / "block" / f"{bid}.json", bmodel)
        save_json(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"palimpsest:block/{bid}"})

        if bid not in INDESTRUCTIBLE_BLOCKS:
            save_json(DATA / "loot_table" / "blocks" / f"{bid}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"palimpsest:{bid}"}]}]
            })
            pickaxe_vals.add(f"palimpsest:{bid}")

        pt_br[f"block.palimpsest.{bid}"] = pt_name
        en_us[f"block.palimpsest.{bid}"] = en_name

    pickaxe_tag["values"] = sorted(pickaxe_vals)
    save_json(pickaxe_tag_path, pickaxe_tag)

    # 2. Generate 80 New Plants
    for i, (pid, pt_name, en_name, stem, bloom) in enumerate(PLANTS_80):
        tex = render_plant_texture(pid, stem, bloom, i)
        save_img(ASSETS / "textures" / "block" / f"{pid}.png", tex)
        save_json(ASSETS / "blockstates" / f"{pid}.json", {
            "variants": {"": {"model": f"palimpsest:block/{pid}"}}
        })
        save_json(ASSETS / "models" / "block" / f"{pid}.json", {
            "parent": "minecraft:block/cross",
            "render_type": "minecraft:cutout",
            "textures": {"cross": f"palimpsest:block/{pid}"}
        })
        save_json(ASSETS / "models" / "item" / f"{pid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"palimpsest:block/{pid}"}
        })
        save_json(DATA / "loot_table" / "blocks" / f"{pid}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"palimpsest:{pid}"}]}]
        })
        pt_br[f"block.palimpsest.{pid}"] = pt_name
        en_us[f"block.palimpsest.{pid}"] = en_name

    # 3. Generate 20 New Weapons + 4 BLAME! Gadgets + Grav-Harness
    for iid, pt_name, en_name, shape, c1, c2 in ITEMS_25:
        tex = render_item_texture(iid, shape, c1, c2)
        save_img(ASSETS / "textures" / "item" / f"{iid}.png", tex)
        parent = "minecraft:item/generated" if shape in ("gadget", "orb", "harness") else "minecraft:item/handheld"
        save_json(ASSETS / "models" / "item" / f"{iid}.json", {
            "parent": parent,
            "textures": {"layer0": f"palimpsest:item/{iid}"}
        })
        pt_br[f"item.palimpsest.{iid}"] = pt_name
        en_us[f"item.palimpsest.{iid}"] = en_name

    # 4. Generate 30 New Mobs (Textures + Glowmasks + Spawn Egg Models + Underwater Tag)
    uw_tag_path = MC_DATA / "tags" / "entity_type" / "can_breathe_under_water.json"
    uw_tag = json.loads(uw_tag_path.read_text(encoding="utf-8")) if uw_tag_path.exists() else {"replace": False, "values": []}
    uw_vals = set(uw_tag.get("values", []))

    for i, (eid, pt_name, en_name, c1, c2) in enumerate(MOBS_30):
        render_entity_textures(eid, c1, c2, i)
        save_json(ASSETS / "models" / "item" / f"{eid}_spawn_egg.json", {
            "parent": "minecraft:item/template_spawn_egg"
        })
        pt_br[f"entity.palimpsest.{eid}"] = pt_name
        en_us[f"entity.palimpsest.{eid}"] = en_name
        pt_br[f"item.palimpsest.{eid}_spawn_egg"] = f"Ovo Gerador de {pt_name}"
        en_us[f"item.palimpsest.{eid}_spawn_egg"] = f"{en_name} Spawn Egg"
        uw_vals.add(f"palimpsest:{eid}")

    uw_tag["values"] = sorted(uw_vals)
    save_json(uw_tag_path, uw_tag)

    # 5. Recipes for Iconic BLAME! Weapons, Gadgets & Functional Blocks
    recipes = {
        "grav_sniper": (["CCC", "SQS", "  D"], {"C": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap", "Q": "palimpsest:quantum_core", "D": "palimpsest:brass_alloy"}, "palimpsest:grav_sniper", 1),
        "net_gene_scanner": ([" C ", "SQR", " S "], {"C": "palimpsest:data_conductor", "S": "palimpsest:structural_scrap", "Q": "palimpsest:energy_cell", "R": "palimpsest:brass_alloy"}, "palimpsest:net_gene_scanner", 1),
        "killy_regen_implant": ([" M ", "MQM", " C "], {"M": "palimpsest:med_injector", "Q": "palimpsest:quantum_core", "C": "palimpsest:data_conductor"}, "palimpsest:killy_regen_implant", 1),
        "cibo_holo_decoy": ([" C ", "CEC", " S "], {"C": "palimpsest:data_conductor", "E": "palimpsest:energy_cell", "S": "palimpsest:structural_scrap"}, "palimpsest:cibo_holo_decoy", 1),
        "emp_grenade": ([" S ", "SES", " S "], {"S": "palimpsest:structural_scrap", "E": "palimpsest:energy_cell"}, "palimpsest:emp_grenade", 4),
        "toha_gravity_furnace": (["SBS", "BQE", "SBS"], {"S": "palimpsest:structural_scrap", "B": "palimpsest:brass_alloy", "Q": "palimpsest:quantum_core", "E": "palimpsest:energy_cell"}, "palimpsest:toha_gravity_furnace", 1),
        "builder_schematic_beacon": ([" C ", "SBS", "SSS"], {"C": "palimpsest:data_conductor", "B": "palimpsest:brass_alloy", "S": "palimpsest:structural_scrap"}, "palimpsest:builder_schematic_beacon", 1),
        "zero_g_corridor_block": (["SCS", "CEC", "SCS"], {"S": "palimpsest:structural_scrap", "C": "palimpsest:data_conductor", "E": "palimpsest:energy_cell"}, "palimpsest:zero_g_corridor_block", 4),
    }
    for rname, (pat, key_map, out_id, count) in recipes.items():
        save_json(DATA / "recipe" / f"{rname}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pat,
            "key": {k: {"item": v} for k, v in key_map.items()},
            "result": {"id": out_id, "count": count}
        })

    # 6. Biomes & Keybind Translations
    pt_br["biome.palimpsest.holographic_sector"] = "Setor Holográfico — Rede de Ilusão"
    en_us["biome.palimpsest.holographic_sector"] = "Holographic Sector — Network of Illusion"
    pt_br["biome.palimpsest.corrupted_infection"] = "Setor Infectado — Anomalia Corrompida"
    en_us["biome.palimpsest.corrupted_infection"] = "Corrupted Infection Sector — Glitched Anomaly"
    pt_br["key.palimpsest.gbe_mode"] = "Trocar Modo (GBE / Sniper / Cinto / Translocalizador)"
    en_us["key.palimpsest.gbe_mode"] = "Switch Mode (GBE / Sniper / Harness / Translocator)"

    save_json(pt_br_path, pt_br)
    save_json(en_us_path, en_us)

    print(f"SUCCESS: Generated {len(BLOCKS_90)} blocks, {len(PLANTS_80)} plants, {len(ITEMS_25)} items/weapons, {len(MOBS_30)} mobs + spawn eggs + recipes + translations!")


if __name__ == "__main__":
    main()
