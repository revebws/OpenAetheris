package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.AetherisClient;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

final class CompatSync {
   private static final FloatBuffer F = BufferUtils.createFloatBuffer(16);
   private static final IntBuffer I = BufferUtils.createIntBuffer(16);
   private static final ByteBuffer B = BufferUtils.createByteBuffer(16);
   private static final int[][] CAPS = new int[][]{
      {3042, 1},
      {2929, 2},
      {2884, 8},
      {3008, 16},
      {2912, 32},
      {2896, 64},
      {16384, 128},
      {16385, 256},
      {2903, 512},
      {32823, 4096},
      {3089, 8192},
      {3058, 16384},
      {2977, 65536},
      {32826, 131072}
   };
   static long matrixChecks;
   static long matrixExact;
   static int matrixWorstUlp;
   static String matrixWorstWhere = "";
   static final long[] matrixBuckets = new long[5];
   private static int matrixLogged;

   private CompatSync() {
   }

   private static float[] floats(int pname, int n) {
      F.clear();
      GL11.glGetFloat(pname, F);
      float[] v = new float[n];
      F.get(v, 0, n);
      return v;
   }

   private static int[] ints(int pname, int n) {
      I.clear();
      GL11.glGetInteger(pname, I);
      int[] v = new int[n];
      I.get(v, 0, n);
      return v;
   }

   private static int integer(int pname) {
      return ints(pname, 1)[0];
   }

   private static boolean[] booleans(int pname, int n) {
      B.clear();
      GL11.glGetBoolean(pname, B);
      boolean[] v = new boolean[n];

      for (int i = 0; i < n; i++) {
         v[i] = B.get(i) != 0;
      }

      return v;
   }

   static void pull() {
      CompatSync.Snapshot s = new CompatSync.Snapshot();
      s.read();
      CompatGl.caps = s.caps;
      CompatGl.blendSrcRgb = s.blend[0];
      CompatGl.blendDstRgb = s.blend[1];
      CompatGl.blendSrcAlpha = s.blend[2];
      CompatGl.blendDstAlpha = s.blend[3];
      CompatGl.blendEquation = s.blend[4];
      CompatGl.depthFunc = s.depthFunc;
      CompatGl.cullFace = s.cullFace;
      CompatGl.alphaFunc = s.alphaFunc;
      CompatGl.alphaRef = s.alphaRef;
      CompatGl.polygonFactor = s.polygonFactor;
      CompatGl.polygonUnits = s.polygonUnits;
      CompatGl.logicOp = s.logicOp;
      CompatGl.lineWidth = s.lineWidth;
      CompatGl.fogMode = s.fogMode;
      CompatGl.fogStart = s.fogStart;
      CompatGl.fogEnd = s.fogEnd;
      CompatGl.fogDensity = s.fogDensity;
      System.arraycopy(s.fogColor, 0, CompatGl.fogColor, 0, 4);

      for (int l = 0; l < 2; l++) {
         System.arraycopy(s.light[l], 0, CompatGl.light[l], 0, 12);
      }

      System.arraycopy(s.sceneAmbient, 0, CompatGl.sceneAmbient, 0, 4);
      System.arraycopy(s.color, 0, CompatGl.color, 0, 4);
      System.arraycopy(s.normal, 0, CompatGl.normal, 0, 3);
      System.arraycopy(s.texCoord0, 0, CompatGl.texCoord0, 0, 2);
      System.arraycopy(s.texCoord1, 0, CompatGl.texCoord1, 0, 2);
      CompatGl.unknownCurrent = 0;
      CompatGl.activeUnit = s.activeUnit;
      CompatGl.matrixMode = s.matrixMode;
      System.arraycopy(s.viewport, 0, CompatGl.viewport, 0, 4);
      System.arraycopy(s.scissor, 0, CompatGl.scissor, 0, 4);
      CompatGl.program = s.program;
      CompatGl.arrayBuffer = s.arrayBuffer;
      CompatGl.bound[0] = s.bound[0];
      CompatGl.bound[1] = s.bound[1];
      CompatGl.texEnvMode[0] = s.texEnv[0];
      CompatGl.texEnvMode[1] = s.texEnv[1];
      System.arraycopy(s.combiner[0], 0, CompatGl.combiner[0], 0, 16);
      System.arraycopy(s.combiner[1], 0, CompatGl.combiner[1], 0, 16);
      CompatGl.envChanged();
      CompatGl.tex2dHigh = (s.tex2d[2] ? 4 : 0) | (s.tex2d[3] ? 8 : 0);

      for (int st = 0; st < 4; st++) {
         CompatGl.syncStack(st, s.matrix[st], s.depth[st]);
      }

      CompatGl.dirty = 1023;
   }

   private static boolean near(float a, float b) {
      return Math.abs(a - b) <= 1.0E-5F * Math.max(1.0F, Math.abs(a));
   }

   private static void cmp(List<String> out, String what, float[] gl, float[] mirror, int mirrorOff, int n) {
      for (int i = 0; i < n; i++) {
         if (!near(gl[i], mirror[mirrorOff + i])) {
            StringBuilder sb = new StringBuilder(what).append(": GL [");

            for (int k = 0; k < n; k++) {
               sb.append(k > 0 ? ", " : "").append(gl[k]);
            }

            sb.append("] mirror [");

            for (int k = 0; k < n; k++) {
               sb.append(k > 0 ? ", " : "").append(mirror[mirrorOff + k]);
            }

            out.add(sb.append(']').toString());
            return;
         }
      }
   }

   private static void cmp(List<String> out, String what, int gl, int mirror) {
      if (gl != mirror) {
         out.add(what + ": GL " + gl + " mirror " + mirror);
      }
   }

   static void checkMatrices(String where) {
      float[] mv = floats(2982, 16);
      float[] pr = floats(2983, 16);
      int ulp = Math.max(ulps(mv, CompatGl.matrix(0), CompatGl.matrixOffset(0)), ulps(pr, CompatGl.matrix(1), CompatGl.matrixOffset(1)));
      matrixChecks++;
      matrixBuckets[ulp == 0 ? 0 : (ulp == 1 ? 1 : (ulp <= 4 ? 2 : (ulp <= 64 ? 3 : 4)))]++;
      if (ulp > 64 && matrixLogged < 6) {
         matrixLogged++;
         AetherisClient.LOGGER
            .info(
               "[compat] matrix check at {}: modelview GL {} mirror {}; projection GL {} mirror {}",
               where,
               Arrays.toString(mv),
               Arrays.toString(Arrays.copyOfRange(CompatGl.matrix(0), CompatGl.matrixOffset(0), CompatGl.matrixOffset(0) + 16)),
               Arrays.toString(pr),
               Arrays.toString(Arrays.copyOfRange(CompatGl.matrix(1), CompatGl.matrixOffset(1), CompatGl.matrixOffset(1) + 16))
            );
      }

      if (ulp == 0) {
         matrixExact++;
      } else if (ulp > matrixWorstUlp) {
         matrixWorstUlp = ulp;
         matrixWorstWhere = where;
      }
   }

   private static int ulps(float[] gl, float[] m, int off) {
      int worst = 0;

      for (int i = 0; i < 16; i++) {
         float a = gl[i];
         float b = m[off + i];
         if (a != b) {
            int d;
            if (Math.abs(a) < 1.0E-6F && Math.abs(b) < 1.0E-6F) {
               d = 1 + (int)(Math.abs(a - b) / 1.0E-6F);
            } else if (a < 0.0F != b < 0.0F) {
               d = Integer.MAX_VALUE;
            } else {
               d = Math.abs(Float.floatToIntBits(Math.abs(a)) - Float.floatToIntBits(Math.abs(b)));
            }

            worst = Math.max(worst, d);
         }
      }

      return worst;
   }

   static String matrixReport() {
      return matrixChecks == 0L
         ? ""
         : String.format(
            Locale.ROOT,
            "matrices at recorded draws: %d checked, %d bit-exact (%.1f%%); worst element off by 1 ulp: %d, 2-4: %d, 5-64: %d, more: %d; worst %d ulp (%s)",
            matrixChecks,
            matrixExact,
            100.0 * matrixExact / matrixChecks,
            matrixBuckets[1],
            matrixBuckets[2],
            matrixBuckets[3],
            matrixBuckets[4],
            matrixWorstUlp,
            matrixWorstWhere
         );
   }

   static List<String> compare() {
      CompatSync.Snapshot s = new CompatSync.Snapshot();
      s.read();
      List<String> out = new ArrayList<>();
      cmp(out, "caps", s.caps, CompatGl.caps);
      cmp(out, "blend src rgb", s.blend[0], CompatGl.blendSrcRgb);
      cmp(out, "blend dst rgb", s.blend[1], CompatGl.blendDstRgb);
      cmp(out, "blend src alpha", s.blend[2], CompatGl.blendSrcAlpha);
      cmp(out, "blend dst alpha", s.blend[3], CompatGl.blendDstAlpha);
      cmp(out, "blend equation", s.blend[4], CompatGl.blendEquation);
      cmp(out, "depth func", s.depthFunc, CompatGl.depthFunc);
      cmp(out, "cull face", s.cullFace, CompatGl.cullFace);
      cmp(out, "alpha func", s.alphaFunc, CompatGl.alphaFunc);
      cmp(out, "alpha ref", new float[]{s.alphaRef}, new float[]{CompatGl.alphaRef}, 0, 1);
      cmp(out, "fog mode", s.fogMode, CompatGl.fogMode);
      if ((s.caps & 32) != 0) {
         cmp(
            out,
            "fog start/end/density",
            new float[]{s.fogStart, s.fogEnd, s.fogDensity},
            new float[]{CompatGl.fogStart, CompatGl.fogEnd, CompatGl.fogDensity},
            0,
            3
         );
         cmp(out, "fog colour", s.fogColor, CompatGl.fogColor, 0, 4);
      }

      if ((s.caps & 64) != 0) {
         cmp(out, "light0", s.light[0], CompatGl.light[0], 0, 12);
         cmp(out, "light1", s.light[1], CompatGl.light[1], 0, 12);
         cmp(out, "scene ambient", s.sceneAmbient, CompatGl.sceneAmbient, 0, 4);
      }

      if ((CompatGl.unknownCurrent & 1) == 0) {
         cmp(out, "current colour", s.color, CompatGl.color, 0, 4);
      }

      if ((CompatGl.unknownCurrent & 2) == 0) {
         cmp(out, "current normal", s.normal, CompatGl.normal, 0, 3);
      }

      if ((CompatGl.unknownCurrent & 4) == 0) {
         cmp(out, "current texcoord0", s.texCoord0, CompatGl.texCoord0, 0, 2);
      }

      if ((CompatGl.unknownCurrent & 8) == 0) {
         cmp(out, "current texcoord1", s.texCoord1, CompatGl.texCoord1, 0, 2);
      }

      cmp(out, "active unit", s.activeUnit, CompatGl.activeUnit);
      cmp(out, "matrix mode", s.matrixMode, CompatGl.matrixMode);
      cmp(
         out,
         "viewport",
         new float[]{s.viewport[0], s.viewport[1], s.viewport[2], s.viewport[3]},
         new float[]{CompatGl.viewport[0], CompatGl.viewport[1], CompatGl.viewport[2], CompatGl.viewport[3]},
         0,
         4
      );
      if ((s.caps & 8192) != 0) {
         cmp(
            out,
            "scissor",
            new float[]{s.scissor[0], s.scissor[1], s.scissor[2], s.scissor[3]},
            new float[]{CompatGl.scissor[0], CompatGl.scissor[1], CompatGl.scissor[2], CompatGl.scissor[3]},
            0,
            4
         );
      }

      cmp(out, "program", s.program, CompatGl.program);
      cmp(out, "array buffer", s.arrayBuffer, CompatGl.arrayBuffer);
      cmp(out, "texture0", s.bound[0], CompatGl.bound[0]);
      cmp(out, "texture1", s.bound[1], CompatGl.bound[1]);

      for (int u = 0; u < 2; u++) {
         if (CompatGl.texEnvMode[u] != -1) {
            cmp(out, "texenv" + u, s.texEnv[u], CompatGl.texEnvMode[u]);
         }

         for (int k = 0; k < 16; k++) {
            cmp(out, "texenv" + u + " combiner 0x" + Integer.toHexString(CompatGl.combinerPname(k)), s.combiner[u][k], CompatGl.combiner[u][k]);
         }
      }

      String[] names = new String[]{"modelview", "projection", "texture0", "texture1"};

      for (int st = 0; st < 4; st++) {
         if ((CompatGl.brokenStacks & 1 << st) == 0) {
            cmp(out, names[st] + " depth", s.depth[st], CompatGl.stackDepth(st));
            cmp(out, names[st], s.matrix[st], CompatGl.matrix(st), CompatGl.matrixOffset(st), 16);
         }
      }

      return out;
   }

   static int[] probe() {
      ByteBuffer v = BufferUtils.createByteBuffer(84).order(ByteOrder.nativeOrder());

      for (int i = 0; i < 3; i++) {
         v.putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
         v.put((byte)10).put((byte)20).put((byte)30).put((byte)40);
         v.putFloat(0.75F).putFloat(0.5F);
         v.put((byte)64).put((byte)0).put((byte)-64).put((byte)0);
      }

      ByteBuffer lm = BufferUtils.createByteBuffer(12).order(ByteOrder.nativeOrder());

      for (int i = 0; i < 3; i++) {
         lm.putShort((short)240).putShort((short)120);
      }

      float[] savedColor = (float[])CompatGl.color.clone();
      float[] savedNormal = (float[])CompatGl.normal.clone();
      float[] savedT0 = (float[])CompatGl.texCoord0.clone();
      float[] savedT1 = (float[])CompatGl.texCoord1.clone();
      int unit = CompatGl.activeUnit;
      boolean[] mask = booleans(3107, 4);
      boolean depthMask = booleans(2930, 1)[0];
      int buffer = CompatGl.arrayBuffer;
      int program = CompatGl.program;
      if (buffer != 0) {
         GL15.glBindBuffer(34962, 0);
      }

      if (program != 0) {
         GL20.glUseProgram(0);
      }

      GL11.glColorMask(false, false, false, false);
      GL11.glDepthMask(false);
      int[] r = new int[3];
      boolean decided = false;

      for (int pass = 0; pass < 2; pass++) {
         int list = 0;
         if (pass == 1) {
            list = GL11.glGenLists(1);
            GL11.glNewList(list, 4864);
         }

         setArrays(v, lm, true);
         GL11.glDrawArrays(4, 0, 3);
         setArrays(v, lm, false);
         if (pass == 1) {
            GL11.glEndList();
         }

         GL11.glColor4f(0.25F, 0.25F, 0.25F, 0.25F);
         GL11.glNormal3f(0.0F, 0.0F, 1.0F);
         GL11.glTexCoord2f(0.125F, 0.125F);
         GL13.glMultiTexCoord2f(33985, 3.0F, 3.0F);
         if (pass == 1) {
            GL11.glCallList(list);
            GL11.glDeleteLists(list, 1);
         } else {
            setArrays(v, lm, true);
            GL11.glDrawArrays(4, 0, 3);
            setArrays(v, lm, false);
         }

         int u = 0;
         float[] c = floats(2816, 4);
         if (near(c[0], 0.039215688F) && near(c[3], 0.15686275F)) {
            u |= 1;
         }

         float[] n = floats(2818, 3);
         if (!near(n[2], 1.0F)) {
            u |= 2;
            if (!decided) {
               r[2] = near(n[0], 0.503937F) ? 1 : 0;
               decided = true;
            }
         }

         GL13.glActiveTexture(33984);
         float[] t0 = floats(2819, 4);
         GL13.glActiveTexture(33985);
         float[] t1 = floats(2819, 4);
         GL13.glActiveTexture(33984 + unit);
         if (near(t0[0], 0.75F)) {
            u |= 4;
         }

         if (near(t1[0], 240.0F)) {
            u |= 8;
         }

         r[pass] = u;
      }

      GL11.glColorMask(mask[0], mask[1], mask[2], mask[3]);
      GL11.glDepthMask(depthMask);
      if (buffer != 0) {
         GL15.glBindBuffer(34962, buffer);
      }

      if (program != 0) {
         GL20.glUseProgram(program);
      }

      GL11.glColor4f(savedColor[0], savedColor[1], savedColor[2], savedColor[3]);
      GL11.glNormal3f(savedNormal[0], savedNormal[1], savedNormal[2]);
      GL11.glTexCoord2f(savedT0[0], savedT0[1]);
      GL13.glMultiTexCoord2f(33985, savedT1[0], savedT1[1]);
      GlStateManager.resetColor();
      return r;
   }

   private static void setArrays(ByteBuffer v, ByteBuffer lm, boolean on) {
      if (on) {
         v.position(0);
         GL11.glVertexPointer(3, 5126, 28, v);
         v.position(12);
         GL11.glColorPointer(4, 5121, 28, v);
         v.position(16);
         GL11.glTexCoordPointer(2, 5126, 28, v);
         v.position(24);
         GL11.glNormalPointer(5120, 28, v);
         v.position(0);
         GL11.glEnableClientState(32884);
         GL11.glEnableClientState(32886);
         GL11.glEnableClientState(32888);
         GL11.glEnableClientState(32885);
         GL13.glClientActiveTexture(33985);
         GL11.glTexCoordPointer(2, 5122, 4, lm);
         GL11.glEnableClientState(32888);
         GL13.glClientActiveTexture(33984);
      } else {
         GL11.glDisableClientState(32884);
         GL11.glDisableClientState(32886);
         GL11.glDisableClientState(32888);
         GL11.glDisableClientState(32885);
         GL13.glClientActiveTexture(33985);
         GL11.glDisableClientState(32888);
         GL13.glClientActiveTexture(33984);
      }
   }

   private static final class Snapshot {
      int caps;
      int[] blend = new int[5];
      int depthFunc;
      int cullFace;
      int alphaFunc;
      int logicOp;
      int shade;
      int fogMode;
      int activeUnit;
      int matrixMode;
      int program;
      int arrayBuffer;
      float alphaRef;
      float polygonFactor;
      float polygonUnits;
      float lineWidth;
      float fogStart;
      float fogEnd;
      float fogDensity;
      float[] fogColor;
      float[] sceneAmbient;
      float[] color;
      float[] normal;
      float[] texCoord0;
      float[] texCoord1;
      float[][] light = new float[2][12];
      int[] bound = new int[2];
      int[] viewport;
      int[] scissor;
      int[] texEnv = new int[2];
      int[][] combiner = new int[2][16];
      boolean[] tex2d = new boolean[4];
      float[][] matrix = new float[4][];
      int[] depth = new int[4];

      void read() {
         for (int[] c : CompatSync.CAPS) {
            if (GL11.glIsEnabled(c[0])) {
               this.caps = this.caps | c[1];
            }
         }

         if (GLContext.getCapabilities().GL_NV_fog_distance && CompatSync.integer(34138) == 34139) {
            this.caps |= 4194304;
         }

         boolean[] mask = CompatSync.booleans(3107, 4);
         this.caps = this.caps | (mask[0] ? 262144 : 0) | (mask[1] ? 524288 : 0) | (mask[2] ? 1048576 : 0) | (mask[3] ? 2097152 : 0);
         this.caps = this.caps | (CompatSync.booleans(2930, 1)[0] ? 4 : 0);
         this.shade = CompatSync.integer(2900);
         this.caps = this.caps | (this.shade == 7424 ? '耀' : 0);
         this.blend[0] = CompatSync.integer(32969);
         this.blend[1] = CompatSync.integer(32968);
         this.blend[2] = CompatSync.integer(32971);
         this.blend[3] = CompatSync.integer(32970);
         this.blend[4] = CompatSync.integer(32777);
         this.depthFunc = CompatSync.integer(2932);
         this.cullFace = CompatSync.integer(2885);
         this.alphaFunc = CompatSync.integer(3009);
         this.alphaRef = CompatSync.floats(3010, 1)[0];
         this.polygonFactor = CompatSync.floats(32824, 1)[0];
         this.polygonUnits = CompatSync.floats(10752, 1)[0];
         this.logicOp = CompatSync.integer(3056);
         this.lineWidth = CompatSync.floats(2849, 1)[0];
         this.fogMode = CompatSync.integer(2917);
         this.fogStart = CompatSync.floats(2915, 1)[0];
         this.fogEnd = CompatSync.floats(2916, 1)[0];
         this.fogDensity = CompatSync.floats(2914, 1)[0];
         this.fogColor = CompatSync.floats(2918, 4);

         for (int l = 0; l < 2; l++) {
            CompatSync.F.clear();
            GL11.glGetLight(16384 + l, 4611, CompatSync.F);
            CompatSync.F.get(this.light[l], 0, 4);
            CompatSync.F.clear();
            GL11.glGetLight(16384 + l, 4609, CompatSync.F);
            CompatSync.F.get(this.light[l], 4, 4);
            CompatSync.F.clear();
            GL11.glGetLight(16384 + l, 4608, CompatSync.F);
            CompatSync.F.get(this.light[l], 8, 4);
         }

         this.sceneAmbient = CompatSync.floats(2899, 4);
         this.color = CompatSync.floats(2816, 4);
         this.normal = CompatSync.floats(2818, 3);
         this.activeUnit = CompatSync.integer(34016) - 33984;
         this.matrixMode = CompatSync.integer(2976);
         this.viewport = CompatSync.ints(2978, 4);
         this.scissor = CompatSync.ints(3088, 4);
         this.program = CompatSync.integer(35725);
         this.arrayBuffer = CompatSync.integer(34964);
         this.matrix[0] = CompatSync.floats(2982, 16);
         this.depth[0] = CompatSync.integer(2979);
         this.matrix[1] = CompatSync.floats(2983, 16);
         this.depth[1] = CompatSync.integer(2980);

         for (int u = 0; u < 4; u++) {
            GL13.glActiveTexture(33984 + u);
            this.tex2d[u] = GL11.glIsEnabled(3553);
            if (u < 2) {
               this.bound[u] = CompatSync.integer(32873);
               this.texEnv[u] = GL11.glGetTexEnvi(8960, 8704);

               for (int k = 0; k < 16; k++) {
                  int p = CompatGl.combinerPname(k);
                  this.combiner[u][k] = k != 2 && k != 3 ? GL11.glGetTexEnvi(8960, p) : (int)GL11.glGetTexEnvf(8960, p);
               }

               float[] tc = CompatSync.floats(2819, 4);
               if (u == 0) {
                  this.texCoord0 = new float[]{tc[0], tc[1]};
               } else {
                  this.texCoord1 = new float[]{tc[0], tc[1]};
               }

               this.matrix[2 + u] = CompatSync.floats(2984, 16);
               this.depth[2 + u] = CompatSync.integer(2981);
            }
         }

         GL13.glActiveTexture(33984 + this.activeUnit);
         this.caps = this.caps | (this.tex2d[0] ? 1024 : 0) | (this.tex2d[1] ? 2048 : 0);
      }
   }
}
