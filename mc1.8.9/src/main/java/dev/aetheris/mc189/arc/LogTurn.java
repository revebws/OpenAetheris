package dev.aetheris.mc189.arc;

final class LogTurn {
   private final int every;
   private int left;

   LogTurn(int every) {
      this.every = every;
   }

   boolean next() {
      if (this.left == 0) {
         this.left = this.every;
      }

      return this.left-- == this.every;
   }
}
