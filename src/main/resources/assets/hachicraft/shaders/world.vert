#version 330 core
layout(location=0) in vec3 aPosition;
layout(location=1) in vec2 aUV;
layout(location=2) in float aShade;
uniform mat4 projection;
uniform mat4 view;
out vec2 vUV;
out float vShade;
void main(){vUV=aUV;vShade=aShade;gl_Position=projection*view*vec4(aPosition,1.0);}
