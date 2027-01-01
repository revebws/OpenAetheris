package dev.aetheris.mc189.uitest;

import dev.aetheris.system.InputWatch;
import java.util.function.LongSupplier;

final class RealInput {
   static final long QUIET_MS = 60000L;
   static final long MOST_MS = 1000L;
   private static final long NOTED_MS = 30L;
   private final InputWatch windows;
   private final LongSupplier window;
   private volatile boolean typed;
   private volatile int own;

   RealInput(InputWatch windows, LongSupplier window) {
      this.windows = windows;
      this.window = window;
   }

   boolean quiet() {
      int last = this.windows.lastInput();
      return this.typed && last == this.own || Integer.toUnsignedLong(this.windows.tick() - last) >= 60000L;
   }

   private boolean mayType() {
      long game = this.window.getAsLong();
      return this.quiet() && game != 0L && this.windows.front() == game;
   }

   boolean tap(int virtualKey, int scanCode) {
      if (!this.mayType()) {
         return false;
      } else {
         try {
            this.windows.key(virtualKey, scanCode, false);
         } finally {
            this.windows.key(virtualKey, scanCode, true);
         }

         pause(30L);
         this.own = this.windows.lastInput();
         this.typed = true;
         return true;
      }
   }

   RealInput.Hold hold(int virtualKey, int scanCode, long ms) {
      RealInput.Hold hold = new RealInput.Hold();
      Thread letGo = new Thread(() -> this.windows.key(virtualKey, scanCode, true), "Aetheris self-test key up");
      hold.thread = new Thread(() -> {
         Runtime.getRuntime().addShutdownHook(letGo);

         try {
            if (this.mayType()) {
               hold.pressed = true;
               this.windows.key(virtualKey, scanCode, false);
               pause(30L);
               int down = this.windows.lastInput();
               pause(Math.min(ms, 1000L) - 30L);
               hold.alone = this.windows.lastInput() == down;
               return;
            }
         } finally {
            if (hold.pressed) {
               this.windows.key(virtualKey, scanCode, true);
               pause(30L);
               if (hold.alone) {
                  this.own = this.windows.lastInput();
                  this.typed = true;
               }
            }

            try {
               Runtime.getRuntime().removeShutdownHook(letGo);
            } catch (IllegalStateException var14) {
            }
         }
      }, "Aetheris self-test key");
      hold.thread.start();
      return hold;
   }

   private static void pause(long ms) {
      try {
         Thread.sleep(Math.max(0L, ms));
      } catch (InterruptedException var3) {
         Thread.currentThread().interrupt();
      }
   }

   static final class Hold {
      volatile boolean pressed;
      volatile boolean alone;
      Thread thread;
   }
}
