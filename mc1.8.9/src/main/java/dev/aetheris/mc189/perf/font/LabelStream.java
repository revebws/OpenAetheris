package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;

public final class LabelStream {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.streamAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.streamCheck");
   public static final boolean PAIR = "labelstream".equals(System.getProperty("aetheris.abshot.opt"));
   public static final boolean TRACE = AB || CHECK || PAIR;
   public static boolean bypass;
   private static final boolean ON = Opt.enabled("labelstream") && !Opt.vkFrameRequested();
   private static int row;
   private static int remaining;
   public static long meshes;
   public static long reused;
   public static long uploads;
   public static long saved;
   public static long dynamic;
   public static long transforms;
   public static long checked;
   public static long errors;
   public static long retired;
   public static long delayed;

   private LabelStream() {
   }

   public static boolean enabled() {
      return ON && CompatRecorder.full() && (!PAIR || !bypass) && (!AB || (150 & 1 << row) != 0);
   }

   public static void beginBatch() {
      remaining = 8;
   }

   static boolean reserve() {
      if (remaining == 0) {
         if (TRACE) {
            delayed++;
         }

         return false;
      } else {
         remaining--;
         return true;
      }
   }

   public static String finish() {
      String fields = ","
         + (enabled() ? 1 : 0)
         + ","
         + meshes
         + ","
         + reused
         + ","
         + uploads
         + ","
         + saved
         + ","
         + dynamic
         + ","
         + transforms
         + ","
         + checked
         + ","
         + errors
         + ","
         + (CHECK ? 1 : 0)
         + ","
         + retired
         + ","
         + delayed;
      row = row + 1 & 7;
      return fields;
   }
}
