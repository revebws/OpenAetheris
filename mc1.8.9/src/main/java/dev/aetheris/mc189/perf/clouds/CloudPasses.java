package dev.aetheris.mc189.perf.clouds;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.shaders.Shaders;

public final class CloudPasses {
   public static final float DEPTH_ALPHA = 0.8F;
   private static final boolean EQUAL_OPT = Opt.enabled("cloudequal") && PerfConfig.bool("aetheris.cloudequal", true);
   public static boolean equalOn = EQUAL_OPT;
   public static final boolean SIDES_SCISSOR1 = "scissor1".equals(System.getProperty("aetheris.diag.cloudSides", ""));
   public static final boolean DEPTH_NO_ALPHA = Boolean.getBoolean("aetheris.diag.cloudDepthNoAlpha");
   public static final boolean DEPTH_OLD_COLOUR = Boolean.getBoolean("aetheris.diag.cloudDepthOldColour");
   public static boolean depthOldColour = DEPTH_OLD_COLOUR;
   public static final boolean FLOAT_COLOUR = Boolean.getBoolean("aetheris.diag.cloudFloatColour");
   public static boolean floatColour = FLOAT_COLOUR;
   public static final float[] COLOUR_BEFORE = parseColour(System.getProperty("aetheris.diag.cloudColourBefore", ""));
   private static boolean lastEqual;
   private static long equalPasses;

   private CloudPasses() {
   }

   public static float vertex(float v) {
      return floatColour ? v : ((int)(v * 255.0F) & 0xFF) / 255.0F;
   }

   public static boolean equal() {
      boolean on = equalOn
         && CompatRecorder.full()
         && !Opt.vulkanFullAsked()
         && !CompatRecorder.cloudsKept()
         && !Shaders.active()
         && CompatGl.depthLequalWrite();
      lastEqual = on;
      if (on) {
         equalPasses++;
      }

      return on;
   }

   public static String state() {
      return "last colour pass " + (lastEqual ? "EQUAL" : "LEQUAL") + ", " + equalPasses + " EQUAL colour passes so far";
   }

   private static float[] parseColour(String s) {
      if (s.trim().isEmpty()) {
         return null;
      } else {
         String[] p = s.split(",");
         if (p.length != 4) {
            return null;
         } else {
            float[] c = new float[4];

            try {
               for (int i = 0; i < 4; i++) {
                  c[i] = Float.parseFloat(p[i].trim());
               }

               return c;
            } catch (NumberFormatException var4) {
               return null;
            }
         }
      }
   }
}
