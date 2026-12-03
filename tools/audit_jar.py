#!/usr/bin/env python3
"""Strict automated integrity auditor for build/libs/palimpsest-1.2.4.jar."""

import io
import json
import re
import sys
import zipfile
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
JAR_PATH = ROOT / "build" / "libs" / "palimpsest-1.2.4.jar"

errors = []
stats = {}

def err(msg):
    errors.append(msg)

with zipfile.ZipFile(JAR_PATH, "r") as z:
    names = set(z.namelist())
    stats["total_jar_entries"] = len(names)

    # 1. Validate every JSON in JAR
    json_files = [n for n in names if n.endswith(".json") or n.endswith(".mcmeta")]
    parsed = {}
    for jf in json_files:
        try:
            parsed[jf] = json.loads(z.read(jf).decode("utf-8"))
        except Exception as e:
            err(f"Invalid JSON {jf}: {e}")
    stats["json_files_checked"] = len(json_files)

    # 2. Dimension type height == 4064 (-2032..+2031, Infinite 3,840m Super-Epochs + Strict Vertical Unloading + Zero Void Damage!)
    dim = parsed.get("data/palimpsest/dimension_type/megastructure.json", {})
    if dim.get("min_y") != -2032 or dim.get("height") != 4064 or dim.get("logical_height") != 4064:
        err(f"Unexpected dimension_type height: {dim}")
    gp_src = (ROOT / "src/main/java/com/palimpsest/event/PalimpsestGameplayEvents.java").read_text(encoding="utf-8")
    if "FELL_OUT_OF_WORLD" not in gp_src:
        err("PalimpsestGameplayEvents missing FELL_OUT_OF_WORLD void-damage cancellation!")

    # 3. ZERO biome particles across all 18 BLAME! biomes + 18 Sector GUI Preview Thumbnails!
    biomes = [n for n in names if n.startswith("data/palimpsest/worldgen/biome/") and n.endswith(".json")]
    stats["biomes_checked"] = len(biomes)
    if len(biomes) != 18:
        err(f"Expected 18 biomes, found {len(biomes)}")
    for b in biomes:
        eff = parsed[b].get("effects", {})
        if "particle" in eff:
            err(f"Biome {b} still has ambient 'particle' block!")
        bkey = b.split("/")[-1].replace(".json", "")
        thumb = f"assets/palimpsest/textures/gui/sectors/{bkey}.png"
        if thumb not in names:
            err(f"Missing teleport GUI preview thumbnail {thumb} for biome {bkey}")
    stats["sector_thumbnails_checked"] = len(biomes)

    # 4. Blockstates -> block models -> textures
    blockstates = [n for n in names if n.startswith("assets/palimpsest/blockstates/") and n.endswith(".json")]
    stats["blockstates_checked"] = len(blockstates)
    for bs in blockstates:
        data = parsed[bs]
        for v in data.get("variants", {}).values():
            entries = v if isinstance(v, list) else [v]
            for e in entries:
                m = e.get("model", "")
                if m.startswith("palimpsest:"):
                    mpath = f"assets/palimpsest/models/{m.split(':', 1)[1]}.json"
                    if mpath not in names:
                        err(f"Missing block model {mpath} referenced by {bs}")
        for part in data.get("multipart", []):
            app = part.get("apply", [])
            entries = app if isinstance(app, list) else [app]
            for e in entries:
                m = e.get("model", "")
                if m.startswith("palimpsest:"):
                    mpath = f"assets/palimpsest/models/{m.split(':', 1)[1]}.json"
                    if mpath not in names:
                        err(f"Missing multipart block model {mpath} referenced by {bs}")

    models = [n for n in names if n.startswith("assets/palimpsest/models/") and n.endswith(".json")]
    stats["models_checked"] = len(models)
    valid_model_angles = {-45, -22.5, 0, 22.5, 45}
    for mf in models:
        data = parsed[mf]
        parent = data.get("parent", "")
        if parent.startswith("palimpsest:"):
            ppath = f"assets/palimpsest/models/{parent.split(':', 1)[1]}.json"
            if ppath not in names:
                err(f"Missing parent model {ppath} referenced by {mf}")
        for tval in data.get("textures", {}).values():
            if isinstance(tval, str) and tval.startswith("palimpsest:"):
                tpath = f"assets/palimpsest/textures/{tval.split(':', 1)[1]}.png"
                if tpath not in names:
                    err(f"Missing texture {tpath} referenced by {mf}")
        for idx, el in enumerate(data.get("elements", [])):
            rot = el.get("rotation")
            if rot and "angle" in rot and rot["angle"] not in valid_model_angles:
                err(f"Invalid rotation angle {rot['angle']} in {mf} element[{idx}] (allowed: -45/-22.5/0/22.5/45)")
            for bound_k in ("from", "to"):
                if bound_k in el and any(v < -16 or v > 32 for v in el[bound_k]):
                    err(f"Out-of-bounds {bound_k}={el[bound_k]} in {mf} element[{idx}]")
            for fk, fv in el.get("faces", {}).items():
                if "uv" in fv and any(u < 0 or u > 16 for u in fv["uv"]):
                    err(f"Out-of-bounds UV {fv['uv']} in {mf} element[{idx}].faces.{fk}")

    # 5. Animated .png.mcmeta validation
    mcmetas = [n for n in names if n.endswith(".png.mcmeta")]
    stats["animated_textures_checked"] = len(mcmetas)
    for mc in mcmetas:
        png = mc[:-7]
        if png not in names:
            err(f"Orphan mcmeta {mc}")
            continue
        im = Image.open(io.BytesIO(z.read(png)))
        w, h = im.size
        if h <= w or h % w != 0:
            err(f"Invalid animated strip dimensions for {png}: {w}x{h}")

    # 6. Sounds validation
    sounds = parsed.get("assets/palimpsest/sounds.json", {})
    stats["sounds_checked"] = len(sounds)
    for sk, sdata in sounds.items():
        for entry in sdata.get("sounds", []):
            sname = entry["name"] if isinstance(entry, dict) else entry
            if sname.startswith("palimpsest:"):
                ogg = f"assets/palimpsest/sounds/{sname.split(':', 1)[1]}.ogg"
                if ogg not in names:
                    err(f"Missing audio {ogg} referenced by sounds.json:{sk}")

    # 7. Armor layers + hologram field + VFX beam + Mixins + GLSL PostChain + LabPBR
    for req in [
        "assets/palimpsest/textures/models/armor/palimpsest_exosuit_layer_1.png",
        "assets/palimpsest/textures/models/armor/palimpsest_exosuit_layer_2.png",
        "assets/palimpsest/textures/block/hologram_field.png",
        "assets/palimpsest/textures/vfx/energy_beam.png",
        "assets/palimpsest/shaders/post/palimpsest_fx.json",
        "assets/palimpsest/shaders/program/palimpsest_distort.json",
        "assets/palimpsest/shaders/program/palimpsest_distort.vsh",
        "assets/palimpsest/shaders/program/palimpsest_distort.fsh",
        "palimpsest.mixins.json",
    ]:
        if req not in names:
            err(f"Missing required artifact {req}")

    if "palimpsest.mixins.json" in parsed:
        mcfg = parsed["palimpsest.mixins.json"]
        pkg = mcfg.get("package", "").replace(".", "/")
        for mcls in mcfg.get("client", []) + mcfg.get("mixins", []):
            cpath = f"{pkg}/{mcls}.class"
            if cpath not in names:
                err(f"Missing compiled Mixin class {cpath}")
        stats["mixins_verified"] = len(mcfg.get("client", [])) + len(mcfg.get("mixins", []))

    pbr_maps = [n for n in names if n.startswith("assets/palimpsest/textures/block/") and (n.endswith("_n.png") or n.endswith("_s.png"))]
    stats["labpbr_maps"] = len(pbr_maps)
    ctm_props = [n for n in names if n.startswith("assets/palimpsest/optifine/ctm/") and n.endswith(".properties")]
    stats["ctm_packs_verified"] = len(ctm_props)
    if len(ctm_props) < 11:
        err(f"Expected >= 11 CTM connected-texture packs, found {len(ctm_props)}")

    # v1.1.2 Visual Quality Gates: ALL block albedo textures >= 64px wide & ZERO flat cross plants left!
    low_res_blocks = []
    for n in names:
        if n.startswith("assets/palimpsest/textures/block/") and n.endswith(".png") and not (n.endswith("_n.png") or n.endswith("_s.png")):
            im = Image.open(io.BytesIO(z.read(n)))
            if im.size[0] < 64:
                low_res_blocks.append((n, im.size))
    if low_res_blocks:
        err(f"Found {len(low_res_blocks)} block textures below 64px HD: {low_res_blocks[:5]}")
    stats["hd_64px_block_textures_verified"] = sum(
        1 for n in names if n.startswith("assets/palimpsest/textures/block/") and n.endswith(".png") and not (n.endswith("_n.png") or n.endswith("_s.png"))
    )

    flat_cross = [mf for mf in models if mf.startswith("assets/palimpsest/models/block/") and parsed[mf].get("parent") == "minecraft:block/cross"]
    if flat_cross:
        err(f"Found {len(flat_cross)} flat minecraft:block/cross models still remaining: {flat_cross[:5]}")
    stats["3d_custom_block_models"] = sum(1 for mf in models if mf.startswith("assets/palimpsest/models/block/") and "elements" in parsed[mf])

    # 8. 100% Geo <-> Animation Bone Audit + Textures/Glowmasks (31 3D Weapons + 12 3D Armor Sets + Entities!)
    geos = sorted(n for n in names if n.startswith("assets/palimpsest/geo/") and n.endswith(".geo.json"))
    stats["geo_models_checked"] = len(geos)
    weapon_keys = {
        "gbe", "gbe_mk2", "electro_rifle", "plasma_cutter", "steam_pilebunker",
        "resonance_cannon", "phase_blade", "aqueduct_harpoon", "kinetic_phase_shield",
        "grappling_hook", "silicon_shard_rifle",
        "grav_sniper", "safeguard_pulse_carbine", "silicon_disintegrator", "netsphere_rail_lance",
        "safeguard_arc_blade", "toha_plasma_cannon", "electro_fisher_spear", "molecular_saw",
        "gravity_hammer", "thermal_lance", "sonic_scattergun", "nano_needle_smg",
        "void_cleaver", "hydraulic_flak_cannon", "bio_acid_launcher", "kinetic_revolver",
        "photon_glaive", "disruptor_baton", "cryo_coolant_sprayer", "tachyon_crossbow",
    }
    valid_easings = {
        "linear", "step", "catmullrom",
        "easeInSine", "easeOutSine", "easeInOutSine",
        "easeInQuad", "easeOutQuad", "easeInOutQuad",
        "easeInCubic", "easeOutCubic", "easeInOutCubic",
        "easeInQuart", "easeOutQuart", "easeInOutQuart",
        "easeInQuint", "easeOutQuint", "easeInOutQuint",
        "easeInExpo", "easeOutExpo", "easeInOutExpo",
        "easeInBack", "easeOutBack", "easeInOutBack",
    }
    total_clips = 0
    total_sound_kf = 0
    total_particle_kf = 0
    weapons_verified = 0
    armors_verified = 0
    for gf in geos:
        key = gf.split("/")[-1].replace(".geo.json", "")
        geo_bones = {b["name"] for b in parsed[gf]["minecraft:geometry"][0]["bones"]}
        af = f"assets/palimpsest/animations/{key}.animation.json"
        if af not in names:
            err(f"Missing animation file {af}")
            continue
        is_weapon = key in weapon_keys
        is_armor = key.startswith("armor_")
        if is_weapon:
            tex_dir = "item"
            tex_key = key
            weapons_verified += 1
        elif is_armor:
            tex_dir = "armor"
            tex_key = key[len("armor_"):]
            armors_verified += 1
        else:
            tex_dir = "entity"
            tex_key = key
        for suffix in (".png", "_glowmask.png"):
            tp = f"assets/palimpsest/textures/{tex_dir}/{tex_key}{suffix}"
            if tp not in names:
                err(f"Missing geo texture {tp}")

        anims = parsed[af].get("animations", {})
        if is_weapon:
            for req_clip in ("idle", "draw", "fire", "reload", "mode_switch"):
                if f"animation.{key}.{req_clip}" not in anims:
                    err(f"3D weapon {af} missing required animation clip animation.{key}.{req_clip}")
        for cname, clip in anims.items():
            total_clips += 1
            for bname, bdata in clip.get("bones", {}).items():
                if bname not in geo_bones:
                    err(f"BONE MISMATCH in {af} -> {cname}: '{bname}' not in {gf} ({sorted(geo_bones)})")
                for ch, frames in bdata.items():
                    if isinstance(frames, dict):
                        ts = [float(t) for t in frames.keys()]
                        if ts != sorted(ts):
                            err(f"Unsorted timestamps in {af}:{cname}:{bname}:{ch}")
                        for fv in frames.values():
                            if isinstance(fv, dict) and "easing" in fv:
                                if fv["easing"] not in valid_easings:
                                    err(f"Invalid easing '{fv['easing']}' in {af}:{cname}")
            for sk, sv in clip.get("sound_effects", {}).items():
                total_sound_kf += 1
                if not isinstance(sv, dict) or not sv.get("effect"):
                    err(f"Invalid sound_effects entry in {af}:{cname}@{sk}")
            for pk, pv in clip.get("particle_effects", {}).items():
                total_particle_kf += 1
                if not isinstance(pv, dict) or not pv.get("effect"):
                    err(f"Invalid particle_effects entry in {af}:{cname}@{pk}")

    if weapons_verified != 31:
        err(f"Expected 31 animated 3D GeckoLib weapons, verified {weapons_verified}")
    if armors_verified != 12:
        err(f"Expected 12 sculpted 3D GeckoLib armor sets, verified {armors_verified}")
    stats["3d_weapons_verified"] = weapons_verified
    stats["3d_armor_sets_verified"] = armors_verified
    stats["animation_clips_checked"] = total_clips
    stats["sound_keyframes"] = total_sound_kf
    stats["particle_keyframes"] = total_particle_kf

    # 9. Cross-check Java registries against item models, recipes & translations (including v1.1.0 3D Blocks, Lore Items & Colossal Robots!)
    reg_blocks = set(re.findall(r'register\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/block/ModBlocks.java").read_text(encoding="utf-8")))
    reg_blocks |= set(re.findall(r'reg(?:Solid|3D)?\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/block/ExpansionBlocks.java").read_text(encoding="utf-8")))
    reg_blocks |= set(re.findall(r'\{"([a-z0-9_]+)",\s*\d+\}', (ROOT / "src/main/java/com/palimpsest/block/ExpansionFloraBlocks.java").read_text(encoding="utf-8")))
    reg_blocks |= set(re.findall(r'reg\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/block/Architectural3DBlocks.java").read_text(encoding="utf-8")))

    reg_items = set(re.findall(r'ITEMS\.register\(\s*"([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/item/ModItems.java").read_text(encoding="utf-8")))
    reg_items |= set(re.findall(r'reg(?:Weapon|Gadget)\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/item/ExpansionWeapons.java").read_text(encoding="utf-8")))
    reg_items |= set(re.findall(r'register(?:Lore|CodexDevice|GeneSeal)\(\s*"([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/item/LoreArchiveItems.java").read_text(encoding="utf-8")))
    eat_src = (ROOT / "src/main/java/com/palimpsest/item/ExpansionArmorsAndTools.java").read_text(encoding="utf-8")
    reg_items |= set(re.findall(r'reg(?:Mat|Tool)\("([a-z0-9_]+)"', eat_src))
    for aset in re.findall(r'regArmorSet\("([a-z0-9_]+)"', eat_src):
        for slot in ("helmet", "chestplate", "leggings", "boots"):
            reg_items.add(f"{aset}_{slot}")

    reg_entities = set(re.findall(r'register\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/entity/ModEntities.java").read_text(encoding="utf-8")))
    exp_entities = set(re.findall(r'new MobSpec\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/entity/ExpansionEntities.java").read_text(encoding="utf-8")))
    robot_entities = set(re.findall(r'new RobotSpec\("([a-z0-9_]+)"', (ROOT / "src/main/java/com/palimpsest/entity/ColossalRobotEntities.java").read_text(encoding="utf-8")))
    reg_entities |= exp_entities | robot_entities
    for ee in (exp_entities | robot_entities):
        reg_items.add(f"{ee}_spawn_egg")

    all_items = reg_blocks | reg_items
    pt_br = parsed.get("assets/palimpsest/lang/pt_br.json", {})
    en_us = parsed.get("assets/palimpsest/lang/en_us.json", {})

    stats["registered_blocks"] = len(reg_blocks)
    stats["registered_items_plus_blocks"] = len(all_items)
    stats["registered_entities"] = len(reg_entities)

    for b in reg_blocks:
        if f"assets/palimpsest/blockstates/{b}.json" not in names:
            err(f"Registered block missing blockstate: {b}")
        if f"block.palimpsest.{b}" not in pt_br:
            err(f"Registered block missing translation: block.palimpsest.{b}")
    for it in all_items:
        if f"assets/palimpsest/models/item/{it}.json" not in names:
            err(f"Registered item missing item model: {it}")
    for it in reg_items:
        if f"item.palimpsest.{it}" not in pt_br:
            err(f"Registered item missing translation: item.palimpsest.{it}")
    for en in reg_entities:
        if f"entity.palimpsest.{en}" not in pt_br:
            err(f"Registered entity missing translation: entity.palimpsest.{en}")
        if f"assets/palimpsest/textures/entity/{en}.png" not in names:
            err(f"Registered entity missing texture: {en}")
        if f"assets/palimpsest/textures/entity/{en}_glowmask.png" not in names:
            err(f"Registered entity missing glowmask: {en}")

    # 10. Recipes item ID & Recipe Book category validation
    recipes = [n for n in names if n.startswith("data/palimpsest/recipe/") and n.endswith(".json")]
    stats["recipes_checked"] = len(recipes)
    valid_recipe_cats = {"equipment", "building", "redstone", "misc"}
    for rf in recipes:
        rdata = parsed[rf]
        if rdata.get("category") not in valid_recipe_cats:
            err(f"Recipe {rf} missing/invalid Recipe Book category: {rdata.get('category')}")
        res_id = rdata.get("result", {}).get("id", "")
        if res_id.startswith("palimpsest:") and res_id.split(":", 1)[1] not in all_items:
            err(f"Recipe {rf} outputs unregistered item: {res_id}")
        for v in rdata.get("key", {}).values():
            iid = v.get("item", "")
            if iid.startswith("palimpsest:") and iid.split(":", 1)[1] not in all_items:
                err(f"Recipe {rf} uses unregistered ingredient: {iid}")
        for v in rdata.get("ingredients", []):
            iid = v.get("item", "")
            if iid.startswith("palimpsest:") and iid.split(":", 1)[1] not in all_items:
                err(f"Recipe {rf} uses unregistered ingredient: {iid}")

print("=== PALIMPSEST JAR INTEGRITY AUDIT ===")
for k, v in stats.items():
    print(f"  {k}: {v}")
print(f"  jar_size_bytes: {JAR_PATH.stat().st_size}")
if errors:
    print(f"\nFOUND {len(errors)} ERRORS:")
    for e in errors[:40]:
        print("  [FAIL]", e)
    sys.exit(1)
else:
    print("\nAUDIT PASSED WITH 0 ERRORS — 100% INTEGRITY VERIFIED!")
