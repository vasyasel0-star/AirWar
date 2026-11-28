#version 150

uniform sampler2D DiffuseSampler;   // propagated outline mask
uniform sampler2D SceneSampler;     // original frame
uniform vec2 InSize;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

// FLIR "ironbow": black -> violet -> magenta -> red -> orange -> yellow -> white
vec3 iron(float t) {
    t = clamp(t, 0.0, 1.0);
    const vec3 c0 = vec3(0.00, 0.00, 0.03);
    const vec3 c1 = vec3(0.13, 0.00, 0.38);
    const vec3 c2 = vec3(0.47, 0.02, 0.55);
    const vec3 c3 = vec3(0.86, 0.10, 0.34);
    const vec3 c4 = vec3(1.00, 0.44, 0.03);
    const vec3 c5 = vec3(1.00, 0.84, 0.10);
    const vec3 c6 = vec3(1.00, 0.98, 0.82);
    if (t < 0.14) return mix(c0, c1, t / 0.14);
    if (t < 0.32) return mix(c1, c2, (t - 0.14) / 0.18);
    if (t < 0.50) return mix(c2, c3, (t - 0.32) / 0.18);
    if (t < 0.66) return mix(c3, c4, (t - 0.50) / 0.16);
    if (t < 0.84) return mix(c4, c5, (t - 0.66) / 0.18);
    return mix(c5, c6, (t - 0.84) / 0.16);
}

// 1.0 when an outline exists on all four sides (= inside a glowing body)
float inside(vec2 uv) {
    vec4 v = texture(DiffuseSampler, uv);
    return v.r * v.g * v.b * v.a;
}

float lumAt(vec2 uv) {
    return dot(texture(SceneSampler, uv).rgb, vec3(0.299, 0.587, 0.114));
}

void main() {
    float sc = max(InSize.y / 540.0, 1.0);
    vec2 px = 1.0 / InSize;
    vec2 grid = max(InSize / (1.2 * sc + 0.8), vec2(1.0));
    vec2 uv = (floor(texCoord * grid) + 0.5) / grid;

    // scenery: independent of daylight so it stays readable at night
    float l0 = lumAt(uv);
    float l1 = lumAt(uv + vec2(px.x * 2.0, 0.0));
    float l2 = lumAt(uv - vec2(px.x * 2.0, 0.0));
    float l3 = lumAt(uv + vec2(0.0, px.y * 2.0));
    float l4 = lumAt(uv - vec2(0.0, px.y * 2.0));
    float lum = l0 * 0.6 + (l1 + l2 + l3 + l4) * 0.1;
    float edge = clamp(abs(l1 - l2) + abs(l3 - l4), 0.0, 1.0);
    float base = clamp(0.10 + 0.30 * pow(clamp(lum, 0.0, 1.0), 0.45) + edge * 0.35, 0.0, 0.46);

    // body heat: how deep inside the silhouette are we?
    float self = inside(uv);
    float acc = 0.0;
    for (int ring = 0; ring < 3; ring++) {
        float r = (4.0 + 5.5 * float(ring)) * sc;
        for (int i = 0; i < 8; i++) {
            float a = float(i) * 0.785398;
            acc += inside(uv + vec2(cos(a), sin(a)) * r * px);
        }
    }
    acc /= 24.0;

    float t = base;
    float halo = 0.0;
    if (self > 0.5) {
        float core = smoothstep(0.50, 0.95, acc);
        t = 0.70 + 0.27 * core + (hash(floor(texCoord * InSize * 0.5)) - 0.5) * 0.04;
    } else {
        halo = clamp(acc * 2.4, 0.0, 1.0);
        t = mix(base, 0.62, halo * 0.55);
    }

    t += (hash(floor(texCoord * InSize * 0.5) + floor(Time * 400.0)) - 0.5) * 0.03;
    vec3 col = iron(t);
    col += vec3(1.0, 0.45, 0.08) * halo * 0.22;
    col *= 0.95 + 0.05 * sin(texCoord.y * InSize.y * 1.6);
    vec2 v = texCoord - 0.5;
    col *= 1.0 - dot(v, v) * 0.8;
    fragColor = vec4(col, 1.0);
}
