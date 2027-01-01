package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import java.nio.ByteBuffer;
import java.util.function.ObjIntConsumer;

final class SinkReadback {
   private static final long WAIT_NANOS = 5000000000L;
   private final long waitNanos;
   private static final byte[] NONE = new byte[0];
   private byte[] pixels = NONE;
   private final int[] size = new int[2];
   private boolean wanted;
   long waited;
   long copied;
   private boolean left;

   SinkReadback() {
      this(5000000000L);
   }

   SinkReadback(long waitNanos) {
      this.waitNanos = waitNanos;
   }

   boolean free(ArcRenderer a, boolean exporting) {
      if (this.wanted && !exporting) {
         this.wanted = false;
         this.left = true;
      }

      if (this.left && this.poll(a) != 0) {
         this.left = false;
      }

      if (!exporting && !this.left) {
         this.pixels = NONE;
      }

      return !this.left && !this.wanted;
   }

   boolean request(ArcRenderer a) {
      if (!this.wanted && !this.left) {
         this.wanted = a.requestReadback();
      }

      return this.wanted;
   }

   void deliver(ArcRenderer a, ArcFrame.FrameSink sink) {
      if ((a.lastFrameFlags() & 2) != 0) {
         sink.notRendered();
      } else {
         ByteBuffer room = sink.room();
         long start = System.nanoTime();
         long at = start;

         while (true) {
            int r = room == null ? this.poll(a) : a.pollReadback(room, this.size);
            if (r != -1 || room == null) {
               if (r != 0 || (at = System.nanoTime()) - start >= this.waitNanos) {
                  this.waited += at - start;
                  this.copied = this.copied + (System.nanoTime() - at);
                  this.wanted = false;
                  this.left = r == 0;
                  if (r == 1) {
                     if (room == null) {
                        sink.frame(this.pixels, this.size[0], this.size[1]);
                     } else {
                        sink.frame(this.size[0], this.size[1]);
                     }
                  }

                  return;
               }

               Thread.onSpinWait();
            } else {
               room = null;
            }
         }
      }
   }

   void readNow(ArcRenderer a, ObjIntConsumer<byte[]> to) {
      if (a.requestReadback()) {
         this.wanted = true;
         if (a.readbackNow()) {
            long start = System.nanoTime();

            int r;
            while ((r = this.poll(a)) == 0 && System.nanoTime() - start < this.waitNanos) {
               Thread.onSpinWait();
            }

            this.wanted = false;
            this.left = r == 0;
            if (r == 1) {
               to.accept(this.pixels, this.size[0] * this.size[1] * 4);
            }
         }
      }
   }

   int held() {
      return this.pixels.length;
   }

   private int poll(ArcRenderer a) {
      int r = a.pollReadback(this.pixels, this.size);
      if (r == -1) {
         this.pixels = new byte[this.size[0] * this.size[1] * 4];
         r = a.pollReadback(this.pixels, this.size);
      }

      return r;
   }
}
