package dev.aetheris.input;

import dev.aetheris.arc.api.ArcRawInput;
import java.util.function.LongSupplier;

public final class RawLook {
   public static final int STARVED_FRAMES = 20;
   public static final long STARVED_MILLIS = 300L;
   public static final long LOADING_MILLIS = 2000L;
   public static final long STALL_MILLIS = 250L;
   private static final long MS = 1000000L;
   private int number;
   private boolean on;
   private boolean loading;
   private long began;
   private long lastFrame;
   private long lastPackets;
   private int starvedFrames;
   private long starvedSince;
   private long seenPackets;
   private long seenRefused;
   private boolean touch;
   private long unaskedPackets;
   private int unaskedFrames;
   private long unaskedSince;
   private boolean dead;
   private int x;
   private int y;
   public LongSupplier clock = System::nanoTime;

   public int begin() {
      if (this.dead) {
         return 0;
      } else {
         this.number = this.number == Integer.MAX_VALUE ? 1 : this.number + 1;
         this.on = true;
         this.loading = true;
         this.began = this.lastFrame = this.clock.getAsLong();
         this.starvedFrames = 0;
         this.unaskedFrames = 0;
         this.x = 0;
         this.y = 0;
         return this.number;
      }
   }

   public void end() {
      this.on = false;
      this.x = 0;
      this.y = 0;
   }

   public boolean on() {
      return this.on;
   }

   public int number() {
      return this.number;
   }

   public boolean dead() {
      return this.dead;
   }

   public void add(long packed) {
      if (this.loading) {
         long now = this.clock.getAsLong();
         boolean stalled = now - this.lastFrame > 250000000L;
         this.lastFrame = now;
         this.loading = now - this.began < 2000000000L;
         if (stalled) {
            return;
         }
      }

      this.x = this.x + ArcRawInput.dx(packed);
      this.y = this.y - ArcRawInput.dy(packed);
   }

   public int takeX() {
      int v = this.x;
      this.x = 0;
      return v;
   }

   public int takeY() {
      int v = this.y;
      this.y = 0;
      return v;
   }

   public boolean touch(long packets, long refused) {
      if (packets != this.seenPackets) {
         this.touch = false;
      } else if (refused != this.seenRefused) {
         this.touch = true;
      }

      this.seenPackets = packets;
      this.seenRefused = refused;
      if (this.touch) {
         this.starvedFrames = 0;
      }

      return this.touch;
   }

   public void asked() {
      this.unaskedFrames = 0;
   }

   public boolean unasked(long packets) {
      if (packets == this.unaskedPackets) {
         return false;
      } else {
         this.unaskedPackets = packets;
         long now = this.clock.getAsLong();
         if (this.unaskedFrames++ == 0) {
            this.unaskedSince = now;
         }

         if (this.unaskedFrames >= 20 && now - this.unaskedSince >= 300000000L) {
            this.giveUp();
            return true;
         } else {
            return false;
         }
      }
   }

   public void giveUp() {
      this.dead = true;
      this.end();
   }

   public boolean lwjglMoved(long packets) {
      if (packets != this.lastPackets) {
         this.lastPackets = packets;
         this.starvedFrames = 0;
         return false;
      } else {
         long now = this.clock.getAsLong();
         if (this.starvedFrames++ == 0) {
            this.starvedSince = now;
         }

         if (this.starvedFrames >= 20 && now - this.starvedSince >= 300000000L) {
            this.giveUp();
            return true;
         } else {
            return false;
         }
      }
   }
}
