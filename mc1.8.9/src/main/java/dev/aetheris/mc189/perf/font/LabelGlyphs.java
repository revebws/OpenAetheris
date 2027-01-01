package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.mixin.fontbatch.TextureUtilFontBatchInvoker;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;

public final class LabelGlyphs extends LinkedHashMap<String, LabelGlyphs.Run> {
   public static final int DYNAMIC = 0;
   public static final int SHEET = 1;
   public static final int EXTENDED = 2;
   private static final boolean AB = Boolean.getBoolean("aetheris.diag.labelPagesAB");
   private static final boolean PAGES = !Boolean.getBoolean("aetheris.disableLabelPages");
   public static final boolean VERIFY = Boolean.getBoolean("aetheris.diag.labelPagesCheck");
   private static int row;
   public static long hits;
   public static long misses;
   public static long checks;
   public static long mismatches;
   public static final boolean REASONS = Boolean.getBoolean("aetheris.diag.labelReasons");
   public static long cached;
   public static long busy;
   public static long dynamic;
   public static long pagesOff;
   public static long fresh;
   public static long moved;
   public static long puts;
   public static int largest;
   public static int releases;
   private static final C_22168528[] memoLocation = new C_22168528[4];
   private static final C_65241354[] memoTexture = new C_65241354[4];
   private static int memoNext;
   private static C_22168528 boundPage;
   private static int boundName;

   public static String reasons() {
      String s = "," + cached + "," + busy + "," + dynamic + "," + pagesOff + "," + fresh + "," + moved + "," + puts + "," + largest;
      puts = 0L;
      moved = 0L;
      fresh = 0L;
      pagesOff = 0L;
      dynamic = 0L;
      busy = 0L;
      cached = 0L;
      largest = 0;
      return s;
   }

   public static boolean pages() {
      return PAGES && (!AB || row >= 5 && row < 15);
   }

   public static void nextRow() {
      row = (row + 1) % 20;
   }

   public static void resetTextureMemo() {
      Arrays.fill(memoLocation, null);
      Arrays.fill(memoTexture, null);
      memoNext = 0;
      boundPage = null;
   }

   public static void forgetBound() {
      boundPage = null;
   }

   static void bindLabelTexture(C_82920792 manager, C_22168528 location) {
      C_22168528[] keys = memoLocation;
      C_65241354 t = null;

      for (int i = 0; i < keys.length; i++) {
         if (keys[i] == location) {
            t = memoTexture[i];
            break;
         }
      }

      if (t == null) {
         t = manager.m_17123242(location);
         if (t == null) {
            manager.m_69671809(location);
            return;
         }

         int slot = memoNext;
         memoNext = slot + 1 & 3;
         keys[slot] = location;
         memoTexture[slot] = t;
      }

      TextureUtilFontBatchInvoker.aetheris$bindTexture(t.m_94041999());
   }

   public LabelGlyphs() {
      super(128, 0.75F, true);
   }

   @Override
   protected boolean removeEldestEntry(Entry<String, LabelGlyphs.Run> eldest) {
      if (this.size() <= 192) {
         return false;
      } else {
         eldest.getValue().release();
         return true;
      }
   }

   public LabelGlyphs.Run put(String key, LabelGlyphs.Run value) {
      LabelGlyphs.Run previous = super.put(key, value);
      if (previous != null && previous != value) {
         previous.release();
      }

      return previous;
   }

   @Override
   public void clear() {
      for (LabelGlyphs.Run run : this.values()) {
         run.release();
      }

      super.clear();
   }

   public static int kind(String text, boolean decorations) {
      if (text.length() > 96) {
         return 0;
      } else {
         int kind = text.length() > 64 ? 2 : 1;

         for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == 167 && i + 1 < text.length()) {
               char code = Character.toLowerCase(text.charAt(++i));
               if ("0123456789abcdeflor".indexOf(code) < 0 && (!decorations || code != 'm' && code != 'n')) {
                  return 0;
               }
            } else {
               if (c < ' ' || c == 304 || Character.isSurrogate(c) && c != '\udffe') {
                  return 0;
               }

               if (c > '~') {
                  kind = 2;
               }
            }
         }

         return kind;
      }
   }

   public interface Font {
      LabelGlyphs.Run aetheris$drawLabel(String var1, LabelGlyphs.Run var2, int var3, int var4, int var5);

      LabelGlyphs.Run aetheris$labelRun(String var1);

      boolean aetheris$labelsReady();

      C_82920792 aetheris$textures();

      boolean aetheris$labelsKept();

      void aetheris$labelsEnd(int var1);

      int aetheris$textState();

      LabelGlyphs.Run aetheris$joinTexts(String[] var1, int[] var2, int[] var3, int[] var4, boolean[] var5, int var6);

      void aetheris$drawJoined(LabelGlyphs.Run var1);

      void aetheris$drawShown(String var1, int var2, int var3, int var4, boolean var5);
   }

   private record Part(C_22168528 texture, byte[] vertices) {
   }

   private static final class Pile {
      final C_22168528 page;
      int quads;
      private float[] boxes = new float[32];
      private int n;
      private int part = -1;

      Pile(C_22168528 page) {
         this.page = page;
      }

      boolean touches(float x0, float y0, float x1, float y1) {
         float[] b = this.boxes;

         for (int i = 0; i < this.n; i += 4) {
            if (x0 < b[i + 2] && x1 > b[i] && y0 < b[i + 3] && y1 > b[i + 1]) {
               return true;
            }
         }

         return false;
      }

      void add(int from, float x0, float y0, float x1, float y1) {
         this.quads++;
         if (from != this.part) {
            this.part = from;
            if (this.n == this.boxes.length) {
               this.boxes = Arrays.copyOf(this.boxes, this.n * 2);
            }

            this.boxes[this.n] = x0;
            this.boxes[this.n + 1] = y0;
            this.boxes[this.n + 2] = x1;
            this.boxes[this.n + 3] = y1;
            this.n += 4;
         } else {
            float[] b = this.boxes;
            b[this.n - 4] = Math.min(b[this.n - 4], x0);
            b[this.n - 3] = Math.min(b[this.n - 3], y0);
            b[this.n - 2] = Math.max(b[this.n - 2], x1);
            b[this.n - 1] = Math.max(b[this.n - 1], y1);
         }
      }
   }

   public static final class Run {
      private LabelGlyphs.Part[] parts;
      private int count;
      private int uses;
      private int mesh;
      private long epoch;
      private ByteBuffer source;
      public int lastColor;
      public int x;
      public int y;
      public final boolean extended;
      public boolean decorated;
      public int color;
      public int width;
      public int baseColor;
      public int textColor;
      public int styles;
      public int conflicts;
      public boolean shadow;
      public boolean recorded;
      public boolean setsTextColor;
      public float endX;
      public float endY;
      public float red;
      public float green;
      public float blue;
      public float alpha;
      public LabelGlyphs.Run opaque;
      public boolean dead;
      public boolean kept;
      private C_22168528 pairPage;
      private long pairEpoch;
      private int pairMesh;
      private int pairQuads;
      private int pairOpaqueMesh;
      private int pairOpaqueQuads;
      private ByteBuffer pairSource;
      public int pairColor;

      public boolean sameEnd(LabelGlyphs.Run other) {
         return this.width == other.width
            && this.baseColor == other.baseColor
            && this.styles == other.styles
            && this.setsTextColor == other.setsTextColor
            && (!this.setsTextColor || this.textColor == other.textColor)
            && Float.compare(this.endX, other.endX) == 0
            && Float.compare(this.endY, other.endY) == 0
            && Float.compare(this.red, other.red) == 0
            && Float.compare(this.green, other.green) == 0
            && Float.compare(this.blue, other.blue) == 0
            && Float.compare(this.alpha, other.alpha) == 0;
      }

      public Run(int x, int y, boolean extended) {
         this.x = x;
         this.y = y;
         this.extended = extended;
      }

      public void retarget(int x, int y) {
         if (this.count != 0) {
            throw new IllegalStateException("recorded run");
         } else {
            this.x = x;
            this.y = y;
         }
      }

      public boolean pairAt(int x, int y) {
         return this.pairPage != null && this.x == x && this.y == y && this.pairEpoch == CompatRecorder.meshEpoch() && !this.dead;
      }

      public void pair() {
         LabelGlyphs.Run o = this.opaque;
         if (this.count == 1
            && o != null
            && o.count == 1
            && !this.extended
            && !this.decorated
            && !o.extended
            && !o.decorated
            && o.x == this.x
            && o.y == this.y
            && this.parts[0].texture == o.parts[0].texture
            && this.ready()
            && o.ready()) {
            this.pairEpoch = this.epoch;
            this.pairMesh = this.mesh;
            this.pairQuads = this.parts[0].vertices.length / 20;
            this.pairOpaqueMesh = o.mesh;
            this.pairOpaqueQuads = o.parts[0].vertices.length / 20;
            this.pairSource = o.source;
            this.pairColor = o.lastColor;
            this.pairPage = this.parts[0].texture;
         }
      }

      private void unpair() {
         this.pairPage = null;
         this.pairSource = null;
      }

      public boolean replayPair(C_82920792 manager) {
         if (LabelGlyphs.boundPage != this.pairPage) {
            LabelGlyphs.bindLabelTexture(manager, this.pairPage);
            LabelGlyphs.boundName = CompatRecorder.labelTexture();
            LabelGlyphs.boundPage = this.pairPage;
         }

         if (LabelGlyphs.boundName < 0) {
            return false;
         } else {
            int[] p = CompatRecorder.labelParts;
            p[0] = LabelGlyphs.boundName;
            p[1] = this.pairMesh;
            p[2] = 0;
            p[3] = this.pairQuads;
            p[4] = LabelGlyphs.boundName;
            p[5] = this.pairOpaqueMesh;
            p[6] = 0;
            p[7] = this.pairOpaqueQuads;
            if (LabelKeep.CHECK) {
               int[] kept = Arrays.copyOf(p, 8);
               LabelGlyphs.Run o = this.opaque;
               int k = o == null ? -1 : this.putParts(manager, 0);
               k = k < 0 ? -1 : o.putParts(manager, k);
               LabelKeep.check(
                  k == 8
                     && Arrays.equals(kept, Arrays.copyOf(p, 8))
                     && o.source == this.pairSource
                     && o.lastColor == this.pairColor
                     && this.ready()
                     && o.ready(),
                  "a label's command"
               );
            }

            return CompatRecorder.label(1, 1, this.pairSource);
         }
      }

      void append(C_22168528 texture, byte[] data) {
         this.unpair();
         if (this.parts == null) {
            this.parts = new LabelGlyphs.Part[1];
         }

         if (this.count == this.parts.length) {
            this.parts = Arrays.copyOf(this.parts, this.count * 2);
         }

         this.parts[this.count++] = new LabelGlyphs.Part(texture, data);
      }

      public boolean ready() {
         return this.mesh > 0 && this.epoch == CompatRecorder.meshEpoch() && this.count > 0;
      }

      public void replayFast(C_82920792 manager) {
         int first = 0;

         for (int i = 0; i < this.count; i++) {
            LabelGlyphs.Part part = this.parts[i];
            int n = part.vertices.length / 20;
            LabelGlyphs.bindLabelTexture(manager, part.texture);
            if (CompatRecorder.labelMesh(this.mesh, first, n, this.source)) {
               if (LabelStream.TRACE) {
                  LabelStream.reused++;
                  LabelStream.saved = LabelStream.saved + part.vertices.length;
               }
            } else {
               if (LabelStream.TRACE) {
                  LabelStream.errors++;
                  LabelStream.dynamic = LabelStream.dynamic + part.vertices.length;
               }

               C_37925375.m_46595713();
               GlyphBatch.replay(manager, part.texture, part.vertices);
               GlyphBatch.flush();
            }

            first += n;
         }
      }

      public boolean replayLabel(C_82920792 manager, LabelGlyphs.Run opaque) {
         if (this.count != 0 && this.count <= 32 && opaque.count != 0 && opaque.count <= 32) {
            int k = this.putParts(manager, 0);
            if (k >= 0 && opaque.putParts(manager, k) >= 0 && CompatRecorder.label(this.count, opaque.count, opaque.source)) {
               if (LabelStream.TRACE) {
                  LabelStream.reused = LabelStream.reused + (this.count + opaque.count);

                  for (int i = 0; i < this.count; i++) {
                     LabelStream.saved = LabelStream.saved + this.parts[i].vertices.length;
                  }

                  for (int i = 0; i < opaque.count; i++) {
                     LabelStream.saved = LabelStream.saved + opaque.parts[i].vertices.length;
                  }
               }

               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      private int putParts(C_82920792 manager, int k) {
         int[] p = CompatRecorder.labelParts;
         int first = 0;

         for (int i = 0; i < this.count; i++) {
            LabelGlyphs.Part part = this.parts[i];
            int n = part.vertices.length / 20;
            LabelGlyphs.bindLabelTexture(manager, part.texture);
            int texture = CompatRecorder.labelTexture();
            if (texture < 0) {
               return -1;
            }

            p[k++] = texture;
            p[k++] = this.mesh;
            p[k++] = first;
            p[k++] = n;
            first += n;
         }

         return k;
      }

      public int keptParts(C_82920792 manager, int[] out, int at) {
         if (this.count > 32) {
            return -1;
         } else {
            int first = 0;

            for (int i = 0; i < this.count; i++) {
               C_65241354 page = manager.m_17123242(this.parts[i].texture);
               if (page == null) {
                  return -1;
               }

               int n = this.parts[i].vertices.length / 20;
               out[at++] = page.m_94041999();
               out[at++] = this.mesh;
               out[at++] = first;
               out[at++] = n;
               first += n;
            }

            return at;
         }
      }

      public void bindLast(C_82920792 manager) {
         LabelGlyphs.forgetBound();
         LabelGlyphs.bindLabelTexture(manager, this.parts[this.count - 1].texture);
      }

      public ByteBuffer source() {
         return this.source;
      }

      public int vertices() {
         int n = 0;

         for (int i = 0; i < this.count; i++) {
            n += this.parts[i].vertices.length / 20;
         }

         return n;
      }

      public void replay(C_82920792 manager) {
         if (LabelStream.enabled() && this.count > 0 && CompatRecorder.canReplayGlyphs() && this.resident()) {
            int first = 0;

            for (int i = 0; i < this.count; i++) {
               LabelGlyphs.Part part = this.parts[i];
               int n = part.vertices.length / 20;
               manager.m_69671809(part.texture);
               if (CompatRecorder.tryGlyphRange(this.mesh, first, n, this.source)) {
                  C_37925375.m_46595713();
                  if (LabelStream.TRACE) {
                     LabelStream.reused++;
                     LabelStream.saved = LabelStream.saved + part.vertices.length;
                  }
               } else {
                  if (LabelStream.TRACE) {
                     LabelStream.errors++;
                     LabelStream.dynamic = LabelStream.dynamic + part.vertices.length;
                  }

                  GlyphBatch.replay(manager, part.texture, part.vertices);
                  GlyphBatch.flush();
               }

               first += n;
            }
         } else {
            for (int i = 0; i < this.count; i++) {
               LabelGlyphs.Part part = this.parts[i];
               if (LabelStream.TRACE) {
                  LabelStream.dynamic = LabelStream.dynamic + part.vertices.length;
               }

               GlyphBatch.replay(manager, part.texture, part.vertices);
            }
         }
      }

      private boolean resident() {
         if (this.epoch != CompatRecorder.meshEpoch()) {
            this.mesh = this.uses = 0;
            this.source = null;
            this.epoch = CompatRecorder.meshEpoch();
         }

         if (this.mesh != 0) {
            return this.mesh > 0;
         } else if (++this.uses >= 8 && LabelStream.reserve()) {
            int bytes = 0;

            for (int i = 0; i < this.count; i++) {
               bytes += this.parts[i].vertices.length;
            }

            byte[] data = this.count == 1 ? this.parts[0].vertices : new byte[bytes];
            if (this.count > 1) {
               int offset = 0;

               for (int i = 0; i < this.count; i++) {
                  byte[] page = this.parts[i].vertices;
                  System.arraycopy(page, 0, data, offset, page.length);
                  offset += page.length;
               }
            }

            this.mesh = CompatRecorder.meshCreate(12, 7, data, bytes / 20);
            if (this.mesh <= 0) {
               this.mesh = -1;
               return false;
            } else {
               this.source = ByteBuffer.wrap(data).order(ByteOrder.nativeOrder());
               if (LabelStream.TRACE) {
                  LabelStream.meshes++;
                  LabelStream.uploads += bytes;
               }

               return true;
            }
         } else {
            return false;
         }
      }

      public void residentSoon() {
         this.uses = 8;
      }

      public int draws() {
         return this.count;
      }

      C_22168528 page(int draw) {
         return this.parts[draw].texture;
      }

      byte[] quads(int draw) {
         return this.parts[draw].vertices;
      }

      public void join() {
         if (this.count >= 2) {
            int quads = this.vertices() / 4;
            int[] to = new int[quads];
            LabelGlyphs.Pile[] piles = new LabelGlyphs.Pile[4];
            int n = 0;
            int q = 0;

            for (int i = 0; i < this.count; i++) {
               C_22168528 page = this.parts[i].texture;
               ByteBuffer b = ByteBuffer.wrap(this.parts[i].vertices).order(ByteOrder.nativeOrder());

               for (int at = 0; at < this.parts[i].vertices.length; q++) {
                  float x0 = Float.POSITIVE_INFINITY;
                  float y0 = x0;
                  float x1 = Float.NEGATIVE_INFINITY;
                  float y1 = x1;

                  for (int v = at; v < at + 80; v += 20) {
                     float x = b.getFloat(v);
                     float y = b.getFloat(v + 4);
                     x0 = Math.min(x0, x);
                     y0 = Math.min(y0, y);
                     x1 = Math.max(x1, x);
                     y1 = Math.max(y1, y);
                  }

                  int k = -1;

                  for (int j = n - 1; j >= 0; j--) {
                     if (piles[j].page.equals(page)) {
                        k = j;
                     }

                     if (piles[j].touches(x0, y0, x1, y1)) {
                        break;
                     }
                  }

                  if (k < 0) {
                     if (n == piles.length) {
                        piles = Arrays.copyOf(piles, n * 2);
                     }

                     k = n++;
                     piles[k] = new LabelGlyphs.Pile(page);
                  }

                  piles[k].add(i, x0, y0, x1, y1);
                  to[q] = k;
                  at += 80;
               }
            }

            byte[][] data = new byte[n][];
            int[] filled = new int[n];

            for (int k = 0; k < n; k++) {
               data[k] = new byte[piles[k].quads * 80];
            }

            q = 0;

            for (int i = 0; i < this.count; i++) {
               for (int at = 0; at < this.parts[i].vertices.length; at += 80) {
                  int k = to[q++];
                  System.arraycopy(this.parts[i].vertices, at, data[k], filled[k], 80);
                  filled[k] += 80;
               }
            }

            LabelGlyphs.Part[] joined = new LabelGlyphs.Part[n];

            for (int k = 0; k < n; k++) {
               joined[k] = new LabelGlyphs.Part(piles[k].page, data[k]);
            }

            this.parts = joined;
            this.count = n;
         }
      }

      public void release() {
         if (this.kept) {
            LabelGlyphs.releases++;
         }

         if (this.mesh > 0) {
            CompatRecorder.retireMesh(this.mesh, this.epoch);
            if (LabelStream.TRACE) {
               LabelStream.retired++;
            }
         }

         this.mesh = this.uses = 0;
         this.source = null;
         this.dead = true;
         this.unpair();
         if (this.opaque != null) {
            this.opaque.release();
            this.opaque = null;
         }
      }

      public void keepOpaque(LabelGlyphs.Run pass) {
         this.unpair();
         if (this.opaque != null && this.opaque != pass) {
            this.opaque.release();
         }

         this.opaque = pass;
      }

      public boolean matches(LabelGlyphs.Run other) {
         if (this.count == other.count && this.lastColor == other.lastColor) {
            for (int i = 0; i < this.count; i++) {
               if (!this.parts[i].texture.equals(other.parts[i].texture) || !Arrays.equals(this.parts[i].vertices, other.parts[i].vertices)) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }
}
