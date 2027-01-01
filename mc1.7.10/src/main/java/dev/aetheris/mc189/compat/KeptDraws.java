package dev.aetheris.mc189.compat;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.KeptPasses;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;

public final class KeptDraws {
   private static final int RASTER = 0;
   private static final int CURRENT = 14;
   private static final int TEXTURES = 25;
   private static final int VIEW = 28;
   private static final int MISC = 36;
   private static final int CALLED = 53;
   private static final int MATRICES = 57;
   private static final int FOG = 121;
   private static final int LIGHTS = 130;
   private static final int WORDS = 158;
   private static final int KNOWN_FLAGS = 8521695;
   private static final int[] T = new int[40];
   private static final int[] GROUP_AT = new int[]{0, 121, 130, 14, 25, 28, 73, 57, 89, 105};
   private static final int[] GROUP_SIZE = new int[]{14, 9, 28, 11, 3, 8, 16, 16, 16, 16};
   private static final int COMPARED = 993;
   private static final boolean INLINE = PerfConfig.bool("aetheris.hudkeep.inline", true);
   private final KeptPasses passes;
   private int[] start = new int[158];
   private int[] end = new int[158];
   private boolean leavesState;
   private final int[] glints = new int[72];
   private int glintCount;
   private long droppedAtStart;
   private static float[][] glintRotation;
   static final String[] PARTS = new String[]{
      "geometry",
      "vertices",
      "format",
      "raster",
      "fog",
      "lights",
      "colour",
      "normal",
      "uv",
      "lightmap uv",
      "textures",
      "viewport",
      "projection",
      "modelview",
      "texture matrix",
      "overlay"
   };
   private static final int STATE = 2;
   private static final Map<Integer, KeptDraws.Mesh> MESHES = new HashMap<>();
   private static int appendedAt = -1;
   private static String wrongBefore;

   public KeptDraws() {
      this.passes = CompatRecorder.arc().newKept();
   }

   public boolean valid() {
      return this.passes.valid();
   }

   public void drop() {
      this.passes.invalidate();
   }

   public int draws() {
      return this.passes.draws;
   }

   public int bytes() {
      return this.passes.wordCount * 4 + this.passes.vertexBytes;
   }

   public boolean start() {
      this.passes.invalidate();
      CompatRecorder.flush();
      ArcCompat a = CompatRecorder.arc();
      if (a != null && a.markKeep()) {
         state(this.start);
         this.droppedAtStart = CompatRecorder.droppedTotal();
         return true;
      } else {
         return false;
      }
   }

   public String finish() {
      CompatRecorder.flush();
      ArcCompat a = CompatRecorder.arc();
      int dirty = CompatGl.dirty;
      state(this.end);
      String why = this.unknownChange();
      if (why == null && CompatRecorder.droppedTotal() != this.droppedAtStart) {
         why = "a draw was dropped";
      }

      if (why == null && (a == null || !a.keep(this.passes))) {
         why = "something else than plain draws was recorded";
      }

      if (why == null && !this.findGlint()) {
         why = "a texture matrix that is not the item glint's";
      }

      if (why != null) {
         this.passes.invalidate();
      } else {
         this.passes.align = this.align();
         this.passes.plan(this.start, GROUP_AT, GROUP_SIZE, dirty);
      }

      return why;
   }

   private int align() {
      int[] w = this.passes.words;
      int all = 4;

      for (int p = 0; p < this.passes.wordCount; p += w[p] >>> 16) {
         if ((w[p] & 65535) == 72) {
            int stride = CompatFormats.stride(w[p + 1]);
            int a = all;
            int b = stride;

            while (b != 0) {
               int r = a % b;
               a = b;
               b = r;
            }

            all = all / a * stride;
         }
      }

      return all;
   }

   public String mismatch() {
      return matches(this.start);
   }

   private static String matches(int[] from) {
      int[] w = T;
      CompatGl.rasterWords(w);

      for (int i = 0; i < 14; i++) {
         if (w[i] != from[0 + i]) {
            return "raster word " + i;
         }
      }

      CompatGl.currentWords(w, 0);

      for (int ix = 0; ix < 4; ix++) {
         if (w[ix] != from[14 + ix]) {
            return "colour";
         }
      }

      CompatGl.calledColor(w, 0);

      for (int ixx = 0; ixx < 4; ixx++) {
         if (w[ixx] != from[53 + ixx]) {
            return "colour asked for last";
         }
      }

      if (CompatGl.bound[0] == from[25] && CompatGl.activeUnit + 33984 == from[27]) {
         CompatGl.viewWords(w, 0);

         for (int ixxx = 0; ixxx < 8; ixxx++) {
            if (w[ixxx] != from[28 + ixxx]) {
               return "viewport or scissor";
            }
         }

         CompatGl.miscWords(w, 0);

         for (int ixxxx = 0; ixxxx < 17; ixxxx++) {
            if (w[ixxxx] != from[36 + ixxxx] && ixxxx != 16) {
               return "state word " + ixxxx;
            }
         }

         for (int s = 0; s < 4; s++) {
            float[] m = CompatGl.matrix(s);
            int o = CompatGl.matrixOffset(s);
            int at = 57 + s * 16;

            for (int ixxxxx = 0; ixxxxx < 16; ixxxxx++) {
               if (Float.floatToRawIntBits(m[o + ixxxxx]) != from[at + ixxxxx]) {
                  return "matrix " + s;
               }
            }
         }

         return null;
      } else {
         return "texture";
      }
   }

   private static void state(int[] out) {
      CompatGl.rasterWords(T);
      System.arraycopy(T, 0, out, 0, 14);
      CompatGl.currentWords(out, 14);
      CompatGl.textureWords(out, 25);
      CompatGl.viewWords(out, 28);
      CompatGl.miscWords(out, 36);
      CompatGl.calledColor(out, 53);

      for (int s = 0; s < 4; s++) {
         float[] m = CompatGl.matrix(s);
         int o = CompatGl.matrixOffset(s);

         for (int i = 0; i < 16; i++) {
            out[57 + s * 16 + i] = Float.floatToRawIntBits(m[o + i]);
         }
      }

      CompatGl.fogWords(T);
      System.arraycopy(T, 0, out, 121, 9);
      CompatGl.lightWords(T);
      System.arraycopy(T, 0, out, 130, 28);
   }

   private boolean differs(int from, int count) {
      for (int i = from; i < from + count; i++) {
         if (this.start[i] != this.end[i]) {
            return true;
         }
      }

      return false;
   }

   private String unknownChange() {
      this.leavesState = this.differs(0, 158);
      if (!this.leavesState) {
         return null;
      } else if (((this.start[0] ^ this.end[0]) & -8521696) != 0) {
         return "leaves state flags 0x" + Integer.toHexString((this.start[0] ^ this.end[0]) & -8521696);
      } else {
         for (int i : new int[]{5, 7, 10, 11, 12, 13}) {
            if (this.start[i] != this.end[i]) {
               return "leaves raster word " + i;
            }
         }

         if (this.start[26] != this.end[26] || this.start[27] != this.end[27]) {
            return "leaves another texture unit";
         } else if (this.differs(28, 8)) {
            return "leaves the viewport or scissor";
         } else {
            for (int ix = 0; ix < 17; ix++) {
               if (ix != 16 && this.start[36 + ix] != this.end[36 + ix]) {
                  return "leaves state word " + ix;
               }
            }

            if (this.differs(57, 64)) {
               return "leaves a matrix";
            } else {
               return this.differs(121, 9) ? "leaves the fog" : null;
            }
         }
      }
   }

   public boolean draw() {
      if (this.passes.wordCount == 0) {
         if (this.leavesState) {
            this.leaveState();
         }

         return true;
      } else {
         if (this.glintCount > 0) {
            this.glintAt(Features.CUSTOM_GLINT.clock());
         }

         int same = 0;
         int dirty = -1;
         if (INLINE && this.passes.inline) {
            same = this.same();
            dirty = CompatRecorder.append(this.passes, same);
         }

         if (dirty < 0) {
            CompatRecorder.flush();
            ArcCompat a = CompatRecorder.arc();
            if (a == null || !a.drawKept(this.passes)) {
               return false;
            }

            CompatRecorder.keptDraws(this.passes.draws);
         }

         if (this.leavesState) {
            this.leaveState();
         }

         if (dirty >= 0) {
            CompatGl.dirty = this.passes.dirtyAfter(dirty, same);
         }

         return true;
      }
   }

   private int same() {
      int same = 993;
      int[] w = T;
      CompatGl.fogWords(w);
      if (this.equal(w, 121, 9)) {
         same |= 2;
      }

      CompatGl.lightWords(w);
      if (this.equal(w, 130, 28)) {
         same |= 4;
      }

      CompatGl.currentWords(w, 0);
      if (this.equal(w, 14, 11)) {
         same |= 8;
      }

      CompatGl.textureWords(w, 0);
      if (this.equal(w, 25, 3)) {
         same |= 16;
      }

      return same;
   }

   private boolean equal(int[] w, int at, int count) {
      return Arrays.equals(w, 0, count, this.start, at, at + count);
   }

   private static float[] glintRotation(float degrees) {
      GlStateManager.matrixMode(5890);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      GlStateManager.scale(8.0F, 8.0F, 8.0F);
      GlStateManager.rotate(degrees, 0.0F, 0.0F, 1.0F);
      float[] out = new float[11];
      System.arraycopy(CompatGl.matrix(2), CompatGl.matrixOffset(2), out, 0, 11);
      GlStateManager.popMatrix();
      GlStateManager.matrixMode(5888);
      return out;
   }

   private boolean findGlint() {
      this.glintCount = 0;
      int[] w = this.passes.words;

      for (int p = 0; p < this.passes.wordCount; p += w[p] >>> 16) {
         if ((w[p] & 65535) == 71 && w[p + 1] == 2 && !identity(w, p + 2)) {
            if (glintRotation == null) {
               glintRotation = new float[][]{glintRotation(-50.0F), glintRotation(10.0F)};
            }

            int pass = same(w, p + 2, glintRotation[0]) ? 0 : (same(w, p + 2, glintRotation[1]) ? 1 : -1);
            if (pass < 0 || this.glintCount == this.glints.length) {
               return false;
            }

            this.glints[this.glintCount++] = (p + 2 + 12) * 2 + pass;
         }
      }

      return true;
   }

   private static boolean identity(int[] w, int at) {
      for (int i = 0; i < 16; i++) {
         if (w[at + i] != (i % 5 == 0 ? 1065353216 : 0)) {
            return false;
         }
      }

      return true;
   }

   private static boolean same(int[] w, int at, float[] rotation) {
      for (int i = 0; i < 11; i++) {
         if (w[at + i] != Float.floatToRawIntBits(rotation[i])) {
            return false;
         }
      }

      return w[at + 11] == 0 && w[at + 13] == 0 && w[at + 14] == 0 && w[at + 15] == 1065353216;
   }

   private void glintAt(long millis) {
      int first = Float.floatToRawIntBits(8.0F * ((float)(millis % 3000L) / 3000.0F / 8.0F));
      int second = Float.floatToRawIntBits(8.0F * -((float)(millis % 4873L) / 4873.0F / 8.0F));

      for (int i = 0; i < this.glintCount; i++) {
         this.passes.words[this.glints[i] >> 1] = (this.glints[i] & 1) == 0 ? first : second;
      }
   }

   private boolean end(int flag) {
      return (this.end[0] & flag) != 0;
   }

   private void leaveState() {
      int[] s = this.start;
      int[] e = this.end;
      int flags = s[0] ^ e[0];
      if (flags != 0) {
         this.leaveFlags(flags);
      }

      if (s[1] != e[1] || s[2] != e[2] || s[3] != e[3] || s[4] != e[4]) {
         GlStateManager.tryBlendFuncSeparate(e[1], e[2], e[3], e[4]);
      }

      if (s[6] != e[6]) {
         GlStateManager.depthFunc(e[6]);
      }

      if (s[8] != e[8] || s[9] != e[9]) {
         GlStateManager.alphaFunc(e[8], Float.intBitsToFloat(e[9]));
      }

      if (s[25] != e[25]) {
         GlStateManager.bindTexture(e[25]);
      }

      GlStateManager.resetColor();
      float r = Float.intBitsToFloat(e[53]);
      if (r == r) {
         GlStateManager.color(r, Float.intBitsToFloat(e[54]), Float.intBitsToFloat(e[55]), Float.intBitsToFloat(e[56]));
      }

      CompatGl.leaveCurrent(s, e, 14, e[52]);
      if (this.differs(130, 28)) {
         CompatGl.leaveLights(e, 130);
      }
   }

   private void leaveFlags(int changed) {
      if ((changed & 1) != 0) {
         if (this.end(1)) {
            GlStateManager.enableBlend();
         } else {
            GlStateManager.disableBlend();
         }
      }

      if ((changed & 2) != 0) {
         if (this.end(2)) {
            GlStateManager.enableDepth();
         } else {
            GlStateManager.disableDepth();
         }
      }

      if ((changed & 4) != 0) {
         GlStateManager.depthMask(this.end(4));
      }

      if ((changed & 8) != 0) {
         if (this.end(8)) {
            GlStateManager.enableCull();
         } else {
            GlStateManager.disableCull();
         }
      }

      if ((changed & 16) != 0) {
         if (this.end(16)) {
            GlStateManager.enableAlpha();
         } else {
            GlStateManager.disableAlpha();
         }
      }

      if ((changed & 64) != 0) {
         if (this.end(64)) {
            GlStateManager.enableLighting();
         } else {
            GlStateManager.disableLighting();
         }
      }

      if ((changed & 128) != 0) {
         if (this.end(128)) {
            GlStateManager.enableLight(0);
         } else {
            GlStateManager.disableLight(0);
         }
      }

      if ((changed & 256) != 0) {
         if (this.end(256)) {
            GlStateManager.enableLight(1);
         } else {
            GlStateManager.disableLight(1);
         }
      }

      if ((changed & 512) != 0) {
         if (this.end(512)) {
            GlStateManager.enableColorMaterial();
         } else {
            GlStateManager.disableColorMaterial();
         }
      }

      if ((changed & 1024) != 0) {
         if (this.end(1024)) {
            GlStateManager.enableTexture2D();
         } else {
            GlStateManager.disableTexture2D();
         }
      }

      if ((changed & 131072) != 0) {
         if (this.end(131072)) {
            GlStateManager.enableRescaleNormal();
         } else {
            GlStateManager.disableRescaleNormal();
         }
      }

      if ((changed & 8388608) != 0) {
         CompatGl.driverFlags = this.end[0] & 8388608;
      }
   }

   static void meshMade(int mesh, int format, int primitive, byte[] data) {
   }

   public String compare(KeptDraws now) {
      if (this.glintCount != now.glintCount) {
         return "glint: kept " + this.glintCount + ", now " + now.glintCount;
      } else {
         this.glintAt(0L);
         now.glintAt(0L);
         String why = differ(digest(this.passes), digest(now.passes));
         if (why != null) {
            return why;
         } else {
            int[] left = this.stateAfter(now.start);

            for (int i = 0; i < 158; i++) {
               if (left[i] != now.end[i]) {
                  return "state left, word " + i + ": by the copy 0x" + Integer.toHexString(left[i]) + ", by the code 0x" + Integer.toHexString(now.end[i]);
               }
            }

            return null;
         }
      }
   }

   private static String differ(List<long[]> a, List<long[]> b) {
      for (int i = 0; i < Math.min(a.size(), b.size()); i++) {
         long[] x = a.get(i);
         long[] y = b.get(i);

         for (int j = PARTS.length - 1; j >= 0; j--) {
            if (x[j] != y[j]) {
               return PARTS[j] + ": run " + i + " of " + a.size() + " (now " + b.size() + "), vertices " + x[1] + " and " + y[1];
            }
         }
      }

      return a.size() != b.size() ? "number of runs: kept " + a.size() + ", now " + b.size() : null;
   }

   static void appendsAt(int[] pass) {
      appendedAt = pass.length;
      wrongBefore = CompatGl.dirty == 1023 ? null : passState(pass);
   }

   public String drawChecked() {
      appendedAt = -1;
      if (!this.draw()) {
         return "not drawn";
      } else if (this.passes.wordCount == 0) {
         return null;
      } else if (appendedAt < 0) {
         return "drawn as passes of its own";
      } else if (wrongBefore != null) {
         return "before the copy, " + wrongBefore;
      } else {
         int[] pass = CompatRecorder.arc().openWords();
         if (pass == null) {
            return "pass closed";
         } else {
            String why = differ(digest(this.passes), digest(pass, pass.length, appendedAt, this.passes.vertices, this.passes.vertexBase));
            return why != null ? "in the pass, " + why : passState(pass);
         }
      }
   }

   private static String passState(int[] pass) {
      int[] at = new int[10];
      int p = 0;

      while (p < pass.length) {
         int g = pass[p] >>> 16 > 1 ? KeptPasses.group(pass[p] & 65535, pass[p + 1]) : 0;
         if (g != 0) {
            at[Integer.numberOfTrailingZeros(g)] = p + (g >= 64 ? 2 : 1);
         }

         p += pass[p] >>> 16;
      }

      int[] now = new int[158];
      state(now);

      for (int i = 0; i < at.length; i++) {
         if ((CompatGl.dirty & 1 << i) == 0) {
            int n = i == 4 ? 2 : GROUP_SIZE[i];

            for (int j = 0; j < n; j++) {
               if (at[i] == 0 || pass[at[i] + j] != now[GROUP_AT[i] + j]) {
                  return "group "
                     + i
                     + ": word "
                     + j
                     + (
                        at[i] == 0
                           ? " never written"
                           : " is 0x" + Integer.toHexString(pass[at[i] + j]) + ", should be 0x" + Integer.toHexString(now[GROUP_AT[i] + j])
                     );
               }
            }
         }
      }

      return null;
   }

   private int[] stateAfter(int[] before) {
      int[] w = (int[])before.clone();
      if (!this.leavesState) {
         return w;
      } else {
         int flags = this.start[0] ^ this.end[0];
         w[0] = w[0] & ~flags | this.end[0] & flags;
         if (this.differs(1, 4)) {
            System.arraycopy(this.end, 1, w, 1, 4);
         }

         if (this.differs(6, 1)) {
            w[6] = this.end[6];
         }

         if (this.differs(8, 2)) {
            System.arraycopy(this.end, 8, w, 8, 2);
         }

         if (this.differs(25, 1)) {
            w[25] = this.end[25];
         }

         System.arraycopy(this.end, 14, w, 14, 4);

         for (int i = 18; i < 25; i++) {
            if (this.start[i] != this.end[i]) {
               w[i] = this.end[i];
            }
         }

         System.arraycopy(this.end, 53, w, 53, 4);
         w[52] = this.end[52];
         if (this.differs(130, 28)) {
            System.arraycopy(this.end, 130, w, 130, 28);
         }

         return w;
      }
   }

   private static long mix(long h, long v) {
      h = (h ^ v) * -7046029254386353131L;
      return h ^ h >>> 29;
   }

   private static long hash(int[] w, int at, int count) {
      long h = count;

      for (int i = 0; i < count; i++) {
         h = mix(h, w[at + i]);
      }

      return h;
   }

   private static List<long[]> digest(KeptPasses k) {
      return digest(k.words, k.wordCount, 0, k.vertices, k.vertexBase);
   }

   private static List<long[]> digest(int[] w, int words, int first, byte[] vertices, int vertexBase) {
      List<long[]> out = new ArrayList<>();
      long raster = 0L;
      long fog = 0L;
      long lights = 0L;
      long colour = 0L;
      long normal = 0L;
      long uv = 0L;
      long lmap = 0L;
      long view = 0L;
      long overlay = 0L;
      int flags = 0;
      int tex0 = 0;
      int tex1 = 0;
      long[] matrix = new long[4];
      int p = 0;

      while (p < words) {
         label156: {
            byte[] data;
            int format;
            int primitive;
            int from;
            int count;
            switch (w[p] & 65535) {
               case 1:
                  overlay = 0L;
                  break label156;
               case 65:
                  raster = hash(w, p + 1, 14);
                  flags = w[p + 1];
                  break label156;
               case 66:
                  fog = hash(w, p + 1, 9);
                  break label156;
               case 67:
                  lights = hash(w, p + 1, 28);
                  break label156;
               case 68:
                  colour = hash(w, p + 1, 4);
                  normal = hash(w, p + 5, 3);
                  uv = hash(w, p + 8, 2);
                  lmap = hash(w, p + 10, 2);
                  break label156;
               case 69:
                  tex0 = w[p + 1];
                  tex1 = w[p + 2];
                  break label156;
               case 70:
                  view = hash(w, p + 1, 8);
                  break label156;
               case 71:
                  matrix[w[p + 1] & 3] = hash(w, p + 2, 16);
                  break label156;
               case 72:
                  data = vertices;
                  format = w[p + 1];
                  primitive = w[p + 2];
                  from = w[p + 3] - vertexBase;
                  count = w[p + 4];
                  break;
               case 73:
                  KeptDraws.Mesh m = MESHES.get(w[p + 1]);
                  data = m == null ? new byte[0] : m.data;
                  format = m == null ? 12 : m.format;
                  primitive = m == null ? -w[p + 1] : m.primitive;
                  from = w[p + 2] * CompatFormats.stride(format);
                  count = w[p + 3];
                  break;
               case 76:
                  overlay = hash(w, p + 1, 5);
                  break label156;
               case 79:
                  data = new byte[0];
                  format = 12;
                  primitive = -((int)hash(w, p + 1, (w[p] >>> 16) - 1));
                  from = 0;
                  count = 0;
                  break;
               default:
                  break label156;
            }

            if (p >= first) {
               int attribs = CompatFormats.attribs(format);
               boolean lit = (flags & 64) != 0;
               boolean t0 = (flags & 1024) != 0;
               boolean t1 = (flags & 2048) != 0;
               long[] run = new long[]{
                  0L,
                  count,
                  (long)format << 32 | primitive & 4294967295L,
                  raster,
                  (flags & 32) != 0 ? fog : 0L,
                  lit ? lights : 0L,
                  (attribs & 1) == 0 ? colour : 0L,
                  lit && (attribs & 8) == 0 ? normal : 0L,
                  t0 && (attribs & 2) == 0 ? uv : 0L,
                  t1 && (attribs & 4) == 0 ? lmap : 0L,
                  mix(t0 ? tex0 : 0L, t1 ? tex1 : 0L),
                  view,
                  matrix[0],
                  matrix[1],
                  t0 ? matrix[2] : 0L,
                  overlay
               };
               long[] last = out.isEmpty() ? null : out.get(out.size() - 1);
               boolean list = primitive == 7 || primitive == 4 || primitive == 1;
               if (last != null && list && Arrays.equals(last, 2, PARTS.length, run, 2, PARTS.length)) {
                  run = last;
                  last[1] += count;
               } else {
                  out.add(run);
               }

               int bytes = Math.min(count * CompatFormats.stride(format), data.length - from);

               for (int i = 0; i < bytes; i++) {
                  run[0] = mix(run[0], data[from + i]);
               }
            }
         }

         p += w[p] >>> 16;
      }

      return out;
   }

   private record Mesh(int format, int primitive, byte[] data) {
   }
}
