package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.SoundHandlerAccessor;
import dev.aetheris.mc189.mixin.SoundManagerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03111506;

public final class SoundReloadStress {
   public static final int COUNT = Integer.getInteger("aetheris.diag.soundReload", 0);
   private static final long EVERY_NS = Math.max(500L, Long.getLong("aetheris.diag.soundReload.ms", 2500L)) * 1000000L;
   private static int done;
   private static long next;
   private static boolean waiting;

   private SoundReloadStress() {
   }

   public static void frame(Minecraft mc) {
      if (done < COUNT && mc.m_08508000() != null) {
         C_03111506 m = ((SoundHandlerAccessor)mc.m_08508000()).aetheris$manager();
         if (m != null) {
            long now = System.nanoTime();
            if (!((SoundManagerAccessor)m).aetheris$loaded()) {
               next = now + EVERY_NS;
               waiting = true;
            } else {
               if (waiting) {
                  waiting = false;
                  next = now + EVERY_NS;
               }

               if (next == 0L) {
                  next = now + EVERY_NS;
               } else if (now - next >= 0L) {
                  m.m_50071552();
                  done++;
                  waiting = true;
                  if (done % 10 == 0 || done == COUNT) {
                     AetherisClient.LOGGER.info("[soundreload] {} of {} sound system restarts", done, COUNT);
                  }
               }
            }
         }
      }
   }
}
