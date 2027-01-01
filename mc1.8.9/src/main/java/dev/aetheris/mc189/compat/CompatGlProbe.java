package dev.aetheris.mc189.compat;

import java.util.Arrays;

public final class CompatGlProbe {
   public static final int RASTER = 0;
   public static final int COLOR = 1;
   public static final int LIGHTMAP = 2;
   public static final int TEXTURES = 3;
   public static final int MODELVIEW = 4;
   public static final int LIGHTS_FOG = 5;
   public static final int GROUPS = 6;
   public static final String[] NAMES = new String[]{"raster", "color", "lightmap", "textures", "modelview", "lights_fog"};
   public static final String[] RASTER_FIELDS = new String[]{
      "caps",
      "blendFunc",
      "blendEquation",
      "depthFunc",
      "cullFace",
      "alphaFunc",
      "polygonOffset",
      "logicOp",
      "exotic",
      "textureTargets",
      "texGen",
      "texEnv",
      "colorMaterial"
   };

   private CompatGlProbe() {
   }

   public static void raster(int[] out) {
      out[0] = CompatGl.caps;
      out[1] = ((CompatGl.blendSrcRgb * 31 + CompatGl.blendDstRgb) * 31 + CompatGl.blendSrcAlpha) * 31 + CompatGl.blendDstAlpha;
      out[2] = CompatGl.blendEquation;
      out[3] = CompatGl.depthFunc;
      out[4] = CompatGl.cullFace;
      out[5] = CompatGl.alphaFunc * 31 + Float.floatToRawIntBits(CompatGl.alphaRef);
      out[6] = Float.floatToRawIntBits(CompatGl.polygonFactor) * 31 + Float.floatToRawIntBits(CompatGl.polygonUnits);
      out[7] = CompatGl.logicOp;
      out[8] = CompatGl.exotic;
      out[9] = CompatGl.tex2dHigh * 31 + CompatGl.texOtherTargets;
      out[10] = CompatGl.texGen;
      out[11] = Arrays.hashCode(CompatGl.texEnvMode);
      out[12] = CompatGl.colorMaterialMode;
   }

   public static void snapshot(int[] out) {
      int h = CompatGl.caps;
      h = 31 * h + CompatGl.blendSrcRgb;
      h = 31 * h + CompatGl.blendDstRgb;
      h = 31 * h + CompatGl.blendSrcAlpha;
      h = 31 * h + CompatGl.blendDstAlpha;
      h = 31 * h + CompatGl.blendEquation;
      h = 31 * h + CompatGl.depthFunc;
      h = 31 * h + CompatGl.cullFace;
      h = 31 * h + CompatGl.alphaFunc;
      h = 31 * h + Float.floatToRawIntBits(CompatGl.alphaRef);
      h = 31 * h + Float.floatToRawIntBits(CompatGl.polygonFactor);
      h = 31 * h + Float.floatToRawIntBits(CompatGl.polygonUnits);
      h = 31 * h + CompatGl.logicOp;
      h = 31 * h + CompatGl.exotic;
      h = 31 * h + CompatGl.tex2dHigh;
      h = 31 * h + CompatGl.texOtherTargets;
      h = 31 * h + CompatGl.texGen;
      h = 31 * h + Arrays.hashCode(CompatGl.texEnvMode);
      h = 31 * h + CompatGl.colorMaterialMode;
      out[0] = h;
      out[1] = 31 * Arrays.hashCode(CompatGl.color) + Arrays.hashCode(CompatGl.normal);
      out[2] = Arrays.hashCode(CompatGl.texCoord1);
      out[3] = 31 * Arrays.hashCode(CompatGl.bound) + CompatGl.activeUnit;
      float[] mv = CompatGl.matrix(0);
      int at = CompatGl.matrixOffset(0);
      int m = CompatGl.stackDepth(0);

      for (int i = 0; i < 16; i++) {
         m = 31 * m + Float.floatToRawIntBits(mv[at + i]);
      }

      out[4] = 31 * m + CompatGl.matrixMode;
      int l = CompatGl.fogMode;
      l = 31 * l + Float.floatToRawIntBits(CompatGl.fogStart);
      l = 31 * l + Float.floatToRawIntBits(CompatGl.fogEnd);
      l = 31 * l + Float.floatToRawIntBits(CompatGl.fogDensity);
      l = 31 * l + Arrays.hashCode(CompatGl.fogColor);
      l = 31 * l + Arrays.hashCode(CompatGl.light[0]);
      l = 31 * l + Arrays.hashCode(CompatGl.light[1]);
      l = 31 * l + Arrays.hashCode(CompatGl.sceneAmbient);
      out[5] = l;
   }
}
