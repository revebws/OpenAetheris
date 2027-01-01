package dev.aetheris.mc189.compat;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.mc189.perf.gui.HudKeep;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class CompatLists {
   private static final Map<Integer, CompatLists.Entry> LISTS = new HashMap<>();
   private static CompatLists.Entry compiling;
   static int expectedDraws;
   private static CompatLists.Immediate immediate;
   static int generation;

   private CompatLists() {
   }

   static CompatLists.Entry get(int id) {
      return LISTS.get(id);
   }

   static boolean compiling() {
      return compiling != null;
   }

   static void begin(int id, int mode) {
      release(id);
      compiling = new CompatLists.Entry(id);
      immediate = null;
      expectedDraws = 0;
      CompatGl.compilingList = id;
      CompatGl.compileOnly = mode == 4864;
   }

   static void end() {
      CompatLists.Entry e = compiling;
      compiling = null;
      CompatGl.compilingList = 0;
      CompatGl.compileOnly = false;
      if (e != null) {
         if (immediate != null) {
            immediate = null;
            e.refuse("glBegin without glEnd");
         }

         boolean geometry = false;

         for (Object o : e.seq) {
            geometry |= o instanceof CompatLists.Seg;
         }

         if (!geometry) {
            e.refuse("no geometry");
         }

         if (!e.captured) {
            e.seq.clear();
         }

         e.seal();
         LISTS.put(e.id, e);
      }
   }

   static void log(Runnable op, boolean current) {
      CompatLists.Entry e = compiling;
      if (e != null) {
         e.ops.add(op);
         if (!current && !CompatRecorder.full()) {
            e.refuse("state call in the list");
         } else {
            e.seq.add(op);
         }
      }
   }

   static void arrays(int format, int prim, ByteBuffer b, int off, int count) {
      CompatLists.Entry e = compiling;
      if (e != null) {
         expectedDraws++;
         e.ops.add(CompatRecorder::foreignListDraw);
         if (format == 0 || prim < 4 || prim > 7) {
            e.refuse(format == 0 ? "vertex format" : "lines or points");
         } else if (e.captured && count != 0) {
            int stride = CompatFormats.stride(format);
            CompatLists.Seg s = lastSeg(e, format, prim);
            s.add(b, off, count * stride);
            s.count += count;
            e.seq.add(new CompatLists.LastVertex(format, s));
         }
      }
   }

   static void foreignDraw() {
      CompatLists.Entry e = compiling;
      if (e != null) {
         if (expectedDraws > 0) {
            expectedDraws--;
         } else {
            e.refuse("vertex arrays");
            e.ops.add(CompatRecorder::foreignListDraw);
         }
      }
   }

   static void nestedCall(int id) {
      CompatLists.Entry e = compiling;
      if (e != null) {
         e.refuse("nested list");
         e.ops.add(() -> replay(id));
      }
   }

   private static CompatLists.Seg lastSeg(CompatLists.Entry e, int format, int prim) {
      int n = e.seq.size();
      if (n > 0 && e.seq.get(n - 1) instanceof CompatLists.LastVertex) {
         CompatLists.LastVertex lv = (CompatLists.LastVertex)e.seq.get(n - 1);
         CompatLists.Seg s = lv.seg;
         if (s.format == format && s.prim == prim && (prim == 7 || prim == 4)) {
            e.seq.remove(n - 1);
            return s;
         }
      }

      CompatLists.Seg s = new CompatLists.Seg(format, prim);
      e.seq.add(s);
      return s;
   }

   static boolean immediate() {
      return immediate != null;
   }

   static void immBegin(int mode) {
      CompatLists.Entry e = compiling;
      if (e != null) {
         int prim = switch (mode) {
            case 4 -> 4;
            case 5, 8 -> 5;
            case 6, 9 -> 6;
            case 7 -> 7;
            default -> 0;
         };
         if (prim == 0) {
            e.refuse("immediate-mode lines or points");
         }

         immediate = new CompatLists.Immediate(prim);
      }
   }

   static void immColor(float r, float g, float b, float a) {
      CompatLists.Immediate im = immediate;
      im.late = im.late | (!im.hasColor && im.count > 0);
      im.hasColor = true;
      im.color[0] = r;
      im.color[1] = g;
      im.color[2] = b;
      im.color[3] = a;
   }

   static void immTexCoord(int unit, float s, float t) {
      CompatLists.Immediate im = immediate;
      if (unit != 0) {
         CompatLists.Entry e = compiling;
         if (e != null) {
            e.refuse("immediate-mode multitexture");
         }
      } else {
         im.late = im.late | (!im.hasUv && im.count > 0);
         im.hasUv = true;
         im.uv[0] = s;
         im.uv[1] = t;
      }
   }

   static void immNormal(float x, float y, float z) {
      CompatLists.Immediate im = immediate;
      im.late = im.late | (!im.hasNormal && im.count > 0);
      im.hasNormal = true;
      im.normal[0] = x;
      im.normal[1] = y;
      im.normal[2] = z;
   }

   static void immVertex(float x, float y, float z) {
      CompatLists.Immediate im = immediate;
      if (im != null) {
         if ((im.count + 1) * 12 > im.v.length) {
            float[] d = new float[im.v.length * 2];
            System.arraycopy(im.v, 0, d, 0, im.v.length);
            im.v = d;
         }

         int p = im.count * 12;
         float[] v = im.v;
         v[p] = x;
         v[p + 1] = y;
         v[p + 2] = z;
         System.arraycopy(im.uv, 0, v, p + 3, 2);
         System.arraycopy(im.color, 0, v, p + 5, 4);
         System.arraycopy(im.normal, 0, v, p + 9, 3);
         im.count++;
      }
   }

   static void immUnsupported(String what) {
      CompatLists.Entry e = compiling;
      if (e != null) {
         e.refuse(what);
      }
   }

   static void immEnd() {
      CompatLists.Immediate im = immediate;
      immediate = null;
      CompatLists.Entry e = compiling;
      if (im != null && e != null) {
         if (im.hasColor) {
            float r = im.color[0];
            float g = im.color[1];
            float b = im.color[2];
            float a = im.color[3];
            log(() -> CompatGl.color(r, g, b, a), true);
         }

         if (im.hasUv) {
            float s = im.uv[0];
            float t = im.uv[1];
            log(() -> CompatGl.texCoord(0, s, t), true);
         }

         if (im.hasNormal) {
            float x = im.normal[0];
            float y = im.normal[1];
            float z = im.normal[2];
            log(() -> CompatGl.normal(x, y, z), true);
         }

         if (e.captured && im.count != 0 && im.prim != 0) {
            if (im.late) {
               e.refuse("immediate-mode attribute after the first vertex");
            } else {
               int format;
               if (im.hasUv && im.hasColor && im.hasNormal) {
                  format = 8;
               } else if (im.hasUv && im.hasColor) {
                  format = 5;
               } else if (im.hasUv && im.hasNormal) {
                  format = 6;
               } else if (im.hasUv) {
                  format = 3;
               } else if (im.hasColor && !im.hasNormal) {
                  format = 2;
               } else if (im.hasNormal && !im.hasColor) {
                  format = 4;
               } else {
                  if (im.hasColor) {
                     e.refuse("immediate-mode colour and normal without texture coordinates");
                     return;
                  }

                  format = 1;
               }

               int stride = CompatFormats.stride(format);
               ByteBuffer out = ByteBuffer.allocate(im.count * stride).order(ByteOrder.nativeOrder());

               for (int i = 0; i < im.count; i++) {
                  int p = i * 12;
                  float[] v = im.v;
                  out.putFloat(v[p]).putFloat(v[p + 1]).putFloat(v[p + 2]);
                  if (im.hasUv) {
                     out.putFloat(v[p + 3]).putFloat(v[p + 4]);
                  }

                  if (im.hasColor) {
                     for (int k = 0; k < 4; k++) {
                        out.put((byte)Math.round(Math.max(0.0F, Math.min(1.0F, v[p + 5 + k])) * 255.0F));
                     }
                  }

                  if (im.hasNormal) {
                     for (int k = 0; k < 3; k++) {
                        out.put((byte)Math.round(Math.max(-1.0F, Math.min(1.0F, v[p + 9 + k])) * 127.0F));
                     }

                     out.put((byte)0);
                  }
               }

               CompatLists.Seg s = lastSeg(e, format, im.prim);
               s.add(out.array(), out.position());
               s.count = s.count + im.count;
            }
         }
      }
   }

   static void replay(int id) {
      CompatLists.Entry e = LISTS.get(id);
      if (e != null && !e.ops.isEmpty()) {
         boolean was = CompatGl.replaying;
         CompatGl.replaying = true;

         try {
            for (Runnable op : e.ops) {
               op.run();
            }
         } finally {
            CompatGl.replaying = was;
         }
      }
   }

   static void replayAll(IntBuffer ids) {
      for (int i = ids.position(); i < ids.limit(); i++) {
         replay(ids.get(i));
      }
   }

   static boolean makeMeshes(CompatLists.Entry e, ArcCompat arc) {
      if (e.meshesMade) {
         return e.captured;
      } else {
         e.meshesMade = true;

         for (Object o : e.seq) {
            if (o instanceof CompatLists.Seg s) {
               byte[] d = s.data.length == s.bytes ? s.data : Arrays.copyOf(s.data, s.bytes);
               int h = arc.meshCreate(s.format, s.prim, d, s.count);
               if (h <= 0) {
                  releaseMeshes(e, arc);
                  e.refuse("mesh creation failed");
                  return false;
               }

               s.mesh = h;
               if (HudKeep.CHECK) {
                  KeptDraws.meshMade(h, s.format, s.prim, d);
               }

               if (CompatRecorder.listUpdates() == 0) {
                  s.data = null;
               }
            }
         }

         return true;
      }
   }

   private static void releaseMeshes(CompatLists.Entry e, ArcCompat arc) {
      for (Object o : e.seq) {
         if (o instanceof CompatLists.Seg && ((CompatLists.Seg)o).mesh > 0) {
            if (arc != null) {
               arc.meshRelease(((CompatLists.Seg)o).mesh);
            }

            ((CompatLists.Seg)o).mesh = 0;
         }
      }
   }

   static void release(int id) {
      CompatLists.Entry e = LISTS.remove(id);
      if (e != null && e.meshesMade) {
         releaseMeshes(e, CompatRecorder.arc());
      }
   }

   static boolean hasMeshes(int first, int range) {
      if (LISTS.isEmpty()) {
         return false;
      } else {
         for (int i = 0; i < range; i++) {
            CompatLists.Entry e = LISTS.get(first + i);
            if (e != null && e.meshesMade && e.captured) {
               return true;
            }
         }

         return false;
      }
   }

   static void forgetMeshes() {
      generation++;

      for (CompatLists.Entry e : LISTS.values()) {
         for (Object o : e.seq) {
            if (o instanceof CompatLists.Seg) {
               ((CompatLists.Seg)o).mesh = 0;
            }
         }

         if (e.meshesMade && e.captured) {
            e.refuse("ARC stopped");
         }
      }
   }

   static int[] counts() {
      int captured = 0;
      int meshes = 0;

      for (CompatLists.Entry e : LISTS.values()) {
         if (e.captured) {
            captured++;
            if (e.meshesMade) {
               meshes++;
            }
         }
      }

      return new int[]{LISTS.size(), captured, meshes};
   }

   static Map<String, Integer> refusals() {
      Map<String, Integer> m = new HashMap<>();

      for (CompatLists.Entry e : LISTS.values()) {
         if (!e.captured) {
            m.merge(e.why, 1, Integer::sum);
         }
      }

      return m;
   }

   static final class Entry {
      final int id;
      final List<Object> seq = new ArrayList<>();
      final List<Runnable> ops = new ArrayList<>();
      boolean captured = true;
      String why;
      boolean meshesMade;
      CompatLists.Seg[] segAt = new CompatLists.Seg[0];
      Runnable[] callAt = new Runnable[0];
      int[] segFormats = new int[0];

      Entry(int id) {
         this.id = id;
      }

      void seal() {
         int n = this.seq.size();
         CompatLists.Seg[] segs = new CompatLists.Seg[n];
         Runnable[] calls = new Runnable[n];
         int count = 0;

         for (int i = 0; i < n; i++) {
            Object o = this.seq.get(i);
            if (o instanceof CompatLists.Seg) {
               segs[i] = (CompatLists.Seg)o;
               count++;
            } else {
               calls[i] = (Runnable)o;
            }
         }

         int[] formats = new int[count];
         int ix = 0;

         for (int k = 0; ix < n; ix++) {
            if (segs[ix] != null) {
               formats[k++] = segs[ix].format;
            }
         }

         this.segAt = segs;
         this.callAt = calls;
         this.segFormats = formats;
      }

      void refuse(String reason) {
         if (this.captured) {
            this.captured = false;
            this.why = reason;
         }
      }
   }

   private static final class Immediate {
      final int prim;
      boolean hasColor;
      boolean hasUv;
      boolean hasNormal;
      boolean late;
      final float[] color = new float[4];
      final float[] uv = new float[2];
      final float[] normal = new float[3];
      float[] v = new float[768];
      int count;

      Immediate(int prim) {
         this.prim = prim;
      }
   }

   static final class LastVertex implements Runnable {
      final int format;
      final CompatLists.Seg seg;

      LastVertex(int format, CompatLists.Seg seg) {
         this.format = format;
         this.seg = seg;
      }

      @Override
      public void run() {
         CompatRecorder.listLastVertex(this.format, this.seg);
      }
   }

   static final class Seg {
      final int format;
      final int prim;
      byte[] data;
      int bytes;
      int count;
      int mesh;

      Seg(int format, int prim) {
         this.format = format;
         this.prim = prim;
         this.data = new byte[256];
      }

      void add(ByteBuffer b, int off, int n) {
         if (this.bytes + n > this.data.length) {
            byte[] d = new byte[Math.max(this.data.length * 2, this.bytes + n)];
            System.arraycopy(this.data, 0, d, 0, this.bytes);
            this.data = d;
         }

         ByteBuffer src = b.duplicate();
         src.clear();
         src.position(off);
         src.get(this.data, this.bytes, n);
         this.bytes += n;
      }

      void add(byte[] b, int n) {
         if (this.bytes + n > this.data.length) {
            byte[] d = new byte[Math.max(this.data.length * 2, this.bytes + n)];
            System.arraycopy(this.data, 0, d, 0, this.bytes);
            this.data = d;
         }

         System.arraycopy(b, 0, this.data, this.bytes, n);
         this.bytes += n;
      }
   }
}
