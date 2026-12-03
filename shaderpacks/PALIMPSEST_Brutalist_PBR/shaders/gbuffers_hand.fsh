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
