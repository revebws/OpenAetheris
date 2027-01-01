package dev.aetheris.mc189.perf.gui;

import dev.aetheris.mc189.diag.ThreadCycles;
import java.util.Arrays;
import java.util.Locale;

final class HudKeepTime {
   static final String HEADER = ",hud_us,hud_tick_frames,hud_tick_us,hud_tick_overlay_us,hud_tick_frame_us,hud_after_us,hud_tick_hotbar,hud_tick_boss,hud_tick_stats,hud_tick_jump,hud_tick_xp,hud_tick_name,hud_tick_sidebar,hud_tick_chat";
   private static final int AFTER = 8;
   private static double cyclesPerNs;
   private static long overlayFrom = -1L;
   private static long overlayTo = -1L;
   private static long tickFrom = -1L;
   private static long partFrom = -1L;
   private static long tick;
   private static boolean ticked;
   private static int since = 8;
   private static long overlays;
   private static long all;
   private static long tickFrames;
   private static long ticks;
   private static long tickOverlays;
   private static long tickWhole;
   private static long afters;
   private static long after;
   private static final long[] PARTS = new long[8];

   private HudKeepTime() {
   }

   static void tickStart() {
      tickFrom = ThreadCycles.now();
   }

   static void tickEnd() {
      long now = ThreadCycles.now();
      if (tickFrom >= 0L && now >= tickFrom) {
         tick = tick + (now - tickFrom);
         ticked = true;
      }

      tickFrom = -1L;
   }

   static void overlayStart() {
      partFrom = -1L;
      overlayFrom = ThreadCycles.now();
   }

   static void partStart() {
      partFrom = ticked ? ThreadCycles.now() : -1L;
   }

   static void partEnd(int part) {
      if (partFrom >= 0L) {
         PARTS[part] = PARTS[part] + (ThreadCycles.now() - partFrom);
         partFrom = -1L;
      }
   }

   static void overlayEnd() {
      long now = ThreadCycles.now();
      if (overlayFrom >= 0L && now >= overlayFrom) {
         long took = now - overlayFrom;
         all += took;
         overlays++;
         if (ticked) {
            since = 0;
            if (overlayTo >= 0L) {
               tickFrames++;
               ticks = ticks + tick;
               tickOverlays += took;
               tickWhole = tickWhole + (now - overlayTo);
            }
         } else if (since < 8) {
            since++;
            after += took;
            afters++;
         }
      }

      overlayFrom = -1L;
      overlayTo = now;
      ticked = false;
      tick = 0L;
   }

   static String finishRow() {
      if (cyclesPerNs == 0.0) {
         cyclesPerNs = ThreadCycles.perNanosecond(5);
      }

      StringBuilder s = new StringBuilder(us(all, overlays))
         .append(',')
         .append(tickFrames)
         .append(us(ticks, tickFrames))
         .append(us(tickOverlays, tickFrames))
         .append(us(tickWhole, tickFrames))
         .append(us(after, afters));

      for (long p : PARTS) {
         s.append(us(p, tickFrames));
      }

      after = 0L;
      afters = 0L;
      tickWhole = 0L;
      tickOverlays = 0L;
      ticks = 0L;
      tickFrames = 0L;
      all = 0L;
      overlays = 0L;
      Arrays.fill(PARTS, 0L);
      return s.toString();
   }

   private static String us(long cycles, long n) {
      return n > 0L && cyclesPerNs > 0.0 ? String.format(Locale.ROOT, ",%.2f", cycles * 0.001 / cyclesPerNs / n) : ",-1";
   }
}
