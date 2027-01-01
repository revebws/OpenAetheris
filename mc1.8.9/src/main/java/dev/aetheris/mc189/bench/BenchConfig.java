package dev.aetheris.mc189.bench;

import java.io.File;

public final class BenchConfig {
   public final String scene;
   public final int warmupSeconds;
   public final int durationSeconds;
   public final int renderDistance;
   public final File outDir;
   public final boolean keepWorld;

   private BenchConfig(String scene, int warmup, int duration, int rd, File out, boolean keepWorld) {
      this.scene = scene;
      this.warmupSeconds = warmup;
      this.durationSeconds = duration;
      this.renderDistance = rd;
      this.outDir = out;
      this.keepWorld = keepWorld;
   }

   public static BenchConfig fromSystemProperties(File gameDir) {
      String scene = System.getProperty("aetheris.bench");
      if (scene != null && !scene.trim().isEmpty() && !scene.equalsIgnoreCase("false")) {
         String out = System.getProperty("aetheris.bench.out");
         return new BenchConfig(
            scene.trim().toUpperCase(),
            intProp("aetheris.bench.warmup", 15),
            intProp("aetheris.bench.duration", 60),
            intProp("aetheris.bench.rd", 8),
            out != null && !out.isEmpty() ? new File(out) : new File(gameDir, "aetheris/bench"),
            Boolean.getBoolean("aetheris.bench.keepworld")
         );
      } else {
         return null;
      }
   }

   private static int intProp(String key, int fallback) {
      String v = System.getProperty(key);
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
}
