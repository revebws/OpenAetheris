package dev.aetheris.mc189.fixes;

import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_69136080;

public final class CancelledConnection {
   private static final int WAITS = 200;
   private static final long WAIT_MS = 10L;

   private CancelledConnection() {
   }

   public static void close(C_05587068 connection) {
      for (int i = 0; i < 200 && !connection.m_89401393(); i++) {
         try {
            Thread.sleep(10L);
         } catch (InterruptedException var3) {
            Thread.currentThread().interrupt();
            return;
         }
      }

      if (connection.m_89401393()) {
         connection.m_13595665(new C_69136080("Aborted"));
      }
   }
}
