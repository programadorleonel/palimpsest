#version 330 compatibility

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 vertColor;
varying vec3 viewNormal;
varying vec3 viewPos;
varying vec3 worldPos;

void main() {
    texcoord  = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord   = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    vertColor = gl_Color;

    vec4 mvPos  = gl_ModelViewMatrix * gl_Vertex;
    viewPos     = mvPos.xyz;
    worldPos    = (gbufferModelViewInverse * mvPos).xyz + cameraPosition;
    viewNormal  = normalize(gl_NormalMatrix * gl_Normal);
    gl_Position = gl_ProjectionMatrix * mvPos;
}
