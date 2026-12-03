#version 330 compatibility
varying vec4 vertColor;
void main() {
    vertColor = gl_Color;
    gl_Position = ftransform();
}
