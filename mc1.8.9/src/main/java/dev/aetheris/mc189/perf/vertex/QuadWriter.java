package dev.aetheris.mc189.perf.vertex;

import java.nio.ByteBuffer;
import net.minecraft.unmapped.C_93396801;

public final class QuadWriter {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.quadsAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.quadsCheck");
   public static long particles;
   public static long labels;
   public static long mismatches;
   public static long submitted;
   private static int row;
   private static int pending = -1;
   private static int[] expected;

   private QuadWriter() {
   }

   private static boolean enabled() {
      return !AB || (150 >>> row & 1) != 0;
   }

   public static int[] begin(C_93396801 wr, boolean particle) {
      if (AB || CHECK) {
         if (particle) {
            particles++;
         } else {
            labels++;
         }

         if (!enabled()) {
            return null;
         }
      }

      return wr instanceof QuadWriter.Sink sink ? sink.aetheris$quad(particle) : null;
   }

   public static boolean submit(C_93396801 wr, int[] data) {
      if (CHECK || AB) {
         submitted++;
      }

      if (CHECK) {
         expected = data;
         pending = wr.m_34710145();
         return false;
      } else {
         ((QuadWriter.Sink)wr).aetheris$append(data);
         return true;
      }
   }

   public static void verify(C_93396801 wr) {
      if (pending >= 0) {
         int start = pending;
         pending = -1;
         int[] data = expected;
         expected = null;
         if (start + 4 != wr.m_34710145()) {
            mismatches++;
         } else {
            int offset = start * (data.length / 4) * 4;
            ByteBuffer bytes = wr.m_95686520();

            for (int i = 0; i < data.length; i++) {
               if (bytes.getInt(offset + i * 4) != data[i]) {
                  mismatches++;
                  break;
               }
            }
         }
      }
   }

   public static String finish() {
      String fields = "," + (enabled() ? 1 : 0) + "," + particles + "," + labels + "," + mismatches + "," + (CHECK ? 1 : 0) + "," + submitted;
      row = row + 1 & 7;
      return fields;
   }

   public interface Sink {
      int[] aetheris$quad(boolean var1);

      void aetheris$append(int[] var1);
   }
}
