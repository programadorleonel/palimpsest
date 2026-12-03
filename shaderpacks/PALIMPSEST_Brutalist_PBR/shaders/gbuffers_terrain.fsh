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
