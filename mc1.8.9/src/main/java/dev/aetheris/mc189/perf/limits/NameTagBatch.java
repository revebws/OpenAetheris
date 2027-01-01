package dev.aetheris.mc189.perf.limits;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.ParallelEntities;
import dev.aetheris.mc189.arc.SceneTagCheck;
import dev.aetheris.mc189.arc.SceneTags;
import dev.aetheris.mc189.arc.TickScene;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.diag.FrameCost;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.font.FontGate;
import dev.aetheris.mc189.perf.font.GlyphBatch;
import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.font.LabelKeep;
import dev.aetheris.mc189.perf.font.LabelStream;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.perf.vertex.QuadData;
import dev.aetheris.mc189.perf.vertex.QuadWriter;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class NameTagBatch {
   private static final int FAINT_TEXT = 553648127;
   private static final boolean CACHE = Opt.enabled("labelcache");
   private static final boolean SCENE = Opt.tickSceneRequested() && SceneTags.ON;
   private static final float[] basis = new float[12];
   private static boolean active;
   private static int count;
   private static String[] text = new String[64];
   private static LabelGlyphs.Run[] runs = new LabelGlyphs.Run[64];
   private static LabelKeep.Holder[] owner = new LabelKeep.Holder[64];
   private static int batches;
   private static int[] halfWidth = new int[64];
   private static float[] posX = new float[64];
   private static float[] posY = new float[64];
   private static float[] posZ = new float[64];
   private static float[] lightX = new float[64];
   private static float[] lightY = new float[64];
   private static float[] dist = new float[64];
   private static long[] order = new long[64];
   private static int serial;
   private static int[] serialOf = new int[64];
   private static int[] placeOf = new int[64];
   private static float bgAlpha = 0.25F;
   private static int bgPacked = 1056964608;
   private static float lastLightX = 240.0F;
   private static float lastLightY = 240.0F;
   private static final float SCALE = 0.02666667F;
   private static final NameTagBatch.Flush FLUSH = new NameTagBatch.Flush();

   private NameTagBatch() {
   }

   public static void onLightmapCoords(float x, float y) {
      lastLightX = x;
      lastLightY = y;
   }

   public static void begin() {
      active = true;
      count = 0;
      serial = 0;
   }

   public static void end() {
      active = false;
      count = 0;
   }

   public static boolean isActive() {
      return active;
   }

   public static boolean record(C_32232284 rm, C_42232651 entity, String str, double x, double y, double z, int maxDistance) {
      if (ParallelEntities.ON && ParallelEntities.onHelper()) {
         return ParallelEntities.helperBatch() && ParallelEntities.label(rm, entity, str, x, y, z, maxDistance);
      } else if (!active) {
         return false;
      } else {
         double d = entity.m_10588239(rm.f_95552023);
         if (d > maxDistance * maxDistance) {
            return true;
         } else if (SCENE && SceneTags.taking) {
            SceneTags.take(str, Features.NICK_HIDER.apply(str), x, y, z, d);
            return true;
         } else {
            int i = count;
            if (i == text.length) {
               grow();
            }

            text[i] = Features.NICK_HIDER.apply(str);
            if (LabelKeep.ON) {
               owner[i] = (LabelKeep.Holder)entity;
            }

            posX[i] = (float)x + 0.0F;
            posY[i] = (float)y + entity.f_80245663 + 0.5F;
            posZ[i] = (float)z;
            lightX[i] = lastLightX;
            lightY[i] = lastLightY;
            dist[i] = (float)d;
            if (SCENE) {
               serialOf[i] = nextSerial();
               if (TickScene.COUNT) {
                  SceneTags.countToday(entity);
               }
            }

            count = i + 1;
            return true;
         }
      }
   }

   public static int nextSerial() {
      return serial++;
   }

   public static boolean keepsRuns() {
      return CACHE;
   }

   public static void append(String str, float x, float y, float z, float lx, float ly, float distSq) {
      int i = count;
      if (i == text.length) {
         grow();
      }

      text[i] = Features.NICK_HIDER.apply(str);
      posX[i] = x;
      posY[i] = y;
      posZ[i] = z;
      lightX[i] = lx;
      lightY[i] = ly;
      dist[i] = distSq;
      if (SCENE) {
         serialOf[i] = nextSerial();
      }

      count = i + 1;
   }

   public static int size() {
      return count;
   }

   public static boolean sameAs(int i, String str, float x, float y, float z, float lx, float ly, float distSq) {
      return i < count
         && Objects.equals(text[i], Features.NICK_HIDER.apply(str))
         && Float.floatToRawIntBits(posX[i]) == Float.floatToRawIntBits(x)
         && Float.floatToRawIntBits(posY[i]) == Float.floatToRawIntBits(y)
         && Float.floatToRawIntBits(posZ[i]) == Float.floatToRawIntBits(z)
         && Float.floatToRawIntBits(lightX[i]) == Float.floatToRawIntBits(lx)
         && Float.floatToRawIntBits(lightY[i]) == Float.floatToRawIntBits(ly)
         && Float.floatToRawIntBits(dist[i]) == Float.floatToRawIntBits(distSq);
   }

   private static void grow() {
      int cap = text.length * 2;
      text = Arrays.copyOf(text, cap);
      runs = Arrays.copyOf(runs, cap);
      owner = Arrays.copyOf(owner, cap);
      halfWidth = Arrays.copyOf(halfWidth, cap);
      posX = Arrays.copyOf(posX, cap);
      posY = Arrays.copyOf(posY, cap);
      posZ = Arrays.copyOf(posZ, cap);
      lightX = Arrays.copyOf(lightX, cap);
      lightY = Arrays.copyOf(lightY, cap);
      dist = Arrays.copyOf(dist, cap);
      order = Arrays.copyOf(order, cap);
      serialOf = Arrays.copyOf(serialOf, cap);
   }

   private static void sort(int n) {
      for (int k = 0; k < n; k++) {
         order[k] = (long)Float.floatToIntBits(dist[k]) << 32 | k;
      }

      Arrays.sort(order, 0, n);
   }

   private static void sortBetween(int n) {
      sort(n);
      int kept = SceneTags.size();
      if (placeOf.length < kept) {
         placeOf = new int[Math.max(kept, placeOf.length * 2)];
      }

      Arrays.fill(placeOf, 0, kept, -1);
   }

   public static void flush(C_32232284 rm, C_23014920 font) {
      long t0 = FrameCost.begin();
      flushNow(rm, font);
      FrameCost.end(FrameCost.Item.LABEL_FLUSH, t0);
   }

   private static void flushNow(C_32232284 rm, C_23014920 font) {
      if (CompatCat.ON) {
         CompatCat.push(27, CompatRecorder.scopeDepth());

         try {
            flushLabels(rm, font);
         } finally {
            CompatCat.pop();
         }
      } else {
         flushLabels(rm, font);
      }
   }

   private static void flushLabels(C_32232284 rm, C_23014920 font) {
      int n = count;
      boolean between = SCENE && SceneTags.anyMet();
      active = false;
      count = 0;
      if (n != 0 || between) {
         if (between) {
            sortBetween(n);
         } else {
            sort(n);
         }

         double rad = Math.PI / 180.0;
         NameTagBatch.Flush f = FLUSH;
         f.rm = rm;
         f.font = font;
         f.cosT = (float)Math.cos(-rm.f_72637476 * (Math.PI / 180.0));
         f.sinT = (float)Math.sin(-rm.f_72637476 * (Math.PI / 180.0));
         f.viewX = rm.f_55506873 != null && rm.f_55506873.f_33865429 == 2 ? -rm.f_56957493 : rm.f_56957493;
         f.cosX = (float)Math.cos(f.viewX * (Math.PI / 180.0));
         f.sinX = (float)Math.sin(f.viewX * (Math.PI / 180.0));
         float prevLightX = lastLightX;
         float prevLightY = lastLightY;
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 tessellator = C_96603444.m_23865043();
         f.wr = tessellator.m_74061400();
         C_37925375.m_52015173();
         f.wr.m_90389466(7, C_90362304.f_58409821);
         bgAlpha = Features.NAMETAGS.backgroundAlpha();
         bgPacked = (int)(bgAlpha * 255.0F) << 24;
         f.shadow = Features.NAMETAGS.shadow();
         LabelGlyphs.Font labels = CACHE && FontGate.OPEN && !f.shadow && font instanceof LabelGlyphs.Font ? (LabelGlyphs.Font)font : null;
         f.labels = labels;
         f.stream = labels != null && LabelStream.enabled();
         if (f.stream) {
            LabelStream.beginBatch();
            LabelGlyphs.resetTextureMemo();
         }

         f.keep = FrameCost.use(FrameCost.Item.LABEL_FLUSH, LabelKeep.ON) && f.stream && !LabelKeep.abOff && !LabelStream.TRACE && labels.aetheris$labelsKept();
         f.batch = f.keep ? ++batches : 0;
         if (between) {
            tessellator.m_70070273();
            f.next = n;
            f.backgroundsBetween(tessellator, n);
         } else {
            for (int k = n - 1; k >= 0; k--) {
               f.background((int)order[k]);
            }

            tessellator.m_70070273();
         }

         C_37925375.m_33736929();
         if (FastLabels.CHECK && f.stream) {
            CompatRecorder.labelDigestStart();
         }

         f.haveBasis = false;
         f.fast = f.stream && fastGate(labels);
         f.ops = FastLabels.op() && CompatRecorder.labelOps();
         f.alphaOn = false;
         f.fastSince = 0;
         f.lastColor = 0;
         f.textures = f.fast ? labels.aetheris$textures() : null;
         if (between) {
            f.labelsBetween(n);
         } else {
            for (int k = n - 1; k >= 0; k--) {
               f.label((int)order[k]);
            }
         }

         if (f.fastSince > 0) {
            labels.aetheris$labelsEnd(f.lastColor);
         }

         if (FastLabels.CHECK && f.stream) {
            CompatRecorder.labelDigestEnd();
         }

         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_16155876.m_37892106(C_16155876.f_37399854, prevLightX, prevLightY);
      }
   }

   private static boolean fastGate(LabelGlyphs.Font labels) {
      return FastLabels.on()
         && !LabelStream.CHECK
         && !LabelGlyphs.VERIFY
         && !EntityCapture.glOff
         && CompatRecorder.labelsReady()
         && labels.aetheris$labelsReady()
         && CompatGl.labelRoom();
   }

   public static boolean keptAt(LabelGlyphs.Run run, int x, int y) {
      return !run.dead && run.x == x && run.y == y && (!run.extended || LabelGlyphs.pages()) && (!run.decorated || GlyphBatch.decorations);
   }

   private static void drawFast(C_82920792 textures, LabelGlyphs.Run faint, LabelGlyphs.Run opaque) {
      faint.replayFast(textures);
      color(faint.lastColor);
      CompatGl.enable(2929, true);
      CompatGl.depthMask(true);
      opaque.replayFast(textures);
      color(opaque.lastColor);
      CompatGl.enable(2929, false);
      CompatGl.depthMask(false);
   }

   private static void count(LabelGlyphs.Run run) {
      if (run.extended) {
         LabelGlyphs.hits++;
      }

      if (run.decorated) {
         GlyphBatch.decorationQuads++;
      }

      if (LabelGlyphs.REASONS) {
         LabelGlyphs.cached++;
      }
   }

   private static void color(int c) {
      CompatGl.color((c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, (c >>> 24) / 255.0F);
   }

   private static void quad(
      C_93396801 wr, float tx, float ty, float tz, float s, float cosT, float sinT, float cosX, float sinX, float x0, float x1, float y0, float y1
   ) {
      int[] data = QuadWriter.begin(wr, false);
      if (data != null) {
         float left = -s * x0;
         float right = -s * x1;
         float top = -s * y0;
         float bottom = -s * y1;
         float z0 = top * sinX;
         float z1 = bottom * sinX;
         float lx = left * cosT;
         float rx = right * cosT;
         float lz = -left * sinT;
         float rz = -right * sinT;
         float a = ty + top * cosX;
         float b = ty + bottom * cosX;
         QuadData.position(data, 0, tx + (lx + z0 * sinT), a, tz + (lz + z0 * cosT));
         QuadData.position(data, 4, tx + (lx + z1 * sinT), b, tz + (lz + z1 * cosT));
         QuadData.position(data, 8, tx + (rx + z1 * sinT), b, tz + (rz + z1 * cosT));
         QuadData.position(data, 12, tx + (rx + z0 * sinT), a, tz + (rz + z0 * cosT));
         data[3] = data[7] = data[11] = data[15] = bgPacked;
         if (QuadWriter.submit(wr, data)) {
            return;
         }
      }

      vertex(wr, tx, ty, tz, s, cosT, sinT, cosX, sinX, x0, y0);
      vertex(wr, tx, ty, tz, s, cosT, sinT, cosX, sinX, x0, y1);
      vertex(wr, tx, ty, tz, s, cosT, sinT, cosX, sinX, x1, y1);
      vertex(wr, tx, ty, tz, s, cosT, sinT, cosX, sinX, x1, y0);
      if (QuadWriter.CHECK) {
         QuadWriter.verify(wr);
      }
   }

   private static void vertex(C_93396801 wr, float tx, float ty, float tz, float s, float cosT, float sinT, float cosX, float sinX, float px, float py) {
      float sx = -s * px;
      float sy = -s * py;
      float y = sy * cosX;
      float z = sy * sinX;
      float x = sx * cosT + z * sinT;
      float zz = -sx * sinT + z * cosT;
      wr.m_07150154(tx + x, ty + y, tz + zz).m_01677209(0.0F, 0.0F, 0.0F, bgAlpha).m_27858740();
   }

   private static final class Flush {
      private C_32232284 rm;
      private C_23014920 font;
      private C_93396801 wr;
      private LabelGlyphs.Font labels;
      private C_82920792 textures;
      private float cosT;
      private float sinT;
      private float cosX;
      private float sinX;
      private float viewX;
      private boolean shadow;
      private boolean stream;
      private boolean keep;
      private boolean fast;
      private boolean ops;
      private boolean alphaOn;
      private boolean haveBasis;
      private int batch;
      private int fastSince;
      private int lastColor;
      private int next;

      private void background(int idx) {
         this.box(idx, this.measure(idx));
      }

      private int measure(int idx) {
         String str = NameTagBatch.text[idx];
         LabelKeep.Holder h = this.keep ? NameTagBatch.owner[idx] : null;
         LabelGlyphs.Run run = null;
         int offset;
         if (h != null && h.aetheris$tagText() == str && (run = h.aetheris$tagRun()) != null && !run.dead && (this.batch + idx & 63) != 0) {
            offset = run.y;
            if (LabelKeep.CHECK) {
               LabelKeep.check(run == this.labels.aetheris$labelRun(str) && offset == ("deadmau5".equals(str) ? -10 : 0), "a kept run");
            }
         } else {
            offset = "deadmau5".equals(str) ? -10 : 0;
            run = this.stream ? this.labels.aetheris$labelRun(str) : null;
            if (h != null) {
               boolean kept = run != null && run.y == offset;
               h.aetheris$keepTag(kept ? str : null, kept ? run : null);
            }
         }

         NameTagBatch.runs[idx] = run;
         int j = run != null && (!run.extended || LabelGlyphs.pages()) ? -run.x : -1;
         if (j < 0) {
            j = this.font.m_09235706(str) / 2;
         } else if (LabelStream.CHECK && j != this.font.m_09235706(str) / 2) {
            LabelStream.errors++;
         }

         NameTagBatch.halfWidth[idx] = j;
         return offset;
      }

      private void box(int idx, int offset) {
         int j = NameTagBatch.halfWidth[idx];
         float x0 = -j - 1;
         float x1 = j + 1;
         float y0 = -1 + offset;
         float y1 = 8 + offset;
         if (NameTagBatch.bgAlpha > 0.0F) {
            NameTagBatch.quad(
               this.wr,
               NameTagBatch.posX[idx],
               NameTagBatch.posY[idx],
               NameTagBatch.posZ[idx],
               0.02666667F,
               this.cosT,
               this.sinT,
               this.cosX,
               this.sinX,
               x0,
               x1,
               y0,
               y1
            );
         }
      }

      private void label(int idx) {
         LabelGlyphs.Run faint = NameTagBatch.runs[idx];
         NameTagBatch.runs[idx] = null;
         NameTagBatch.owner[idx] = null;
         boolean pair = this.keep && this.fast && this.ops && faint != null && faint.pairAt(-NameTagBatch.halfWidth[idx], faint.y);
         int offset = pair ? faint.y : ("deadmau5".equals(NameTagBatch.text[idx]) ? -10 : 0);
         LabelGlyphs.Run opaque = this.fast && !pair && faint != null && !faint.dead ? faint.opaque : null;
         int w = -NameTagBatch.halfWidth[idx];
         if (pair || opaque != null && NameTagBatch.keptAt(faint, w, offset) && NameTagBatch.keptAt(opaque, w, offset) && faint.ready() && opaque.ready()) {
            this.alpha();
            CompatGl.texCoord(C_16155876.f_37399854 - 33984, NameTagBatch.lightX[idx], NameTagBatch.lightY[idx]);
            CompatGl.pushMatrix();
            CompatGl.translate(NameTagBatch.posX[idx], NameTagBatch.posY[idx], NameTagBatch.posZ[idx]);
            if (this.haveBasis) {
               CompatGl.labelBasis(NameTagBatch.basis, false, false);
               if (LabelStream.TRACE) {
                  LabelStream.transforms++;
               }
            } else {
               CompatGl.rotate(-this.rm.f_72637476, 0.0, 1.0, 0.0);
               CompatGl.rotate(this.viewX, 1.0, 0.0, 0.0);
               CompatGl.scale(-0.02666667F, -0.02666667F, 0.02666667F);
               this.haveBasis = CompatGl.labelBasis(NameTagBatch.basis, true, false);
            }

            if (pair) {
               if (LabelGlyphs.REASONS) {
                  LabelGlyphs.cached += 2L;
               }

               if (faint.replayPair(this.textures)) {
                  if (FastLabels.COUNT) {
                     FastLabels.ops++;
                  }
               } else {
                  LabelGlyphs.forgetBound();
                  NameTagBatch.drawFast(this.textures, faint, faint.opaque);
               }
            } else {
               NameTagBatch.count(faint);
               NameTagBatch.count(opaque);
               LabelGlyphs.forgetBound();
               if (this.ops && faint.replayLabel(this.textures, opaque)) {
                  if (FastLabels.COUNT) {
                     FastLabels.ops++;
                  }

                  if (this.keep) {
                     faint.pair();
                  }
               } else {
                  NameTagBatch.drawFast(this.textures, faint, opaque);
               }
            }

            CompatGl.popMatrix();
            if (FastLabels.COUNT) {
               FastLabels.fast++;
            }

            if (FastLabels.PAIR) {
               FastLabels.drawn = true;
            }

            this.lastColor = pair ? faint.pairColor : opaque.lastColor;
            this.fastSince++;
            NameTagBatch.text[idx] = null;
         } else {
            this.viaFont(idx, faint, w, offset);
         }
      }

      private void alpha() {
         if (!this.alphaOn) {
            C_37925375.m_65692258();
            if (!MatrixMirror.recording) {
               MatrixMirror.valid = false;
            }

            this.alphaOn = true;
         }
      }

      private void backgroundsBetween(C_96603444 tessellator, int n) {
         if (!(NameTagBatch.bgAlpha <= 0.0F)) {
            boolean open = false;
            int from = 0;

            for (int k = n - 1; k >= -1; k--) {
               int idx = k < 0 ? -1 : (int)NameTagBatch.order[k];
               int to = idx < 0 ? SceneTags.size() : SceneTags.before(from, NameTagBatch.dist[idx], NameTagBatch.serialOf[idx]);
               if (SceneTags.lastMet(from, to) >= 0) {
                  if (open) {
                     tessellator.m_70070273();
                     open = false;
                  }

                  this.keptBackgrounds(tessellator, from, to);
               }

               from = to;
               if (idx >= 0) {
                  if (!open) {
                     this.wr.m_90389466(7, C_90362304.f_58409821);
                     open = true;
                  }

                  this.background(idx);
               }
            }

            if (open) {
               tessellator.m_70070273();
            }
         } else {
            for (int k = n - 1; k >= 0; k--) {
               this.measure((int)NameTagBatch.order[k]);
            }
         }
      }

      private void keptBackgrounds(C_96603444 tessellator, int from, int to) {
         if (this.labels == null
            || !SceneTags.inRenderer()
            || !SceneTags.backgrounds(this.rm, from, to, 0.02666667F, this.cosT, this.sinT, this.cosX, this.sinX, NameTagBatch.bgPacked)) {
            this.wr.m_90389466(7, C_90362304.f_58409821);

            for (int p = from; p < to; p++) {
               if (SceneTags.met(p)) {
                  int idx = this.here(p);
                  this.box(idx, "deadmau5".equals(NameTagBatch.text[idx]) ? -10 : 0);
               }
            }

            tessellator.m_70070273();
         }
      }

      private void labelsBetween(int n) {
         if (SceneTags.CHECK) {
            SceneTagCheck.begin();
         }

         int from = 0;

         for (int k = n - 1; k >= -1; k--) {
            int idx = k < 0 ? -1 : (int)NameTagBatch.order[k];
            int to = idx < 0 ? SceneTags.size() : SceneTags.before(from, NameTagBatch.dist[idx], NameTagBatch.serialOf[idx]);
            int last = SceneTags.lastMet(from, to);
            if (last >= 0) {
               this.keptLabels(from, to, last);
            }

            from = to;
            if (idx >= 0) {
               if (SceneTags.CHECK) {
                  SceneTagCheck.draws(NameTagBatch.dist[idx], NameTagBatch.serialOf[idx]);
               }

               this.label(idx);
            }
         }

         if (SceneTags.CHECK) {
            SceneTagCheck.end(NameTagBatch.serial, n);
         }
      }

      private void keptLabels(int from, int to, int last) {
         if (SceneTags.CHECK) {
            SceneTags.drawn(from, to);
         }

         if (this.fast && this.ops && SceneTags.inRenderer()) {
            this.alpha();
            if (!this.haveBasis && CompatGl.labelRoom()) {
               CompatGl.pushMatrix();
               CompatGl.rotate(-this.rm.f_72637476, 0.0, 1.0, 0.0);
               CompatGl.rotate(this.viewX, 1.0, 0.0, 0.0);
               CompatGl.scale(-0.02666667F, -0.02666667F, 0.02666667F);
               this.haveBasis = CompatGl.labelBasis(NameTagBatch.basis, true, false);
               CompatGl.popMatrix();
            }

            if (this.haveBasis && SceneTags.texts(this.rm, from, to, last, NameTagBatch.basis)) {
               this.lastColor = SceneTags.lastColour(last);
               this.fastSince++;
               return;
            }
         }

         for (int p = from; p < to; p++) {
            if (SceneTags.met(p)) {
               this.label(this.here(p));
            }
         }
      }

      private int here(int p) {
         int idx = NameTagBatch.placeOf[p];
         if (idx < 0) {
            idx = this.next++;
            if (idx == NameTagBatch.text.length) {
               NameTagBatch.grow();
            }

            NameTagBatch.placeOf[p] = idx;
            NameTagBatch.text[idx] = SceneTags.text(p);
            if (LabelKeep.ON) {
               NameTagBatch.owner[idx] = (LabelKeep.Holder)SceneTags.owner(p);
            }

            NameTagBatch.posX[idx] = SceneTags.x(this.rm, p);
            NameTagBatch.posY[idx] = SceneTags.y(this.rm, p);
            NameTagBatch.posZ[idx] = SceneTags.z(this.rm, p);
            int light = SceneTags.light(p);
            NameTagBatch.lightX[idx] = light % 65536;
            NameTagBatch.lightY[idx] = light / 65536;
            this.measure(idx);
            if (SceneTags.CHECK) {
               SceneTagCheck.drawnHere();
            }
         }

         return idx;
      }

      private void viaFont(int idx, LabelGlyphs.Run faint, int w, int offset) {
         String str = NameTagBatch.text[idx];
         if (this.fastSince > 0) {
            this.labels.aetheris$labelsEnd(this.lastColor);
            this.fastSince = 0;
         }

         if (FastLabels.COUNT) {
            FastLabels.slow++;
         }

         LabelGlyphs.forgetBound();
         C_16155876.m_37892106(C_16155876.f_37399854, NameTagBatch.lightX[idx], NameTagBatch.lightY[idx]);
         C_37925375.m_55305366();
         C_37925375.m_36201038(NameTagBatch.posX[idx], NameTagBatch.posY[idx], NameTagBatch.posZ[idx]);
         if (!this.haveBasis || LabelStream.CHECK || !CompatGl.labelBasis(NameTagBatch.basis, false, false)) {
            C_37925375.m_51248307(-this.rm.f_72637476, 0.0F, 1.0F, 0.0F);
            C_37925375.m_51248307(this.viewX, 1.0F, 0.0F, 0.0F);
            C_37925375.m_77345436(-0.02666667F, -0.02666667F, 0.02666667F);
            if (this.stream && !this.haveBasis) {
               this.haveBasis = CompatGl.labelBasis(NameTagBatch.basis, true, false);
            } else if (this.haveBasis && LabelStream.CHECK) {
               LabelStream.checked++;
               if (!CompatGl.labelBasis(NameTagBatch.basis, false, true)) {
                  LabelStream.errors++;
               }
            }
         } else if (LabelStream.TRACE) {
            LabelStream.transforms++;
         }

         LabelGlyphs.Run used = null;
         if (this.labels == null) {
            this.font.m_72964882(str, w, offset, 553648127);
         } else {
            used = this.labels.aetheris$drawLabel(str, faint, w, offset, 553648127);
         }

         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (this.shadow) {
            this.font.m_11445413(str, w, offset, -1, true);
         } else if (this.labels == null) {
            this.font.m_72964882(str, w, offset, -1);
         } else {
            this.labels.aetheris$drawLabel(str, used, w, offset, -1);
         }

         C_37925375.m_21251773();
         C_37925375.m_94091499(false);
         C_37925375.m_23590488();
         NameTagBatch.text[idx] = null;
         if (this.stream) {
            this.fast = NameTagBatch.fastGate(this.labels);
            if (this.fast && this.textures == null) {
               this.textures = this.labels.aetheris$textures();
            }
         }
      }
   }
}
