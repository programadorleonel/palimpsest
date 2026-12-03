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
