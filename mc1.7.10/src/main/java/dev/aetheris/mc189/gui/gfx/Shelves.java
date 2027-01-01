package dev.aetheris.mc189.gui.gfx;

final class Shelves {
   static final long PAUSE_NANOS = 1000000000L;
   private final int max;
   private int size;
   private int x;
   private int y;
   private int height;
   private boolean full;
   private long startedOver;
   private boolean everStartedOver;

   Shelves(int size, int max) {
      this.max = max;
      this.start(size);
   }

   private void start(int newSize) {
      this.size = newSize;
      this.x = 6;
      this.y = 0;
      this.height = 6;
      this.full = false;
   }

   int size() {
      return this.size;
   }

   boolean startOver(long now) {
      if (this.full && (!this.everStartedOver || now - this.startedOver >= 1000000000L)) {
         this.everStartedOver = true;
         this.startedOver = now;
         this.start(this.max);
         return true;
      } else {
         return false;
      }
   }

   int reserve(int w, int h) {
      if (w > 0 && h > 0 && w + 1 <= this.max && h + 1 <= this.max) {
         if (this.x + w + 1 > this.size) {
            this.y = this.y + this.height;
            this.x = 0;
            this.height = 0;
         }

         while (w + 1 > this.size || this.y + h + 1 > this.size) {
            if (this.size >= this.max) {
               this.full = true;
               return -1;
            }

            this.size *= 2;
         }

         int at = this.x | this.y << 16;
         this.x += w + 1;
         this.height = Math.max(this.height, h + 1);
         return at;
      } else {
         return -1;
      }
   }
}
