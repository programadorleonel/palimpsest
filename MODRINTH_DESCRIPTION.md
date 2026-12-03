# PALIMPSEST — Modrinth Project Setup & Complete Description (English)

Use the fields below to fill out your **Modrinth Project Creation** form directly, then copy the **Full Project Description** section into Modrinth's Markdown Description editor.

---

## Modrinth Form Fields (Copy & Paste)

- **Project Name:** `PALIMPSEST`
- **URL Slug:** `palimpsest`
- **Icon / Logo:** Upload `palimpsest_logo.png` (1024×1024 PNG in the project root)
- **Short Summary (196 / 200 chars):**
  > `Cyber-brutalist BLAME! total conversion: infinite 18-biome Megastructure, 3D noise worldgen, 31 3D weapons, 12 armor sets, 5 tech drills, 5 tiered chests, 3D base map, 171 crafts & power cycles.`
- **Mod Loaders:** `NeoForge`
- **Minecraft Version:** `1.21.1` (NeoForge `21.1.148+`, Java `21`)
- **Environment:** `Client and Server` (Required on both)
- **Primary Categories:** `Adventure`, `World Generation`, `Technology`, `Equipment`, `Mobs`
- **License:** `GPL-3.0` (`GNU General Public License v3.0`)
- **Source Code URL:** `https://github.com/programadorleonel/palimpsest`
- **Issues URL:** `https://github.com/programadorleonel/palimpsest/issues`
- **Required Dependencies:**
  - **GeckoLib 4** (`4.7.0+`, NeoForge 1.21.1) — *Required*
- **Recommended Optional Mods:**
  - **Sodium** + **Iris Shaders** (with LabPBR enabled for 64×64 normal/specular maps)
  - **Lithium**, **ImmediatelyFast**, **FerriteCore**
  - **Sound Physics Remastered** (massive architectural reverb inside megacaverns)
  - **Distant Horizons** (multi-kilometer megastructure sightlines)

---

## Full Project Description (Paste into Modrinth Description Box)

> *"Without humans carrying the Net Terminal Gene, the Builders never received the order to stop. The City expanded for millennia — stratum upon stratum, swallowing skies, eras, and memory itself."*

# PALIMPSEST

**PALIMPSEST** is an atmospheric, cyber-brutalist total conversion mod for **Minecraft 1.21.1 (NeoForge)** inspired by Tsutomu Nihei's ***BLAME!*** and monumental sci-fi architecture. It replaces the familiar Overworld with a **vertically infinite Megastructure** spanning **18 architectural biomes**, powered by volumetric **3D noise world generation**, a **4-Act narrative campaign**, **31 animated 3D GeckoLib weapons**, **12 custom 3D armor sets**, **73 entities & 12 multi-phase bosses**, **148 auto-fillable crafting recipes**, **living faction warfare**, and **dynamic Megastructure Power Grid cycles**.

---

## Core Highlights

- **Vertically Infinite Megastructure:** Seamless vertical stratum streaming across an ultra-deep **768-block playable void** (`Y = -238` to `Y = +490`) looping infinitely across epochs and architectural eras.
- **Volumetric 3D Noise Worldgen:** C2-smooth 3D FBM, Ridged, Domain-Warped, and Worley cellular noise carve towering overhangs, organic girder vaults, weathered steel strata, rare ruined urban megablocks, and **4 mineable 3D resource veins** embedded directly into concrete walls.
- **31 Animated 3D Weapons & 12 Full 3D Armor Sets:** Wield the iconic **Gravitational Beam Emitter (GBE Mk-I & Mk-II)**, **3km Gravitational Sniper Rifle** with 6× telescopic ADS zoom, Plasma Cutters, Rail Lances, Void Cleavers, Hydraulic Harpoons, and forge **12 sector-themed 3D exosuits** with set bonuses.
- **148 Crafting Recipes with 1-Click Recipe Book Auto-Fill:** Every armor set, 3D weapon, tool, architectural block, and survival station is unlocked directly in the **3×3 Crafting Table Recipe Book** (sorted across Equipment, Building, Redstone, and Misc tabs) with native **1-click Auto-Fill** — accessible via any Crafting Table, the **Industrial Fabricator**, or the **`[K]` Molecular Synthesizer**.
- **Dynamic Power Grid Cycles:** The entire Megastructure breathes on a living electrical cycle — transitioning from **Nominal Operation** to **High-Voltage Power Surges** (lightning arcs and inductive weapon overcharge) and terrifying **Sector Blackouts** (pitch darkness, flickering emergency relays, making flashlights and Portable Safe Domes vital).
- **Living Ecosystem & Faction Warfare:** Encounter **Safeguard Exterminators** clashing live against **Silicon Lifeforms**, **Builders & Maintenance Drones** actively welding structural breaches in real time, distressed **Enclave Survivors** firing red emergency flares, collapsible rusted catwalk grates, and pressurized steam geysers.
- **4-Act Narrative Campaign & Safeguard Alert System:** Uncover the fate of the Net Terminal Gene across **4 Story Acts**, **14 Multi-Floor Missions** with 3D HUD waypoints, **16 permanent Netsphere Logs**, dynamic **Safeguard threat escalation**, and **two distinct endings**.
- **64×64 HD LabPBR Visuals & Custom Audio:** **252 custom blocks** with high-resolution **64×64 textures** (albedo, `_n` normal maps, and `_s` specular/emissive LabPBR maps), **11 Connected Texture (CTM) packs**, and **54 custom cyber-brutalist sound effects & ambient loops**.

---

## The 18 Megastructure Sectors

Explore 18 distinct architectural biomes arranged across vertical strata and Voronoi macro-sectors, each with unique lighting, fog, fauna, boss arenas, and craftable sector alloys:

| # | Sector Biome | Altitude | Threat Tier | Signature Material |
| :-: | :--- | :-: | :-: | :--- |
| 0 | **Brutalist Industrial** — Active Machinery | `+64m` | Tier I | Brutalist Alloy |
| 1 | **Classical Ruins** — Roman / Elven Monoliths | `+320m` | Tier II | Quantum Marble |
| 2 | **Gothic Victorian** — Steam Cathedral | `-192m` | Tier II | Pressurized Bronze |
| 3 | **Aquatic Aqueducts** — Flooded Substrata | `-448m` | Tier II | Hydraulic Plate |
| 4 | **Vertical Elevators** — Endless Lift Shafts | `+576m` | Tier V | Safeguard Frame |
| 5 | **Labyrinth Stairs** — Non-Euclidean Geometry | `+832m` | Tier V | Safeguard Frame |
| 6 | **Abyssal Void** — The Central Chasm | `-960m` | Tier VI | Horizon Matter |
| 7 | **Megadeck Expanse** — Toha Heavy Lightning Plains | `+192m` | Tier III | Toha Core |
| 8 | **Monolith Field** — Displaced Builder Blocks | `+448m` | Tier IV | Tectonic Slate |
| 9 | **Conduit Jungle** — Giant Hydraulic Arteries | `-320m` | Tier II | Hydraulic Plate |
| 10 | **Tectonic Fissure** — Steel-Rock Rift Viaducts | `-576m` | Tier IV | Tectonic Slate |
| 11 | **Service Shafts** — Electro-Fisher Ducts | `-64m` | Tier I | Fisher Mesh |
| 12 | **Holographic Sector** — Illusion Network | `+704m` | Tier III | Holo Prism |
| 13 | **Corrupted Infection** — Silicon Anomaly | `-704m` | Tier IV | Silicon Chitin |
| 14 | **Cyber Megacity** — Subterranean Neon Atrium | `+128m` | Tier III | Megacity Fiber |
| 15 | **Ivory Citadel** — Alabaster Arch Canyons | `+512m` | Tier II | Quantum Marble |
| 16 | **Black Horizon** — Cracked Abyssal Spiral | `-832m` | Tier VI | Horizon Matter |
| 17 | **Obsidian Expanse** — Solitary Zenith Bastion | `+960m` | Tier VI | Horizon Matter |

---

## Survival, Mining & Crafting Loop

1. **Mine 3D Resource Veins:** Four volumetric veins generate naturally inside Megastructure walls and crevices — **Salvage Alloy Vein** (Structural Scrap), **Energized Conduit Vein** (Data Conductors & Energy Cells), **Pressurized Brass Vein** (Brass Alloy), and **Quantum Crystal Vein** (Quantum Cores & Memory Shards) — each with a bonus chance to yield the current sector's rare armor material.
2. **Craft Anywhere with 1-Click Auto-Fill:**
   - Craft an **Industrial Fabricator (3×3)** directly in your 2×2 inventory using `4× Structural Scrap`, or use the fabricators pre-installed at Spawn and every Safe Zone.
   - All **148 PALIMPSEST recipes** automatically populate your **Recipe Book** (organized into Equipment, Building, Redstone, and Misc) with **1-click Auto-Fill** into the 3×3 grid (`Shift + Click` fills maximum stacks).
   - You can also press **`[K]`** anytime to open the **Molecular Synthesizer** for direct Act-gated fabrication or click **`3×3 GRID`** to switch straight into the auto-filling crafting table.
3. **Track Rare Landmarks with the Signal Locator:** Rare multi-story ruined urban complexes, supply vaults, enclaves, and boss arenas are intentionally scarce across the vast Megastructure. Use the **Signal Locator** (`Right-Click` to fire a holographic guide beam; `Shift + Right-Click` to cycle target types) to hunt down points of interest across kilometers of megastructures.
4. **Build Your Own Safe Zones:** Craft and place a **Portable Safe Dome Generator** anywhere in the world to project a persistent **14-meter Safe Zone** that blocks hostile spawns, clears Safeguard Alert buildup, and shelters you through Sector Blackouts.

---

## Controls & Interface

| Key / Input | Function |
| :--- | :--- |
| **`L`** | **Netsphere Codex** — 4-Act Campaign Tracker, 16 Lore Logs & Safeguard Alert status |
| **`J`** | **Mission Terminal** — 14 Multi-Floor Contracts with live 3D Waypoint tracking |
| **`K`** | **Molecular Synthesizer** — Direct blueprint crafting + `3×3 GRID` auto-fill table |
| **`M`** | **Voronoi Sector Radar** — 18-Biome Scanner, Map & Bestiary |
| **`Left Alt`** | **Weapon Mode Radial** — GBE Power Levels 1–4, Sniper 1km–3km, Grav-Harness & Translocator modes |
| **`V`** | **Telescopic ADS Zoom** — 6× optical zoom for long-range precision rifles |
| **`Shift + Right-Click`** | On **Synthesizer Bench**: opens the 3×3 Industrial Fabricator directly · On **Signal Locator**: switches tracked target type |

---

## Performance & Optimization

PALIMPSEST is engineered from the ground up for smooth frame rates and server TPS even inside massive vertical architecture and PBR shader packs:

- **Lock-free O(1) Sector Cache** for Sodium chunk meshing, biome tinting, atmospheric fog, and HUD updates.
- **4×16×4 Trilinear 3D Noise Lattice** with uniform-sector fast paths during chunk generation.
- **Budgeted Vertical Stratum Streaming** with O(1) `BlockEntity` section skipping.
- **Hysteresis-Gated Dynamic Lighting** (active light sources only — zero chunk-rebuild stutters when moving under Iris PBR).
- **GeckoLib Entity Distance Culling** (`76m` standard mobs / `160m` bosses and colossi) and balanced local spawn caps.

---

## Quick Start & Installation

1. Install **Minecraft 1.21.1** with **NeoForge `21.1.148+`** (Java 21).
2. Download and install **GeckoLib 4 (`4.7.0+`)** for NeoForge 1.21.1.
3. Drop `palimpsest-<version>.jar` into your `mods/` folder.
4. *(Optional, Highly Recommended)* Install **Sodium**, **Iris Shaders** (enable **LabPBR** in shader settings for metallic steel sheen and glowing emissive conduits), **Lithium**, **ImmediatelyFast**, and **Sound Physics Remastered**.
5. Create a new world — you will awaken inside the **Primary Safe Dome** equipped with your starter **Grav-Harness**, **Signal Locator**, **Sector Translocator**, scanners, rations, and immediate access to both the **Industrial Fabricator (3×3)** and **Molecular Synthesizer (`[K]`)**.

---

## License & Credits

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
Source code & issue tracker: [github.com/programadorleonel/palimpsest](https://github.com/programadorleonel/palimpsest)
Developed by the **PALIMPSEST Collective**. Inspired by the architectural scale and cyber-brutalist atmosphere of Tsutomu Nihei's *BLAME!*.
