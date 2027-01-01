package dev.aetheris.render.blur;

import java.util.concurrent.atomic.AtomicLong;

public record BlurTime(MotionLook look, long video, long now, double pace, long known, boolean counts) {
   private static final AtomicLong LAST = new AtomicLong();

   public static long another() {
      return LAST.incrementAndGet();
   }
}
