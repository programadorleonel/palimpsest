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
