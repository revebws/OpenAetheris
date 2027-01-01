package dev.aetheris.mc189.perf.frame;

import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.system.ShortSleep;
import dev.aetheris.system.WindowsCalls;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

public final class FrameLimit {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final long MENU_STEP = 1000000L;
   private static FrameLimit.Pace pace;
   private static FrameLimit.Pace menu;
   private static boolean asked;
   private static boolean askedMenu;

   private FrameLimit() {
   }

   public static void sync(int fps) {
      if (!asked) {
         asked = true;
         if (Opt.enabled("limitwait")) {
            pace = open();
         }

         Display.sync(fps);
      } else if (pace == null) {
         Display.sync(fps);
      } else if (!pace.sync(fps)) {
         LOGGER.warn("[limitwait] Windows' timer does not work any more, Display.sync waits from now on");
         pace = null;
      }
   }

   static boolean menu(int fps, BooleanSupplier stop) {
      if (!askedMenu) {
         askedMenu = true;
         menu = Opt.enabled("limitwait") ? open() : null;
      }

      if (menu == null) {
         return false;
      } else {
         if (!menu.sync(fps, 1000000L, stop)) {
            menu = null;
         }

         return true;
      }
   }

   private static FrameLimit.Pace open() {
      try {
         WindowsCalls windows = WindowsCalls.open();
         ShortSleep sleep = windows == null ? null : windows.shortSleep();
         LOGGER.info("[limitwait] {}", sleep == null ? "no precise timer here, Display.sync waits" : "on");
         return sleep == null ? null : new FrameLimit.Pace(sleep, System::nanoTime, Thread::yield);
      } catch (LinkageError | RuntimeException var2) {
         LOGGER.warn("[limitwait] off, Display.sync waits: {}", var2.toString());
         return null;
      }
   }

   static final class Pace {
      static final long MAX_SPARE = 2000000L;
      private static final long MIN_SLEEP = 100000L;
      private final ShortSleep sleep;
      private final LongSupplier clock;
      private final Runnable pass;
      private long next;
      private long spare = 500000L;

      Pace(ShortSleep sleep, LongSupplier clock, Runnable pass) {
         this.sleep = sleep;
         this.clock = clock;
         this.pass = pass;
      }

      boolean sync(int fps) {
         return this.sync(fps, Long.MAX_VALUE, () -> false);
      }

      boolean sync(int fps, long step, BooleanSupplier stop) {
         if (fps <= 0) {
            return true;
         } else {
            long period = 1000000000L / fps;
            long now = this.clock.getAsLong();
            if (this.next - now > period) {
               this.next = now + period;
            }

            boolean works = true;

            long ask;
            while (works && (ask = Math.min(step, this.next - now - this.spare)) >= 100000L && !stop.getAsBoolean()) {
               works = this.sleep.sleep(ask);
               long after = this.clock.getAsLong();
               if (works) {
                  long late = Math.min(after - now - ask, 2000000L);
                  this.spare = late > this.spare ? late : this.spare - (this.spare - Math.max(late, 0L)) / 64L;
               }

               now = after;
            }

            while (this.next - now > 0L && !stop.getAsBoolean()) {
               this.pass.run();
               now = this.clock.getAsLong();
            }

            this.next = Math.max(this.next + period, now);
            return works;
         }
      }

      long spare() {
         return this.spare;
      }
   }
}
