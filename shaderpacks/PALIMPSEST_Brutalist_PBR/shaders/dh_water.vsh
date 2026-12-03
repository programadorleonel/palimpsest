#version 330 compatibility

uniform mat4 gbufferModelViewInverse;
uniform vec3 cameraPosition;

varying vec4 vertColor;
varying vec2 lmcoord;
varying vec3 viewNormal;
varying vec3 viewPos;

void main() {
    vertColor   = gl_Color;
    lmcoord     = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    viewNormal  = normalize(gl_NormalMatrix * gl_Normal);
    vec4 mvPos  = gl_ModelViewMatrix * gl_Vertex;
    viewPos     = mvPos.xyz;
    gl_Position = gl_ProjectionMatrix * mvPos;
}
