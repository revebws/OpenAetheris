package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.bench.BenchReport;
import net.minecraft.client.Minecraft;

final class ArcEntityBridge {
   private ArcEntityBridge() {
   }

   static void start(Minecraft mc, ArcRenderer renderer) {
   }

   static void stop() {
   }

   static boolean active() {
      return false;
   }

   static long aborts() {
      return 0L;
   }

   static void resetStats() {
   }

   static void fillReport(BenchReport report, ArcStats stats, long frames) {
   }
}
