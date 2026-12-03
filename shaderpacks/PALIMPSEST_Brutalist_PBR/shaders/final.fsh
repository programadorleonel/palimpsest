#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex4;
uniform float viewWidth;
uniform float viewHeight;

varying vec2 texcoord;

// ============================================================================
// TRUE NVIDIA FXAA 3.11 QUALITY ANTI-ALIASING (Eliminates Jagged Edges!)
// ============================================================================
vec3 applyFXAA(sampler2D tex, vec2 uv, vec2 rcpFrame) {
    vec4 centerSample = texture2D(tex, uv);
    vec3 rgbM = centerSample.rgb;
    float lumaM = centerSample.a;

    float lumaN = texture2D(tex, uv + vec2(0.0, -rcpFrame.y)).a;
    float lumaS = texture2D(tex, uv + vec2(0.0,  rcpFrame.y)).a;
    float lumaW = texture2D(tex, uv + vec2(-rcpFrame.x, 0.0)).a;
    float lumaE = texture2D(tex, uv + vec2( rcpFrame.x, 0.0)).a;

    float rangeMin = min(lumaM, min(min(lumaN, lumaS), min(lumaW, lumaE)));
    float rangeMax = max(lumaM, max(max(lumaN, lumaS), max(lumaW, lumaE)));
    float range = rangeMax - rangeMin;

    // Early exit on flat regions so crisp block texture interiors are 100% untouched!
    if (range < max(0.0312, rangeMax * 0.125)) {
        return rgbM;
    }

    float lumaNW = texture2D(tex, uv + vec2(-rcpFrame.x, -rcpFrame.y)).a;
    float lumaNE = texture2D(tex, uv + vec2( rcpFrame.x, -rcpFrame.y)).a;
    float lumaSW = texture2D(tex, uv + vec2(-rcpFrame.x,  rcpFrame.y)).a;
    float lumaSE = texture2D(tex, uv + vec2( rcpFrame.x,  rcpFrame.y)).a;

    float lumaNS = lumaN + lumaS;
    float lumaWE = lumaW + lumaE;
    float subpixRcpRange = 1.0 / range;
    float subpixNSWE = lumaNS + lumaWE;

    float edgeHorz = abs(-2.0 * lumaW + lumaNW + lumaSW) + abs(-2.0 * lumaM + lumaN + lumaS) * 2.0 + abs(-2.0 * lumaE + lumaNE + lumaSE);
    float edgeVert = abs(-2.0 * lumaN + lumaNW + lumaNE) + abs(-2.0 * lumaM + lumaW + lumaE) * 2.0 + abs(-2.0 * lumaS + lumaSW + lumaSE);
    bool horzSpan = (edgeHorz >= edgeVert);

    float luma1 = horzSpan ? lumaN : lumaW;
    float luma2 = horzSpan ? lumaS : lumaE;
    float grad1 = abs(luma1 - lumaM);
    float grad2 = abs(luma2 - lumaM);
    bool is1Steepest = (grad1 >= grad2);
    float gradScaled = 0.25 * max(grad1, grad2);

    float stepLength = horzSpan ? rcpFrame.y : rcpFrame.x;
    float lumaLocalAvg;
    if (is1Steepest) {
        stepLength = -stepLength;
        lumaLocalAvg = 0.5 * (luma1 + lumaM);
    } else {
        lumaLocalAvg = 0.5 * (luma2 + lumaM);
    }

    vec2 curUV = uv;
    if (horzSpan) curUV.y += stepLength * 0.5;
    else          curUV.x += stepLength * 0.5;

    vec2 offset = horzSpan ? vec2(rcpFrame.x, 0.0) : vec2(0.0, rcpFrame.y);
    vec2 uv1 = curUV - offset;
    vec2 uv2 = curUV + offset;

    float lumaEnd1 = texture2D(tex, uv1).a - lumaLocalAvg;
    float lumaEnd2 = texture2D(tex, uv2).a - lumaLocalAvg;
    bool reached1 = abs(lumaEnd1) >= gradScaled;
    bool reached2 = abs(lumaEnd2) >= gradScaled;
    bool reachedBoth = reached1 && reached2;

    if (!reached1) uv1 -= offset;
    if (!reached2) uv2 += offset;

    const float quality[10] = float[10](1.0, 1.5, 2.0, 2.0, 2.0, 2.0, 2.0, 2.0, 4.0, 8.0);
    if (!reachedBoth) {
        for (int i = 0; i < 10; i++) {
            if (!reached1) lumaEnd1 = texture2D(tex, uv1).a - lumaLocalAvg;
            if (!reached2) lumaEnd2 = texture2D(tex, uv2).a - lumaLocalAvg;
            reached1 = abs(lumaEnd1) >= gradScaled;
            reached2 = abs(lumaEnd2) >= gradScaled;
            reachedBoth = reached1 && reached2;
            if (!reached1) uv1 -= offset * quality[i];
            if (!reached2) uv2 += offset * quality[i];
            if (reachedBoth) break;
        }
    }

    float dist1 = horzSpan ? (uv.x - uv1.x) : (uv.y - uv1.y);
    float dist2 = horzSpan ? (uv2.x - uv.x) : (uv2.y - uv.y);
    bool isDir1 = (dist1 < dist2);
    float distFinal = min(dist1, dist2);
    float edgeThickness = dist1 + dist2;
    float pixelOffset = -distFinal / max(edgeThickness, 1e-5) + 0.5;

    bool isLumaCenterSmaller = (lumaM < lumaLocalAvg);
    bool correctVar = (((isDir1 ? lumaEnd1 : lumaEnd2) < 0.0) != isLumaCenterSmaller);
    float finalOffset = correctVar ? pixelOffset : 0.0;

    // Gentle subpixel anti-aliasing on thin grates, railings & cables
    float lumaAvgFull = (1.0 / 12.0) * (2.0 * subpixNSWE + (lumaNW + lumaNE + lumaSW + lumaSE));
    float subpixOffset1 = clamp(abs(lumaAvgFull - lumaM) * subpixRcpRange, 0.0, 1.0);
    float subpixOffset2 = (-2.0 * subpixOffset1 + 3.0) * subpixOffset1 * subpixOffset1;
    float subpixFinal = subpixOffset2 * subpixOffset2 * 0.65;
    finalOffset = max(finalOffset, subpixFinal);

    vec2 finalUV = uv;
    if (horzSpan) finalUV.y += finalOffset * stepLength;
    else          finalUV.x += finalOffset * stepLength;

    return texture2D(tex, finalUV).rgb;
}

void main() {
    vec2 rcpFrame = vec2(1.0 / viewWidth, 1.0 / viewHeight);
    #ifdef FXAA_ENABLED
    vec3 color = applyFXAA(colortex4, texcoord, rcpFrame);
    #else
    vec3 color = texture2D(colortex4, texcoord).rgb;
    #endif

    // Clean 1-LSB anti-banding dither (zero visible grain, zero dark sky banding!)
    float dither = (hash12(gl_FragCoord.xy) - 0.5) / 255.0;
    gl_FragColor = vec4(clamp(color + dither, 0.0, 1.0), 1.0);
}
