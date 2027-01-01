package dev.aetheris.mc189.perf.shadow;

import dev.aetheris.mc189.perf.light.LightGate;
import dev.aetheris.mc189.perf.light.LightMemo;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class ShadowFast {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.shadowAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.shadowCheck");
   public static final boolean COUNT = AB || CHECK;
   private static boolean rowOn = !AB;
   private static int row;
   private static ShadowFast.Memo cur;
   private static int cursor;
   private static boolean fresh;
   private static final int[] QUAD = new int[24];
   private static long hits;
   private static long misses;
   private static long quads;
   private static long vanillaQuads;
   private static long mismatches;
   private static int pendingAt = -1;
   private static final int[] EXPECTED = new int[24];
   private static int expectedVertices;

   private ShadowFast() {
   }

   public static boolean on() {
      return rowOn;
   }

   public static void pair(boolean on) {
      rowOn = on;
   }

   public static void begin(C_42232651 entity) {
      if (!rowOn) {
         cur = null;
      } else {
         ShadowFast.Holder h = (ShadowFast.Holder)entity;
         ShadowFast.Memo m = h.aetheris$shadowMemo();
         if (m == null) {
            m = newMemo(h);
         }

         cur = m;
         cursor = 0;
         fresh = false;
      }
   }

   private static ShadowFast.Memo newMemo(ShadowFast.Holder h) {
      ShadowFast.Memo m = new ShadowFast.Memo();
      h.aetheris$setShadowMemo(m);
      return m;
   }

   public static void end() {
      cur = null;
   }

   private static long pack(int x, int y, int z) {
      return x & 67108863L | (y & 4095L) << 26 | (z & 67108863L) << 38;
   }

   public static C_15815210 below(C_64041439 world, C_32594356 down) {
      ShadowFast.Memo m = cur;
      if (m == null) {
         return world.m_77852500(down);
      } else {
         if (cursor == 0 && !fresh) {
            int epoch = LightMemo.epoch;
            int sky = world.m_54526154();
            if (m.world != world || m.epoch != epoch || m.skylight != sky) {
               m.world = world;
               m.epoch = epoch;
               m.skylight = sky;
               m.n = 0;
               Arrays.fill(m.state, null);
            }

            fresh = true;
         }

         long key = pack(down.m_32364273(), down.m_62825721(), down.m_23514936());
         int i = cursor;
         if (i < m.n && m.below[i] == key) {
            cursor = i + 1;
            C_15815210 kept = m.state[i];
            if (COUNT) {
               hits++;
               if (CHECK && world.m_77852500(down) != kept) {
                  mismatches++;
               }
            }

            return kept;
         } else {
            if (COUNT) {
               misses++;
            }

            C_15815210 s = world.m_77852500(down);
            if (i == m.below.length) {
               m.grow();
            }

            m.below[i] = key;
            m.state[i] = s;
            m.light[i] = -1;
            m.n = i + 1;
            cursor = i + 1;
            return s;
         }
      }
   }

   public static int light(C_64041439 world, C_32594356 pos) {
      ShadowFast.Memo m = cur;
      int i = cursor - 1;
      if (LightGate.OPEN && m != null && i >= 0 && m.below[i] == pack(pos.m_32364273(), pos.m_62825721() - 1, pos.m_23514936())) {
         int kept = m.light[i];
         if (kept >= 0) {
            if (CHECK && world.m_71898872(pos) != kept) {
               mismatches++;
            }

            return kept;
         } else {
            int l = world.m_71898872(pos);
            m.light[i] = l;
            return l;
         }
      } else {
         return world.m_71898872(pos);
      }
   }

   private static float brightness(C_64041439 world, C_32594356 pos) {
      ShadowFast.Memo m = cur;
      int i = cursor - 1;
      if (m != null && i >= 0 && m.light[i] >= 0 && m.below[i] == pack(pos.m_32364273(), pos.m_62825721() - 1, pos.m_23514936())) {
         float b = world.f_00524883.m_55635873()[m.light[i]];
         if (CHECK && Float.floatToRawIntBits(world.m_80119644(pos)) != Float.floatToRawIntBits(b)) {
            mismatches++;
         }

         return b;
      } else {
         return world.m_80119644(pos);
      }
   }

   public static boolean block(
      C_64041439 world, C_81592558 block, double x, double y, double z, C_32594356 pos, float alpha, float size, double dx, double dy, double dz
   ) {
      if (!rowOn) {
         return false;
      } else if (!block.m_76696200()) {
         if (CHECK) {
            expect(null);
            return false;
         } else {
            return true;
         }
      } else {
         double a = (alpha - (y - (pos.m_62825721() + dy)) / 2.0) * 0.5 * brightness(world, pos);
         if (a < 0.0) {
            if (CHECK) {
               expect(null);
               return false;
            } else {
               return true;
            }
         } else {
            if (a > 1.0) {
               a = 1.0;
            }

            double x0 = pos.m_32364273() + block.m_48635736() + dx;
            double x1 = pos.m_32364273() + block.m_00876361() + dx;
            double y0 = pos.m_62825721() + block.m_87001552() + dy + 0.015625;
            double z0 = pos.m_23514936() + block.m_31019677() + dz;
            double z1 = pos.m_23514936() + block.m_61749209() + dz;
            float u0 = (float)((x - x0) / 2.0 / size + 0.5);
            float u1 = (float)((x - x1) / 2.0 / size + 0.5);
            float v0 = (float)((z - z0) / 2.0 / size + 0.5);
            float v1 = (float)((z - z1) / 2.0 / size + 0.5);
            int colour = 16777215 | ((int)((float)a * 255.0F) & 0xFF) << 24;
            int[] q = QUAD;
            vertex(q, 0, x0, y0, z0, u0, v0, colour);
            vertex(q, 6, x0, y0, z1, u0, v1, colour);
            vertex(q, 12, x1, y0, z1, u1, v1, colour);
            vertex(q, 18, x1, y0, z0, u1, v0, colour);
            if (CHECK) {
               expect(q);
               return false;
            } else {
               C_93396801 wr = C_96603444.m_23865043().m_74061400();
               int at = wr instanceof ShadowFast.Sink sink ? sink.aetheris$shadowQuadAt() : -1;
               if (at < 0) {
                  if (COUNT) {
                     vanillaQuads++;
                  }

                  wr.m_07150154(x0, y0, z0).m_37170459(u0, v0).m_01677209(1.0F, 1.0F, 1.0F, (float)a).m_27858740();
                  wr.m_07150154(x0, y0, z1).m_37170459(u0, v1).m_01677209(1.0F, 1.0F, 1.0F, (float)a).m_27858740();
                  wr.m_07150154(x1, y0, z1).m_37170459(u1, v1).m_01677209(1.0F, 1.0F, 1.0F, (float)a).m_27858740();
                  wr.m_07150154(x1, y0, z0).m_37170459(u1, v0).m_01677209(1.0F, 1.0F, 1.0F, (float)a).m_27858740();
                  return true;
               } else {
                  if (COUNT) {
                     quads++;
                  }

                  ((ShadowFast.Sink)wr).aetheris$shadowQuadPut(at, q);
                  return true;
               }
            }
         }
      }
   }

   private static void vertex(int[] q, int o, double x, double y, double z, float u, float v, int colour) {
      q[o] = Float.floatToRawIntBits((float)(x + 0.0));
      q[o + 1] = Float.floatToRawIntBits((float)(y + 0.0));
      q[o + 2] = Float.floatToRawIntBits((float)(z + 0.0));
      q[o + 3] = Float.floatToRawIntBits(u);
      q[o + 4] = Float.floatToRawIntBits(v);
      q[o + 5] = colour;
   }

   private static void expect(int[] q) {
      C_93396801 wr = C_96603444.m_23865043().m_74061400();
      pendingAt = wr.m_34710145();
      if (q == null) {
         expectedVertices = 0;
      } else {
         System.arraycopy(q, 0, EXPECTED, 0, 24);
         expectedVertices = wr instanceof ShadowFast.Sink sink && sink.aetheris$shadowQuadAt() >= 0 ? 4 : -1;
      }
   }

   public static void verify() {
      int start = pendingAt;
      if (start >= 0) {
         pendingAt = -1;
         C_93396801 wr = C_96603444.m_23865043().m_74061400();
         int added = wr.m_34710145() - start;
         if (expectedVertices < 0) {
            vanillaQuads++;
         } else if (added != expectedVertices) {
            mismatches++;
         } else if (added != 0) {
            quads++;
            ByteBuffer bytes = wr.m_95686520();
            int offset = start * 24;

            for (int i = 0; i < 24; i++) {
               if (bytes.getInt(offset + i * 4) != EXPECTED[i]) {
                  mismatches++;
                  return;
               }
            }
         }
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + hits + "," + misses + "," + quads + "," + vanillaQuads + "," + mismatches;
      hits = 0L;
      misses = 0L;
      quads = 0L;
      vanillaQuads = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   public interface Holder {
      ShadowFast.Memo aetheris$shadowMemo();

      void aetheris$setShadowMemo(ShadowFast.Memo var1);
   }

   public static final class Memo {
      C_64041439 world;
      int epoch;
      int skylight;
      int n;
      long[] below = new long[8];
      C_15815210[] state = new C_15815210[8];
      int[] light = new int[8];

      void grow() {
         int size = this.below.length * 2;
         this.below = Arrays.copyOf(this.below, size);
         this.state = Arrays.copyOf(this.state, size);
         this.light = Arrays.copyOf(this.light, size);
      }
   }

   public interface Sink {
      int aetheris$shadowQuadAt();

      void aetheris$shadowQuadPut(int var1, int[] var2);
   }
}
