#!/usr/bin/env python3
"""v1.2.3 Recipe Book Overhaul:
1. Adds balanced 3x3 crafting recipes for all 19 expansion 3D weapons using sector materials.
2. Assigns accurate Minecraft 1.21.1 Recipe Book categories ('equipment', 'building', 'redstone', 'misc')
   to ALL 140 PALIMPSEST recipes so every recipe appears cleanly organized with 1-click auto-fill!"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RECIPES_DIR = ROOT / "src/main/resources/data/palimpsest/recipe"

# 19 balanced themed 3x3 recipes for all expansion 3D weapons!
NEW_WEAPON_RECIPES = {
    "safeguard_pulse_carbine": ("mat_safeguard_frame", "data_conductor", "energy_cell", ["MM ", "MDM", " CS"]),
    "silicon_disintegrator":   ("mat_silicon_chitin", "quantum_core", "data_conductor", ["MMQ", "MDM", " SS"]),
    "netsphere_rail_lance":    ("mat_safeguard_frame", "quantum_core", "data_conductor", ["  M", "MQD", "SM "]),
    "safeguard_arc_blade":     ("mat_safeguard_frame", "data_conductor", "energy_cell", ["  M", " DM", "SC "]),
    "toha_plasma_cannon":      ("mat_toha_core", "quantum_core", "energy_cell", ["MMM", "MQC", "SS "]),
    "electro_fisher_spear":    ("mat_fisher_mesh", "data_conductor", "energy_cell", ["  M", " DC", "S  "]),
    "molecular_saw":           ("mat_brutalist_alloy", "brass_alloy", "energy_cell", ["MM ", "MBM", "SC "]),
    "gravity_hammer":          ("mat_tectonic_slate", "quantum_core", "structural_scrap", ["MMM", "MQM", " S "]),
    "thermal_lance":           ("mat_toha_core", "brass_alloy", "energy_cell", ["  M", "MBC", "S  "]),
    "sonic_scattergun":        ("mat_megacity_fiber", "data_conductor", "energy_cell", ["MM ", "MDC", " SS"]),
    "nano_needle_smg":         ("mat_megacity_fiber", "data_conductor", "structural_scrap", [" M ", "MDM", " SS"]),
    "void_cleaver":            ("mat_horizon_matter", "quantum_core", "structural_scrap", [" MM", "QMM", "S  "]),
    "hydraulic_flak_cannon":   ("mat_hydraulic_plate", "brass_alloy", "energy_cell", ["MM ", "MBC", "SS "]),
    "bio_acid_launcher":       ("mat_silicon_chitin", "brass_alloy", "energy_cell", ["MM ", "MBC", " SS"]),
    "kinetic_revolver":        ("mat_brutalist_alloy", "brass_alloy", "structural_scrap", ["MM ", " B ", "S  "]),
    "photon_glaive":           ("mat_holo_prism", "data_conductor", "energy_cell", ["  M", "MDM", "CS "]),
    "disruptor_baton":         ("mat_fisher_mesh", "energy_cell", "structural_scrap", ["  M", " C ", "S  "]),
    "cryo_coolant_sprayer":    ("mat_hydraulic_plate", "energy_cell", "data_conductor", ["MM ", "MCD", "SS "]),
    "tachyon_crossbow":        ("mat_holo_prism", "quantum_core", "data_conductor", ["MDM", "MQM", " S "]),
}

# 8 additional Synthesizer & Core Survival recipes so EVERY craftable mod item is ALSO in the 3x3 Crafting Table!
EXTRA_SYNTH_AND_CORE_RECIPES = {
    "netsphere_codex_device": {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": [" S ", "SDS", " S "],
        "key": {
            "S": {"item": "palimpsest:structural_scrap"},
            "D": {"item": "palimpsest:data_conductor"}
        },
        "result": {"id": "palimpsest:netsphere_codex_device", "count": 1}
    },
    "netsphere_signature_fragment": {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": [" D ", "DCD", " C "],
        "key": {
            "D": {"item": "palimpsest:data_conductor"},
            "C": {"item": "palimpsest:energy_cell"}
        },
        "result": {"id": "palimpsest:netsphere_signature_fragment", "count": 1}
    },
    "net_terminal_gene_seal": {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": [" Q ", "QKQ", " D "],
        "key": {
            "Q": {"item": "palimpsest:quantum_core"},
            "K": {"item": "palimpsest:net_terminal_keycard"},
            "D": {"item": "palimpsest:data_conductor"}
        },
        "result": {"id": "palimpsest:net_terminal_gene_seal", "count": 1}
    },
    "grav_harness": {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": ["S S", "DQD", "S S"],
        "key": {
            "S": {"item": "palimpsest:structural_scrap"},
            "D": {"item": "palimpsest:data_conductor"},
            "Q": {"item": "palimpsest:quantum_core"}
        },
        "result": {"id": "palimpsest:grav_harness", "count": 1}
    },
    "gravitational_beam_emitter": {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": ["BB ", "DQB", " S "],
        "key": {
            "B": {"item": "palimpsest:brass_alloy"},
            "D": {"item": "palimpsest:data_conductor"},
            "Q": {"item": "palimpsest:quantum_core"},
            "S": {"item": "palimpsest:structural_scrap"}
        },
        "result": {"id": "palimpsest:gravitational_beam_emitter", "count": 1}
    },
    "energy_cell": {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": [" B ", "D D", " B "],
        "key": {
            "B": {"item": "palimpsest:brass_alloy"},
            "D": {"item": "palimpsest:data_conductor"}
        },
        "result": {"id": "palimpsest:energy_cell", "count": 2}
    },
    "quantum_core": {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["DCD", "CBC", "DCD"],
        "key": {
            "D": {"item": "palimpsest:data_conductor"},
            "C": {"item": "palimpsest:energy_cell"},
            "B": {"item": "palimpsest:brass_alloy"}
        },
        "result": {"id": "palimpsest:quantum_core", "count": 1}
    },
    "ration_bar": {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [
            {"item": "palimpsest:purified_algae"},
            {"item": "palimpsest:purified_algae"},
            {"item": "palimpsest:edible_biolum_mushroom"}
        ],
        "result": {"id": "palimpsest:ration_bar", "count": 2}
    }
}


def classify_category(res_id: str) -> str:
    item = res_id.replace("palimpsest:", "")
    # Equipment: armors, weapons, tools, scanners, shields, harness
    equip_tokens = (
        "_helmet", "_chestplate", "_leggings", "_boots",
        "gbe", "emitter", "rifle", "cutter", "pilebunker", "cannon", "blade", "harpoon", "shield",
        "grappling", "sniper", "drill", "flashlight", "carbine", "disintegrator", "lance",
        "spear", "saw", "hammer", "scattergun", "smg", "cleaver", "launcher", "revolver",
        "glaive", "baton", "sprayer", "crossbow", "scanner", "bridge_gun", "locator",
        "translocator", "harness", "decoy", "implant", "grenade", "canteen", "claws",
        "codex", "gene_seal"
    )
    if any(tok in item for tok in equip_tokens):
        return "equipment"
    # Redstone / Mechanisms & Interactive Stations
    redstone_tokens = (
        "blast_door", "elevator", "beacon", "anchor", "dome", "furnace",
        "fabricator", "synthesizer", "zero_g", "terminal", "projector"
    )
    if any(tok in item for tok in redstone_tokens):
        return "redstone"
    # Building blocks
    building_tokens = (
        "_stairs", "_slab", "_wall", "_window", "_panel", "_elbow", "_grate", "_block"
    )
    if any(tok in item for tok in building_tokens):
        return "building"
    return "misc"


def main():
    created = 0
    for wid, (mat, core, aux, pattern) in NEW_WEAPON_RECIPES.items():
        p = RECIPES_DIR / f"{wid}.json"
        key = {"M": {"item": f"palimpsest:{mat}"}}
        joined = "".join(pattern)
        if "D" in joined:
            key["D"] = {"item": f"palimpsest:{core if core == 'data_conductor' else aux}"}
        if "Q" in joined:
            key["Q"] = {"item": f"palimpsest:{core if core == 'quantum_core' else aux}"}
        if "B" in joined:
            key["B"] = {"item": f"palimpsest:{core if core == 'brass_alloy' else aux}"}
        if "C" in joined:
            key["C"] = {"item": f"palimpsest:{core if core == 'energy_cell' else aux}"}
        if "S" in joined:
            key["S"] = {"item": "palimpsest:structural_scrap"}
        obj = {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"palimpsest:{wid}", "count": 1}
        }
        p.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
        created += 1

    for rid, obj in EXTRA_SYNTH_AND_CORE_RECIPES.items():
        p = RECIPES_DIR / f"{rid}.json"
        p.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
        created += 1

    # Add accurate Recipe Book 'category' to ALL recipe JSONs
    updated = 0
    counts = {}
    for rp in sorted(RECIPES_DIR.glob("*.json")):
        data = json.loads(rp.read_text(encoding="utf-8"))
        res_id = data.get("result", {}).get("id", "")
        cat = classify_category(res_id)
        data["category"] = cat
        # Keep clean canonical key ordering: type, category, pattern/ingredients, key, result
        ordered = {"type": data["type"], "category": cat}
        for k in ("pattern", "key", "ingredients", "result"):
            if k in data:
                ordered[k] = data[k]
        for k, v in data.items():
            if k not in ordered:
                ordered[k] = v
        rp.write_text(json.dumps(ordered, indent=2) + "\n", encoding="utf-8")
        counts[cat] = counts.get(cat, 0) + 1
        updated += 1

    print(f"Created {created} new 3D weapon recipes; categorized all {updated} recipes: {counts}")


if __name__ == "__main__":
    main()
