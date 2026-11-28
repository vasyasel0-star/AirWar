#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Step;

in vec2 texCoord;
out vec4 fragColor;

// recursive doubling: R = outline to the left, G = right, B = above, A = below
void main() {
    vec2 o = Step / InSize;
    vec4 c = texture(DiffuseSampler, texCoord);
    float l = max(c.r, texture(DiffuseSampler, texCoord - vec2(o.x, 0.0)).r);
    float r = max(c.g, texture(DiffuseSampler, texCoord + vec2(o.x, 0.0)).g);
    float u = max(c.b, texture(DiffuseSampler, texCoord + vec2(0.0, o.y)).b);
    float d = max(c.a, texture(DiffuseSampler, texCoord - vec2(0.0, o.y)).a);
    fragColor = vec4(l, r, u, d);
}
