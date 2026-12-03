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
