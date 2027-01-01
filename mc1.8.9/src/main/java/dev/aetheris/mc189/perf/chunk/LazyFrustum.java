package dev.aetheris.mc189.perf.chunk;

import net.minecraft.unmapped.C_24384787;

public final class LazyFrustum {
   private static C_24384787 pending;
   public static long deferred;
   public static long built;

   private LazyFrustum() {
   }

   public static void defer(C_24384787 renderGlobal) {
      pending = renderGlobal;
      deferred++;
   }

   public static void clear() {
      pending = null;
   }

   public static void flush() {
      C_24384787 renderGlobal = pending;
      if (renderGlobal != null) {
         pending = null;
         built++;
         renderGlobal.m_12518137();
      }
   }
}
