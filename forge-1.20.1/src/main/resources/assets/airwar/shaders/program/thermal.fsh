#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

// iron/rainbow palette: cold blue -> cyan -> green -> yellow -> red -> white
vec3 palette(float t) {
    t = clamp(t, 0.0, 1.0);
    vec3 c0 = vec3(0.02, 0.0, 0.35);
    vec3 c1 = vec3(0.0, 0.1, 1.0);
    vec3 c2 = vec3(0.0, 0.9, 0.9);
    vec3 c3 = vec3(0.2, 1.0, 0.1);
    vec3 c4 = vec3(1.0, 1.0, 0.0);
    vec3 c5 = vec3(1.0, 0.1, 0.0);
    vec3 c6 = vec3(1.0, 0.85, 0.85);
    if (t < 0.17) return mix(c0, c1, t / 0.17);
    if (t < 0.34) return mix(c1, c2, (t - 0.17) / 0.17);
    if (t < 0.5)  return mix(c2, c3, (t - 0.34) / 0.16);
    if (t < 0.66) return mix(c3, c4, (t - 0.5) / 0.16);
    if (t < 0.84) return mix(c4, c5, (t - 0.66) / 0.18);
    return mix(c5, c6, (t - 0.84) / 0.16);
}

void main() {
    vec2 grid = max(InSize / 2.5, vec2(1.0));
    vec2 uv = (floor(texCoord * grid) + 0.5) / grid;
    vec2 px = 1.5 / InSize;

    vec3 c = texture(DiffuseSampler, uv).rgb * 0.40
           + texture(DiffuseSampler, uv + vec2(px.x, 0.0)).rgb * 0.15
           + texture(DiffuseSampler, uv - vec2(px.x, 0.0)).rgb * 0.15
           + texture(DiffuseSampler, uv + vec2(0.0, px.y)).rgb * 0.15
           + texture(DiffuseSampler, uv - vec2(0.0, px.y)).rgb * 0.15;

    float lum = dot(c, vec3(0.299, 0.587, 0.114));
    float warm = clamp(c.r - c.b * 0.8, 0.0, 1.0);
    float cold = clamp(c.b - max(c.r, c.g) * 0.9, 0.0, 1.0);
    float base = clamp(lum * 0.85 + warm * 0.55 - cold * 0.5, 0.0, 1.0);
    base = smoothstep(0.02, 0.95, base) * 0.60;   // scenery: blue .. yellow

    // glowing entities (players, mobs, drones) are drawn as pure white outlines:
    // grow them into warm "body heat" blobs
    float cnt = 0.0;
    for (int i = -2; i <= 2; i++) {
        for (int j = -2; j <= 2; j++) {
            vec3 s = texture(DiffuseSampler, uv + vec2(float(i), float(j)) * 3.5 / InSize).rgb;
            cnt += step(0.965, min(s.r, min(s.g, s.b)));
        }
    }
    float hot = smoothstep(0.0, 5.0, cnt);

    float t = mix(base, 0.80 + 0.2 * smoothstep(5.0, 25.0, cnt), hot);

    float n = hash(floor(texCoord * InSize * 0.5) + floor(Time * 400.0));
    t += (n - 0.5) * 0.03;
    vec3 col = palette(t);
    col *= 0.96 + 0.04 * sin(texCoord.y * InSize.y * 1.6);
    vec2 d = texCoord - 0.5;
    col *= 1.0 - dot(d, d) * 0.9;

    fragColor = vec4(col, 1.0);
}
