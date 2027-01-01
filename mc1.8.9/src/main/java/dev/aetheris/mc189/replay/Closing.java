package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.ClosingScreen;
import net.minecraft.client.Minecraft;

public final class Closing {
   private static final Closing.Requests REQUESTS = new Closing.Requests();

   private Closing() {
   }

   public static boolean hold(Minecraft mc) {
      if (!REQUESTS.hold(ExportJob.writing(), System.nanoTime())) {
         return false;
      } else {
         try {
            show(mc);
            return true;
         } catch (RuntimeException var2) {
            AetherisClient.LOGGER.warn("Closing without the screen for it", var2);
            return false;
         }
      }
   }

   public static void tick(Minecraft mc) {
      if (REQUESTS.asked) {
         if (!ExportJob.writing()) {
            mc.m_12353564();
         } else {
            show(mc);
         }
      }
   }

   private static void show(Minecraft mc) {
      if (!(mc.f_70816363 instanceof ClosingScreen)) {
         Replay.close(false);
         mc.m_52715402(new ClosingScreen());
      }
   }

   static boolean insisted() {
      return REQUESTS.insisted;
   }

   static final class Requests {
      static final long SAME_NANOS = 1000000000L;
      private boolean asked;
      private boolean insisted;
      private long last;

      boolean hold(boolean writing, long now) {
         this.insisted = this.asked && writing && now - this.last > 1000000000L;
         this.asked = true;
         this.last = now;
         return writing && !this.insisted;
      }
   }
}
