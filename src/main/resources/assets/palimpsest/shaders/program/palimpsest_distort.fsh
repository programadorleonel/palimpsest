#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float ShockStrength;
uniform float BloomStrength;
uniform float PulseTime;

in vec2 texCoord;
out vec4 fragColor;

vec3 brightPass(vec3 c) {
    float lum = dot(c, vec3(0.2126, 0.7152, 0.0722));
    return c * smoothstep(0.76, 1.0, lum);
}

void main() {
    vec2 center = vec2(0.5, 0.5);
    vec2 toCenter = texCoord - center;
    float dist = length(toCenter);

    // 1. Gravitational Heat Distortion Shockwave + Chromatic Edge Split
    float wave = sin(dist * 34.0 - PulseTime * 7.5) * exp(-dist * 2.6);
    vec2 distortOffset = normalize(toCenter + vec2(0.0001)) * wave * ShockStrength * 0.018;
    vec2 uv = clamp(texCoord + distortOffset, vec2(0.001), vec2(0.999));

    float ca = ShockStrength * 0.0055 * dist;
    float r = texture(DiffuseSampler, clamp(uv + vec2(ca, 0.0), vec2(0.001), vec2(0.999))).r;
    float g = texture(DiffuseSampler, uv).g;
    float b = texture(DiffuseSampler, clamp(uv - vec2(ca, 0.0), vec2(0.001), vec2(0.999))).b;
    vec3 baseCol = vec3(r, g, b);

    // 2. Crisp Bright-Pass Bloom around GBE plasma cores, lasers, and Safeguard visors
    vec2 px = 2.5 / max(OutSize, vec2(1.0));
    vec3 bloom = vec3(0.0);
    bloom += brightPass(texture(DiffuseSampler, uv + vec2(px.x, 0.0)).rgb);
    bloom += brightPass(texture(DiffuseSampler, uv - vec2(px.x, 0.0)).rgb);
    bloom += brightPass(texture(DiffuseSampler, uv + vec2(0.0, px.y)).rgb);
    bloom += brightPass(texture(DiffuseSampler, uv - vec2(0.0, px.y)).rgb);
    bloom += brightPass(texture(DiffuseSampler, uv + vec2(px.x, px.y)).rgb) * 0.7;
    bloom += brightPass(texture(DiffuseSampler, uv - vec2(px.x, px.y)).rgb) * 0.7;
    bloom *= 0.22 * BloomStrength;

    fragColor = vec4(baseCol + bloom, 1.0);
}
