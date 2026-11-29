#version 330
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 dir;
out vec4 fragColor;
void main() {
    vec3 d = normalize(dir);
    float t = ModelOffset.x; // Game time in ticks (from Java code)
    float sunHeight = sin(t * 0.01);
    vec3 horizon = vec3(0.8, 0.4, 0.2);
    vec3 zenith = vec3(0.1, 0.2, 0.6);
    vec3 col = mix(horizon, zenith, smoothstep(-0.1, 0.8, d.y + sunHeight * 0.2));
    fragColor = vec4(col, 1.0) * ColorModulator;
}