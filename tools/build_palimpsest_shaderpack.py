#!/usr/bin/env python3
"""
PALIMPSEST Brutalist Realism PBR v2.0 — Ultra-Clean Iris 1.8 + Sodium 0.8 + Distant Horizons 3.3 + GeckoLib 4.7 Shaderpack
Fixes every visual artifact from v1:
  - ZERO texture warping/deformation (removed atlas-bleeding Micro-POM & noisy micro-moiré!)
  - TRUE NVIDIA FXAA 3.11 Quality Anti-Aliasing in final.fsh (eliminates jagged aliasing / serrilhado!)
  - Depth-aware bilateral-blurred Architectural SSAO (velvety smooth contact shadows, ZERO noise speckles!)
  - Silky-smooth GGX + Megastructure IBL reflections (replaces blocky screen-space raymarch artifacts!)
  - Distance-faded smooth LabPBR 1.3 normals (crisp bevels up close, zero distant shimmering!)
  - Clean translucent water & hologram blending (zero normal-buffer corruption!)
  - Full GeckoLib AutoGlowingGeoLayer (_glowmask.png) HDR bloom + seamless Distant Horizons LOD blending!
"""

import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PACK_DIR = ROOT / "shaderpacks" / "PALIMPSEST_Brutalist_PBR"
SHADERS = PACK_DIR / "shaders"
LIB_DIR = SHADERS / "lib"
LANG_DIR = SHADERS / "lang"
ZIP_PATH = ROOT / "shaderpacks" / "PALIMPSEST_Brutalist_PBR.zip"

# Clean old shader files before regenerating so no stale passes remain!
if SHADERS.exists():
    for old in list(SHADERS.rglob("*")):
        if old.is_file():
            old.unlink()

for d in (SHADERS, LIB_DIR, LANG_DIR):
    d.mkdir(parents=True, exist_ok=True)


def write_text(path: Path, text: str):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text.lstrip("\n"), encoding="utf-8", newline="\n")


def collect_palimpsest_flora():
    src = (ROOT / "src/main/java/com/palimpsest/block/ExpansionFloraBlocks.java").read_text(encoding="utf-8")
    names = sorted(set(re.findall(r'\{"([a-z0-9_]+)",\s*\d+\}', src)))
    core_flora = [
        "biolum_fungus", "giant_biolum_cap", "crystallized_algae",
        "metal_coral", "metallic_vine", "ruin_sprout", "mossy_roots",
    ]
    return [f"palimpsest:{n}" for n in sorted(set(names + core_flora))]


# =============================================================================
# 1. shaders.properties + block.properties + lang/pt_BR.lang & en_US.lang
# =============================================================================
SHADERS_PROPERTIES = """
# PALIMPSEST Brutalist Realism PBR v2.0 — Clean Anti-Aliased Iris 1.8 + Sodium 0.8 + DH 3.3 Shaderpack

texture.format.colortex0 = RGBA16F
texture.format.colortex1 = RGB10_A2
texture.format.colortex2 = RGBA8
texture.format.colortex3 = RGBA16F
texture.format.colortex4 = RGBA16F
texture.format.colortex5 = RGBA16F
texture.format.colortex6 = R8

colortex0Clear = true
colortex1Clear = true
colortex2Clear = true
colortex3Clear = true
colortex4Clear = false
colortex5Clear = false
colortex6Clear = true

oldLighting = false
oldHandLight = false
separateAo = false
clouds = off
sun = false
moon = false
stars = false
vignette = false

# Presets tuned for RTX 3050 Laptop & High-End GPUs
profile.HIGH = FXAA_ENABLED=true SSAO_SAMPLES=12 NORMAL_STRENGTH=0.80 BLOOM_STRENGTH=0.85
profile.BALANCED = FXAA_ENABLED=true SSAO_SAMPLES=8 NORMAL_STRENGTH=0.70 BLOOM_STRENGTH=0.75
profile.PERFORMANCE = FXAA_ENABLED=true SSAO_SAMPLES=0 NORMAL_STRENGTH=0.55 BLOOM_STRENGTH=0.65

screen = [LIGHTING] [PBR] [POST]
screen.LIGHTING = AMBIENT_BOOST BLOCKLIGHT_INTENSITY HANDLIGHT_STRENGTH SECTOR_DEPTH_HAZE
screen.PBR = NORMAL_STRENGTH SPECULAR_STRENGTH SSAO_SAMPLES SSAO_STRENGTH HOLO_SCANLINES
screen.POST = FXAA_ENABLED BLOOM_STRENGTH EXPOSURE CONTRAST_CURVE
"""

LANG_PT_BR = """
profile.HIGH=Alto (Realismo Máximo + FXAA)
profile.BALANCED=Equilibrado (Recomendado RTX 3050)
profile.PERFORMANCE=Desempenho (64-128 Chunks / DH)

screen.LIGHTING=Iluminação da Megaestrutura
screen.PBR=Relevo LabPBR, Reflexos & Sombras
screen.POST=Anti-Serrilhado (FXAA) & Bloom

option.AMBIENT_BOOST=Iluminação Ambiente Base
option.AMBIENT_BOOST.comment=Controla a visibilidade mínima nos setores escuros mantendo a atmosfera brutalista.
option.BLOCKLIGHT_INTENSITY=Intensidade de Luzes/Condutos
option.BLOCKLIGHT_INTENSITY.comment=Força física de refletores, condutos ciano, braseiros e luzes de setor.
option.HANDLIGHT_STRENGTH=Luz Dinâmica na Mão
option.HANDLIGHT_STRENGTH.comment=Iluminação suave emitida por armas 3D e lanternas seguradas.
option.SECTOR_DEPTH_HAZE=Profundidade Aérea Distante
option.SECTOR_DEPTH_HAZE.comment=Suave profundidade atmosférica acima de 260m sem neblina perto do jogador.

option.NORMAL_STRENGTH=Relevo LabPBR Suave (_n)
option.NORMAL_STRENGTH.comment=Intensidade do relevo tridimensional nas texturas (com suavização à distância).
option.SPECULAR_STRENGTH=Brilho Metálico & Reflexo IBL
option.SPECULAR_STRENGTH.comment=Intensidade dos reflexos especulares suaves em aço, tubos, mármore e água.
option.SSAO_SAMPLES=Qualidade das Sombras de Contato (SSAO)
option.SSAO_SAMPLES.comment=Oclusão ambiental suavizada com filtro bilateral (zero granulado).
option.SSAO_STRENGTH=Força das Sombras de Contato
option.HOLO_SCANLINES=Scanlines & Brilho Holográfico
option.HOLO_SCANLINES.comment=Efeito Fresnel e varredura luminosa nas barreiras e no Setor Holográfico.

option.FXAA_ENABLED=Anti-Serrilhado FXAA 3.11
option.FXAA_ENABLED.comment=Suaviza bordas serrilhadas em vigas, grades, escadas e armas 3D sem embaçar texturas.
option.BLOOM_STRENGTH=Intensidade do Bloom HDR
option.BLOOM_STRENGTH.comment=Brilho suave nos emissivos, neons, condutos e armas/armaduras 3D GeckoLib.
option.EXPOSURE=Exposição Filmic (ACES)
option.CONTRAST_CURVE=Contraste Brutalista
"""

LANG_EN_US = """
profile.HIGH=High (Max Realism + FXAA)
profile.BALANCED=Balanced (Recommended RTX 3050)
profile.PERFORMANCE=Performance (High Render Distance / DH)

screen.LIGHTING=Megastructure Lighting
screen.PBR=LabPBR Relief, Specular & Shadows
screen.POST=Anti-Aliasing (FXAA) & Bloom

option.AMBIENT_BOOST=Base Ambient Visibility
option.BLOCKLIGHT_INTENSITY=Conduit & Floodlight Intensity
option.HANDLIGHT_STRENGTH=Dynamic Handheld Light
option.SECTOR_DEPTH_HAZE=Distant Architectural Depth
option.NORMAL_STRENGTH=Smooth LabPBR Relief
option.SPECULAR_STRENGTH=Metallic Specular & IBL
option.SSAO_SAMPLES=Contact Shadows Quality (SSAO)
option.SSAO_STRENGTH=Contact Shadow Strength
option.HOLO_SCANLINES=Hologram Fresnel & Scanlines
option.FXAA_ENABLED=FXAA 3.11 Anti-Aliasing
option.BLOOM_STRENGTH=HDR Emissive Bloom
option.EXPOSURE=ACES Filmic Exposure
option.CONTRAST_CURVE=Brutalist Contrast
"""


def build_block_properties():
    flora_list = " ".join(collect_palimpsest_flora())
    return f"""
# PALIMPSEST Dedicated Block Material Classification (mc_Entity.x)

# 10001: Water & Condensed Hydraulic Liquid
block.10001 = minecraft:water palimpsest:condensed_water

# 10002: Solid Holographic Barriers, Floors & Grid Walls (Fresnel + Cyan Scanlines)
block.10002 = palimpsest:holo_safe_barrier palimpsest:holo_solid_floor palimpsest:holo_solid_bridge palimpsest:holo_grid_wall palimpsest:holo_phase_grate palimpsest:hologram_wall palimpsest:electro_fisher_barrier

# 10003: Illusion Trap / Glitch Floors (Subtle Phase Shimmer)
block.10003 = palimpsest:holo_fake_floor palimpsest:holo_fake_bridge palimpsest:glitch_void_tile

# 10004: Cold Cyan / High-Tech Emissives
block.10004 = palimpsest:glowing_conduit palimpsest:cyan_strip_light palimpsest:light_slit palimpsest:cool_fluorescent palimpsest:holo_beacon_node palimpsest:holo_emitter palimpsest:holo_data_panel palimpsest:zero_g_field_block palimpsest:sector_beacon palimpsest:netsphere_terminal palimpsest:lore_projector palimpsest:builder_beacon palimpsest:safeguard_download_crystal palimpsest:anomaly_pad

# 10005: Warm Amber / Industrial / Classical Emissives
block.10005 = palimpsest:industrial_floodlight palimpsest:amber_strip_light palimpsest:golden_conduit palimpsest:victorian_lamp palimpsest:classical_brazier palimpsest:reactor_core palimpsest:toha_gravity_furnace palimpsest:abyssal_star_block palimpsest:megadeck_capacitor palimpsest:capacitor_bank minecraft:glowstone minecraft:sea_lantern minecraft:lantern minecraft:torch minecraft:wall_torch minecraft:soul_lantern minecraft:soul_torch minecraft:redstone_lamp minecraft:shroomlight

# 10006: Crimson / Silicon / Corrupted / Molten Emissives
block.10006 = palimpsest:red_alert_strobe palimpsest:silicon_conduit palimpsest:infected_cyst palimpsest:glitch_matrix palimpsest:glitch_data_leak palimpsest:molten_beam_edge palimpsest:fissure_ore_vein palimpsest:silicon_assimilation_pod palimpsest:glitch_static_block

# 10007: Brushed Structural Steel, Pipes, Brass & Heavy Machinery (High-F0 Metallic PBR)
block.10007 = palimpsest:dark_structural_steel palimpsest:bolted_steel_plate palimpsest:galvanized_deck palimpsest:megadeck_panel palimpsest:corroded_metal palimpsest:heavy_pipe palimpsest:brass_gearwork palimpsest:copper_pipe_bundle palimpsest:copper_boiler_wall palimpsest:abyssal_alloy palimpsest:hazard_steel palimpsest:blast_door palimpsest:elevator_platform palimpsest:catwalk_mesh palimpsest:rusted_grate palimpsest:machinery_core palimpsest:vent_grille palimpsest:maint_console palimpsest:server_rack palimpsest:industrial_crate palimpsest:megastructure_block

# 10008: Classical & Alabaster Marble / Carved Monoliths (Polished Stone Sheen)
block.10008 = palimpsest:classical_marble palimpsest:fluted_marble palimpsest:gilded_frieze palimpsest:ancient_mosaic palimpsest:carved_inscription palimpsest:faceless_statue

# 10009: PALIMPSEST Subterranean & Bioluminescent Flora (Gentle Airflow Sway)
block.10009 = {flora_list} minecraft:short_grass minecraft:tall_grass minecraft:fern minecraft:vine minecraft:glow_lichen
"""


# =============================================================================
# 2. SHARED GLSL LIBRARY: lib/common.glsl
# =============================================================================
COMMON_GLSL = """
// ============================================================================
// PALIMPSEST BRUTALIST REALISM PBR v2.0 — Clean LabPBR, GGX + IBL & ACES Math
// ============================================================================

#define AMBIENT_BOOST 1.05        // [0.70 0.85 0.95 1.05 1.20 1.35]
#define BLOCKLIGHT_INTENSITY 1.20 // [0.75 1.00 1.20 1.45 1.75]
#define HANDLIGHT_STRENGTH 1.10   // [0.00 0.50 0.85 1.10 1.45]
#define SECTOR_DEPTH_HAZE 0.45    // [0.00 0.25 0.45 0.70 1.00]

#define NORMAL_STRENGTH 0.70      // [0.00 0.35 0.55 0.70 0.95 1.25]
#define SPECULAR_STRENGTH 1.00    // [0.00 0.50 0.80 1.00 1.35]
#define SSAO_SAMPLES 8            // [0 4 8 12]
#define SSAO_STRENGTH 0.48        // [0.00 0.25 0.38 0.48 0.65]
#define HOLO_SCANLINES            // Animated hologram Fresnel & scanlines

#define FXAA_ENABLED              // High-quality FXAA 3.11 anti-aliasing
#define BLOOM_STRENGTH 0.75       // [0.00 0.40 0.60 0.75 1.00 1.35]
#define EXPOSURE 1.05             // [0.85 0.95 1.05 1.15 1.25]
#define CONTRAST_CURVE 1.05       // [0.95 1.00 1.05 1.12 1.20]

const float PI = 3.14159265;

vec3 toLinear(vec3 c) {
    return pow(max(c, vec3(0.0)), vec3(2.2));
}

vec3 toSRGB(vec3 c) {
    return pow(max(c, vec3(0.0)), vec3(1.0 / 2.2));
}

float luma(vec3 c) {
    return dot(c, vec3(0.2126, 0.7152, 0.0722));
}

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

// Smooth 2D ripple noise exclusively for animated water surfaces
float waterNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash12(i);
    float b = hash12(i + vec2(1.0, 0.0));
    float c = hash12(i + vec2(0.0, 1.0));
    float d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

// LabPBR 1.3 normal unpack (clean & clamped so normals never invert!)
vec3 unpackLabPBRNormal(vec4 normalSample, float strength) {
    vec2 xy = clamp((normalSample.rg * 2.0 - 1.0) * strength, vec2(-0.85), vec2(0.85));
    float z = sqrt(max(0.10, 1.0 - dot(xy, xy)));
    return normalize(vec3(xy, z));
}

struct LabPBRMaterial {
    float roughness;
    float smoothness;
    float metallic;
    vec3 f0;
    float cavityAO;
    float emissive;
};

LabPBRMaterial unpackLabPBR(vec4 specSample, vec4 normSample, vec3 albedoLinear, int matId) {
    LabPBRMaterial m;
    float rawSmooth = specSample.r;
    float rawF0     = specSample.g;
    float rawEmis   = (specSample.a > 0.996) ? 0.0 : specSample.a;

    bool hasSpecMap = (specSample.r + specSample.g + specSample.b > 0.01);
    if (!hasSpecMap) {
        if (matId == 10007) {          // Steel / pipes / brass
            rawSmooth = 0.56;
            rawF0     = 0.92;
        } else if (matId == 10008) {   // Classical & Alabaster marble
            rawSmooth = 0.48;
            rawF0     = 0.06;
        } else if (matId == 10001) {   // Water
            rawSmooth = 0.94;
            rawF0     = 0.03;
        } else if (matId == 10002 || matId == 10003) { // Holograms
            rawSmooth = 0.78;
            rawF0     = 0.12;
        } else if (matId == 10009) {   // Flora
            rawSmooth = 0.24;
            rawF0     = 0.04;
        } else {                       // Concrete / monolith / stone
            rawSmooth = 0.20;
            rawF0     = 0.04;
        }
    }

    if (matId == 10007) {
        rawSmooth = max(rawSmooth, 0.50);
        rawF0     = max(rawF0, 0.91);
    } else if (matId == 10008) {
        rawSmooth = max(rawSmooth, 0.42);
    }

    m.smoothness = clamp(rawSmooth, 0.05, 0.95);
    m.roughness  = clamp((1.0 - m.smoothness) * (1.0 - m.smoothness), 0.05, 0.96);
    m.metallic   = (rawF0 >= (229.5 / 255.0)) ? 1.0 : 0.0;
    m.f0         = mix(vec3(clamp(rawF0, 0.03, 0.20)), albedoLinear, m.metallic);
    m.cavityAO   = (normSample.b > 0.02) ? mix(0.72, 1.0, normSample.b) : 1.0;
    m.emissive   = rawEmis;
    return m;
}

// Smooth GGX Cook-Torrance Specular BRDF (clamped denominator prevents firefly aliasing pixels!)
vec3 evalGGX(vec3 N, vec3 V, vec3 L, vec3 f0, float roughness) {
    vec3 H = normalize(V + L);
    float NdotL = max(dot(N, L), 0.0);
    float NdotV = max(dot(N, V), 0.02);
    float NdotH = max(dot(N, H), 0.0);
    float VdotH = max(dot(V, H), 0.0);

    float r = max(roughness, 0.09); // Prevents single-pixel specular aliasing sparkles!
    float a2 = r * r;
    float dDenom = NdotH * NdotH * (a2 - 1.0) + 1.0;
    float D = a2 / max(PI * dDenom * dDenom, 0.002);

    float k = (r + 1.0);
    k = (k * k) * 0.125;
    float gV = NdotV / (NdotV * (1.0 - k) + k);
    float gL = NdotL / (NdotL * (1.0 - k) + k);
    float G = gV * gL;

    vec3 F = f0 + (1.0 - f0) * pow(1.0 - VdotH, 5.0);
    return min((D * G * F) / max(4.0 * NdotV * NdotL, 0.02) * NdotL, vec3(2.2));
}

// Smooth Architectural Environment Reflection (IBL) — zero blocky screen-space smear artifacts!
vec3 evalMegastructureIBL(vec3 reflDir, vec3 sectorAtmosphere, float roughness) {
    float up = clamp(reflDir.y, -1.0, 1.0);
    vec3 zenith  = sectorAtmosphere * 0.85 + vec3(0.10, 0.13, 0.18);
    vec3 horizon = sectorAtmosphere * 1.15 + vec3(0.06, 0.08, 0.10);
    vec3 nadir   = sectorAtmosphere * 0.20 + vec3(0.02, 0.025, 0.03);
    vec3 env = (up >= 0.0) ? mix(horizon, zenith, pow(up, 0.6)) : mix(horizon, nadir, pow(-up, 0.6));

    // Subtle reflected overhead industrial light-slit bands on polished steel/marble/water
    float slit = smoothstep(0.55, 0.92, up) * (0.5 + 0.5 * cos(reflDir.x * 10.0) * cos(reflDir.z * 10.0));
    env += (sectorAtmosphere + vec3(0.32, 0.44, 0.52)) * slit * (1.0 - roughness) * 0.48;
    return env;
}

// Megastructure-Aware Dual-Axis Architectural PBR Lighting (100% consistent across all 18 biomes!)
vec3 evalMegastructureLighting(
    vec3 albedoLinear,
    vec3 worldNormal,
    vec3 viewDirWorld,
    vec2 lmcoord,
    LabPBRMaterial mat,
    vec3 sectorAtmosphere,
    float handLightFactor,
    float vertexAO
) {
    float sectorLum = luma(sectorAtmosphere);

    vec3 keyDir  = normalize(vec3(0.42, 0.84, 0.34));
    vec3 fillDir = normalize(vec3(-0.52, 0.38, -0.60));

    float NdotKey  = max(dot(worldNormal, keyDir), 0.0);
    float NdotFill = max(dot(worldNormal, fillDir), 0.0);
    float hemi     = worldNormal.y * 0.5 + 0.5;

    float shaftAccess = mix(0.44, 1.0, pow(clamp(lmcoord.y, 0.0, 1.0), 1.25));

    vec3 skyTint    = mix(vec3(0.16, 0.19, 0.24), sectorAtmosphere * 1.05 + vec3(0.08), 0.60);
    vec3 groundTint = mix(vec3(0.06, 0.065, 0.075), sectorAtmosphere * 0.35 + vec3(0.04), 0.45);
    vec3 hemiLight  = mix(groundTint, skyTint, hemi) * shaftAccess * AMBIENT_BOOST;

    vec3 keyColor   = mix(vec3(0.34, 0.38, 0.44), sectorAtmosphere * 1.15 + vec3(0.24), 0.52) * shaftAccess * AMBIENT_BOOST;
    vec3 fillColor  = mix(vec3(0.10, 0.13, 0.17), sectorAtmosphere * 0.42 + vec3(0.06), 0.48) * shaftAccess * AMBIENT_BOOST;

    // Physically-based colored blocklight
    float bl = clamp(lmcoord.x, 0.0, 1.0);
    float blFalloff = pow(bl, 2.2) * 1.65 + bl * 0.18;
    vec3 warmLamp = vec3(1.00, 0.82, 0.58);
    vec3 coolLamp = vec3(0.60, 0.88, 1.00);
    float coolMix = clamp((sectorAtmosphere.b - sectorAtmosphere.r) * 2.5 + 0.35, 0.15, 0.78);
    vec3 blockLightColor = mix(warmLamp, coolLamp, coolMix) * blFalloff * BLOCKLIGHT_INTENSITY;

    vec3 handLight = vec3(0.75, 0.93, 1.00) * handLightFactor * HANDLIGHT_STRENGTH;

    vec3 diffuseAlbedo = albedoLinear * (1.0 - mat.metallic * 0.72);
    float totalAO = mat.cavityAO * mix(0.62, 1.0, vertexAO);

    vec3 diffuse = diffuseAlbedo * (
        hemiLight * totalAO +
        keyColor  * (NdotKey * 0.68 + 0.12) * totalAO +
        fillColor * (NdotFill * 0.32) * totalAO +
        (blockLightColor + handLight) * (0.52 + 0.48 * max(dot(worldNormal, normalize(viewDirWorld + vec3(0.0, 0.3, 0.0))), 0.0)) * mat.cavityAO
    );

    // Smooth GGX direct highlights + smooth Architectural IBL environment reflections
    vec3 specDirect = (
        evalGGX(worldNormal, viewDirWorld, keyDir, mat.f0, mat.roughness) * keyColor * 1.15 +
        evalGGX(worldNormal, viewDirWorld, fillDir, mat.f0, mat.roughness) * fillColor * 0.55 +
        evalGGX(worldNormal, viewDirWorld, normalize(viewDirWorld + vec3(0.0, 0.35, 0.0)), mat.f0, mat.roughness) * (blockLightColor + handLight * 1.2)
    );

    vec3 reflDir = reflect(-viewDirWorld, worldNormal);
    float fresnel = pow(1.0 - max(dot(worldNormal, viewDirWorld), 0.0), 4.0);
    vec3 F_env = mat.f0 + (max(vec3(mat.smoothness), mat.f0) - mat.f0) * fresnel;
    vec3 iblSpec = evalMegastructureIBL(reflDir, sectorAtmosphere, mat.roughness) * F_env * mat.smoothness * (0.28 + 0.52 * shaftAccess);

    float brightClamp = mix(1.0, 0.90, clamp(sectorLum * 1.1, 0.0, 1.0));
    return (diffuse + (specDirect + iblSpec) * SPECULAR_STRENGTH * mat.cavityAO) * brightClamp;
}

vec3 acesToneMap(vec3 x) {
    const float a = 2.51;
    const float b = 0.03;
    const float c = 2.43;
    const float d = 0.59;
    const float e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}
"""

# =============================================================================
# 3. SKY PROGRAMS (gbuffers_skybasic & gbuffers_skytextured)
# =============================================================================
SKYBASIC_VSH = """
#version 330 compatibility
varying vec3 viewPos;

void main() {
    vec4 vp = gl_ModelViewMatrix * gl_Vertex;
    viewPos = vp.xyz;
    gl_Position = gl_ProjectionMatrix * vp;
}
"""

SKYBASIC_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform vec3 fogColor;
uniform mat4 gbufferModelViewInverse;

varying vec3 viewPos;

/* DRAWBUFFERS:0123 */
void main() {
    vec3 worldDir = normalize((gbufferModelViewInverse * vec4(normalize(viewPos), 0.0)).xyz);
    vec3 secCol = toLinear(fogColor);
    float secLum = luma(secCol);

    float up = clamp(worldDir.y, -1.0, 1.0);
    vec3 zenith  = secCol * mix(0.24, 0.88, clamp(secLum * 1.4, 0.0, 1.0));
    vec3 horizon = secCol * mix(1.12, 1.04, clamp(secLum, 0.0, 1.0));
    vec3 nadir   = secCol * 0.20;

    vec3 col = (up >= 0.0)
        ? mix(horizon, zenith, pow(up, 0.65))
        : mix(horizon, nadir, pow(-up, 0.55));

    gl_FragData[0] = vec4(col, 1.0);
    gl_FragData[1] = vec4(0.5, 0.5, 1.0, 0.0); // Tag 0.0 = sky
    gl_FragData[2] = vec4(0.0, 1.0, 0.0, 0.0);
    gl_FragData[3] = vec4(0.0, 0.0, 0.0, 1.0);
}
"""

SKYTEXTURED_VSH = """
#version 330 compatibility
void main() {
    gl_Position = ftransform();
}
"""

SKYTEXTURED_FSH = """
#version 330 compatibility
/* DRAWBUFFERS:0 */
void main() {
    discard;
}
"""

# =============================================================================
# 4. MAIN TERRAIN PROGRAM (gbuffers_terrain) — ZERO UV WARPING, SMOOTH DISTANCE-FADED LABPBR!
# =============================================================================
TERRAIN_VSH = """
#version 330 compatibility
#include "/lib/common.glsl"

attribute vec4 mc_Entity;
attribute vec4 at_tangent;

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewTangent;
varying float tangentSign;
varying vec3 viewPos;
varying vec3 worldPos;
varying float blockId;

void main() {
    texcoord  = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord   = clamp(((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy - vec2(0.03125)) / 0.9375, vec2(0.0), vec2(1.0));
    vertColor = gl_Color;
    blockId   = mc_Entity.x;

    vec4 vert = gl_Vertex;
    vec4 mvPos = gl_ModelViewMatrix * vert;
    worldPos   = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;

    // Gentle world-space airflow sway exclusively on PALIMPSEST plants (mc_Entity == 10009)
    if (abs(blockId - 10009.0) < 0.5) {
        float phase = worldPos.x * 1.1 + worldPos.z * 0.9 + frameTimeCounter * 1.8;
        vert.x += sin(phase) * 0.022;
        vert.z += cos(phase * 0.85) * 0.018;
        mvPos = gl_ModelViewMatrix * vert;
        worldPos = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;
    }

    viewPos     = mvPos.xyz;
    gl_Position = gl_ProjectionMatrix * mvPos;

    viewNormal = normalize(gl_NormalMatrix * gl_Normal);
    if (length(at_tangent.xyz) > 0.01) {
        viewTangent = normalize(gl_NormalMatrix * at_tangent.xyz);
        tangentSign = (at_tangent.w < 0.0) ? -1.0 : 1.0;
    } else {
        vec3 up = (abs(viewNormal.y) < 0.99) ? vec3(0.0, 1.0, 0.0) : vec3(1.0, 0.0, 0.0);
        viewTangent = normalize(cross(up, viewNormal));
        tangentSign = 1.0;
    }
}
"""

TERRAIN_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform sampler2D normals;
uniform sampler2D specular;

uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float frameTimeCounter;
uniform int heldBlockLightValue;
uniform int heldBlockLightValue2;
uniform float alphaTestRef;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewTangent;
varying float tangentSign;
varying vec3 viewPos;
varying vec3 worldPos;
varying float blockId;

/* DRAWBUFFERS:0123 */
void main() {
    // 100% pure, unwarped texture coordinates — ZERO deformation, ZERO tile bleeding!
    vec4 texCol = texture2D(gtexture, texcoord);
    float cutRef = (alphaTestRef > 0.001) ? alphaTestRef : 0.1;
    if (texCol.a < cutRef) discard;

    int matId = int(blockId + 0.5);
    vec4 normSample = texture2D(normals, texcoord);
    vec4 specSample = texture2D(specular, texcoord);

    float vertexAO = clamp(luma(vertColor.rgb), 0.38, 1.0);
    vec3 albedoSRGB = texCol.rgb * vertColor.rgb;
    vec3 albedoLinear = toLinear(albedoSRGB);
    LabPBRMaterial mat = unpackLabPBR(specSample, normSample, albedoLinear, matId);

    // Distance-faded smooth LabPBR 1.3 normal mapping (crisp relief close up, ZERO distant shimmering!)
    vec3 Nv = normalize(viewNormal);
    vec3 finalViewNormal = Nv;
    float viewDist = length(viewPos);
    float normalFade = 1.0 - smoothstep(16.0, 44.0, viewDist);
    float effStrength = NORMAL_STRENGTH * normalFade;

    if (effStrength > 0.01 && (normSample.r + normSample.g > 0.02) && matId != 10009) {
        vec3 Tv = normalize(viewTangent - Nv * dot(viewTangent, Nv));
        vec3 Bv = cross(Nv, Tv) * tangentSign;
        mat3 TBN = mat3(Tv, Bv, Nv);
        vec3 tanN = unpackLabPBRNormal(normSample, effStrength);
        finalViewNormal = normalize(TBN * tanN);
    }

    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * finalViewNormal);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));

    float handVal = float(max(heldBlockLightValue, heldBlockLightValue2)) / 15.0;
    float handFactor = (handVal > 0.01) ? (handVal * max(0.0, 1.0 - viewDist / 16.0) / (1.0 + viewDist * viewDist * 0.07)) : 0.0;

    vec3 sectorAtm = toLinear(fogColor);
    vec3 lit = evalMegastructureLighting(albedoLinear, worldNormal, viewDirWorld, lmcoord, mat, sectorAtm, handFactor, vertexAO);

    // Clean Emissive HDR extraction (ONLY real light sources & emissive accents bloom!)
    float emissiveMask = mat.emissive;
    vec3 emissiveColor = vec3(0.0);

    if (matId == 10004) {
        float g = smoothstep(0.32, 0.76, max(albedoSRGB.b, albedoSRGB.g));
        emissiveMask = max(emissiveMask, 0.40 + 0.85 * g);
        emissiveColor = albedoLinear * emissiveMask * 1.85;
    } else if (matId == 10005) {
        float g = smoothstep(0.35, 0.80, max(albedoSRGB.r, albedoSRGB.g));
        emissiveMask = max(emissiveMask, 0.35 + 0.85 * g);
        emissiveColor = albedoLinear * emissiveMask * 1.95;
    } else if (matId == 10006) {
        float pulse = 0.86 + 0.14 * sin(frameTimeCounter * 3.4 + worldPos.x * 0.4 + worldPos.z * 0.4);
        float g = smoothstep(0.30, 0.74, max(albedoSRGB.r, albedoSRGB.b));
        emissiveMask = max(emissiveMask, (0.40 + 0.85 * g) * pulse);
        emissiveColor = albedoLinear * emissiveMask * 2.05;
    } else if (matId == 10002 || matId == 10003) {
        float fresnel = pow(1.0 - max(dot(worldNormal, viewDirWorld), 0.0), 2.4);
        float scan = 1.0;
        #ifdef HOLO_SCANLINES
        scan = 0.86 + 0.14 * sin(worldPos.y * 16.0 - frameTimeCounter * 4.0);
        if (matId == 10003) {
            scan *= 0.90 + 0.10 * sin(frameTimeCounter * 9.5 + worldPos.x * 2.8 + worldPos.z * 2.3);
        }
        #endif
        emissiveColor = albedoLinear * (0.55 + fresnel * 0.95) * scan;
        emissiveMask = max(emissiveMask, 0.55);
    } else if (emissiveMask > 0.08) {
        emissiveColor = albedoLinear * emissiveMask * 1.55;
    }

    vec3 finalHDR = lit + emissiveColor;
    vec3 bloomOut = emissiveColor * 0.85;

    // Write clean geometric view normal to colortex1 for artifact-free bilateral SSAO!
    gl_FragData[0] = vec4(finalHDR, texCol.a);
    gl_FragData[1] = vec4(Nv * 0.5 + 0.5, 0.50);
    gl_FragData[2] = vec4(clamp(emissiveMask, 0.0, 1.0), mat.cavityAO, mat.smoothness, 1.0);
    gl_FragData[3] = vec4(bloomOut, 1.0);
}
"""

# =============================================================================
# 5. TRANSLUCENT WATER, GLASS & HOLOGRAMS (gbuffers_water — WRITES ONLY 0 & 3, ZERO NORMAL CORRUPTION!)
# =============================================================================
WATER_VSH = TERRAIN_VSH

WATER_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float frameTimeCounter;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;
varying vec3 worldPos;
varying float blockId;

/* DRAWBUFFERS:03 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    if (texCol.a < 0.01) discard;

    int matId = int(blockId + 0.5);
    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));
    vec3 sectorAtm = toLinear(fogColor);

    if (matId == 10001) {
        // Smooth animated water ripples + IBL reflection + crisp GGX glint
        float distFade = 1.0 - smoothstep(24.0, 80.0, length(viewPos));
        vec2 p1 = worldPos.xz * 1.15 + vec2(frameTimeCounter * 0.35, frameTimeCounter * 0.24);
        vec2 p2 = worldPos.xz * 2.10 - vec2(frameTimeCounter * 0.28, frameTimeCounter * 0.42);
        float wC = waterNoise(p1) * 0.65 + waterNoise(p2) * 0.35;
        float wX = waterNoise(p1 + vec2(0.14, 0.0)) * 0.65 + waterNoise(p2 + vec2(0.14, 0.0)) * 0.35;
        float wZ = waterNoise(p1 + vec2(0.0, 0.14)) * 0.65 + waterNoise(p2 + vec2(0.0, 0.14)) * 0.35;

        vec3 rippleW = normalize(worldNormal + vec3((wX - wC) * 0.36 * distFade, 0.0, (wZ - wC) * 0.36 * distFade));
        float fresnel = 0.04 + 0.92 * pow(1.0 - max(dot(rippleW, viewDirWorld), 0.0), 4.2);

        vec3 deepWater = vec3(0.015, 0.065, 0.088) * (0.65 + 0.65 * lmcoord.x);
        vec3 reflCol   = evalMegastructureIBL(reflect(-viewDirWorld, rippleW), sectorAtm, 0.06);
        vec3 spec      = evalGGX(rippleW, viewDirWorld, normalize(vec3(0.42, 0.84, 0.34)), vec3(0.04), 0.09) * (sectorAtm + vec3(0.45, 0.65, 0.78)) * 1.25;

        vec3 col = mix(deepWater, reflCol, clamp(fresnel, 0.12, 0.88)) + spec;
        gl_FragData[0] = vec4(col, clamp(texCol.a * 0.74 + fresnel * 0.24, 0.45, 0.92));
        gl_FragData[1] = vec4(spec * 0.35, 1.0);
        return;
    }

    // Translucent Holographic Safe Barriers, Glass & Fake Hologram Floors
    vec3 albedoLinear = toLinear(texCol.rgb * vertColor.rgb);
    float fresnel = pow(1.0 - max(dot(worldNormal, viewDirWorld), 0.0), 2.3);
    float isHolo = (matId == 10002 || matId == 10003) ? 1.0 : 0.0;
    float scan = 1.0;
    #ifdef HOLO_SCANLINES
    if (isHolo > 0.5) {
        scan = 0.84 + 0.16 * sin(worldPos.y * 18.0 - frameTimeCounter * 4.5);
        if (matId == 10003) {
            scan *= 0.88 + 0.12 * sin(frameTimeCounter * 10.0 + worldPos.x * 3.1);
        }
    }
    #endif

    vec3 col = albedoLinear * mix(0.65 + 0.45 * lmcoord.x, (0.88 + fresnel * 1.15) * scan, isHolo);
    vec3 bloom = albedoLinear * isHolo * (0.55 + fresnel * 0.75) * scan;

    gl_FragData[0] = vec4(col, clamp(texCol.a + fresnel * 0.18 * isHolo, 0.10, 0.94));
    gl_FragData[1] = vec4(bloom, texCol.a);
}
"""

# =============================================================================
# 6. ENTITIES, GECKOLIB MOBS/ARMORS, GLOWMASKS, BLOCK ENTITIES & 1ST-PERSON WEAPONS
# =============================================================================
ENTITY_VSH = """
#version 330 compatibility

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;
varying vec3 worldPos;

void main() {
    texcoord  = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord   = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    vertColor = gl_Color;

    vec4 mvPos  = gl_ModelViewMatrix * gl_Vertex;
    viewPos     = mvPos.xyz;
    worldPos    = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;
    viewNormal  = normalize(gl_NormalMatrix * gl_Normal);
    gl_Position = gl_ProjectionMatrix * mvPos;
}
"""

ENTITY_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform vec4 entityColor;
uniform float alphaTestRef;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;

/* DRAWBUFFERS:0123 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    float cutRef = (alphaTestRef > 0.001) ? alphaTestRef : 0.08;
    if (texCol.a < cutRef) discard;

    vec3 albedoSRGB = mix(texCol.rgb * vertColor.rgb, entityColor.rgb, entityColor.a);
    vec3 albedoLinear = toLinear(albedoSRGB);

    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));

    LabPBRMaterial mat;
    mat.smoothness = 0.52;
    mat.roughness  = 0.28;
    mat.metallic   = 0.38;
    mat.f0         = mix(vec3(0.05), albedoLinear, mat.metallic);
    mat.cavityAO   = 1.0;
    mat.emissive   = 0.0;

    vec3 lit = evalMegastructureLighting(albedoLinear, worldNormal, viewDirWorld, lmcoord, mat, toLinear(fogColor), 0.0, 0.94);

    gl_FragData[0] = vec4(lit, texCol.a);
    gl_FragData[1] = vec4(Nv * 0.5 + 0.5, 0.50);
    gl_FragData[2] = vec4(0.0, 1.0, mat.smoothness, 1.0);
    gl_FragData[3] = vec4(0.0, 0.0, 0.0, 1.0);
}
"""

# GeckoLib AutoGlowingGeoLayer (_glowmask.png via RenderType.eyes -> gbuffers_spidereyes!)
ENTITIES_GLOWING_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform vec4 entityColor;

varying vec2 texcoord;
varying vec4 vertColor;

/* DRAWBUFFERS:03 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    if (texCol.a < 0.02) discard;
    vec3 col = toLinear(mix(texCol.rgb * vertColor.rgb, entityColor.rgb, entityColor.a));
    vec3 hdr = col * 1.95;
    gl_FragData[0] = vec4(hdr, texCol.a);
    gl_FragData[1] = vec4(hdr * 0.90, texCol.a);
}
"""

HAND_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float alphaTestRef;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;

/* DRAWBUFFERS:0123 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    float cutRef = (alphaTestRef > 0.001) ? alphaTestRef : 0.08;
    if (texCol.a < cutRef) discard;

    vec3 albedoSRGB = texCol.rgb * vertColor.rgb;
    vec3 albedoLinear = toLinear(albedoSRGB);

    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));

    LabPBRMaterial mat;
    mat.smoothness = 0.62;
    mat.roughness  = 0.22;
    mat.metallic   = 0.55;
    mat.f0         = mix(vec3(0.06), albedoLinear, mat.metallic);
    mat.cavityAO   = 1.0;
    mat.emissive   = 0.0;

    vec3 lit = evalMegastructureLighting(albedoLinear, worldNormal, viewDirWorld, max(lmcoord, vec2(0.35, 0.65)), mat, toLinear(fogColor), 0.12, 0.96);

    float maxC = max(albedoSRGB.r, max(albedoSRGB.g, albedoSRGB.b));
    float minC = min(albedoSRGB.r, min(albedoSRGB.g, albedoSRGB.b));
    float sat = (maxC > 0.01) ? (maxC - minC) / maxC : 0.0;
    float coreGlow = smoothstep(0.68, 0.94, maxC) * smoothstep(0.40, 0.78, sat);
    vec3 emis = albedoLinear * coreGlow * 1.75;

    gl_FragData[0] = vec4(lit + emis, texCol.a);
    gl_FragData[1] = vec4(Nv * 0.5 + 0.5, 1.0); // Tag 1.0 = hand (skips SSAO cleanly!)
    gl_FragData[2] = vec4(coreGlow, 1.0, mat.smoothness, 1.0);
    gl_FragData[3] = vec4(emis * 0.85, 1.0);
}
"""

BLOCK_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float alphaTestRef;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;

/* DRAWBUFFERS:0123 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    float cutRef = (alphaTestRef > 0.001) ? alphaTestRef : 0.05;
    if (texCol.a < cutRef) discard;

    vec3 albedoSRGB = texCol.rgb * vertColor.rgb;
    vec3 albedoLinear = toLinear(albedoSRGB);

    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));

    LabPBRMaterial mat;
    mat.smoothness = 0.56;
    mat.roughness  = 0.26;
    mat.metallic   = 0.48;
    mat.f0         = mix(vec3(0.05), albedoLinear, mat.metallic);
    mat.cavityAO   = 1.0;
    mat.emissive   = 0.0;

    vec3 lit = evalMegastructureLighting(albedoLinear, worldNormal, viewDirWorld, lmcoord, mat, toLinear(fogColor), 0.0, 0.94);

    float isFullbright = smoothstep(0.92, 0.99, lmcoord.x) * smoothstep(0.92, 0.99, lmcoord.y);
    vec3 emis = albedoLinear * isFullbright * 1.65;

    gl_FragData[0] = vec4(mix(lit, emis, isFullbright * 0.72), texCol.a);
    gl_FragData[1] = vec4(Nv * 0.5 + 0.5, 0.50);
    gl_FragData[2] = vec4(isFullbright, 1.0, mat.smoothness, 1.0);
    gl_FragData[3] = vec4(emis * 0.80, 1.0);
}
"""

TEXTURED_VSH = """
#version 330 compatibility
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;

void main() {
    texcoord  = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord   = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    vertColor = gl_Color;
    gl_Position = ftransform();
}
"""

TEXTURED_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;

/* DRAWBUFFERS:03 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    if (texCol.a < 0.02) discard;

    vec3 albedoSRGB = texCol.rgb * vertColor.rgb;
    vec3 albedoLinear = toLinear(albedoSRGB);

    float brightness = max(0.40, max(lmcoord.x, lmcoord.y));
    float maxC = max(albedoSRGB.r, max(albedoSRGB.g, albedoSRGB.b));
    float minC = min(albedoSRGB.r, min(albedoSRGB.g, albedoSRGB.b));
    float sat = (maxC > 0.01) ? (maxC - minC) / maxC : 0.0;

    float glow = smoothstep(0.62, 0.94, maxC) * (0.35 + 0.65 * sat);
    vec3 col = albedoLinear * (brightness * 0.90 + glow * 1.25);

    gl_FragData[0] = vec4(col, texCol.a);
    gl_FragData[1] = vec4(albedoLinear * glow * 1.10, texCol.a);
}
"""

BASIC_VSH = """
#version 330 compatibility
varying vec4 vertColor;
void main() {
    vertColor = gl_Color;
    gl_Position = ftransform();
}
"""

BASIC_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

varying vec4 vertColor;

/* DRAWBUFFERS:03 */
void main() {
    if (vertColor.a < 0.01) discard;
    vec3 col = toLinear(vertColor.rgb);
    float bright = smoothstep(0.60, 0.96, max(vertColor.r, max(vertColor.g, vertColor.b)));
    gl_FragData[0] = vec4(col * (1.0 + bright * 1.15), vertColor.a);
    gl_FragData[1] = vec4(col * bright * 0.95, vertColor.a);
}
"""

# =============================================================================
# 7. DISTANT HORIZONS 3.3.3 NATIVE PASSES (dh_terrain & dh_water)
# =============================================================================
DH_TERRAIN_VSH = """
#version 330 compatibility

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;

varying vec4 vertColor;
varying vec2 lmcoord;
varying vec3 viewNormal;
varying vec3 viewPos;

void main() {
    vertColor   = gl_Color;
    lmcoord     = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    viewNormal  = normalize(gl_NormalMatrix * gl_Normal);
    vec4 mvPos  = gl_ModelViewMatrix * gl_Vertex;
    viewPos     = mvPos.xyz;
    gl_Position = gl_ProjectionMatrix * mvPos;
}
"""

DH_TERRAIN_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D depthtex0;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float viewWidth;
uniform float viewHeight;

varying vec4 vertColor;
varying vec2 lmcoord;
varying vec3 viewNormal;
varying vec3 viewPos;

/* DRAWBUFFERS:0123 */
void main() {
    vec2 screenUV = gl_FragCoord.xy / vec2(viewWidth, viewHeight);
    if (texture2D(depthtex0, screenUV).r < 0.99999) discard;

    vec3 albedoSRGB = vertColor.rgb;
    vec3 albedoLinear = toLinear(albedoSRGB);

    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));
    vec3 sectorAtm = toLinear(fogColor);

    LabPBRMaterial mat;
    mat.smoothness = 0.24;
    mat.roughness  = 0.58;
    mat.metallic   = 0.08;
    mat.f0         = vec3(0.04);
    mat.cavityAO   = 1.0;
    mat.emissive   = 0.0;

    vec3 lit = evalMegastructureLighting(albedoLinear, worldNormal, viewDirWorld, lmcoord, mat, sectorAtm, 0.0, 0.90);

    float maxC = max(albedoSRGB.r, max(albedoSRGB.g, albedoSRGB.b));
    float minC = min(albedoSRGB.r, min(albedoSRGB.g, albedoSRGB.b));
    float sat = (maxC > 0.01) ? (maxC - minC) / maxC : 0.0;
    float isLit = max(smoothstep(0.72, 0.95, maxC) * smoothstep(0.35, 0.75, sat), smoothstep(0.90, 0.99, lmcoord.x) * 0.65);
    vec3 emis = albedoLinear * isLit * 1.55;

    float dist = length(viewPos);
    float haze = smoothstep(260.0, 1700.0, dist) * 0.38 * SECTOR_DEPTH_HAZE;
    vec3 col = mix(lit + emis, sectorAtm * 0.95, haze);

    gl_FragData[0] = vec4(col, vertColor.a);
    gl_FragData[1] = vec4(Nv * 0.5 + 0.5, 0.0);
    gl_FragData[2] = vec4(isLit, 1.0, 0.24, 1.0);
    gl_FragData[3] = vec4(emis * (1.0 - haze * 0.6), 1.0);
}
"""

DH_WATER_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D depthtex0;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float viewWidth;
uniform float viewHeight;

varying vec4 vertColor;
varying vec2 lmcoord;
varying vec3 viewNormal;
varying vec3 viewPos;

/* DRAWBUFFERS:03 */
void main() {
    vec2 screenUV = gl_FragCoord.xy / vec2(viewWidth, viewHeight);
    if (texture2D(depthtex0, screenUV).r < 0.99999) discard;

    vec3 worldNormal  = normalize(mat3(gbufferModelViewInverse) * normalize(viewNormal));
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));
    vec3 sectorAtm    = toLinear(fogColor);

    float fresnel = 0.06 + 0.90 * pow(1.0 - max(dot(worldNormal, viewDirWorld), 0.0), 4.0);
    vec3 baseWater = mix(vec3(0.015, 0.06, 0.08), evalMegastructureIBL(reflect(-viewDirWorld, worldNormal), sectorAtm, 0.08), fresnel);

    float dist = length(viewPos);
    float haze = smoothstep(260.0, 1700.0, dist) * 0.38 * SECTOR_DEPTH_HAZE;
    gl_FragData[0] = vec4(mix(baseWater, sectorAtm, haze), clamp(vertColor.a, 0.45, 0.90));
    gl_FragData[1] = vec4(0.0, 0.0, 0.0, 1.0);
}
"""

# =============================================================================
# 8. DEFERRED & POST-PROCESSING PIPELINE:
#    composite  -> Clean Raw SSAO into colortex6 (R8)
#    composite1 -> 5x5 Depth-Aware Bilateral SSAO Blur applied to colortex0 + Horizontal Bloom into colortex4
#    composite2 -> Vertical Bloom into colortex5
#    composite3 -> Combine HDR + Bloom + ACES Filmic + sRGB + Luma into colortex4
#    final      -> TRUE NVIDIA FXAA 3.11 Quality Anti-Aliasing + Anti-Banding Dither!
# =============================================================================
FULLSCREEN_VSH = """
#version 330 compatibility
varying vec2 texcoord;
void main() {
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    gl_Position = ftransform();
}
"""

COMPOSITE_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

/*
const int colortex0Format = RGBA16F;
const int colortex1Format = RGB10_A2;
const int colortex2Format = RGBA8;
const int colortex3Format = RGBA16F;
const int colortex4Format = RGBA16F;
const int colortex5Format = RGBA16F;
const int colortex6Format = R8;
*/

uniform sampler2D colortex1;
uniform sampler2D depthtex1;
uniform mat4 gbufferProjection;
uniform mat4 gbufferProjectionInverse;

varying vec2 texcoord;

vec3 screenToView(vec2 uv, float depth) {
    vec4 ndc = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 vp  = gbufferProjectionInverse * ndc;
    return vp.xyz / vp.w;
}

vec3 viewToScreen(vec3 vp) {
    vec4 clip = gbufferProjection * vec4(vp, 1.0);
    return (clip.xyz / clip.w) * 0.5 + 0.5;
}

/* DRAWBUFFERS:6 */
void main() {
    #if SSAO_SAMPLES == 0
    gl_FragData[0] = vec4(1.0);
    return;
    #else
    float depth = texture2D(depthtex1, texcoord).r;
    vec4 normData = texture2D(colortex1, texcoord);
    float surfTag = normData.a;

    // Skip sky, far DH LODs, and first-person hand
    if (depth >= 0.99999 || surfTag < 0.25 || surfTag > 0.85) {
        gl_FragData[0] = vec4(1.0);
        return;
    }

    vec3 viewPos = screenToView(texcoord, depth);
    float dist = length(viewPos);
    if (dist > 64.0) {
        gl_FragData[0] = vec4(1.0);
        return;
    }

    vec3 viewNorm = normalize(normData.rgb * 2.0 - 1.0);
    vec3 upVec = (abs(viewNorm.y) < 0.98) ? vec3(0.0, 1.0, 0.0) : vec3(1.0, 0.0, 0.0);
    vec3 tanX = normalize(cross(upVec, viewNorm));
    vec3 tanY = cross(viewNorm, tanX);

    // Interleaved 4x4 Bayer rotation minimizes low-frequency patterns so the bilateral blur produces silk-smooth AO!
    float rot = (mod(gl_FragCoord.x, 4.0) + mod(gl_FragCoord.y, 4.0) * 4.0) * (6.2831853 / 16.0);
    float radius = clamp(0.42 + dist * 0.010, 0.42, 1.15);
    float occ = 0.0;

    for (int i = 0; i < SSAO_SAMPLES; i++) {
        float fi = (float(i) + 0.5) / float(SSAO_SAMPLES);
        float ang = fi * 12.56637 + rot;
        float rScale = mix(0.20, 1.0, fi * fi);
        vec3 hemi = vec3(cos(ang) * sqrt(1.0 - fi * 0.5), sin(ang) * sqrt(1.0 - fi * 0.5), 0.28 + fi * 0.72);
        vec3 samplePos = viewPos + (tanX * hemi.x + tanY * hemi.y + viewNorm * hemi.z) * (radius * rScale);
        vec3 scr = viewToScreen(samplePos);

        if (scr.x > 0.002 && scr.x < 0.998 && scr.y > 0.002 && scr.y < 0.998) {
            float sd = texture2D(depthtex1, scr.xy).r;
            vec3 occPos = screenToView(scr.xy, sd);
            float dz = occPos.z - samplePos.z;
            float rangeCheck = smoothstep(0.0, 1.0, radius / max(abs(viewPos.z - occPos.z), 0.001));
            occ += smoothstep(0.03, 0.14, dz) * rangeCheck;
        }
    }

    float fade = 1.0 - smoothstep(38.0, 64.0, dist);
    float ao = clamp(1.0 - (occ / float(SSAO_SAMPLES)) * SSAO_STRENGTH * fade, 0.48, 1.0);
    gl_FragData[0] = vec4(ao, ao, ao, 1.0);
    #endif
}
"""

COMPOSITE1_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex0;
uniform sampler2D colortex2;
uniform sampler2D colortex3;
uniform sampler2D colortex6;
uniform sampler2D depthtex1;
uniform mat4 gbufferProjectionInverse;
uniform vec3 fogColor;
uniform float viewWidth;
uniform float viewHeight;

varying vec2 texcoord;

float linearViewDist(vec2 uv, float d) {
    vec4 ndc = vec4(uv * 2.0 - 1.0, d * 2.0 - 1.0, 1.0);
    vec4 vp  = gbufferProjectionInverse * ndc;
    return length(vp.xyz / vp.w);
}

/* DRAWBUFFERS:04 */
void main() {
    vec2 px = vec2(1.0 / viewWidth, 1.0 / viewHeight);
    vec4 scene = texture2D(colortex0, texcoord);
    float depth = texture2D(depthtex1, texcoord).r;
    vec3 color = scene.rgb;

    // 1. Depth-Aware 5x5 Bilateral Blur on SSAO (eliminates 100% of SSAO noise while keeping razor-sharp edges!)
    if (depth < 0.99999) {
        float centerDist = linearViewDist(texcoord, depth);
        float aoSum = texture2D(colortex6, texcoord).r;
        float wSum = 1.0;

        #if SSAO_SAMPLES > 0
        if (centerDist < 66.0) {
            for (int oy = -2; oy <= 2; oy++) {
                for (int ox = -2; ox <= 2; ox++) {
                    if (ox == 0 && oy == 0) continue;
                    vec2 suv = texcoord + vec2(float(ox), float(oy)) * px * 1.5;
                    float sd = texture2D(depthtex1, suv).r;
                    float sDist = linearViewDist(suv, sd);
                    float wDepth = exp(-abs(centerDist - sDist) * 2.2);
                    float wSpace = exp(-float(ox * ox + oy * oy) * 0.25);
                    float w = wDepth * wSpace;
                    aoSum += texture2D(colortex6, suv).r * w;
                    wSum += w;
                }
            }
        }
        #endif

        float smoothAO = aoSum / wSum;
        float emissiveKeep = texture2D(colortex2, texcoord).r;
        color *= mix(smoothAO, 1.0, emissiveKeep);

        // Subtle long-range atmospheric perspective (> 260m only, ZERO close fog!)
        if (SECTOR_DEPTH_HAZE > 0.001 && centerDist > 260.0) {
            float haze = smoothstep(260.0, 1600.0, centerDist) * 0.34 * SECTOR_DEPTH_HAZE;
            color = mix(color, toLinear(fogColor) * 0.95, haze);
        }
    }

    // 2. Smooth Horizontal Gaussian Bloom Pass (colortex3 -> colortex4)
    vec3 bloomH = vec3(0.0);
    if (BLOOM_STRENGTH > 0.001) {
        bloomH = texture2D(colortex3, texcoord).rgb * 0.227027;
        const float w[5] = float[5](0.1945946, 0.1216216, 0.054054, 0.016216, 0.0054);
        const float o[5] = float[5](1.4, 3.2, 5.4, 8.2, 11.5);
        for (int i = 0; i < 5; i++) {
            bloomH += texture2D(colortex3, texcoord + vec2(px.x * o[i], 0.0)).rgb * w[i];
            bloomH += texture2D(colortex3, texcoord - vec2(px.x * o[i], 0.0)).rgb * w[i];
        }
    }

    gl_FragData[0] = vec4(color, scene.a);
    gl_FragData[1] = vec4(bloomH, 1.0);
}
"""

COMPOSITE2_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex4;
uniform float viewHeight;

varying vec2 texcoord;

/* DRAWBUFFERS:5 */
void main() {
    if (BLOOM_STRENGTH <= 0.001) {
        gl_FragData[0] = vec4(0.0);
        return;
    }
    float py = 1.0 / viewHeight;
    vec3 sum = texture2D(colortex4, texcoord).rgb * 0.227027;
    const float w[5] = float[5](0.1945946, 0.1216216, 0.054054, 0.016216, 0.0054);
    const float o[5] = float[5](1.4, 3.2, 5.4, 8.2, 11.5);
    for (int i = 0; i < 5; i++) {
        sum += texture2D(colortex4, texcoord + vec2(0.0, py * o[i])).rgb * w[i];
        sum += texture2D(colortex4, texcoord - vec2(0.0, py * o[i])).rgb * w[i];
    }
    gl_FragData[0] = vec4(sum, 1.0);
}
"""

COMPOSITE3_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex0;
uniform sampler2D colortex3;
uniform sampler2D colortex5;

varying vec2 texcoord;

/* DRAWBUFFERS:4 */
void main() {
    vec3 hdr = texture2D(colortex0, texcoord).rgb;

    if (BLOOM_STRENGTH > 0.001) {
        vec3 tight = texture2D(colortex3, texcoord).rgb;
        vec3 wide  = texture2D(colortex5, texcoord).rgb;
        hdr += (wide * 0.36 + tight * 0.10) * BLOOM_STRENGTH;
    }

    // ACES Filmic Tone Mapping + Architectural Contrast -> sRGB + exact perceptual luma in .a for FXAA 3.11!
    vec3 mapped = acesToneMap(hdr * EXPOSURE);
    mapped = pow(max(mapped, vec3(0.0)), vec3(CONTRAST_CURVE));

    vec2 vigUV = texcoord * 2.0 - 1.0;
    mapped *= clamp(1.0 - dot(vigUV, vigUV) * 0.07, 0.88, 1.0);

    vec3 srgb = toSRGB(mapped);
    float fxaaLuma = dot(srgb, vec3(0.299, 0.587, 0.114));
    gl_FragData[0] = vec4(srgb, fxaaLuma);
}
"""

FINAL_FSH = """
#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex4;
uniform float viewWidth;
uniform float viewHeight;

varying vec2 texcoord;

// ============================================================================
// TRUE NVIDIA FXAA 3.11 QUALITY ANTI-ALIASING (Eliminates Jagged Edges!)
// ============================================================================
vec3 applyFXAA(sampler2D tex, vec2 uv, vec2 rcpFrame) {
    vec4 centerSample = texture2D(tex, uv);
    vec3 rgbM = centerSample.rgb;
    float lumaM = centerSample.a;

    float lumaN = texture2D(tex, uv + vec2(0.0, -rcpFrame.y)).a;
    float lumaS = texture2D(tex, uv + vec2(0.0,  rcpFrame.y)).a;
    float lumaW = texture2D(tex, uv + vec2(-rcpFrame.x, 0.0)).a;
    float lumaE = texture2D(tex, uv + vec2( rcpFrame.x, 0.0)).a;

    float rangeMin = min(lumaM, min(min(lumaN, lumaS), min(lumaW, lumaE)));
    float rangeMax = max(lumaM, max(max(lumaN, lumaS), max(lumaW, lumaE)));
    float range = rangeMax - rangeMin;

    // Early exit on flat regions so crisp block texture interiors are 100% untouched!
    if (range < max(0.0312, rangeMax * 0.125)) {
        return rgbM;
    }

    float lumaNW = texture2D(tex, uv + vec2(-rcpFrame.x, -rcpFrame.y)).a;
    float lumaNE = texture2D(tex, uv + vec2( rcpFrame.x, -rcpFrame.y)).a;
    float lumaSW = texture2D(tex, uv + vec2(-rcpFrame.x,  rcpFrame.y)).a;
    float lumaSE = texture2D(tex, uv + vec2( rcpFrame.x,  rcpFrame.y)).a;

    float lumaNS = lumaN + lumaS;
    float lumaWE = lumaW + lumaE;
    float subpixRcpRange = 1.0 / range;
    float subpixNSWE = lumaNS + lumaWE;

    float edgeHorz = abs(-2.0 * lumaW + lumaNW + lumaSW) + abs(-2.0 * lumaM + lumaN + lumaS) * 2.0 + abs(-2.0 * lumaE + lumaNE + lumaSE);
    float edgeVert = abs(-2.0 * lumaN + lumaNW + lumaNE) + abs(-2.0 * lumaM + lumaW + lumaE) * 2.0 + abs(-2.0 * lumaS + lumaSW + lumaSE);
    bool horzSpan = (edgeHorz >= edgeVert);

    float luma1 = horzSpan ? lumaN : lumaW;
    float luma2 = horzSpan ? lumaS : lumaE;
    float grad1 = abs(luma1 - lumaM);
    float grad2 = abs(luma2 - lumaM);
    bool is1Steepest = (grad1 >= grad2);
    float gradScaled = 0.25 * max(grad1, grad2);

    float stepLength = horzSpan ? rcpFrame.y : rcpFrame.x;
    float lumaLocalAvg;
    if (is1Steepest) {
        stepLength = -stepLength;
        lumaLocalAvg = 0.5 * (luma1 + lumaM);
    } else {
        lumaLocalAvg = 0.5 * (luma2 + lumaM);
    }

    vec2 curUV = uv;
    if (horzSpan) curUV.y += stepLength * 0.5;
    else          curUV.x += stepLength * 0.5;

    vec2 offset = horzSpan ? vec2(rcpFrame.x, 0.0) : vec2(0.0, rcpFrame.y);
    vec2 uv1 = curUV - offset;
    vec2 uv2 = curUV + offset;

    float lumaEnd1 = texture2D(tex, uv1).a - lumaLocalAvg;
    float lumaEnd2 = texture2D(tex, uv2).a - lumaLocalAvg;
    bool reached1 = abs(lumaEnd1) >= gradScaled;
    bool reached2 = abs(lumaEnd2) >= gradScaled;
    bool reachedBoth = reached1 && reached2;

    if (!reached1) uv1 -= offset;
    if (!reached2) uv2 += offset;

    const float quality[10] = float[10](1.0, 1.5, 2.0, 2.0, 2.0, 2.0, 2.0, 2.0, 4.0, 8.0);
    if (!reachedBoth) {
        for (int i = 0; i < 10; i++) {
            if (!reached1) lumaEnd1 = texture2D(tex, uv1).a - lumaLocalAvg;
            if (!reached2) lumaEnd2 = texture2D(tex, uv2).a - lumaLocalAvg;
            reached1 = abs(lumaEnd1) >= gradScaled;
            reached2 = abs(lumaEnd2) >= gradScaled;
            reachedBoth = reached1 && reached2;
            if (!reached1) uv1 -= offset * quality[i];
            if (!reached2) uv2 += offset * quality[i];
            if (reachedBoth) break;
        }
    }

    float dist1 = horzSpan ? (uv.x - uv1.x) : (uv.y - uv1.y);
    float dist2 = horzSpan ? (uv2.x - uv.x) : (uv2.y - uv.y);
    bool isDir1 = (dist1 < dist2);
    float distFinal = min(dist1, dist2);
    float edgeThickness = dist1 + dist2;
    float pixelOffset = -distFinal / max(edgeThickness, 1e-5) + 0.5;

    bool isLumaCenterSmaller = (lumaM < lumaLocalAvg);
    bool correctVar = (((isDir1 ? lumaEnd1 : lumaEnd2) < 0.0) != isLumaCenterSmaller);
    float finalOffset = correctVar ? pixelOffset : 0.0;

    // Gentle subpixel anti-aliasing on thin grates, railings & cables
    float lumaAvgFull = (1.0 / 12.0) * (2.0 * subpixNSWE + (lumaNW + lumaNE + lumaSW + lumaSE));
    float subpixOffset1 = clamp(abs(lumaAvgFull - lumaM) * subpixRcpRange, 0.0, 1.0);
    float subpixOffset2 = (-2.0 * subpixOffset1 + 3.0) * subpixOffset1 * subpixOffset1;
    float subpixFinal = subpixOffset2 * subpixOffset2 * 0.65;
    finalOffset = max(finalOffset, subpixFinal);

    vec2 finalUV = uv;
    if (horzSpan) finalUV.y += finalOffset * stepLength;
    else          finalUV.x += finalOffset * stepLength;

    return texture2D(tex, finalUV).rgb;
}

void main() {
    vec2 rcpFrame = vec2(1.0 / viewWidth, 1.0 / viewHeight);
    #ifdef FXAA_ENABLED
    vec3 color = applyFXAA(colortex4, texcoord, rcpFrame);
    #else
    vec3 color = texture2D(colortex4, texcoord).rgb;
    #endif

    // Clean 1-LSB anti-banding dither (zero visible grain, zero dark sky banding!)
    float dither = (hash12(gl_FragCoord.xy) - 0.5) / 255.0;
    gl_FragColor = vec4(clamp(color + dither, 0.0, 1.0), 1.0);
}
"""


def write_shader_files():
    write_text(SHADERS / "shaders.properties", SHADERS_PROPERTIES)
    write_text(SHADERS / "block.properties", build_block_properties())
    write_text(LANG_DIR / "pt_BR.lang", LANG_PT_BR)
    write_text(LANG_DIR / "en_US.lang", LANG_EN_US)
    write_text(LIB_DIR / "common.glsl", COMMON_GLSL)

    programs = {
        "gbuffers_skybasic": (SKYBASIC_VSH, SKYBASIC_FSH),
        "gbuffers_skytextured": (SKYTEXTURED_VSH, SKYTEXTURED_FSH),
        "gbuffers_terrain": (TERRAIN_VSH, TERRAIN_FSH),
        "gbuffers_water": (WATER_VSH, WATER_FSH),
        "gbuffers_entities": (ENTITY_VSH, ENTITY_FSH),
        "gbuffers_entities_glowing": (ENTITY_VSH, ENTITIES_GLOWING_FSH),
        "gbuffers_spidereyes": (ENTITY_VSH, ENTITIES_GLOWING_FSH),
        "gbuffers_armor_glint": (ENTITY_VSH, ENTITIES_GLOWING_FSH),
        "gbuffers_hand": (ENTITY_VSH, HAND_FSH),
        "gbuffers_hand_water": (ENTITY_VSH, HAND_FSH),
        "gbuffers_block": (ENTITY_VSH, BLOCK_FSH),
        "gbuffers_textured": (TEXTURED_VSH, TEXTURED_FSH),
        "gbuffers_textured_lit": (TEXTURED_VSH, TEXTURED_FSH),
        "gbuffers_particles": (TEXTURED_VSH, TEXTURED_FSH),
        "gbuffers_weather": (TEXTURED_VSH, TEXTURED_FSH),
        "gbuffers_beaconbeam": (TEXTURED_VSH, TEXTURED_FSH),
        "gbuffers_basic": (BASIC_VSH, BASIC_FSH),
        "dh_terrain": (DH_TERRAIN_VSH, DH_TERRAIN_FSH),
        "dh_water": (DH_TERRAIN_VSH, DH_WATER_FSH),
        "composite": (FULLSCREEN_VSH, COMPOSITE_FSH),
        "composite1": (FULLSCREEN_VSH, COMPOSITE1_FSH),
        "composite2": (FULLSCREEN_VSH, COMPOSITE2_FSH),
        "composite3": (FULLSCREEN_VSH, COMPOSITE3_FSH),
        "final": (FULLSCREEN_VSH, FINAL_FSH),
    }
    for name, (vsh, fsh) in programs.items():
        write_text(SHADERS / f"{name}.vsh", vsh)
        write_text(SHADERS / f"{name}.fsh", fsh)
    return list(programs.keys())


def package_zip():
    ZIP_PATH.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(ZIP_PATH, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for p in sorted(PACK_DIR.rglob("*")):
            if p.is_file():
                arcname = p.relative_to(PACK_DIR).as_posix()
                zf.write(p, arcname)


def main():
    progs = write_shader_files()
    package_zip()
    print(f"SUCCESS: Built PALIMPSEST_Brutalist_PBR v2.0 ({len(progs)} shader programs)!")
    print(f"  ZIP: {ZIP_PATH} ({ZIP_PATH.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
