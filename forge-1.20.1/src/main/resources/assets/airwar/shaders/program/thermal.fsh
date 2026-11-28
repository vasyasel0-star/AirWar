#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;

in vec2 texCoord;
out vec4 fragColor;

// Warm bodies are drawn by the mod as a bright magenta-white layer (r and b saturated, g free).
float isHot(vec2 uv) {
    vec3 s = texture(DiffuseSampler, uv).rgb;
    return (s.r > 0.97 && s.b > 0.97 && s.g < 0.93) ? 1.0 : 0.0;
}

void main() {
    vec2 px = 1.0 / InSize;
    float sc = max(InSize.y / 540.0, 1.0);
    vec3 c = texture(DiffuseSampler, texCoord).rgb;
    float lum = dot(c, vec3(0.299, 0.587, 0.114));

    // black & white world, lifted a little so it stays readable at night
    float g = clamp(pow(lum, 0.62) * 1.12 + 0.03, 0.0, 1.0);
    g = (g * g * (3.0 - 2.0 * g) * 0.55 + g * 0.45) * 0.72;

    // bodies: white-hot, slightly dilated so far-away targets stay visible
    vec2 r = px * 1.5 * sc;
    float h = isHot(texCoord);
    h = max(h, isHot(texCoord + vec2( r.x, 0.0)));
    h = max(h, isHot(texCoord + vec2(-r.x, 0.0)));
    h = max(h, isHot(texCoord + vec2(0.0,  r.y)));
    h = max(h, isHot(texCoord + vec2(0.0, -r.y)));

    float v = mix(g, 1.0, h);
    vec2 d = texCoord - 0.5;
    v *= 1.0 - dot(d, d) * 0.6;
    fragColor = vec4(vec3(v), 1.0);
}
