#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;

in vec2 texCoord;
out vec4 fragColor;

// ---- tweakables ------------------------------------------------------------
const float BODY_MIN   = 0.30;  // body fill brightness (dark side)
const float BODY_RANGE = 0.45;  // how much the body's own shading adds on top
const float GLOW       = 0.40;  // strength of the soft outer glow (0 = no glow)
// -----------------------------------------------------------------------------

// The mod paints every living entity with an additive magenta layer (r and b get saturated,
// g keeps the entity's own green channel). The layer is depth-tested, so walls hide it.
float isHot(vec2 uv) {
    vec3 s = texture(DiffuseSampler, uv).rgb;
    return (s.r > 0.97 && s.b > 0.97 && s.g < 0.93) ? 1.0 : 0.0;
}

float ring(vec2 uv, float radius, vec2 px) {
    float hit = 0.0;
    for (int i = 0; i < 8; i++) {
        float a = float(i) * 0.785398;
        hit = max(hit, isHot(uv + vec2(cos(a), sin(a)) * radius * px));
    }
    return hit;
}

void main() {
    vec2 px = 1.0 / InSize;
    float sc = max(InSize.y / 540.0, 1.0);
    vec3 c = texture(DiffuseSampler, texCoord).rgb;

    // grey world, lifted a little so it stays readable at night
    float lum = dot(c, vec3(0.299, 0.587, 0.114));
    float g = clamp(pow(lum, 0.62) * 1.12 + 0.03, 0.0, 1.0);
    g = (g * g * (3.0 - 2.0 * g) * 0.55 + g * 0.45) * 0.72;

    // body mask, closed by one pixel so bright spots of the entity do not leave holes
    vec2 r = px * sc;
    float hot = isHot(texCoord);
    float body = max(max(hot, isHot(texCoord + vec2(r.x, 0.0))),
                     max(isHot(texCoord - vec2(r.x, 0.0)),
                         max(isHot(texCoord + vec2(0.0, r.y)), isHot(texCoord - vec2(0.0, r.y)))));

    float v;
    if (body > 0.5) {
        float shade = hot > 0.5 ? c.g : 0.9;
        v = BODY_MIN + BODY_RANGE * shade;
    } else {
        // white outline around the silhouette plus a soft glow just outside it
        float edge = max(ring(texCoord, 1.0 * sc, px), ring(texCoord, 2.0 * sc, px));
        float glow = ring(texCoord, 3.5 * sc, px) * GLOW;
        v = mix(g, 1.0, max(edge, glow));
    }

    vec2 d = texCoord - 0.5;
    v *= 1.0 - dot(d, d) * 0.6;
    fragColor = vec4(vec3(v), 1.0);
}
