#version 130
// OpenGL's head for motion_blur.glsl: this file, then "#define PASS_<name>", then that file, then motion_blur_gl_main.glsl.
uniform vec4 uValues[17];
#define uBefore0 uValues[0]
#define uBefore1 uValues[1]
#define uBefore2 uValues[2]
#define uBefore3 uValues[3]
#define uStill0 uValues[4]
#define uStill1 uValues[5]
#define uStill2 uValues[6]
#define uStill3 uValues[7]
#define uNdc uValues[8]
#define uShutter uValues[9]
#define uCentre uValues[10]
#define uArea uValues[11]
#define uTile uValues[12]
#define uTexel uValues[13]
#define uMixA uValues[14]
#define uMixB uValues[15]
#define uMixC uValues[16]
#define uHeld 0.0
#define MB_BRANCH
uniform sampler2D uPicture;  // the picture, what pass 1 made of it, or the open sum; linear, clamped
uniform sampler2D uDepth;
uniform sampler2D uTiles;    // 1 - depth
uniform sampler2D uKept[6];

float mbDepth(ivec2 p) { return texelFetch(uDepth, p, 0).r; }
vec4 mbDepths(ivec2 p) { return vec4(mbDepth(p), mbDepth(p + ivec2(1, 0)), mbDepth(p + ivec2(0, 1)), mbDepth(p + ivec2(1, 1))); }
vec3 mbPicture(vec2 p) { return textureLod(uPicture, p * uTexel.xy, 0.0).rgb; }
vec4 mbHalf(vec2 p) { return textureLod(uPicture, p * uTexel.xy, 0.0); }
vec2 mbTile(ivec2 t) { return 1.0 - texelFetch(uTiles, t, 0).rg; }
vec2 mbReach(ivec2 t) { return mbTile(t); }
vec3 mfPicture(ivec2 p) { return texelFetch(uPicture, p, 0).rgb; }
vec3 mfOpen(ivec2 p) { return texelFetch(uPicture, p, 0).rgb; }
vec3 mfKept(int i, ivec2 p) {
    return i == 0 ? texelFetch(uKept[0], p, 0).rgb : i == 1 ? texelFetch(uKept[1], p, 0).rgb : i == 2 ? texelFetch(uKept[2], p, 0).rgb
        : i == 3 ? texelFetch(uKept[3], p, 0).rgb : i == 4 ? texelFetch(uKept[4], p, 0).rgb : texelFetch(uKept[5], p, 0).rgb;
}
