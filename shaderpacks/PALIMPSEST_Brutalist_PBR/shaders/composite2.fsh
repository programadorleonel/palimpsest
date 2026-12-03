#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D colortex4;
uniform float viewHeight;

varying vec2 texcoord;

/* DRAWBUFFERS:5 */
void main() {
    if (BLOOM_STRENGTH <= 0.001) {
        gl_FragData[0] = vec4(0.0);
        return;
    }
    float py = 1.0 / viewHeight;
    vec3 sum = texture2D(colortex4, texcoord).rgb * 0.227027;
    const float w[5] = float[5](0.1945946, 0.1216216, 0.054054, 0.016216, 0.0054);
    const float o[5] = float[5](1.4, 3.2, 5.4, 8.2, 11.5);
    for (int i = 0; i < 5; i++) {
        sum += texture2D(colortex4, texcoord + vec2(0.0, py * o[i])).rgb * w[i];
        sum += texture2D(colortex4, texcoord - vec2(0.0, py * o[i])).rgb * w[i];
    }
    gl_FragData[0] = vec4(sum, 1.0);
}
