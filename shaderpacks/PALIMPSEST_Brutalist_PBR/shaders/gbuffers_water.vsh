#version 330 compatibility
#include "/lib/common.glsl"

attribute vec4 mc_Entity;
attribute vec4 at_tangent;

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewTangent;
varying float tangentSign;
varying vec3 viewPos;
varying vec3 worldPos;
varying float blockId;

void main() {
    texcoord  = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord   = clamp(((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy - vec2(0.03125)) / 0.9375, vec2(0.0), vec2(1.0));
    vertColor = gl_Color;
    blockId   = mc_Entity.x;

    vec4 vert = gl_Vertex;
    vec4 mvPos = gl_ModelViewMatrix * vert;
    worldPos   = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;

    // Gentle world-space airflow sway exclusively on PALIMPSEST plants (mc_Entity == 10009)
    if (abs(blockId - 10009.0) < 0.5) {
        float phase = worldPos.x * 1.1 + worldPos.z * 0.9 + frameTimeCounter * 1.8;
        vert.x += sin(phase) * 0.022;
        vert.z += cos(phase * 0.85) * 0.018;
        mvPos = gl_ModelViewMatrix * vert;
        worldPos = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;
    }

    viewPos     = mvPos.xyz;
    gl_Position = gl_ProjectionMatrix * mvPos;

    viewNormal = normalize(gl_NormalMatrix * gl_Normal);
    if (length(at_tangent.xyz) > 0.01) {
        viewTangent = normalize(gl_NormalMatrix * at_tangent.xyz);
        tangentSign = (at_tangent.w < 0.0) ? -1.0 : 1.0;
    } else {
        vec3 up = (abs(viewNormal.y) < 0.99) ? vec3(0.0, 1.0, 0.0) : vec3(1.0, 0.0, 0.0);
        viewTangent = normalize(cross(up, viewNormal));
        tangentSign = 1.0;
    }
}
