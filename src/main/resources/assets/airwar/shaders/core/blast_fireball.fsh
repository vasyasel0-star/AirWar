#version 150

// AirWar fireball: a glowing plasma sphere like the ShahedWar flash.
// Cream-white blown-out core -> golden layer -> orange body with slow turbulent detail,
// wrapped in a soft pink-orange bloom halo. Premultiplied-alpha blended (one, 1-srcalpha).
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
    float t = clamp(params.r, 0.0, 1.0);
    float seed = params.g * 40.0;
    float inten = params.b;
    float al = params.a;

    vec2 p = uv * 2.0 - 1.0;
    float r2 = dot(p, p);
    if (r2 >= 1.0) {
        discard;
    }
    float r = sqrt(r2);
    float z = sqrt(1.0 - r2);

    // life: shell bursts out, core stays white-hot, then everything cools to orange
    float grow = 1.0 - pow(1.0 - clamp(t * 5.0, 0.0, 1.0), 3.0);
    float cool = smoothstep(0.05, 0.95, t);
    float shell = mix(0.50, 0.78, grow);          // radius of the solid fireball inside the quad

    // slow rolling turbulence on a fake sphere surface
    vec3 q = vec3(p * 1.6, z * 1.6) + vec3(seed, seed * 0.7, seed * 1.3);
    q.y -= t * 1.6;
    float n1 = fbm(q);
    float n2 = fbm(q * 2.1 + n1 * 2.2 + vec3(0.0, -t * 1.2, 0.0));          // domain-warped billows
    float n3 = fbm(q * 4.3 + n2 * 1.4 + vec3(0.0, -t * 2.0, 0.0));          // fine flame detail
    float turb = n1 * 0.35 + n2 * 0.4 + n3 * 0.25;

    float rr = r / shell;
    float rim = (turb - 0.5) * (0.55 + 0.30 * cool);
    float body = 1.0 - smoothstep(0.30, 1.0, rr + rim);                  // ragged fiery silhouette
    float core = pow(clamp(1.0 - rr * 0.95, 0.0, 1.0), 2.2);              // hot centre
    float heat = core * (1.30 - 0.70 * cool) + body * 0.40 + (turb - 0.5) * 0.95 * (0.5 + 0.5 * cool);
    heat = clamp(heat, 0.0, 1.6);

    vec3 cEdge  = vec3(0.42, 0.06, 0.01);
    vec3 cOr    = vec3(1.00, 0.42, 0.08);
    vec3 cGold  = vec3(1.00, 0.80, 0.30);
    vec3 cWhite = vec3(1.00, 0.97, 0.88);
    vec3 col = mix(cEdge, cOr, smoothstep(0.08, 0.40, heat));
    col = mix(col, cGold, smoothstep(0.38, 0.75, heat));
    col = mix(col, cWhite, smoothstep(0.78, 1.15, heat));

    // soot pockets appear as the fireball cools
    col *= 1.0 - 0.55 * cool * smoothstep(0.45, 0.10, turb);
    float ballA = clamp(body * (0.25 + 0.75 * smoothstep(0.05, 0.45, heat)) * 1.1, 0.0, 1.0);

    // wide bloom halo: pink-orange, smooth falloff to the quad edge
    float halo = pow(clamp(1.0 - r, 0.0, 1.0), 2.4) * (0.28 - 0.14 * cool);
    vec3 haloCol = mix(vec3(1.00, 0.55, 0.28), vec3(1.00, 0.78, 0.45), pow(clamp(1.0 - r, 0.0, 1.0), 3.0));

    // premultiplied output (blend: one, 1-srcalpha): alpha = coverage, rgb may exceed it = extra emission,
    // so the sky/ground behind gets tinted warm instead of just washing out to white
    float edge = 1.0 - smoothstep(0.82, 1.0, r);
    float a = clamp(ballA * 0.92 + halo, 0.0, 1.0) * edge;
    vec3 rgb = col * ballA * 0.92 + haloCol * halo;
    rgb += cWhite * pow(core, 1.8) * (1.1 - 0.5 * cool);                 // blown-out white centre
    rgb *= edge;
    fragColor = vec4(rgb * inten * al, a * al);
}
