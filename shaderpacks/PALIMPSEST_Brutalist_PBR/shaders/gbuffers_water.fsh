#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform mat4 gbufferModelViewInverse;
uniform vec3 fogColor;
uniform float frameTimeCounter;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;
varying vec3 worldPos;
varying float blockId;

/* DRAWBUFFERS:03 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    if (texCol.a < 0.01) discard;

    int matId = int(blockId + 0.5);
    vec3 Nv = normalize(viewNormal);
    vec3 worldNormal = normalize(mat3(gbufferModelViewInverse) * Nv);
    vec3 viewDirWorld = normalize(mat3(gbufferModelViewInverse) * normalize(-viewPos));
    vec3 sectorAtm = toLinear(fogColor);

    if (matId == 10001) {
        // Smooth animated water ripples + IBL reflection + crisp GGX glint
        float distFade = 1.0 - smoothstep(24.0, 80.0, length(viewPos));
        vec2 p1 = worldPos.xz * 1.15 + vec2(frameTimeCounter * 0.35, frameTimeCounter * 0.24);
        vec2 p2 = worldPos.xz * 2.10 - vec2(frameTimeCounter * 0.28, frameTimeCounter * 0.42);
        float wC = waterNoise(p1) * 0.65 + waterNoise(p2) * 0.35;
        float wX = waterNoise(p1 + vec2(0.14, 0.0)) * 0.65 + waterNoise(p2 + vec2(0.14, 0.0)) * 0.35;
        float wZ = waterNoise(p1 + vec2(0.0, 0.14)) * 0.65 + waterNoise(p2 + vec2(0.0, 0.14)) * 0.35;

        vec3 rippleW = normalize(worldNormal + vec3((wX - wC) * 0.36 * distFade, 0.0, (wZ - wC) * 0.36 * distFade));
        float fresnel = 0.04 + 0.92 * pow(1.0 - max(dot(rippleW, viewDirWorld), 0.0), 4.2);

        vec3 deepWater = vec3(0.015, 0.065, 0.088) * (0.65 + 0.65 * lmcoord.x);
        vec3 reflCol   = evalMegastructureIBL(reflect(-viewDirWorld, rippleW), sectorAtm, 0.06);
        vec3 spec      = evalGGX(rippleW, viewDirWorld, normalize(vec3(0.42, 0.84, 0.34)), vec3(0.04), 0.09) * (sectorAtm + vec3(0.45, 0.65, 0.78)) * 1.25;

        vec3 col = mix(deepWater, reflCol, clamp(fresnel, 0.12, 0.88)) + spec;
        gl_FragData[0] = vec4(col, clamp(texCol.a * 0.74 + fresnel * 0.24, 0.45, 0.92));
        gl_FragData[1] = vec4(spec * 0.35, 1.0);
        return;
    }

    // Translucent Holographic Safe Barriers, Glass & Fake Hologram Floors
    vec3 albedoLinear = toLinear(texCol.rgb * vertColor.rgb);
    float fresnel = pow(1.0 - max(dot(worldNormal, viewDirWorld), 0.0), 2.3);
    float isHolo = (matId == 10002 || matId == 10003) ? 1.0 : 0.0;
    float scan = 1.0;
    #ifdef HOLO_SCANLINES
    if (isHolo > 0.5) {
        scan = 0.84 + 0.16 * sin(worldPos.y * 18.0 - frameTimeCounter * 4.5);
        if (matId == 10003) {
            scan *= 0.88 + 0.12 * sin(frameTimeCounter * 10.0 + worldPos.x * 3.1);
        }
    }
    #endif

    vec3 col = albedoLinear * mix(0.65 + 0.45 * lmcoord.x, (0.88 + fresnel * 1.15) * scan, isHolo);
    vec3 bloom = albedoLinear * isHolo * (0.55 + fresnel * 0.75) * scan;

    gl_FragData[0] = vec4(col, clamp(texCol.a + fresnel * 0.18 * isHolo, 0.10, 0.94));
    gl_FragData[1] = vec4(bloom, texCol.a);
}
