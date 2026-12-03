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
