package dev.aetheris.mc189.arc;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

final class SceneCosts {
   static final int MEET = 0;
   static final int CAPTURES = 1;
   static final int LAYOUT = 2;
   static final int RECORDS = 3;
   static final int SHADOWS = 4;
   private static final long[] NANOS = new long[5];
   private static final Map<String, int[]> CAPTURED = new TreeMap<>();
   private static final Map<String, int[]> LAID_OUT = new TreeMap<>();
   static boolean tickSeen;
   private static boolean afterTick;
   private static long loopNanos;
   private static long tickFrames;
   private static long tickNanos;
   private static long tickWorst;

   private SceneCosts() {
   }

   static long lap(int part, long since) {
      long now = System.nanoTime();
      NANOS[part] = NANOS[part] + (now - since);
      return now;
   }

   static void captured(String why) {
      CAPTURED.computeIfAbsent(why, k -> new int[1])[0]++;
   }

   static void laidOut(int came, int remade, boolean left) {
      String why = (came > 0 ? "came " : "") + (remade > 0 ? "parts " : "") + (left ? "left " : "");
      LAID_OUT.computeIfAbsent(why.isEmpty() ? "order alone" : why.trim(), k -> new int[1])[0]++;
   }

   static void loopStarts() {
      long now = System.nanoTime();
      if (afterTick) {
         long d = now - loopNanos;
         tickFrames++;
         tickNanos += d;
         tickWorst = Math.max(tickWorst, d);
      }

      loopNanos = now;
      afterTick = tickSeen;
      tickSeen = false;
   }

   static void reasons(StringBuilder b) {
      add(b, "captured ", CAPTURED);
      add(b, "listed ", LAID_OUT);
   }

   private static void add(StringBuilder b, String what, Map<String, int[]> counts) {
      for (Entry<String, int[]> r : counts.entrySet()) {
         b.append(what).append(r.getKey()).append(':').append(r.getValue()[0]).append(';');
      }

      counts.clear();
   }

   static String header() {
      return ",ts_meet_us,ts_capture_us,ts_layout_us,ts_records_us,ts_shadows_us,ts_tick_frames,ts_tick_us,ts_tick_max_us";
   }

   static String finishRow() {
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < NANOS.length; i++) {
         b.append(',').append(NANOS[i] / 1000L);
         NANOS[i] = 0L;
      }

      b.append(String.format(Locale.ROOT, ",%d,%.1f,%d", tickFrames, tickNanos / 1000.0 / Math.max(1L, tickFrames), tickWorst / 1000L));
      tickFrames = 0L;
      tickNanos = 0L;
      tickWorst = 0L;
      return b.toString();
   }
}
