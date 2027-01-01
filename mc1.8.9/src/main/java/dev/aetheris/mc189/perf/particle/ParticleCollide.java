package dev.aetheris.mc189.perf.particle;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_21479319;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_64041439;

public final class ParticleCollide {
   private static final String DIAG = System.getProperty("aetheris.diag.particlecollide", "");
   private static C_64041439 world;
   private static PrintWriter out;
   private static long second = -1L;
   private static int ticks;
   private static int particles;
   private static long nanos;
   private static long started;

   private ParticleCollide() {
   }

   public static void begin(C_64041439 w) {
      boolean off = false;
      if (!DIAG.isEmpty()) {
         started = System.nanoTime();
         off = (started / 1000000000L & 1L) == 1L;
      }

      world = w != null && !off && noCollidables(w.f_97717459) ? w : null;
   }

   public static void end() {
      world = null;
   }

   public static boolean timing() {
      return !DIAG.isEmpty();
   }

   public static void ticked(int count) {
      if (!DIAG.isEmpty()) {
         long now = System.nanoTime();
         long s = started / 1000000000L;
         if (s != second) {
            flush();
            second = s;
         }

         ticks++;
         particles += count;
         nanos = nanos + (now - started);
      }
   }

   private static void flush() {
      if (second >= 0L && ticks > 0) {
         try {
            if (out == null) {
               out = new PrintWriter(new FileWriter(DIAG, false), true);
               out.println("second,skip,ticks,particles,tick_ns");
            }

            out.println(second + "," + ((second & 1L) == 0L ? 1 : 0) + "," + ticks + "," + particles / ticks + "," + nanos);
         } catch (IOException var1) {
            throw new IllegalStateException(var1);
         }
      }

      ticks = 0;
      particles = 0;
      nanos = 0L;
   }

   public static boolean skip(C_64041439 w, C_42232651 mover) {
      return w == world && w != null && mover instanceof C_47540058;
   }

   private static boolean noCollidables(List<C_42232651> entities) {
      int i = 0;

      for (int n = entities.size(); i < n; i++) {
         C_42232651 e = entities.get(i);
         if (e instanceof C_13860305 || e instanceof C_21479319) {
            return false;
         }
      }

      return true;
   }
}
