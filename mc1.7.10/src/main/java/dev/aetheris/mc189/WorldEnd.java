package dev.aetheris.mc189;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class WorldEnd {
   private static final List<Runnable> HOLDERS = new CopyOnWriteArrayList<>();

   private WorldEnd() {
   }

   public static void onLeave(Runnable forget) {
      HOLDERS.add(forget);
   }

   public static void left() {
      for (Runnable r : HOLDERS) {
         try {
            r.run();
         } catch (RuntimeException var3) {
            AetherisClient.LOGGER.error("Something of the world that was left stays in memory", var3);
         }
      }
   }
}
