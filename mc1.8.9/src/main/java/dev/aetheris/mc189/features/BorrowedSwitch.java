package dev.aetheris.mc189.features;

final class BorrowedSwitch {
   private boolean held;
   private boolean own;

   boolean next(boolean wanted, boolean now) {
      if (this.held && !now) {
         this.own = !this.own;
      } else if (wanted && !this.held) {
         this.own = now;
      }

      boolean was = this.held;
      this.held = wanted;
      return wanted || (was ? this.own : now);
   }
}
