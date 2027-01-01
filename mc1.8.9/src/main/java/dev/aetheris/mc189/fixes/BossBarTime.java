package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.replay.ReplayClock;

public final class BossBarTime {
   private static final long STEP = 16666666L;
   private static final long PAUSE = 250000000L;
   private static final BossBarTime SHOWN = new BossBarTime();
   private long counted;
   private boolean started;

   public static int passed() {
      return SHOWN.passed(ReplayClock.nanos());
   }

   int passed(long now) {
      long since = now - this.counted;
      if (this.started && since >= 0L && since <= 250000000L) {
         long steps = since / 16666666L;
         this.counted += steps * 16666666L;
         return (int)steps;
      } else {
         this.started = true;
         this.counted = now;
         return 1;
      }
   }
}
