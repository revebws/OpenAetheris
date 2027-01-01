package dev.aetheris.mc189.perf;

public final class PerfConfig {
   private PerfConfig() {
   }

   public static String string(String key) {
      String v = System.getProperty(key);
      if (v != null) {
         return v;
      } else {
         String old = legacyKey(key);
         return old == null ? null : System.getProperty(old);
      }
   }

   static String legacyKey(String key) {
      String arcFrame = "aetheris.arcframe.";
      if (key.startsWith(arcFrame)) {
         return "aetheris.d3d11frame." + key.substring(arcFrame.length());
      } else if (key.equals("aetheris.renderer.test")) {
         return "aetheris.d3d11.test";
      } else {
         return key.equals("aetheris.renderer.ahead") ? "aetheris.d3d11.ahead" : null;
      }
   }

   public static boolean bool(String key, boolean fallback) {
      String v = string(key);
      return v == null ? fallback : "true".equalsIgnoreCase(v.trim());
   }

   public static int integer(String key, int fallback) {
      String v = string(key);
      if (v == null) {
         return fallback;
      } else {
         try {
            return Integer.parseInt(v.trim());
         } catch (NumberFormatException var4) {
            return fallback;
         }
      }
   }

   public static double number(String key, double fallback) {
      String v = string(key);
      if (v == null) {
         return fallback;
      } else {
         try {
            return Double.parseDouble(v.trim());
         } catch (NumberFormatException var5) {
            return fallback;
         }
      }
   }

   public static double distanceSq(String key, double defaultBlocks) {
      double d = number(key, defaultBlocks);
      return !(d <= 0.0) && !Double.isNaN(d) ? d * d : Double.POSITIVE_INFINITY;
   }
}
