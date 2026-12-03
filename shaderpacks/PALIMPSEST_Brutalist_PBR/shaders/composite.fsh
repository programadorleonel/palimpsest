#version 330 compatibility
#include "/lib/common.glsl"

/*
const int colortex0Format = RGBA16F;
const int colortex1Format = RGB10_A2;
const int colortex2Format = RGBA8;
const int colortex3Format = RGBA16F;
const int colortex4Format = RGBA16F;
const int colortex5Format = RGBA16F;
const int colortex6Format = R8;
*/

uniform sampler2D colortex1;
uniform sampler2D depthtex1;
uniform mat4 gbufferProjection;
uniform mat4 gbufferProjectionInverse;

varying vec2 texcoord;

vec3 screenToView(vec2 uv, float depth) {
    vec4 ndc = vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec4 vp  = gbufferProjectionInverse * ndc;
    return vp.xyz / vp.w;
}

vec3 viewToScreen(vec3 vp) {
    vec4 clip = gbufferProjection * vec4(vp, 1.0);
    return (clip.xyz / clip.w) * 0.5 + 0.5;
}

/* DRAWBUFFERS:6 */
void main() {
    #if SSAO_SAMPLES == 0
    gl_FragData[0] = vec4(1.0);
    return;
    #else
    float depth = texture2D(depthtex1, texcoord).r;
    vec4 normData = texture2D(colortex1, texcoord);
    float surfTag = normData.a;

    // Skip sky, far DH LODs, and first-person hand
    if (depth >= 0.99999 || surfTag < 0.25 || surfTag > 0.85) {
        gl_FragData[0] = vec4(1.0);
        return;
    }

    vec3 viewPos = screenToView(texcoord, depth);
    float dist = length(viewPos);
    if (dist > 64.0) {
        gl_FragData[0] = vec4(1.0);
        return;
    }

    vec3 viewNorm = normalize(normData.rgb * 2.0 - 1.0);
    vec3 upVec = (abs(viewNorm.y) < 0.98) ? vec3(0.0, 1.0, 0.0) : vec3(1.0, 0.0, 0.0);
    vec3 tanX = normalize(cross(upVec, viewNorm));
    vec3 tanY = cross(viewNorm, tanX);

    // Interleaved 4x4 Bayer rotation minimizes low-frequency patterns so the bilateral blur produces silk-smooth AO!
    float rot = (mod(gl_FragCoord.x, 4.0) + mod(gl_FragCoord.y, 4.0) * 4.0) * (6.2831853 / 16.0);
    float radius = clamp(0.42 + dist * 0.010, 0.42, 1.15);
    float occ = 0.0;

    for (int i = 0; i < SSAO_SAMPLES; i++) {
        float fi = (float(i) + 0.5) / float(SSAO_SAMPLES);
        float ang = fi * 12.56637 + rot;
        float rScale = mix(0.20, 1.0, fi * fi);
        vec3 hemi = vec3(cos(ang) * sqrt(1.0 - fi * 0.5), sin(ang) * sqrt(1.0 - fi * 0.5), 0.28 + fi * 0.72);
        vec3 samplePos = viewPos + (tanX * hemi.x + tanY * hemi.y + viewNorm * hemi.z) * (radius * rScale);
        vec3 scr = viewToScreen(samplePos);

        if (scr.x > 0.002 && scr.x < 0.998 && scr.y > 0.002 && scr.y < 0.998) {
            float sd = texture2D(depthtex1, scr.xy).r;
            vec3 occPos = screenToView(scr.xy, sd);
            float dz = occPos.z - samplePos.z;
            float rangeCheck = smoothstep(0.0, 1.0, radius / max(abs(viewPos.z - occPos.z), 0.001));
            occ += smoothstep(0.03, 0.14, dz) * rangeCheck;
        }
    }

    float fade = 1.0 - smoothstep(38.0, 64.0, dist);
    float ao = clamp(1.0 - (occ / float(SSAO_SAMPLES)) * SSAO_STRENGTH * fade, 0.48, 1.0);
    gl_FragData[0] = vec4(ao, ao, ao, 1.0);
    #endif
}
