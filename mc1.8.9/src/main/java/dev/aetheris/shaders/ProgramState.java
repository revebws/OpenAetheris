package dev.aetheris.shaders;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class ProgramState {
   private static final Map<String, Integer> BLEND = new HashMap<>();
   private static final Map<String, Integer> COMPARE = new HashMap<>();

   private ProgramState() {
   }

   static boolean off(String value) {
      return value.trim().equalsIgnoreCase("off");
   }

   static int[] blend(String value) {
      String[] w = value.trim().split("\\s+");
      if (w.length != 4) {
         return null;
      } else {
         int[] v = new int[4];

         for (int i = 0; i < 4; i++) {
            Integer n = BLEND.get(w[i].toUpperCase(Locale.ROOT));
            if (n == null) {
               return null;
            }

            v[i] = n;
         }

         return v;
      }
   }

   static float[] alphaTest(String value) {
      String[] w = value.trim().split("\\s+");
      Integer fn = w.length == 2 ? COMPARE.get(w[0].toUpperCase(Locale.ROOT)) : null;
      if (fn == null) {
         return null;
      } else {
         try {
            float ref = Float.parseFloat(w[1]);
            return Float.isFinite(ref) ? new float[]{fn.intValue(), ref} : null;
         } catch (NumberFormatException var4) {
            return null;
         }
      }
   }

   static {
      BLEND.put("ZERO", 0);
      BLEND.put("ONE", 1);
      String[] b = new String[]{
         "SRC_COLOR",
         "ONE_MINUS_SRC_COLOR",
         "SRC_ALPHA",
         "ONE_MINUS_SRC_ALPHA",
         "DST_ALPHA",
         "ONE_MINUS_DST_ALPHA",
         "DST_COLOR",
         "ONE_MINUS_DST_COLOR",
         "SRC_ALPHA_SATURATE"
      };

      for (int i = 0; i < b.length; i++) {
         BLEND.put(b[i], 768 + i);
      }

      String[] f = new String[]{"NEVER", "LESS", "EQUAL", "LEQUAL", "GREATER", "NOTEQUAL", "GEQUAL", "ALWAYS"};

      for (int i = 0; i < f.length; i++) {
         COMPARE.put(f[i], 512 + i);
         COMPARE.put("GL_" + f[i], 512 + i);
      }
   }
}
