#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec2 CirrusTextureOffset;
uniform int FogShape;

out vec2 texCoord0;
out float vertexDistance;
out vec4 vertexColor;
out vec3 viewDirection;
flat out vec2 cloudNeighborOffset;

void main() {
    vec4 pos = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * pos;

    texCoord0 = UV0 + CirrusTextureOffset;
    vertexDistance = fog_distance(mat4(1.0), pos.xyz, FogShape);
    vertexColor = Color;
    viewDirection = pos.xyz;
    // fancy side faces are one mesh cell apart, matching the renderer's UV_SCALE
    cloudNeighborOffset = Normal.xz / 256.0;
}
