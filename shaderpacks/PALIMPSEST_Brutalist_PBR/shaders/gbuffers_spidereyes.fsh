#version 330 compatibility
#include "/lib/common.glsl"

uniform sampler2D gtexture;
uniform vec4 entityColor;

varying vec2 texcoord;
varying vec4 vertColor;

/* DRAWBUFFERS:03 */
void main() {
    vec4 texCol = texture2D(gtexture, texcoord);
    if (texCol.a < 0.02) discard;
    vec3 col = toLinear(mix(texCol.rgb * vertColor.rgb, entityColor.rgb, entityColor.a));
    vec3 hdr = col * 1.95;
    gl_FragData[0] = vec4(hdr, texCol.a);
    gl_FragData[1] = vec4(hdr * 0.90, texCol.a);
}
