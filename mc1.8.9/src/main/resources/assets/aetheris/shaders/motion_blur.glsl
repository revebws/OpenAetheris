// Motion blur of one picture from its depth and the camera's motion: the maths both renderers share
// (docs/design/motion-blur.md). OpenGL puts it behind a GLSL head (MotionBlurGl), DirectX behind native/arc/src/motion.hlsl,
// which spells vec2 as float2 and so on. Pixel positions count from the target's first row, whichever end that is.
//
// The head gives:
//   vec4 uBefore0..3   columns: normalised device position now -> clip position one span earlier
//   vec4 uStill0..3    columns: normalised device position now -> a box around what moves with the camera; inside it all
//                      of |x|, |y|, |z| are at most w (uStill3.w = 0: nothing does)
//   vec4 uNdc          pixel position * xy + zw = normalised device position
//   vec4 uShutter      begin and end of the shutter in spans (0 = now, 1 = one span earlier), longest motion in the whole
//                      span in pixels, samples per pass
//   vec4 uCentre       the point that stays sharp and its radius in pixels, 1 / the width of the edge around it (0: none)
//   float uHeld        a depth nearer than this is the held item's, which moves with the camera (0: none)
//   vec4 uArea         first and last pixel centre of the picture in the texture
//   vec4 uTile         edge of a tile in pixels, tiles to look at around one (0: the way is the same at every depth, and
//                      neither the tiles nor the depth are there), last tile's number
//   vec4 uTexel        1 / the texture's size, pixels per normalised device unit
//   float mbDepth(ivec2 p)     depth buffer value
//   vec4 mbDepths(ivec2 p)     those of the four pixels p to p + 1
//   vec3 mbPicture(vec2 p)     the sharp picture at a pixel position, bilinear
//   vec4 mbHalf(vec2 p)        what mbGather wrote, bilinear
//   vec2 mbTile(ivec2 t)       what mbReduce wrote
//   vec2 mbReach(ivec2 t)      what mbSpread wrote
//   MB_BRANCH                  before an if that is worth a jump on the GPU
// and for the mean of drawn pictures, further down:
//   vec4 uMixC                 how much of the mean is shown over the picture, 0, 0, 0
//   vec4 uMixA, uMixB          weights of the kept means 0..3; of 4 and 5, of the open one, 1 / the pictures in the open one
//   vec3 mfPicture(ivec2 p), mfOpen(ivec2 p), mfKept(int i, ivec2 p)   the picture, the open sum, a kept mean at a pixel

// How far what is seen at pixel p with depth d has moved in one span, in pixels.
vec2 mbMotion(vec2 p, float d) {
    vec2 n = p * uNdc.xy + uNdc.zw;
    float z = d * 2.0 - 1.0;
    vec3 before = (uBefore0.xyw * n.x + uBefore1.xyw * n.y + uBefore3.xyw) + uBefore2.xyw * z; // the first part once per pixel
    vec2 v = (n - before.xy / max(before.z, 1.0e-4)) * uTexel.zw;
    v *= min(1.0, uShutter.z * inversesqrt(max(dot(v, v), 1.0e-8)));
    MB_BRANCH if (uStill3.w != 0.0) {
        vec4 b = (uStill0 * n.x + uStill1 * n.y + uStill3) + uStill2 * z;
        vec3 a = abs(b.xyz);
        v = max(a.x, max(a.y, a.z)) < b.w ? vec2(0.0, 0.0) : v;
    }
    return d < uHeld ? vec2(0.0, 0.0) : v;
}

// The part of the shutter that applies at a pixel: less around a sharp centre.
float mbOpen(vec2 p) {
    float t = 1.0;
    MB_BRANCH if (uCentre.w > 0.0) {
        t = clamp((length(p - uCentre.xy) - uCentre.z) * uCentre.w, 0.0, 1.0);
        t = t * t * (3.0 - 2.0 * t);
    }
    return t;
}

// Whether two ways differ by less than so many pixels in the shutter, or by less than a twentieth of the smear.
bool mbNear(vec2 a, vec2 b, float pixels) {
    float span = uShutter.y - uShutter.x;
    vec2 d = (a - b) * span;
    vec2 smear = a * (span * 0.05);
    return dot(d, d) < max(pixels * pixels, dot(smear, smear));
}

// Tiles, step 1: the farthest and nearest depth in a tile. One texel of two is read, in a checkerboard of 2 x 2 blocks. There
// are few tiles, so what takes time is waiting for a read: four blocks are on their way at once.
vec2 mbReduce(ivec2 tile) {
    int edge = int(uTile.x);
    ivec2 first = ivec2(uArea.xy) + tile * edge;
    ivec2 last = min(first + edge, ivec2(uArea.zw) + 1) - 2;
    vec4 most = vec4(0.0, 0.0, 0.0, 0.0);
    vec4 least = vec4(1.0, 1.0, 1.0, 1.0);
    for (int y = 0; y < edge; y += 4) {
        for (int x = 0; x < edge; x += 8) {
            ivec2 p = first + ivec2(x, y);
            vec4 a = mbDepths(min(p, last));
            vec4 b = mbDepths(min(p + ivec2(4, 0), last));
            vec4 c = mbDepths(min(p + ivec2(2, 2), last));
            vec4 d = mbDepths(min(p + ivec2(6, 2), last));
            most = max(most, max(max(a, b), max(c, d)));
            least = min(least, min(min(a, b), min(c, d)));
        }
    }
    return vec2(max(max(most.x, most.y), max(most.z, most.w)), min(min(least.x, least.y), min(least.z, least.w)));
}

// Step 2: the same over everything that the shutter can carry into the tile. A farthest depth of -1: the nearest and the
// farthest move alike everywhere in the tile (seen at its corners; the way at one depth bends very little over a tile).
vec2 mbSpread(ivec2 tile) {
    int around = int(uTile.y);
    vec2 r = mbTile(tile);
    float shutter = max(abs(uShutter.x), abs(uShutter.y));
    for (int y = -around; y <= around; y++) {
        for (int x = -around; x <= around; x++) {
            ivec2 t = clamp(tile + ivec2(x, y), ivec2(0, 0), ivec2(uTile.zw));
            vec2 d = mbTile(t);
            vec2 centre = uArea.xy + (vec2(t) + 0.5) * uTile.x;
            vec2 way = abs(mbMotion(centre, d.y)) * shutter;
            vec2 gap = (abs(vec2(t - tile)) - 1.0) * uTile.x - way;
            r.y = min(r.y, max(gap.x, gap.y) < 1.0 ? d.y : 1.0);
            r.x = max(r.x, max(abs(x), abs(y)) <= 1 ? d.x : 0.0);
        }
    }
    vec2 a = uArea.xy - 0.5 + vec2(tile) * uTile.x;
    vec2 b = a + uTile.x;
    bool alike = uStill3.w == 0.0 && mbNear(mbMotion(a, r.x), mbMotion(a, r.y), 0.9)
        && mbNear(mbMotion(b, r.x), mbMotion(b, r.y), 0.9)
        && mbNear(mbMotion(vec2(a.x, b.y), r.x), mbMotion(vec2(a.x, b.y), r.y), 0.9)
        && mbNear(mbMotion(vec2(b.x, a.y), r.x), mbMotion(vec2(b.x, a.y), r.y), 0.9);
    return vec2(alike ? -1.0 : r.x, r.y);
}

// How the pixel p moves, and the nearest thing that may come over it. True: what is around it moves alike, and the pixel's
// own way is enough.
bool mbAlike(vec2 p, out vec2 own, out vec2 nearest) {
    bool alike = true;
    nearest = vec2(0.0, 0.0);
    MB_BRANCH if (uTile.y == 0.0) {
        own = mbMotion(p, 1.0);
    } else {
        own = mbMotion(p, mbDepth(ivec2(p)));
        vec2 around = mbReach(ivec2((p - uArea.xy) / uTile.x));
        MB_BRANCH if (around.x >= 0.0) {
            nearest = mbMotion(p, around.y);
            alike = mbNear(nearest, mbMotion(p, around.x), 1.0);
        }
    }
    return alike;
}

// Pass 1 at pixel p: the average of the picture at N moments of the shutter. rgb: square root of the light; a: the part of
// the moments that saw something moving otherwise than what is at p now.
//
// At a moment s the pixel sees the point that is now at y with y - s * motion(y) = p. Two guesses find it: from the
// nearest depth around, whose place is looked up, and from the depth found there. Where neither fits, the place was hidden
// behind something that is still in front now: what stands beside it is taken.
vec4 mbGather(vec2 p) {
    vec2 v;
    vec2 nearest;
    bool alike = mbAlike(p, v, nearest);
    float open = mbOpen(p);
    float begin = uShutter.x * open;
    float span = (uShutter.y - uShutter.x) * open;
    int n = int(uShutter.w);
    vec3 light = vec3(0.0, 0.0, 0.0);
    float other = 0.0;
    MB_BRANCH if (alike) {
        if (length(v) * span < 0.5) n = 1;
        float gap = span / float(n);
        for (int i = 0; i < n; i++) {
            vec3 c = mbPicture(clamp(p + v * (begin + gap * (float(i) + 0.5)), uArea.xy, uArea.zw));
            light += c * c;
        }
    } else {
        float gap = span / float(n);
        for (int i = 0; i < n; i++) {
            float s = begin + gap * (float(i) + 0.5);
            vec2 y = clamp(p + nearest * s, uArea.xy, uArea.zw);
            vec2 w = mbMotion(y, mbDepth(ivec2(y)));
            vec2 off = (w - nearest) * s;
            MB_BRANCH if (dot(off, off) >= 1.0) {
                vec2 y1 = clamp(p + w * s, uArea.xy, uArea.zw);
                vec2 v1 = mbMotion(y1, mbDepth(ivec2(y1)));
                off = (v1 - w) * s;
                if (dot(off, off) < 1.0) {
                    y = y1;
                    w = v1;
                }
            }
            vec3 c = mbPicture(y);
            light += c * c;
            off = (w - v) * span;
            other += dot(off, off) > 1.0 ? 1.0 : 0.0;
        }
    }
    return vec4(sqrt(light / float(n)), other / float(n));
}

// Pass 2: the steps between the moments of pass 1, N moments again over one of them. Where pass 1 saw something else move
// through, the steps are as long as its way.
vec3 mbFinish(vec2 p) {
    vec2 v;
    vec2 nearest;
    bool alike = mbAlike(p, v, nearest);
    float span = (uShutter.y - uShutter.x) * mbOpen(p) / uShutter.w;
    int n = int(uShutter.w);
    vec3 light = vec3(0.0, 0.0, 0.0);
    float other = 0.0;
    MB_BRANCH if (!alike) {
        for (int i = 0; i < n; i++) {
            float s = span * ((float(i) + 0.5) / float(n) - 0.5);
            vec4 c = mbHalf(clamp(p + nearest * s, uArea.xy, uArea.zw));
            light += c.rgb * c.rgb;
            other += c.a;
        }
    }
    MB_BRANCH if (other <= 0.0) {
        light = vec3(0.0, 0.0, 0.0);
        if (length(v) * span * uShutter.w < 0.5) n = 1;
        for (int i = 0; i < n; i++) {
            float s = span * ((float(i) + 0.5) / float(n) - 0.5);
            vec3 c = mbHalf(clamp(p + v * s, uArea.xy, uArea.zw)).rgb;
            light += c * c;
        }
    }
    return sqrt(light / float(n));
}

// ---- the mean of the pictures drawn in the last moments ----
//
// The sum of the light of all pictures since the last kept mean stays open; then it becomes the next of six kept means. What
// is shown weighs the kept ones and the open one by their age, so every picture that was drawn counts and none stands alone.

vec3 mfAdd(ivec2 p) {
    vec3 c = mfPicture(p);
    return c * c;
}

vec3 mfKeep(ivec2 p) { return sqrt(mfOpen(p) * uMixB.w); }

// rgb: the mean; a: how much of it to show there.
vec4 mfShow(ivec2 p) {
    vec3 light = mfOpen(p) * (uMixB.w * uMixB.z);
    vec3 k0 = mfKept(0, p);
    vec3 k1 = mfKept(1, p);
    vec3 k2 = mfKept(2, p);
    vec3 k3 = mfKept(3, p);
    vec3 k4 = mfKept(4, p);
    vec3 k5 = mfKept(5, p);
    light += k0 * k0 * uMixA.x + k1 * k1 * uMixA.y + k2 * k2 * uMixA.z + k3 * k3 * uMixA.w + k4 * k4 * uMixB.x + k5 * k5 * uMixB.y;
    return vec4(sqrt(light), uMixC.x * mbOpen(vec2(p) + 0.5));
}
