package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_32594356.C_55814880;

public final class ParticleShapes {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.particleShapes");
   private static final int WINDOW = 400;
   private static final String[] KINDS = new String[]{"full cubes only", "with a liquid", "with another shape"};
   private static final long[][] COUNT = new long[KINDS.length][3];
   private static final Map<String, long[]> OTHERS = new TreeMap<>();
   private static int ticks;

   private ParticleShapes() {
   }

   public static void near(C_64041439 w, C_47540058 fx, double x, double y, double z, int x0, int x1, int y0, int y1, int z0, int z1) {
      C_82690114 way = fx.m_41837471().m_92810883(x, y, z);
      List<C_82690114> boxes = new ArrayList<>();
      C_55814880 p = new C_55814880();
      int kind = 0;
      boolean entered = false;
      String shape = null;

      for (int cx = x0; cx <= x1; cx++) {
         for (int cz = z0; cz <= z1; cz++) {
            for (int cy = y0; cy <= y1; cy++) {
               C_15815210 s = w.m_77852500(p.m_53471696(cx, cy, cz));
               C_81592558 b = s.m_41958956();
               if (b != C_53524147.f_11276734) {
                  if (b.m_80029306().m_50164437()) {
                     kind = Math.max(kind, 1);
                  } else if (!full(w, p, s)) {
                     kind = 2;
                     shape = String.valueOf(C_81592558.f_83036452.m_55287479(b));
                  }

                  entered |= way.f_89130367 > cx
                     && way.f_87518512 < cx + 1
                     && way.f_98553650 > cy
                     && way.f_80314167 < cy + 1
                     && way.f_24562106 > cz
                     && way.f_85940458 < cz + 1;
                  b.m_64404227(w, p, s, way, boxes, fx);
               }
            }
         }
      }

      COUNT[kind][0]++;
      COUNT[kind][1] = COUNT[kind][1] + (boxes.isEmpty() ? 1L : 0L);
      COUNT[kind][2] = COUNT[kind][2] + (entered ? 0L : 1L);
      if (shape != null) {
         OTHERS.computeIfAbsent(shape, k -> new long[1])[0]++;
      }
   }

   private static boolean full(C_64041439 w, C_32594356 p, C_15815210 s) {
      C_81592558 b = s.m_41958956();
      if (b.m_57757663() && b.m_76696200()) {
         C_82690114 c = b.m_03092609(w, p, s);
         return c != null
            && c.f_87518512 == p.m_32364273()
            && c.f_80314167 == p.m_62825721()
            && c.f_85940458 == p.m_23514936()
            && c.f_89130367 == p.m_32364273() + 1
            && c.f_98553650 == p.m_62825721() + 1
            && c.f_24562106 == p.m_23514936() + 1;
      } else {
         return false;
      }
   }

   public static void ticked(long[] moves) {
      if (++ticks >= 400) {
         long all = 0L;

         for (long[] c : COUNT) {
            all += c[0];
         }

         StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "[shapes] per tick: %.1f moves next to a block", (double)all / ticks));

         for (int k = 0; k < KINDS.length; k++) {
            s.append(
               String.format(
                  Locale.ROOT,
                  "; %s %.1f%% (nothing in the way %.1f%%, no cell entered %.1f%%)",
                  KINDS[k],
                  100.0 * COUNT[k][0] / Math.max(1L, all),
                  100.0 * COUNT[k][1] / Math.max(1L, all),
                  100.0 * COUNT[k][2] / Math.max(1L, all)
               )
            );
            COUNT[k][0] = COUNT[k][1] = COUNT[k][2] = 0L;
         }

         s.append("; other shapes:");
         long sum = all;
         OTHERS.entrySet()
            .stream()
            .sorted((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]))
            .limit(12L)
            .forEach(e -> s.append(String.format(Locale.ROOT, " %s %.1f%%,", e.getKey(), 100.0 * e.getValue()[0] / Math.max(1L, sum))));
         OTHERS.clear();
         s.append(String.format(Locale.ROOT, " all moves since the last count: air %d, block %d, other %d", moves[0], moves[1], moves[2]));
         AetherisClient.LOGGER.info(s.toString());
         ticks = 0;
      }
   }
}
