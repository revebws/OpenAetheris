package dev.aetheris.mc189.perf.particle;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_11036025;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;

public final class ParticlePlayers {
   private static final String DIAG = System.getProperty("aetheris.diag.particleplayer", "");
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.particleplayerCheck");
   private static C_64041439 world;
   private static boolean built;
   private static boolean vanilla;
   private static int count;
   private static C_40996800[] players = new C_40996800[64];
   private static double[] xs = new double[64];
   private static int[] index = new int[64];
   private static C_40996800[] candidates = new C_40996800[16];
   private static int[] candidateIndex = new int[16];
   private static PrintWriter out;
   private static long second = -1L;
   private static long started;
   private static int ticks;
   private static int particles;
   private static long nanos;
   private static long searches;
   private static long mismatches;
   private static long checked;

   private ParticlePlayers() {
   }

   public static void begin(C_64041439 w) {
      boolean off = false;
      if (!DIAG.isEmpty()) {
         started = System.nanoTime();
         off = (started / 1000000000L & 1L) == 1L;
      }

      world = off ? null : w;
      built = false;
   }

   public static void end() {
      world = null;
      if (built) {
         Arrays.fill(players, 0, count, null);
         built = false;
      }
   }

   public static C_40996800 closest(C_64041439 w, C_42232651 e, double distance) {
      if (!DIAG.isEmpty()) {
         searches++;
      }

      if (w != null && w == world && distance >= 0.0) {
         if (!built) {
            build(w);
         }

         if (vanilla) {
            return w.m_16246103(e, distance);
         } else {
            C_40996800 found = search(e.f_78826675, e.f_31030949, e.f_97691941, distance);
            if (CHECK) {
               checked++;
               if (found != w.m_16246103(e, distance)) {
                  mismatches++;
               }
            }

            return found;
         }
      } else {
         return w.m_16246103(e, distance);
      }
   }

   private static C_40996800 search(double x, double y, double z, double distance) {
      double lo = x - distance - 1.0;
      double hi = x + distance + 1.0;
      int i = lowerBound(lo);

      int n;
      for (n = 0; i < count && xs[i] <= hi; i++) {
         if (n == candidates.length) {
            candidates = Arrays.copyOf(candidates, n * 2);
            candidateIndex = Arrays.copyOf(candidateIndex, n * 2);
         }

         int at = n++;
         int idx = index[i];

         C_40996800 p;
         for (p = players[i]; at > 0 && candidateIndex[at - 1] > idx; at--) {
            candidateIndex[at] = candidateIndex[at - 1];
            candidates[at] = candidates[at - 1];
         }

         candidateIndex[at] = idx;
         candidates[at] = p;
      }

      double best = -1.0;
      C_40996800 found = null;
      double limit = distance * distance;

      for (int k = 0; k < n; k++) {
         C_40996800 p = candidates[k];
         candidates[k] = null;
         if (C_11036025.f_92919607.apply(p)) {
            double d = p.m_84092620(x, y, z);
            if (d < limit && (best == -1.0 || d < best)) {
               best = d;
               found = p;
            }
         }
      }

      return found;
   }

   private static int lowerBound(double x) {
      int a = 0;
      int b = count;

      while (a < b) {
         int m = a + b >>> 1;
         if (xs[m] < x) {
            a = m + 1;
         } else {
            b = m;
         }
      }

      return a;
   }

   private static void build(C_64041439 w) {
      built = true;
      vanilla = false;
      List<C_40996800> list = w.f_51003174;
      int size = list.size();
      if (players.length < size) {
         int cap = Math.max(size, players.length * 2);
         players = new C_40996800[cap];
         xs = new double[cap];
         index = new int[cap];
      }

      int n = 0;

      for (int i = 0; i < size; i++) {
         C_40996800 p = list.get(i);
         if (p == null) {
            vanilla = true;
            break;
         }

         double x = p.f_78826675;
         if (x == x) {
            int at;
            for (at = n++; at > 0 && xs[at - 1] > x; at--) {
               xs[at] = xs[at - 1];
               players[at] = players[at - 1];
               index[at] = index[at - 1];
            }

            xs[at] = x;
            players[at] = p;
            index[at] = i;
         }
      }

      count = n;
   }

   public static boolean timing() {
      return !DIAG.isEmpty();
   }

   public static void ticked(int n) {
      if (!DIAG.isEmpty()) {
         long now = System.nanoTime();
         long s = started / 1000000000L;
         if (s != second) {
            flush();
            second = s;
         }

         ticks++;
         particles += n;
         nanos = nanos + (now - started);
      }
   }

   public static String checkSummary() {
      return "searched " + checked + ", different " + mismatches;
   }

   private static void flush() {
      if (second >= 0L && ticks > 0) {
         try {
            if (out == null) {
               out = new PrintWriter(new FileWriter(DIAG, false), true);
               out.println("second,fast,ticks,particles,tick_ns,searches,checked,different");
            }

            out.println(
               second
                  + ","
                  + ((second & 1L) == 0L ? 1 : 0)
                  + ","
                  + ticks
                  + ","
                  + particles / ticks
                  + ","
                  + nanos
                  + ","
                  + searches
                  + ","
                  + checked
                  + ","
                  + mismatches
            );
         } catch (IOException var1) {
            throw new IllegalStateException(var1);
         }
      }

      ticks = 0;
      particles = 0;
      nanos = 0L;
      searches = 0L;
   }
}
