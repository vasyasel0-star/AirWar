#version 150

// AirWar fireball: procedural turbulent fire sphere (domain-warped 3D fbm noise on a fake sphere).
// params.r = age 0..1, params.g = random seed, params.b = brightness, params.a = overall alpha.

in vec2 uv;
in vec4 params;
out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.3183099 + vec3(0.1, 0.2, 0.3));
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x),
                   mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x),
                   mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float a = 0.5;
    float s = 0.0;
    for (int i = 0; i < 5; i++) {
        s += a * noise(p);
        p = p * 2.03 + vec3(1.7, 9.2, 3.1);
        a *= 0.5;
    }
    return s;
}

void main() {
    float t = params.r;
    float seed = params.g * 40.0;
    float inten = params.b;
    float al = params.a;

    vec2 p = uv * 2.0 - 1.0;
    float r2 = dot(p, p);
    if (r2 > 1.0) {
        discard;
    }
    float r = sqrt(r2);
    float z = sqrt(1.0 - r2);

    vec3 q = vec3(p, z) * 1.6 + vec3(seed, seed * 0.7, seed * 1.3);
    q.y -= t * 2.2;
    vec3 w = vec3(fbm(q + 3.1), fbm(q + 7.7), fbm(q + 11.3));
    float n = fbm(q * 1.5 + w * 1.2 + vec3(0.0, -t * 1.5, 0.0));

    // ragged silhouette
    float edge = 1.0 - smoothstep(0.55, 1.0, r + (n - 0.5) * 0.55);
    // hot centre, cooling over time, turbulence breaks it up
    float core = pow(clamp(z, 0.0, 1.0), 1.5);
    float heat = clamp(core * (1.15 - 0.9 * t) + (n - 0.35) * 0.9 * (1.0 - t), 0.0, 1.4);

    vec3 col = mix(vec3(0.25, 0.03, 0.0), vec3(1.0, 0.35, 0.05), smoothstep(0.0, 0.45, heat));
    col = mix(col, vec3(1.0, 0.75, 0.25), smoothstep(0.4, 0.85, heat));
    col = mix(col, vec3(1.0, 0.97, 0.85), smoothstep(0.85, 1.3, heat));

    float a = edge * al * (0.35 + 0.65 * smoothstep(0.0, 0.5, heat + 0.2));
    fragColor = vec4(col * inten, a);
}
