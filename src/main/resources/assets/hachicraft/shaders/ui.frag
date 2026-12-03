#version 330 core
in vec4 vColor;
in vec2 vUV;
uniform sampler2D uTexture;
uniform int uUseTexture;
out vec4 FragColor;
void main(){vec4 texel=uUseTexture==1?texture(uTexture,vUV):vec4(1.0);FragColor=texel*vColor;}
