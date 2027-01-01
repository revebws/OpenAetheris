package dev.aetheris.mc189.perf.skin;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SkinWarmup {
   private static final AtomicBoolean STARTED = new AtomicBoolean();

   private SkinWarmup() {
   }

   public static void start() {
      if (STARTED.compareAndSet(false, true)) {
         CompletableFuture.runAsync(SkinWarmup::prepare);
      }
   }

   static void prepare() {
      BufferedImage source = new BufferedImage(8, 8, 6);
      BufferedImage target = new BufferedImage(8, 8, 2);
      Graphics g = target.getGraphics();

      try {
         g.drawImage(source, 0, 0, null);
      } finally {
         g.dispose();
      }
   }
}
