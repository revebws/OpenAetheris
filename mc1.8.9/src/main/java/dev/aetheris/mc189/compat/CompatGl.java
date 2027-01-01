package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.arc.JitGate;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;

public final class CompatGl {
   static final int D_RASTER = 1;
   static final int D_FOG = 2;
   static final int D_LIGHTS = 4;
   static final int D_CURRENT = 8;
   static final int D_TEXTURES = 16;
   static final int D_VIEW = 32;
   static final int D_PROJECTION = 64;
   static final int D_MODELVIEW = 128;
   static final int D_TEXMAT0 = 256;
   static final int D_TEXMAT1 = 512;
   static final int D_ALL = 1023;
   static int dirty = 1023;
   static int caps = 3932164;
   static int blendSrcRgb = 1;
   static int blendDstRgb = 0;
   static int blendSrcAlpha = 1;
   static int blendDstAlpha = 0;
   static int blendEquation = 32774;
   static int depthFunc = 513;
   static int cullFace = 1029;
   static int alphaFunc = 519;
   static float alphaRef;
   static float polygonFactor;
   static float polygonUnits;
   static int logicOp = 5379;
   static float lineWidth = 1.0F;
   static int exotic;
   static final int X_STENCIL = 1;
   static final int X_CLIP = 2;
   static final int X_STIPPLE = 4;
   static final int X_POLY_SMOOTH = 8;
   static final int X_OTHER_LIGHTS = 16;
   static final int X_OTHER = 32;
   static final int X_LINE_SMOOTH = 64;
   private static int otherLights;
   static int tex2dHigh;
   static int texOtherTargets;
   static int texGen;
   static final int[] texEnvMode = new int[]{8448, 8448, 8448, 8448};
   static int envOdd;
   static int colorMaterialMode = 5634;
   static int fogMode = 2048;
   static float fogStart;
   static float fogEnd = 1.0F;
   static float fogDensity = 1.0F;
   static final float[] fogColor = new float[4];
   static final float[][] light = new float[][]{
      {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F}, {0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F}
   };
   static final float[] sceneAmbient = new float[]{0.2F, 0.2F, 0.2F, 1.0F};
   static final float[] color = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   static final float[] normal = new float[]{0.0F, 0.0F, 1.0F};
   static final float[] texCoord0 = new float[2];
   static final float[] texCoord1 = new float[2];
   static int unknownCurrent;
   static final int U_COLOR = 1;
   static final int U_NORMAL = 2;
   static final int U_TEX0 = 4;
   static final int U_TEX1 = 8;
   static int activeUnit;
   static final int[] bound = new int[4];
   static final int[] viewport = new int[4];
   static final int[] scissor = new int[4];
   static int program;
   static int arrayBuffer;
   static final int MV = 0;
   static final int PROJ = 1;
   static final int TEX0 = 2;
   static final int TEX1 = 3;
   private static final int[] DEPTH = new int[]{32, 4, 4, 4};
   private static final float[][] stacks = new float[][]{new float[512], new float[64], new float[64], new float[64]};
   private static final int[] top = new int[4];
   static int brokenStacks;
   static int matrixMode = 5888;
   private static final int[] DIRTY_OF_STACK;
   static int compilingList;
   static boolean compileOnly;
   static boolean replaying;
   public static boolean glOff;
   static final float[] clearColor;
   static float clearDepth;
   static final int[][] combiner;
   static final float[][] envColor;
   private static final boolean OVERLAY;
   private static float calledR;
   private static float calledG;
   private static float calledB;
   private static float calledA;
   static final int MISC_WORDS = 17;
   static final int MISC_UNKNOWN = 16;
   private static final double[] R;
   private static final int MAX_ATTRIB = 16;
   private static final CompatGl.Snapshot[] attribStack;
   private static final int[] attribMask;
   private static int attribDepth;
   private static final int ENABLE_CAPS = 229371;
   private static final int T0_SHIFT;
   private static final int T1_SHIFT;
   private static final int LIGHTING_SHIFT;
   private static final int COLOR_MATERIAL_SHIFT;
   private static final int A_COLOR_SHIFT;
   private static final int A_NORMAL_SHIFT;
   private static final int A_UV_SHIFT;
   private static final int A_LMAP_SHIFT;
   private static int unsupportedCalls;
   static int driverFlags;

   private CompatGl() {
   }

   static float[] matrix(int stack) {
      return stacks[stack];
   }

   static int matrixOffset(int stack) {
      return top[stack] * 16;
   }

   static int stackDepth(int stack) {
      return top[stack] + 1;
   }

   private static boolean compiled(Runnable op) {
      CompatLists.log(op, false);
      return compileOnly;
   }

   private static boolean compiledCurrent(Runnable op) {
      CompatLists.log(op, true);
      return compileOnly;
   }

   private static Runnable fogvOp(int pname, float[] v) {
      return () -> fogv(pname, v);
   }

   private static Runnable lightvOp(int lightEnum, int pname, float[] v) {
      return () -> lightv(lightEnum, pname, v);
   }

   private static Runnable lightModelvOp(int pname, float[] v) {
      return () -> lightModelv(pname, v);
   }

   private static Runnable loadMatrixOp(float[] v) {
      return () -> loadMatrix(v);
   }

   private static Runnable multMatrixOp(double[] v) {
      return () -> multMatrix(v);
   }

   private static boolean compiling() {
      return compilingList != 0 && !replaying;
   }

   public static void clearColor(float r, float g, float b, float a) {
      if (!compiling() || !compiled(() -> clearColor(r, g, b, a))) {
         clearColor[0] = GlLimits.unit(r);
         clearColor[1] = GlLimits.unit(g);
         clearColor[2] = GlLimits.unit(b);
         clearColor[3] = GlLimits.unit(a);
      }
   }

   public static void clearDepth(double d) {
      if (!compiling() || !compiled(() -> clearDepth(d))) {
         clearDepth = GlLimits.unit((float)d);
      }
   }

   public static boolean getFloat(int pname, FloatBuffer out) {
      int p = out.position();
      int s;
      switch (pname) {
         case 2816:
         case 2918:
         case 3106:
            float[] v = pname == 2918 ? fogColor : (pname == 3106 ? clearColor : color);

            for (int i = 0; i < 4; i++) {
               out.put(p + i, v[i]);
            }

            return true;
         case 2978:
         case 3088:
            int[] v_196 = pname == 2978 ? viewport : scissor;

            for (int i = 0; i < 4; i++) {
               out.put(p + i, v_196[i]);
            }

            return true;
         case 2982:
            s = 0;
            break;
         case 2983:
            s = 1;
            break;
         case 2984:
            s = activeUnit == 0 ? 2 : (activeUnit == 1 ? 3 : -1);
            break;
         default:
            return false;
      }

      if (s >= 0 && (brokenStacks & 1 << s) == 0) {
         float[] m = stacks[s];
         int o = top[s] * 16;

         for (int i = 0; i < 16; i++) {
            out.put(p + i, m[o + i]);
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean getInteger(int pname, IntBuffer out) {
      int p = out.position();
      switch (pname) {
         case 2976:
            out.put(p, matrixMode);
            return true;
         case 2978:
         case 3088:
            int[] v = pname == 2978 ? viewport : scissor;

            for (int i = 0; i < 4; i++) {
               out.put(p + i, v[i]);
            }

            return true;
         case 2979:
         case 2980:
         case 2981:
            int s = pname == 2979 ? 0 : (pname == 2980 ? 1 : (activeUnit == 0 ? 2 : 3));
            out.put(p, top[s] + 1);
            return true;
         case 32873:
            out.put(p, activeUnit < 4 ? bound[activeUnit] : 0);
            return true;
         case 34016:
            out.put(p, 33984 + activeUnit);
            return true;
         case 35725:
            out.put(p, program);
            return true;
         default:
            return false;
      }
   }

   static String dropReason(int attribs) {
      if (program != 0) {
         return "GLSL program";
      } else if (brokenStacks != 0) {
         return "matrix stack overflow";
      } else if ((tex2dHigh != 0 || texOtherTargets != 0) && !overlay()) {
         return "texture unit 2+ or non-2D texture";
      } else {
         int units = ((caps & 1024) != 0 ? 1 : 0) | ((caps & 2048) != 0 ? 2 : 0);
         return ((units & 1) == 0 || (texGen & 15) == 0) && ((units & 2) == 0 || (texGen & 240) == 0) ? null : "texture coordinate generation";
      }
   }

   public static boolean lighting() {
      return (caps & 64) != 0;
   }

   public static boolean depthTest() {
      return (caps & 2) != 0;
   }

   public static boolean anyTestOrBlend() {
      return (caps & 19) != 0;
   }

   public static void enable(int cap, boolean on) {
      if (!compiling() || !compiled(() -> enable(cap, on))) {
         int bit;
         switch (cap) {
            case 2848:
               setExotic(64, on);
               return;
            case 2852:
            case 2882:
               setExotic(4, on);
               return;
            case 2881:
               setExotic(8, on);
               return;
            case 2884:
               bit = 8;
               break;
            case 2896:
               bit = 64;
               break;
            case 2903:
               bit = 512;
               break;
            case 2912:
               bit = 32;
               break;
            case 2929:
               bit = 2;
               break;
            case 2960:
               setExotic(1, on);
               return;
            case 2977:
               bit = 65536;
               break;
            case 3008:
               bit = 16;
               break;
            case 3042:
               bit = 1;
               break;
            case 3058:
               bit = 16384;
               break;
            case 3089:
               bit = 8192;
               break;
            case 3168:
            case 3169:
            case 3170:
            case 3171:
               if (activeUnit < 4) {
                  int b = 1 << activeUnit * 4 + cap - 3168;
                  texGen = on ? texGen | b : texGen & ~b;
               }

               return;
            case 3552:
            case 32879:
            case 34067:
               if (activeUnit < 4) {
                  texOtherTargets = on ? texOtherTargets | 1 << activeUnit : texOtherTargets & ~(1 << activeUnit);
               }

               return;
            case 3553:
               if (activeUnit >= 2) {
                  if (activeUnit < 4) {
                     tex2dHigh = on ? tex2dHigh | 1 << activeUnit : tex2dHigh & ~(1 << activeUnit);
                  }

                  return;
               }

               bit = activeUnit == 0 ? 1024 : 2048;
               break;
            case 16384:
               bit = 128;
               break;
            case 16385:
               bit = 256;
               break;
            case 32823:
               bit = 4096;
               break;
            case 32826:
               bit = 131072;
               break;
            default:
               if (cap >= 12288 && cap <= 12293) {
                  setExotic(2, on);
               } else if (cap >= 16386 && cap <= 16391) {
                  int b = 1 << cap - 16386;
                  otherLights = on ? otherLights | b : otherLights & ~b;
                  setExotic(16, otherLights != 0);
               }

               return;
         }

         int next = on ? caps | bit : caps & ~bit;
         if (next != caps) {
            caps = next;
            dirty |= 1;
         }
      }
   }

   private static void setExotic(int bit, boolean on) {
      exotic = on ? exotic | bit : exotic & ~bit;
   }

   public static void blendFunc(int src, int dst) {
      blendFuncSeparate(src, dst, src, dst);
   }

   public static void blendFuncSeparate(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha) {
      if (!compiling() || !compiled(() -> blendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha))) {
         if (srcRgb != blendSrcRgb || dstRgb != blendDstRgb || srcAlpha != blendSrcAlpha || dstAlpha != blendDstAlpha) {
            blendSrcRgb = srcRgb;
            blendDstRgb = dstRgb;
            blendSrcAlpha = srcAlpha;
            blendDstAlpha = dstAlpha;
            dirty |= 1;
         }
      }
   }

   public static int blendAlpha() {
      return blendSrcAlpha << 16 | blendDstAlpha;
   }

   public static void blendAlpha(int factors) {
      blendFuncSeparate(blendSrcRgb, blendDstRgb, factors >>> 16, factors & 65535);
   }

   public static void matrices(float[] out) {
      for (int s = 0; s < 4; s++) {
         System.arraycopy(stacks[s], top[s] * 16, out, s * 16, 16);
      }
   }

   public static float color(int i) {
      return color[i];
   }

   public static int bound2d(int unit) {
      return bound[unit];
   }

   public static void blendEquation(int mode) {
      if (!compiling() || !compiled(() -> blendEquation(mode))) {
         if (mode != blendEquation) {
            blendEquation = mode;
            dirty |= 1;
         }
      }
   }

   public static void alphaFunc(int func, float ref) {
      if (!compiling() || !compiled(() -> alphaFunc(func, ref))) {
         if (func != alphaFunc || ref != alphaRef) {
            alphaFunc = func;
            alphaRef = GlLimits.unit(ref);
            dirty |= 1;
         }
      }
   }

   public static boolean matrix(boolean projection, float[] out) {
      int s = projection ? 1 : 0;
      if ((brokenStacks & 1 << s) != 0) {
         return false;
      } else {
         System.arraycopy(stacks[s], top[s] * 16, out, 0, 16);
         return true;
      }
   }

   public static void viewportBox(int[] out) {
      System.arraycopy(viewport, 0, out, 0, 4);
   }

   public static void scissorBox(int[] out) {
      System.arraycopy(scissor, 0, out, 0, 4);
   }

   public static boolean scissorTest() {
      return (caps & 8192) != 0;
   }

   public static boolean flatShading() {
      return (caps & 32768) != 0;
   }

   public static boolean depthLequalWrite() {
      int both = 6;
      return (caps & both) == both && depthFunc == 515;
   }

   public static void depthFunc(int func) {
      if (!compiling() || !compiled(() -> depthFunc(func))) {
         if (func != depthFunc) {
            depthFunc = func;
            dirty |= 1;
         }
      }
   }

   public static void depthMask(boolean flag) {
      if (!compiling() || !compiled(() -> depthMask(flag))) {
         setCap(4, flag);
      }
   }

   public static void colorMask(boolean r, boolean g, boolean b, boolean a) {
      if (!compiling() || !compiled(() -> colorMask(r, g, b, a))) {
         setCap(262144, r);
         setCap(524288, g);
         setCap(1048576, b);
         setCap(2097152, a);
      }
   }

   public static void cullFace(int mode) {
      if (!compiling() || !compiled(() -> cullFace(mode))) {
         if (mode != cullFace) {
            cullFace = mode;
            dirty |= 1;
         }
      }
   }

   public static void polygonOffset(float factor, float units) {
      if (!compiling() || !compiled(() -> polygonOffset(factor, units))) {
         if (factor != polygonFactor || units != polygonUnits) {
            polygonFactor = factor;
            polygonUnits = units;
            dirty |= 1;
         }
      }
   }

   public static void logicOp(int op) {
      if (!compiling() || !compiled(() -> logicOp(op))) {
         if (op != logicOp) {
            logicOp = op;
            dirty |= 1;
         }
      }
   }

   public static float lineWidth() {
      return lineWidth;
   }

   public static void lineWidth(float w) {
      if (!compiling() || !compiled(() -> lineWidth(w))) {
         if (w != lineWidth && w > 0.0F) {
            lineWidth = w;
            dirty |= 1;
         }
      }
   }

   public static void shadeModel(int mode) {
      if (!compiling() || !compiled(() -> shadeModel(mode))) {
         setCap(32768, mode == 7424);
      }
   }

   private static void setCap(int bit, boolean on) {
      int next = on ? caps | bit : caps & ~bit;
      if (next != caps) {
         caps = next;
         dirty |= 1;
      }
   }

   public static void colorMaterial(int face, int mode) {
      if (!compiling() || !compiled(() -> colorMaterial(face, mode))) {
         colorMaterialMode = face == 1032 ? mode : -1;
      }
   }

   public static void texEnvi(int target, int pname, int value) {
      if (!compiling() || !compiled(() -> texEnvi(target, pname, value))) {
         if (target == 8960 && activeUnit < 4) {
            if (pname == 8704) {
               texEnvMode[activeUnit] = value;
               envChanged();
            } else {
               int k = combinerSlot(pname);
               if (k >= 0) {
                  if (activeUnit < 3) {
                     combiner[activeUnit][k] = value;
                     envChanged();
                  }
               } else if (pname != 8705) {
                  texEnvMode[activeUnit] = -1;
                  envChanged();
               }
            }
         } else {
            if (target == 34048 && value != 0) {
               setExotic(32, true);
            }
         }
      }
   }

   static void envChanged() {
      envOdd = (modulates(0) ? 0 : 1) | (modulates(1) ? 0 : 2);
   }

   public static void texEnvColor(int target, float r, float g, float b, float a) {
      if (!compiling() || !compiled(() -> texEnvColor(target, r, g, b, a))) {
         if (target == 8960 && activeUnit < 3) {
            float[] c = envColor[activeUnit];
            c[0] = GlLimits.unit(r);
            c[1] = GlLimits.unit(g);
            c[2] = GlLimits.unit(b);
            c[3] = GlLimits.unit(a);
         }
      }
   }

   static boolean overlay() {
      if (OVERLAY && glOff && tex2dHigh == 4 && texOtherTargets == 0 && (caps & 2048) != 0) {
         if ((caps & 1024) != 0) {
            int[] c = combiner[0];
            if (texEnvMode[0] != 34160
               || c[0] != 8448
               || c[1] != 7681
               || c[2] != 1
               || c[3] != 1
               || !combinesTextureAndPrevious(0, c[4], c[10], c[5], c[11], 768)
               || !isTexture(0, c[7])
               || c[13] != 770) {
               return false;
            }
         }

         int[] c = combiner[1];
         if (texEnvMode[1] == 34160
            && c[0] == 34165
            && c[1] == 7681
            && c[2] == 1
            && c[3] == 1
            && c[4] == 34166
            && c[5] == 34168
            && c[6] == 34166
            && c[10] == 768
            && c[11] == 768
            && c[12] == 770
            && c[7] == 34168
            && c[13] == 770) {
            c = combiner[2];
            return texEnvMode[2] == 34160
               && c[0] == 8448
               && c[1] == 7681
               && c[2] == 1
               && c[3] == 1
               && c[10] == 768
               && c[11] == 768
               && c[7] == 34168
               && c[13] == 770
               && (c[4] == 34168 && c[5] == 33985 || c[4] == 33985 && c[5] == 34168);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static int[] combinerDefaults() {
      return new int[]{8448, 8448, 1, 1, 5890, 34168, 34166, 5890, 34168, 34166, 768, 768, 770, 770, 770, 770};
   }

   private static int combinerSlot(int pname) {
      switch (pname) {
         case 3356:
            return 3;
         case 34161:
            return 0;
         case 34162:
            return 1;
         case 34163:
            return 2;
         case 34176:
         case 34177:
         case 34178:
            return 4 + pname - 34176;
         case 34184:
         case 34185:
         case 34186:
            return 7 + pname - 34184;
         case 34192:
         case 34193:
         case 34194:
            return 10 + pname - 34192;
         case 34200:
         case 34201:
         case 34202:
            return 13 + pname - 34200;
         default:
            return -1;
      }
   }

   static int combinerPname(int slot) {
      int[] p = new int[]{34161, 34162, 34163, 3356, 34176, 34177, 34178, 34184, 34185, 34186, 34192, 34193, 34194, 34200, 34201, 34202};
      return p[slot];
   }

   static boolean modulates(int unit) {
      int mode = texEnvMode[unit];
      if (mode == 8448) {
         return true;
      } else if (mode != 34160) {
         return false;
      } else {
         int[] c = combiner[unit];
         return c[0] == 8448
            && c[1] == 8448
            && c[2] == 1
            && c[3] == 1
            && combinesTextureAndPrevious(unit, c[4], c[10], c[5], c[11], 768)
            && combinesTextureAndPrevious(unit, c[7], c[13], c[8], c[14], 770);
      }
   }

   private static boolean combinesTextureAndPrevious(int unit, int s0, int op0, int s1, int op1, int op) {
      return op0 == op && op1 == op ? isTexture(unit, s0) && isPrevious(unit, s1) || isPrevious(unit, s0) && isTexture(unit, s1) : false;
   }

   private static boolean isTexture(int unit, int source) {
      return source == 5890 || source == 33984 + unit;
   }

   private static boolean isPrevious(int unit, int source) {
      return source == 34168 || unit == 0 && source == 34167;
   }

   public static void fogi(int pname, int value) {
      if (!compiling() || !compiled(() -> fogi(pname, value))) {
         if (pname == 2917) {
            if (value != fogMode) {
               fogMode = value;
               dirty |= 2;
            }
         } else if (pname == 34138) {
            setCap(4194304, value == 34139);
         } else if (pname == 33872) {
            setExotic(32, value != 33873);
         } else {
            fogf(pname, value);
         }
      }
   }

   public static void fogf(int pname, float value) {
      if (!compiling() || !compiled(() -> fogf(pname, value))) {
         switch (pname) {
            case 2914:
               if (value != fogDensity && value >= 0.0F) {
                  fogDensity = value;
                  dirty |= 2;
               }
               break;
            case 2915:
               if (value != fogStart) {
                  fogStart = value;
                  dirty |= 2;
               }
               break;
            case 2916:
               if (value != fogEnd) {
                  fogEnd = value;
                  dirty |= 2;
               }
               break;
            case 2917:
            case 33872:
            case 34138:
               fogi(pname, (int)value);
         }
      }
   }

   public static void fogv(int pname, float[] v) {
      if (!compiling() || !compiled(fogvOp(pname, (float[])v.clone()))) {
         if (pname == 2918) {
            for (int i = 0; i < 4; i++) {
               fogColor[i] = GlLimits.unit(v[i]);
            }

            dirty |= 2;
         } else {
            fogf(pname, v[0]);
         }
      }
   }

   public static void lightv(int lightEnum, int pname, float[] v) {
      if (!compiling() || !compiled(lightvOp(lightEnum, pname, (float[])v.clone()))) {
         int l = lightEnum - 16384;
         if (l >= 0 && l <= 1) {
            float[] d = light[l];
            switch (pname) {
               case 4608:
                  System.arraycopy(v, 0, d, 8, 4);
                  break;
               case 4609:
                  System.arraycopy(v, 0, d, 4, 4);
                  break;
               case 4610:
               case 4612:
                  return;
               case 4611:
                  float[] m = stacks[0];
                  int o = top[0] * 16;

                  for (int r = 0; r < 4; r++) {
                     d[r] = (float)((double)m[o + r] * v[0] + (double)m[o + 4 + r] * v[1] + (double)m[o + 8 + r] * v[2] + (double)m[o + 12 + r] * v[3]);
                  }
                  break;
               case 4613:
               default:
                  if (v[0] != 0.0F) {
                     setExotic(32, true);
                  }

                  return;
               case 4614:
                  if (v[0] != 180.0F) {
                     setExotic(32, true);
                  }

                  return;
               case 4615:
                  if (v[0] != 1.0F) {
                     setExotic(32, true);
                  }

                  return;
            }

            dirty |= 4;
         }
      }
   }

   public static void lightModelv(int pname, float[] v) {
      if (!compiling() || !compiled(lightModelvOp(pname, (float[])v.clone()))) {
         if (pname == 2899) {
            System.arraycopy(v, 0, sceneAmbient, 0, 4);
            dirty |= 4;
         } else if (pname == 2898 || pname == 2897) {
            if (v[0] != 0.0F) {
               setExotic(32, true);
            }
         } else if (pname == 33272 && v[0] != 33273.0F) {
            setExotic(32, true);
         }
      }
   }

   public static void color(float r, float g, float b, float a) {
      if (compiling()) {
         if (CompatLists.immediate()) {
            CompatLists.immColor(r, g, b, a);
            if (compileOnly) {
               return;
            }
         } else if (compiledCurrent(() -> color(r, g, b, a))) {
            return;
         }
      }

      unknownCurrent &= -2;
      if (!replaying) {
         calledR = r;
         calledG = g;
         calledB = b;
         calledA = a;
      }

      if (r != color[0] || g != color[1] || b != color[2] || a != color[3]) {
         color[0] = r;
         color[1] = g;
         color[2] = b;
         color[3] = a;
         dirty |= 8;
      }
   }

   public static void normal(float x, float y, float z) {
      if (compiling()) {
         if (CompatLists.immediate()) {
            CompatLists.immNormal(x, y, z);
            if (compileOnly) {
               return;
            }
         } else if (compiledCurrent(() -> normal(x, y, z))) {
            return;
         }
      }

      unknownCurrent &= -3;
      if (x != normal[0] || y != normal[1] || z != normal[2]) {
         normal[0] = x;
         normal[1] = y;
         normal[2] = z;
         dirty |= 8;
      }
   }

   public static void texCoord(int unit, float s, float t) {
      if (compiling()) {
         if (CompatLists.immediate()) {
            CompatLists.immTexCoord(unit, s, t);
            if (compileOnly) {
               return;
            }
         } else if (compiledCurrent(() -> texCoord(unit, s, t))) {
            return;
         }
      }

      float[] tc = unit == 0 ? texCoord0 : (unit == 1 ? texCoord1 : null);
      if (tc != null) {
         unknownCurrent &= unit == 0 ? -5 : -9;
         if (tc[0] != s || tc[1] != t) {
            tc[0] = s;
            tc[1] = t;
            dirty |= 8;
         }
      }
   }

   public static void colorReset() {
      calledR = Float.NaN;
   }

   static void calledColor(int[] w, int at) {
      w[at] = Float.floatToRawIntBits(calledR);
      w[at + 1] = Float.floatToRawIntBits(calledG);
      w[at + 2] = Float.floatToRawIntBits(calledB);
      w[at + 3] = Float.floatToRawIntBits(calledA);
   }

   static void miscWords(int[] w, int at) {
      w[at++] = program;
      w[at++] = exotic;
      w[at++] = tex2dHigh;
      w[at++] = texOtherTargets;
      w[at++] = texGen;
      w[at++] = envOdd;
      w[at++] = colorMaterialMode;
      w[at++] = brokenStacks;
      w[at++] = matrixMode;
      w[at++] = arrayBuffer;
      w[at++] = top[0] | top[1] << 8 | top[2] << 16 | top[3] << 24;

      for (int i = 0; i < 4; i++) {
         w[at++] = texEnvMode[i];
      }

      w[at++] = compilingList;
      w[at] = unknownCurrent;
   }

   static void leaveCurrent(int[] s, int[] e, int at, int unknown) {
      for (int i = 0; i < 4; i++) {
         color[i] = Float.intBitsToFloat(e[at + i]);
      }

      for (int i = 0; i < 3; i++) {
         if (s[at + 4 + i] != e[at + 4 + i]) {
            normal[i] = Float.intBitsToFloat(e[at + 4 + i]);
         }
      }

      for (int ix = 0; ix < 2; ix++) {
         if (s[at + 7 + ix] != e[at + 7 + ix]) {
            texCoord0[ix] = Float.intBitsToFloat(e[at + 7 + ix]);
         }

         if (s[at + 9 + ix] != e[at + 9 + ix]) {
            texCoord1[ix] = Float.intBitsToFloat(e[at + 9 + ix]);
         }
      }

      unknownCurrent = unknown;
      dirty |= 8;
   }

   static void leaveLights(int[] e, int at) {
      int k = at;

      for (int l = 0; l < 2; l++) {
         for (int i = 0; i < 12; i++) {
            light[l][i] = Float.intBitsToFloat(e[k++]);
         }
      }

      for (int i = 0; i < 4; i++) {
         sceneAmbient[i] = Float.intBitsToFloat(e[k++]);
      }

      dirty |= 4;
   }

   static void setCurrentFromVertex(int unknownMask, float[] c, float[] n, float[] t0, float[] t1) {
      if (c != null) {
         System.arraycopy(c, 0, color, 0, 4);
      }

      if (n != null) {
         System.arraycopy(n, 0, normal, 0, 3);
      }

      if (t0 != null) {
         System.arraycopy(t0, 0, texCoord0, 0, 2);
      }

      if (t1 != null) {
         System.arraycopy(t1, 0, texCoord1, 0, 2);
      }

      unknownCurrent = (unknownCurrent | unknownMask) & ~((c != null ? 1 : 0) | (n != null ? 2 : 0) | (t0 != null ? 4 : 0) | (t1 != null ? 8 : 0));
      dirty |= 8;
   }

   public static void activeTexture(int unitEnum) {
      if (!compiling() || !compiled(() -> activeTexture(unitEnum))) {
         int u = unitEnum - 33984;
         if (u != activeUnit) {
            activeUnit = u;
            dirty |= 16;
         }
      }
   }

   public static void bindTexture(int target, int name) {
      if (!compiling() || !compiled(() -> bindTexture(target, name))) {
         if (target == 3553 && activeUnit < 4 && bound[activeUnit] != name) {
            bound[activeUnit] = name;
            if (activeUnit < 2) {
               dirty |= 16;
            }
         }
      }
   }

   public static void deleteTexture(int name) {
      if (name != 0) {
         for (int u = 0; u < 4; u++) {
            if (bound[u] == name) {
               bound[u] = 0;
               dirty |= 16;
            }
         }
      }
   }

   public static void viewport(int x, int y, int w, int h) {
      if (!compiling() || !compiled(() -> viewport(x, y, w, h))) {
         if (viewport[0] != x || viewport[1] != y || viewport[2] != w || viewport[3] != h) {
            viewport[0] = x;
            viewport[1] = y;
            viewport[2] = w;
            viewport[3] = h;
            dirty |= 32;
         }
      }
   }

   public static void scissor(int x, int y, int w, int h) {
      if (!compiling() || !compiled(() -> scissor(x, y, w, h))) {
         if (scissor[0] != x || scissor[1] != y || scissor[2] != w || scissor[3] != h) {
            scissor[0] = x;
            scissor[1] = y;
            scissor[2] = w;
            scissor[3] = h;
            dirty |= 32;
         }
      }
   }

   public static void useProgram(int p) {
      program = p;
   }

   public static void bindBuffer(int target, int buffer) {
      if (target == 34962) {
         arrayBuffer = buffer;
      }
   }

   private static int stack() {
      switch (matrixMode) {
         case 5888:
            return 0;
         case 5889:
            return 1;
         case 5890:
            return activeUnit == 0 ? 2 : (activeUnit == 1 ? 3 : -1);
         default:
            return -1;
      }
   }

   public static void matrixMode(int mode) {
      if (!compiling() || !compiled(() -> matrixMode(mode))) {
         matrixMode = mode;
      }
   }

   private static void changed(int s) {
      dirty = dirty | DIRTY_OF_STACK[s];
   }

   public static void pushMatrix() {
      if (!compiling() || !compiled(CompatGl::pushMatrix)) {
         int s = stack();
         if (s >= 0) {
            if (top[s] + 1 >= DEPTH[s]) {
               outOfStack(s);
            } else {
               float[] m = stacks[s];
               System.arraycopy(m, top[s] * 16, m, (top[s] + 1) * 16, 16);
               top[s]++;
            }
         }
      }
   }

   public static void popMatrix() {
      if (!compiling() || !compiled(CompatGl::popMatrix)) {
         int s = stack();
         if (s >= 0) {
            if (top[s] == 0) {
               outOfStack(s);
            } else {
               top[s]--;
               changed(s);
            }
         }
      }
   }

   private static void outOfStack(int s) {
      if (!glOff) {
         brokenStacks |= 1 << s;
      }
   }

   public static void loadIdentity() {
      if (!compiling() || !compiled(CompatGl::loadIdentity)) {
         int s = stack();
         if (s >= 0) {
            identity(stacks[s], top[s] * 16);
            changed(s);
         }
      }
   }

   public static void loadMatrix(float[] v) {
      if (!compiling() || !compiled(loadMatrixOp((float[])v.clone()))) {
         int s = stack();
         if (s >= 0) {
            System.arraycopy(v, 0, stacks[s], top[s] * 16, 16);
            changed(s);
         }
      }
   }

   public static void multMatrix(double[] v) {
      if (!compiling() || !compiled(multMatrixOp((double[])v.clone()))) {
         int s = stack();
         if (s >= 0) {
            System.arraycopy(v, 0, R, 0, 16);
            multiply(s);
         }
      }
   }

   public static int alphaFunction() {
      return alphaFunc;
   }

   public static float alphaReference() {
      return alphaRef;
   }

   public static boolean alphaTest() {
      return (caps & 16) != 0;
   }

   public static boolean fog() {
      return (caps & 32) != 0;
   }

   public static int fogMode() {
      return fogMode;
   }

   public static float fogStart() {
      return fogStart;
   }

   public static float fogEnd() {
      return fogEnd;
   }

   public static float fogDensity() {
      return fogDensity;
   }

   public static float fogColour(int i) {
      return fogColor[i];
   }

   public static boolean labelRoom() {
      return glOff && matrixMode == 5888 && compilingList == 0 && brokenStacks == 0 && top[0] + 1 < DEPTH[0];
   }

   public static boolean labelBasis(float[] basis, boolean save, boolean check) {
      if (glOff && matrixMode == 5888 && compilingList == 0 && brokenStacks == 0 && top[0] != 0) {
         float[] m = stacks[0];
         int offset = top[0] * 16;
         if (save) {
            System.arraycopy(m, offset, basis, 0, 12);
         } else {
            if (check) {
               return Arrays.equals(m, offset, offset + 12, basis, 0, 12);
            }

            System.arraycopy(basis, 0, m, offset, 12);
            changed(0);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void translate(double x, double y, double z) {
      if (!compiling() || !compiled(() -> translate(x, y, z))) {
         int s = stack();
         if (s >= 0) {
            float[] m = stacks[s];
            int o = top[s] * 16;

            for (int r = 0; r < 4; r++) {
               m[o + 12 + r] = (float)(m[o + r] * x + m[o + 4 + r] * y + m[o + 8 + r] * z + m[o + 12 + r]);
            }

            changed(s);
         }
      }
   }

   public static void scale(double x, double y, double z) {
      if (!compiling() || !compiled(() -> scale(x, y, z))) {
         int s = stack();
         if (s >= 0) {
            float[] m = stacks[s];
            int o = top[s] * 16;

            for (int r = 0; r < 4; r++) {
               m[o + r] = (float)(m[o + r] * x);
               m[o + 4 + r] = (float)(m[o + 4 + r] * y);
               m[o + 8 + r] = (float)(m[o + 8 + r] * z);
            }

            changed(s);
         }
      }
   }

   public static void rotate(double angleDeg, double x, double y, double z) {
      if (!compiling() || !compiled(() -> rotate(angleDeg, x, y, z))) {
         int s = stack();
         if (s >= 0) {
            double len = Math.sqrt(x * x + y * y + z * z);
            if (len != 0.0) {
               double ux = x / len;
               double uy = y / len;
               double uz = z / len;
               double a = Math.toRadians(angleDeg);
               double c = Math.cos(a);
               double sn = Math.sin(a);
               double t = 1.0 - c;
               double[] r = R;
               r[0] = ux * ux * t + c;
               r[1] = uy * ux * t + uz * sn;
               r[2] = uz * ux * t - uy * sn;
               r[3] = 0.0;
               r[4] = ux * uy * t - uz * sn;
               r[5] = uy * uy * t + c;
               r[6] = uz * uy * t + ux * sn;
               r[7] = 0.0;
               r[8] = ux * uz * t + uy * sn;
               r[9] = uy * uz * t - ux * sn;
               r[10] = uz * uz * t + c;
               r[11] = 0.0;
               r[12] = 0.0;
               r[13] = 0.0;
               r[14] = 0.0;
               r[15] = 1.0;
               multiply(s);
            }
         }
      }
   }

   public static void ortho(double l, double rt, double b, double tp, double n, double f) {
      if (!compiling() || !compiled(() -> ortho(l, rt, b, tp, n, f))) {
         int s = stack();
         if (s >= 0) {
            double[] r = R;
            Arrays.fill(r, 0.0);
            r[0] = 2.0 / (rt - l);
            r[5] = 2.0 / (tp - b);
            r[10] = -2.0 / (f - n);
            r[12] = -(rt + l) / (rt - l);
            r[13] = -(tp + b) / (tp - b);
            r[14] = -(f + n) / (f - n);
            r[15] = 1.0;
            multiply(s);
         }
      }
   }

   public static void frustum(double l, double rt, double b, double tp, double n, double f) {
      if (!compiling() || !compiled(() -> frustum(l, rt, b, tp, n, f))) {
         int s = stack();
         if (s >= 0) {
            double[] r = R;
            Arrays.fill(r, 0.0);
            r[0] = 2.0 * n / (rt - l);
            r[5] = 2.0 * n / (tp - b);
            r[8] = (rt + l) / (rt - l);
            r[9] = (tp + b) / (tp - b);
            r[10] = -(f + n) / (f - n);
            r[11] = -1.0;
            r[14] = -2.0 * f * n / (f - n);
            multiply(s);
         }
      }
   }

   private static void multiply(int s) {
      float[] m = stacks[s];
      int o = top[s] * 16;
      double m0 = m[o];
      double m1 = m[o + 1];
      double m2 = m[o + 2];
      double m3 = m[o + 3];
      double m4 = m[o + 4];
      double m5 = m[o + 5];
      double m6 = m[o + 6];
      double m7 = m[o + 7];
      double m8 = m[o + 8];
      double m9 = m[o + 9];
      double m10 = m[o + 10];
      double m11 = m[o + 11];
      double m12 = m[o + 12];
      double m13 = m[o + 13];
      double m14 = m[o + 14];
      double m15 = m[o + 15];
      double[] r = R;

      for (int c = 0; c < 4; c++) {
         double r0 = r[c * 4];
         double r1 = r[c * 4 + 1];
         double r2 = r[c * 4 + 2];
         double r3 = r[c * 4 + 3];
         m[o + c * 4] = (float)(m0 * r0 + m4 * r1 + m8 * r2 + m12 * r3);
         m[o + c * 4 + 1] = (float)(m1 * r0 + m5 * r1 + m9 * r2 + m13 * r3);
         m[o + c * 4 + 2] = (float)(m2 * r0 + m6 * r1 + m10 * r2 + m14 * r3);
         m[o + c * 4 + 3] = (float)(m3 * r0 + m7 * r1 + m11 * r2 + m15 * r3);
      }

      changed(s);
   }

   private static void identity(float[] m, int o) {
      Arrays.fill(m, o, o + 16, 0.0F);
      m[o] = 1.0F;
      m[o + 5] = 1.0F;
      m[o + 10] = 1.0F;
      m[o + 15] = 1.0F;
   }

   static void syncStack(int s, float[] current, int depth) {
      if (depth >= 1 && depth <= DEPTH[s]) {
         top[s] = depth - 1;
         float[] m = stacks[s];

         for (int i = 0; i < depth - 1; i++) {
            identity(m, i * 16);
         }

         System.arraycopy(current, 0, m, top[s] * 16, 16);
         brokenStacks &= ~(1 << s);
         changed(s);
      } else {
         brokenStacks |= 1 << s;
      }
   }

   public static void pushAttrib(int mask) {
      if (!compiling() || !compiled(() -> pushAttrib(mask))) {
         if (attribDepth >= 16) {
            attribDepth++;
         } else {
            CompatGl.Snapshot s = attribStack[attribDepth];
            if (s == null) {
               s = attribStack[attribDepth] = new CompatGl.Snapshot();
            }

            s.save();
            attribMask[attribDepth] = mask;
            attribDepth++;
         }
      }
   }

   public static void popAttrib() {
      if (!compiling() || !compiled(CompatGl::popAttrib)) {
         if (attribDepth != 0) {
            attribDepth--;
            if (attribDepth < 16) {
               CompatGl.Snapshot s = attribStack[attribDepth];
               int mask = attribMask[attribDepth];
               int capBits = 0;
               if ((mask & 8192) != 0) {
                  capBits |= 229371;
                  exotic = exotic & 32 | s.exotic & -33;
                  otherLights = s.otherLights;
                  tex2dHigh = s.tex2dHigh;
                  texOtherTargets = s.texOtherTargets;
                  texGen = s.texGen;
               }

               if ((mask & 64) != 0) {
                  capBits |= 33728;
                  colorMaterialMode = s.colorMaterialMode;
                  System.arraycopy(s.light[0], 0, light[0], 0, 12);
                  System.arraycopy(s.light[1], 0, light[1], 0, 12);
                  System.arraycopy(s.sceneAmbient, 0, sceneAmbient, 0, 4);
                  dirty |= 4;
               }

               if ((mask & 16384) != 0) {
                  capBits |= 3948561;
                  blendSrcRgb = s.blendSrcRgb;
                  blendDstRgb = s.blendDstRgb;
                  blendSrcAlpha = s.blendSrcAlpha;
                  blendDstAlpha = s.blendDstAlpha;
                  blendEquation = s.blendEquation;
                  alphaFunc = s.alphaFunc;
                  alphaRef = s.alphaRef;
                  logicOp = s.logicOp;
               }

               if ((mask & 256) != 0) {
                  capBits |= 6;
                  depthFunc = s.depthFunc;
               }

               if ((mask & 8) != 0) {
                  capBits |= 4104;
                  cullFace = s.cullFace;
                  polygonFactor = s.polygonFactor;
                  polygonUnits = s.polygonUnits;
               }

               if ((mask & 524288) != 0) {
                  capBits |= 8192;
                  System.arraycopy(s.scissor, 0, scissor, 0, 4);
                  dirty |= 32;
               }

               if ((mask & 2048) != 0) {
                  System.arraycopy(s.viewport, 0, viewport, 0, 4);
                  dirty |= 32;
               }

               if ((mask & 128) != 0) {
                  capBits |= 4194336;
                  fogMode = s.fogMode;
                  fogStart = s.fogStart;
                  fogEnd = s.fogEnd;
                  fogDensity = s.fogDensity;
                  System.arraycopy(s.fogColor, 0, fogColor, 0, 4);
                  dirty |= 2;
               }

               if ((mask & 4) != 0) {
                  lineWidth = s.lineWidth;
               }

               if ((mask & 4096) != 0) {
                  capBits |= 196608;
                  matrixMode = s.matrixMode;
               }

               if ((mask & 1) != 0) {
                  System.arraycopy(s.color, 0, color, 0, 4);
                  System.arraycopy(s.normal, 0, normal, 0, 3);
                  System.arraycopy(s.texCoord0, 0, texCoord0, 0, 2);
                  System.arraycopy(s.texCoord1, 0, texCoord1, 0, 2);
                  unknownCurrent = s.unknownCurrent;
                  dirty |= 8;
               }

               if ((mask & 262144) != 0) {
                  activeUnit = s.activeUnit;
                  System.arraycopy(s.bound, 0, bound, 0, 4);
                  System.arraycopy(s.texEnvMode, 0, texEnvMode, 0, 4);
                  System.arraycopy(s.combiner[0], 0, combiner[0], 0, 16);
                  System.arraycopy(s.combiner[1], 0, combiner[1], 0, 16);
                  System.arraycopy(s.combiner[2], 0, combiner[2], 0, 16);
                  envChanged();

                  for (int u = 0; u < 3; u++) {
                     System.arraycopy(s.envColor[u], 0, envColor[u], 0, 4);
                  }

                  dirty |= 16;
               }

               caps = caps & ~capBits | s.caps & capBits;
               dirty |= 1;
            }
         }
      }
   }

   static String unsupported(int attribs) {
      int c = caps;
      int u0 = c >>> T0_SHIFT & 1;
      int u1 = c >>> T1_SHIFT & 1;
      int lit = c >>> LIGHTING_SHIFT & 1;
      int not = ~attribs;
      int need = (not >>> A_COLOR_SHIFT & 1) * 1 | (not >>> A_NORMAL_SHIFT & lit) * 2 | (not >>> A_UV_SHIFT & u0) * 4 | (not >>> A_LMAP_SHIFT & u1) * 8;
      int odd = program
         | exotic & -65
         | brokenStacks
         | tex2dHigh
         | texOtherTargets
         | texGen & (-u0 & 15 | -u1 & 240)
         | envOdd & (u0 | u1 << 1)
         | (lit & c >>> COLOR_MATERIAL_SHIFT) * (colorMaterialMode ^ 5634)
         | activeUnit & -2
         | unknownCurrent & need
         | (++unsupportedCalls & 1023) - 1 >>> 31;
      if (JitGate.AB) {
         odd |= JitGate.off;
      }

      if (JitGate.COUNT) {
         gateCheck(odd == 0, attribs);
      }

      return odd == 0 ? null : unsupportedFull(attribs);
   }

   private static void gateCheck(boolean fastNull, int attribs) {
      JitGate.compatCalls++;
      if (JitGate.CHECK && fastNull) {
         String why = unsupportedFull(attribs);
         if (why != null) {
            JitGate.compatMismatch(why);
         }
      }
   }

   private static String unsupportedFull(int attribs) {
      if (program != 0) {
         return "GLSL program";
      } else if ((exotic & -65) != 0) {
         return "stencil / clip plane / stipple / other light setup";
      } else if (brokenStacks != 0) {
         return "matrix stack overflow";
      } else {
         boolean overlay = (tex2dHigh != 0 || texOtherTargets != 0) && overlay();
         if ((tex2dHigh != 0 || texOtherTargets != 0) && !overlay) {
            return "texture unit 2+ or non-2D texture";
         } else {
            int units = ((caps & 1024) != 0 ? 1 : 0) | ((caps & 2048) != 0 ? 2 : 0);
            if (((units & 1) == 0 || (texGen & 15) == 0) && ((units & 2) == 0 || (texGen & 240) == 0)) {
               if (overlay || ((units & 1) == 0 || modulates(0)) && ((units & 2) == 0 || modulates(1))) {
                  if ((caps & 64) != 0 && (caps & 512) != 0 && colorMaterialMode != 5634) {
                     return "colour material mode";
                  } else if (activeUnit > 1) {
                     return "active texture unit 2+";
                  } else {
                     if (unknownCurrent != 0) {
                        int need = ((attribs & 1) == 0 ? 1 : 0)
                           | ((attribs & 8) == 0 && (caps & 64) != 0 ? 2 : 0)
                           | ((attribs & 2) == 0 && (units & 1) != 0 ? 4 : 0)
                           | ((attribs & 4) == 0 && (units & 2) != 0 ? 8 : 0);
                        if ((unknownCurrent & need) != 0) {
                           return "current vertex value unknown";
                        }
                     }

                     return null;
                  }
               } else {
                  return "texture environment other than MODULATE";
               }
            } else {
               return "texture coordinate generation";
            }
         }
      }
   }

   static void rasterWords(int[] w) {
      w[0] = caps | driverFlags;
      w[1] = blendSrcRgb;
      w[2] = blendDstRgb;
      w[3] = blendSrcAlpha;
      w[4] = blendDstAlpha;
      w[5] = blendEquation;
      w[6] = depthFunc;
      w[7] = cullFace;
      w[8] = alphaFunc;
      w[9] = Float.floatToRawIntBits(alphaRef);
      w[10] = Float.floatToRawIntBits(polygonFactor);
      w[11] = Float.floatToRawIntBits(polygonUnits);
      w[12] = logicOp;
      w[13] = Float.floatToRawIntBits(lineWidth);
   }

   static void fogWords(int[] w) {
      w[0] = fogMode;
      w[1] = Float.floatToRawIntBits(fogStart);
      w[2] = Float.floatToRawIntBits(fogEnd);
      w[3] = Float.floatToRawIntBits(fogDensity);

      for (int i = 0; i < 4; i++) {
         w[4 + i] = Float.floatToRawIntBits(fogColor[i]);
      }

      w[8] = 0;
   }

   static void lightWords(int[] w) {
      int k = 0;

      for (int l = 0; l < 2; l++) {
         for (int i = 0; i < 12; i++) {
            w[k++] = Float.floatToRawIntBits(light[l][i]);
         }
      }

      for (int i = 0; i < 4; i++) {
         w[k++] = Float.floatToRawIntBits(sceneAmbient[i]);
      }
   }

   static int currentWords(int[] w, int at) {
      for (int i = 0; i < 4; i++) {
         w[at++] = Float.floatToRawIntBits(color[i]);
      }

      for (int i = 0; i < 3; i++) {
         w[at++] = Float.floatToRawIntBits(normal[i]);
      }

      w[at++] = Float.floatToRawIntBits(texCoord0[0]);
      w[at++] = Float.floatToRawIntBits(texCoord0[1]);
      w[at++] = Float.floatToRawIntBits(texCoord1[0]);
      w[at++] = Float.floatToRawIntBits(texCoord1[1]);
      return at;
   }

   static int textureWords(int[] w, int at) {
      w[at++] = bound[0];
      w[at++] = bound[1];
      w[at++] = 33984 + activeUnit;
      return at;
   }

   static int viewWords(int[] w, int at) {
      for (int i = 0; i < 4; i++) {
         w[at++] = viewport[i];
      }

      for (int i = 0; i < 4; i++) {
         w[at++] = scissor[i];
      }

      return at;
   }

   static void handbackWords(int[] w) {
      rasterWords(w);
      int at = textureWords(w, 14);
      at = viewWords(w, at);
      w[at++] = program;
      w[at++] = arrayBuffer;
      currentWords(w, at);
   }

   static {
      for (int s = 0; s < 4; s++) {
         identity(stacks[s], 0);
      }

      DIRTY_OF_STACK = new int[]{128, 64, 256, 512};
      clearColor = new float[4];
      clearDepth = 1.0F;
      combiner = new int[][]{combinerDefaults(), combinerDefaults(), combinerDefaults()};
      envColor = new float[3][4];
      OVERLAY = !"false".equals(System.getProperty("aetheris.compat.overlay"));
      calledR = Float.NaN;
      R = new double[16];
      attribStack = new CompatGl.Snapshot[16];
      attribMask = new int[16];
      T0_SHIFT = Integer.numberOfTrailingZeros(1024);
      T1_SHIFT = Integer.numberOfTrailingZeros(2048);
      LIGHTING_SHIFT = Integer.numberOfTrailingZeros(64);
      COLOR_MATERIAL_SHIFT = Integer.numberOfTrailingZeros(512);
      A_COLOR_SHIFT = Integer.numberOfTrailingZeros(1);
      A_NORMAL_SHIFT = Integer.numberOfTrailingZeros(8);
      A_UV_SHIFT = Integer.numberOfTrailingZeros(2);
      A_LMAP_SHIFT = Integer.numberOfTrailingZeros(4);
   }

   private static final class Snapshot {
      int caps;
      int exotic;
      int otherLights;
      int tex2dHigh;
      int texOtherTargets;
      int texGen;
      int colorMaterialMode;
      int blendSrcRgb;
      int blendDstRgb;
      int blendSrcAlpha;
      int blendDstAlpha;
      int blendEquation;
      int depthFunc;
      int cullFace;
      int alphaFunc;
      int logicOp;
      float alphaRef;
      float polygonFactor;
      float polygonUnits;
      float lineWidth;
      int fogMode;
      float fogStart;
      float fogEnd;
      float fogDensity;
      final float[] fogColor = new float[4];
      final float[][] light = new float[2][12];
      final float[] sceneAmbient = new float[4];
      final float[] color = new float[4];
      final float[] normal = new float[3];
      final float[] texCoord0 = new float[2];
      final float[] texCoord1 = new float[2];
      int unknownCurrent;
      int activeUnit;
      int matrixMode;
      final int[] bound = new int[4];
      final int[] viewport = new int[4];
      final int[] scissor = new int[4];
      final int[] texEnvMode = new int[4];
      final int[][] combiner = new int[3][16];
      final float[][] envColor = new float[3][4];

      void save() {
         this.caps = CompatGl.caps;
         this.exotic = CompatGl.exotic;
         this.otherLights = CompatGl.otherLights;
         this.tex2dHigh = CompatGl.tex2dHigh;
         this.texOtherTargets = CompatGl.texOtherTargets;
         this.texGen = CompatGl.texGen;
         this.colorMaterialMode = CompatGl.colorMaterialMode;
         this.blendSrcRgb = CompatGl.blendSrcRgb;
         this.blendDstRgb = CompatGl.blendDstRgb;
         this.blendSrcAlpha = CompatGl.blendSrcAlpha;
         this.blendDstAlpha = CompatGl.blendDstAlpha;
         this.blendEquation = CompatGl.blendEquation;
         this.depthFunc = CompatGl.depthFunc;
         this.cullFace = CompatGl.cullFace;
         this.alphaFunc = CompatGl.alphaFunc;
         this.logicOp = CompatGl.logicOp;
         this.alphaRef = CompatGl.alphaRef;
         this.polygonFactor = CompatGl.polygonFactor;
         this.polygonUnits = CompatGl.polygonUnits;
         this.lineWidth = CompatGl.lineWidth;
         this.fogMode = CompatGl.fogMode;
         this.fogStart = CompatGl.fogStart;
         this.fogEnd = CompatGl.fogEnd;
         this.fogDensity = CompatGl.fogDensity;
         System.arraycopy(CompatGl.fogColor, 0, this.fogColor, 0, 4);
         System.arraycopy(CompatGl.light[0], 0, this.light[0], 0, 12);
         System.arraycopy(CompatGl.light[1], 0, this.light[1], 0, 12);
         System.arraycopy(CompatGl.sceneAmbient, 0, this.sceneAmbient, 0, 4);
         System.arraycopy(CompatGl.color, 0, this.color, 0, 4);
         System.arraycopy(CompatGl.normal, 0, this.normal, 0, 3);
         System.arraycopy(CompatGl.texCoord0, 0, this.texCoord0, 0, 2);
         System.arraycopy(CompatGl.texCoord1, 0, this.texCoord1, 0, 2);
         this.unknownCurrent = CompatGl.unknownCurrent;
         this.activeUnit = CompatGl.activeUnit;
         this.matrixMode = CompatGl.matrixMode;
         System.arraycopy(CompatGl.bound, 0, this.bound, 0, 4);
         System.arraycopy(CompatGl.viewport, 0, this.viewport, 0, 4);
         System.arraycopy(CompatGl.scissor, 0, this.scissor, 0, 4);
         System.arraycopy(CompatGl.texEnvMode, 0, this.texEnvMode, 0, 4);
         System.arraycopy(CompatGl.combiner[0], 0, this.combiner[0], 0, 16);
         System.arraycopy(CompatGl.combiner[1], 0, this.combiner[1], 0, 16);
         System.arraycopy(CompatGl.combiner[2], 0, this.combiner[2], 0, 16);

         for (int u = 0; u < 3; u++) {
            System.arraycopy(CompatGl.envColor[u], 0, this.envColor[u], 0, 4);
         }
      }
   }
}
