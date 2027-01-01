package dev.aetheris.arc.api;

import java.util.concurrent.CompletableFuture;
import java.util.function.LongToIntFunction;

public final class PresentCadence {
   private final LongToIntFunction probe;
   private final double override;
   private CompletableFuture<Integer> pending;
   private long sampledWindow;
   private int refresh;

   public PresentCadence(LongToIntFunction probe, long window, int fallback, String option) {
      this.probe = probe;
      this.override = parseOverride(option);
      this.refresh = valid(fallback) ? fallback : 60;
      if (this.override < 0.0 && window != 0L) {
         int current = probe.applyAsInt(window);
         if (valid(current)) {
            this.refresh = current;
         }
      }
   }

   private static boolean valid(int hz) {
      return hz > 1 && hz <= 2000;
   }

   private static double parseOverride(String option) {
      if (option != null && !option.trim().isEmpty()) {
         try {
            double hz = Double.parseDouble(option.trim());
            return Double.isFinite(hz) && hz >= 0.0 ? hz : -1.0;
         } catch (NumberFormatException var3) {
            return -1.0;
         }
      } else {
         return -1.0;
      }
   }

   public int refreshHz() {
      return this.refresh;
   }

   public double targetHz() {
      return this.override >= 0.0 ? this.override : Math.max(this.refresh * 2, Math.min(500, this.refresh * 4));
   }

   public long intervalNs() {
      double rate = this.targetHz();
      return rate == 0.0 ? 0L : Math.max(1L, Math.round(1.0E9 / rate));
   }

   public int limitAhead(long fps, int normalLimit, int minimum) {
      double rate = this.targetHz();
      if (rate <= 500.0) {
         return normalLimit;
      } else {
         int budget = (int)Math.floor(0.8 * fps / rate);
         return Math.max(minimum, Math.min(normalLimit, budget));
      }
   }

   public boolean poll(long window) {
      if (!(this.override >= 0.0) && window != 0L) {
         int previous = this.refresh;
         if (this.pending != null) {
            if (!this.pending.isDone()) {
               return false;
            }

            if (window == this.sampledWindow && !this.pending.isCompletedExceptionally()) {
               int current = this.pending.getNow(0);
               if (valid(current)) {
                  this.refresh = current;
               }
            }
         }

         this.sampledWindow = window;
         this.pending = CompletableFuture.supplyAsync(() -> this.probe.applyAsInt(window));
         return previous != this.refresh;
      } else {
         return false;
      }
   }
}
