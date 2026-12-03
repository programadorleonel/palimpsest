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
