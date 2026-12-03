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
