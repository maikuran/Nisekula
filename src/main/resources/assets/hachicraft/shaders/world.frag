#version 330 core
in vec2 vUV;
in float vShade;
uniform sampler2D atlas;
uniform float dayLight;
out vec4 FragColor;
void main(){vec4 texel=texture(atlas,vUV);if(texel.a<0.08)discard;float light=clamp(vShade*(0.42+0.58*dayLight),0.16,1.0);FragColor=vec4(texel.rgb*light,texel.a);}
