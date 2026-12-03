#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex0;
uniform sampler2D colortex2;
uniform sampler2D colortex3;
uniform sampler2D colortex6;
uniform sampler2D depthtex1;
uniform mat4 gbufferProjectionInverse;
uniform vec3 fogColor;
uniform float viewWidth;
uniform float viewHeight;

varying vec2 texcoord;

float linearViewDist(vec2 uv, float d) {
    vec4 ndc = vec4(uv * 2.0 - 1.0, d * 2.0 - 1.0, 1.0);
    vec4 vp  = gbufferProjectionInverse * ndc;
    return length(vp.xyz / vp.w);
}

/* DRAWBUFFERS:04 */
void main() {
    vec2 px = vec2(1.0 / viewWidth, 1.0 / viewHeight);
    vec4 scene = texture2D(colortex0, texcoord);
    float depth = texture2D(depthtex1, texcoord).r;
    vec3 color = scene.rgb;

    // 1. Depth-Aware 5x5 Bilateral Blur on SSAO (eliminates 100% of SSAO noise while keeping razor-sharp edges!)
    if (depth < 0.99999) {
        float centerDist = linearViewDist(texcoord, depth);
        float aoSum = texture2D(colortex6, texcoord).r;
        float wSum = 1.0;

        #if SSAO_SAMPLES > 0
        if (centerDist < 66.0) {
            for (int oy = -2; oy <= 2; oy++) {
                for (int ox = -2; ox <= 2; ox++) {
                    if (ox == 0 && oy == 0) continue;
                    vec2 suv = texcoord + vec2(float(ox), float(oy)) * px * 1.5;
                    float sd = texture2D(depthtex1, suv).r;
                    float sDist = linearViewDist(suv, sd);
                    float wDepth = exp(-abs(centerDist - sDist) * 2.2);
                    float wSpace = exp(-float(ox * ox + oy * oy) * 0.25);
                    float w = wDepth * wSpace;
                    aoSum += texture2D(colortex6, suv).r * w;
                    wSum += w;
                }
            }
        }
        #endif

        float smoothAO = aoSum / wSum;
        float emissiveKeep = texture2D(colortex2, texcoord).r;
        color *= mix(smoothAO, 1.0, emissiveKeep);

        // Subtle long-range atmospheric perspective (> 260m only, ZERO close fog!)
        if (SECTOR_DEPTH_HAZE > 0.001 && centerDist > 260.0) {
            float haze = smoothstep(260.0, 1600.0, centerDist) * 0.34 * SECTOR_DEPTH_HAZE;
            color = mix(color, toLinear(fogColor) * 0.95, haze);
        }
    }

    // 2. Smooth Horizontal Gaussian Bloom Pass (colortex3 -> colortex4)
    vec3 bloomH = vec3(0.0);
    if (BLOOM_STRENGTH > 0.001) {
        bloomH = texture2D(colortex3, texcoord).rgb * 0.227027;
        const float w[5] = float[5](0.1945946, 0.1216216, 0.054054, 0.016216, 0.0054);
        const float o[5] = float[5](1.4, 3.2, 5.4, 8.2, 11.5);
        for (int i = 0; i < 5; i++) {
            bloomH += texture2D(colortex3, texcoord + vec2(px.x * o[i], 0.0)).rgb * w[i];
            bloomH += texture2D(colortex3, texcoord - vec2(px.x * o[i], 0.0)).rgb * w[i];
        }
    }

    gl_FragData[0] = vec4(color, scene.a);
    gl_FragData[1] = vec4(bloomH, 1.0);
}
