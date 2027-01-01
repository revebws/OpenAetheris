package dev.aetheris.mc189.replay;

public final class ReplayClock {
   private ReplayClock() {
   }

   public static long nanos() {
      ReplaySession s = Replay.session();
      return s != null ? s.clockNanos() : System.nanoTime();
   }

   public static long millis() {
      ReplaySession s = Replay.session();
      return s != null ? s.clockMillis() : System.currentTimeMillis();
   }
}
