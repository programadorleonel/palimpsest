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
