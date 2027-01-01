package dev.aetheris.mc189.perf.render;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82690114;

public final class BoxMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.boxMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.boxMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   private static boolean on = !AB;
   private static int row;
   private static long hits;
   private static long built;
   private static long mismatches;
   private static int logs;

   private BoxMemo() {
   }

   public static C_82690114 box(C_42232651 entity, double x1, double y1, double z1, double x2, double y2, double z2) {
      if (!on) {
         return new C_82690114(x1, y1, z1, x2, y2, z2);
      } else {
         BoxMemo.Holder h = (BoxMemo.Holder)entity;
         C_82690114 b = h.aetheris$keptBox();
         if (b != null
            && same(b.f_87518512, Math.min(x1, x2))
            && same(b.f_80314167, Math.min(y1, y2))
            && same(b.f_85940458, Math.min(z1, z2))
            && same(b.f_89130367, Math.max(x1, x2))
            && same(b.f_98553650, Math.max(y1, y2))
            && same(b.f_24562106, Math.max(z1, z2))) {
            if (COUNT) {
               hits++;
               if (CHECK) {
                  check(b, new C_82690114(x1, y1, z1, x2, y2, z2));
               }
            }

            return b;
         } else {
            if (COUNT) {
               built++;
            }

            b = new C_82690114(x1, y1, z1, x2, y2, z2);
            h.aetheris$keepBox(b);
            return b;
         }
      }
   }

   private static boolean same(double a, double b) {
      return Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b);
   }

   private static void check(C_82690114 kept, C_82690114 b) {
      if (!same(kept.f_87518512, b.f_87518512)
         || !same(kept.f_80314167, b.f_80314167)
         || !same(kept.f_85940458, b.f_85940458)
         || !same(kept.f_89130367, b.f_89130367)
         || !same(kept.f_98553650, b.f_98553650)
         || !same(kept.f_24562106, b.f_24562106)) {
         mismatches++;
         if (logs < 20) {
            logs++;
            AetherisClient.LOGGER.warn("[boxmemo] check: kept {} but built {}", kept, b);
         }
      }
   }

   public static void pair(boolean on) {
      BoxMemo.on = on;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + hits + "," + built + "," + mismatches;
      hits = 0L;
      built = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         on = (150 >>> row & 1) != 0;
      }

      return f;
   }

   public interface Holder {
      C_82690114 aetheris$keptBox();

      void aetheris$keepBox(C_82690114 var1);
   }
}
