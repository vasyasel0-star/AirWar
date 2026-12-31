#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    // glowing entities are drawn by the game as pure-white outlines
    vec3 s = texture(DiffuseSampler, texCoord).rgb;
    float m = step(0.965, min(s.r, min(s.g, s.b)));
    fragColor = vec4(m, m, m, m);
}
