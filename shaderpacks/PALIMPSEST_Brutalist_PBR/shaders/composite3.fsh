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
